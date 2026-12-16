package goneFishing;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * The hub: a map of San Diego with every dive site. Click a pin (or use the
 * arrow keys) to see the site, then plan a trip. Locked sites show what you
 * still need to buy. Rain starts a 3-day water advisory on the shore sites.
 */
public class MapScreen4_1 extends GamePanel4_1 {

	private static final long serialVersionUID = 1L;

	private static final Color GOLD = new Color(255, 214, 84);
	private static final Color LIGHT = new Color(210, 230, 255);
	private static final Color OK = new Color(120, 240, 140);
	private static final Color NO = new Color(255, 120, 110);
	private static final int CARD_X = 876;
	private static final int CARD_Y = 92;
	private static final int CARD_W = 448;
	private static final int CARD_H = 516;

	private final SaveGame4_1 save;
	private DiveSite4_1 selected;
	private int hover = -1;
	private String notice;
	private int noticeTimer;

	public MapScreen4_1(View4_1 view)
	{
		super(view);
		this.save = view == null ? SaveGame4_1.fresh() : view.getSave();
		this.selected = view == null ? DiveSite4_1.MISSION_BEACH : view.getSelectedSite();
		if (view != null)
		{
			notice = view.takeMapNotice();
		}
		if (notice == null && save.isAdvisory())
		{
			notice = "Rain advisory: shore water is dirty for " + save.getAdvisoryDays() + " more day"
					+ (save.getAdvisoryDays() == 1 ? "" : "s") + ". Boat trips are fine.";
		}
		boolean broke = save.isBroke();
		if (broke)
		{
			notice = "Broke? Pick up a paid shift: deckhand on a charter, or a warden ride-along.";
		}
		noticeTimer = notice == null ? 0 : 330;
		List<GameButton4_1> buttons = new ArrayList<>();
		buttons.add(new GameButton4_1("Plan Trip", GREEN, e -> plan()));
		buttons.add(new GameButton4_1("Dive Shop", BLUE, e -> { if (view != null) view.showShop(); }));
		buttons.add(new GameButton4_1("Logbook", new Color(150, 110, 40), e -> { if (view != null) view.showLogbook(); }));
		if (broke)
		{
			// paid shifts only show up when you're stuck, so you can't farm money
			buttons.add(new GameButton4_1("Deckhand Shift", new Color(200, 120, 30), e -> { if (view != null) view.showShift(Quiz4_1.Kind.CAPTAIN); }));
			buttons.add(new GameButton4_1("Warden Shift", new Color(70, 110, 60), e -> { if (view != null) view.showShift(Quiz4_1.Kind.WARDEN); }));
		}
		buttons.add(new GameButton4_1("Title", GRAY, e -> { if (view != null) view.showTitle(); }));
		add(buttonBar(buttons.toArray(new GameButton4_1[0])), BorderLayout.SOUTH);
		MouseAdapter mouse = new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent e)
			{
				hover = siteAt(e.getX(), e.getY());
				setCursor(Cursor.getPredefinedCursor(hover >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
			}

			@Override
			public void mousePressed(MouseEvent e)
			{
				int i = siteAt(e.getX(), e.getY());
				if (i >= 0)
				{
					DiveSite4_1 s = DiveSite4_1.values()[i];
					if (s == selected && e.getClickCount() >= 2)
					{
						plan();
					}
					select(s);
				}
			}
		};
		addMouseListener(mouse);
		addMouseMotionListener(mouse);
	}

	private void select(DiveSite4_1 s)
	{
		if (s != selected)
		{
			Sound4_1.play("click");
		}
		selected = s;
		if (view != null)
		{
			view.setSelectedSite(s);
		}
	}

	private void plan()
	{
		if (view != null)
		{
			view.planTrip(selected);
		}
	}

	private int siteAt(int x, int y)
	{
		DiveSite4_1[] sites = DiveSite4_1.values();
		for (int i = 0; i < sites.length; i++)
		{
			if (Math.hypot(x - sites[i].getMapX(), y - (sites[i].getMapY() - 24)) < 34)
			{
				return i;
			}
		}
		return -1;
	}

	/** Ready = at least one way to dive here today with what you own and your money. */
	private boolean ready(DiveSite4_1 site)
	{
		if (!save.canAfford(site.getCost()))
		{
			return false;
		}
		for (GameMode4_1 m : site.getModes())
		{
			for (Weapon4_1 w : new Weapon4_1[] { Weapon4_1.POLE_SPEAR, Weapon4_1.SPEARGUN })
			{
				if (Trip4_1.missing(save, site, m, w).isEmpty())
				{
					return true;
				}
			}
		}
		return false;
	}

	@Override
	protected void update()
	{
		DiveSite4_1[] sites = DiveSite4_1.values();
		int i = selected.ordinal();
		if (controller.consume(KeyEvent.VK_RIGHT) || controller.consume(KeyEvent.VK_DOWN))
		{
			select(sites[(i + 1) % sites.length]);
		}
		if (controller.consume(KeyEvent.VK_LEFT) || controller.consume(KeyEvent.VK_UP))
		{
			select(sites[(i + sites.length - 1) % sites.length]);
		}
		if (controller.consume(KeyEvent.VK_ENTER))
		{
			plan();
		}
		else if (controller.consume(KeyEvent.VK_S) && view != null)
		{
			view.showShop();
		}
		else if (controller.consume(KeyEvent.VK_L) && view != null)
		{
			view.showLogbook();
		}
		if (noticeTimer > 0)
		{
			noticeTimer--;
		}
	}

	@Override
	protected void draw(Graphics2D g)
	{
		drawCover(g, Assets4_1.get("map_sd.png"));
		drawWaves(g);
		drawMapLabels(g);
		drawMapLife(g);
		if (save.isAdvisory())
		{
			drawRain(g);
		}
		for (DiveSite4_1 s : DiveSite4_1.values())
		{
			drawPin(g, s);
		}
		drawTopBar(g);
		drawCard(g);
		if (noticeTimer > 0 && notice != null)
		{
			double a = Math.min(1, noticeTimer / 30.0);
			g.setColor(new Color(6, 16, 34, (int) (220 * a)));
			g.setFont(font(20));
			int w = g.getFontMetrics().stringWidth(notice) + 50;
			g.fillRoundRect((int) (centerX() - w / 2.0), 72, w, 42, 18, 18);
			drawText(g, notice, centerX(), 100, 20, withAlpha(GOLD, a));
		}
	}

	private void drawWaves(Graphics2D g)
	{
		g.setColor(new Color(255, 255, 255, 60));
		for (int k = 0; k < 40; k++)
		{
			int x = (int) ((k * 137 + tick * 0.4) % 700) + 120;
			int y = (k * 89) % 700 + 40;
			if (x > 650 && y > 20)
			{
				continue;   // keep the glints out in open water
			}
			int len = 10 + (int) (6 * Math.sin(tick * 0.05 + k));
			g.fillRect(x, y, Math.max(2, len), 2);
		}
	}

	private void drawMapLabels(Graphics2D g)
	{
		Color land = new Color(70, 60, 40, 220);
		drawText(g, "PACIFIC OCEAN", 520, 470, 26, new Color(160, 200, 240, 160));
		drawTextLeft(g, "POINT LOMA", 640, 580, 14, new Color(220, 235, 255, 200));
		drawTextLeft(g, "SAN DIEGO BAY", 830, 632, 14, land);
		drawTextLeft(g, "CORONADO", 818, 656, 14, land);
		drawTextLeft(g, "USA", 1260, 668, 16, land);
		drawTextLeft(g, "MEXICO", 1240, 700, 16, land);
		drawText(g, "CATALINA ISLAND", 228, 222, 16, Color.WHITE);
		drawText(g, "(80 mi north, not to scale)", 228, 244, 12, LIGHT);
		drawText(g, "BAJA: ISLAS TODOS SANTOS", 228, 534, 15, Color.WHITE);
		drawText(g, "(70 mi south, not to scale)", 228, 554, 12, LIGHT);
	}

	/** Tiny moving things: the ferry route, boats in Mission Bay, seals at La Jolla. */
	private void drawMapLife(Graphics2D g)
	{
		// ferry crossing in the Catalina inset
		double t = (tick % 900) / 900.0;
		double fx = 420 - t * 70;
		double fy = 86 + t * 50;
		g.setColor(new Color(255, 255, 255, 120));
		for (int k = 0; k < 8; k++)
		{
			g.fillRect(420 - k * 9, 86 + (int) (k * 6.4), 4, 2);
		}
		drawCentered(g, Assets4_1.get("travel_ferry.png"), fx, fy, 0.18);
		// a charter boat heading out from the bay
		double ct = (tick % 1200) / 1200.0;
		drawCentered(g, Assets4_1.get("travel_charter.png"), 780 - ct * 120, 540 + Math.sin(ct * 6) * 6, 0.16);
		// seal heads bobbing off La Jolla
		for (int k = 0; k < 3; k++)
		{
			double sx = 690 + k * 14;
			double sy = 252 + Math.sin(tick * 0.06 + k) * 3;
			g.setColor(new Color(70, 64, 60));
			g.fillOval((int) sx, (int) sy, 8, 7);
		}
	}

	private void drawRain(Graphics2D g)
	{
		BufferedImage cloud = Assets4_1.frame("icon_rain", (int) (tick / 15 % 2));
		withAlpha(g, 0.8f, () -> {
			for (int k = 0; k < 3; k++)
			{
				double cx = 820 + Math.sin(tick * 0.01 + k * 2) * 30;
				drawCentered(g, cloud, cx, 170 + k * 130, 0.75);
			}
		});
		g.setColor(new Color(120, 90, 40, 110));
		for (DiveSite4_1 s : DiveSite4_1.values())
		{
			if (s.affectedByRain())
			{
				g.fillOval(s.getMapX() - 44, s.getMapY() - 26, 70, 40);   // brown runoff by the shore sites
			}
		}
	}

	private void drawPin(Graphics2D g, DiveSite4_1 s)
	{
		boolean sel = s == selected;
		boolean hov = hover == s.ordinal();
		String img = sel ? "pin_selected.png" : ready(s) ? "pin_ready.png" : "pin_locked.png";
		double bob = sel ? Math.sin(tick * 0.12) * 4 : 0;
		double x = s.getMapX();
		double y = s.getMapY() - 24 + bob;
		if (sel)
		{
			double r = 22 + 6 * Math.sin(tick * 0.1);
			g.setColor(new Color(255, 214, 84, 90));
			g.fillOval((int) (x - r), (int) (s.getMapY() - r * 0.5), (int) (2 * r), (int) r);
		}
		drawCentered(g, Assets4_1.get(img), x, y, hov || sel ? 0.95 : 0.8);
		if (!ready(s) && !sel)
		{
			drawCentered(g, Assets4_1.get("icon_lock.png"), x + 16, y + 8, 0.36);
		}
		if (save.hasVisited(s))
		{
			g.setColor(OK);
			g.fillOval((int) x - 32, (int) y - 30, 12, 12);
		}
		String label = s.getDisplayName();
		boolean inset = s == DiveSite4_1.CATALINA || s == DiveSite4_1.BAJA;
		if (!inset)
		{
			g.setFont(font(15));
			int w = g.getFontMetrics().stringWidth(label);
			g.setColor(new Color(6, 16, 34, sel ? 220 : 160));
			g.fillRoundRect((int) x - w - 52, (int) y - 14, w + 18, 26, 10, 10);
			drawTextLeft(g, label, x - w - 43, y + 5, 15, sel ? GOLD : Color.WHITE);
		}
	}

	private void drawTopBar(Graphics2D g)
	{
		g.setColor(new Color(6, 16, 34, 210));
		g.fillRect(0, 0, getWidth(), 58);
		drawTextLeft(g, "DAY " + save.getDay(), 24, 38, 24, Color.WHITE);
		if (save.isAdvisory())
		{
			drawCentered(g, Assets4_1.frame("icon_rain", (int) (tick / 15 % 2)), 160, 28, 0.9);
			drawTextLeft(g, "RAIN ADVISORY (" + save.getAdvisoryDays() + "d)", 196, 38, 18, new Color(255, 190, 110));
		}
		else
		{
			drawCentered(g, Assets4_1.frame("icon_sun", (int) (tick / 30 % 2)), 160, 28, 0.32);
			drawTextLeft(g, "CLEAR WATER", 196, 38, 18, OK);
		}
		drawText(g, "SAN DIEGO DIVE MAP", centerX(), 40, 30, GOLD);
		drawCentered(g, Assets4_1.get("icon_trophy.png"), getWidth() - 246, 28, 0.4);
		drawTextLeft(g, save.achievementCount() + "/" + Achievement4_1.values().length, getWidth() - 226, 38, 20, Color.WHITE);
		drawTextRight(g, TripReport4_1.money(save.getMoney()), getWidth() - 24, 40, 28, new Color(255, 226, 120));
	}

	/** The info card for the selected site, on the right side over the land. */
	private void drawCard(Graphics2D g)
	{
		DiveSite4_1 s = selected;
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(new Color(6, 16, 34, 225));
		g2.fillRoundRect(CARD_X, CARD_Y, CARD_W, CARD_H, 24, 24);
		g2.setStroke(new BasicStroke(3));
		g2.setColor(ready(s) ? new Color(70, 200, 110) : new Color(140, 146, 160));
		g2.drawRoundRect(CARD_X, CARD_Y, CARD_W, CARD_H, 24, 24);
		g2.dispose();
		double cx = CARD_X + CARD_W / 2.0;
		drawText(g, s.getDisplayName().toUpperCase(), cx, CARD_Y + 40, s.getDisplayName().length() > 18 ? 20 : 26, GOLD);
		drawText(g, s.getSubtitle(), cx, CARD_Y + 66, 16, LIGHT);

		// travel picture
		String travel;
		switch (s.getTravel())
		{
			case CHARTER:
				travel = "travel_charter.png";
				break;
			case FERRY:
				travel = "travel_ferry.png";
				break;
			case BAJA:
				travel = "travel_panga.png";
				break;
			default:
				travel = "travel_truck_" + (tick / 6 % 4) + ".png";
				break;
		}
		drawFit(g, Assets4_1.get(travel), cx, CARD_Y + 118, 230, 74);
		drawText(g, s.getCost() == 0 ? "FREE" : "TRIP " + TripReport4_1.money(s.getCost()), cx, CARD_Y + 174, 22,
				save.canAfford(s.getCost()) ? Color.WHITE : NO);

		String[] blurb = s.getBlurb();
		for (int k = 0; k < blurb.length; k++)
		{
			drawText(g, blurb[k], cx, CARD_Y + 206 + k * 22, 15, LIGHT);
		}

		// who lives here
		List<Species4_1> fish = s.getSpecies();
		int n = Math.min(6, fish.size());
		for (int k = 0; k < n; k++)
		{
			Species4_1 sp = fish.get(k);
			double fx = CARD_X + 50 + k * 70;
			drawFit(g, sp.image((int) (tick / 8 + k) % Species4_1.FRAMES, true), fx, CARD_Y + 300, 62, 34);
			if (sp.isProtected())
			{
				g.setColor(new Color(226, 70, 60));
				g.fillRect((int) fx - 20, CARD_Y + 322, 40, 4);
			}
		}
		drawText(g, "red line = protected", cx, CARD_Y + 346, 12, new Color(180, 190, 210));

		// what you need
		int y = CARD_Y + 378;
		boolean any = false;
		for (GameMode4_1 m : s.getModes())
		{
			Weapon4_1 w = save.owns(Gear4_1.SPEARGUN) ? Weapon4_1.SPEARGUN : Weapon4_1.POLE_SPEAR;
			List<Gear4_1> missing = Trip4_1.missing(save, s, m, w);
			String status = missing.isEmpty() ? "READY" : "NEED " + shortName(missing.get(0))
					+ (missing.size() > 1 ? " +" + (missing.size() - 1) : "");
			drawTextLeft(g, m.getDisplayName(), CARD_X + 24, y, 17, Color.WHITE);
			drawTextRight(g, status, CARD_X + CARD_W - 24, y, 16, missing.isEmpty() ? OK : NO);
			any |= missing.isEmpty();
			y += 28;
		}
		if (s.isNightOk())
		{
			drawTextLeft(g, "Night dives", CARD_X + 24, y, 17, Color.WHITE);
			drawTextRight(g, save.owns(Gear4_1.FLASHLIGHT) ? "dive light ready" : "no light = almost blind", CARD_X + CARD_W - 24, y, 15,
					save.owns(Gear4_1.FLASHLIGHT) ? OK : new Color(255, 190, 110));
			y += 28;
		}
		if (save.isAdvisory() && s.affectedByRain())
		{
			drawText(g, "RAIN ADVISORY: dirty water, you may get sick", cx, y + 4, 15, new Color(255, 190, 110));
		}
		int best = save.getBest(s);
		String footer = (save.hasVisited(s) ? "Visited" : "Not visited yet") + (best > 0 ? "   Best trip $" + best : "");
		drawText(g, footer, cx, CARD_Y + CARD_H - 18, 15, save.hasVisited(s) ? OK : new Color(180, 190, 210));
		if (!any)
		{
			drawText(g, "Locked: visit the Dive Shop", cx, CARD_Y + CARD_H - 44, 16, NO);
		}
		else if (!save.canAfford(s.getCost()))
		{
			drawText(g, "Not enough money for this trip", cx, CARD_Y + CARD_H - 44, 16, NO);
		}
	}

	private static String shortName(Gear4_1 g)
	{
		return g.getDisplayName().replace("Lobster Report Card", "Report Card").replace("Mexico Fishing License", "Mexico License")
				.replace("CA Fishing License", "Fishing License").replace("Underwater Camera", "Camera");
	}

	public DiveSite4_1 getSelected()
	{
		return selected;
	}
}
