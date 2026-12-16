package goneFishing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Path2D;
import java.awt.image.BufferedImage;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * You surfaced safely: your fish drop onto the sushi board and your lobsters
 * line up in front of it. No catch = ramen night.
 */
public class EndSceneSushi4_1 extends EndScene4_1 {

	private static final long serialVersionUID = 1L;

	public EndSceneSushi4_1(View4_1 view, Model4_1 model, TripReport4_1 report)
	{
		super(view, model, report);
	}

	@Override
	protected String startSound()
	{
		return model.getCaught().isEmpty() && model.getLobsterBag().isEmpty() ? null : "catch";
	}

	private static int nigiriFor(Species4_1 s)
	{
		switch (s)
		{
			case ROUND_STINGRAY:
			case YELLOWTAIL:
				return 1;
			case MORAY_EEL:
				return 2;
			case ELECTRIC_RAY:
			case HALIBUT:
				return 3;
			default:
				return 0;
		}
	}

	@Override
	protected void drawScene(Graphics2D g)
	{
		drawCover(g, Assets4_1.get("bg_table.png"));
		dim(g, 30);
		List<Species4_1> caught = model.getCaught();
		List<Double> bugs = model.getLobsterBag();
		if (caught.isEmpty() && bugs.isEmpty())
		{
			drawRamen(g);
			return;
		}
		if (caught.isEmpty())
		{
			// lobsters only: serve them on the board, nice and big
			double boardY = centerY() + 30;
			drawCentered(g, Assets4_1.get("sushi_board.png"), centerX(), boardY, 1.9);
			drawLobsters(g, bugs.size(), boardY - 55, 25, bugs.size() <= 3 ? 0.85 : 0.6);
			return;
		}
		double boardY = bugs.isEmpty() ? centerY() + 30 : centerY() - 40;
		drawBoard(g, caught, boardY);
		if (!bugs.isEmpty())
		{
			drawLobsters(g, bugs.size(), boardY + 138, 25 + caught.size() * 15, 0.5);
		}
	}

	private void drawBoard(Graphics2D g, List<Species4_1> caught, double boardY)
	{
		BufferedImage board = Assets4_1.get("sushi_board.png");
		double boardScale = 1.7;
		double boardW = board.getWidth() * boardScale;
		drawCentered(g, board, centerX(), boardY, boardScale);
		int n = Math.min(caught.size(), 8);
		double pieceScale = n <= 5 ? 1.3 : 1.0;
		double span = boardW * 0.72;
		double step = n > 1 ? span / (n - 1) : 0;
		double startX = centerX() - (n > 1 ? span / 2 : 0);
		double restY = boardY - 34;
		for (int i = 0; i < n; i++)
		{
			int appear = 25 + i * 15;
			if (tick < appear)
			{
				continue;
			}
			double t = Math.min(1.0, (tick - appear) / 16.0);
			double drop = 1 - (1 - t) * (1 - t);
			double y = restY - 260 * (1 - drop);
			drawCentered(g, Assets4_1.frame("nigiri", nigiriFor(caught.get(i))), startX + i * step, y, pieceScale);
		}
		drawRotated(g, Assets4_1.get("chopsticks.png"), centerX() + boardW * 0.38, boardY - 140 + Math.sin(tick * 0.05) * 6, 1.4, -0.25);
	}

	private void drawLobsters(Graphics2D g, int count, double y, int firstAppear, double scale)
	{
		BufferedImage cooked = Assets4_1.get("lobster_cooked.png");
		double w = cooked.getWidth() * scale;
		double step = Math.min(w * 0.85, 640.0 / Math.max(1, count - 1));
		double startX = centerX() - (count - 1) * step / 2;
		for (int i = 0; i < count; i++)
		{
			int appear = firstAppear + i * 12;
			if (tick < appear)
			{
				continue;
			}
			double t = Math.min(1.0, (tick - appear) / 14.0);
			double drop = 1 - (1 - t) * (1 - t);
			drawCentered(g, cooked, startX + i * step, y - 220 * (1 - drop), scale);
		}
	}

	private void drawRamen(Graphics2D g)
	{
		drawFit(g, Assets4_1.get("ramen_cup.png"), centerX(), centerY() + 30, 240, 270);
		g.setStroke(new BasicStroke(4));
		for (int k = 0; k < 3; k++)
		{
			double x0 = centerX() - 40 + k * 40;
			Path2D steam = new Path2D.Double();
			for (int i = 0; i <= 20; i++)
			{
				double y = centerY() - 105 - i * 4;
				double x = x0 + Math.sin(i * 0.5 + tick * 0.08 + k) * 8;
				if (i == 0)
				{
					steam.moveTo(x, y);
				}
				else
				{
					steam.lineTo(x, y);
				}
			}
			g.setColor(new Color(255, 255, 255, 90));
			g.draw(steam);
		}
		g.setStroke(new BasicStroke(1));
	}

	@Override
	protected String title()
	{
		boolean fish = !model.getCaught().isEmpty();
		boolean bugs = !model.getLobsterBag().isEmpty();
		if (fish && bugs)
		{
			return "SEAFOOD FEAST!";
		}
		if (bugs)
		{
			return model.getLobsterBag().size() >= Model4_1.LOBSTER_LIMIT ? "LIMIT!  LOBSTER DINNER" : "LOBSTER DINNER!";
		}
		if (fish)
		{
			return model.getCaught().size() >= 5 ? "BIG HAUL!  SUSHI NIGHT" : "SUSHI NIGHT!";
		}
		return "SKUNKED";
	}

	@Override
	protected Color titleColor()
	{
		return new Color(255, 222, 110);
	}

	@Override
	protected String[] lines()
	{
		List<Species4_1> caught = model.getCaught();
		int bugs = model.getLobsterBag().size();
		if (caught.isEmpty() && bugs == 0)
		{
			if (model.getStolenCount() > 0)
			{
				return new String[] { "The taxman ate your whole stringer.", "Next time, point your speargun at him." };
			}
			return new String[] { "You made it home safe, but empty-handed.", "Instant ramen it is." };
		}
		String haul = (caught.isEmpty() ? "" : caught.size() + (caught.size() == 1 ? " fish" : " fish"))
				+ (!caught.isEmpty() && bugs > 0 ? " and " : "")
				+ (bugs == 0 ? "" : bugs + (bugs == 1 ? " lobster" : " lobsters"));
		String second;
		if (model.isNoBagEnding())
		{
			second = "No lobster bag, so you swam it in by hand. Buy a bag!";
		}
		else if (caught.isEmpty())
		{
			second = "Every one measured and legal. Sold to the fish market.";
		}
		else
		{
			Set<String> names = new LinkedHashSet<>();
			for (Species4_1 s : caught)
			{
				names.add(s.getDisplayName().replace("California ", "").replace("Pacific ", ""));
			}
			second = "Fresh " + String.join(", ", names).toLowerCase() + " nigiri, sold to the sushi bar.";
		}
		return new String[] { "You made it home with " + haul + ".", second };
	}
}
