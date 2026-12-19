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

import net.runelite.client.ui.ColorScheme;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.PluginPanel;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.GridLayout;
import java.util.Locale;

/**
 * Optional, lightweight side panel for Alchemy Timer.
 *
 * <p>Disabled by default and only registered in RuneLite's sidebar when the user
 * explicitly enables {@code Enable Side Panel} in plugin settings. All core in-game
 * features function completely independently of this panel.</p>
 *
 * @author CK8
 */
public class AlchemyTimerPanel extends PluginPanel
{
	private final AlchemyCooldownTracker tracker;

	private final JLabel statusLabel = new JLabel("Idle", SwingConstants.CENTER);
	private final JLabel spellLabel = new JLabel("None", SwingConstants.RIGHT);
	private final JLabel ticksLabel = new JLabel("-", SwingConstants.RIGHT);
	private final JLabel highCountLabel = new JLabel("0", SwingConstants.RIGHT);
	private final JLabel lowCountLabel = new JLabel("0", SwingConstants.RIGHT);
	private final JLabel totalCountLabel = new JLabel("0", SwingConstants.RIGHT);

	public AlchemyTimerPanel(AlchemyCooldownTracker tracker)
	{
		super(false);
		this.tracker = tracker;

		setLayout(new BorderLayout(0, 8));
		setBorder(new EmptyBorder(10, 10, 10, 10));
		setBackground(ColorScheme.DARK_GRAY_COLOR);

		JPanel content = new JPanel();
		content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
		content.setBackground(ColorScheme.DARK_GRAY_COLOR);

		// Header
		JLabel title = new JLabel("Alchemy Timer");
		title.setFont(FontManager.getRunescapeBoldFont().deriveFont(16f));
		title.setForeground(Color.WHITE);
		title.setAlignmentX(Component.LEFT_ALIGNMENT);

		JLabel subtitle = new JLabel("Developed by CK8");
		subtitle.setFont(FontManager.getRunescapeSmallFont());
		subtitle.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		subtitle.setAlignmentX(Component.LEFT_ALIGNMENT);

		content.add(title);
		content.add(Box.createRigidArea(new Dimension(0, 2)));
		content.add(subtitle);
		content.add(Box.createRigidArea(new Dimension(0, 12)));

		// Live Status Card
		JPanel statusCard = new JPanel(new BorderLayout());
		statusCard.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		statusCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		statusCard.setAlignmentX(Component.LEFT_ALIGNMENT);
		statusCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 48));

		statusLabel.setFont(FontManager.getRunescapeBoldFont().deriveFont(14f));
		statusLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
		statusCard.add(statusLabel, BorderLayout.CENTER);
		content.add(statusCard);
		content.add(Box.createRigidArea(new Dimension(0, 10)));

		// Details Card
		JPanel statsCard = new JPanel(new GridLayout(5, 2, 6, 6));
		statsCard.setBackground(ColorScheme.DARKER_GRAY_COLOR);
		statsCard.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
		statsCard.setAlignmentX(Component.LEFT_ALIGNMENT);
		statsCard.setMaximumSize(new Dimension(Integer.MAX_VALUE, 130));

		addRow(statsCard, "Active Spell:", spellLabel);
		addRow(statsCard, "Cooldown:", ticksLabel);
		addRow(statsCard, "High Alchemy:", highCountLabel);
		addRow(statsCard, "Low Alchemy:", lowCountLabel);
		addRow(statsCard, "Session Total:", totalCountLabel);

		content.add(statsCard);
		content.add(Box.createRigidArea(new Dimension(0, 10)));

		// Reset button
		JButton resetButton = new JButton("Reset Session Counts");
		resetButton.setFocusPainted(false);
		resetButton.setAlignmentX(Component.LEFT_ALIGNMENT);
		resetButton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
		resetButton.addActionListener(e ->
		{
			tracker.resetSessionCounts();
			refresh();
		});
		content.add(resetButton);

		add(content, BorderLayout.NORTH);
		refresh();
	}

	private void addRow(JPanel panel, String labelText, JLabel valueLabel)
	{
		JLabel key = new JLabel(labelText);
		key.setFont(FontManager.getRunescapeSmallFont());
		key.setForeground(ColorScheme.LIGHT_GRAY_COLOR);

		valueLabel.setFont(FontManager.getRunescapeSmallFont());
		valueLabel.setForeground(Color.WHITE);

		panel.add(key);
		panel.add(valueLabel);
	}

	/**
	 * Refreshes panel labels safely on the Swing EDT.
	 */
	public void refresh()
	{
		SwingUtilities.invokeLater(() ->
		{
			AlchemySpell spell = tracker.getActiveSpell();
			if (spell == null)
			{
				statusLabel.setText("Waiting for Cast");
				statusLabel.setForeground(ColorScheme.LIGHT_GRAY_COLOR);
				spellLabel.setText("None");
				ticksLabel.setText("-");
			}
			else if (tracker.isReady())
			{
				statusLabel.setText("READY");
				statusLabel.setForeground(ColorScheme.PROGRESS_COMPLETE_COLOR);
				spellLabel.setText(spell.getDisplayName());
				ticksLabel.setText("0t (0.0s)");
			}
			else
			{
				statusLabel.setText("COOLDOWN");
				statusLabel.setForeground(ColorScheme.PROGRESS_INPROGRESS_COLOR);
				spellLabel.setText(spell.getDisplayName());
				ticksLabel.setText(String.format(
					Locale.US,
					"%dt (%.1fs)",
					tracker.getRemainingTicks(),
					tracker.getRemainingSeconds()
				));
			}

			highCountLabel.setText(String.valueOf(tracker.getHighAlchCount()));
			lowCountLabel.setText(String.valueOf(tracker.getLowAlchCount()));
			totalCountLabel.setText(String.valueOf(tracker.getTotalSessionCasts()));
		});
	}
}
