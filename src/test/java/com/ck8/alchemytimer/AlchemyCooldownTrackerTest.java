/*
 * Copyright (c) 2026, CK8
 * All rights reserved.
 */
package com.ck8.alchemytimer;

import org.junit.Before;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * Unit tests for {@link AlchemyCooldownTracker}.
 *
 * @author CK8
 */
public class AlchemyCooldownTrackerTest
{
	private AlchemyCooldownTracker tracker;

	@Before
	public void setUp()
	{
		tracker = new AlchemyCooldownTracker();
	}

	@Test
	public void highAlchemyProgressesAcrossFiveServerTicks()
	{
		long t0 = 1_000_000L;
		tracker.startCooldown(AlchemySpell.HIGH_ALCHEMY, 100, t0, "AnimationChanged", 713);

		// Cast packet arrives before Tick 0's GameTick — Tick 0 GameTick anchors elapsed = 0.
		assertFalse(tracker.onGameTick(100, t0 + 5));
		assertEquals(0, tracker.getElapsedTicks());
		assertEquals(5, tracker.getRemainingTicks());
		assertEquals(3.0, tracker.getRemainingSeconds(), 0.001);
		assertTrue(tracker.isOnCooldown());
		assertFalse(tracker.isReady());

		// Tick 1 -> 1 filled, 4 remaining
		assertFalse(tracker.onGameTick(101, t0 + 600));
		assertEquals(1, tracker.getElapsedTicks());
		assertEquals(4, tracker.getRemainingTicks());
		assertEquals(2.4, tracker.getRemainingSeconds(), 0.001);

		// Tick 2 -> 2 filled, 3 remaining
		assertFalse(tracker.onGameTick(102, t0 + 1200));
		assertEquals(2, tracker.getElapsedTicks());
		assertEquals(3, tracker.getRemainingTicks());
		assertEquals(1.8, tracker.getRemainingSeconds(), 0.001);

		// Tick 3 -> 3 filled, 2 remaining
		assertFalse(tracker.onGameTick(103, t0 + 1800));
		assertEquals(3, tracker.getElapsedTicks());
		assertEquals(2, tracker.getRemainingTicks());
		assertEquals(1.2, tracker.getRemainingSeconds(), 0.001);

		// Tick 4 -> 4 filled, 1 remaining
		assertFalse(tracker.onGameTick(104, t0 + 2400));
		assertEquals(4, tracker.getElapsedTicks());
		assertEquals(1, tracker.getRemainingTicks());
		assertEquals(0.6, tracker.getRemainingSeconds(), 0.001);

		// Tick 5 -> 5 filled, Ready! (returns true once on transition)
		assertTrue(tracker.onGameTick(105, t0 + 3000));
		assertEquals(5, tracker.getElapsedTicks());
		assertEquals(0, tracker.getRemainingTicks());
		assertEquals(0.0, tracker.getRemainingSeconds(), 0.001);
		assertTrue(tracker.isReady());
		assertFalse(tracker.isOnCooldown());

		// Subsequent ticks stay Ready and do NOT re-fire ready notification
		assertFalse(tracker.onGameTick(106, t0 + 3600));
		assertTrue(tracker.isReady());
		assertEquals(1, tracker.getHighAlchCount());
		assertEquals(0, tracker.getLowAlchCount());
	}

	@Test
	public void lowAlchemyProgressesAcrossThreeServerTicks()
	{
		long t0 = 2_000_000L;
		tracker.startCooldown(AlchemySpell.LOW_ALCHEMY, 50, t0, "GraphicChanged", 112);

		assertFalse(tracker.onGameTick(50, t0));
		assertEquals(3, tracker.getRemainingTicks());

		assertFalse(tracker.onGameTick(51, t0 + 600));
		assertEquals(2, tracker.getRemainingTicks());

		assertFalse(tracker.onGameTick(52, t0 + 1200));
		assertEquals(1, tracker.getRemainingTicks());

		assertTrue(tracker.onGameTick(53, t0 + 1800));
		assertEquals(0, tracker.getRemainingTicks());
		assertTrue(tracker.isReady());
		assertEquals(1, tracker.getLowAlchCount());
	}

	@Test
	public void visibilityRespectsInactivityTimeoutAndHideWhenReady()
	{
		long t0 = 5_000_000L;
		assertFalse(tracker.isVisible(t0, true, 10, false));

		tracker.startCooldown(AlchemySpell.HIGH_ALCHEMY, 10, t0, "AnimationChanged", 713);
		tracker.onGameTick(10, t0);

		// Visible during cooldown even if hideWhenReady is true
		assertTrue(tracker.isVisible(t0 + 600, true, 10, true));

		// Advance to Ready at t0 + 3000ms
		tracker.onGameTick(15, t0 + 3000);
		assertTrue(tracker.isReady());

		// With hideWhenReady=true, hides immediately on ready
		assertFalse(tracker.isVisible(t0 + 3000, true, 10, true));

		// With default settings (hideWhenInactive=true, timeout=10s, hideWhenReady=false)
		assertTrue(tracker.isVisible(t0 + 9999, true, 10, false));
		assertFalse(tracker.isVisible(t0 + 10000, true, 10, false));

		// With hideWhenInactive=false, stays visible indefinitely
		assertTrue(tracker.isVisible(t0 + 120_000, false, 10, false));
	}

	@Test
	public void resetCooldownClearsActiveStateButPreservesSessionCounts()
	{
		long t0 = 10_000L;
		tracker.startCooldown(AlchemySpell.HIGH_ALCHEMY, 200, t0, "AnimationChanged", 713);
		tracker.resetCooldown();

		assertNull(tracker.getActiveSpell());
		assertFalse(tracker.hasActiveState());
		assertEquals(0, tracker.getRemainingTicks());
		assertEquals(1, tracker.getHighAlchCount());

		tracker.resetSessionCounts();
		assertEquals(0, tracker.getTotalSessionCasts());
	}

	@Test
	public void handlesHighLatencyMultiTickCatchUp()
	{
		long t0 = 20_000L;
		tracker.startCooldown(AlchemySpell.HIGH_ALCHEMY, 300, t0, "AnimationChanged", 713);
		tracker.onGameTick(300, t0);

		// Simulate 2 ticks batched after lag spike (300 -> 303)
		assertFalse(tracker.onGameTick(303, t0 + 1800));
		assertEquals(3, tracker.getElapsedTicks());
		assertEquals(2, tracker.getRemainingTicks());

		// Catch up to ready at tick 305
		assertTrue(tracker.onGameTick(305, t0 + 3000));
		assertTrue(tracker.isReady());
	}
}
