package goneFishing;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/**
 * A swimming fish. Depth makes it look closer (bigger, brighter, faster) or
 * farther away. Collision is pixel-perfect: a hit only counts on the fish's
 * actual pixels, not the empty corners of its picture.
 */
public class FishEntity4_1 extends Entity4_1 {

	private final Species4_1 species;
	private final int direction;     // +1 swims right, -1 swims left
	private final double depth;      // 0.6 (far) .. 1.35 (close)
	private final double size;       // length in inches (bigger fish look a bit bigger)
	private final double baseY;
	private final double bobPhase;
	private int age;
	private boolean speared;
	private int spearedTimer;
	private double spearDX;
	private double spearDY;
	private double spearAngle;

	public FishEntity4_1(Species4_1 species, double x, double y, int direction, double depth, double speed, double bobPhase)
	{
		this(species, x, y, direction, depth, speed, bobPhase, species.getAvgSize());
	}

	public FishEntity4_1(Species4_1 species, double x, double y, int direction, double depth, double speed, double bobPhase,
			double size)
	{
		super(x, y, species.getScreenWidth() * depth * sizeScale(species, size), 0, speed);
		BufferedImage img = species.image(0, true);
		this.height = width * img.getHeight() / img.getWidth();
		this.species = species;
		this.direction = direction;
		this.depth = depth;
		this.size = size;
		this.baseY = y;
		this.bobPhase = bobPhase;
	}

	/** A fish 20% longer than average is drawn about 15% bigger (distance still fools you). */
	private static double sizeScale(Species4_1 species, double size)
	{
		return Math.max(0.75, Math.min(1.3, Math.pow(size / species.getAvgSize(), 0.8)));
	}

	@Override
	public void update()
	{
		age++;
		if (speared)
		{
			spearedTimer++;
			y -= 0.25;
			return;
		}
		x += speed * direction;
		y = baseY + Math.sin(bobPhase + age * 0.04) * 5 * depth;
	}

	private int frameIndex()
	{
		if (speared)
		{
			return (spearedTimer / 3) % Species4_1.FRAMES;   // thrashing
		}
		int delay = Math.max(4, (int) Math.round(9 - speed * 2));
		return (age / delay) % Species4_1.FRAMES;
	}

	public BufferedImage currentImage()
	{
		return species.image(frameIndex(), direction > 0);
	}

	@Override
	public void draw(Graphics2D g)
	{
		Composite old = g.getComposite();
		float alpha = (float) clamp(0.55 + 0.45 * (depth - 0.6) / 0.6, 0.55, 1.0);
		if (speared)
		{
			alpha *= (float) clamp(1 - (spearedTimer - 30) / 40.0, 0, 1);
		}
		if (alpha < 0.999f)
		{
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
		}
		int w = (int) Math.round(width);
		int h = (int) Math.round(height);
		g.drawImage(currentImage(), (int) Math.round(x - w / 2.0), (int) Math.round(y - h / 2.0), w, h, null);
		if (speared)
		{
			BufferedImage spear = Assets4_1.get("spear_fly.png");
			double s = 0.32 * depth;
			int sw = (int) Math.max(2, spear.getWidth() * s);
			int sh = (int) (spear.getHeight() * s);
			AffineTransform t = g.getTransform();
			g.translate(x + spearDX, y + spearDY);
			g.rotate(spearAngle);
			g.drawImage(spear, -sw / 2, -sh / 6, sw, sh, null);
			g.setTransform(t);
		}
		g.setComposite(old);
	}

	/** Pixel-perfect hit test with a small tolerance so near-misses on thin fins still count. */
	public boolean hitTest(double px, double py, double tolerance)
	{
		if (speared)
		{
			return false;
		}
		double[][] offsets = { { 0, 0 }, { tolerance, 0 }, { -tolerance, 0 }, { 0, tolerance }, { 0, -tolerance } };
		for (double[] o : offsets)
		{
			if (opaqueAt(px + o[0], py + o[1]))
			{
				return true;
			}
		}
		return false;
	}

	private boolean opaqueAt(double px, double py)
	{
		double left = x - width / 2;
		double top = y - height / 2;
		if (px < left || px >= left + width || py < top || py >= top + height)
		{
			return false;
		}
		BufferedImage img = currentImage();
		int ix = (int) clamp((px - left) / width * img.getWidth(), 0, img.getWidth() - 1);
		int iy = (int) clamp((py - top) / height * img.getHeight(), 0, img.getHeight() - 1);
		int alpha = (img.getRGB(ix, iy) >>> 24) & 0xff;
		return alpha > 40;
	}

	/** Called when the spear connects; the fish stops and the spear stays stuck in it. */
	public void spear(double hitX, double hitY, double angle)
	{
		speared = true;
		spearDX = hitX - x;
		spearDY = hitY - y;
		spearAngle = angle;
	}

	public boolean isGone(int screenWidth)
	{
		if (speared)
		{
			return spearedTimer > 70;
		}
		return direction > 0 ? x - width / 2 > screenWidth + 40 : x + width / 2 < -40;
	}

	public Species4_1 getSpecies()
	{
		return species;
	}

	public double getDepth()
	{
		return depth;
	}

	public double getSize()
	{
		return size;
	}

	public int getDirection()
	{
		return direction;
	}

	public boolean isSpeared()
	{
		return speared;
	}
}
