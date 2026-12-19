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

import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Perspective;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;

/**
 * In-game RuneLite overlay that positions and renders the Alchemy Timer indicator.
 *
 * <p>Supports Above Player (default), Below Player, Near Spell (non-intrusive, never
 * modifies or blocks spellbook click zones), and Fixed Position (draggable via Alt-drag).</p>
 *
 * @author CK8
 */
@Singleton
public class AlchemyTimerOverlay extends Overlay
{
	private static final int ABOVE_PLAYER_Z_PADDING = 22;
	private static final int ABOVE_PLAYER_SCREEN_GAP = 10;
	private static final int BELOW_PLAYER_SCREEN_GAP = 10;
	private static final int NEAR_SPELL_GAP = 3;

	private final Client client;
	private final AlchemyTimerConfig config;
	private final AlchemyCooldownTracker tracker;
	private final AlchemyTickRenderer renderer;

	@Inject
	public AlchemyTimerOverlay(
		Client client,
		AlchemyTimerConfig config,
		AlchemyCooldownTracker tracker,
		AlchemyTickRenderer renderer
	)
	{
		this.client = client;
		this.config = config;
		this.tracker = tracker;
		this.renderer = renderer;

		setPriority(Overlay.PRIORITY_MED);
		configureOverlayPlacement();
	}

	/**
	 * Synchronizes RuneLite {@link OverlayPosition}, {@link OverlayLayer}, and movability
	 * with the player's configured {@link AlchemyOverlayPosition}.
	 */
	public void configureOverlayPlacement()
	{
		AlchemyOverlayPosition pos = config.overlayPosition();
		if (pos == AlchemyOverlayPosition.FIXED_POSITION)
		{
			setPosition(OverlayPosition.TOP_LEFT);
			setLayer(OverlayLayer.ABOVE_WIDGETS);
			setMovable(true);
		}
		else if (pos == AlchemyOverlayPosition.NEAR_SPELL)
		{
			setPosition(OverlayPosition.DYNAMIC);
			setLayer(OverlayLayer.ABOVE_WIDGETS);
			setMovable(false);
		}
		else
		{
			// ABOVE_PLAYER and BELOW_PLAYER render cleanly in world space under UI widgets.
			setPosition(OverlayPosition.DYNAMIC);
			setLayer(OverlayLayer.UNDER_WIDGETS);
			setMovable(false);
		}
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		if (!config.enableInGameOverlay() || client.getGameState() != GameState.LOGGED_IN)
		{
			return null;
		}

		long nowMs = System.currentTimeMillis();
		if (!tracker.isVisible(
			nowMs,
			config.hideWhenInactive(),
			config.inactivityTimeout(),
			config.hideWhenReady()
		))
		{
			return null;
		}

		AlchemyOverlayPosition mode = config.overlayPosition();

		// Fixed Position uses RuneLite's managed overlay origin (supports Alt-drag + offsets).
		if (mode == AlchemyOverlayPosition.FIXED_POSITION)
		{
			return renderer.render(
				graphics,
				tracker,
				config,
				config.horizontalOffset(),
				config.verticalOffset(),
				nowMs
			);
		}

		Dimension measured = renderer.measure(graphics, tracker, config);
		if (measured.width <= 0 || measured.height <= 0)
		{
			return null;
		}

		Point anchor = computeDynamicOrigin(mode, measured);
		if (anchor == null)
		{
			return null;
		}

		int drawX = anchor.getX() + config.horizontalOffset();
		int drawY = anchor.getY() + config.verticalOffset();

		renderer.render(graphics, tracker, config, drawX, drawY, nowMs);
		return null;
	}

	@Nullable
	private Point computeDynamicOrigin(AlchemyOverlayPosition mode, Dimension size)
	{
		switch (mode)
		{
			case ABOVE_PLAYER:
				return computeAbovePlayerOrigin(size);
			case BELOW_PLAYER:
				return computeBelowPlayerOrigin(size);
			case NEAR_SPELL:
				return computeNearSpellOrigin(size);
			default:
				return null;
		}
	}

	@Nullable
	private Point computeAbovePlayerOrigin(Dimension size)
	{
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return null;
		}

		LocalPoint localPoint = player.getLocalLocation();
		if (localPoint == null || player.getWorldView() == null)
		{
			return null;
		}

		int zOffset = player.getLogicalHeight() + ABOVE_PLAYER_Z_PADDING;
		Point canvasPoint = Perspective.localToCanvas(
			client,
			localPoint,
			player.getWorldView().getPlane(),
			zOffset
		);
		if (canvasPoint == null)
		{
			return null;
		}

		int x = canvasPoint.getX() - size.width / 2;
		int y = canvasPoint.getY() - size.height - ABOVE_PLAYER_SCREEN_GAP;
		return new Point(x, y);
	}

	@Nullable
	private Point computeBelowPlayerOrigin(Dimension size)
	{
		Player player = client.getLocalPlayer();
		if (player == null)
		{
			return null;
		}

		LocalPoint localPoint = player.getLocalLocation();
		if (localPoint == null || player.getWorldView() == null)
		{
			return null;
		}

		Point canvasPoint = Perspective.localToCanvas(
			client,
			localPoint,
			player.getWorldView().getPlane(),
			0
		);
		if (canvasPoint == null)
		{
			return null;
		}

		int x = canvasPoint.getX() - size.width / 2;
		int y = canvasPoint.getY() + BELOW_PLAYER_SCREEN_GAP;
		return new Point(x, y);
	}

	@Nullable
	private Point computeNearSpellOrigin(Dimension size)
	{
		AlchemySpell spell = tracker.getActiveSpell();
		if (spell == null)
		{
			return null;
		}

		Widget spellWidget = client.getWidget(spell.getSpellWidgetId());
		if (spellWidget == null || spellWidget.isHidden())
		{
			return null;
		}

		Rectangle bounds = spellWidget.getBounds();
		if (bounds == null || bounds.width <= 0 || bounds.height <= 0)
		{
			return null;
		}

		// Position cleanly above the spell icon without covering or altering its click zone.
		int x = bounds.x + (bounds.width - size.width) / 2;
		int y = bounds.y - size.height - NEAR_SPELL_GAP;
		return new Point(x, y);
	}
}
