package goneFishing;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * "Know your target" before every trip, built for the site you're going to:
 * site warnings first (dirty water, marine reserve, Mexican rules), then the
 * protected animals that live there, then the legal targets with their size
 * and bag limits, then lobster tips, the taxman and breath-hold safety.
 * The button says "Next Protected Fish" while more protected fish are coming.
 */
public class DisplayLesson4_1 extends GamePanel4_1 {

	private static final long serialVersionUID = 1L;

	private static final Color LIGHT = new Color(210, 230, 255);
	private static final Color RED_EDGE = new Color(226, 70, 60);
	private static final Color GREEN_EDGE = new Color(70, 200, 110);
	private static final Color ORANGE_EDGE = new Color(236, 150, 60);
	private static final Color YELLOW_EDGE = new Color(230, 190, 60);
	private static final Color BLUE_EDGE = new Color(70, 150, 230);

	private enum Special { NONE, LOBSTER, MEASURE, LIGHT, RESERVE, PHOTO, MEXICO, POLLUTION, SHARK, WAVES, BREATH }

	/** One lesson card: a species, or one of the special tip cards. */
	private static final class Card {
		private final Species4_1 species;
		private final Special special;

		Card(Species4_1 species, Special special)
		{
			this.species = species;
			this.special = special;
		}
	}

	private final Trip4_1 trip;
	private final List<Card> cards = new ArrayList<>();
	private final GameButton4_1 nextButton;
	private int index;

	public DisplayLesson4_1(View4_1 view)
	{
		this(view, view == null || view.getTrip() == null
				? Trip4_1.allGear(GameMode4_1.SPEARFISHING, Weapon4_1.SPEARGUN, DiveTime4_1.DAY) : view.getTrip());
	}

	public DisplayLesson4_1(View4_1 view, Trip4_1 trip)
	{
		super(view);
		this.trip = trip;
		DiveSite4_1 site = trip.getSite();
		GameMode4_1 mode = trip.getMode();
		if (trip.isPolluted())
		{
			cards.add(new Card(null, Special.POLLUTION));
		}
		if (mode == GameMode4_1.PHOTO)
		{
			cards.add(new Card(null, Special.RESERVE));
			cards.add(new Card(null, Special.PHOTO));
			for (Species4_1 s : site.getSpecies())
			{
				cards.add(new Card(s, Special.NONE));
			}
		}
		else
		{
			if (site.isMexico())
			{
				cards.add(new Card(null, Special.MEXICO));
			}
			if (mode == GameMode4_1.SPEARFISHING)
			{
				for (Species4_1 s : Species4_1.values())
				{
					if (s.isProtected() && !s.isMammal() && site.hasSpecies(s))
					{
						cards.add(new Card(s, Special.NONE));
					}
				}
				for (Species4_1 s : Species4_1.values())
				{
					if (s.isTarget() && site.hasSpecies(s))
					{
						cards.add(new Card(s, Special.NONE));
					}
				}
			}
			if (mode == GameMode4_1.LOBSTER || (trip.getTime() == DiveTime4_1.NIGHT && !site.isMexico()))
			{
				cards.add(new Card(null, Special.LOBSTER));
				cards.add(new Card(null, Special.MEASURE));
				cards.add(new Card(null, Special.LIGHT));
			}
			if (mode == GameMode4_1.SPEARFISHING)
			{
				cards.add(new Card(null, Special.SHARK));
				if (site.getTravel() == DiveSite4_1.Travel.TRUCK)
				{
					cards.add(new Card(null, Special.WAVES));
				}
			}
		}
		cards.add(new Card(null, Special.BREATH));
		nextButton = new GameButton4_1("Next Target >", BLUE, e -> change(1));
		add(buttonBar(
				new GameButton4_1("< Prev", GRAY, e -> change(-1)),
				nextButton,
				new GameButton4_1("Let's Go", GREEN, e -> go())), BorderLayout.SOUTH);
		updateButtonText();
	}

	private void change(int delta)
	{
		index = Math.floorMod(index + delta, cards.size());
		updateButtonText();
	}

	private void updateButtonText()
	{
		Card next = cards.get((index + 1) % cards.size());
		String text;
		if (next.species != null && next.species.isProtected() && trip.getMode() != GameMode4_1.PHOTO)
		{
			text = "Next Protected Fish >";
		}
		else if (next.species != null)
		{
			text = trip.getMode() == GameMode4_1.PHOTO ? "Next Animal >" : "Next Target >";
		}
		else
		{
			text = "Next Tip >";
		}
		if (!text.equals(nextButton.getText()))
		{
			nextButton.setText(text);
			revalidate();
		}
	}

	private void go()
	{
		if (view != null)
		{
			view.startTravel();
		}
	}

	@Override
	protected void update()
	{
		if (controller.consume(KeyEvent.VK_LEFT))
		{
			change(-1);
		}
		if (controller.consume(KeyEvent.VK_RIGHT))
		{
			change(1);
		}
		if (controller.consume(KeyEvent.VK_ENTER))
		{
			go();
		}
		if (tick % 30 == 0)
		{
			spawnBubble(RNG.nextDouble() * getWidth(), getHeight() - 20, 0.3 + RNG.nextDouble() * 0.5, 10);
		}
	}

	public void setIndex(int index)
	{
		this.index = Math.floorMod(index, cards.size());
		updateButtonText();
	}

	public int cardCount()
	{
		return cards.size();
	}

	public String nextButtonText()
	{
		return nextButton.getText();
	}

	/** Index of the first card for a species (or -1). */
	public int indexOf(Species4_1 s)
	{
		for (int i = 0; i < cards.size(); i++)
		{
			if (cards.get(i).species == s)
			{
				return i;
			}
		}
		return -1;
	}

	/** Index of the first tip card with this name (LOBSTER, RESERVE, MEXICO, SHARK, BREATH...), or -1. */
	public int indexOfTip(String name)
	{
		for (int i = 0; i < cards.size(); i++)
		{
			if (cards.get(i).special.name().equals(name))
			{
				return i;
			}
		}
		return -1;
	}

	@Override
	protected void draw(Graphics2D g)
	{
		DiveTime4_1 time = trip.getTime();
		drawCover(g, Assets4_1.get(time.getBackground()));
		if (time == DiveTime4_1.DAY)
		{
			drawLightRays(g, 12);
		}
		drawBubbles(g);
		dim(g, 110);

		Card card = cards.get(index);
		drawText(g, "KNOW YOUR TARGET", centerX(), 62, 40, Color.WHITE);
		drawText(g, trip.getSite().getDisplayName().toUpperCase() + "   " + (index + 1) + " / " + cards.size(), centerX(), 96, 18, LIGHT);

		Color edge;
		String name;
		String badge;
		String[] facts;
		BufferedImage img;
		int frame = (int) (tick / 7 % Species4_1.FRAMES);
		switch (card.special)
		{
			case LOBSTER:
				edge = GREEN_EDGE;
				name = "CALIFORNIA SPINY LOBSTER";
				badge = "LEGAL TARGET - HANDS ONLY";
				facts = new String[] {
					"Divers may only take them by hand:",
					"no spears, no hooks. Limit 7 per person.",
					"You need a Spiny Lobster Report Card + a gauge."
				};
				img = Assets4_1.frame("lobster_walk", frame % 4);
				break;
			case MEASURE:
				edge = ORANGE_EDGE;
				name = "HOW TO MEASURE";
				badge = "UNDER 3-1/4 IN.? LET IT GO";
				facts = new String[] {
					"Measure the carapace in the water: back of the",
					"eye socket to the back edge of the body shell.",
					"No bag? You can only carry one bug home."
				};
				img = Assets4_1.get("lobster_walk_0.png");
				break;
			case LIGHT:
				edge = YELLOW_EDGE;
				name = "SNEAK UP WITH YOUR LIGHT";
				badge = trip.hasFlashlight() ? "DON'T BLIND THEM" : "YOU HAVE NO DIVE LIGHT!";
				facts = new String[] {
					"Center of the beam: it freezes, then bolts in ~3 sec.",
					"Edge of the beam: it takes twice as long.",
					"Antennae twitching fast = grab now or lose it."
				};
				img = Assets4_1.frame("lobster_peek", (int) (tick / 9 % 4));
				break;
			case RESERVE:
				edge = BLUE_EDGE;
				name = "MARINE RESERVE";
				badge = "LOOK, DON'T TAKE";
				facts = new String[] {
					"La Jolla Cove is inside a State Marine Reserve.",
					"Taking anything is illegal: fish, lobster, even shells.",
					"Reserves let fish grow big. Bring a camera instead."
				};
				img = Species4_1.GARIBALDI.image(frame, true);
				break;
			case PHOTO:
				edge = BLUE_EDGE;
				name = "HOW TO SHOOT PHOTOS";
				badge = "HOLD SPACE, LET GO IN THE GREEN";
				facts = new String[] {
					"Frame animals in the brackets. Seals + more animals",
					"pay more, but never more than $" + Model4_1.PHOTO_CAP + " a photo.",
					Model4_1.PHOTO_SHOTS + " shots. Repeats of the same animal sell for half."
				};
				img = Assets4_1.get("gear_camera.png");
				break;
			case MEXICO:
				edge = ORANGE_EDGE;
				name = "MEXICAN RULES";
				badge = "LICENSE + FREEDIVE ONLY";
				facts = new String[] {
					"Spearfishing only while freediving. No scuba.",
					"Limit: 5 fish per day for underwater fishing.",
					"The license covers fish only: no lobsters."
				};
				img = Assets4_1.get("gear_mexico.png");
				break;
			case POLLUTION:
				edge = new Color(150, 120, 70);
				name = "RAIN ADVISORY";
				badge = "DIRTY WATER: YOU MAY GET SICK";
				facts = new String[] {
					"Rain washes street runoff into the ocean.",
					"San Diego County: stay out for 72 hours after rain.",
					"Sick = doctor bill + 2 days in bed. Boat trips are safer."
				};
				img = Assets4_1.frame("icon_rain", (int) (tick / 15 % 2));
				break;
			case SHARK:
				edge = RED_EDGE;
				name = "THE TAXMAN";
				badge = "POINT YOUR SPEARGUN AT HIM";
				facts = new String[] {
					"He smells your stringer and swims straight at you.",
					"Keep your crosshair on him and he turns away.",
					"Ignore him: he takes your catch, maybe your gun too."
				};
				img = Assets4_1.frame("shark_front", (int) (tick / 8 % 4));
				break;
			case WAVES:
				edge = ORANGE_EDGE;
				name = "SET WAVES";
				badge = trip.hasFloat() ? "YOUR GUN IS ON A FLOAT LINE" : "NO FLOAT LINE: HOLD ON TIGHT";
				facts = new String[] {
					"Big waves roll through while you breathe up.",
					"SPACE to duck dive under them. Get rolled and",
					"you can lose your gun (unless it's on a float line)."
				};
				img = Assets4_1.get("gear_float.png");
				break;
			case BREATH:
				edge = YELLOW_EDGE;
				name = "ONE BREATH AT A TIME";
				badge = trip.getBreathSeconds() + " SEC PER BREATH  x  " + trip.drops() + " DIVES";
				facts = new String[] {
					"Press E to go up for air BEFORE the bar runs out.",
					"Rest, then SPACE to drop. Rush it = a shorter dive.",
					"On the surface, Q = ask " + (trip.getSite().getTravel() == DiveSite4_1.Travel.CHARTER
							|| trip.getSite().getTravel() == DiveSite4_1.Travel.BAJA ? "the captain" : "your buddy") + " about sizes."
				};
				img = Assets4_1.frame("diver_swim", (int) (tick / 5 % 8));
				break;
			default:
				Species4_1 s = card.species;
				img = s.image(frame, true);
				name = s.getDisplayName().toUpperCase();
				facts = s.getFacts();
				if (trip.getMode() == GameMode4_1.PHOTO)
				{
					edge = BLUE_EDGE;
					badge = "PHOTO: UP TO ~$" + Math.min(Model4_1.PHOTO_CAP, Math.round(s.getPhotoValue() * 1.4)) + " A SHOT";
				}
				else if (s.isProtected())
				{
					edge = RED_EDGE;
					badge = "PROTECTED - DO NOT SHOOT";
				}
				else
				{
					edge = GREEN_EDGE;
					String size = s.getMinSize() > 0 ? "MIN " + Species4_1.inches(s.getMinSize()) : "NO SIZE LIMIT";
					String limit = trip.getSite().isMexico() ? "5 FISH TOTAL" : "LIMIT " + s.getBagLimit();
					badge = "LEGAL  " + size + "  " + limit + "  ~$" + s.getPrice();
				}
				break;
		}

		int w = 860;
		int h = 480;
		int x = (int) Math.round(centerX() - w / 2.0);
		int y = 124;
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(new Color(8, 22, 46, 220));
		g2.fillRoundRect(x, y, w, h, 30, 30);
		g2.setStroke(new BasicStroke(4));
		g2.setColor(edge);
		g2.drawRoundRect(x, y, w, h, 30, 30);
		g2.dispose();

		double scale = fitScale(img, 560, 200);
		if (card.special == Special.LIGHT)
		{
			drawBeamDiagram(g, centerX(), y + 140);
			scale = fitScale(img, 260, 150);
		}
		else if (card.special == Special.PHOTO || card.special == Special.MEXICO || card.special == Special.POLLUTION
				|| card.special == Special.WAVES)
		{
			scale = fitScale(img, 220, 180);
		}
		drawCentered(g, img, centerX(), y + 140, scale);
		if (card.special == Special.MEASURE)
		{
			drawMeasureArrow(g, img, scale, y + 140);
		}
		drawText(g, name, centerX(), y + 296, 36, Color.WHITE);

		g.setFont(font(20));
		int bw = g.getFontMetrics().stringWidth(badge) + 44;
		Graphics2D g3 = (Graphics2D) g.create();
		g3.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g3.setColor(edge);
		g3.fillRoundRect((int) Math.round(centerX() - bw / 2.0), y + 316, bw, 40, 20, 20);
		g3.dispose();
		drawText(g, badge, centerX(), y + 343, 20, Color.WHITE);

		for (int k = 0; k < facts.length; k++)
		{
			drawText(g, facts[k], centerX(), y + 394 + k * 28, 21, LIGHT);
		}
		drawText(g, "The warden checks your whole catch at the dock and fines every mistake. Always check current CDFW rules.",
				centerX(), y + h + 30, 15, new Color(180, 200, 230));
	}

	/** A dive-light circle placed so the lobster sits at the edge of the beam (the smart spot). */
	private void drawBeamDiagram(Graphics2D g, double lobsterX, double lobsterY)
	{
		double r = 122;
		double headX = lobsterX - 95;
		double cx = headX - r * 0.6;
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setPaint(new RadialGradientPaint(new Point2D.Double(cx, lobsterY), (float) r,
				new float[] { 0f, 0.5f, 0.7f, 1f },
				new Color[] { new Color(255, 250, 210, 120), new Color(255, 250, 210, 80), new Color(255, 250, 210, 40), new Color(255, 250, 210, 0) }));
		g2.fillOval((int) (cx - r), (int) (lobsterY - r), (int) (2 * r), (int) (2 * r));
		g2.setStroke(new BasicStroke(2, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[] { 8, 8 }, 0));
		g2.setColor(new Color(255, 120, 100, 200));
		g2.drawOval((int) (cx - r * 0.5), (int) (lobsterY - r * 0.5), (int) r, (int) r);
		g2.setColor(new Color(255, 214, 84, 220));
		g2.drawOval((int) (cx - r * 0.7), (int) (lobsterY - r * 0.7), (int) (r * 1.4), (int) (r * 1.4));
		g2.dispose();
		drawText(g, "CENTER:", cx, lobsterY - 4, 16, new Color(255, 150, 130));
		drawText(g, "bolts fast", cx, lobsterY + 16, 16, new Color(255, 150, 130));
		drawText(g, "EDGE: sneak up here", headX + 30, lobsterY + 108, 16, new Color(255, 214, 84));
	}

	/** Gold arrow over the lobster sprite from the eye socket back to the end of the shell. */
	private void drawMeasureArrow(Graphics2D g, BufferedImage img, double scale, double cy)
	{
		double left = centerX() - img.getWidth() * scale / 2;
		double top = cy - img.getHeight() * scale / 2;
		double px = 4 * scale;
		double eyeX = left + 59 * px;
		double shellX = left + 34 * px;
		double ay = top + 6 * px;
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(new Color(255, 214, 84));
		g2.setStroke(new BasicStroke(4));
		g2.drawLine((int) shellX, (int) ay, (int) eyeX, (int) ay);
		g2.drawLine((int) shellX, (int) ay - 12, (int) shellX, (int) ay + 12);
		g2.drawLine((int) eyeX, (int) ay - 12, (int) eyeX, (int) ay + 12);
		g2.dispose();
		drawText(g, "CARAPACE", (shellX + eyeX) / 2, ay - 14, 18, new Color(255, 214, 84));
	}
}
