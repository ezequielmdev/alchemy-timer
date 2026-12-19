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

import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

import java.awt.Color;

/**
 * Configuration interface for the Alchemy Timer RuneLite plugin.
 *
 * @author CK8
 */
@ConfigGroup(AlchemyTimerConfig.GROUP)
public interface AlchemyTimerConfig extends Config
{
	String GROUP = "alchemytimer";

	// =========================================================================
	// Sections
	// =========================================================================

	@ConfigSection(
		name = "General",
		description = "Core tracking, visibility, and optional side panel settings.",
		position = 0
	)
	String generalSection = "general";

	@ConfigSection(
		name = "Display",
		description = "Visual mode, overlay position, sizing, and layout offsets.",
		position = 1
	)
	String displaySection = "display";

	@ConfigSection(
		name = "Colors",
		description = "Customize indicator colors for cooldown, ready, segments, borders, and background.",
		position = 2
	)
	String colorsSection = "colors";

	@ConfigSection(
		name = "Notifications",
		description = "Optional audio and visual ready notifications.",
		position = 3
	)
	String notificationsSection = "notifications";

	@ConfigSection(
		name = "Advanced",
		description = "Developer diagnostics and debug information.",
		position = 4,
		closedByDefault = true
	)
	String advancedSection = "advanced";

	// =========================================================================
	// General
	// =========================================================================

	@ConfigItem(
		keyName = "enableHighAlchemy",
		name = "Enable High Alchemy",
		description = "Track High Level Alchemy casts (3-tick ready window for tick-perfect consecutive casting).",
		section = generalSection,
		position = 0
	)
	default boolean enableHighAlchemy()
	{
		return true;
	}

	@ConfigItem(
		keyName = "enableLowAlchemy",
		name = "Enable Low Alchemy",
		description = "Track Low Level Alchemy casts (3-tick cooldown).",
		section = generalSection,
		position = 1
	)
	default boolean enableLowAlchemy()
	{
		return true;
	}

	@ConfigItem(
		keyName = "enableSidePanel",
		name = "Enable Side Panel",
		description = "Optionally add a compact status side panel to the RuneLite sidebar. Disabled by default.",
		section = generalSection,
		position = 2
	)
	default boolean enableSidePanel()
	{
		return false;
	}

	@ConfigItem(
		keyName = "enableInGameOverlay",
		name = "Enable In-Game Overlay",
		description = "Display the lightweight tick cooldown indicator directly in-game.",
		section = generalSection,
		position = 3
	)
	default boolean enableInGameOverlay()
	{
		return true;
	}

	@ConfigItem(
		keyName = "hideWhenInactive",
		name = "Hide When Inactive",
		description = "Automatically hide the overlay after no new valid Alchemy casts occur within the inactivity timeout.",
		section = generalSection,
		position = 4
	)
	default boolean hideWhenInactive()
	{
		return true;
	}

	@Range(min = 1, max = 300)
	@Units(Units.SECONDS)
	@ConfigItem(
		keyName = "inactivityTimeout",
		name = "Inactivity Timeout",
		description = "Seconds after the last valid cast before the overlay automatically hides.",
		section = generalSection,
		position = 5
	)
	default int inactivityTimeout()
	{
		return 10;
	}

	@ConfigItem(
		keyName = "hideWhenReady",
		name = "Hide When Ready",
		description = "Immediately hide the overlay as soon as the next Alchemy cast becomes available.",
		section = generalSection,
		position = 6
	)
	default boolean hideWhenReady()
	{
		return false;
	}

	// =========================================================================
	// Display
	// =========================================================================

	@ConfigItem(
		keyName = "displayMode",
		name = "Display Mode",
		description = "Choose how the Alchemy cooldown progress is rendered.",
		section = displaySection,
		position = 0
	)
	default AlchemyDisplayMode displayMode()
	{
		return AlchemyDisplayMode.TICK_SEGMENTS;
	}

	@ConfigItem(
		keyName = "overlayPosition",
		name = "Overlay Position",
		description = "Choose where the indicator is anchored on screen.",
		section = displaySection,
		position = 1
	)
	default AlchemyOverlayPosition overlayPosition()
	{
		return AlchemyOverlayPosition.ABOVE_PLAYER;
	}

	@ConfigItem(
		keyName = "showReadyText",
		name = "Show Ready Text",
		description = "Show a compact 'Ready!' label alongside graphical display modes when available.",
		section = displaySection,
		position = 2
	)
	default boolean showReadyText()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showSpellIcon",
		name = "Show Spell Icon",
		description = "Display a small High or Low Alchemy spell icon beside the indicator.",
		section = displaySection,
		position = 3
	)
	default boolean showSpellIcon()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showTickCounter",
		name = "Show Tick Counter",
		description = "Show remaining ticks (e.g. 3t) beside graphical display modes during cooldown.",
		section = displaySection,
		position = 4
	)
	default boolean showTickCounter()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showBackground",
		name = "Show Background",
		description = "Draw a subtle translucent backdrop behind the indicator.",
		section = displaySection,
		position = 5
	)
	default boolean showBackground()
	{
		return false;
	}

	@Range(min = 50, max = 250)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "overlayScale",
		name = "Overlay Scale",
		description = "Scale multiplier for the overlay size.",
		section = displaySection,
		position = 6
	)
	default int overlayScale()
	{
		return 100;
	}

	@Range(min = 10, max = 100)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "overlayOpacity",
		name = "Overlay Opacity",
		description = "Overall opacity of the in-game indicator.",
		section = displaySection,
		position = 7
	)
	default int overlayOpacity()
	{
		return 100;
	}

	@Range(min = -500, max = 500)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = "horizontalOffset",
		name = "Horizontal Offset",
		description = "Horizontal pixel offset applied to the indicator position.",
		section = displaySection,
		position = 8
	)
	default int horizontalOffset()
	{
		return 0;
	}

	@Range(min = -500, max = 500)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = "verticalOffset",
		name = "Vertical Offset",
		description = "Vertical pixel offset applied to the indicator position (negative moves up).",
		section = displaySection,
		position = 9
	)
	default int verticalOffset()
	{
		return 0;
	}

	@Range(min = 2, max = 30)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = "segmentWidth",
		name = "Segment Width",
		description = "Width of each individual game tick segment in pixels.",
		section = displaySection,
		position = 10
	)
	default int segmentWidth()
	{
		return 6;
	}

	@Range(min = 2, max = 20)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = "segmentHeight",
		name = "Segment Height",
		description = "Height of each individual game tick segment in pixels.",
		section = displaySection,
		position = 11
	)
	default int segmentHeight()
	{
		return 4;
	}

	@Range(min = 0, max = 15)
	@Units(Units.PIXELS)
	@ConfigItem(
		keyName = "segmentSpacing",
		name = "Segment Spacing",
		description = "Horizontal spacing between tick segments in pixels.",
		section = displaySection,
		position = 12
	)
	default int segmentSpacing()
	{
		return 2;
	}

	// =========================================================================
	// Colors
	// =========================================================================

	@Alpha
	@ConfigItem(
		keyName = "cooldownColor",
		name = "Cooldown Color",
		description = "Color used for completed ticks while the spell is on cooldown.",
		section = colorsSection,
		position = 0
	)
	default Color cooldownColor()
	{
		return new Color(255, 204, 0, 235);
	}

	@Alpha
	@ConfigItem(
		keyName = "readyColor",
		name = "Ready Color",
		description = "Color used when the next Alchemy cast is available.",
		section = colorsSection,
		position = 1
	)
	default Color readyColor()
	{
		return new Color(46, 213, 115, 240);
	}

	@Alpha
	@ConfigItem(
		keyName = "emptySegmentColor",
		name = "Empty Segment Color",
		description = "Color used for remaining unfilled tick segments.",
		section = colorsSection,
		position = 2
	)
	default Color emptySegmentColor()
	{
		return new Color(40, 40, 40, 185);
	}

	@Alpha
	@ConfigItem(
		keyName = "borderColor",
		name = "Border Color",
		description = "Outline color drawn around segments and graphical indicators.",
		section = colorsSection,
		position = 3
	)
	default Color borderColor()
	{
		return new Color(0, 0, 0, 210);
	}

	@Alpha
	@ConfigItem(
		keyName = "backgroundColor",
		name = "Background Color",
		description = "Background color used when Show Background is enabled.",
		section = colorsSection,
		position = 4
	)
	default Color backgroundColor()
	{
		return new Color(20, 20, 20, 150);
	}

	// =========================================================================
	// Notifications
	// =========================================================================

	@ConfigItem(
		keyName = "enableSoundNotification",
		name = "Enable Sound Notification",
		description = "Play a subtle in-game sound effect on the tick Alchemy becomes available again.",
		section = notificationsSection,
		position = 0
	)
	default boolean enableSoundNotification()
	{
		return false;
	}

	@Range(min = 1, max = 100)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "soundVolume",
		name = "Sound Volume",
		description = "Volume percentage for the optional ready sound notification.",
		section = notificationsSection,
		position = 1
	)
	default int soundVolume()
	{
		return 50;
	}

	@ConfigItem(
		keyName = "flashWhenReady",
		name = "Flash When Ready",
		description = "Briefly pulse the indicator when transitioning from cooldown to ready.",
		section = notificationsSection,
		position = 2
	)
	default boolean flashWhenReady()
	{
		return false;
	}

	@ConfigItem(
		keyName = "enableVisualReadyIndicator",
		name = "Enable Visual Ready Indicator",
		description = "Highlight the indicator in the Ready Color when the next cast is available.",
		section = notificationsSection,
		position = 3
	)
	default boolean enableVisualReadyIndicator()
	{
		return true;
	}

	// =========================================================================
	// Advanced
	// =========================================================================

	@ConfigItem(
		keyName = "enableDebugMode",
		name = "Enable Debug Mode",
		description = "Enable diagnostic logging for cast detection and tick synchronization.",
		section = advancedSection,
		position = 0
	)
	default boolean enableDebugMode()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showDebugInformation",
		name = "Show Debug Information",
		description = "Render compact tick and cast detection diagnostics beneath the overlay (requires Debug Mode).",
		section = advancedSection,
		position = 1
	)
	default boolean showDebugInformation()
	{
		return false;
	}
}
