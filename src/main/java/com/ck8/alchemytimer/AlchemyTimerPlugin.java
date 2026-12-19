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

import com.google.inject.Provides;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.Skill;
import net.runelite.api.SoundEffectVolume;
import net.runelite.api.gameval.SoundEffectID;
import net.runelite.api.events.AnimationChanged;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.GraphicChanged;
import net.runelite.api.events.StatChanged;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.ClientToolbar;
import net.runelite.client.ui.NavigationButton;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ImageUtil;

import javax.annotation.Nullable;
import javax.inject.Inject;
import java.awt.image.BufferedImage;

/**
 * Alchemy Timer — A lightweight RuneLite QoL plugin developed by CK8.
 *
 * <p>Displays a minimal, server-tick-synchronized in-game indicator showing exactly when
 * the player's next High Level Alchemy or Low Level Alchemy cast is available.</p>
 *
 * @author CK8
 */
@Slf4j
@PluginDescriptor(
	name = "Alchemy Timer",
	description = "A lightweight in-game tick indicator showing when your next High or Low Level Alchemy cast is available. Developed by CK8.",
	tags = {"alchemy", "alch", "magic", "ticks", "cooldown", "timer", "overlay", "qol"}
)
public class AlchemyTimerPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private AlchemyTimerConfig config;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ClientToolbar clientToolbar;

	@Inject
	private AlchemyCooldownTracker cooldownTracker;

	@Inject
	private AlchemyCastDetector castDetector;

	@Inject
	private AlchemyTimerOverlay overlay;

	@Nullable
	private AlchemyTimerPanel sidePanel;

	@Nullable
	private NavigationButton navButton;

	private int lastMagicXp = -1;

	@Provides
	AlchemyTimerConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(AlchemyTimerConfig.class);
	}

	@Override
	protected void startUp()
	{
		cooldownTracker.resetCooldown();
		castDetector.reset();
		lastMagicXp = -1;

		overlay.configureOverlayPlacement();
		overlayManager.add(overlay);

		updateSidePanelRegistration();

		if (config.enableDebugMode())
		{
			log.info("[Alchemy Timer] Plugin started (Author: CK8)");
		}
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		unregisterSidePanel();

		cooldownTracker.resetCooldown();
		castDetector.reset();
		lastMagicXp = -1;

		if (config.enableDebugMode())
		{
			log.info("[Alchemy Timer] Plugin stopped");
		}
	}

	@Subscribe
	public void onAnimationChanged(AnimationChanged event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		if (castDetector.onAnimationChanged(event.getActor()))
		{
			refreshSidePanelIfActive();
		}
	}

	@Subscribe
	public void onGraphicChanged(GraphicChanged event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		if (castDetector.onGraphicChanged(event.getActor()))
		{
			refreshSidePanelIfActive();
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		if (client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}

		boolean becameReady = cooldownTracker.onGameTick(
			client.getTickCount(),
			System.currentTimeMillis()
		);

		if (becameReady)
		{
			if (config.enableSoundNotification())
			{
				playReadySound();
			}

			if (config.enableDebugMode())
			{
				log.info(
					"[Alchemy Timer] Cooldown complete — Ready at tick {}",
					client.getTickCount()
				);
			}
		}

		if (cooldownTracker.hasActiveState())
		{
			refreshSidePanelIfActive();
		}
	}

	@Subscribe
	public void onStatChanged(StatChanged event)
	{
		if (event.getSkill() != Skill.MAGIC)
		{
			return;
		}

		int newXp = event.getXp();
		if (lastMagicXp >= 0 && config.enableDebugMode())
		{
			int xpDelta = newXp - lastMagicXp;
			if (xpDelta == AlchemySpell.HIGH_ALCHEMY.getBaseMagicXp()
				|| xpDelta == AlchemySpell.LOW_ALCHEMY.getBaseMagicXp())
			{
				log.debug(
					"[Alchemy Timer] Magic XP drop observed: +{} XP at tick {}",
					xpDelta, client.getTickCount()
				);
			}
		}
		lastMagicXp = newXp;
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOGIN_SCREEN
			|| state == GameState.HOPPING
			|| state == GameState.LOGGING_IN
			|| state == GameState.CONNECTION_LOST)
		{
			cooldownTracker.resetCooldown();
			castDetector.reset();
			lastMagicXp = -1;
			refreshSidePanelIfActive();
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!AlchemyTimerConfig.GROUP.equals(event.getGroup()))
		{
			return;
		}

		String key = event.getKey();
		if ("overlayPosition".equals(key))
		{
			// Re-register overlay so OverlayManager updates its layer bucket immediately.
			overlayManager.remove(overlay);
			overlay.configureOverlayPlacement();
			overlayManager.add(overlay);
		}
		else if ("enableSidePanel".equals(key))
		{
			updateSidePanelRegistration();
		}
		else if ("enableHighAlchemy".equals(key) && !config.enableHighAlchemy()
			&& cooldownTracker.getActiveSpell() == AlchemySpell.HIGH_ALCHEMY)
		{
			cooldownTracker.resetCooldown();
			refreshSidePanelIfActive();
		}
		else if ("enableLowAlchemy".equals(key) && !config.enableLowAlchemy()
			&& cooldownTracker.getActiveSpell() == AlchemySpell.LOW_ALCHEMY)
		{
			cooldownTracker.resetCooldown();
			refreshSidePanelIfActive();
		}
	}

	private void playReadySound()
	{
		int scaledVolume = Math.max(
			1,
			Math.min(
				SoundEffectVolume.HIGH,
				(int) Math.round(config.soundVolume() * (SoundEffectVolume.HIGH / 100.0))
			)
		);
		client.playSoundEffect(SoundEffectID.INTERFACE_SELECT1, scaledVolume);
	}

	private void updateSidePanelRegistration()
	{
		if (config.enableSidePanel())
		{
			registerSidePanel();
		}
		else
		{
			unregisterSidePanel();
		}
	}

	private void registerSidePanel()
	{
		if (navButton != null)
		{
			return;
		}

		sidePanel = new AlchemyTimerPanel(cooldownTracker);
		BufferedImage icon = ImageUtil.loadImageResource(getClass(), "/com/ck8/alchemytimer/icon.png");

		navButton = NavigationButton.builder()
			.tooltip("Alchemy Timer")
			.icon(icon)
			.priority(8)
			.panel(sidePanel)
			.build();

		// Register button without automatically opening the panel.
		clientToolbar.addNavigation(navButton);
	}

	private void unregisterSidePanel()
	{
		if (navButton != null)
		{
			clientToolbar.removeNavigation(navButton);
			navButton = null;
		}
		sidePanel = null;
	}

	private void refreshSidePanelIfActive()
	{
		if (sidePanel != null)
		{
			sidePanel.refresh();
		}
	}
}
