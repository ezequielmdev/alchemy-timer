/*
 * Copyright (c) 2026, CK8
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package com.ck8.alchemytimer;

import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Actor;
import net.runelite.api.ActorSpotAnim;
import net.runelite.api.Client;
import net.runelite.api.IterableHashTable;
import net.runelite.api.Player;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Detects valid local-player High Level Alchemy and Low Level Alchemy casts using
 * server-confirmed {@code AnimationChanged} and {@code GraphicChanged} events.
 *
 * <p>Clicks that do not produce a valid cast (e.g., clicking during cooldown, missing runes,
 * or attempting to alchemize an invalid item) never emit Alchemy animations or spotanims and
 * therefore never trigger false positives or premature resets.</p>
 *
 * @author CK8
 */
@Slf4j
@Singleton
public class AlchemyCastDetector
{
	/**
	 * Minimum tick separation between two distinct valid casts to absorb
	 * same-tick or boundary-adjacent duplicate animation/spotanim packets.
	 * (Lowest possible OSRS alchemy cooldown is 3 ticks for Low Level Alchemy.)
	 */
	private static final int DUPLICATE_GUARD_TICKS = 2;

	private final Client client;
	private final AlchemyTimerConfig config;
	private final AlchemyCooldownTracker tracker;

	private int lastDetectedTick = -1;
	private int lastSpotAnimStartCycle = -1;
	private int lastObservedAnimation = -1;

	@Inject
	public AlchemyCastDetector(
		Client client,
		AlchemyTimerConfig config,
		AlchemyCooldownTracker tracker
	)
	{
		this.client = client;
		this.config = config;
		this.tracker = tracker;
	}

	/**
	 * Evaluates an {@code AnimationChanged} event for the local player.
	 *
	 * @param actor actor whose animation changed
	 * @return {@code true} if a new valid Alchemy cast was confirmed
	 */
	public boolean onAnimationChanged(Actor actor)
	{
		Player localPlayer = client.getLocalPlayer();
		if (localPlayer == null || actor != localPlayer)
		{
			return false;
		}

		int animationId = localPlayer.getAnimation();
		int previousAnimation = lastObservedAnimation;
		lastObservedAnimation = animationId;

		AlchemySpell spell = AlchemySpell.fromAnimationId(animationId);
		if (spell == null)
		{
			return false;
		}

		// Ignore redundant non-rising updates if the animation ID did not actually transition
		// unless enough ticks have elapsed for a back-to-back cast.
		int currentTick = client.getTickCount();
		if (animationId == previousAnimation && isWithinDuplicateWindow(currentTick))
		{
			return false;
		}

		return tryRegisterCast(spell, currentTick, "AnimationChanged", animationId);
	}

	/**
	 * Evaluates a {@code GraphicChanged} event for the local player by inspecting active
	 * {@link ActorSpotAnim} instances and deduplicating via {@link ActorSpotAnim#getStartCycle()}.
	 *
	 * @param actor actor whose spotanims changed
	 * @return {@code true} if a new valid Alchemy cast was confirmed
	 */
	public boolean onGraphicChanged(Actor actor)
	{
		Player localPlayer = client.getLocalPlayer();
		if (localPlayer == null || actor != localPlayer)
		{
			return false;
		}

		IterableHashTable<ActorSpotAnim> spotAnims = localPlayer.getSpotAnims();
		if (spotAnims == null)
		{
			return false;
		}

		int currentTick = client.getTickCount();

		for (ActorSpotAnim spotAnim : spotAnims)
		{
			if (spotAnim == null)
			{
				continue;
			}

			AlchemySpell spell = AlchemySpell.fromSpotAnimId(spotAnim.getId());
			if (spell == null)
			{
				continue;
			}

			int startCycle = spotAnim.getStartCycle();
			if (startCycle == lastSpotAnimStartCycle)
			{
				// Same spotanim instance still active from an already-tracked cast.
				continue;
			}

			// Always record this spotanim's startCycle so subsequent unrelated GraphicChanged
			// events on later ticks do not re-trigger the same cast.
			lastSpotAnimStartCycle = startCycle;

			if (tryRegisterCast(spell, currentTick, "GraphicChanged", spotAnim.getId()))
			{
				return true;
			}
		}

		return false;
	}

	/**
	 * Resets internal deduplication state on logout, world hop, or plugin shutdown.
	 */
	public void reset()
	{
		lastDetectedTick = -1;
		lastSpotAnimStartCycle = -1;
		lastObservedAnimation = -1;
	}

	private boolean tryRegisterCast(
		AlchemySpell spell,
		int currentTick,
		String source,
		int triggerId
	)
	{
		if (!isSpellEnabled(spell))
		{
			return false;
		}

		if (isWithinDuplicateWindow(currentTick))
		{
			if (config.enableDebugMode())
			{
				log.debug(
					"Ignored duplicate {} signal for {} (id={}, tick={}, lastTick={})",
					source, spell.getShortCode(), triggerId, currentTick, lastDetectedTick
				);
			}
			return false;
		}

		lastDetectedTick = currentTick;
		long nowMs = System.currentTimeMillis();
		tracker.startCooldown(spell, currentTick, nowMs, source, triggerId);

		if (config.enableDebugMode())
		{
			log.info(
				"[Alchemy Timer] Detected {} via {} (id={}, tick={}, cooldown={}t)",
				spell.getDisplayName(), source, triggerId, currentTick, spell.getCooldownTicks()
			);
		}

		return true;
	}

	private boolean isWithinDuplicateWindow(int currentTick)
	{
		if (lastDetectedTick < 0)
		{
			return false;
		}

		int delta = currentTick - lastDetectedTick;
		return delta >= 0 && delta < DUPLICATE_GUARD_TICKS;
	}

	private boolean isSpellEnabled(AlchemySpell spell)
	{
		if (spell == AlchemySpell.HIGH_ALCHEMY)
		{
			return config.enableHighAlchemy();
		}
		if (spell == AlchemySpell.LOW_ALCHEMY)
		{
			return config.enableLowAlchemy();
		}
		return false;
	}
}
