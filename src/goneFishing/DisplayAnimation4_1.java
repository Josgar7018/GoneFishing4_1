package goneFishing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

/**
 * Animated title screen: kelp sways, fish swim past, bubbles rise and the
 * logo shines. Like the original, each launch features a random fish.
 */
public class DisplayAnimation4_1 extends GamePanel4_1 {

	private static final long serialVersionUID = 1L;

	private static final Species4_1[] FEATURED = { Species4_1.GARIBALDI, Species4_1.GIANT_SEA_BASS, Species4_1.SCORPIONFISH };

	private final List<FishEntity4_1> fish = new ArrayList<>();
	private final Species4_1 featured;
	private final SaveGame4_1 save;
	private final GameButton4_1 newGameButton;
	private int newGameArmed;

	public DisplayAnimation4_1(View4_1 view)
	{
		super(view);
		featured = FEATURED[RNG.nextInt(FEATURED.length)];
		save = view == null ? SaveGame4_1.fresh() : view.getSave();
		newGameButton = new GameButton4_1("New Game", BLUE, e -> newGame());
		boolean progress = save.hasProgress();
		if (progress)
		{
			add(buttonBar(
					new GameButton4_1("Continue", GREEN, e -> play()),
					newGameButton,
					new GameButton4_1("Quit", GRAY, e -> { if (view != null) view.quit(); })), BorderLayout.SOUTH);
		}
		else
		{
			add(buttonBar(
					new GameButton4_1("Start", GREEN, e -> newGame()),
					new GameButton4_1("Quit", GRAY, e -> { if (view != null) view.quit(); })), BorderLayout.SOUTH);
		}
		for (int i = 0; i < 4; i++)
		{
			addFish(true);
		}
	}

	private void play()
	{
		if (view != null)
		{
			view.showMap();
		}
	}

	/** Starting over wipes your career, so the button asks twice. */
	private void newGame()
	{
		if (save.hasProgress() && newGameArmed == 0)
		{
			newGameArmed = 240;
			newGameButton.setText("Erase career? Click again");
			revalidate();
			return;
		}
		if (view != null)
		{
			view.newGame();
		}
	}

	private void addFish(boolean onScreen)
	{
		Species4_1 s = RNG.nextInt(3) == 0 ? featured : Species4_1.random(RNG);
		if (s == Species4_1.WHITE_SHARK)
		{
			s = featured;
		}
		int dir = RNG.nextBoolean() ? 1 : -1;
		double depth = 0.6 + RNG.nextDouble() * 0.6;
		double y = HEIGHT * (0.48 + RNG.nextDouble() * 0.32);
		FishEntity4_1 f = new FishEntity4_1(s, 0, y, dir, depth, s.randomSpeed(RNG) * 1.2, RNG.nextDouble() * 6);
		if (onScreen)
		{
			f.setX(WIDTH * (0.1 + RNG.nextDouble() * 0.8));
		}
		else
		{
			f.setX(dir > 0 ? -f.getWidth() : WIDTH + f.getWidth());
		}
		fish.add(f);
	}

	@Override
	protected void update()
	{
		Iterator<FishEntity4_1> it = fish.iterator();
		while (it.hasNext())
		{
			FishEntity4_1 f = it.next();
			f.update();
			if (f.isGone(WIDTH))
			{
				it.remove();
			}
		}
		if (tick % 80 == 0 && fish.size() < 7)
		{
			addFish(false);
		}
		if (tick % 18 == 0)
		{
			spawnBubble(RNG.nextDouble() * WIDTH, HEIGHT - 20, 0.3 + RNG.nextDouble() * 0.6, 10);
		}
		if (newGameArmed > 0 && --newGameArmed == 0)
		{
			newGameButton.setText("New Game");
			revalidate();
		}
		if (controller.consume(KeyEvent.VK_ENTER) || controller.consume(KeyEvent.VK_SPACE))
		{
			if (save.hasProgress())
			{
				play();
			}
			else
			{
				newGame();
			}
		}
	}

	@Override
	protected void draw(Graphics2D g)
	{
		drawCover(g, Assets4_1.get("bg_day.png"));
		drawLightRays(g, 16);
		drawKelp(g, getWidth() * 0.22, 0.8, 1, 0.75f);
		drawKelp(g, getWidth() * 0.80, 0.85, 3, 0.75f);
		List<FishEntity4_1> sorted = new ArrayList<>(fish);
		sorted.sort(Comparator.comparingDouble(FishEntity4_1::getDepth));
		for (FishEntity4_1 f : sorted)
		{
			f.draw(g);
		}
		drawKelp(g, getWidth() * 0.05, 1.0, 0, 1f);
		drawKelp(g, getWidth() * 0.95, 1.0, 2, 1f);
		drawBubbles(g);

		int frame = (int) (tick / 6 % 40);
		double logoY = getHeight() * 0.27 + Math.sin(tick * 0.04) * 8;
		drawFit(g, Assets4_1.frame("title_logo", frame < 4 ? frame : 0), centerX(), logoY, 700, 260);
		AffineTransform old = g.getTransform();
		g.translate(centerX() + 315, logoY + 78);
		g.rotate(-0.18);
		double pulse = 1 + 0.06 * Math.sin(tick * 0.12);
		g.scale(pulse, pulse);
		drawText(g, "4.1", 0, 0, 66, new Color(110, 228, 255));
		g.setTransform(old);
		drawText(g, "A SAN DIEGO SPEARFISHING GAME", centerX(), logoY + 150, 24, new Color(220, 240, 255));
		if (tick / 30 % 2 == 0)
		{
			drawText(g, save.hasProgress() ? "PRESS ENTER TO CONTINUE" : "PRESS ENTER TO START", centerX(), logoY + 200, 26,
					new Color(255, 226, 120));
		}
		if (save.hasAchievement(Achievement4_1.ULTIMATE))
		{
			drawCentered(g, Assets4_1.get("icon_trophy.png"), centerX() - 260, logoY + 192, 0.9);
			drawText(g, "ULTIMATE SPEARO", centerX(), logoY + 240, 22, new Color(255, 214, 84));
		}
		String career = save.hasProgress()
				? "DAY " + save.getDay() + "   BANK " + TripReport4_1.money(save.getMoney()) + "   ACHIEVEMENTS "
						+ save.achievementCount() + "/" + Achievement4_1.values().length
				: "GOAL: CATCH EVERY FISH, BUY ALL THE GEAR, DIVE EVERY SITE";
		drawText(g, career, centerX(), getHeight() - 112, 20, new Color(255, 236, 170));
		if (save.isModded())
		{
			drawText(g, "MODDED SAVE: the save file was edited by hand", centerX(), getHeight() - 140, 16, new Color(255, 120, 110));
		}
		drawTextRight(g, Sound4_1.isMuted() ? "M  sound on" : "M  mute", getWidth() - 24, getHeight() - 24, 16,
				new Color(200, 225, 255));
	}
}
