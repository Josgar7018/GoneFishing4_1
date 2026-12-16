package goneFishing;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.MultipleGradientPaint;
import java.awt.RadialGradientPaint;
import java.awt.RenderingHints;
import java.awt.event.KeyEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Point2D;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.util.List;
import java.util.Random;

/**
 * The dive itself. Model4_1 runs the rules; this class draws everything
 * (reef, site scenery, lobsters, fish, the taxman, spear, dive light, weapon
 * or camera, HUD) and plays the sounds the model asks for.
 */
public class DisplayGame4_1 extends GamePanel4_1 {

	private static final long serialVersionUID = 1L;

	private static final int END_DELAY = 100;    // frames to show the ending moment before switching screens
	private static final double PX_PER_INCH = 120;
	private static final int THUMB_W = 240;
	private static final int THUMB_H = 158;

	private final Model4_1 model;
	private final Scenery4_1 scenery;
	private final BufferedImage background;
	private final BufferedImage darkness;
	private boolean ending;
	private boolean paused;
	private int recordedCitations;
	private boolean recordedLost;

	public DisplayGame4_1(View4_1 view, Model4_1 model)
	{
		super(view);
		this.model = model;
		Trip4_1 trip = model.getTrip();
		this.scenery = new Scenery4_1(trip.getSite(), trip.isPolluted(), WIDTH, HEIGHT, new Random());
		this.background = Assets4_1.get(model.getDiveTime().getBackground());
		this.darkness = model.getDiveTime() == DiveTime4_1.NIGHT
				? FlashLightEntity4_1.buildDarkness(WIDTH, HEIGHT, model.getLight().getRadius(), !trip.hasFlashlight()) : null;
	}

	@Override
	protected void update()
	{
		if (controller.consume(KeyEvent.VK_P) && !model.isOver())
		{
			paused = !paused;
		}
		if (paused)
		{
			return;
		}
		model.update(controller);
		if (view != null && (model.getCitations().size() != recordedCitations || model.isLostWeapon() != recordedLost))
		{
			recordedCitations = model.getCitations().size();
			recordedLost = model.isLostWeapon();
			view.getSave().recordPending(model);   // on disk now: quitting the game won't erase it
		}
		scenery.update();
		for (String s : model.drainSounds())
		{
			Sound4_1.play(s);
		}
		for (String s : scenery.drainSounds())
		{
			Sound4_1.play(s);
		}
		Model4_1.Photo photo = model.consumeNewPhoto();
		if (photo != null)
		{
			photo.setThumbnail(thumbnail(photo));
		}

		Point2D wash = scenery.propWash();
		if (wash != null && tick % 3 == 0)
		{
			spawnBubble(wash.getX() + RNG.nextDouble() * 30 - 15, wash.getY() + RNG.nextDouble() * 20, 0.3 + RNG.nextDouble() * 0.5, -20);
		}
		Model4_1.Shot shot = model.getShot();
		if (shot != null && !shot.isGrab() && model.getWeapon() == Weapon4_1.SPEARGUN && tick % 2 == 0)
		{
			spawnBubble(shot.currentX(), shot.currentY(), 0.25 + RNG.nextDouble() * 0.2, -20);   // spear trail
		}
		if (tick % 45 == 0)
		{
			spawnBubble(RNG.nextDouble() * getWidth(), getHeight() - 30, 0.3 + RNG.nextDouble() * 0.4, -20);
		}
		List<FishEntity4_1> fish = model.getFish();
		if (tick % 70 == 0 && !fish.isEmpty())
		{
			FishEntity4_1 f = fish.get(RNG.nextInt(fish.size()));
			spawnBubble(f.getX() + f.getDirection() * f.getWidth() / 2, f.getY(), 0.3, -20);
		}
		for (LobsterEntity4_1 l : model.getLobsters())
		{
			if (l.getState() == LobsterEntity4_1.State.BOLTING && tick % 2 == 0)
			{
				spawnBubble(l.getX(), l.getY(), 0.3 + RNG.nextDouble() * 0.3, -20);   // tail-flip wake
			}
		}
		if (model.getOutcome() == Model4_1.Outcome.BLACKOUT && model.getEndTimer() < 70 && tick % 2 == 0)
		{
			// the last breath escapes
			spawnBubble(centerX() + RNG.nextDouble() * 120 - 60, getHeight() - 60, 0.5 + RNG.nextDouble() * 0.7, -20);
		}
		if ((model.getOutcome() == Model4_1.Outcome.SURFACED || model.getPhase() == Model4_1.Phase.SURFACE) && tick % 3 == 0)
		{
			spawnBubble(RNG.nextDouble() * getWidth(), getHeight(), 0.4 + RNG.nextDouble() * 0.6, -20);
		}
		if (model.isOver() && model.getEndTimer() >= END_DELAY && !ending)
		{
			ending = true;
			if (view != null)
			{
				view.showEnding(model);
			}
		}
	}

	@Override
	protected void draw(Graphics2D g)
	{
		drawWorld(g);
		drawBubbles(g);
		drawSpear(g);
		drawEffects(g, false);
		if (darkness != null)
		{
			FlashLightEntity4_1 light = model.getLight();
			g.drawImage(darkness, (int) Math.round(light.getX() - WIDTH), (int) Math.round(light.getY() - HEIGHT), null);
		}
		drawEffects(g, true);

		PlayerEntity4_1 player = model.getPlayer();
		boolean surface = model.getPhase() == Model4_1.Phase.SURFACE && !model.isOver();
		if (!model.isMeasuring() && !surface && !model.isLostWeapon())
		{
			player.draw(g);
			if (!model.isOver())
			{
				if (model.getMode() == GameMode4_1.PHOTO)
				{
					drawViewfinder(g);
				}
				else
				{
					player.drawCrosshair(g);
					drawHoverLabel(g);
				}
			}
		}
		drawSharkMeter(g);
		if (surface)
		{
			drawSurface(g);
		}
		drawHud(g);
		if (model.isMeasuring())
		{
			drawMeasuring(g);
		}
		drawEndingMoment(g);
		if (paused)
		{
			dim(g, 150);
			drawText(g, "PAUSED", centerX(), centerY(), 56, Color.WHITE);
			drawText(g, "Press P to keep diving", centerX(), centerY() + 50, 22, new Color(200, 225, 255));
		}
	}

	/** The scene without any HUD: background, scenery, animals. Also used for photo thumbnails. */
	private void drawWorld(Graphics2D g)
	{
		boolean night = model.getDiveTime() == DiveTime4_1.NIGHT;
		drawCover(g, background);
		if (!night)
		{
			drawLightRays(g, model.getTrip().getSite().getScenery() == DiveSite4_1.Scenery.ISLAND ? 22 : 14);
		}
		scenery.drawBack(g);
		drawKelp(g, getWidth() * 0.30, 0.7, 2, 0.6f);
		drawKelp(g, getWidth() * 0.66, 0.75, 1, 0.65f);
		for (LobsterEntity4_1 l : model.getLobsters())
		{
			l.draw(g);
		}
		SharkEntity4_1 shark = model.getShark();
		boolean sharkFar = shark != null && shark.getZ() < 0.45 && shark.getState() == SharkEntity4_1.State.APPROACH;
		if (sharkFar)
		{
			shark.draw(g);
		}
		for (FishEntity4_1 f : model.getFishByDepth())
		{
			f.draw(g);
		}
		drawKelp(g, getWidth() * 0.05, 0.9, 0, 0.95f);
		drawKelp(g, getWidth() * 0.94, 0.95, 3, 0.95f);
		scenery.drawFront(g);
		if (shark != null && !sharkFar)
		{
			shark.draw(g);
		}
	}

	/** Grabs what's inside the viewfinder as a small picture (blurred if out of focus). */
	private BufferedImage thumbnail(Model4_1.Photo p)
	{
		if (getWidth() <= 0 || getHeight() <= 0)
		{
			return null;
		}
		BufferedImage full = new BufferedImage(getWidth(), getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D fg = full.createGraphics();
		drawWorld(fg);
		fg.dispose();
		int x0 = (int) Math.max(0, Math.min(getWidth() - Model4_1.VIEW_W, p.getX() - Model4_1.VIEW_W / 2.0));
		int y0 = (int) Math.max(0, Math.min(getHeight() - Model4_1.VIEW_H, p.getY() - Model4_1.VIEW_H / 2.0));
		BufferedImage thumb = new BufferedImage(THUMB_W, THUMB_H, BufferedImage.TYPE_INT_ARGB);
		Graphics2D tg = thumb.createGraphics();
		tg.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		tg.drawImage(full, 0, 0, THUMB_W, THUMB_H, x0, y0, x0 + Model4_1.VIEW_W, y0 + Model4_1.VIEW_H, null);
		tg.dispose();
		int passes = p.getQuality() == Model4_1.Photo.Quality.SHARP ? 0 : p.getQuality() == Model4_1.Photo.Quality.SOFT ? 1 : 3;
		for (int i = 0; i < passes; i++)
		{
			thumb = blur(thumb);
		}
		return thumb;
	}

	private static BufferedImage blur(BufferedImage src)
	{
		int n = 5;
		float[] k = new float[n * n];
		java.util.Arrays.fill(k, 1f / (n * n));
		return new ConvolveOp(new Kernel(n, n, k), ConvolveOp.EDGE_NO_OP, null).filter(src, null);
	}

	private void drawSpear(Graphics2D g)
	{
		Model4_1.Shot shot = model.getShot();
		if (shot == null || shot.isGrab() || model.getWeapon() != Weapon4_1.SPEARGUN)
		{
			return;
		}
		BufferedImage spear = Assets4_1.get("spear_fly.png");
		double s = 0.8 - 0.5 * shot.progress();   // shrinks as it flies away from you
		int w = (int) Math.max(3, spear.getWidth() * s);
		int h = (int) (spear.getHeight() * s);
		AffineTransform old = g.getTransform();
		g.translate(shot.currentX(), shot.currentY());
		g.rotate(shot.angle());
		g.drawImage(spear, -w / 2, 0, w, h, null);
		g.setTransform(old);
	}

	/** Hit bursts and zaps (under the darkness), floating text, flash and bite (on top of it). */
	private void drawEffects(Graphics2D g, boolean textLayer)
	{
		for (Model4_1.Effect e : model.getEffects())
		{
			switch (e.getType())
			{
				case IMPACT:
					if (!textLayer)
					{
						drawCentered(g, Assets4_1.frame("impact", Math.min(3, e.getAge() / 4)), e.getX(), e.getY(), 1.6);
					}
					break;
				case SHOCK:
					if (!textLayer)
					{
						drawCentered(g, Assets4_1.frame("shock", e.getAge() / 3 % 3), e.getX(), e.getY(), 2.4);
					}
					else if (e.getAge() < 8)
					{
						g.setColor(new Color(255, 250, 150, 90 - e.getAge() * 10));
						g.fillRect(0, 0, getWidth(), getHeight());
					}
					break;
				case FLASH:
					if (textLayer)
					{
						g.setColor(new Color(255, 255, 255, Math.max(0, 200 - e.getAge() * 18)));
						g.fillRect(0, 0, getWidth(), getHeight());
					}
					break;
				case BITE:
					if (textLayer)
					{
						int a = Math.max(0, 170 - e.getAge() * 6);
						g.setColor(new Color(200, 0, 0, a));
						g.fillRect(0, 0, getWidth(), getHeight());
					}
					break;
				case FOAM:
					if (textLayer)
					{
						// rolled by the wave: white water, tumbling bubbles
						double left = 1 - e.getAge() / (double) e.getLife();
						g.setColor(new Color(240, 250, 255, (int) (235 * left)));
						g.fillRect(0, 0, getWidth(), getHeight());
						g.setColor(new Color(180, 220, 245, (int) (200 * left)));
						for (int k = 0; k < 40; k++)
						{
							double a = e.getAge() * 0.15 + k * 0.8;
							int bx = (int) (centerX() + Math.cos(a) * (60 + k * 14));
							int by = (int) (centerY() + Math.sin(a * 1.3) * (40 + k * 7));
							int r = 8 + k % 5 * 6;
							g.drawOval(bx - r, by - r, 2 * r, 2 * r);
						}
					}
					break;
				default:
					if (textLayer)
					{
						double a = 1 - e.getAge() / (double) e.getLife();
						drawText(g, e.getText(), e.getX(), e.getY() - e.getAge() * 0.8, 24, withAlpha(e.getColor(), a));
					}
					break;
			}
		}
	}

	/** Name + estimated size of the fish under your crosshair. You decide if it's legal. */
	private void drawHoverLabel(Graphics2D g)
	{
		FishEntity4_1 f = model.getHoverFish();
		if (f == null)
		{
			return;
		}
		Species4_1 s = f.getSpecies();
		PlayerEntity4_1 p = model.getPlayer();
		String name = s.getShortName().toUpperCase();
		String size = "~" + Species4_1.inches(Math.round(f.getSize() * 2) / 2.0);
		int have = 0;
		for (Model4_1.Kept k : model.getKept())
		{
			if (k.getSpecies() == s)
			{
				have++;
			}
		}
		String line2 = s.isMammal() ? "marine mammal" : size + (have > 0 ? "   on stringer: " + have : "");
		double lx = p.getX() + 48;
		double ly = p.getY() - 18;
		if (lx + 260 > getWidth())
		{
			lx = p.getX() - 308;
		}
		g.setColor(new Color(0, 10, 25, 170));
		g.fillRoundRect((int) lx - 10, (int) ly - 24, 270, 58, 12, 12);
		drawTextLeft(g, name, lx, ly, 20, Color.WHITE);
		drawTextLeft(g, line2, lx, ly + 24, 16, new Color(200, 225, 255));
	}

	/** Camera mode: viewfinder brackets plus the focus meter (hold, release in the green). */
	private void drawViewfinder(Graphics2D g)
	{
		PlayerEntity4_1 p = model.getPlayer();
		int vw = Model4_1.VIEW_W;
		int vh = Model4_1.VIEW_H;
		int x = (int) Math.round(p.getX() - vw / 2.0);
		int y = (int) Math.round(p.getY() - vh / 2.0);
		int n = model.framed().size();
		Color c = n > 0 ? new Color(255, 236, 120) : new Color(230, 240, 255);
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setStroke(new BasicStroke(4));
		g2.setColor(c);
		int L = 34;
		g2.drawLine(x, y, x + L, y);
		g2.drawLine(x, y, x, y + L);
		g2.drawLine(x + vw, y, x + vw - L, y);
		g2.drawLine(x + vw, y, x + vw, y + L);
		g2.drawLine(x, y + vh, x + L, y + vh);
		g2.drawLine(x, y + vh, x, y + vh - L);
		g2.drawLine(x + vw, y + vh, x + vw - L, y + vh);
		g2.drawLine(x + vw, y + vh, x + vw, y + vh - L);
		g2.setStroke(new BasicStroke(2));
		g2.drawLine((int) p.getX() - 10, (int) p.getY(), (int) p.getX() + 10, (int) p.getY());
		g2.drawLine((int) p.getX(), (int) p.getY() - 10, (int) p.getX(), (int) p.getY() + 10);
		g2.dispose();
		drawTextLeft(g, n == 0 ? "NO SUBJECT" : n + (n == 1 ? " ANIMAL" : " ANIMALS"), x + 6, y - 10, 16, c);
		drawTextRight(g, "SHOTS " + model.getShotsLeft(), x + vw - 4, y - 10, 16, c);

		// focus meter (like a power bar: hold to fill, let go in the green zone)
		int bw = 300;
		int bh = 18;
		int bx = (int) Math.round(p.getX() - bw / 2.0);
		int by = y + vh + 16;
		if (by + bh > getHeight() - 150)
		{
			by = y - 54;
		}
		g.setColor(new Color(0, 10, 25, 190));
		g.fillRoundRect(bx - 6, by - 6, bw + 12, bh + 12, 12, 12);
		if (model.isFocusing())
		{
			double sweet = model.getSweetSpot();
			int softL = (int) (bx + Math.max(0, sweet - Model4_1.SOFT_BAND) / Model4_1.FOCUS_MAX * bw);
			int softR = (int) (bx + Math.min(Model4_1.FOCUS_MAX, sweet + Model4_1.SOFT_BAND) / Model4_1.FOCUS_MAX * bw);
			int sharpL = (int) (bx + (sweet - Model4_1.SHARP_BAND) / Model4_1.FOCUS_MAX * bw);
			int sharpR = (int) (bx + (sweet + Model4_1.SHARP_BAND) / Model4_1.FOCUS_MAX * bw);
			g.setColor(new Color(240, 200, 60, 160));
			g.fillRect(softL, by, softR - softL, bh);
			g.setColor(new Color(80, 230, 110));
			g.fillRect(sharpL, by, sharpR - sharpL, bh);
			int nx = (int) (bx + model.getFocus() / Model4_1.FOCUS_MAX * bw);
			g.setColor(Color.WHITE);
			g.fillRect(nx - 2, by - 5, 5, bh + 10);
		}
		else
		{
			drawText(g, "HOLD SPACE TO FOCUS", bx + bw / 2.0, by + 15, 15, new Color(200, 225, 255));
		}
	}

	/** A ring around the taxman that fills while you point at it. */
	private void drawSharkMeter(Graphics2D g)
	{
		SharkEntity4_1 shark = model.getShark();
		if (shark == null || !shark.isApproaching() || model.isOver() || !model.isLitAt(shark.getX(), shark.getY()))
		{
			return;
		}
		double r = 40 + shark.scale() * 90;
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setStroke(new BasicStroke(5));
		g2.setColor(new Color(255, 80, 70, 120));
		g2.drawOval((int) (shark.getX() - r), (int) (shark.getY() - r), (int) (2 * r), (int) (2 * r));
		g2.setColor(new Color(120, 255, 140));
		g2.drawArc((int) (shark.getX() - r), (int) (shark.getY() - r), (int) (2 * r), (int) (2 * r), 90,
				(int) (-360 * shark.getPushFraction()));
		g2.dispose();
		if (tick / 12 % 2 == 0 && shark.getPushFraction() < 0.05)
		{
			drawText(g, "POINT AT IT!", shark.getX(), shark.getY() - r - 12, 22, new Color(255, 110, 90));
		}
	}

	/** Between breath holds: you're at the surface, breathing up. */
	private void drawSurface(Graphics2D g)
	{
		int h = getHeight();
		g.setPaint(new java.awt.GradientPaint(0, 0, new Color(200, 236, 255, 235), 0, (float) (h * 0.45), new Color(120, 190, 230, 120)));
		g.fillRect(0, 0, getWidth(), (int) (h * 0.45));
		g.setColor(new Color(255, 255, 255, 200));
		g.setStroke(new BasicStroke(4));
		int prev = 0;
		for (int x = 0; x <= getWidth(); x += 16)
		{
			int y = (int) (h * 0.45 + Math.sin(x * 0.02 + tick * 0.08) * 8);
			if (x > 0)
			{
				g.drawLine(x - 16, prev, x, y);
			}
			prev = y;
		}
		g.setStroke(new BasicStroke(1));
		drawText(g, "BREATHE UP", centerX(), h * 0.225, 48, new Color(20, 70, 120));
		int bw = 420;
		int bx = (int) (centerX() - bw / 2.0);
		int by = (int) (h * 0.265);
		g.setColor(new Color(20, 60, 100, 160));
		g.fillRoundRect(bx - 4, by - 4, bw + 8, 30, 14, 14);
		double r = model.getRecovery();
		g.setColor(r >= 1 ? new Color(70, 200, 110) : new Color(80, 170, 230));
		g.fillRoundRect(bx, by, (int) (bw * r), 22, 12, 12);
		int left = model.getDropsTotal() - model.getDropIndex();
		drawText(g, r >= 1 ? "READY  -  SPACE to drop (" + left + " left)" : "Rest twice as long as your dive...",
				centerX(), by + 58, 22, new Color(20, 60, 100));
		drawText(g, "E = head in and sell your catch", centerX(), by + 84, 18, new Color(30, 80, 120));
		if (model.getWaveWarn() > 0)
		{
			drawWave(g);
		}
		else
		{
			drawAdvisor(g);
		}
	}

	/** A set wave rolling in from the left. SPACE = duck dive under it. */
	private void drawWave(Graphics2D g)
	{
		double p = 1 - model.getWaveWarn() / (double) Model4_1.WAVE_WARNING;
		int h = getHeight();
		int front = (int) (getWidth() * (0.15 + 0.6 * p));
		int top = (int) (h * (0.38 - 0.3 * p));
		java.awt.geom.Path2D wave = new java.awt.geom.Path2D.Double();
		wave.moveTo(0, h * 0.5);
		wave.lineTo(0, top);
		wave.curveTo(front * 0.6, top - 30, front, top + 10, front + 30, top + 90);
		wave.curveTo(front - 20, top + 70, front - 60, top + 120, front - 40, h * 0.5);
		wave.closePath();
		g.setPaint(new java.awt.GradientPaint(0, top, new Color(40, 120, 180), 0, (float) (h * 0.5), new Color(20, 70, 130)));
		g.fill(wave);
		g.setColor(new Color(250, 255, 255));
		g.setStroke(new BasicStroke(10, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		java.awt.geom.Path2D lip = new java.awt.geom.Path2D.Double();
		lip.moveTo(0, top + 6);
		lip.curveTo(front * 0.6, top - 24, front, top + 16, front + 30, top + 90);
		g.draw(lip);
		g.setStroke(new BasicStroke(1));
		if (tick / 6 % 2 == 0)
		{
			drawText(g, "BIG SET! DUCK DIVE: SPACE", centerX() + 120, h * 0.56, 40, new Color(255, 110, 90));
		}
		int bw = 360;
		int bx = (int) (centerX() + 120 - bw / 2.0);
		g.setColor(new Color(0, 20, 40, 170));
		g.fillRoundRect(bx, (int) (h * 0.6), bw, 18, 10, 10);
		g.setColor(new Color(255, 110, 90));
		g.fillRoundRect(bx, (int) (h * 0.6), (int) (bw * (1 - p)), 18, 10, 10);
		if (!model.getTrip().hasFloat())
		{
			drawText(g, "No float line: the wave can rip your gun away!", centerX() + 120, h * 0.6 + 50, 18, Color.WHITE);
		}
	}

	/** Your dive buddy (shore) or the boat captain (charter, Baja) talks to you at the surface. */
	private void drawAdvisor(Graphics2D g)
	{
		boolean captain = model.isCaptain();
		String who = captain ? "CAPTAIN" : "YOUR BUDDY";
		Model4_1.Citation lesson = model.getLesson();
		boolean mexico = model.getTrip().getSite().isMexico();
		if (!model.isAskOpen() && lesson == null)
		{
			g.setColor(new Color(0, 20, 40, 160));
			g.fillRoundRect((int) centerX() - 280, (int) (getHeight() * 0.5), 560, 40, 16, 16);
			drawText(g, "Q = ask " + (captain ? "the captain" : "your buddy") + " about sizes and limits", centerX(),
					getHeight() * 0.5 + 27, 18, Color.WHITE);
			return;
		}
		int px = 60;
		int py = (int) (getHeight() * 0.48);
		int pw = getWidth() - 120;
		int ph = 236;
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(new Color(6, 18, 38, 235));
		g2.fillRoundRect(px, py, pw, ph, 24, 24);
		g2.setStroke(new BasicStroke(3));
		g2.setColor(lesson != null && !model.isAskOpen() ? new Color(226, 70, 60) : new Color(214, 170, 70));
		g2.drawRoundRect(px, py, pw, ph, 24, 24);
		g2.dispose();
		int frame = model.getPhaseFramesForView() < 120 ? (int) (tick / 7 % 2) : tick % 140 < 6 ? 2 : 1;
		drawCentered(g, Assets4_1.frame(captain ? "captain" : "buddy", frame), px + 110, py + ph / 2.0, 0.95);
		drawText(g, who, px + 110, py + ph - 14, 15, new Color(255, 214, 84));
		int tx = px + 230;
		if (model.isAskOpen())
		{
			drawTextLeft(g, who + ": Here's what you can take here.", tx, py + 36, 20, new Color(255, 214, 84));
			if (model.getMode() == GameMode4_1.LOBSTER)
			{
				String[] rules = { "Spiny lobster: carapace 3-1/4 in. or more", "Hands only, limit 7 per person",
					"Carry a gauge + your report card", "Short? Let it go right away (X)" };
				for (int k = 0; k < rules.length; k++)
				{
					drawTextLeft(g, rules[k], tx, py + 72 + k * 30, 18, Color.WHITE);
				}
				return;
			}
			int k = 0;
			StringBuilder hands = new StringBuilder();
			for (Species4_1 s : Species4_1.values())
			{
				if (!model.getTrip().getSite().hasSpecies(s))
				{
					continue;
				}
				if (s.isProtected())
				{
					hands.append(hands.length() > 0 ? ", " : "").append(s.getShortName());
					continue;
				}
				int col = k / 5;
				int row = k % 5;
				String size = s.getMinSize() > 0 ? Species4_1.inches(s.getMinSize()) : "any size";
				String limit = mexico ? "" : "  limit " + s.getBagLimit();
				drawTextLeft(g, s.getShortName(), tx + col * 450, py + 70 + row * 26, 17, Color.WHITE);
				drawTextLeft(g, size + limit, tx + col * 450 + 190, py + 70 + row * 26, 16, new Color(150, 230, 160));
				k++;
			}
			String foot = (mexico ? "Mexico: 5 fish total.  " : "") + "Hands off: " + hands;
			drawTextLeft(g, foot.length() > 95 ? foot.substring(0, 94) + "." : foot, tx, py + ph - 22, 15, new Color(255, 140, 120));
			return;
		}
		drawTextLeft(g, who + ": " + lesson.headline(mexico), tx, py + 40, 21, new Color(255, 120, 100));
		String[] lines = lesson.lesson(mexico);
		for (int k = 0; k < lines.length; k++)
		{
			drawTextLeft(g, lines[k], tx, py + 82 + k * 30, 19, Color.WHITE);
		}
		drawTextLeft(g, "The warden checks every catch at the dock.   Q = ask about other fish", tx, py + ph - 22, 15,
				new Color(200, 225, 255));
	}

	/** Lobster gauge: compare the carapace to the 3-1/4 inch mark, then keep or release. */
	private void drawMeasuring(Graphics2D g)
	{
		dim(g, 150);
		int pw = 820;
		int ph = 420;
		int px = (int) Math.round(centerX() - pw / 2.0);
		int py = (int) Math.round(centerY() - ph / 2.0);
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2.setColor(new Color(10, 26, 52, 235));
		g2.fillRoundRect(px, py, pw, ph, 30, 30);
		g2.setStroke(new BasicStroke(3));
		g2.setColor(new Color(214, 170, 70));
		g2.drawRoundRect(px, py, pw, ph, 30, 30);
		g2.dispose();

		boolean gauge = model.getTrip().hasGauge();
		drawText(g, gauge ? "MEASURE IT" : "NO GAUGE!", centerX(), py + 50, 36, gauge ? Color.WHITE : new Color(255, 120, 100));
		drawText(g, gauge ? "Carapace: back of the eye socket to the back edge of the shell"
				: "You can't measure it. Divers must carry a lobster gauge.", centerX(), py + 82, 17, new Color(200, 225, 255));
		BufferedImage lob = Assets4_1.frame("lobster_walk", model.getMeasureAge() / 10 % 4);
		drawFit(g, lob, centerX(), py + 170, 380, 150);

		if (gauge)
		{
			double x0 = centerX() - 2.5 * PX_PER_INCH;
			int ry = py + 290;
			g.setColor(new Color(230, 196, 110));
			g.fillRect((int) x0, ry, (int) (5 * PX_PER_INCH), 26);
			g.setColor(new Color(60, 44, 20));
			g.setFont(font(14));
			for (int q = 0; q <= 20; q++)
			{
				int tx = (int) Math.round(x0 + q * PX_PER_INCH / 4);
				int len = q % 4 == 0 ? 18 : q % 2 == 0 ? 12 : 7;
				g.fillRect(tx, ry, 2, len);
				if (q % 4 == 0)
				{
					g.drawString(Integer.toString(q / 4), tx + 4, ry + 24);
				}
			}
			int legalX = (int) Math.round(x0 + LobsterEntity4_1.LEGAL_SIZE * PX_PER_INCH);
			g.setColor(new Color(230, 40, 40));
			g.fillRect(legalX - 2, ry - 46, 4, 74);
			drawText(g, "3-1/4 in. LEGAL", legalX, ry + 52, 16, new Color(255, 120, 110));
			double wiggle = Math.sin(model.getMeasureAge() * 0.25) * 0.04;
			double size = model.getMeasuringSize() + wiggle;
			g.setColor(new Color(176, 80, 40));
			g.fillRoundRect((int) x0, ry - 34, (int) Math.round(size * PX_PER_INCH), 26, 10, 10);
			g.setColor(new Color(236, 156, 76));
			g.drawRoundRect((int) x0, ry - 34, (int) Math.round(size * PX_PER_INCH), 26, 10, 10);
		}
		else
		{
			drawText(g, "???", centerX(), py + 300, 60, new Color(255, 214, 84));
		}
		drawText(g, "K = KEEP          X = RELEASE", centerX(), py + ph - 30, 26, new Color(255, 226, 120));
	}

	private void drawHud(Graphics2D g)
	{
		Graphics2D g2 = (Graphics2D) g.create();
		g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		int w = getWidth();

		// breath (top left)
		g2.setColor(new Color(0, 10, 25, 170));
		g2.fillRoundRect(16, 16, 400, 86, 18, 18);
		double air = model.getAirFraction();
		boolean surface = model.getPhase() == Model4_1.Phase.SURFACE;
		Color airColor = air > 0.5 ? new Color(80, 220, 120) : air > 0.25 ? new Color(240, 200, 60) : new Color(240, 80, 60);
		if (air <= 0.25 && tick / 10 % 2 == 0)
		{
			airColor = airColor.brighter();
		}
		double shown = surface ? model.getRecovery() : air;
		g2.setColor(new Color(255, 255, 255, 40));
		g2.fillRoundRect(110, 32, 280, 24, 12, 12);
		g2.setColor(surface ? new Color(80, 170, 230) : airColor);
		g2.fillRoundRect(110, 32, (int) (280 * shown), 24, 12, 12);
		g2.setColor(new Color(255, 255, 255, 140));
		g2.setStroke(new BasicStroke(2));
		g2.drawRoundRect(110, 32, 280, 24, 12, 12);
		g2.setColor(new Color(0, 10, 25, 170));
		g2.fillRoundRect(w - 396, 16, 380, 104, 18, 18);
		g2.dispose();
		drawTextLeft(g, surface ? "REST" : "BREATH", 30, 52, 20, Color.WHITE);
		String breathLine = surface ? "on the surface" : String.format("%.0f sec", Math.ceil(model.getAirSeconds()));
		drawTextLeft(g, "DIVE " + model.getDropIndex() + "/" + model.getDropsTotal() + "   " + breathLine, 30, 86, 18,
				new Color(200, 225, 255));

		// catch (top right)
		GameMode4_1 mode = model.getMode();
		List<Species4_1> caught = model.getCaught();
		int bugs = model.getLobsterBag().size();
		if (mode == GameMode4_1.LOBSTER)
		{
			drawTextLeft(g, "BUGS " + bugs + "/" + Model4_1.LOBSTER_LIMIT, w - 380, 48, 22, Color.WHITE);
			if (!model.getIllegalBugs().isEmpty())
			{
				drawTextLeft(g, "+" + model.getIllegalBugs().size() + " ILLEGAL", w - 240, 48, 16, new Color(255, 100, 90));
			}
		}
		else if (mode == GameMode4_1.PHOTO)
		{
			drawTextLeft(g, "PHOTOS " + model.getPhotos().size(), w - 380, 48, 22, Color.WHITE);
		}
		else
		{
			boolean mexico = model.getTrip().getSite().isMexico();
			drawTextLeft(g, "STRINGER " + caught.size() + (mexico ? "/" + Model4_1.MEXICO_LIMIT : ""), w - 380, 48, 22, Color.WHITE);
			int bad = model.getIllegalFish().size() + model.getIllegalBugs().size();
			if (bad > 0)
			{
				drawTextLeft(g, "+" + bad + " ILLEGAL", w - 210, 48, 16, new Color(255, 100, 90));
			}
		}
		drawTextRight(g, "$" + model.getScore(), w - 32, 48, 24, new Color(255, 226, 120));
		int slot = 0;
		if (mode == GameMode4_1.PHOTO)
		{
			List<Model4_1.Photo> photos = model.getPhotos();
			for (int i = Math.max(0, photos.size() - 5); i < photos.size(); i++, slot++)
			{
				BufferedImage t = photos.get(i).getThumbnail();
				int tx = w - 372 + slot * 70;
				g.setColor(Color.WHITE);
				g.fillRect(tx - 2, 68, 64, 44);
				if (t != null)
				{
					g.drawImage(t, tx, 70, 60, 40, null);
				}
			}
		}
		for (int i = 0; i < Math.min(caught.size(), 6) && slot < 6; i++, slot++)
		{
			drawFit(g, caught.get(i).image(0, true), w - 350 + slot * 60, 88, 54, 34);
		}
		BufferedImage bug = Assets4_1.get("lobster_walk_0.png");
		for (int i = 0; i < bugs && slot < 6; i++, slot++)
		{
			drawFit(g, bug, w - 350 + slot * 60, 88, 54, 30);
		}
		if (mode == GameMode4_1.SPEARFISHING && model.hasLobsters())
		{
			drawTextRight(g, "BUGS " + bugs, w - 32, 112, 16, new Color(236, 156, 76));
		}

		// weapon status (bottom left)
		PlayerEntity4_1 p = model.getPlayer();
		Color status = p.getState() == PlayerEntity4_1.State.EMPTY ? new Color(255, 170, 60) : new Color(200, 230, 255);
		drawTextLeft(g, p.getWeapon().getDisplayName().toUpperCase(), 24, getHeight() - 56, 22, Color.WHITE);
		drawTextLeft(g, model.isLostWeapon() ? "GONE" : p.statusText(), 24, getHeight() - 26, 20,
				model.isLostWeapon() ? new Color(255, 110, 100) : status);
		drawTextRight(g, model.getTrip().getSite().getDisplayName().toUpperCase(), w - 24, getHeight() - 26, 16,
				new Color(200, 225, 255));

		// controls hint for the first few seconds
		int secs = model.getSecondsUnderwater();
		if (secs < 8 && !model.isMeasuring() && !surface)
		{
			double a = secs < 6 ? 1 : 1 - (secs - 6) / 2.0;
			String hint;
			if (mode == GameMode4_1.LOBSTER)
			{
				hint = "ARROWS aim   " + (model.getTrip().hasFlashlight() ? "WASD light   " : "") + "SPACE grab   K keep   X release   E go up";
			}
			else if (mode == GameMode4_1.PHOTO)
			{
				hint = "ARROWS aim   HOLD SPACE focus, LET GO to shoot   E go up   P pause";
			}
			else
			{
				hint = "ARROWS aim   SPACE shoot   " + (p.getWeapon() == Weapon4_1.SPEARGUN ? "R reload   " : "")
						+ (model.getDiveTime() == DiveTime4_1.NIGHT ? (model.getTrip().hasFlashlight() ? "WASD light   " : "")
								+ "G grab lobster   " : "") + "E go up for air";
			}
			drawText(g, hint, centerX(), 204, 18, withAlpha(new Color(220, 235, 255), a));
		}
		if (model.getMessageTimer() > 0)
		{
			double a = Math.min(1, model.getMessageTimer() / 30.0);
			double my = surface ? 112 : 160;   // above the BREATHE UP title when you're on the surface
			drawText(g, model.getMessage(), centerX(), my, surface ? 24 : 28, withAlpha(model.getMessageColor(), a));
		}

		// low air: red pulsing edges
		if (!surface && air <= 0.25 && !model.isOver())
		{
			int alpha = (int) (60 + 50 * Math.sin(tick * 0.2));
			g.setPaint(new RadialGradientPaint(new Point2D.Double(centerX(), centerY()), (float) (getWidth() * 0.7),
					new float[] { 0.55f, 1f }, new Color[] { new Color(200, 0, 0, 0), new Color(200, 0, 0, alpha) },
					MultipleGradientPaint.CycleMethod.NO_CYCLE));
			g.fillRect(0, 0, getWidth(), getHeight());
		}
	}

	/** The second or two after the dive ends, before the ending screen. */
	private void drawEndingMoment(Graphics2D g)
	{
		if (!model.isOver())
		{
			return;
		}
		double t = Math.min(1.0, model.getEndTimer() / (double) END_DELAY);
		switch (model.getOutcome())
		{
			case BLACKOUT:
				double r = Math.max(1, (1 - t) * getWidth() * 0.8);
				g.setPaint(new RadialGradientPaint(new Point2D.Double(centerX(), centerY()), (float) r,
						new float[] { 0.3f, 1f }, new Color[] { new Color(0, 0, 0, 0), Color.BLACK },
						MultipleGradientPaint.CycleMethod.NO_CYCLE));
				g.fillRect(0, 0, getWidth(), getHeight());
				drawBubbles(g);
				drawText(g, "Everything is going dark...", centerX(), centerY(), 30, withAlpha(Color.WHITE, 1 - t * 0.5));
				break;
			default:
				g.setColor(new Color(210, 240, 255, (int) (200 * t)));
				g.fillRect(0, 0, getWidth(), getHeight());
				drawBubbles(g);
				String text = model.isLostWeapon() ? "Lost your " + model.getWeapon().getDisplayName().toLowerCase() + "! Swimming in..."
						: model.isNoBagEnding() ? "No lobster bag! Swimming it in..." : "Heading in...";
				drawText(g, text, centerX(), centerY(), 36, new Color(20, 60, 100));
				if (model.hasViolations() && t > 0.3)
				{
					drawText(g, "The game warden is waiting at the dock...", centerX(), centerY() + 46, 24, new Color(170, 40, 30));
				}
				break;
		}
	}

	public Model4_1 getModel()
	{
		return model;
	}
}
