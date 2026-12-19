/*
 * Copyright (c) 2026, CK8
 * All rights reserved.
 */
package com.ck8.alchemytimer;

import net.runelite.client.game.SpriteManager;
import org.junit.Before;
import org.junit.Test;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Rendering smoke tests across all six {@link AlchemyDisplayMode} options.
 *
 * @author CK8
 */
public class AlchemyTickRendererTest
{
	private AlchemyTickRenderer renderer;
	private AlchemyCooldownTracker tracker;
	private AlchemyTimerConfig config;

	@Before
	public void setUp()
	{
		SpriteManager spriteManager = mock(SpriteManager.class);
		renderer = new AlchemyTickRenderer(spriteManager);
		tracker = new AlchemyCooldownTracker();

		config = mock(AlchemyTimerConfig.class);
		when(config.overlayScale()).thenReturn(100);
		when(config.overlayOpacity()).thenReturn(100);
		when(config.segmentWidth()).thenReturn(6);
		when(config.segmentHeight()).thenReturn(4);
		when(config.segmentSpacing()).thenReturn(2);
		when(config.cooldownColor()).thenReturn(new Color(255, 204, 0, 235));
		when(config.readyColor()).thenReturn(new Color(46, 213, 115, 240));
		when(config.emptySegmentColor()).thenReturn(new Color(40, 40, 40, 185));
		when(config.borderColor()).thenReturn(new Color(0, 0, 0, 210));
		when(config.backgroundColor()).thenReturn(new Color(20, 20, 20, 150));
		when(config.enableVisualReadyIndicator()).thenReturn(true);
		when(config.showBackground()).thenReturn(false);
		when(config.showSpellIcon()).thenReturn(false);
		when(config.showReadyText()).thenReturn(false);
		when(config.showTickCounter()).thenReturn(false);
		when(config.flashWhenReady()).thenReturn(false);
		when(config.enableDebugMode()).thenReturn(false);
		when(config.showDebugInformation()).thenReturn(false);
	}

	@Test
	public void rendersAllDisplayModesDuringCooldownAndReady()
	{
		BufferedImage canvas = new BufferedImage(200, 100, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = canvas.createGraphics();

		try
		{
			long t0 = 50_000L;
			tracker.startCooldown(AlchemySpell.HIGH_ALCHEMY, 10, t0, "AnimationChanged", 713);
			tracker.onGameTick(10, t0);
			tracker.onGameTick(12, t0 + 1200);

			for (AlchemyDisplayMode mode : AlchemyDisplayMode.values())
			{
				when(config.displayMode()).thenReturn(mode);
				Dimension cooldownSize = renderer.render(g, tracker, config, 20, 20, t0 + 1200);
				assertTrue("Cooldown width should be positive for " + mode, cooldownSize.width > 0);
				assertTrue("Cooldown height should be positive for " + mode, cooldownSize.height > 0);
			}

			tracker.onGameTick(15, t0 + 3000);
			for (AlchemyDisplayMode mode : AlchemyDisplayMode.values())
			{
				when(config.displayMode()).thenReturn(mode);
				Dimension readySize = renderer.render(g, tracker, config, 20, 20, t0 + 3000);
				assertTrue("Ready width should be positive for " + mode, readySize.width > 0);
				assertTrue("Ready height should be positive for " + mode, readySize.height > 0);
			}
		}
		finally
		{
			g.dispose();
		}
	}
}
