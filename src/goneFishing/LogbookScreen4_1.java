package goneFishing;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

/**
 * Your spearo logbook: achievements (the goal of the game), the fish you've
 * caught (shadows = not yet), gear, sites and career stats.
 */
public class LogbookScreen4_1 extends GamePanel4_1 {

	private static final long serialVersionUID = 1L;

	private static final Color GOLD = new Color(255, 214, 84);
	private static final Color LIGHT = new Color(200, 220, 245);
	private static final Color OK = new Color(120, 240, 140);
	private static final Map<String, BufferedImage> SHADOWS = new HashMap<>();

	private final SaveGame4_1 save;

	public LogbookScreen4_1(View4_1 view)
	{
		super(view);
		this.save = view == null ? SaveGame4_1.fresh() : view.getSave();
		add(buttonBar(new GameButton4_1("Back to Map", GRAY, e -> { if (view != null) view.showMap(); })), BorderLayout.SOUTH);
	}

	@Override
	protected void update()
	{
		if ((controller.consume(KeyEvent.VK_ESCAPE) || controller.consume(KeyEvent.VK_ENTER) || controller.consume(KeyEvent.VK_SPACE))
				&& view != null)
		{
			view.showMap();
		}
	}

	/** Solid dark version of a sprite for fish you haven't caught yet. */
	private static BufferedImage shadow(String name)
	{
		return SHADOWS.computeIfAbsent(name, n -> {
			BufferedImage src = Assets4_1.get(n);
			BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
			for (int y = 0; y < src.getHeight(); y++)
			{
				for (int x = 0; x < src.getWidth(); x++)
				{
					int a = (src.getRGB(x, y) >>> 24) & 0xff;
					out.setRGB(x, y, (Math.min(a, 220) << 24) | 0x3a4c6a);
				}
			}
			return out;
		});
	}

	private void panel(Graphics2D g, int x, int y, int w, int h, String title)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(new Color(6, 16, 34, 225));
		g2.fillRoundRect(x, y, w, h, 22, 22);
		g2.setStroke(new BasicStroke(2));
		g2.setColor(new Color(214, 170, 70, 200));
		g2.drawRoundRect(x, y, w, h, 22, 22);
		g2.dispose();
		drawText(g, title, x + w / 2.0, y + 32, 22, GOLD);
	}

	@Override
	protected void draw(Graphics2D g)
	{
		drawCover(g, Assets4_1.get("bg_table.png"));
		dim(g, 90);
		drawText(g, "SPEARO LOGBOOK", centerX(), 52, 38, Color.WHITE);
		boolean ultimate = save.hasAchievement(Achievement4_1.ULTIMATE);
		if (save.isModded())
		{
			drawTextRight(g, "MODDED SAVE", getWidth() - 30, 52, 18, new Color(255, 120, 110));
		}
		drawText(g, ultimate ? "ULTIMATE SPEARO" : "Goal: unlock every achievement to become the Ultimate Spearo",
				centerX(), 82, ultimate ? 22 : 16, ultimate ? GOLD : LIGHT);

		// achievements
		int ax = 24;
		int ay = 100;
		panel(g, ax, ay, 470, 560, "ACHIEVEMENTS " + save.achievementCount() + "/" + Achievement4_1.values().length);
		int row = 0;
		for (Achievement4_1 a : Achievement4_1.values())
		{
			boolean got = save.hasAchievement(a);
			int y = ay + 62 + row * 35;
			drawFit(g, Assets4_1.get(got ? "icon_trophy.png" : "icon_trophy_gray.png"), ax + 30, y - 6, 28, 30);
			drawTextLeft(g, a.getTitle(), ax + 54, y - 4, 16, got ? GOLD : Color.WHITE);
			drawTextLeft(g, a.getDescription(), ax + 54, y + 13, 12, got ? OK : LIGHT);
			row++;
		}

		// fish log
		int fx = 510;
		int fy = 100;
		panel(g, fx, fy, 420, 560, "FISH LOG " + (save.fishCaughtCount() + (save.hasCaughtLobster() ? 1 : 0)) + "/"
				+ (Species4_1.targetCount() + 1));
		int k = 0;
		for (Species4_1 s : Species4_1.values())
		{
			if (!s.isTarget())
			{
				continue;
			}
			drawLogEntry(g, fx, fy, k++, s.getShortName(), s.frameName((int) (tick / 9 % Species4_1.FRAMES)), save.hasCaught(s));
		}
		drawLogEntry(g, fx, fy, k, "Spiny Lobster", "lobster_walk_" + (tick / 10 % 4) + ".png", save.hasCaughtLobster());

		// career
		int cx = 946;
		int cy = 100;
		panel(g, cx, cy, 374, 560, "CAREER");
		String[][] stats = {
			{ "Day", Integer.toString(save.getDay()) },
			{ "Bank", TripReport4_1.money(save.getMoney()) },
			{ "Total earned", TripReport4_1.money(save.getEarned()) },
			{ "Trips", Integer.toString(save.getTrips()) },
			{ "Fish speared", Integer.toString(save.getFishTotal()) },
			{ "Lobsters", Integer.toString(save.getBugsTotal()) },
			{ "Photos sold", Integer.toString(save.getPhotosTotal()) },
			{ "Sharks pushed away", Integer.toString(save.getSharksPushed()) },
			{ "Fish lost to sharks", Integer.toString(save.getStolen()) },
			{ "Citations", Integer.toString(save.getCitations()) },
			{ "Blackouts", Integer.toString(save.getBlackouts()) },
			{ "Sick days", Integer.toString(save.getSickTimes() * 2) },
			{ "Clean streak", save.getCleanStreak() + " trips" },
		};
		for (int i = 0; i < stats.length; i++)
		{
			drawTextLeft(g, stats[i][0], cx + 20, cy + 66 + i * 26, 16, LIGHT);
			drawTextRight(g, stats[i][1], cx + 354, cy + 66 + i * 26, 16, Color.WHITE);
		}
		int gy = cy + 66 + stats.length * 26 + 8;
		drawTextLeft(g, "Gear " + save.everOwnedCount() + "/" + Gear4_1.values().length, cx + 20, gy, 16, GOLD);
		int i = 0;
		for (Gear4_1 gear : Gear4_1.values())
		{
			double ix = cx + 30 + (i % 6) * 56;
			double iy = gy + 30 + (i / 6) * 46;
			if (save.everOwned(gear))
			{
				drawFit(g, Assets4_1.get(gear.getIcon()), ix, iy, 42, 40);
			}
			else
			{
				drawFit(g, shadow(gear.getIcon()), ix, iy, 42, 40);
			}
			i++;
		}
		drawTextRight(g, "Sites " + save.visitedCount() + "/" + DiveSite4_1.values().length, cx + 354, gy, 16, GOLD);
	}

	private void drawLogEntry(Graphics2D g, int px, int py, int k, String name, String sprite, boolean caught)
	{
		int col = k % 2;
		int row = k / 2;
		int x = px + 16 + col * 198;
		int y = py + 52 + row * 100;
		g.setColor(caught ? new Color(20, 60, 50, 200) : new Color(20, 30, 50, 200));
		g.fillRoundRect(x, y, 190, 92, 14, 14);
		drawFit(g, caught ? Assets4_1.get(sprite) : shadow(sprite), x + 95, y + 38, 150, 52);
		drawText(g, caught ? name : "???", x + 95, y + 82, 14, caught ? Color.WHITE : LIGHT);
	}
}
