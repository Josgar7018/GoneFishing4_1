package goneFishing;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * The dive shop. The shop worker tells you about each item. Licenses come
 * with a quiz first: "Do you even know what you're hunting?"
 */
public class DiveShop4_1 extends GamePanel4_1 {

	private static final long serialVersionUID = 1L;

	private static final Color GOLD = new Color(255, 214, 84);
	private static final Color OK = new Color(120, 240, 140);
	private static final Color NO = new Color(255, 120, 110);
	private static final int COLS = 4;
	private static final int CELL_W = 176;
	private static final int CELL_H = 152;
	private static final int GRID_X = 560;
	private static final int GRID_Y = 84;

	private final SaveGame4_1 save;
	private final GameButton4_1 buyButton;
	private int selected;
	private int hover = -1;
	private String speech;
	private int speechTimer;
	private final List<Achievement4_1> toasts = new ArrayList<>();
	private int toastTimer;

	public DiveShop4_1(View4_1 view)
	{
		super(view);
		this.save = view == null ? SaveGame4_1.fresh() : view.getSave();
		buyButton = new GameButton4_1("Buy", GREEN, e -> buy());
		add(buttonBar(new GameButton4_1("Back to Map", GRAY, e -> { if (view != null) view.showMap(); }), buyButton),
				BorderLayout.SOUTH);
		MouseAdapter mouse = new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent e)
			{
				hover = cellAt(e.getX(), e.getY());
				setCursor(Cursor.getPredefinedCursor(hover >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
			}

			@Override
			public void mousePressed(MouseEvent e)
			{
				int c = cellAt(e.getX(), e.getY());
				if (c >= 0)
				{
					if (c == selected && e.getClickCount() >= 2)
					{
						buy();
					}
					select(c);
				}
			}
		};
		addMouseListener(mouse);
		addMouseMotionListener(mouse);
		if (!save.owns(Gear4_1.FISHING_LICENSE))
		{
			selected = Gear4_1.FISHING_LICENSE.ordinal();   // first thing every new spearo needs
		}
		speech = save.getTrips() == 0 && !save.owns(Gear4_1.FISHING_LICENSE)
				? "Welcome, grom! First thing you need: a fishing license. Hit Take Quiz + Buy." : "Hey bro, welcome back. What do you need?";
		speechTimer = 240;
		updateBuyText();
	}

	private Gear4_1 item()
	{
		return Gear4_1.values()[selected];
	}

	private void select(int i)
	{
		if (i != selected)
		{
			Sound4_1.play("click");
		}
		selected = i;
		speechTimer = 0;
		updateBuyText();
	}

	private void updateBuyText()
	{
		Gear4_1 g = item();
		String text = save.owns(g) ? "Owned" : g.getQuiz() != null ? "Take Quiz + Buy " + TripReport4_1.money(g.getPrice())
				: "Buy " + TripReport4_1.money(g.getPrice());
		if (!text.equals(buyButton.getText()))
		{
			buyButton.setText(text);
			revalidate();
		}
	}

	private void buy()
	{
		Gear4_1 g = item();
		if (save.owns(g))
		{
			say("You already have that one, bro.");
			return;
		}
		if (!save.canAfford(g.getPrice()))
		{
			Sound4_1.play("buzzer");
			say("That's " + TripReport4_1.money(g.getPrice()) + ". You've got " + TripReport4_1.money(save.getMoney()) + ". Go catch some fish!");
			return;
		}
		if (g.getQuiz() != null)
		{
			if (view != null)
			{
				view.showQuiz(g);
			}
			return;
		}
		if (save.buy(g))
		{
			Sound4_1.play("cash");
			say(thanks(g));
			toasts.addAll(save.checkAchievements());
			save.save();
			updateBuyText();
		}
	}

	private static String thanks(Gear4_1 g)
	{
		switch (g)
		{
			case SPEARGUN:
				return "Sick gun! Remember: R to reload after every shot.";
			case FLASHLIGHT:
				return "Now you can actually see at night. Use the edge of the beam on bugs.";
			case LOBSTER_BAG:
				return "Now you can carry a whole limit of bugs.";
			case LOBSTER_GAUGE:
				return "Measure every bug in the water. 3-1/4 inches or it goes back.";
			case CAMERA:
				return "La Jolla Cove is all yours. Get close to the seals!";
			case FINS:
				return "Long blades, long dives. +3 seconds per breath.";
			case FLOAT:
				return "Clip your stringer AND your gun to the float line. Waves and the taxman can't take them now.";
			default:
				return "Stoked! Good luck out there.";
		}
	}

	private void say(String text)
	{
		speech = text;
		speechTimer = 260;
	}

	private Rectangle cellRect(int i)
	{
		int c = i % COLS;
		int r = i / COLS;
		return new Rectangle(GRID_X + c * (CELL_W + 10), GRID_Y + r * (CELL_H + 10), CELL_W, CELL_H);
	}

	private int cellAt(int x, int y)
	{
		for (int i = 0; i < Gear4_1.values().length; i++)
		{
			if (cellRect(i).contains(x, y))
			{
				return i;
			}
		}
		return -1;
	}

	@Override
	protected void update()
	{
		int n = Gear4_1.values().length;
		if (controller.consume(KeyEvent.VK_RIGHT))
		{
			select((selected + 1) % n);
		}
		if (controller.consume(KeyEvent.VK_LEFT))
		{
			select((selected + n - 1) % n);
		}
		if (controller.consume(KeyEvent.VK_DOWN))
		{
			select((selected + COLS) % n);
		}
		if (controller.consume(KeyEvent.VK_UP))
		{
			select((selected + n - COLS) % n);
		}
		if (controller.consume(KeyEvent.VK_ENTER))
		{
			buy();
		}
		else if (controller.consume(KeyEvent.VK_ESCAPE) && view != null)
		{
			view.showMap();
		}
		if (speechTimer > 0)
		{
			speechTimer--;
		}
		if (!toasts.isEmpty())
		{
			if (toastTimer == 0)
			{
				Sound4_1.play("achievement");
			}
			toastTimer++;
			if (toastTimer > 150)
			{
				toasts.remove(0);
				toastTimer = 0;
			}
		}
	}

	@Override
	protected void draw(Graphics2D g)
	{
		BufferedImage bg = Assets4_1.get("bg_shop.png");
		drawCover(g, bg);
		// the shop worker stands behind the counter: draw him, then the counter again on top
		BufferedImage clerk = Assets4_1.frame("clerk", talkFrame());
		drawCentered(g, clerk, 330, 392, 1.0);
		g.drawImage(bg, 240, 504, 1108, 644, 240, 504, 1108, 644, null);

		g.setColor(new Color(4, 12, 28, 150));
		g.fillRoundRect(GRID_X - 16, GRID_Y - 16, COLS * (CELL_W + 10) + 22, 3 * (CELL_H + 10) + 22, 24, 24);
		for (int i = 0; i < Gear4_1.values().length; i++)
		{
			drawCell(g, i);
		}
		drawSpeech(g);
		g.setColor(new Color(6, 16, 34, 210));
		g.fillRoundRect(16, 10, 520, 50, 16, 16);
		drawTextLeft(g, "SAN DIEGO DIVE SHOP", 32, 44, 26, GOLD);
		drawTextRight(g, "BANK " + TripReport4_1.money(save.getMoney()), getWidth() - 30, 48, 26, new Color(255, 226, 120));
		drawTextRight(g, "Owned " + ownedCount() + "/" + Gear4_1.values().length, getWidth() - 30, 72, 16, new Color(200, 225, 255));
		drawToast(g);
	}

	private int ownedCount()
	{
		int n = 0;
		for (Gear4_1 gear : Gear4_1.values())
		{
			if (save.owns(gear))
			{
				n++;
			}
		}
		return n;
	}

	/** Clerk frames: 0 talking, 1 mouth shut, 2 blink, 3 shaka wave. */
	private int talkFrame()
	{
		if (tick < 70)
		{
			return tick / 8 % 2 == 0 ? 3 : 1;   // shaka hello
		}
		if (speechTimer > 0)
		{
			return tick / 7 % 2 == 0 ? 0 : 1;
		}
		return tick % 140 < 6 ? 2 : 1;
	}

	private void drawCell(Graphics2D g, int i)
	{
		Gear4_1 gear = Gear4_1.values()[i];
		Rectangle r = cellRect(i);
		boolean sel = i == selected;
		boolean owned = save.owns(gear);
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(sel ? new Color(18, 58, 100, 235) : new Color(8, 18, 38, 215));
		g2.fillRoundRect(r.x, r.y, r.width, r.height, 18, 18);
		g2.setStroke(new BasicStroke(sel ? 4 : 2));
		g2.setColor(sel ? GOLD : i == hover ? Color.WHITE : owned ? new Color(70, 200, 110, 160) : new Color(255, 255, 255, 60));
		g2.drawRoundRect(r.x, r.y, r.width, r.height, 18, 18);
		g2.dispose();
		drawFit(g, Assets4_1.get(gear.getIcon()), r.getCenterX(), r.y + 56, 110, 82);
		String name = gear.getDisplayName();
		drawText(g, name, r.getCenterX(), r.y + 118, name.length() > 16 ? 13 : 15, sel ? GOLD : Color.WHITE);
		String price = owned ? "OWNED" : TripReport4_1.money(gear.getPrice()) + (gear.getQuiz() != null ? " + quiz" : "");
		drawText(g, price, r.getCenterX(), r.y + 140, 15, owned ? OK : save.canAfford(gear.getPrice()) ? new Color(255, 226, 120) : NO);
	}

	private void drawSpeech(Graphics2D g)
	{
		int x = 30;
		int y = 74;
		int w = 500;
		int h = 190;
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(new Color(250, 248, 240));
		g2.fillRoundRect(x, y, w, h, 26, 26);
		g2.fillPolygon(new int[] { 300, 340, 322 }, new int[] { y + h - 2, y + h - 2, y + h + 34 }, 3);
		g2.setStroke(new BasicStroke(3));
		g2.setColor(new Color(40, 50, 70));
		g2.drawRoundRect(x, y, w, h, 26, 26);
		g2.dispose();
		Color ink = new Color(30, 36, 56);
		if (speechTimer > 0)
		{
			wrap(g, speech, x + 22, y + 44, w - 44, 20, ink);
			return;
		}
		Gear4_1 gear = item();
		drawTextLeft(g, gear.getDisplayName(), x + 22, y + 40, 24, new Color(20, 70, 140));
		String[] lines = gear.getLines();
		for (int k = 0; k < lines.length; k++)
		{
			drawTextLeft(g, lines[k], x + 22, y + 78 + k * 26, 18, ink);
		}
		String status;
		Color c;
		if (save.owns(gear))
		{
			status = "You own this.";
			c = new Color(30, 140, 60);
		}
		else if (gear.getQuiz() != null)
		{
			status = TripReport4_1.money(gear.getPrice()) + ". Pass my quiz first!";
			c = new Color(170, 100, 20);
		}
		else
		{
			status = TripReport4_1.money(gear.getPrice()) + (save.canAfford(gear.getPrice()) ? ". ENTER to buy." : ". Not enough cash.");
			c = save.canAfford(gear.getPrice()) ? new Color(30, 140, 60) : new Color(180, 50, 40);
		}
		drawTextLeft(g, status, x + 22, y + h - 24, 18, c);
	}

	/** Simple word wrap for the speech bubble. */
	private void wrap(Graphics2D g, String text, int x, int y, int maxW, int size, Color c)
	{
		g.setFont(font(size));
		StringBuilder line = new StringBuilder();
		int ly = y;
		for (String word : text.split(" "))
		{
			String test = line.length() == 0 ? word : line + " " + word;
			if (g.getFontMetrics().stringWidth(test) > maxW && line.length() > 0)
			{
				drawTextLeft(g, line.toString(), x, ly, size, c);
				line = new StringBuilder(word);
				ly += size + 10;
			}
			else
			{
				line = new StringBuilder(test);
			}
		}
		drawTextLeft(g, line.toString(), x, ly, size, c);
	}

	private void drawToast(Graphics2D g)
	{
		if (toasts.isEmpty())
		{
			return;
		}
		double slide = Math.min(1, toastTimer / 14.0) * Math.min(1, (150 - toastTimer) / 14.0);
		int w = 420;
		int x = (int) (getWidth() - (w + 20) * slide);
		int y = getHeight() - 200;
		g.setColor(new Color(10, 24, 50, 235));
		g.fillRoundRect(x, y, w, 80, 18, 18);
		drawFit(g, Assets4_1.get("icon_trophy.png"), x + 44, y + 40, 56, 60);
		drawTextLeft(g, "ACHIEVEMENT UNLOCKED", x + 86, y + 32, 16, GOLD);
		drawTextLeft(g, toasts.get(0).getTitle(), x + 86, y + 60, 22, Color.WHITE);
	}

	/** Test helper. */
	void selectItem(Gear4_1 g)
	{
		selected = g.ordinal();
		speechTimer = 0;
		updateBuyText();
	}

	/** Test helper: same as pressing Buy. */
	void pressBuy()
	{
		buy();
	}
}
