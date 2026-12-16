package goneFishing;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

/**
 * The dive light for night dives: a soft circle, everything else pitch black.
 * Its center can't leave the screen, so at most half the circle can go
 * off any edge.
 */
public class FlashLightEntity4_1 extends Entity4_1 {

	private final double radius;
	private final int screenW;
	private final int screenH;

	public FlashLightEntity4_1(double x, double y, double radius, double speed, int screenW, int screenH)
	{
		super(x, y, radius * 2, radius * 2, speed);
		this.radius = radius;
		this.screenW = screenW;
		this.screenH = screenH;
	}

	public void move(int dx, int dy)
	{
		if (dx == 0 && dy == 0)
		{
			return;
		}
		double len = Math.hypot(dx, dy);
		x = clamp(x + dx / len * speed, 0, screenW);
		y = clamp(y + dy / len * speed, 0, screenH);
	}

	@Override
	public void update()
	{
		// the light only moves when the player moves it
	}

	/** True if a point is inside the bright part of the circle. */
	public boolean isLit(double px, double py)
	{
		return Math.hypot(px - x, py - y) <= radius * 0.85;
	}

	/** The light itself is drawn by DisplayGame4_1 using the darkness image below. */
	@Override
	public void draw(Graphics2D g)
	{
	}

	/**
	 * Builds a black image (twice the screen size) with a soft round hole in
	 * the middle. Drawing it centered on the light makes everything else dark.
	 */
	public static BufferedImage buildDarkness(int w, int h, double radius)
	{
		return buildDarkness(w, h, radius, false);
	}

	/** dim = true: no dive light, just a faint glow where you look (super dark). */
	public static BufferedImage buildDarkness(int w, int h, double radius, boolean dim)
	{
		BufferedImage img = new BufferedImage(w * 2, h * 2, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		Color[] stops = dim
				? new Color[] { new Color(0, 0, 8, 150), new Color(0, 0, 8, 190), new Color(0, 0, 8, 235), new Color(0, 0, 8, 252) }
				: new Color[] { new Color(0, 0, 8, 0), new Color(0, 0, 8, 25), new Color(0, 0, 8, 190), new Color(0, 0, 8, 255) };
		g.setPaint(new RadialGradientPaint(new Point2D.Double(w, h), (float) radius,
				new float[] { 0f, 0.55f, 0.85f, 1f }, stops,
				MultipleGradientPaint.CycleMethod.NO_CYCLE));
		g.fillRect(0, 0, w * 2, h * 2);
		g.dispose();
		return img;
	}

	public double getRadius()
	{
		return radius;
	}
}
