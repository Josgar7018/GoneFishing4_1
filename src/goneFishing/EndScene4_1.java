package goneFishing;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Base class for the endings (Sushi, Photos, Game Warden, Blackout).
 * Draws the title, the message, the money ledger for the trip, and
 * pop-ups for new achievements and new fish in your logbook.
 * Each ending draws its own scene.
 */
public abstract class EndScene4_1 extends GamePanel4_1 {

	private static final long serialVersionUID = 1L;

	private static final int TOAST_FRAMES = 150;
	protected static final Color GOOD = new Color(120, 240, 140);
	protected static final Color BAD = new Color(255, 110, 100);

	protected final Model4_1 model;
	protected final TripReport4_1 report;
	private final List<String[]> toasts = new ArrayList<>();
	private boolean done;

	protected EndScene4_1(View4_1 view, Model4_1 model, TripReport4_1 report)
	{
		super(view);
		this.model = model;
		this.report = report;
		if (report != null)
		{
			for (Species4_1 s : report.getNewSpecies())
			{
				toasts.add(new String[] { "NEW IN YOUR LOGBOOK", s.getDisplayName(), "fish" });
			}
			if (report.isNewBug())
			{
				toasts.add(new String[] { "NEW IN YOUR LOGBOOK", "California Spiny Lobster", "fish" });
			}
			for (Achievement4_1 a : report.getUnlocked())
			{
				toasts.add(new String[] { "ACHIEVEMENT UNLOCKED", a.getTitle(), "trophy" });
			}
		}
		add(buttonBar(new GameButton4_1("Continue (SPACE)", GREEN, e -> next())), BorderLayout.SOUTH);
	}

	private void next()
	{
		if (!done && view != null)
		{
			done = true;
			view.afterEnding(report);
		}
	}

	protected abstract void drawScene(Graphics2D g);

	protected abstract String title();

	protected abstract Color titleColor();

	protected abstract String[] lines();

	/** Sound played when the ending appears (null = none). */
	protected String startSound()
	{
		return null;
	}

	protected void updateScene()
	{
	}

	/** Endings whose art fills the bottom of the screen can turn the ledger off and draw their own. */
	protected boolean showLedger()
	{
		return true;
	}

	@Override
	public void start()
	{
		super.start();
		String s = startSound();
		if (s != null)
		{
			Sound4_1.play(s);
		}
		if (report != null && report.getSales() > 0)
		{
			Sound4_1.play("cash");
		}
	}

	@Override
	protected void update()
	{
		boolean space = controller.consume(KeyEvent.VK_SPACE);   // consume it every frame so a held SPACE from the dive is ignored
		if (controller.consume(KeyEvent.VK_ENTER) || (space && tick > 30))
		{
			next();
		}
		int t = (int) tick - 70;
		if (t >= 0 && t % TOAST_FRAMES == 0 && t / TOAST_FRAMES < toasts.size())
		{
			Sound4_1.play(toasts.get(t / TOAST_FRAMES)[2].equals("trophy") ? "achievement" : "keep");
		}
		updateScene();
	}

	@Override
	protected void draw(Graphics2D g)
	{
		drawScene(g);
		double pop = Math.min(1.0, tick / 18.0);
		int size = (int) Math.round(28 + 36 * pop);
		drawText(g, title(), centerX(), 92, size, titleColor());
		String[] lines = lines();
		for (int k = 0; k < lines.length; k++)
		{
			drawText(g, lines[k], centerX(), 138 + k * 30, 22, Color.WHITE);
		}
		if (showLedger() && report != null)
		{
			drawLedger(g, centerX(), getHeight() - 104, 660);
		}
		drawToasts(g);
	}

	/** The trip's money: sales, fines, bills, and your new balance. */
	protected void drawLedger(Graphics2D g, double cx, double bottom, int width)
	{
		List<TripReport4_1.Line> lines = report.getLines();
		int rows = Math.max(1, lines.size());
		int h = 22 + rows * 26 + 40;
		int x = (int) Math.round(cx - width / 2.0);
		int y = (int) Math.round(bottom - h);
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(new Color(6, 16, 34, 215));
		g2.fillRoundRect(x, y, width, h, 20, 20);
		g2.setStroke(new BasicStroke(2));
		g2.setColor(new Color(214, 170, 70, 200));
		g2.drawRoundRect(x, y, width, h, 20, 20);
		g2.dispose();
		int ty = y + 30;
		if (lines.isEmpty())
		{
			drawTextLeft(g, "Nothing to sell this time.", x + 20, ty, 18, new Color(200, 215, 235));
		}
		for (TripReport4_1.Line line : lines)
		{
			Color c = line.getTone() == TripReport4_1.Tone.GOOD ? GOOD : line.getTone() == TripReport4_1.Tone.BAD ? BAD
					: new Color(200, 215, 235);
			drawTextLeft(g, line.getLabel(), x + 20, ty, 18, c);
			if (line.getAmount() != 0)
			{
				drawTextRight(g, (line.getAmount() > 0 ? "+" : "") + TripReport4_1.money(line.getAmount()), x + width - 20, ty, 18, c);
			}
			ty += 26;
		}
		g.setColor(new Color(214, 170, 70, 160));
		g.fillRect(x + 16, ty - 14, width - 32, 2);
		drawTextLeft(g, "BANK  (day " + report.getDayAfter() + ")", x + 20, ty + 14, 20, Color.WHITE);
		drawTextRight(g, TripReport4_1.money(report.getMoneyAfter()), x + width - 20, ty + 14, 22, new Color(255, 226, 120));
		if (report.isNewBest() && tick / 15 % 2 == 0)
		{
			drawText(g, "BEST TRIP AT THIS SITE!", cx, y - 12, 18, new Color(255, 214, 84));
		}
	}

	/** New fish and achievements slide in at the top right, one at a time. */
	private void drawToasts(Graphics2D g)
	{
		int t = (int) tick - 70;
		if (t < 0)
		{
			return;
		}
		int i = t / TOAST_FRAMES;
		if (i >= toasts.size())
		{
			return;
		}
		int local = t % TOAST_FRAMES;
		double slide = Math.min(1, local / 14.0) * Math.min(1, (TOAST_FRAMES - local) / 14.0);
		int w = 420;
		int h = 84;
		int x = (int) Math.round(getWidth() - (w + 20) * slide);
		int y = 20;
		String[] toast = toasts.get(i);
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(new Color(10, 24, 50, 235));
		g2.fillRoundRect(x, y, w, h, 18, 18);
		g2.setStroke(new BasicStroke(3));
		g2.setColor(new Color(255, 214, 84));
		g2.drawRoundRect(x, y, w, h, 18, 18);
		g2.dispose();
		if (toast[2].equals("trophy"))
		{
			drawFit(g, Assets4_1.get("icon_trophy.png"), x + 46, y + h / 2.0, 60, 64);
		}
		else
		{
			Species4_1 match = null;
			for (Species4_1 s : Species4_1.values())
			{
				if (s.getDisplayName().equals(toast[1]))
				{
					match = s;
				}
			}
			if (match != null)
			{
				drawFit(g, match.image((int) (tick / 7) % Species4_1.FRAMES, true), x + 46, y + h / 2.0, 76, 50);
			}
			else
			{
				drawFit(g, Assets4_1.get("lobster_walk_0.png"), x + 46, y + h / 2.0, 70, 40);
			}
		}
		drawTextLeft(g, toast[0], x + 90, y + 32, 16, new Color(255, 214, 84));
		drawTextLeft(g, toast[1], x + 90, y + 62, 22, Color.WHITE);
	}

	public TripReport4_1 getReport()
	{
		return report;
	}
}
