/*
 * Copyright (c) 2026, CK8
 * All rights reserved.
 */
package com.ck8.alchemytimer;

import net.runelite.api.ActorSpotAnim;
import net.runelite.api.Client;
import net.runelite.api.IterableHashTable;
import net.runelite.api.Player;
import net.runelite.api.gameval.AnimationID;
import net.runelite.api.gameval.SpotanimID;
import org.junit.Before;
import org.junit.Test;

import java.util.Collections;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * Unit tests for {@link AlchemyCastDetector}.
 *
 * @author CK8
 */
public class AlchemyCastDetectorTest
{
	private Client client;
	private Player localPlayer;
	private Player otherPlayer;
	private AlchemyTimerConfig config;
	private AlchemyCooldownTracker tracker;
	private AlchemyCastDetector detector;

	@Before
	public void setUp()
	{
		client = mock(Client.class);
		localPlayer = mock(Player.class);
		otherPlayer = mock(Player.class);
		config = mock(AlchemyTimerConfig.class);

		when(client.getLocalPlayer()).thenReturn(localPlayer);
		when(config.enableHighAlchemy()).thenReturn(true);
		when(config.enableLowAlchemy()).thenReturn(true);
		when(config.enableDebugMode()).thenReturn(false);

		tracker = new AlchemyCooldownTracker();
		detector = new AlchemyCastDetector(client, config, tracker);
	}

	@Test
	public void detectsHighAlchemyViaAnimationAndDeduplicatesSameTickSpotAnim()
	{
		when(client.getTickCount()).thenReturn(100);
		when(localPlayer.getAnimation()).thenReturn(AnimationID.HUMAN_CASTHIGHLVLALCHEMY);

		assertTrue(detector.onAnimationChanged(localPlayer));
		assertEquals(AlchemySpell.HIGH_ALCHEMY, tracker.getActiveSpell());
		assertEquals(1, tracker.getHighAlchCount());

		// Same-tick GraphicChanged must be deduplicated AND cache the spotanim startCycle.
		mockSpotAnim(SpotanimID.HIGHLVLALCHEMY_CASTING, 4200);
		assertFalse(detector.onGraphicChanged(localPlayer));
		assertEquals(1, tracker.getHighAlchCount());

		// Later tick with the same still-active spotanim startCycle must also be ignored.
		when(client.getTickCount()).thenReturn(102);
		assertFalse(detector.onGraphicChanged(localPlayer));
		assertEquals(1, tracker.getHighAlchCount());
	}

	@Test
	public void ignoresOtherPlayersAndNonAlchemyAnimations()
	{
		when(client.getTickCount()).thenReturn(200);
		when(otherPlayer.getAnimation()).thenReturn(AnimationID.HUMAN_CASTHIGHLVLALCHEMY);

		assertFalse(detector.onAnimationChanged(otherPlayer));
		assertNull(tracker.getActiveSpell());

		when(localPlayer.getAnimation()).thenReturn(AnimationID.HUMAN_CASTSTRIKE);
		assertFalse(detector.onAnimationChanged(localPlayer));
		assertNull(tracker.getActiveSpell());
	}

	@Test
	public void detectsConsecutiveLowAlchemyCastsEveryThreeTicks()
	{
		when(client.getTickCount()).thenReturn(300);
		mockSpotAnim(SpotanimID.LOWLVLALCHEMY_CASTING, 9000);
		assertTrue(detector.onGraphicChanged(localPlayer));
		assertEquals(AlchemySpell.LOW_ALCHEMY, tracker.getActiveSpell());
		assertEquals(1, tracker.getLowAlchCount());

		// Next valid Low Alchemy cast 3 ticks later with new startCycle
		when(client.getTickCount()).thenReturn(303);
		mockSpotAnim(SpotanimID.LOWLVLALCHEMY_CASTING, 9090);
		assertTrue(detector.onGraphicChanged(localPlayer));
		assertEquals(2, tracker.getLowAlchCount());
	}

	@Test
	public void detectsFireCosmeticAndPohAlchemyVariants()
	{
		when(client.getTickCount()).thenReturn(400);
		when(localPlayer.getAnimation()).thenReturn(AnimationID.HUMAN_CASTHIGHLVLALCHEMY_FIRE);
		assertTrue(detector.onAnimationChanged(localPlayer));
		assertEquals(AlchemySpell.HIGH_ALCHEMY, tracker.getActiveSpell());

		when(client.getTickCount()).thenReturn(405);
		mockSpotAnim(SpotanimID.POH_LOWLVLALCHEMY_CASTING, 12000);
		assertTrue(detector.onGraphicChanged(localPlayer));
		assertEquals(AlchemySpell.LOW_ALCHEMY, tracker.getActiveSpell());
	}

	@Test
	public void respectsSpellEnableConfigFlags()
	{
		when(config.enableHighAlchemy()).thenReturn(false);
		when(client.getTickCount()).thenReturn(500);
		when(localPlayer.getAnimation()).thenReturn(AnimationID.HUMAN_CASTHIGHLVLALCHEMY);

		assertFalse(detector.onAnimationChanged(localPlayer));
		assertNull(tracker.getActiveSpell());
	}

	@SuppressWarnings("unchecked")
	private void mockSpotAnim(int id, int startCycle)
	{
		ActorSpotAnim spotAnim = mock(ActorSpotAnim.class);
		when(spotAnim.getId()).thenReturn(id);
		when(spotAnim.getStartCycle()).thenReturn(startCycle);

		IterableHashTable<ActorSpotAnim> table = mock(IterableHashTable.class);
		when(table.iterator()).thenAnswer(inv -> Collections.singletonList(spotAnim).iterator());
		when(localPlayer.getSpotAnims()).thenReturn(table);
	}
}
