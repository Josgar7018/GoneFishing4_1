package goneFishing;

import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.geom.Area;
import java.awt.geom.Path2D;

/** Night version of the drop-in: moon, dark water and a dive-light beam. */
public class AnimateNightTime4_1 extends AnimateDive4_1 {

	private static final long serialVersionUID = 1L;

	public AnimateNightTime4_1(View4_1 view)
	{
		super(view);
	}

	@Override
	protected Color skyTop()
	{
		return new Color(6, 8, 26);
	}

	@Override
	protected Color skyBottom()
	{
		return new Color(30, 40, 84);
	}

	@Override
	protected Color waterTop()
	{
		return new Color(16, 44, 76);
	}

	@Override
	protected Color waterBottom()
	{
		return new Color(0, 4, 14);
	}

	@Override
	protected String iconPrefix()
	{
		return "icon_moon";
	}

	@Override
	protected String caption()
	{
		return "DROPPING IN...  lights on. Only shoot what you can see.";
	}

	@Override
	protected void drawLighting(Graphics2D g, double diverX, double diverY, double surfaceY, double p)
	{
		int w = getWidth();
		int h = getHeight();
		double headY = diverY + 110;
		Path2D cone = new Path2D.Double();
		cone.moveTo(diverX - 8, headY);
		cone.lineTo(diverX - 240, h + 20);
		cone.lineTo(diverX + 240, h + 20);
		cone.lineTo(diverX + 8, headY);
		cone.closePath();

		int top = (int) Math.max(0, surfaceY);
		Area dark = new Area(new Rectangle(0, top, w, h - top));
		dark.subtract(new Area(cone));
		g.setColor(new Color(0, 0, 10, (int) (110 + 120 * p)));
		g.fill(dark);
		g.setPaint(new GradientPaint((float) diverX, (float) headY, new Color(255, 255, 220, 70),
				(float) diverX, h, new Color(255, 255, 220, 0)));
		g.fill(cone);
	}
}
