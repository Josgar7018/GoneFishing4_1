package goneFishing;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

/** One air bubble: rises, wobbles side to side, then pops. */
public class Bubble4_1 {

	private double x;
	private double y;
	private final double size;
	private final double popY;
	private final double phase;
	private final double rise;
	private int popTimer = -1;
	private boolean dead;

	/**
	 * @param size 0.3 (tiny) to about 1.2 (big)
	 * @param popY the bubble pops when it rises above this y
	 */
	public Bubble4_1(double x, double y, double size, double popY, double phase)
	{
		this.x = x;
		this.y = y;
		this.size = size;
		this.popY = popY;
		this.phase = phase;
		this.rise = 0.8 + size * 2.2;
	}

	public void update()
	{
		if (popTimer >= 0)
		{
			popTimer++;
			if (popTimer >= 12)
			{
				dead = true;
			}
			return;
		}
		y -= rise;
		x += Math.sin(phase + y * 0.04) * 0.7;
		if (y <= popY)
		{
			popTimer = 0;
		}
	}

	public void draw(Graphics2D g, long tick)
	{
		BufferedImage img;
		if (popTimer >= 0)
		{
			img = Assets4_1.frame("bubble_pop", Math.min(2, popTimer / 4));
		}
		else
		{
			img = Assets4_1.frame("bubble", (int) ((tick / 8 + (long) (phase * 10)) % 4));
		}
		int w = (int) Math.round(img.getWidth() * size);
		int h = (int) Math.round(img.getHeight() * size);
		g.drawImage(img, (int) Math.round(x - w / 2.0), (int) Math.round(y - h / 2.0), w, h, null);
	}

	public boolean isDead()
	{
		return dead;
	}
}
