package goneFishing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

/** Every achievement unlocked: you are the Ultimate Spearo. */
public class UltimateScreen4_1 extends GamePanel4_1 {

	private static final long serialVersionUID = 1L;

	private final SaveGame4_1 save;

	public UltimateScreen4_1(View4_1 view)
	{
		super(view);
		this.save = view == null ? SaveGame4_1.fresh() : view.getSave();
		add(buttonBar(new GameButton4_1("Keep Diving", GREEN, e -> { if (view != null) view.showMap(); })), BorderLayout.SOUTH);
	}

	@Override
	public void start()
	{
		super.start();
		Sound4_1.play("achievement");
	}

	@Override
	protected void update()
	{
		if (tick % 4 == 0)
		{
			spawnBubble(RNG.nextDouble() * getWidth(), getHeight() - 10, 0.4 + RNG.nextDouble() * 0.8, 20);
		}
		if (tick % 90 == 45)
		{
			Sound4_1.play("catch");
		}
		boolean space = controller.consume(KeyEvent.VK_SPACE);
		if ((controller.consume(KeyEvent.VK_ENTER) || (space && tick > 60)) && view != null)
		{
			view.showMap();
		}
	}

	@Override
	protected void draw(Graphics2D g)
	{
		gradient(g, new Color(20, 60, 120), new Color(4, 12, 30));
		drawLightRays(g, 18);
		// divers circling the trophy
		for (int k = 0; k < 3; k++)
		{
			double a = tick * 0.012 + k * Math.PI * 2 / 3;
			double x = centerX() + Math.cos(a) * 420;
			double y = centerY() + 10 + Math.sin(a) * 120;
			BufferedImage diver = Math.sin(a) < 0   // moving right
					? Assets4_1.frame("diver_swim", (int) (tick / 5 % 8))
					: Assets4_1.flipped("diver_swim_" + (tick / 5 % 8) + ".png");
			drawCentered(g, diver, x, y, 0.8);
		}
		drawBubbles(g);
		double pulse = 1 + 0.05 * Math.sin(tick * 0.08);
		drawCentered(g, Assets4_1.get("icon_trophy.png"), centerX(), centerY() + 10, 2.6 * pulse);
		double pop = Math.min(1, tick / 30.0);
		drawText(g, "ULTIMATE SPEARO", centerX(), 120, (int) (30 + 42 * pop), new Color(255, 214, 84));
		drawText(g, "You caught every fish, bought every piece of gear and dove every site.", centerX(), 172, 21, Color.WHITE);
		drawText(g, "DAY " + save.getDay() + "    TRIPS " + save.getTrips() + "    FISH " + save.getFishTotal() + "    BUGS "
				+ save.getBugsTotal() + "    EARNED " + TripReport4_1.money(save.getEarned()), centerX(), getHeight() - 150, 20,
				new Color(210, 230, 255));
		drawText(g, "One up, one down. Know your target. See you in the water.", centerX(), getHeight() - 120, 18,
				new Color(255, 226, 120));
	}
}
