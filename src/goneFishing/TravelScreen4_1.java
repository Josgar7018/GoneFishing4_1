package goneFishing;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;

/**
 * Getting there: drive the truck to a shore dive, ride the charter boat past
 * the Point Loma lighthouse, take the ferry across to Catalina (dolphins!),
 * or drive across the border and hop on a panga in Baja.
 */
public class TravelScreen4_1 extends GamePanel4_1 {

	private static final long serialVersionUID = 1L;

	private static final int DURATION = 300;   // 5 seconds
	private static final Color SKY_TOP = new Color(110, 186, 240);
	private static final Color SKY_LOW = new Color(214, 238, 252);
	private static final Color SEA = new Color(40, 120, 186);
	private static final Color SEA_DEEP = new Color(18, 70, 130);

	private final Trip4_1 trip;
	private final DiveSite4_1.Travel travel;
	private boolean done;

	public TravelScreen4_1(View4_1 view, Trip4_1 trip)
	{
		super(view);
		this.trip = trip;
		this.travel = trip.getSite().getTravel();
		add(buttonBar(new GameButton4_1("Skip", GRAY, e -> finish())), BorderLayout.SOUTH);
	}

	@Override
	public void start()
	{
		super.start();
		Sound4_1.play(travel == DiveSite4_1.Travel.FERRY ? "horn" : "engine");
	}

	private void finish()
	{
		if (!done)
		{
			done = true;
			if (view != null)
			{
				view.startDive();
			}
		}
	}

	@Override
	protected void update()
	{
		if (tick == DURATION / 2 && travel == DiveSite4_1.Travel.BAJA)
		{
			Sound4_1.play("engine");
		}
		if (tick >= DURATION || controller.consume(KeyEvent.VK_ENTER) || controller.consume(KeyEvent.VK_SPACE))
		{
			finish();
		}
	}

	private boolean night()
	{
		return trip.getTime() == DiveTime4_1.NIGHT;
	}

	@Override
	protected void draw(Graphics2D g)
	{
		boolean onRoad = travel == DiveSite4_1.Travel.TRUCK || (travel == DiveSite4_1.Travel.BAJA && tick < DURATION / 2);
		drawSky(g);
		if (onRoad)
		{
			drawRoad(g);
		}
		else
		{
			drawSea(g);
		}
		if (night())
		{
			g.setColor(new Color(6, 10, 40, 120));
			g.fillRect(0, 0, getWidth(), getHeight());
		}
		String caption;
		switch (travel)
		{
			case CHARTER:
				caption = "Charter boat out past the Point Loma lighthouse...";
				break;
			case FERRY:
				caption = "Ferry across the channel to Catalina Island...";
				break;
			case BAJA:
				caption = onRoad ? "Driving south across the border..." : "Panga ride out to Islas Todos Santos...";
				break;
			default:
				caption = "Driving to " + trip.getSite().getDisplayName() + "...";
				break;
		}
		g.setColor(new Color(0, 10, 25, 170));
		g.fillRoundRect((int) centerX() - 400, 28, 800, 74, 18, 18);
		drawText(g, caption, centerX(), 60, 24, Color.WHITE);
		drawText(g, trip.getSite().getDisplayName().toUpperCase() + "   " + trip.getMode().getDisplayName().toUpperCase() + "   "
				+ trip.getTime().getDisplayName().toUpperCase(), centerX(), 90, 16, new Color(255, 214, 84));
	}

	private void drawSky(Graphics2D g)
	{
		Color top = night() ? new Color(30, 30, 80) : SKY_TOP;
		Color low = night() ? new Color(240, 140, 90) : SKY_LOW;   // night trips leave at sunset
		g.setPaint(new GradientPaint(0, 0, top, 0, (float) (getHeight() * 0.5), low));
		g.fillRect(0, 0, getWidth(), (int) (getHeight() * 0.52));
		BufferedImage sun = Assets4_1.frame(night() ? "icon_moon" : "icon_sun", (int) (tick / 30 % 2));
		drawCentered(g, sun, getWidth() * 0.82, 110, 0.9);
		for (int k = 0; k < 3; k++)
		{
			double gx = (k * 420 + tick * 1.4) % (getWidth() + 200) - 100;
			drawCentered(g, Assets4_1.frame("gull", (int) ((tick / 10 + k) % 2)), gx, 150 + k * 40, 1.6);
		}
	}

	private void drawSea(Graphics2D g)
	{
		int horizon = (int) (getHeight() * 0.52);
		g.setPaint(new GradientPaint(0, horizon, SEA, 0, getHeight(), SEA_DEEP));
		g.fillRect(0, horizon, getWidth(), getHeight() - horizon);
		double p = Math.min(1, tick / (double) DURATION);
		if (travel == DiveSite4_1.Travel.CHARTER)
		{
			BufferedImage lh = Assets4_1.get("lighthouse.png");
			double lx = 160 - tick * 1.2;
			g.setColor(new Color(110, 100, 80));
			g.fillPolygon(new int[] { (int) lx - 200, (int) lx + 70, (int) lx + 120, (int) lx - 200 },
					new int[] { horizon - 70, horizon - 70, horizon + 4, horizon + 4 }, 4);
			drawCentered(g, lh, lx, horizon - 70 - lh.getHeight() * 0.6, 1.2);
		}
		else if (travel == DiveSite4_1.Travel.FERRY || travel == DiveSite4_1.Travel.BAJA)
		{
			double s = 1.2 + p * 2.2;
			drawCentered(g, Assets4_1.get("island.png"), getWidth() * 0.72, horizon - 60 * s / 2 + 8, s);
		}
		// wave stripes
		g.setStroke(new BasicStroke(3));
		for (int row = 0; row < 7; row++)
		{
			int y = horizon + 20 + row * 44;
			g.setColor(new Color(255, 255, 255, 50 + row * 12));
			for (int k = 0; k < 12; k++)
			{
				double x = (k * 160 - tick * (1.5 + row * 0.6)) % (getWidth() + 160);
				if (x < -160)
				{
					x += getWidth() + 160;
				}
				g.drawLine((int) x, y, (int) x + 50, y);
			}
		}
		g.setStroke(new BasicStroke(1));
		// dolphins jumping alongside
		if (travel != DiveSite4_1.Travel.TRUCK)
		{
			int jump = (int) (tick % 140);
			if (jump < 50)
			{
				double jx = getWidth() * 0.25 + jump * 7;
				double jy = horizon + 150 - Math.sin(jump / 50.0 * Math.PI) * 90;
				drawCentered(g, Assets4_1.frame("dolphin", Math.min(2, jump / 17)), jx, jy, 2.2);
			}
		}
		String boat = travel == DiveSite4_1.Travel.CHARTER ? "travel_charter.png"
				: travel == DiveSite4_1.Travel.FERRY ? "travel_ferry.png" : "travel_panga.png";
		double bob = Math.sin(tick * 0.08) * 6;
		double tilt = Math.sin(tick * 0.06) * 0.03;
		BufferedImage img = Assets4_1.get(boat);
		double scale = travel == DiveSite4_1.Travel.FERRY ? 1.25 : 1.3;
		drawRotated(g, img, centerX(), horizon + 150 + bob, scale, tilt);
		if (tick % 4 == 0)
		{
			spawnBubble(centerX() - img.getWidth() * scale / 2, horizon + 170, 0.4, horizon + 120);
		}
		drawBubbles(g);
	}

	private void drawRoad(Graphics2D g)
	{
		int horizon = (int) (getHeight() * 0.52);
		g.setPaint(new GradientPaint(0, horizon - 40, SEA, 0, horizon + 60, SEA_DEEP));
		g.fillRect(0, horizon - 40, getWidth(), 100);
		g.setColor(new Color(226, 206, 150));
		g.fillRect(0, horizon + 60, getWidth(), 40);
		g.setColor(new Color(60, 62, 70));
		g.fillRect(0, horizon + 100, getWidth(), getHeight() - horizon - 100);
		g.setColor(new Color(240, 220, 120));
		for (int k = 0; k < 10; k++)
		{
			double x = (k * 180 - tick * 9) % (getWidth() + 180);
			if (x < -180)
			{
				x += getWidth() + 180;
			}
			g.fillRect((int) x, horizon + 190, 90, 8);
		}
		// palms scroll past
		for (int k = 0; k < 5; k++)
		{
			double x = (k * 330 - tick * 6) % (getWidth() + 330);
			if (x < -200)
			{
				x += getWidth() + 330;
			}
			BufferedImage palm = Assets4_1.get("palm.png");
			drawCentered(g, palm, x, horizon + 100 - palm.getHeight() * 1.1 / 2, 1.1);
		}
		// border sign on the way to Baja
		if (travel == DiveSite4_1.Travel.BAJA)
		{
			double sx = getWidth() + 200 - tick * 8;
			if (sx > -300)
			{
				g.setColor(new Color(90, 90, 96));
				g.fillRect((int) sx - 4, horizon - 30, 8, 140);
				g.setColor(new Color(0, 110, 70));
				g.fillRoundRect((int) sx - 150, horizon - 110, 300, 84, 12, 12);
				drawText(g, "BIENVENIDOS A", sx, horizon - 78, 20, Color.WHITE);
				drawText(g, "MEXICO", sx, horizon - 46, 30, Color.WHITE);
			}
		}
		BufferedImage truck = Assets4_1.frame("travel_truck", (int) (tick / 3 % 4));
		double bounce = (tick / 6 % 2 == 0) ? 0 : 3;
		drawCentered(g, truck, centerX(), horizon + 150 + bounce, 1.6);
	}
}
