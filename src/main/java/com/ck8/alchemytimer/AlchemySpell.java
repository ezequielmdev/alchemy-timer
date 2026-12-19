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
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.api.gameval.SpriteID;

import javax.annotation.Nullable;

/**
 * Represents supported Old School RuneScape Alchemy spells along with their
 * verified game tick cooldowns, animation IDs, spotanim IDs, and UI widget IDs.
 *
 * @author CK8
 */
@Getter
public enum AlchemySpell
{
	HIGH_ALCHEMY(
		"High Level Alchemy",
		"HA",
		5,
		65,
		InterfaceID.MagicSpellbook.HIGH_ALCHEMY,
		SpriteID.Magicon.HIGH_LEVEL_ALCHEMY,
		new int[]{
			AnimationID.HUMAN_CASTHIGHLVLALCHEMY,
			AnimationID.HUMAN_CASTHIGHLVLALCHEMY_FIRE
		},
		new int[]{
			SpotanimID.HIGHLVLALCHEMY_CASTING,
			SpotanimID.POH_HIGHLVLALCHEMY_CASTING,
			SpotanimID.SPOTANIM_CASTHIGHLVLALCHEMY_FIRE
		}
	),
	LOW_ALCHEMY(
		"Low Level Alchemy",
		"LA",
		3,
		31,
		InterfaceID.MagicSpellbook.LOW_ALCHEMY,
		SpriteID.Magicon.LOW_LEVEL_ALCHEMY,
		new int[]{
			AnimationID.HUMAN_CASTLOWLVLALCHEMY,
			AnimationID.HUMAN_CASTLOWLVLALCHEMY_FIRE
		},
		new int[]{
			SpotanimID.LOWLVLALCHEMY_CASTING,
			SpotanimID.POH_LOWLVLALCHEMY_CASTING,
			SpotanimID.SPOTANIM_CASTLOWLVLALCHEMY_FIRE
		}
	);

	public static final int GAME_TICK_MS = 600;

	private final String displayName;
	private final String shortCode;
	private final int cooldownTicks;
	private final int baseMagicXp;
	private final int spellWidgetId;
	private final int spriteId;
	private final int[] animationIds;
	private final int[] spotAnimIds;

	AlchemySpell(
		String displayName,
		String shortCode,
		int cooldownTicks,
		int baseMagicXp,
		int spellWidgetId,
		int spriteId,
		int[] animationIds,
		int[] spotAnimIds
	)
	{
		this.displayName = displayName;
		this.shortCode = shortCode;
		this.cooldownTicks = cooldownTicks;
		this.baseMagicXp = baseMagicXp;
		this.spellWidgetId = spellWidgetId;
		this.spriteId = spriteId;
		this.animationIds = animationIds;
		this.spotAnimIds = spotAnimIds;
	}

	/**
	 * Matches an OSRS actor animation ID to its corresponding Alchemy spell.
	 *
	 * @param animationId actor animation ID
	 * @return matching {@link AlchemySpell}, or {@code null} if unrelated
	 */
	@Nullable
	public static AlchemySpell fromAnimationId(int animationId)
	{
		if (animationId == -1)
		{
			return null;
		}

		for (AlchemySpell spell : values())
		{
			for (int id : spell.animationIds)
			{
				if (id == animationId)
				{
					return spell;
				}
			}
		}
		return null;
	}

	/**
	 * Matches an OSRS actor spotanim (graphic) ID to its corresponding Alchemy spell.
	 *
	 * @param spotAnimId actor spotanim ID
	 * @return matching {@link AlchemySpell}, or {@code null} if unrelated
	 */
	@Nullable
	public static AlchemySpell fromSpotAnimId(int spotAnimId)
	{
		if (spotAnimId == -1)
		{
			return null;
		}

		for (AlchemySpell spell : values())
		{
			for (int id : spell.spotAnimIds)
			{
				if (id == spotAnimId)
				{
					return spell;
				}
			}
		}
		return null;
	}
}
