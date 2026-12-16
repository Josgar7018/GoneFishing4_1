package goneFishing;

import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;

/**
 * The diver's point of view: a crosshair (x, y) and what you hold at the
 * bottom of the screen (speargun, pole spear or your hand).
 * The crosshair can go all the way down. When you aim low, the weapon slides
 * down off the screen so its tip stays just below the crosshair; on medium
 * and high shots it slides back up to its normal spot.
 */
public class PlayerEntity4_1 extends Entity4_1 {

	public enum State { READY, FIRING, EMPTY, RELOADING, THRUSTING, RECOCKING, GRABBING }

	public static final double GUN_SCALE = 0.8;
	private static final double BASE_DROP = 20;   // normal pivot: just below the bottom edge
	private static final double TIP_GAP = 60;     // on low shots, keep the tip this far below the crosshair
	private static final double MAX_ANGLE = 0.75;

	private final Weapon4_1 weapon;
	private final int screenW;
	private final int screenH;
	private State state = State.READY;
	private int stateTimer;
	private double pivotYNow;

	public PlayerEntity4_1(Weapon4_1 weapon, int screenW, int screenH)
	{
		super(screenW / 2.0, screenH * 0.45, 40, 40, 9);
		this.weapon = weapon;
		this.screenW = screenW;
		this.screenH = screenH;
		this.pivotYNow = screenH + BASE_DROP;
	}

	/** Moves the crosshair. dx/dy are -1, 0 or 1 (diagonals are normalized). */
	public void move(int dx, int dy)
	{
		if (dx == 0 && dy == 0)
		{
			return;
		}
		double len = Math.hypot(dx, dy);
		x = clamp(x + dx / len * speed, 30, screenW - 30);
		y = clamp(y + dy / len * speed, 30, screenH - 30);
	}

	@Override
	public void update()
	{
		stateTimer++;
		switch (state)
		{
			case FIRING:
				if (stateTimer >= 14)
				{
					setState(State.EMPTY);
				}
				break;
			case RELOADING:
				if (stateTimer >= 48)
				{
					setState(State.READY);
				}
				break;
			case THRUSTING:
				if (stateTimer >= 12)
				{
					setState(State.RECOCKING);
				}
				break;
			case RECOCKING:
				if (stateTimer >= 15)
				{
					setState(State.READY);
				}
				break;
			case GRABBING:
				if (stateTimer >= 16)
				{
					setState(State.READY);
				}
				break;
			default:
				break;
		}
		// slide the weapon down for low shots, back up for medium/high ones
		pivotYNow += (targetPivotY() - pivotYNow) * 0.25;
	}

	private double targetPivotY()
	{
		double py = screenH + BASE_DROP;
		for (int i = 0; i < 3; i++)
		{
			py = Math.max(screenH + BASE_DROP, y + TIP_GAP + muzzleDistance() * Math.cos(angleFor(py)));
		}
		return py;
	}

	private double angleFor(double py)
	{
		return clamp(Math.atan2(x - pivotX(), py - y), -MAX_ANGLE, MAX_ANGLE);
	}

	private void setState(State s)
	{
		state = s;
		stateTimer = 0;
	}

	public boolean canShoot()
	{
		return state == State.READY;
	}

	public void fire()
	{
		switch (weapon)
		{
			case SPEARGUN:
				setState(State.FIRING);
				break;
			case POLE_SPEAR:
				setState(State.THRUSTING);
				break;
			default:
				setState(State.GRABBING);
				break;
		}
	}

	/** Speargun only: starts the reload animation if the gun is empty. */
	public boolean startReload()
	{
		if (weapon == Weapon4_1.SPEARGUN && state == State.EMPTY)
		{
			setState(State.RELOADING);
			return true;
		}
		return false;
	}

	/** Which sprite to show for the current animation frame. */
	public String spriteName()
	{
		if (weapon == Weapon4_1.CAMERA)
		{
			return "pov_camera.png";
		}
		if (weapon == Weapon4_1.HANDS)
		{
			if (state == State.GRABBING)
			{
				return stateTimer < 6 ? "pov_hand_1.png" : "pov_hand_2.png";
			}
			return "pov_hand_0.png";
		}
		if (weapon == Weapon4_1.SPEARGUN)
		{
			switch (state)
			{
				case FIRING:
					return "pov_speargun_fire_" + Math.min(2, stateTimer / 4) + ".png";
				case EMPTY:
					return "pov_speargun_empty.png";
				case RELOADING:
					return "pov_speargun_reload_" + Math.min(3, stateTimer / 12) + ".png";
				default:
					return "pov_speargun_loaded.png";
			}
		}
		switch (state)
		{
			case THRUSTING:
				return "pov_polespear_thrust_" + Math.min(2, stateTimer / 4) + ".png";
			case RECOCKING:
				return "pov_polespear_recock_" + Math.min(2, stateTimer / 5) + ".png";
			default:
				return "pov_polespear_ready.png";
		}
	}

	public String statusText()
	{
		switch (state)
		{
			case FIRING:
				return "FIRE!";
			case EMPTY:
				return "EMPTY - press R to reload";
			case RELOADING:
				return "RELOADING...";
			case THRUSTING:
				return "THRUST!";
			case RECOCKING:
				return "RE-COCKING...";
			case GRABBING:
				return weapon == Weapon4_1.CAMERA ? "CLICK!" : "GRAB!";
			default:
				if (weapon == Weapon4_1.CAMERA)
				{
					return "HOLD SPACE TO FOCUS";
				}
				if (weapon == Weapon4_1.HANDS)
				{
					return "HANDS READY";
				}
				return weapon == Weapon4_1.SPEARGUN ? "LOADED" : "READY";
		}
	}

	/** The weapon pivots around a point below the bottom of the screen. */
	public double pivotX()
	{
		return screenW / 2.0 + (x - screenW / 2.0) * 0.35;
	}

	public double pivotY()
	{
		return pivotYNow;
	}

	public double gunAngle()
	{
		return angleFor(pivotYNow);
	}

	private double muzzleDistance()
	{
		// distance from the pivot (bottom of the sprite) to the tip, in screen pixels
		switch (weapon)
		{
			case SPEARGUN:
				return (448 - 56) * GUN_SCALE;
			case POLE_SPEAR:
				return (520 - 136) * GUN_SCALE;
			default:
				return (432 - 68) * GUN_SCALE;
		}
	}

	public double muzzleX()
	{
		return pivotX() + muzzleDistance() * Math.sin(gunAngle());
	}

	public double muzzleY()
	{
		return pivotYNow - muzzleDistance() * Math.cos(gunAngle());
	}

	@Override
	public void draw(Graphics2D g)
	{
		if (weapon == Weapon4_1.CAMERA)
		{
			drawCamera(g);
			return;
		}
		BufferedImage img = Assets4_1.get(spriteName());
		int w = (int) Math.round(img.getWidth() * GUN_SCALE);
		int h = (int) Math.round(img.getHeight() * GUN_SCALE);
		AffineTransform old = g.getTransform();
		g.translate(pivotX(), pivotYNow);
		g.rotate(gunAngle());
		g.drawImage(img, -w / 2, -h, w, h, null);
		g.setTransform(old);
	}

	/** The camera doesn't pivot like a gun: it slides a little toward where you aim. */
	private void drawCamera(Graphics2D g)
	{
		BufferedImage img = Assets4_1.get("pov_camera.png");
		double s = 0.9;
		int w = (int) Math.round(img.getWidth() * s);
		int h = (int) Math.round(img.getHeight() * s);
		double cx = screenW / 2.0 + (x - screenW / 2.0) * 0.3;
		double shake = state == State.GRABBING && stateTimer < 6 ? 6 : 0;
		double top = screenH - h + 46 + (y - screenH * 0.45) * 0.08 + shake;
		g.drawImage(img, (int) Math.round(cx - w / 2.0), (int) Math.round(top), w, h, null);
	}

	public void drawCrosshair(Graphics2D g)
	{
		BufferedImage img = Assets4_1.get("crosshair.png");
		int s = (int) Math.round(img.getWidth() * 0.75);
		g.drawImage(img, (int) Math.round(x - s / 2.0), (int) Math.round(y - s / 2.0), s, s, null);
	}

	public Weapon4_1 getWeapon()
	{
		return weapon;
	}

	public State getState()
	{
		return state;
	}
}
