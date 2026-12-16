package goneFishing;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;

/**
 * The "dropping in" animation before the game: the camera follows the
 * diver head-first from the surface down to the reef.
 * AnimateDayTime4_1 and AnimateNightTime4_1 fill in the colors and lighting.
 */
public abstract class AnimateDive4_1 extends GamePanel4_1 {

	private static final long serialVersionUID = 1L;

	protected static final int DURATION = 240;   // 4 seconds

	private boolean done;

	protected AnimateDive4_1(View4_1 view)
	{
		super(view);
		add(buttonBar(new GameButton4_1("Skip", GRAY, e -> finish())), BorderLayout.SOUTH);
	}

	protected abstract Color skyTop();

	protected abstract Color skyBottom();

	protected abstract Color waterTop();

	protected abstract Color waterBottom();

	protected abstract String iconPrefix();

	protected abstract String caption();

	/** Lighting on top of the scene (sun rays, or darkness + dive light). */
	protected abstract void drawLighting(Graphics2D g, double diverX, double diverY, double surfaceY, double p);

	protected double progress()
	{
		return Math.min(1.0, tick / (double) DURATION);
	}

	private static double ease(double t)
	{
		return t * t * (3 - 2 * t);
	}

	private void finish()
	{
		if (!done)
		{
			done = true;
			if (view != null)
			{
				view.showGame();
			}
		}
	}

	protected double diverX()
	{
		return centerX() + Math.sin(tick * 0.03) * 20;
	}

	protected double diverY()
	{
		return centerY() - 40;
	}

	@Override
	protected void update()
	{
		if (tick % 7 == 0)
		{
			// little bubbles shed by the fins as the diver kicks down
			spawnBubble(diverX() + RNG.nextDouble() * 30 - 15, diverY() - 150, 0.25 + RNG.nextDouble() * 0.3, -40);
		}
		if (tick >= DURATION || controller.consume(KeyEvent.VK_ENTER) || controller.consume(KeyEvent.VK_SPACE))
		{
			finish();
		}
	}

	@Override
	protected void draw(Graphics2D g)
	{
		double p = ease(progress());
		int w = getWidth();
		int h = getHeight();
		double surfaceY = h * 0.30 - p * h * 0.9;

		if (surfaceY > 0)
		{
			g.setPaint(new GradientPaint(0, (float) (surfaceY - h * 0.3), skyTop(), 0, (float) surfaceY, skyBottom()));
			g.fillRect(0, 0, w, (int) Math.ceil(surfaceY));
			BufferedImage icon = Assets4_1.frame(iconPrefix(), (int) (tick / 30 % 2));
			drawCentered(g, icon, w * 0.78, surfaceY - h * 0.15, 1.2);
		}
		int waterTopY = (int) Math.max(0, surfaceY);
		g.setPaint(new GradientPaint(0, waterTopY, waterTop(), 0, h, waterBottom()));
		g.fillRect(0, waterTopY, w, h - waterTopY);
		if (surfaceY > -10)
		{
			Path2D wave = new Path2D.Double();
			for (int x = 0; x <= w; x += 8)
			{
				double y = surfaceY + Math.sin(x * 0.03 + tick * 0.1) * 4;
				if (x == 0)
				{
					wave.moveTo(x, y);
				}
				else
				{
					wave.lineTo(x, y);
				}
			}
			g.setStroke(new BasicStroke(4));
			g.setColor(new Color(255, 255, 255, 150));
			g.draw(wave);
			g.setStroke(new BasicStroke(1));
		}
		// the reef rises into view near the end
		if (p > 0.55)
		{
			float a = (float) ((p - 0.55) / 0.45);
			drawKelp(g, w * 0.12, 0.9, 0, a);
			drawKelp(g, w * 0.88, 0.95, 2, a);
		}

		drawLighting(g, diverX(), diverY(), surfaceY, p);
		BufferedImage diver = Assets4_1.frame("diver_swim", (int) (tick / 4 % 8));
		drawRotated(g, diver, diverX(), diverY(), 1.2, Math.PI / 2);   // head-first, straight down
		drawBubbles(g);

		drawTextRight(g, "DEPTH " + Math.round(p * 35) + " ft", w - 40, 60, 28, Color.WHITE);
		drawText(g, caption(), centerX(), h - 120, 24, Color.WHITE);
	}
}
