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

import lombok.Getter;

import javax.annotation.Nullable;
import javax.inject.Singleton;

/**
 * Server-tick-synchronized state machine for tracking High and Low Level Alchemy cooldowns.
 *
 * <p>All progression is anchored to authoritative {@code GameTick} events rather than
 * frame-rate timers, preventing client FPS or network jitter from drifting the indicator.</p>
 *
 * @author CK8
 */
@Singleton
public class AlchemyCooldownTracker
{
	private static final long READY_FLASH_DURATION_MS = 350L;

	@Getter
	@Nullable
	private volatile AlchemySpell activeSpell;

	@Getter
	private volatile int totalTicks;

	@Getter
	private volatile int elapsedTicks;

	@Getter
	private volatile int castGameTick = -1;

	@Getter
	private volatile int lastServerTick = -1;

	@Getter
	private volatile long lastCastTimeMs;

	@Getter
	private volatile long lastTickTimeMs;

	@Getter
	private volatile long readySinceTimeMs;

	@Getter
	private volatile int highAlchCount;

	@Getter
	private volatile int lowAlchCount;

	@Getter
	private volatile String lastDetectionSource = "";

	@Getter
	private volatile int lastDetectedId = -1;

	private volatile boolean awaitingCastTick;
	private volatile boolean readyNotified;

	/**
	 * Records a newly confirmed valid Alchemy cast.
	 *
	 * <p>Because RuneLite fires {@code AnimationChanged} and {@code GraphicChanged}
	 * while processing server packets <em>before</em> the tick's {@code GameTick} event,
	 * {@code awaitingCastTick} anchors tick 0 cleanly when that tick's {@code GameTick} arrives.</p>
	 *
	 * @param spell           detected Alchemy spell
	 * @param currentTick     current client tick count
	 * @param nowMs           current wall-clock timestamp in milliseconds
	 * @param detectionSource diagnostic label describing the trigger signal
	 * @param detectedId      animation or spotanim ID that confirmed the cast
	 */
	public void startCooldown(
		AlchemySpell spell,
		int currentTick,
		long nowMs,
		String detectionSource,
		int detectedId
	)
	{
		this.activeSpell = spell;
		this.totalTicks = spell.getCooldownTicks();
		this.elapsedTicks = 0;
		this.castGameTick = currentTick;
		this.lastServerTick = currentTick;
		this.lastCastTimeMs = nowMs;
		this.lastTickTimeMs = nowMs;
		this.readySinceTimeMs = 0L;
		this.awaitingCastTick = true;
		this.readyNotified = false;
		this.lastDetectionSource = detectionSource;
		this.lastDetectedId = detectedId;

		if (spell == AlchemySpell.HIGH_ALCHEMY)
		{
			highAlchCount++;
		}
		else if (spell == AlchemySpell.LOW_ALCHEMY)
		{
			lowAlchCount++;
		}
	}

	/**
	 * Advances cooldown state in lockstep with an authoritative server {@code GameTick}.
	 *
	 * @param currentTick current server tick count from {@code client.getTickCount()}
	 * @param nowMs       current wall-clock timestamp in milliseconds
	 * @return {@code true} on the exact tick the cooldown transitions from active to ready
	 */
	public boolean onGameTick(int currentTick, long nowMs)
	{
		this.lastServerTick = currentTick;
		this.lastTickTimeMs = nowMs;

		if (activeSpell == null)
		{
			return false;
		}

		// Anchor Tick 0 on the GameTick corresponding to the cast packet itself.
		if (awaitingCastTick)
		{
			awaitingCastTick = false;
			castGameTick = currentTick;
			elapsedTicks = 0;
			return false;
		}

		int delta = currentTick - castGameTick;
		if (delta < 0)
		{
			// Guard against tick counter reset across world hop or reconnect.
			elapsedTicks = Math.min(totalTicks, elapsedTicks + 1);
			castGameTick = currentTick - elapsedTicks;
		}
		else
		{
			elapsedTicks = Math.min(totalTicks, delta);
		}

		if (elapsedTicks >= totalTicks && !readyNotified)
		{
			readyNotified = true;
			readySinceTimeMs = nowMs;
			return true;
		}

		return false;
	}

	/**
	 * Clears active cooldown state (e.g. on logout, world hop, or plugin shutdown).
	 */
	public void resetCooldown()
	{
		this.activeSpell = null;
		this.totalTicks = 0;
		this.elapsedTicks = 0;
		this.castGameTick = -1;
		this.lastCastTimeMs = 0L;
		this.readySinceTimeMs = 0L;
		this.awaitingCastTick = false;
		this.readyNotified = false;
		this.lastDetectionSource = "";
		this.lastDetectedId = -1;
	}

	/**
	 * Resets session cast counters (used by optional side panel reset action).
	 */
	public void resetSessionCounts()
	{
		this.highAlchCount = 0;
		this.lowAlchCount = 0;
	}

	/**
	 * @return {@code true} if an Alchemy cast has been tracked and state is active
	 */
	public boolean hasActiveState()
	{
		return activeSpell != null && totalTicks > 0;
	}

	/**
	 * @return remaining server game ticks until the next cast is available (0 when ready)
	 */
	public int getRemainingTicks()
	{
		if (!hasActiveState())
		{
			return 0;
		}
		return Math.max(0, totalTicks - elapsedTicks);
	}

	/**
	 * @return {@code true} if the tracked cooldown has completed and next cast is available
	 */
	public boolean isReady()
	{
		return hasActiveState() && elapsedTicks >= totalTicks;
	}

	/**
	 * @return {@code true} if a cooldown is actively counting down
	 */
	public boolean isOnCooldown()
	{
		return hasActiveState() && elapsedTicks < totalTicks;
	}

	/**
	 * @return tick-synchronized progress ratio in {@code [0.0, 1.0]}
	 */
	public double getProgressRatio()
	{
		if (!hasActiveState())
		{
			return 0.0;
		}
		return Math.min(1.0, Math.max(0.0, (double) elapsedTicks / totalTicks));
	}

	/**
	 * @return estimated remaining time in seconds based on 600 ms per server game tick
	 */
	public double getRemainingSeconds()
	{
		return (getRemainingTicks() * AlchemySpell.GAME_TICK_MS) / 1000.0;
	}

	/**
	 * Determines whether the overlay should currently be displayed according to visibility rules.
	 *
	 * @param nowMs                  current timestamp in milliseconds
	 * @param hideWhenInactive       whether inactivity auto-hide is enabled
	 * @param inactivityTimeoutSec   configured inactivity timeout in seconds
	 * @param hideWhenReady          whether to hide immediately upon becoming ready
	 * @return {@code true} if the overlay should be rendered
	 */
	public boolean isVisible(
		long nowMs,
		boolean hideWhenInactive,
		int inactivityTimeoutSec,
		boolean hideWhenReady
	)
	{
		if (!hasActiveState())
		{
			return false;
		}

		// Always show while an active cooldown is ticking down.
		if (isOnCooldown())
		{
			return true;
		}

		if (hideWhenReady)
		{
			return false;
		}

		if (!hideWhenInactive)
		{
			return true;
		}

		long timeoutMs = Math.max(1L, inactivityTimeoutSec) * 1000L;
		return (nowMs - lastCastTimeMs) < timeoutMs;
	}

	/**
	 * @param nowMs current timestamp in milliseconds
	 * @return flash intensity in {@code [0.0, 1.0]} right after becoming ready, or 0 otherwise
	 */
	public float getReadyFlashAlpha(long nowMs)
	{
		if (!isReady() || readySinceTimeMs <= 0L)
		{
			return 0f;
		}

		long elapsed = nowMs - readySinceTimeMs;
		if (elapsed < 0L || elapsed >= READY_FLASH_DURATION_MS)
		{
			return 0f;
		}

		return 1.0f - (float) elapsed / READY_FLASH_DURATION_MS;
	}

	/**
	 * @return total casts tracked across both High and Low Level Alchemy in this session
	 */
	public int getTotalSessionCasts()
	{
		return highAlchCount + lowAlchCount;
	}
}
