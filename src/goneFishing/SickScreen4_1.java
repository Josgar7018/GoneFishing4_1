package goneFishing;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.geom.Path2D;

/**
 * You dove in dirty water during a rain advisory and got sick:
 * a doctor bill and two days in bed.
 */
public class SickScreen4_1 extends GamePanel4_1 {

	private static final long serialVersionUID = 1L;

	private final TripReport4_1 report;
	private boolean done;

	public SickScreen4_1(View4_1 view, TripReport4_1 report)
	{
		super(view);
		this.report = report;
		add(buttonBar(new GameButton4_1("Back to the Map", GREEN, e -> next())), BorderLayout.SOUTH);
	}

	private void next()
	{
		if (!done && view != null)
		{
			done = true;
			view.afterSick(report);
		}
	}

	@Override
	protected void update()
	{
		boolean space = controller.consume(KeyEvent.VK_SPACE);
		if (controller.consume(KeyEvent.VK_ENTER) || (space && tick > 30))
		{
			next();
		}
	}

	@Override
	protected void draw(Graphics2D g)
	{
		gradient(g, new Color(70, 84, 110), new Color(30, 36, 52));
		// window with rain
		int wx = (int) centerX() + 220;
		int wy = 170;
		g.setColor(new Color(60, 70, 90));
		g.fillRect(wx, wy, 260, 190);
		g.setColor(new Color(110, 130, 160));
		for (int k = 0; k < 40; k++)
		{
			int rx = wx + (k * 37) % 250 + 4;
			int ry = wy + (int) ((k * 53 + tick * 7) % 180) + 4;
			g.drawLine(rx, ry, rx - 3, ry + 10);
		}
		g.setColor(new Color(120, 82, 50));
		g.setStroke(new BasicStroke(8));
		g.drawRect(wx, wy, 260, 190);
		g.drawLine(wx + 130, wy, wx + 130, wy + 190);
		g.setStroke(new BasicStroke(1));
		// the sick diver
		double bx = centerX() - 160;
		double by = centerY() + 80;
		drawCentered(g, Assets4_1.frame("sick_bed", (int) (tick / 30 % 2)), bx, by, 1.0);
		g.setStroke(new BasicStroke(3));
		g.setColor(new Color(150, 200, 90, 180));
		for (int k = 0; k < 3; k++)
		{
			Path2D wave = new Path2D.Double();
			double x0 = bx - 170 + k * 26;
			for (int i = 0; i <= 16; i++)
			{
				double y = by - 90 - i * 5;
				double x = x0 + Math.sin(i * 0.6 + tick * 0.1 + k) * 7;
				if (i == 0)
				{
					wave.moveTo(x, y);
				}
				else
				{
					wave.lineTo(x, y);
				}
			}
			g.draw(wave);
		}
		g.setStroke(new BasicStroke(1));
		drawText(g, "SICK DAY", centerX(), 96, 64, new Color(170, 220, 110));
		drawText(g, "The ocean was full of runoff after the rain. You caught a stomach bug.", centerX(), 146, 20, Color.WHITE);
		int bill = report == null || report.getDoctor() == 0 ? SaveGame4_1.DOCTOR_BILL : report.getDoctor();
		drawText(g, "Doctor -$" + bill + "   and two days in bed.",
				centerX(), 178, 20, new Color(255, 160, 140));
		drawText(g, "San Diego County says: stay out of the ocean for 72 hours after rain.", centerX(), getHeight() - 160, 19,
				new Color(255, 226, 120));
		drawText(g, "Rain advisory? Take a boat trip, or wait it out.", centerX(), getHeight() - 132, 18, new Color(210, 230, 255));
	}
}
