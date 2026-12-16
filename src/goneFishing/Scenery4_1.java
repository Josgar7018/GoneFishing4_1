package goneFishing;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * The background life of each dive site (pure decoration, no rules):
 *  - Mission Beach: sand bottom, and after rain: brown water and floating trash
 *  - Mission Bay Jetty: big boulders and boats roaring past overhead
 *  - La Jolla Cove: rocks and kayaks (the seals are real animals in the Model)
 *  - Point Loma: thick kelp and your charter boat anchored above you
 *  - Catalina: crystal-clear water and the ferry passing overhead
 *  - Baja: warm water, rocks and your panga anchored above you
 */
public class Scenery4_1 {

	/** Something passing on the surface above you. */
	private static final class Boat {
		private final String image;
		private final int dir;
		private final double speed;
		private double x;

		Boat(String image, int dir, double speed, double x)
		{
			this.image = image;
			this.dir = dir;
			this.speed = speed;
			this.x = x;
		}
	}

	/** A piece of trash drifting in dirty water. */
	private static final class Trash {
		private final int type;      // 0 bag, 1 bottle, 2 can
		private final double depth;
		private final double vx;
		private final double phase;
		private double x;
		private double y;

		Trash(int type, double x, double y, double depth, double vx, double phase)
		{
			this.type = type;
			this.x = x;
			this.y = y;
			this.depth = depth;
			this.vx = vx;
			this.phase = phase;
		}
	}

	private static final double SURFACE_Y = -14;   // the hull's waterline sits just above the top edge

	private final DiveSite4_1.Scenery kind;
	private final boolean polluted;
	private final int w;
	private final int h;
	private final Random rng;
	private final List<Trash> trash = new ArrayList<>();
	private final List<String> sounds = new ArrayList<>();
	private Boat boat;
	private long nextBoat;
	private long tick;

	public Scenery4_1(DiveSite4_1 site, boolean polluted, int w, int h, Random rng)
	{
		this.kind = site.getScenery();
		this.polluted = polluted;
		this.w = w;
		this.h = h;
		this.rng = rng;
		int count = polluted ? (kind == DiveSite4_1.Scenery.SAND ? 9 : 5) : 0;
		for (int i = 0; i < count; i++)
		{
			trash.add(new Trash(i % 3, rng.nextDouble() * w, h * (0.15 + rng.nextDouble() * 0.65),
					0.6 + rng.nextDouble() * 0.6, (rng.nextDouble() - 0.5) * 0.6, rng.nextDouble() * 6));
		}
		nextBoat = 60L * (3 + rng.nextInt(5));
	}

	public void update()
	{
		tick++;
		for (Trash t : trash)
		{
			t.x += t.vx + 0.15;
			t.y += Math.sin(tick * 0.02 + t.phase) * 0.25;
			if (t.x > w + 60)
			{
				t.x = -60;
			}
			if (t.x < -60)
			{
				t.x = w + 60;
			}
		}
		if (boat != null)
		{
			boat.x += boat.dir * boat.speed;
			BufferedImage img = Assets4_1.get(boat.image);
			if (boat.x < -img.getWidth() || boat.x > w + img.getWidth())
			{
				boat = null;
				nextBoat = tick + 60L * (7 + rng.nextInt(9));
			}
		}
		else if (tick >= nextBoat)
		{
			spawnBoat();
		}
	}

	private void spawnBoat()
	{
		String img;
		double speed;
		switch (kind)
		{
			case JETTY:
				img = rng.nextInt(3) == 0 ? "hull_charter.png" : "hull_skiff.png";
				speed = 4 + rng.nextDouble() * 3;
				break;
			case COVE:
			case SAND:
				img = "hull_skiff.png";
				speed = 3 + rng.nextDouble() * 2;
				break;
			case ISLAND:
				img = "hull_ferry.png";
				speed = 3;
				break;
			default:
				nextBoat = Long.MAX_VALUE;   // anchored boat sites: nothing else passes
				return;
		}
		int dir = rng.nextBoolean() ? 1 : -1;
		double width = Assets4_1.get(img).getWidth();
		boat = new Boat(img, dir, speed, dir > 0 ? -width / 2 : w + width / 2);
		sounds.add(img.contains("ferry") ? "horn" : "engine");
	}

	/** Sounds asked for since the last call (a boat engine, the ferry horn). */
	public List<String> drainSounds()
	{
		List<String> out = new ArrayList<>(sounds);
		sounds.clear();
		return out;
	}

	/** Where the propeller of a passing boat is (for wash bubbles), or null. */
	public Point2D propWash()
	{
		if (boat == null)
		{
			return null;
		}
		BufferedImage img = Assets4_1.get(boat.image);
		double stern = boat.x - boat.dir * img.getWidth() * 0.45;
		return new Point2D.Double(stern, SURFACE_Y + img.getHeight() * 0.7);
	}

	public boolean isBoatPassing()
	{
		return boat != null;
	}

	// ------------------------------------------------------------ drawing

	/** Behind the fish: sea floor, rocks, kelp, boats on the surface. */
	public void drawBack(Graphics2D g)
	{
		switch (kind)
		{
			case SAND:
				BufferedImage sand = Assets4_1.get("sand_floor.png");
				g.drawImage(sand, 0, h - sand.getHeight() + 8, w, sand.getHeight(), null);
				break;
			case JETTY:
				drawImage(g, "rocks_jetty.png", w * 0.14, h - 70, 1.3, false);
				drawImage(g, "rocks_jetty.png", w * 0.86, h - 60, 1.15, true);
				drawImage(g, "rocks_jetty_b.png", w * 0.5, h - 40, 1.0, false);
				break;
			case COVE:
				drawImage(g, "rocks_jetty_b.png", w * 0.18, h - 50, 1.1, false);
				drawImage(g, "rocks_jetty_b.png", w * 0.8, h - 46, 0.95, true);
				break;
			case KELP:
				for (int i = 0; i < 5; i++)
				{
					drawKelp(g, w * (0.12 + i * 0.19), 0.55 + (i % 2) * 0.15, i, 0.45f);
				}
				drawAnchored(g, "hull_charter.png", w * 0.3);
				break;
			case BAJA:
				drawImage(g, "rocks_jetty.png", w * 0.1, h - 60, 1.2, false);
				drawImage(g, "rocks_jetty_b.png", w * 0.9, h - 44, 1.1, true);
				drawAnchored(g, "hull_panga.png", w * 0.66);
				break;
			default:
				break;
		}
		if (boat != null)
		{
			drawHull(g, boat.image, boat.x, boat.dir < 0, 0);
		}
		if (!polluted && kind == DiveSite4_1.Scenery.SAND)
		{
			drawImage(g, "trash_bottle.png", w * 0.62, h - 34, 0.9, false);   // even clean days have a little litter
		}
	}

	/** In front of the fish: trash, murky water, clear water, warm water. */
	public void drawFront(Graphics2D g)
	{
		Composite old = g.getComposite();
		for (Trash t : trash)
		{
			String name = t.type == 0 ? "trash_bag_" + (tick / 12 + (int) t.phase) % 4 + ".png"
					: t.type == 1 ? "trash_bottle.png" : "trash_can.png";
			BufferedImage img = Assets4_1.get(name);
			double s = 0.7 * t.depth;
			int iw = (int) (img.getWidth() * s);
			int ih = (int) (img.getHeight() * s);
			g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) Math.min(1, 0.45 + 0.4 * t.depth)));
			double angle = t.type == 0 ? 0 : Math.sin(tick * 0.02 + t.phase) * 0.6;
			java.awt.geom.AffineTransform at = g.getTransform();
			g.translate(t.x, t.y);
			g.rotate(angle);
			g.drawImage(img, -iw / 2, -ih / 2, iw, ih, null);
			g.setTransform(at);
		}
		g.setComposite(old);
		if (polluted)
		{
			int strength = kind == DiveSite4_1.Scenery.SAND ? 96 : 60;
			g.setColor(new Color(96, 78, 40, strength));
			g.fillRect(0, 0, w, h);
			g.setColor(new Color(150, 130, 90, 120));
			for (int i = 0; i < 90; i++)
			{
				double px = (i * 97 + tick * 0.3 * (1 + i % 3)) % (w + 20) - 10;
				double py = (i * 53 + Math.sin(tick * 0.01 + i) * 20 + i * 11) % h;
				g.fillRect((int) px, (int) py, 3 + i % 3, 3);
			}
		}
		else if (kind == DiveSite4_1.Scenery.ISLAND)
		{
			g.setColor(new Color(170, 240, 255, 22));
			g.fillRect(0, 0, w, h);
		}
		else if (kind == DiveSite4_1.Scenery.BAJA)
		{
			g.setColor(new Color(255, 210, 130, 20));
			g.fillRect(0, 0, w, h);
		}
		if (kind == DiveSite4_1.Scenery.JETTY)
		{
			drawImage(g, "rocks_jetty_b.png", w * 0.03, h + 6, 1.4, false);   // a boulder right in front of you
		}
	}

	private void drawImage(Graphics2D g, String name, double cx, double bottomY, double scale, boolean flip)
	{
		BufferedImage img = flip ? Assets4_1.flipped(name) : Assets4_1.get(name);
		int iw = (int) (img.getWidth() * scale);
		int ih = (int) (img.getHeight() * scale);
		g.drawImage(img, (int) (cx - iw / 2.0), (int) (bottomY - ih), iw, ih, null);
	}

	private void drawHull(Graphics2D g, String name, double cx, boolean flip, double bob)
	{
		BufferedImage img = flip ? Assets4_1.flipped(name) : Assets4_1.get(name);
		g.drawImage(img, (int) (cx - img.getWidth() / 2.0), (int) (SURFACE_Y + bob), null);
	}

	/** Your own boat, anchored above you, with the anchor line going down. */
	private void drawAnchored(Graphics2D g, String name, double cx)
	{
		double bob = Math.sin(tick * 0.03) * 3;
		BufferedImage img = Assets4_1.get(name);
		g.setColor(new Color(30, 40, 50, 150));
		g.setStroke(new BasicStroke(3));
		g.drawLine((int) (cx + img.getWidth() * 0.35), (int) (SURFACE_Y + img.getHeight() * 0.5 + bob),
				(int) (cx + img.getWidth() * 0.35 + 60), h);
		g.setStroke(new BasicStroke(1));
		drawHull(g, name, cx, false, bob);
	}

	private void drawKelp(Graphics2D g, double x, double scale, int phase, float alpha)
	{
		BufferedImage k = Assets4_1.frame("kelp", (int) ((tick / 14 + phase) % 4));
		int kw = (int) Math.round(k.getWidth() * scale);
		int kh = (int) Math.round(k.getHeight() * scale);
		Composite old = g.getComposite();
		g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
		g.drawImage(k, (int) Math.round(x - kw / 2.0), h - kh + 12, kw, kh, null);
		g.setComposite(old);
	}

	public boolean isPolluted()
	{
		return polluted;
	}
}
