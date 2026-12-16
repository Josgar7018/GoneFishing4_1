package goneFishing;

import java.awt.AlphaComposite;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * "The taxman": a blue shark that smells the fish on your stringer and swims
 * straight at you, from far away (small) to right in your face (huge).
 * Point your speargun at it (keep the crosshair on it) and it turns away.
 * Let it reach you and it steals your whole catch.
 */
public class SharkEntity4_1 extends Entity4_1 {

	public enum State { APPROACH, TURNING, LEAVING, BITING, GONE }

	public enum Event { NONE, TURNED, BIT }

	public static final int PUSH_FRAMES = 40;     // about 2/3 of a second of pointing at it
	private static final int TURN_FRAMES = 14;
	private static final int BITE_FRAMES = 40;

	private final double baseX;
	private final double baseY;
	private final double phase;
	private final int screenW;
	private State state = State.APPROACH;
	private double z;          // 0 = far away, 1 = in your face
	private int pointed;
	private int timer;
	private int age;
	private int leaveDir;
	private double leaveScale;

	public SharkEntity4_1(double x, double y, Random rng)
	{
		super(x, y, 0, 0, 0);
		this.baseX = x;
		this.baseY = y;
		this.phase = rng.nextDouble() * Math.PI * 2;
		this.screenW = GamePanel4_1.WIDTH;
	}

	@Override
	public void update()
	{
		update(false);
	}

	/** One frame. pointedAt = the crosshair is on the shark right now. */
	public Event update(boolean pointedAt)
	{
		age++;
		timer++;
		switch (state)
		{
			case APPROACH:
				z += (0.55 + 0.9 * z) / 330.0;
				double weave = 1 - z;
				double cx = baseX + Math.sin(phase + age * 0.03) * 70 * weave;
				x = cx + (screenW / 2.0 - cx) * z * z;
				y = baseY + Math.sin(phase + age * 0.05) * 24 * weave + z * 50;
				if (pointedAt)
				{
					pointed++;
				}
				else
				{
					pointed = Math.max(0, pointed - 2);
				}
				if (pointed >= PUSH_FRAMES)
				{
					startTurn();
					return Event.TURNED;
				}
				if (z >= 1)
				{
					z = 1;
					state = State.BITING;
					timer = 0;
					return Event.BIT;
				}
				break;
			case TURNING:
				if (timer >= TURN_FRAMES)
				{
					state = State.LEAVING;
					timer = 0;
				}
				break;
			case BITING:
				if (timer >= BITE_FRAMES)
				{
					leaveDir = x < screenW / 2.0 ? -1 : 1;
					leaveScale = 1.2;
					state = State.LEAVING;
					timer = 0;
				}
				break;
			case LEAVING:
				x += leaveDir * (5 + leaveScale * 3);
				y -= 0.6;
				leaveScale = Math.max(0.25, leaveScale * 0.985);
				if (timer > 150 || x < -500 || x > screenW + 500)
				{
					state = State.GONE;
				}
				break;
			default:
				break;
		}
		return Event.NONE;
	}

	/** Shot or poked with the spear: turns away right now. Returns true if it was coming at you. */
	public boolean pushAway()
	{
		if (state != State.APPROACH)
		{
			return false;
		}
		startTurn();
		return true;
	}

	private void startTurn()
	{
		state = State.TURNING;
		timer = 0;
		leaveDir = x < screenW / 2.0 ? -1 : 1;
		leaveScale = scale();
	}

	/** How big it's drawn: tiny far away, huge up close. */
	public double scale()
	{
		return 0.14 + 1.5 * Math.pow(z, 1.7);
	}

	private BufferedImage frontImage()
	{
		if (state == State.BITING)
		{
			return Assets4_1.frame("shark_bite", timer / 8 % 2);
		}
		return Assets4_1.frame("shark_front", age / 8 % 4);
	}

	/** Pixel-perfect: is (px, py) on the shark? Only while it's coming at you. */
	public boolean hitTest(double px, double py, double tol)
	{
		if (state != State.APPROACH)
		{
			return false;
		}
		BufferedImage img = frontImage();
		double s = scale();
		double w = img.getWidth() * s;
		double h = img.getHeight() * s;
		double left = x - w / 2;
		double top = y - h / 2;
		double[][] offsets = { { 0, 0 }, { tol, 0 }, { -tol, 0 }, { 0, tol }, { 0, -tol } };
		for (double[] o : offsets)
		{
			double qx = px + o[0];
			double qy = py + o[1];
			if (qx < left || qx >= left + w || qy < top || qy >= top + h)
			{
				continue;
			}
			int ix = (int) clamp((qx - left) / w * img.getWidth(), 0, img.getWidth() - 1);
			int iy = (int) clamp((qy - top) / h * img.getHeight(), 0, img.getHeight() - 1);
			if (((img.getRGB(ix, iy) >>> 24) & 0xff) > 40)
			{
				return true;
			}
		}
		return false;
	}

	@Override
	public void draw(Graphics2D g)
	{
		if (state == State.GONE)
		{
			return;
		}
		Composite old = g.getComposite();
		float alpha;
		if (state == State.LEAVING)
		{
			alpha = (float) clamp(1 - timer / 110.0, 0, 1);
		}
		else
		{
			alpha = (float) clamp(0.3 + z * 1.4, 0.3, 1);
		}
		g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
		if (state == State.LEAVING)
		{
			BufferedImage side = leaveDir > 0 ? Assets4_1.frame("shark_side", age / 5 % 6)
					: Assets4_1.flipped("shark_side_" + (age / 5 % 6) + ".png");
			double s = leaveScale * 0.9;
			int w = (int) (side.getWidth() * s);
			int h = (int) (side.getHeight() * s);
			g.drawImage(side, (int) (x - w / 2.0), (int) (y - h / 2.0), w, h, null);
		}
		else
		{
			BufferedImage img = frontImage();
			double s = scale();
			double sx = s;
			double shake = 0;
			if (state == State.TURNING)
			{
				sx = s * Math.max(0.1, Math.cos(timer / (double) TURN_FRAMES * Math.PI / 2));
			}
			else if (state == State.BITING)
			{
				s *= 1.12;
				sx = s;
				shake = Math.sin(timer * 1.7) * 10;
			}
			int w = (int) (img.getWidth() * sx);
			int h = (int) (img.getHeight() * s);
			g.drawImage(img, (int) (x - w / 2.0 + shake), (int) (y - h / 2.0), w, h, null);
		}
		g.setComposite(old);
	}

	public boolean isApproaching()
	{
		return state == State.APPROACH;
	}

	public boolean isGone()
	{
		return state == State.GONE;
	}

	public State getState()
	{
		return state;
	}

	public double getZ()
	{
		return z;
	}

	/** 0..1: how close you are to pushing it away. */
	public double getPushFraction()
	{
		return Math.min(1.0, pointed / (double) PUSH_FRAMES);
	}

	/** Test helper: jump the shark to a distance. */
	void setZ(double z)
	{
		this.z = z;
	}
}
