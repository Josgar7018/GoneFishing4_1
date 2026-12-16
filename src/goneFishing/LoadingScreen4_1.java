package goneFishing;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Animated loading screen: a freediver kicks across the screen while a
 * progress bar fills and a tip is shown.
 * PRELOAD really loads every image in the background; TRANSITION is a
 * short pause between screens.
 */
public class LoadingScreen4_1 extends GamePanel4_1 {

	private static final long serialVersionUID = 1L;

	public enum Mode { PRELOAD, TRANSITION }

	private static final String[] TIPS = {
		"Never dive alone: one up, one down.",
		"Know your target before you pull the trigger.",
		"Garibaldi are protected. Don't shoot the orange one.",
		"Kelp bass must be 14 inches. Sheephead 12. Halibut 22.",
		"White seabass must be 28 inches or longer.",
		"Breath holds are short. Press E to go up BEFORE you run out.",
		"Rest on the surface about twice as long as your dive.",
		"Shark coming at you? Point your speargun at it.",
		"A float keeps your catch off your body: fewer shark visits.",
		"No dive light? Night dives are almost pitch black.",
		"No lobster bag? You can only carry one bug home.",
		"Lobsters: hands only. Measure before you keep.",
		"After rain, stay out of the ocean for 72 hours.",
		"La Jolla Cove is a marine reserve: bring a camera, not a spear.",
		"In Mexico: freedive only, 5 fish a day, no lobsters.",
		"Broke? Work a shift as a deckhand or a warden ride-along.",
		"Big set wave on the surface? SPACE to duck dive under it.",
		"A float line keeps waves and sharks from taking your gun.",
		"The game warden checks your whole catch at the dock.",
		"At the surface, press Q to ask about sizes and limits.",
		"Clean catch, full limit, trophy fish: the fish market pays bonuses.",
		"Press M to mute or unmute the music.",
	};

	private final Mode mode;
	private final String title;
	private final Runnable next;
	private final String tip;
	private final int minFrames;
	private volatile double loadProgress;
	private volatile boolean loaded;
	private double shownProgress;
	private boolean finished;

	public LoadingScreen4_1(View4_1 view, Mode mode, String title, Runnable next)
	{
		super(view);
		this.mode = mode;
		this.title = title;
		this.next = next;
		this.tip = TIPS[RNG.nextInt(TIPS.length)];
		this.minFrames = mode == Mode.PRELOAD ? 150 : 100;
		for (int i = 0; i < 8; i++)
		{
			Assets4_1.frame("diver_swim", i);   // the loading animation itself must be ready right away
		}
	}

	@Override
	public void start()
	{
		super.start();
		if (mode == Mode.PRELOAD)
		{
			Thread loader = new Thread(() -> {
				List<String> names = Assets4_1.allImageNames();
				for (int i = 0; i < names.size(); i++)
				{
					Assets4_1.get(names.get(i));
					loadProgress = 0.85 * (i + 1) / names.size();
				}
				Sound4_1.preloadAll();
				loadProgress = 1;
				loaded = true;
			}, "image-loader");
			loader.setDaemon(true);
			loader.start();
		}
		else
		{
			loadProgress = 1;
			loaded = true;
		}
	}

	@Override
	protected void update()
	{
		double timeProgress = tick / (double) minFrames;
		shownProgress = Math.min(1, Math.min(loadProgress, timeProgress));
		if (tick % 9 == 0)
		{
			spawnBubble(diverX() + 110, diverY() - 18, 0.3 + RNG.nextDouble() * 0.4, 30);
		}
		boolean skip = mode == Mode.TRANSITION && controller.consume(KeyEvent.VK_ENTER);
		if (!finished && loaded && (tick >= minFrames || skip))
		{
			finished = true;
			if (next != null)
			{
				next.run();
			}
		}
	}

	private double diverX()
	{
		return (tick * 3.2) % (getWidth() + 500) - 250;
	}

	private double diverY()
	{
		return centerY() - 60 + Math.sin(tick * 0.05) * 12;
	}

	@Override
	protected void draw(Graphics2D g)
	{
		gradient(g, new Color(16, 66, 112), new Color(2, 10, 28));
		drawLightRays(g, 10);
		BufferedImage diver = Assets4_1.frame("diver_swim", (int) (tick / 5 % 8));
		drawCentered(g, diver, diverX(), diverY(), 1.25);
		drawBubbles(g);

		String dots = ".".repeat((int) (tick / 20 % 4)) + " ".repeat(3 - (int) (tick / 20 % 4));
		drawText(g, title + dots, centerX(), centerY() + 100, 40, Color.WHITE);

		int bw = 560;
		int bh = 26;
		int x = (int) (centerX() - bw / 2.0);
		int y = (int) (centerY() + 130);
		g.setColor(new Color(0, 0, 0, 130));
		g.fillRoundRect(x - 5, y - 5, bw + 10, bh + 10, 18, 18);
		g.setColor(new Color(40, 186, 236));
		g.fillRoundRect(x, y, (int) (bw * shownProgress), bh, 14, 14);
		g.setColor(new Color(255, 255, 255, 120));
		g.drawRoundRect(x, y, bw, bh, 14, 14);
		drawText(g, (int) Math.round(shownProgress * 100) + "%", centerX(), y + bh + 40, 22, new Color(200, 230, 255));
		drawText(g, "TIP: " + tip, centerX(), y + bh + 90, 22, new Color(255, 226, 120));
	}
}
