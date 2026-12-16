package goneFishing;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * A spiny lobster living in a rock crack on the bottom.
 *
 * HIDDEN:   only the antennae stick out (can't grab it yet).
 * PEEKING:  its head is out - grab it now.
 * WALKING:  it walks out along the sand, then back.
 * BOLTING:  spooked! It tail-flips backward, fast, off the nearest edge of the screen.
 * GONE:     taken or bolted. After a while a new lobster moves into the crack.
 *
 * Spook mechanic (like real lobsters): a lobster in your light freezes.
 * In the CENTER of the beam it gets spooked in about 3 seconds; at the EDGE
 * of the beam (50-70% out) it takes twice as long. Out of the light it calms
 * down slowly. Near the end it warns you: antennae flick fast and it scoots back.
 */
public class LobsterEntity4_1 extends Entity4_1 {

	public enum State { HIDDEN, PEEKING, WALKING, BOLTING, GONE }

	public static final double LEGAL_SIZE = 3.25;     // inches, carapace length
	public static final int SPOOK_FRAMES = 180;        // about 3 seconds in the center of the beam
	public static final double WARNING = 0.7;          // spook level where the twitching starts
	public static final int RESPAWN_FRAMES = 600;      // about 10 seconds until a new lobster moves in
	private static final double CENTER = 0.5;          // inside 50% of the light radius = center of the beam
	private static final double EDGE = 0.7;            // 50-70% = edge of the beam
	private static final int CALM_FRAMES = 600;        // out of the light it takes ~10 s to fully calm down

	private static final double CRACK_SCALE = 0.8;
	private static final double PEEK_SCALE = 0.55;
	private static final double WALK_SCALE = 0.48;

	private final double crackX;
	private final double crackY;
	private final double openX;      // where the crack opening is
	private final double openY;
	private final int screenW;
	private final Random rng;
	private double carapace;
	private State state;
	private int timer;
	private int nextChange;
	private int age;
	private int dir = 1;
	private double walkDist;
	private double offset;
	private boolean returning;
	private double spook;
	private boolean boltEvent;
	private int boltDir;
	private double vx;
	private double vy;

	public LobsterEntity4_1(double crackX, double crackY, double carapace, Random rng, boolean present, int screenW)
	{
		super(crackX, crackY, 60, 40, 0.6);
		this.crackX = crackX;
		this.crackY = crackY;
		this.openX = crackX - 7 * 4 * CRACK_SCALE;
		this.openY = crackY + 11 * 4 * CRACK_SCALE;
		this.screenW = screenW;
		this.rng = rng;
		this.carapace = carapace;
		this.state = present ? State.HIDDEN : State.GONE;
		this.nextChange = 60 + rng.nextInt(200);
		this.x = openX;
		this.y = openY;
	}

	/**
	 * One frame.
	 * @param lightX     center of the dive light
	 * @param lightY     center of the dive light
	 * @param lightRadius radius of the dive light
	 * @param night      false during the day (no light, no spooking)
	 */
	public void update(double lightX, double lightY, double lightRadius, boolean night)
	{
		age++;
		boolean out = state == State.PEEKING || state == State.WALKING;
		double frac = night ? Math.hypot(x - lightX, y - lightY) / lightRadius : 99;
		boolean inBeam = out && frac <= EDGE;

		// --- spook meter
		if (out && frac <= CENTER)
		{
			spook += 1.0 / SPOOK_FRAMES;
		}
		else if (out && frac <= EDGE)
		{
			spook += 0.5 / SPOOK_FRAMES;
		}
		else if (state != State.BOLTING)
		{
			spook = Math.max(0, spook - 1.0 / CALM_FRAMES);
		}
		if (out && spook >= 1)
		{
			bolt();
		}

		switch (state)
		{
			case HIDDEN:
				timer++;
				if (timer >= nextChange)
				{
					change(State.PEEKING, 140 + rng.nextInt(200));
				}
				break;
			case PEEKING:
				if (!inBeam)
				{
					timer++;   // frozen while the light is on it
				}
				if (timer >= nextChange)
				{
					if (rng.nextDouble() < 0.45)
					{
						dir = rng.nextBoolean() ? 1 : -1;
						walkDist = 80 + rng.nextDouble() * 150;
						offset = 0;
						returning = false;
						change(State.WALKING, 0);
					}
					else
					{
						change(State.HIDDEN, 90 + rng.nextInt(240));
					}
				}
				break;
			case WALKING:
				if (!inBeam)
				{
					offset += returning ? -speed : speed;
				}
				else if (isTwitching())
				{
					// scoots backward a little before it bolts
					offset += returning ? 0.4 : -0.4;
					offset = Math.max(0, offset);
				}
				if (!returning && offset >= walkDist)
				{
					returning = true;
				}
				if (returning && offset <= 0)
				{
					offset = 0;
					change(State.HIDDEN, 120 + rng.nextInt(240));
				}
				break;
			case BOLTING:
				vx = Math.max(-18, Math.min(18, vx + boltDir * 0.6));
				vy = Math.min(vy + 0.1, 1.5);
				x += vx;
				y += vy;
				if (x < -140 || x > screenW + 140)
				{
					change(State.GONE, 0);
				}
				break;
			default:
				timer++;
				break;
		}
		if (state == State.WALKING)
		{
			x = openX + dir * offset + dir * 40;
			y = openY - 8;
		}
		else if (state != State.BOLTING)
		{
			x = openX;
			y = openY;
		}
	}

	@Override
	public void update()
	{
		update(0, 0, 1, false);
	}

	private void change(State s, int wait)
	{
		state = s;
		timer = 0;
		nextChange = wait;
	}

	/** Tail-flip escape toward the nearest edge of the screen, tail first. */
	private void bolt()
	{
		if (state == State.PEEKING)
		{
			x = openX + 20;
			y = openY - 6;
		}
		boltDir = x < screenW / 2.0 ? -1 : 1;
		vx = boltDir * 6;
		vy = -2.5;
		spook = 0;
		boltEvent = true;
		change(State.BOLTING, 0);
	}

	/**
	 * Failed grab. A peeking lobster shoots back into its crack; a walking
	 * one bolts away. Returns true if it bolted.
	 */
	public boolean startle()
	{
		if (state == State.WALKING)
		{
			bolt();
			return true;
		}
		offset = 0;
		returning = false;
		spook = 0;
		change(State.HIDDEN, 200 + rng.nextInt(160));
		return false;
	}

	/** True once, right after the lobster starts bolting (for the sound + message). */
	public boolean consumeBoltEvent()
	{
		boolean e = boltEvent;
		boltEvent = false;
		return e;
	}

	public void take()
	{
		spook = 0;
		change(State.GONE, 0);
	}

	/** A new lobster moves into an empty crack after a while. */
	public boolean readyToRespawn()
	{
		return state == State.GONE && timer > RESPAWN_FRAMES;
	}

	public void respawn(double newCarapace)
	{
		carapace = newCarapace;
		spook = 0;
		x = openX;
		y = openY;
		change(State.HIDDEN, 60 + rng.nextInt(200));
	}

	/** Used by tests to put a lobster in a known state. */
	void forceState(State s)
	{
		change(s, 100000);
		if (s == State.WALKING)
		{
			dir = 1;
			walkDist = 200;
			offset = 60;
			returning = false;
			x = openX + dir * offset + dir * 40;
			y = openY - 8;
		}
	}

	// ------------------------------------------------------------ drawing

	public boolean isTwitching()
	{
		return (state == State.PEEKING || state == State.WALKING) && spook >= WARNING;
	}

	private BufferedImage sprite()
	{
		int f = isTwitching() ? age / 2 % 4 : age / 9 % 4;
		switch (state)
		{
			case PEEKING:
				return Assets4_1.frame("lobster_peek", f);
			case WALKING:
				String name = "lobster_walk_" + f + ".png";
				boolean facingRight = returning ? dir < 0 : dir > 0;
				return facingRight ? Assets4_1.get(name) : Assets4_1.flipped(name);
			case BOLTING:
				String flip = "lobster_flip_" + Math.min(2, timer / 3 % 3) + ".png";
				return boltDir < 0 ? Assets4_1.get(flip) : Assets4_1.flipped(flip);   // tail leads the way
			case HIDDEN:
				return Assets4_1.frame("lobster_antennae", f);
			default:
				return null;
		}
	}

	private double scale()
	{
		return state == State.WALKING || state == State.BOLTING ? WALK_SCALE : PEEK_SCALE;
	}

	/** Sprite rectangle on screen: x, y, width, height. */
	private double[] spriteBox()
	{
		BufferedImage img = sprite();
		double s = scale();
		double w = img.getWidth() * s;
		double h = img.getHeight() * s;
		if (state == State.WALKING || state == State.BOLTING)
		{
			return new double[] { x - w / 2, y - h / 2, w, h };
		}
		// peek / antennae sprites: their base (left, near bottom) sits in the crack opening
		double scoot = 0;
		if (isTwitching())
		{
			scoot = (spook - WARNING) / (1 - WARNING) * 12 + (age % 4 < 2 ? 1 : -1);
		}
		return new double[] { openX - 4 * 4 * s - scoot, openY - 30 * 4 * s, w, h };
	}

	public void drawCrack(Graphics2D g)
	{
		BufferedImage crack = Assets4_1.get("reef_crack.png");
		int cw = (int) Math.round(crack.getWidth() * CRACK_SCALE);
		int ch = (int) Math.round(crack.getHeight() * CRACK_SCALE);
		g.drawImage(crack, (int) Math.round(crackX - cw / 2.0), (int) Math.round(crackY - ch / 2.0), cw, ch, null);
	}

	/** Draws the crack and the lobster. */
	@Override
	public void draw(Graphics2D g)
	{
		drawCrack(g);
		BufferedImage img = sprite();
		if (img == null)
		{
			return;
		}
		double[] b = spriteBox();
		g.drawImage(img, (int) Math.round(b[0]), (int) Math.round(b[1]), (int) Math.round(b[2]), (int) Math.round(b[3]), null);
	}

	/** Pixel test: is (px, py) on the lobster sprite? */
	private boolean onSprite(double px, double py, double tol)
	{
		BufferedImage img = sprite();
		if (img == null)
		{
			return false;
		}
		double[] b = spriteBox();
		double[][] offsets = { { 0, 0 }, { tol, 0 }, { -tol, 0 }, { 0, tol }, { 0, -tol } };
		for (double[] o : offsets)
		{
			double qx = px + o[0];
			double qy = py + o[1];
			if (qx < b[0] || qy < b[1] || qx >= b[0] + b[2] || qy >= b[1] + b[3])
			{
				continue;
			}
			int ix = (int) clamp((qx - b[0]) / b[2] * img.getWidth(), 0, img.getWidth() - 1);
			int iy = (int) clamp((qy - b[1]) / b[3] * img.getHeight(), 0, img.getHeight() - 1);
			if (((img.getRGB(ix, iy) >>> 24) & 0xff) > 40)
			{
				return true;
			}
		}
		return false;
	}

	/** Can a hand (or a spear) reach this lobster at (px, py)? Only when it's out of the crack and not bolting. */
	public boolean grabbable(double px, double py, double tol)
	{
		return (state == State.PEEKING || state == State.WALKING) && onSprite(px, py, tol);
	}

	public boolean antennaeAt(double px, double py, double tol)
	{
		return state == State.HIDDEN && onSprite(px, py, tol);
	}

	public double getCarapace()
	{
		return carapace;
	}

	public boolean isLegal()
	{
		return carapace >= LEGAL_SIZE;
	}

	public State getState()
	{
		return state;
	}

	public double getSpook()
	{
		return spook;
	}
}
