package goneFishing;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.ButtonModel;
import javax.swing.JButton;

/**
 * A rounded button that looks the same on Mac and Windows.
 * It can't take keyboard focus, so the arrow keys always go to the game.
 */
public class GameButton4_1 extends JButton {

	private static final long serialVersionUID = 1L;

	private final Color base;

	public GameButton4_1(String text, Color base, ActionListener action)
	{
		super(text);
		this.base = base;
		setFont(GamePanel4_1.font(22));
		setForeground(Color.WHITE);
		setFocusable(false);
		setFocusPainted(false);
		setContentAreaFilled(false);
		setBorderPainted(false);
		setOpaque(false);
		setRolloverEnabled(true);
		setBorder(BorderFactory.createEmptyBorder(12, 28, 12, 28));
		setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
		addActionListener(e -> Sound4_1.play("click"));
		if (action != null)
		{
			addActionListener(action);
		}
	}

	@Override
	public Dimension getPreferredSize()
	{
		FontMetrics fm = getFontMetrics(getFont());
		return new Dimension(fm.stringWidth(getText()) + 64, fm.getHeight() + 30);
	}

	@Override
	protected void paintComponent(Graphics g)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		ButtonModel m = getModel();
		Color fill = base;
		int press = 0;
		if (m.isPressed())
		{
			fill = base.darker();
			press = 2;
		}
		else if (m.isRollover())
		{
			fill = new Color(Math.min(255, base.getRed() + 30), Math.min(255, base.getGreen() + 30), Math.min(255, base.getBlue() + 30));
		}
		int w = getWidth() - 4;
		int h = getHeight() - 6;
		g2.setColor(new Color(0, 0, 0, 110));
		g2.fillRoundRect(3, 6, w, h, 18, 18);
		g2.setColor(fill);
		g2.fillRoundRect(0, press, w, h, 18, 18);
		g2.setColor(new Color(255, 255, 255, 80));
		g2.drawRoundRect(1, press + 1, w - 2, h - 2, 16, 16);
		g2.setFont(getFont());
		FontMetrics fm = g2.getFontMetrics();
		int tx = (w - fm.stringWidth(getText())) / 2;
		int ty = press + (h - fm.getHeight()) / 2 + fm.getAscent();
		g2.setColor(new Color(0, 0, 0, 120));
		g2.drawString(getText(), tx + 2, ty + 2);
		g2.setColor(getForeground());
		g2.drawString(getText(), tx, ty);
		g2.dispose();
	}
}
