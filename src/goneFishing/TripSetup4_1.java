package goneFishing;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Plan a trip: what to hunt, day or night, which weapon. The gear list on
 * the right shows what you're bringing and what it does for you. GO is
 * locked until you own what the trip needs and can pay for it.
 */
public class TripSetup4_1 extends GamePanel4_1 {

	private static final long serialVersionUID = 1L;

	private static final Color GOLD = new Color(255, 214, 84);
	private static final Color LIGHT = new Color(210, 230, 255);
	private static final Color OK = new Color(120, 240, 140);
	private static final Color NO = new Color(255, 120, 110);
	private static final int ROW_X = 60;
	private static final int ROW_W = 720;
	private static final int OPT_W = 220;
	private static final int OPT_H = 118;

	private final SaveGame4_1 save;
	private final DiveSite4_1 site;
	private final List<GameMode4_1> modes;
	private int modeIndex;
	private int timeIndex;      // 0 day, 1 night
	private int weaponIndex;    // 0 pole spear, 1 speargun
	private int row;
	private final GameButton4_1 goButton;

	public TripSetup4_1(View4_1 view, DiveSite4_1 site)
	{
		super(view);
		this.save = view == null ? SaveGame4_1.fresh() : view.getSave();
		this.site = site;
		this.modes = site.getModes();
		weaponIndex = save.owns(Gear4_1.SPEARGUN) ? 1 : 0;
		goButton = new GameButton4_1("GO", GREEN, e -> go());
		add(buttonBar(new GameButton4_1("Back to Map", GRAY, e -> { if (view != null) view.showMap(); }), goButton),
				BorderLayout.SOUTH);
		addMouseListener(new MouseAdapter() {
			@Override
			public void mousePressed(MouseEvent e)
			{
				click(e.getX(), e.getY());
			}
		});
		refreshButton();
	}

	// ------------------------------------------------------------ choices

	public GameMode4_1 mode()
	{
		return modes.get(modeIndex);
	}

	public DiveTime4_1 time()
	{
		if (mode() == GameMode4_1.LOBSTER)
		{
			return DiveTime4_1.NIGHT;
		}
		if (mode() == GameMode4_1.PHOTO || !site.isNightOk())
		{
			return DiveTime4_1.DAY;
		}
		return timeIndex == 0 ? DiveTime4_1.DAY : DiveTime4_1.NIGHT;
	}

	public Weapon4_1 weapon()
	{
		switch (mode())
		{
			case LOBSTER:
				return Weapon4_1.HANDS;
			case PHOTO:
				return Weapon4_1.CAMERA;
			default:
				return weaponIndex == 0 ? Weapon4_1.POLE_SPEAR : Weapon4_1.SPEARGUN;
		}
	}

	private List<Gear4_1> missing()
	{
		return Trip4_1.missing(save, site, mode(), weapon());
	}

	public boolean canGo()
	{
		return missing().isEmpty() && save.canAfford(site.getCost());
	}

	private void go()
	{
		if (!canGo())
		{
			Sound4_1.play("buzzer");
			return;
		}
		if (view != null)
		{
			view.beginTrip(Trip4_1.plan(save, site, mode(), time(), weapon()));
		}
	}

	private void refreshButton()
	{
		String text = canGo() ? (site.getCost() == 0 ? "GO (free)" : "GO  " + TripReport4_1.money(site.getCost())) : "LOCKED";
		if (!text.equals(goButton.getText()))
		{
			goButton.setText(text);
			revalidate();
		}
	}

	/** Options in each row: 0 hunt, 1 time, 2 weapon. */
	private int optionCount(int r)
	{
		switch (r)
		{
			case 0:
				return modes.size();
			case 1:
				return 2;
			default:
				return 2;
		}
	}

	private boolean rowEnabled(int r)
	{
		if (r == 1)
		{
			return site.isNightOk() && mode() == GameMode4_1.SPEARFISHING;
		}
		if (r == 2)
		{
			return mode() == GameMode4_1.SPEARFISHING;
		}
		return modes.size() > 1;
	}

	private void choose(int r, int i)
	{
		if (!rowEnabled(r) && r != 0)
		{
			return;
		}
		switch (r)
		{
			case 0:
				modeIndex = Math.floorMod(i, modes.size());
				break;
			case 1:
				timeIndex = Math.floorMod(i, 2);
				break;
			default:
				weaponIndex = Math.floorMod(i, 2);
				break;
		}
		Sound4_1.play("click");
		refreshButton();
	}

	private int current(int r)
	{
		return r == 0 ? modeIndex : r == 1 ? (time() == DiveTime4_1.NIGHT ? 1 : 0) : (weapon() == Weapon4_1.SPEARGUN ? 1 : 0);
	}

	private Rectangle optRect(int r, int i)
	{
		return new Rectangle(ROW_X + 150 + i * (OPT_W + 14), 150 + r * 150, OPT_W, OPT_H);
	}

	private void click(int x, int y)
	{
		for (int r = 0; r < 3; r++)
		{
			for (int i = 0; i < optionCount(r); i++)
			{
				if (optRect(r, i).contains(x, y))
				{
					row = r;
					choose(r, i);
				}
			}
		}
	}

	@Override
	protected void update()
	{
		if (controller.consume(KeyEvent.VK_UP))
		{
			row = Math.floorMod(row - 1, 3);
		}
		if (controller.consume(KeyEvent.VK_DOWN))
		{
			row = Math.floorMod(row + 1, 3);
		}
		if (controller.consume(KeyEvent.VK_LEFT))
		{
			choose(row, current(row) - 1);
		}
		if (controller.consume(KeyEvent.VK_RIGHT))
		{
			choose(row, current(row) + 1);
		}
		if (controller.consume(KeyEvent.VK_ENTER))
		{
			go();
		}
		else if (controller.consume(KeyEvent.VK_ESCAPE) && view != null)
		{
			view.showMap();
		}
		if (tick % 30 == 0)
		{
			spawnBubble(RNG.nextDouble() * getWidth(), getHeight() - 20, 0.3 + RNG.nextDouble() * 0.5, 10);
		}
	}

	// ------------------------------------------------------------ drawing

	@Override
	protected void draw(Graphics2D g)
	{
		drawCover(g, Assets4_1.get(time() == DiveTime4_1.NIGHT ? "bg_night.png" : "bg_day.png"));
		drawBubbles(g);
		dim(g, 120);
		drawText(g, "PLAN YOUR TRIP", centerX(), 62, 40, Color.WHITE);
		drawText(g, site.getDisplayName() + "  -  " + site.getSubtitle(), centerX(), 98, 20, GOLD);

		String[] rowNames = { "HUNT", "TIME", "WEAPON" };
		for (int r = 0; r < 3; r++)
		{
			Rectangle first = optRect(r, 0);
			drawTextLeft(g, rowNames[r], ROW_X, first.y + 66, 24, r == row ? GOLD : Color.WHITE);
			if (r == row)
			{
				drawTextLeft(g, ">", ROW_X - 30, first.y + 66, 24, GOLD);
			}
			for (int i = 0; i < optionCount(r); i++)
			{
				drawOption(g, r, i);
			}
		}
		drawGearPanel(g);
		drawBottom(g);
	}

	private void drawOption(Graphics2D g, int r, int i)
	{
		Rectangle rect = optRect(r, i);
		boolean enabled = r == 0 || rowEnabled(r);
		boolean sel = enabled && current(r) == i;
		String name;
		String icon;
		String sub;
		boolean locked = false;
		if (r == 0)
		{
			GameMode4_1 m = modes.get(i);
			name = m.getDisplayName();
			icon = m.getIcon();
			List<Gear4_1> miss = Trip4_1.missing(save, site, m, m == GameMode4_1.SPEARFISHING ? weapon() : Weapon4_1.HANDS);
			locked = !miss.isEmpty();
			sub = locked ? "need " + miss.get(0).getDisplayName() : m == GameMode4_1.LOBSTER ? "night, hands only" : m == GameMode4_1.PHOTO ? "camera only" : "spear legal fish";
		}
		else if (r == 1)
		{
			name = i == 0 ? "Day" : "Night";
			icon = i == 0 ? "icon_sun_0.png" : "icon_moon_0.png";
			if (!enabled)
			{
				sub = mode() == GameMode4_1.LOBSTER ? "lobsters: night only" : "day only here";
			}
			else
			{
				sub = i == 0 ? "fast fish, clear view" : save.owns(Gear4_1.FLASHLIGHT) ? "slow fish + lobsters" : "NO LIGHT: almost blind";
			}
		}
		else
		{
			Gear4_1 gear = i == 0 ? Gear4_1.POLE_SPEAR : Gear4_1.SPEARGUN;
			name = gear.getDisplayName();
			icon = gear.getIcon();
			locked = !save.owns(gear);
			sub = !enabled ? (mode() == GameMode4_1.LOBSTER ? "hands only" : "camera only") : locked ? "buy at the shop"
					: i == 0 ? "close range, no reload" : "long range, R to reload";
		}
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(sel ? new Color(18, 58, 100, 230) : new Color(8, 18, 38, enabled ? 210 : 120));
		g2.fillRoundRect(rect.x, rect.y, rect.width, rect.height, 20, 20);
		g2.setStroke(new BasicStroke(sel ? 4 : 2));
		g2.setColor(sel ? GOLD : new Color(255, 255, 255, enabled ? 80 : 30));
		g2.drawRoundRect(rect.x, rect.y, rect.width, rect.height, 20, 20);
		g2.dispose();
		float alpha = enabled ? 1f : 0.35f;
		withAlpha(g, alpha, () -> drawFit(g, Assets4_1.get(icon), rect.getCenterX(), rect.y + 40, 150, 56));
		drawText(g, name, rect.getCenterX(), rect.y + 88, 19, withAlpha(sel ? GOLD : Color.WHITE, alpha));
		drawText(g, sub, rect.getCenterX(), rect.y + 108, 13, withAlpha(locked ? NO : LIGHT, alpha));
		if (locked && enabled)
		{
			drawCentered(g, Assets4_1.get("icon_lock.png"), rect.x + rect.width - 20, rect.y + 22, 0.4);
		}
	}

	/** What you're bringing, and why each piece matters. */
	private void drawGearPanel(Graphics2D g)
	{
		int x = 880;
		int y = 140;
		int w = 420;
		int h = 440;
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(new Color(6, 16, 34, 225));
		g2.fillRoundRect(x, y, w, h, 22, 22);
		g2.setStroke(new BasicStroke(2));
		g2.setColor(new Color(214, 170, 70, 200));
		g2.drawRoundRect(x, y, w, h, 22, 22);
		g2.dispose();
		drawText(g, "YOUR GEAR", x + w / 2.0, y + 36, 24, GOLD);
		List<String[]> rows = new ArrayList<>();
		int breath = Trip4_1.breathFor(save);
		rows.add(new String[] { "Breath hold", breath + " sec  x " + site.getDrops() + " dives", "y" });
		rows.add(new String[] { "Freedive Fins", save.owns(Gear4_1.FINS) ? "+3 sec" : "no (+3 sec)", save.owns(Gear4_1.FINS) ? "y" : "n" });
		rows.add(new String[] { "Freedive Course", save.owns(Gear4_1.COURSE) ? "+2 sec" : "no (+2 sec)", save.owns(Gear4_1.COURSE) ? "y" : "n" });
		if (mode() != GameMode4_1.PHOTO)
		{
			Gear4_1 license = site.isMexico() ? Gear4_1.MEXICO_LICENSE : Gear4_1.FISHING_LICENSE;
			rows.add(new String[] { license.getDisplayName(), save.owns(license) ? "yes" : "REQUIRED", save.owns(license) ? "y" : "x" });
		}
		if (time() == DiveTime4_1.NIGHT)
		{
			rows.add(new String[] { "Dive Light", save.owns(Gear4_1.FLASHLIGHT) ? "yes" : "no: almost blind", save.owns(Gear4_1.FLASHLIGHT) ? "y" : "n" });
		}
		if (mode() == GameMode4_1.LOBSTER || (time() == DiveTime4_1.NIGHT && !site.isMexico()))
		{
			boolean need = mode() == GameMode4_1.LOBSTER;
			rows.add(new String[] { "Lobster Card", save.owns(Gear4_1.LOBSTER_CARD) ? "yes" : need ? "REQUIRED" : "no: can't keep bugs",
				save.owns(Gear4_1.LOBSTER_CARD) ? "y" : need ? "x" : "n" });
			rows.add(new String[] { "Lobster Gauge", save.owns(Gear4_1.LOBSTER_GAUGE) ? "yes" : need ? "REQUIRED" : "no: can't measure",
				save.owns(Gear4_1.LOBSTER_GAUGE) ? "y" : need ? "x" : "n" });
			rows.add(new String[] { "Lobster Bag", save.owns(Gear4_1.LOBSTER_BAG) ? "yes" : "no: 1 bug, then home",
				save.owns(Gear4_1.LOBSTER_BAG) ? "y" : "n" });
		}
		if (mode() == GameMode4_1.SPEARFISHING)
		{
			rows.add(new String[] { "Float + Line", save.owns(Gear4_1.FLOAT) ? "gun is clipped on" : "no: waves/sharks take guns", save.owns(Gear4_1.FLOAT) ? "y" : "n" });
		}
		if (mode() == GameMode4_1.PHOTO)
		{
			rows.add(new String[] { "Camera", save.owns(Gear4_1.CAMERA) ? Model4_1.PHOTO_SHOTS + " shots" : "REQUIRED", save.owns(Gear4_1.CAMERA) ? "y" : "x" });
		}
		int ry = y + 76;
		for (String[] r : rows)
		{
			Color c = r[2].equals("y") ? OK : r[2].equals("x") ? NO : new Color(255, 190, 110);
			drawTextLeft(g, r[0], x + 22, ry, 17, Color.WHITE);
			drawTextRight(g, r[1], x + w - 22, ry, 16, c);
			ry += 34;
		}
		if (save.isAdvisory() && site.affectedByRain())
		{
			drawText(g, "RAIN ADVISORY: dirty water.", x + w / 2.0, y + h - 46, 16, new Color(255, 190, 110));
			drawText(g, "You might get sick (doctor + 2 days).", x + w / 2.0, y + h - 24, 15, new Color(255, 190, 110));
		}
	}

	private void drawBottom(Graphics2D g)
	{
		List<Gear4_1> miss = missing();
		String text;
		Color c;
		if (!miss.isEmpty())
		{
			StringBuilder sb = new StringBuilder("Need: ");
			for (int i = 0; i < miss.size(); i++)
			{
				sb.append(i > 0 ? ", " : "").append(miss.get(i).getDisplayName());
			}
			text = sb.append("  (Dive Shop)").toString();
			c = NO;
		}
		else if (!save.canAfford(site.getCost()))
		{
			text = "This trip costs " + TripReport4_1.money(site.getCost()) + ". You have " + TripReport4_1.money(save.getMoney()) + ".";
			c = NO;
		}
		else
		{
			text = "Ready! " + mode().getDisplayName() + ", " + time().getDisplayName().toLowerCase() + ", "
					+ weapon().getDisplayName().toLowerCase() + ".   Bank: " + TripReport4_1.money(save.getMoney());
			c = OK;
		}
		drawText(g, text, centerX(), getHeight() - 110, 20, c);
		drawText(g, "UP / DOWN pick a row   LEFT / RIGHT change   ENTER go", centerX(), getHeight() - 140, 15, new Color(180, 200, 230));
	}

	public DiveSite4_1 getSite()
	{
		return site;
	}

	/** Test helper: pick options directly. */
	void pick(int mode, int time, int weapon)
	{
		modeIndex = mode;
		timeIndex = time;
		weaponIndex = weapon;
		refreshButton();
	}
}
