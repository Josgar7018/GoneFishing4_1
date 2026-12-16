package goneFishing;

import java.awt.Color;
import java.awt.Graphics2D;

/** Day version of the drop-in: bright sky, sun and sun rays. */
public class AnimateDayTime4_1 extends AnimateDive4_1 {

	private static final long serialVersionUID = 1L;

	public AnimateDayTime4_1(View4_1 view)
	{
		super(view);
	}

	@Override
	protected Color skyTop()
	{
		return new Color(110, 186, 240);
	}

	@Override
	protected Color skyBottom()
	{
		return new Color(204, 234, 252);
	}

	@Override
	protected Color waterTop()
	{
		return new Color(64, 176, 214);
	}

	@Override
	protected Color waterBottom()
	{
		return new Color(10, 54, 108);
	}

	@Override
	protected String iconPrefix()
	{
		return "icon_sun";
	}

	@Override
	protected String caption()
	{
		return "DROPPING IN...  clear water, the fish are fast.";
	}

	@Override
	protected void drawLighting(Graphics2D g, double diverX, double diverY, double surfaceY, double p)
	{
		drawLightRays(g, 16);
	}
}
