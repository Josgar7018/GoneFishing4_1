package goneFishing;

import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JPanel;
import javax.swing.Timer;

/**
 * Base class for every screen. Each screen gets:
 *  - its own 60 FPS loop (a Swing Timer that stops when the screen closes),
 *  - keyboard input through the shared Controller4_1,
 *  - helpers that draw images and text CENTERED on the panel,
 *  - a bubble system.
 * Subclasses only write update() and draw().
 */
public abstract class GamePanel4_1 extends JPanel {

	private static final long serialVersionUID = 1L;

	public static final int WIDTH = 1344;
	public static final int HEIGHT = 768;
	public static final int FPS = 60;

	protected static final Random RNG = new Random();
	protected static final Color GREEN = new Color(46, 160, 90);
	protected static final Color BLUE = new Color(40, 110, 190);
	protected static final Color GRAY = new Color(90, 98, 112);
	protected static final Color RED = new Color(190, 52, 46);

	private static final Map<Integer, Font> FONTS = new HashMap<>();

	protected final View4_1 view;
	protected final Controller4_1 controller;
	private final Timer timer;
	private final List<Bubble4_1> bubbles = new ArrayList<>();
	protected long tick;

	protected GamePanel4_1(View4_1 view)
	{
		this.view = view;
		this.controller = view == null ? new Controller4_1() : view.getController();
		setPreferredSize(new Dimension(WIDTH, HEIGHT));
		setLayout(new BorderLayout());
		setBackground(Color.BLACK);
		setFocusable(true);
		setDoubleBuffered(true);
		addKeyListener(controller);
		timer = new Timer(1000 / FPS, e -> step());
		timer.setCoalesce(true);
	}

	/** Called when the screen is shown. */
	public void start()
	{
		tick = 0;
		controller.reset();
		timer.start();
		requestFocusInWindow();
	}

	/** Called when another screen replaces this one. */
	public void stop()
	{
		timer.stop();
	}

	/** One frame: update, move bubbles, redraw. */
	public void step()
	{
		tick++;
		if (controller.consume(KeyEvent.VK_M))
		{
			Sound4_1.toggleMute();
		}
		update();
		Iterator<Bubble4_1> it = bubbles.iterator();
		while (it.hasNext())
		{
			Bubble4_1 b = it.next();
			b.update();
			if (b.isDead())
			{
				it.remove();
			}
		}
		repaint();
	}

	protected abstract void update();

	protected abstract void draw(Graphics2D g);

	@Override
	protected final void paintComponent(Graphics g)
	{
		super.paintComponent(g);
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
		g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
		draw(g2);
		g2.dispose();
	}

	// ------------------------------------------------------------ layout helpers

	protected double centerX()
	{
		return getWidth() / 2.0;
	}

	protected double centerY()
	{
		return getHeight() / 2.0;
	}

	/** A row of buttons, centered at the bottom of the screen. */
	protected JPanel buttonBar(JButton... buttons)
	{
		JPanel bar = new JPanel(new FlowLayout(FlowLayout.CENTER, 24, 0));
		bar.setOpaque(false);
		bar.setBorder(BorderFactory.createEmptyBorder(0, 0, 26, 0));
		for (JButton b : buttons)
		{
			bar.add(b);
		}
		return bar;
	}

	// ------------------------------------------------------------ image helpers

	/** Draws an image with its CENTER at (cx, cy). */
	protected void drawCentered(Graphics2D g, Image img, double cx, double cy, double scale)
	{
		int w = (int) Math.round(img.getWidth(null) * scale);
		int h = (int) Math.round(img.getHeight(null) * scale);
		g.drawImage(img, (int) Math.round(cx - w / 2.0), (int) Math.round(cy - h / 2.0), w, h, null);
	}

	/** Largest scale that fits the image inside maxW x maxH without stretching. */
	protected static double fitScale(Image img, double maxW, double maxH)
	{
		return Math.min(maxW / img.getWidth(null), maxH / img.getHeight(null));
	}

	/** Draws an image as big as fits in a maxW x maxH box centered at (cx, cy). */
	protected void drawFit(Graphics2D g, Image img, double cx, double cy, double maxW, double maxH)
	{
		drawCentered(g, img, cx, cy, fitScale(img, maxW, maxH));
	}

	/** Fills the whole panel with an image (cropping evenly if needed), centered. */
	protected void drawCover(Graphics2D g, Image img)
	{
		double s = Math.max(getWidth() / (double) img.getWidth(null), getHeight() / (double) img.getHeight(null));
		drawCentered(g, img, centerX(), centerY(), s);
	}

	protected void drawRotated(Graphics2D g, Image img, double cx, double cy, double scale, double angle)
	{
		AffineTransform old = g.getTransform();
		g.translate(cx, cy);
		g.rotate(angle);
		drawCentered(g, img, 0, 0, scale);
		g.setTransform(old);
	}

	protected void withAlpha(Graphics2D g, float alpha, Runnable drawing)
	{
		Composite old = g.getComposite();
		g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, Math.max(0f, Math.min(1f, alpha))));
		drawing.run();
		g.setComposite(old);
	}

	protected void dim(Graphics2D g, int alpha)
	{
		g.setColor(new Color(0, 0, 0, alpha));
		g.fillRect(0, 0, getWidth(), getHeight());
	}

	protected void gradient(Graphics2D g, Color top, Color bottom)
	{
		g.setPaint(new GradientPaint(0, 0, top, 0, getHeight(), bottom));
		g.fillRect(0, 0, getWidth(), getHeight());
	}

	/** Slowly drifting sun rays. */
	protected void drawLightRays(Graphics2D g, int alpha)
	{
		g.setColor(new Color(255, 255, 255, alpha));
		int w = getWidth();
		int h = getHeight();
		for (int k = 0; k < 6; k++)
		{
			double x = (k * 290 + tick * 0.25) % (w + 500) - 150;
			int[] xs = { (int) x, (int) x + 40, (int) x - 90, (int) x - 260 };
			int[] ys = { 0, 0, (int) (h * 0.9), (int) (h * 0.9) };
			g.fillPolygon(xs, ys, 4);
		}
	}

	/** Swaying kelp, anchored to the bottom of the screen. */
	protected void drawKelp(Graphics2D g, double x, double scale, int phase, float alpha)
	{
		BufferedImage k = Assets4_1.frame("kelp", (int) ((tick / 14 + phase) % 4));
		int w = (int) Math.round(k.getWidth() * scale);
		int h = (int) Math.round(k.getHeight() * scale);
		withAlpha(g, alpha, () -> g.drawImage(k, (int) Math.round(x - w / 2.0), getHeight() - h + 12, w, h, null));
	}

	// ------------------------------------------------------------ text helpers

	protected static Font font(int size)
	{
		return FONTS.computeIfAbsent(size, s -> new Font(Font.MONOSPACED, Font.BOLD, s));
	}

	/** Centered text with a drop shadow. y is the baseline. */
	protected void drawText(Graphics2D g, String text, double cx, double y, int size, Color color)
	{
		g.setFont(font(size));
		FontMetrics fm = g.getFontMetrics();
		int x = (int) Math.round(cx - fm.stringWidth(text) / 2.0);
		int shadow = Math.max(2, size / 12);
		g.setColor(new Color(0, 0, 0, Math.min(200, color.getAlpha())));
		g.drawString(text, x + shadow, (int) y + shadow);
		g.setColor(color);
		g.drawString(text, x, (int) y);
	}

	/** Left-aligned text with a drop shadow. */
	protected void drawTextLeft(Graphics2D g, String text, double x, double y, int size, Color color)
	{
		g.setFont(font(size));
		g.setColor(new Color(0, 0, 0, Math.min(200, color.getAlpha())));
		g.drawString(text, (int) x + 2, (int) y + 2);
		g.setColor(color);
		g.drawString(text, (int) x, (int) y);
	}

	protected void drawTextRight(Graphics2D g, String text, double rightX, double y, int size, Color color)
	{
		g.setFont(font(size));
		drawTextLeft(g, text, rightX - g.getFontMetrics().stringWidth(text), y, size, color);
	}

	protected static Color withAlpha(Color c, double alpha)
	{
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) Math.max(0, Math.min(255, alpha * 255)));
	}

	// ------------------------------------------------------------ bubbles

	protected void spawnBubble(double x, double y, double size, double popY)
	{
		bubbles.add(new Bubble4_1(x, y, size, popY, RNG.nextDouble() * Math.PI * 2));
	}

	protected void drawBubbles(Graphics2D g)
	{
		for (Bubble4_1 b : bubbles)
		{
			b.draw(g, tick);
		}
	}

	protected int bubbleCount()
	{
		return bubbles.size();
	}
}
