/*
 * Copyright (c) 2026, CK8
 * All rights reserved.
 */
package com.ck8.alchemytimer;

import net.runelite.client.RuneLite;
import net.runelite.client.externalplugins.ExternalPluginManager;

/**
 * Local development launcher for testing Alchemy Timer inside RuneLite in developer mode.
 *
 * @author CK8
 */
public class AlchemyTimerPluginTest
{
	@SuppressWarnings("unchecked")
	public static void main(String[] args) throws Exception
	{
		ExternalPluginManager.loadBuiltin(AlchemyTimerPlugin.class);
		RuneLite.main(args);
	}
}
