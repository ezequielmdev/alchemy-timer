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

import net.runelite.client.game.SpriteManager;
import net.runelite.client.ui.FontManager;

import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Stroke;
import java.awt.geom.Arc2D;
import java.awt.image.BufferedImage;
import java.util.Locale;

/**
 * Lightweight 2D renderer for all six Alchemy Timer display modes and optional decorations.
 *
 * <p>Designed to be ultra-compact, crisp, and allocation-minimal so rendering never impacts
 * game frame rate.</p>
 *
 * @author CK8
 */
@Singleton
public class AlchemyTickRenderer
{
	private static final int ICON_BASE_SIZE = 14;
	private static final int ELEMENT_GAP = 4;
	private static final int BG_PADDING_X = 4;
	private static final int BG_PADDING_Y = 3;
	private static final int BG_ARC = 6;
	private static final String READY_TEXT = "Ready!";

	private final SpriteManager spriteManager;

	@Inject
	public AlchemyTickRenderer(SpriteManager spriteManager)
	{
		this.spriteManager = spriteManager;
	}

	/**
	 * Computes the exact pixel dimensions of the indicator for the current tracker state and config.
	 *
	 * @param graphics graphics context for font measurement
	 * @param tracker  current cooldown tracker
	 * @param config   active plugin configuration
	 * @return measured width and height in pixels
	 */
	public Dimension measure(Graphics2D graphics, AlchemyCooldownTracker tracker, AlchemyTimerConfig config)
	{
		AlchemySpell spell = tracker.getActiveSpell();
		if (spell == null)
		{
			return new Dimension(0, 0);
		}

		double scale = config.overlayScale() / 100.0;
		AlchemyDisplayMode mode = config.displayMode();

		Font mainFont = getScaledFont(scale, false);
		FontMetrics mainFm = graphics.getFontMetrics(mainFont);

		Dimension primarySize = measurePrimary(mode, tracker, config, scale, mainFm);
		int contentWidth = primarySize.width;
		int contentHeight = primarySize.height;

		if (config.showSpellIcon())
		{
			int iconSize = scaledInt(ICON_BASE_SIZE, scale, 10);
			contentWidth += iconSize + ELEMENT_GAP;
			contentHeight = Math.max(contentHeight, iconSize);
		}

		String suffixText = getSuffixText(mode, tracker, config);
		if (suffixText != null)
		{
			contentWidth += ELEMENT_GAP + mainFm.stringWidth(suffixText);
			contentHeight = Math.max(contentHeight, mainFm.getAscent() + 1);
		}

		int totalWidth = contentWidth;
		int totalHeight = contentHeight;

		if (config.showBackground())
		{
			totalWidth += BG_PADDING_X * 2;
			totalHeight += BG_PADDING_Y * 2;
		}

		if (config.enableDebugMode() && config.showDebugInformation())
		{
			Font debugFont = FontManager.getRunescapeSmallFont();
			FontMetrics debugFm = graphics.getFontMetrics(debugFont);
			String debugLine = buildDebugLine(tracker);
			totalWidth = Math.max(totalWidth, debugFm.stringWidth(debugLine) + 4);
			totalHeight += debugFm.getHeight() + 2;
		}

		return new Dimension(totalWidth, totalHeight);
	}

	/**
	 * Renders the Alchemy Timer indicator at the specified top-left origin.
	 *
	 * @param graphics graphics context
	 * @param tracker  current cooldown tracker
	 * @param config   active plugin configuration
	 * @param originX  left screen coordinate
	 * @param originY  top screen coordinate
	 * @param nowMs    current wall-clock timestamp in milliseconds
	 * @return rendered bounding dimensions
	 */
	public Dimension render(
		Graphics2D graphics,
		AlchemyCooldownTracker tracker,
		AlchemyTimerConfig config,
		int originX,
		int originY,
		long nowMs
	)
	{
		AlchemySpell spell = tracker.getActiveSpell();
		if (spell == null)
		{
			return new Dimension(0, 0);
		}

		Dimension totalSize = measure(graphics, tracker, config);
		if (totalSize.width <= 0 || totalSize.height <= 0)
		{
			return totalSize;
		}

		double scale = config.overlayScale() / 100.0;
		float opacity = Math.max(0.1f, Math.min(1.0f, config.overlayOpacity() / 100.0f));

		Composite originalComposite = graphics.getComposite();
		Stroke originalStroke = graphics.getStroke();
		Font originalFont = graphics.getFont();
		Object originalAA = graphics.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		Object originalTextAA = graphics.getRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING);

		try
		{
			if (opacity < 0.999f)
			{
				graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, opacity));
			}

			AlchemyDisplayMode mode = config.displayMode();
			Font mainFont = getScaledFont(scale, false);
			FontMetrics mainFm = graphics.getFontMetrics(mainFont);
			Dimension primarySize = measurePrimary(mode, tracker, config, scale, mainFm);

			int iconSize = config.showSpellIcon() ? scaledInt(ICON_BASE_SIZE, scale, 10) : 0;
			String suffixText = getSuffixText(mode, tracker, config);
			int suffixWidth = suffixText != null ? mainFm.stringWidth(suffixText) : 0;

			int rowHeight = primarySize.height;
			if (iconSize > 0)
			{
				rowHeight = Math.max(rowHeight, iconSize);
			}
			if (suffixText != null)
			{
				rowHeight = Math.max(rowHeight, mainFm.getAscent() + 1);
			}

			int bgHeight = config.showBackground() ? rowHeight + BG_PADDING_Y * 2 : rowHeight;
			int rowWidth = primarySize.width
				+ (iconSize > 0 ? iconSize + ELEMENT_GAP : 0)
				+ (suffixText != null ? ELEMENT_GAP + suffixWidth : 0);
			int bgWidth = config.showBackground() ? rowWidth + BG_PADDING_X * 2 : rowWidth;

			int rowStartX = originX + (totalSize.width - bgWidth) / 2;

			if (config.showBackground())
			{
				graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				graphics.setColor(config.backgroundColor());
				graphics.fillRoundRect(rowStartX, originY, bgWidth, bgHeight, BG_ARC, BG_ARC);
			}

			int cursorX = rowStartX + (config.showBackground() ? BG_PADDING_X : 0);
			int contentTopY = originY + (config.showBackground() ? BG_PADDING_Y : 0);

			// Optional spell icon
			if (config.showSpellIcon())
			{
				BufferedImage sprite = spriteManager.getSprite(spell.getSpriteId(), 0);
				int iconY = contentTopY + (rowHeight - iconSize) / 2;
				if (sprite != null)
				{
					graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
					graphics.drawImage(sprite, cursorX, iconY, iconSize, iconSize, null);
				}
				cursorX += iconSize + ELEMENT_GAP;
			}

			// Primary indicator
			Color activeFillColor = resolveActiveColor(tracker, config, nowMs);
			int primaryY = contentTopY + (rowHeight - primarySize.height) / 2;
			renderPrimary(graphics, mode, tracker, config, cursorX, primaryY, primarySize, scale, mainFont, mainFm, activeFillColor);
			cursorX += primarySize.width;

			// Optional suffix text (tick counter or Ready! text)
			if (suffixText != null)
			{
				cursorX += ELEMENT_GAP;
				int textBaselineY = contentTopY + (rowHeight + mainFm.getAscent()) / 2 - 1;
				drawOutlinedText(graphics, mainFont, suffixText, cursorX, textBaselineY, activeFillColor);
			}

			// Optional ready pulse ring/highlight when flashWhenReady is explicitly enabled
			if (config.flashWhenReady() && config.enableVisualReadyIndicator())
			{
				float flashAlpha = tracker.getReadyFlashAlpha(nowMs);
				if (flashAlpha > 0f)
				{
					int a = Math.min(255, Math.round(flashAlpha * 180));
					graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
					graphics.setColor(new Color(255, 255, 255, a));
					graphics.setStroke(new BasicStroke(1.5f));
					graphics.drawRoundRect(rowStartX - 2, originY - 2, bgWidth + 4, bgHeight + 4, BG_ARC, BG_ARC);
				}
			}

			// Optional debug information line (only when both Debug Mode and Show Debug Info are enabled)
			if (config.enableDebugMode() && config.showDebugInformation())
			{
				Font debugFont = FontManager.getRunescapeSmallFont();
				FontMetrics debugFm = graphics.getFontMetrics(debugFont);
				String debugLine = buildDebugLine(tracker);
				int debugX = originX + (totalSize.width - debugFm.stringWidth(debugLine)) / 2;
				int debugY = originY + bgHeight + debugFm.getAscent() + 2;
				drawOutlinedText(graphics, debugFont, debugLine, debugX, debugY, Color.LIGHT_GRAY);
			}
		}
		finally
		{
			graphics.setComposite(originalComposite);
			graphics.setStroke(originalStroke);
			graphics.setFont(originalFont);
			if (originalAA != null)
			{
				graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, originalAA);
			}
			if (originalTextAA != null)
			{
				graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, originalTextAA);
			}
		}

		return totalSize;
	}

	private Dimension measurePrimary(
		AlchemyDisplayMode mode,
		AlchemyCooldownTracker tracker,
		AlchemyTimerConfig config,
		double scale,
		FontMetrics fm
	)
	{
		int totalTicks = tracker.getTotalTicks();
		int segW = scaledInt(config.segmentWidth(), scale, 2);
		int segH = scaledInt(config.segmentHeight(), scale, 2);
		int segGap = scaledInt(config.segmentSpacing(), scale, 0);

		switch (mode)
		{
			case TICK_SEGMENTS:
			{
				int width = totalTicks * segW + Math.max(0, totalTicks - 1) * segGap;
				return new Dimension(width, segH);
			}
			case PROGRESS_BAR:
			{
				int width = Math.max(24, totalTicks * segW + Math.max(0, totalTicks - 1) * segGap);
				int height = Math.max(5, segH + 1);
				return new Dimension(width, height);
			}
			case CIRCULAR_PROGRESS:
			{
				int diameter = Math.max(14, scaledInt(Math.max(16, config.segmentHeight() * 4), scale, 12));
				return new Dimension(diameter, diameter);
			}
			case MINIMAL_INDICATOR:
			{
				int size = Math.max(6, scaledInt(Math.max(8, config.segmentHeight() * 2), scale, 6));
				return new Dimension(size, size);
			}
			case TICK_COUNTDOWN:
			{
				String text = formatTickCountdown(tracker);
				return new Dimension(fm.stringWidth(text), fm.getAscent() + 2);
			}
			case SECONDS_COUNTDOWN:
			{
				String text = formatSecondsCountdown(tracker);
				return new Dimension(fm.stringWidth(text), fm.getAscent() + 2);
			}
			default:
				return new Dimension(0, 0);
		}
	}

	private void renderPrimary(
		Graphics2D g,
		AlchemyDisplayMode mode,
		AlchemyCooldownTracker tracker,
		AlchemyTimerConfig config,
		int x,
		int y,
		Dimension size,
		double scale,
		Font font,
		FontMetrics fm,
		Color activeColor
	)
	{
		switch (mode)
		{
			case TICK_SEGMENTS:
				renderTickSegments(g, tracker, config, x, y, scale, activeColor);
				break;
			case PROGRESS_BAR:
				renderProgressBar(g, tracker, config, x, y, size.width, size.height, activeColor);
				break;
			case CIRCULAR_PROGRESS:
				renderCircularProgress(g, tracker, config, x, y, size.width, activeColor);
				break;
			case MINIMAL_INDICATOR:
				renderMinimalIndicator(g, config, x, y, size.width, activeColor);
				break;
			case TICK_COUNTDOWN:
				drawOutlinedText(g, font, formatTickCountdown(tracker), x, y + fm.getAscent(), activeColor);
				break;
			case SECONDS_COUNTDOWN:
				drawOutlinedText(g, font, formatSecondsCountdown(tracker), x, y + fm.getAscent(), activeColor);
				break;
		}
	}

	private void renderTickSegments(
		Graphics2D g,
		AlchemyCooldownTracker tracker,
		AlchemyTimerConfig config,
		int startX,
		int y,
		double scale,
		Color activeColor
	)
	{
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

		int totalTicks = tracker.getTotalTicks();
		int filledTicks = tracker.getElapsedTicks();
		boolean ready = tracker.isReady();

		int segW = scaledInt(config.segmentWidth(), scale, 2);
		int segH = scaledInt(config.segmentHeight(), scale, 2);
		int segGap = scaledInt(config.segmentSpacing(), scale, 0);

		Color emptyColor = config.emptySegmentColor();
		Color borderColor = config.borderColor();

		for (int i = 0; i < totalTicks; i++)
		{
			int sx = startX + i * (segW + segGap);
			boolean filled = ready || i < filledTicks;

			g.setColor(filled ? activeColor : emptyColor);
			g.fillRect(sx, y, segW, segH);

			if (borderColor.getAlpha() > 0)
			{
				g.setColor(borderColor);
				g.drawRect(sx, y, segW - 1, segH - 1);
			}
		}
	}

	private void renderProgressBar(
		Graphics2D g,
		AlchemyCooldownTracker tracker,
		AlchemyTimerConfig config,
		int x,
		int y,
		int width,
		int height,
		Color activeColor
	)
	{
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

		g.setColor(config.emptySegmentColor());
		g.fillRect(x, y, width, height);

		int fillWidth = tracker.isReady()
			? width
			: (int) Math.round(width * tracker.getProgressRatio());

		if (fillWidth > 0)
		{
			g.setColor(activeColor);
			g.fillRect(x, y, fillWidth, height);
		}

		Color borderColor = config.borderColor();
		if (borderColor.getAlpha() > 0)
		{
			g.setColor(borderColor);
			g.drawRect(x, y, width - 1, height - 1);
		}
	}

	private void renderCircularProgress(
		Graphics2D g,
		AlchemyCooldownTracker tracker,
		AlchemyTimerConfig config,
		int x,
		int y,
		int diameter,
		Color activeColor
	)
	{
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		float strokeWidth = Math.max(2.0f, diameter / 6.0f);
		double pad = strokeWidth / 2.0 + 1.0;
		double arcSize = Math.max(4.0, diameter - pad * 2.0);

		// Subtle outer border ring for contrast
		Color borderColor = config.borderColor();
		if (borderColor.getAlpha() > 0)
		{
			g.setColor(borderColor);
			g.setStroke(new BasicStroke(strokeWidth + 2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
			g.draw(new Arc2D.Double(x + pad, y + pad, arcSize, arcSize, 0, 360, Arc2D.OPEN));
		}

		// Empty track
		g.setColor(config.emptySegmentColor());
		g.setStroke(new BasicStroke(strokeWidth, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		g.draw(new Arc2D.Double(x + pad, y + pad, arcSize, arcSize, 0, 360, Arc2D.OPEN));

		// Progress arc
		double extent = tracker.isReady() ? -360.0 : -360.0 * tracker.getProgressRatio();
		if (Math.abs(extent) > 0.1)
		{
			g.setColor(activeColor);
			g.draw(new Arc2D.Double(x + pad, y + pad, arcSize, arcSize, 90.0, extent, Arc2D.OPEN));
		}
	}

	private void renderMinimalIndicator(
		Graphics2D g,
		AlchemyTimerConfig config,
		int x,
		int y,
		int size,
		Color activeColor
	)
	{
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		g.setColor(activeColor);
		g.fillOval(x, y, size, size);

		Color borderColor = config.borderColor();
		if (borderColor.getAlpha() > 0)
		{
			g.setColor(borderColor);
			g.setStroke(new BasicStroke(1.0f));
			g.drawOval(x, y, size - 1, size - 1);
		}
	}

	private Color resolveActiveColor(AlchemyCooldownTracker tracker, AlchemyTimerConfig config, long nowMs)
	{
		boolean ready = tracker.isReady();
		Color base = (ready && config.enableVisualReadyIndicator())
			? config.readyColor()
			: config.cooldownColor();

		if (ready && config.flashWhenReady() && config.enableVisualReadyIndicator())
		{
			float flash = tracker.getReadyFlashAlpha(nowMs);
			if (flash > 0f)
			{
				int r = Math.min(255, (int) (base.getRed() + (255 - base.getRed()) * flash * 0.6f));
				int g = Math.min(255, (int) (base.getGreen() + (255 - base.getGreen()) * flash * 0.6f));
				int b = Math.min(255, (int) (base.getBlue() + (255 - base.getBlue()) * flash * 0.6f));
				return new Color(r, g, b, base.getAlpha());
			}
		}

		return base;
	}

	@Nullable
	private String getSuffixText(AlchemyDisplayMode mode, AlchemyCooldownTracker tracker, AlchemyTimerConfig config)
	{
		// Text-primary modes already render their countdown/ready text directly.
		if (mode == AlchemyDisplayMode.TICK_COUNTDOWN || mode == AlchemyDisplayMode.SECONDS_COUNTDOWN)
		{
			return null;
		}

		if (tracker.isReady())
		{
			return config.showReadyText() ? READY_TEXT : null;
		}

		if (config.showTickCounter())
		{
			return tracker.getRemainingTicks() + "t";
		}

		return null;
	}

	private String formatTickCountdown(AlchemyCooldownTracker tracker)
	{
		if (tracker.isReady())
		{
			return READY_TEXT;
		}
		return tracker.getRemainingTicks() + "t";
	}

	private String formatSecondsCountdown(AlchemyCooldownTracker tracker)
	{
		if (tracker.isReady())
		{
			return READY_TEXT;
		}
		return String.format(Locale.US, "%.1fs", tracker.getRemainingSeconds());
	}

	private String buildDebugLine(AlchemyCooldownTracker tracker)
	{
		AlchemySpell spell = tracker.getActiveSpell();
		String code = spell != null ? spell.getShortCode() : "-";
		return String.format(
			"%s %d/%dt | %s(%d) @t%d",
			code,
			tracker.getElapsedTicks(),
			tracker.getTotalTicks(),
			tracker.getLastDetectionSource(),
			tracker.getLastDetectedId(),
			tracker.getCastGameTick()
		);
	}

	private void drawOutlinedText(Graphics2D g, Font font, String text, int x, int y, Color color)
	{
		g.setFont(font);
		g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g.setColor(new Color(0, 0, 0, Math.min(220, color.getAlpha())));
		g.drawString(text, x + 1, y + 1);
		g.setColor(color);
		g.drawString(text, x, y);
	}

	private Font getScaledFont(double scale, boolean bold)
	{
		Font base = bold ? FontManager.getRunescapeBoldFont() : FontManager.getRunescapeSmallFont();
		if (Math.abs(scale - 1.0) < 0.05)
		{
			return base;
		}
		float newSize = Math.max(9.0f, (float) (base.getSize2D() * scale));
		return base.deriveFont(newSize);
	}

	private int scaledInt(int value, double scale, int min)
	{
		return Math.max(min, (int) Math.round(value * scale));
	}
}
