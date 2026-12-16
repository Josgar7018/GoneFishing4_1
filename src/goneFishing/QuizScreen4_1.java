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
 * The shop worker's quiz before he sells you a license (or your freediving
 * certificate). Fast measuring board: a fish lands on the board, you have a
 * few seconds to call it: KEEP, TOO SHORT or PROTECTED. Lobster cards use the
 * gauge, and some cards are rule questions. 4 out of 5 to pass.
 *
 * The same screen runs the paid shifts you can take when you're broke:
 * deckhand for a charter captain, or a game warden ride-along. 8 cards,
 * $5 for every right call.
 */
public class QuizScreen4_1 extends GamePanel4_1 {

	private static final long serialVersionUID = 1L;

	private static final Color GOLD = new Color(255, 214, 84);
	private static final Color OK = new Color(120, 240, 140);
	private static final Color NO = new Color(255, 120, 110);
	private static final int PANEL_X = 560;
	private static final int PANEL_Y = 80;
	private static final int PANEL_W = 750;
	private static final int PANEL_H = 540;
	private static final int FEEDBACK_FRAMES = 130;

	private final SaveGame4_1 save;
	private final Gear4_1 item;        // null on a paid shift
	private final Quiz4_1.Kind kind;
	private int pay;
	private final List<Quiz4_1.Question> questions;
	private final boolean[] right;
	private int index;
	private int timer;
	private int chosen = -1;       // -1 = still thinking, -2 = ran out of time
	private int feedback;
	private boolean finished;
	private boolean passed;
	private int score;
	private int hover = -1;
	private final List<Achievement4_1> unlocked = new ArrayList<>();

	/** The shop worker's quiz before he sells you a license. */
	public QuizScreen4_1(View4_1 view, Gear4_1 item)
	{
		this(view, item, item.getQuiz());
	}

	/** A paid shift: CAPTAIN (deckhand) or WARDEN (ride-along). */
	public QuizScreen4_1(View4_1 view, Quiz4_1.Kind job)
	{
		this(view, null, job);
	}

	private QuizScreen4_1(View4_1 view, Gear4_1 item, Quiz4_1.Kind kind)
	{
		super(view);
		this.save = view == null ? SaveGame4_1.fresh() : view.getSave();
		this.item = item;
		this.kind = kind;
		this.questions = Quiz4_1.make(kind, view == null ? new java.util.Random(4) : view.getRng());
		this.right = new boolean[questions.size()];
		add(buttonBar(new GameButton4_1(kind.isShift() ? "Back to Map" : "Back to Shop", GRAY, e -> leave())), BorderLayout.SOUTH);
		MouseAdapter mouse = new MouseAdapter() {
			@Override
			public void mouseMoved(MouseEvent e)
			{
				hover = optionAt(e.getX(), e.getY());
				setCursor(Cursor.getPredefinedCursor(hover >= 0 ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
			}

			@Override
			public void mousePressed(MouseEvent e)
			{
				int o = optionAt(e.getX(), e.getY());
				if (o >= 0)
				{
					answer(o);
				}
			}
		};
		addMouseListener(mouse);
		addMouseMotionListener(mouse);
	}

	private Quiz4_1.Question question()
	{
		return questions.get(Math.min(index, questions.size() - 1));
	}

	private Rectangle optionRect(int i)
	{
		int n = question().getOptions().length;
		int w = n == 3 ? 230 : 300;
		int gap = 16;
		int total = n * w + (n - 1) * gap;
		int x0 = PANEL_X + (PANEL_W - total) / 2;
		return new Rectangle(x0 + i * (w + gap), PANEL_Y + PANEL_H - 104, w, 76);
	}

	private int optionAt(int x, int y)
	{
		if (finished || chosen != -1)
		{
			return -1;
		}
		for (int i = 0; i < question().getOptions().length; i++)
		{
			if (optionRect(i).contains(x, y))
			{
				return i;
			}
		}
		return -1;
	}

	/** Pick an answer for the current card. */
	void answer(int option)
	{
		if (finished || chosen != -1 || option >= question().getOptions().length)
		{
			return;
		}
		chosen = option;
		boolean ok = option == question().getAnswer();
		right[index] = ok;
		if (ok)
		{
			score++;
		}
		Sound4_1.play(ok ? "keep" : "buzzer");
		feedback = 0;
	}

	private void nextQuestion()
	{
		index++;
		chosen = -1;
		timer = 0;
		if (index >= questions.size())
		{
			finish();
		}
	}

	private void leave()
	{
		if (view != null)
		{
			if (kind.isShift())
			{
				view.showMap();
			}
			else
			{
				view.showShop();
			}
		}
	}

	private void finish()
	{
		finished = true;
		if (kind.isShift())
		{
			passed = true;
			pay = score * Quiz4_1.SHIFT_PAY_PER_CARD;
			save.workShift(pay, view == null ? new java.util.Random(4) : view.getRng());
			Sound4_1.play(pay > 0 ? "cash" : "buzzer");
			return;
		}
		passed = score >= Quiz4_1.PASS;
		if (passed && save.buy(item))
		{
			Sound4_1.play("cash");
		}
		else if (!passed)
		{
			Sound4_1.play("buzzer");
		}
		unlocked.addAll(save.quizDone(score));
		if (!unlocked.isEmpty())
		{
			Sound4_1.play("achievement");
		}
	}

	@Override
	protected void update()
	{
		if (finished)
		{
			if (controller.consume(KeyEvent.VK_ENTER) || controller.consume(KeyEvent.VK_SPACE))
			{
				leave();
			}
			return;
		}
		if (chosen == -1)
		{
			timer++;
			for (int k = 0; k < question().getOptions().length; k++)
			{
				if (controller.consume(KeyEvent.VK_1 + k) || controller.consume(KeyEvent.VK_NUMPAD1 + k))
				{
					answer(k);
				}
			}
			if (chosen == -1 && timer >= question().seconds() * FPS)
			{
				chosen = -2;   // too slow
				right[index] = false;
				Sound4_1.play("buzzer");
				feedback = 0;
			}
		}
		else
		{
			feedback++;
			if (feedback >= FEEDBACK_FRAMES || (feedback > 25 && (controller.consume(KeyEvent.VK_ENTER)
					|| controller.consume(KeyEvent.VK_SPACE))))
			{
				nextQuestion();
			}
		}
	}

	// ------------------------------------------------------------ drawing

	@Override
	protected void draw(Graphics2D g)
	{
		if (kind == Quiz4_1.Kind.CAPTAIN)
		{
			drawCover(g, Assets4_1.get("bg_dock.png"));
			drawCentered(g, Assets4_1.get("travel_charter.png"), 300, 560, 2.4);
			int f = clerkFrame();
			drawCentered(g, Assets4_1.frame("captain", f == 3 ? 0 : f == 2 ? 2 : f), 300, 388, 1.2);
		}
		else if (kind == Quiz4_1.Kind.WARDEN)
		{
			drawCover(g, Assets4_1.get("bg_dock.png"));
			BufferedImage warden = Assets4_1.frame("warden", (int) (tick / 12 % 4));
			drawCentered(g, warden, 290, getHeight() * 0.84 - warden.getHeight() * 1.3 / 2, 1.3);
		}
		else
		{
			BufferedImage bg = Assets4_1.get("bg_shop.png");
			drawCover(g, bg);
			drawCentered(g, Assets4_1.frame("clerk", clerkFrame()), 330, 392, 1.0);
			g.drawImage(bg, 240, 504, 1108, 644, 240, 504, 1108, 644, null);
		}
		drawBubble(g);

		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(new Color(6, 16, 34, 235));
		g2.fillRoundRect(PANEL_X, PANEL_Y, PANEL_W, PANEL_H, 26, 26);
		g2.setStroke(new BasicStroke(3));
		g2.setColor(new Color(214, 170, 70));
		g2.drawRoundRect(PANEL_X, PANEL_Y, PANEL_W, PANEL_H, 26, 26);
		g2.dispose();
		double cx = PANEL_X + PANEL_W / 2.0;
		drawText(g, kind.getTitle(), cx, PANEL_Y + 40, 26, GOLD);
		if (finished)
		{
			drawResults(g, cx);
			return;
		}
		drawText(g, "CARD " + (index + 1) + " / " + questions.size(), cx, PANEL_Y + 70, 17, new Color(200, 225, 255));
		for (int k = 0; k < questions.size(); k++)
		{
			Color c = k < index ? (right[k] ? OK : NO) : k == index ? Color.WHITE : new Color(255, 255, 255, 60);
			g.setColor(c);
			g.fillOval((int) (cx - (questions.size() - 1) * 13 - 7) + k * 26, PANEL_Y + 80, 14, 14);
		}

		// timer bar
		Quiz4_1.Question q = question();
		double left = chosen == -1 ? 1 - timer / (double) (q.seconds() * FPS) : 0;
		g.setColor(new Color(255, 255, 255, 40));
		g.fillRoundRect(PANEL_X + 40, PANEL_Y + 106, PANEL_W - 80, 12, 8, 8);
		g.setColor(left > 0.35 ? new Color(80, 210, 120) : new Color(240, 90, 60));
		g.fillRoundRect(PANEL_X + 40, PANEL_Y + 106, (int) ((PANEL_W - 80) * left), 12, 8, 8);

		switch (q.getType())
		{
			case BOARD:
				drawBoard(g, q, cx);
				break;
			case GAUGE:
				drawGauge(g, q, cx);
				break;
			default:
				drawChoice(g, q, cx);
				break;
		}
		for (int i = 0; i < q.getOptions().length; i++)
		{
			drawOption(g, q, i);
		}
	}

	private int clerkFrame()
	{
		if (tick < 70)
		{
			return tick / 8 % 2 == 0 ? 3 : 1;
		}
		if (chosen != -1 && feedback < 60)
		{
			return tick / 7 % 2 == 0 ? 0 : 1;
		}
		return tick % 140 < 6 ? 2 : 1;
	}

	private void drawBubble(Graphics2D g)
	{
		String text;
		Color c = new Color(30, 36, 56);
		if (finished && kind == Quiz4_1.Kind.CAPTAIN)
		{
			text = score >= 6 ? "Good eye, deckhand. Here's $" + pay + " for today. Go spend it on gear."
					: "You cost my divers some fish today. Here's $" + pay + ". Study up.";
		}
		else if (finished && kind == Quiz4_1.Kind.WARDEN)
		{
			text = score >= 6 ? "Sharp work. That's how we keep the kelp full of fish. $" + pay + " for today."
					: "You let some bad coolers slide. $" + pay + " for today.";
		}
		else if (finished)
		{
			text = passed ? "Rad, you know your stuff. Here's your " + item.getDisplayName() + "!"
					: "Nah bro. Study the fish cards before your next dive, then come back. No charge.";
		}
		else if (chosen == -2)
		{
			text = "Too slow! " + question().getExplain();
			c = new Color(170, 50, 40);
		}
		else if (chosen >= 0)
		{
			boolean ok = chosen == question().getAnswer();
			text = (ok ? "Yep! " : "Nope. ") + question().getExplain();
			c = ok ? new Color(30, 120, 60) : new Color(170, 50, 40);
		}
		else if (index == 0 && timer < 150)
		{
			text = "Whoa, hold up. " + kind.getGreeting();
		}
		else
		{
			text = kind == Quiz4_1.Kind.CAPTAIN ? "My diver wants to know: can he keep this one?"
					: kind == Quiz4_1.Kind.WARDEN ? "Next cooler. Legal, short, or protected?"
					: question().getType() == Quiz4_1.Type.CHOICE ? "Think fast..." : "Quick! What do you do with this one?";
		}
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
		wrap(g, text, x + 22, y + 44, w - 44, 19, c);
	}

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

	private static final java.util.Map<BufferedImage, Rectangle> BOUNDS = new java.util.WeakHashMap<>();

	/** The part of a sprite that isn't transparent (so the fish's nose and tail touch the marks). */
	private static Rectangle opaqueBounds(BufferedImage img)
	{
		return BOUNDS.computeIfAbsent(img, im -> {
			int minX = im.getWidth();
			int minY = im.getHeight();
			int maxX = -1;
			int maxY = -1;
			for (int y = 0; y < im.getHeight(); y++)
			{
				for (int x = 0; x < im.getWidth(); x++)
				{
					if (((im.getRGB(x, y) >>> 24) & 0xff) > 40)
					{
						minX = Math.min(minX, x);
						minY = Math.min(minY, y);
						maxX = Math.max(maxX, x);
						maxY = Math.max(maxY, y);
					}
				}
			}
			return maxX < 0 ? new Rectangle(0, 0, im.getWidth(), im.getHeight()) : new Rectangle(minX, minY, maxX - minX + 1, maxY - minY + 1);
		});
	}

	/** A yellow measuring board in inches with the fish laid nose-first against the stop. */
	private void drawBoard(Graphics2D g, Quiz4_1.Question q, double cx)
	{
		Species4_1 s = q.getSpecies();
		double size = q.getSize();
		BufferedImage img = s.image((int) (tick / 9) % Species4_1.FRAMES, false);   // facing left, toward the stop
		Rectangle b = opaqueBounds(img);
		int bx = PANEL_X + 50;
		int bw = PANEL_W - 100;
		double maxFishH = 130;
		double ppi = Math.min(bw / Math.max(24.0, size + 5), maxFishH * b.width / (b.height * size));
		int inchesShown = (int) Math.floor(bw / ppi);
		int by = PANEL_Y + 310;
		drawText(g, s.getDisplayName().toUpperCase(), cx, PANEL_Y + 150, 24, Color.WHITE);
		g.setColor(new Color(236, 204, 96));
		g.fillRect(bx, by, (int) (inchesShown * ppi) + 2, 34);
		g.setColor(new Color(150, 110, 40));
		g.fillRect(bx - 12, by - 140, 12, 174);   // nose stop
		g.setColor(new Color(60, 44, 20));
		g.setFont(font(13));
		for (int in = 0; in <= inchesShown; in++)
		{
			int tx = (int) Math.round(bx + in * ppi);
			int len = in % 6 == 0 ? 20 : in % 2 == 0 ? 12 : 7;
			g.fillRect(tx, by, 2, len);
			if (in % 6 == 0 && in > 0)
			{
				g.drawString(Integer.toString(in), tx + 3, by + 31);
			}
		}
		double fishPx = size * ppi;
		double fh = fishPx * b.height / b.width;
		g.drawImage(img, bx, (int) Math.round(by - fh + 4), (int) Math.round(bx + fishPx), by + 4,
				b.x, b.y, b.x + b.width, b.y + b.height, null);
		int tailX = (int) Math.round(bx + fishPx);
		g.setColor(new Color(255, 255, 255, 220));
		g.fillRect(tailX - 1, by - 16, 3, 52);
		drawText(g, "MEASURED: " + Species4_1.inches(size), cx, by + 80, 24, GOLD);
	}

	private void drawGauge(Graphics2D g, Quiz4_1.Question q, double cx)
	{
		drawText(g, "SPINY LOBSTER", cx, PANEL_Y + 158, 26, Color.WHITE);
		drawFit(g, Assets4_1.frame("lobster_walk", (int) (tick / 10 % 4)), cx, PANEL_Y + 220, 300, 100);
		double ppi = 120;
		double x0 = cx - 2.5 * ppi;
		int ry = PANEL_Y + 320;
		g.setColor(new Color(230, 196, 110));
		g.fillRect((int) x0, ry, (int) (5 * ppi), 26);
		g.setColor(new Color(60, 44, 20));
		g.setFont(font(14));
		for (int k = 0; k <= 40; k++)
		{
			int tx = (int) Math.round(x0 + k * ppi / 8);
			int len = k % 8 == 0 ? 18 : k % 4 == 0 ? 12 : k % 2 == 0 ? 8 : 5;
			g.fillRect(tx, ry, 1, len);
			if (k % 8 == 0)
			{
				g.drawString(Integer.toString(k / 8), tx + 4, ry + 24);
			}
		}
		int legalX = (int) Math.round(x0 + LobsterEntity4_1.LEGAL_SIZE * ppi);
		g.setColor(new Color(230, 40, 40));
		g.fillRect(legalX - 2, ry - 40, 4, 68);
		drawText(g, "3-1/4", legalX, ry + 46, 14, new Color(255, 120, 110));
		g.setColor(new Color(176, 80, 40));
		g.fillRoundRect((int) x0, ry - 30, (int) Math.round(q.getSize() * ppi), 22, 10, 10);
		drawText(g, "carapace", x0 + q.getSize() * ppi / 2, ry - 36, 13, new Color(236, 156, 76));
	}

	private void drawChoice(Graphics2D g, Quiz4_1.Question q, double cx)
	{
		wrapCentered(g, q.getPrompt(), cx, PANEL_Y + 200, PANEL_W - 100, 28);
	}

	private void wrapCentered(Graphics2D g, String text, double cx, int y, int maxW, int size)
	{
		g.setFont(font(size));
		List<String> lines = new ArrayList<>();
		StringBuilder line = new StringBuilder();
		for (String word : text.split(" "))
		{
			String test = line.length() == 0 ? word : line + " " + word;
			if (g.getFontMetrics().stringWidth(test) > maxW && line.length() > 0)
			{
				lines.add(line.toString());
				line = new StringBuilder(word);
			}
			else
			{
				line = new StringBuilder(test);
			}
		}
		lines.add(line.toString());
		for (int i = 0; i < lines.size(); i++)
		{
			drawText(g, lines.get(i), cx, y + i * (size + 12), size, Color.WHITE);
		}
	}

	private void drawOption(Graphics2D g, Quiz4_1.Question q, int i)
	{
		Rectangle r = optionRect(i);
		boolean answered = chosen != -1;
		Color fill = new Color(20, 50, 90);
		if (answered && i == q.getAnswer())
		{
			fill = new Color(40, 140, 70);
		}
		else if (answered && i == chosen)
		{
			fill = new Color(160, 50, 40);
		}
		else if (i == hover)
		{
			fill = new Color(34, 76, 130);
		}
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(fill);
		g2.fillRoundRect(r.x, r.y, r.width, r.height, 18, 18);
		g2.setStroke(new BasicStroke(2));
		g2.setColor(new Color(255, 255, 255, 90));
		g2.drawRoundRect(r.x, r.y, r.width, r.height, 18, 18);
		g2.dispose();
		String label = q.getOptions()[i];
		int size = label.length() > 22 ? 13 : label.length() > 14 ? 16 : 20;
		drawText(g, label, r.getCenterX(), r.y + 46, size, Color.WHITE);
		drawText(g, "[" + (i + 1) + "]", r.getCenterX(), r.y + 20, 13, GOLD);
	}

	private void drawResults(Graphics2D g, double cx)
	{
		if (kind.isShift())
		{
			drawText(g, score + " / " + questions.size(), cx, PANEL_Y + 170, 72, score >= 6 ? OK : NO);
			drawText(g, "RIGHT CALLS", cx, PANEL_Y + 220, 26, Color.WHITE);
			drawText(g, "PAY: " + TripReport4_1.money(pay), cx, PANEL_Y + 300, 44, new Color(255, 226, 120));
			drawText(g, "$" + Quiz4_1.SHIFT_PAY_PER_CARD + " per right call. A day went by.", cx, PANEL_Y + 350, 20, Color.WHITE);
			drawText(g, "Shifts are only for when you're broke: fishing pays way better.", cx, PANEL_Y + 380, 17,
					new Color(200, 225, 255));
			drawText(g, "ENTER / SPACE = back to the map", cx, PANEL_Y + PANEL_H - 20, 15, new Color(180, 200, 230));
			return;
		}
		drawText(g, score + " / " + questions.size(), cx, PANEL_Y + 170, 72, passed ? OK : NO);
		drawText(g, passed ? "PASSED!" : "NOT YET", cx, PANEL_Y + 230, 36, passed ? OK : NO);
		if (passed)
		{
			drawFit(g, Assets4_1.get(item.getIcon()), cx, PANEL_Y + 330, 180, 130);
			drawText(g, "You bought: " + item.getDisplayName() + "  (-" + TripReport4_1.money(item.getPrice()) + ")", cx,
					PANEL_Y + 430, 20, Color.WHITE);
		}
		else
		{
			drawText(g, "You need " + Quiz4_1.PASS + " right. Every dive starts with", cx, PANEL_Y + 310, 20, Color.WHITE);
			drawText(g, "the \"Know Your Target\" cards: study them!", cx, PANEL_Y + 340, 20, Color.WHITE);
		}
		for (int k = 0; k < unlocked.size(); k++)
		{
			drawText(g, "ACHIEVEMENT: " + unlocked.get(k).getTitle(), cx, PANEL_Y + 470 + k * 26, 18, GOLD);
		}
		drawText(g, "ENTER / SPACE = back to the shop", cx, PANEL_Y + PANEL_H - 20, 15, new Color(180, 200, 230));
	}

	// ------------------------------------------------------------ test helpers

	List<Quiz4_1.Question> getQuestions()
	{
		return questions;
	}

	boolean isFinished()
	{
		return finished;
	}

	boolean isPassed()
	{
		return passed;
	}

	int getIndex()
	{
		return index;
	}

	void skipFeedback()
	{
		if (chosen != -1)
		{
			nextQuestion();
		}
	}
}
