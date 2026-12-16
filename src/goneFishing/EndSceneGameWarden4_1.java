package goneFishing;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/**
 * Busted at the dock: the game warden checks your whole catch after the trip
 * and writes up every violation (protected species, short fish or lobster,
 * over a limit, speared lobster, no gauge or report card). Illegal animals
 * are seized, the fines add up, and he takes the gear you used.
 */
public class EndSceneGameWarden4_1 extends EndScene4_1 {

	private static final long serialVersionUID = 1L;

	public EndSceneGameWarden4_1(View4_1 view, Model4_1 model, TripReport4_1 report)
	{
		super(view, model, report);
	}

	@Override
	protected String startSound()
	{
		return "whistle";
	}

	private Species4_1 species()
	{
		return model.getIllegalCatch() == null ? Species4_1.GARIBALDI : model.getIllegalCatch();
	}

	private boolean lobsterCase()
	{
		return model.getViolation().isLobsterRule();
	}

	@Override
	protected void drawScene(Graphics2D g)
	{
		drawCover(g, Assets4_1.get("bg_dock.png"));
		BufferedImage warden = Assets4_1.frame("warden", (int) (tick / 12 % 4));
		double scale = 1.45;
		double wx = centerX() - 250;
		double feetY = getHeight() * 0.84;
		double wy = feetY - warden.getHeight() * scale / 2;
		drawCentered(g, warden, wx, wy, scale);
		if (tick < 70 && tick / 6 % 2 == 0)
		{
			drawText(g, "!", wx, wy - warden.getHeight() * scale / 2 - 10, 72, new Color(255, 70, 60));
		}

		// the citation slides in from the right
		double t = Math.max(0, Math.min(1, (tick - 25) / 28.0));
		double ease = 1 - (1 - t) * (1 - t) * (1 - t);
		double targetX = centerX() + 200;
		double x = getWidth() + 320 + (targetX - getWidth() - 320) * ease;
		double y = centerY() + 40;
		BufferedImage paper = Assets4_1.get("citation.png");
		AffineTransform old = g.getTransform();
		g.translate(x, y);
		g.rotate(0.05);
		drawCentered(g, paper, 0, 0, 1.0);
		double top = -paper.getHeight() / 2.0;
		Color ink = new Color(30, 40, 90);
		Color label = new Color(150, 30, 30);
		boolean mexico = model.getTrip().getSite().isMexico();
		java.util.List<Model4_1.Citation> list = model.getCitations();
		drawText(g, "CITATION", -4, top + 38, 24, Color.WHITE);
		drawTextLeft(g, list.size() == 1 ? "VIOLATION:" : list.size() + " VIOLATIONS:", -132, top + 82, 15, label);
		int shown = Math.min(4, list.size());
		for (int k = 0; k < shown; k++)
		{
			String line = list.get(k).headline(mexico);
			drawTextLeft(g, line.length() > 34 ? line.substring(0, 33) + "." : line, -132, top + 106 + k * 22, 13, ink);
		}
		if (list.size() > shown)
		{
			drawTextLeft(g, "...and " + (list.size() - shown) + " more", -132, top + 106 + shown * 22, 13, ink);
		}
		if (report != null)
		{
			drawTextLeft(g, "TOTAL FINE: " + TripReport4_1.money(report.getFine()), -132, top + 226, 18, label);
			if (!report.getConfiscated().isEmpty())
			{
				StringBuilder taken = new StringBuilder("TAKEN: ");
				for (int k = 0; k < report.getConfiscated().size(); k++)
				{
					taken.append(k > 0 ? ", " : "").append(report.getConfiscated().get(k).getDisplayName());
				}
				drawTextLeft(g, taken.toString(), -132, top + 252, 13, label);
			}
		}
		if (lobsterCase())
		{
			drawFit(g, Assets4_1.get("lobster_walk_0.png"), 0, top + 300, 140, 44);
		}
		else
		{
			drawFit(g, species().image(0, true), 0, top + 300, 150, 44);
		}
		drawTextLeft(g, "- Wildlife Officer", -40, top + 356, 14, ink);
		g.setTransform(old);

		// bank balance under the citation
		if (report != null && tick > 60)
		{
			drawTextRight(g, "BANK " + TripReport4_1.money(report.getMoneyAfter()), getWidth() - 30, getHeight() - 108, 22,
					new Color(255, 226, 120));
			if (report.getSales() > 0)
			{
				drawTextRight(g, "legal catch sold: +" + TripReport4_1.money(report.getSales()), getWidth() - 30, getHeight() - 136, 16,
						GOOD);
			}
		}
	}

	@Override
	protected boolean showLedger()
	{
		return false;   // the fine and confiscated gear are on the citation
	}

	@Override
	protected String title()
	{
		return "BUSTED!";
	}

	@Override
	protected Color titleColor()
	{
		return new Color(255, 86, 74);
	}

	@Override
	protected String[] lines()
	{
		String[] detail = detailLines();
		int n = model.getCitations().size();
		String first = model.getOutcome() == Model4_1.Outcome.BLACKOUT
				? "You blacked out, and your buddy had to report what you shot: " + n + (n == 1 ? " violation." : " violations.")
				: "The game warden checked your whole catch at the dock: " + n + (n == 1 ? " violation." : " violations.");
		return new String[] { first, detail[0] };
	}

	private String[] detailLines()
	{
		switch (model.getViolation())
		{
			case SHORT_LOBSTER:
				return new String[] {
					"That lobster measured " + Model4_1.inches(model.getViolationSize()) + " The minimum is 3-1/4 in.",
					"Measure every lobster, and let the short ones go."
				};
			case SPEARED_LOBSTER:
				return new String[] {
					"In California, divers can only take lobsters by hand.",
					"The warden took the spear you used."
				};
			case OVER_LOBSTER_LIMIT:
				return new String[] {
					"The limit is " + Model4_1.LOBSTER_LIMIT + " lobsters per person.",
					"Once your bag is full, head for the surface."
				};
			case NO_REPORT_CARD:
				return new String[] {
					"Anyone taking spiny lobster needs a Lobster Report Card.",
					"Buy one at the Dive Shop before you grab bugs."
				};
			case NO_GAUGE:
				return new String[] {
					"Lobster divers must carry a gauge and measure in the water.",
					"A $10 gauge would have saved you this fine."
				};
			case SHORT_FISH:
				return new String[] {
					species().getShortName() + " must be at least " + Species4_1.inches(species().getMinSize())
							+ " This one was " + Species4_1.inches(model.getViolationSize()),
					"Check the size before you pull the trigger. The warden took your gear."
				};
			case OVER_LIMIT:
				return new String[] {
					model.getTrip().getSite().isMexico() ? "Mexico's spearfishing limit is 5 fish per day."
							: "The daily limit for " + species().getShortName().toLowerCase() + " is " + species().getBagLimit() + ".",
					"Count your fish. The warden took your gear."
				};
			default:
				return new String[] {
					species().getDisplayName() + (species().isMammal() ? " is a protected marine mammal." : " is a protected species."),
					"Know your target before you pull the trigger."
				};
		}
	}
}
