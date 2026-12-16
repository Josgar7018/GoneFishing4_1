package goneFishing;

import java.awt.Color;
import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;

/**
 * You ran out of air. The diver sinks while the last breath escapes as
 * bubbles that wobble up and pop at the surface, and the view closes in.
 */
public class EndSceneBlackOut4_1 extends EndScene4_1 {

	private static final long serialVersionUID = 1L;

	private static final double SCALE = 1.5;
	private static final double HEAD_OFFSET = 120;   // pixels from sprite center to the diver's head

	public EndSceneBlackOut4_1(View4_1 view, Model4_1 model, TripReport4_1 report)
	{
		super(view, model, report);
	}

	private double diverX()
	{
		return centerX() + Math.sin(tick * 0.01) * 30;
	}

	private double diverY()
	{
		return getHeight() * 0.47 + Math.min(tick, 400) * 0.2;
	}

	private double diverAngle()
	{
		return 0.35 + Math.min(tick, 300) * 0.003;
	}

	@Override
	protected String startSound()
	{
		return "bubbles";
	}

	@Override
	protected void updateScene()
	{
		int every = tick < 60 ? 2 : tick < 160 ? 7 : tick < 260 ? 25 : 0;
		if (every > 0 && tick % every == 0)
		{
			double hx = diverX() + HEAD_OFFSET * Math.cos(diverAngle());
			double hy = diverY() + HEAD_OFFSET * Math.sin(diverAngle());
			int count = tick < 60 ? 2 : 1;
			for (int i = 0; i < count; i++)
			{
				spawnBubble(hx + RNG.nextDouble() * 16 - 8, hy - 10, 0.35 + RNG.nextDouble() * 0.8, 226);
			}
		}
	}

	@Override
	protected void drawScene(Graphics2D g)
	{
		gradient(g, new Color(8, 30, 58), Color.BLACK);
		BufferedImage diver = Assets4_1.frame("diver_limp", (int) (tick / 15 % 4));
		drawRotated(g, diver, diverX(), diverY(), SCALE, diverAngle());
		drawBubbles(g);
		double close = Math.min(1.0, tick / 300.0);
		float r = (float) (getWidth() * (0.75 - 0.35 * close));
		g.setPaint(new RadialGradientPaint(new Point2D.Double(diverX(), diverY()), r,
				new float[] { 0.35f, 1f }, new Color[] { new Color(0, 0, 0, 0), new Color(0, 0, 0, 235) },
				MultipleGradientPaint.CycleMethod.NO_CYCLE));
		g.fillRect(0, 0, getWidth(), getHeight());
	}

	@Override
	protected String title()
	{
		return "BLACKOUT";
	}

	@Override
	protected Color titleColor()
	{
		return new Color(235, 70, 64);
	}

	@Override
	protected String[] lines()
	{
		return new String[] {
			"You stayed down too long. Your buddy pulled you up, but the catch is gone.",
			"Shallow water blackout can hit without any warning.",
			"Watch your breath, go up early, and never dive alone."
		};
	}
}
