package goneFishing;

import java.util.ArrayList;
import java.util.List;

/**
 * One planned trip: where, what you're hunting, day or night, which weapon,
 * and which gear you brought. The Model reads this to set up the dive.
 */
public final class Trip4_1 {

	public static final int BASE_BREATH = 20;   // seconds per breath hold with no upgrades (max 25)

	private final DiveSite4_1 site;
	private final GameMode4_1 mode;
	private final DiveTime4_1 time;
	private final Weapon4_1 weapon;
	private final boolean flashlight;
	private final boolean lobsterBag;
	private final boolean gauge;
	private final boolean reportCard;
	private final boolean floatFlag;
	private final int breathSeconds;
	private final boolean polluted;

	public Trip4_1(DiveSite4_1 site, GameMode4_1 mode, DiveTime4_1 time, Weapon4_1 weapon, boolean flashlight,
			boolean lobsterBag, boolean gauge, boolean reportCard, boolean floatFlag, int breathSeconds, boolean polluted)
	{
		this.site = site;
		this.mode = mode;
		this.time = mode == GameMode4_1.LOBSTER ? DiveTime4_1.NIGHT : mode == GameMode4_1.PHOTO ? DiveTime4_1.DAY : time;
		this.weapon = mode == GameMode4_1.LOBSTER ? Weapon4_1.HANDS : mode == GameMode4_1.PHOTO ? Weapon4_1.CAMERA : weapon;
		this.flashlight = flashlight;
		this.lobsterBag = lobsterBag;
		this.gauge = gauge;
		this.reportCard = reportCard;
		this.floatFlag = floatFlag;
		this.breathSeconds = breathSeconds;
		this.polluted = polluted;
	}

	/** A trip using whatever gear the save file owns. */
	public static Trip4_1 plan(SaveGame4_1 save, DiveSite4_1 site, GameMode4_1 mode, DiveTime4_1 time, Weapon4_1 weapon)
	{
		return new Trip4_1(site, mode, time, weapon,
				save.owns(Gear4_1.FLASHLIGHT), save.owns(Gear4_1.LOBSTER_BAG), save.owns(Gear4_1.LOBSTER_GAUGE),
				save.owns(Gear4_1.LOBSTER_CARD), save.owns(Gear4_1.FLOAT), breathFor(save),
				save.isAdvisory() && site.affectedByRain());
	}

	/** Every piece of gear, Mission Bay Jetty, clean water. Handy for tests. */
	public static Trip4_1 allGear(GameMode4_1 mode, Weapon4_1 weapon, DiveTime4_1 time)
	{
		DiveSite4_1 site = mode == GameMode4_1.PHOTO ? DiveSite4_1.LA_JOLLA : DiveSite4_1.MISSION_JETTY;
		return new Trip4_1(site, mode, time, weapon, true, true, true, true, true, 25, false);
	}

	public static int breathFor(SaveGame4_1 save)
	{
		return BASE_BREATH + (save.owns(Gear4_1.FINS) ? 3 : 0) + (save.owns(Gear4_1.COURSE) ? 2 : 0);
	}

	/** Gear you must own before the shop's charter captain / the law lets you go. */
	public static List<Gear4_1> required(DiveSite4_1 site, GameMode4_1 mode, Weapon4_1 weapon)
	{
		List<Gear4_1> need = new ArrayList<>();
		switch (mode)
		{
			case PHOTO:
				need.add(Gear4_1.CAMERA);
				break;
			case LOBSTER:
				need.add(Gear4_1.FISHING_LICENSE);
				need.add(Gear4_1.LOBSTER_CARD);
				need.add(Gear4_1.LOBSTER_GAUGE);
				break;
			default:
				need.add(site.isMexico() ? Gear4_1.MEXICO_LICENSE : Gear4_1.FISHING_LICENSE);
				if (site == DiveSite4_1.POINT_LOMA)
				{
					need.add(Gear4_1.SPEARGUN);
				}
				else if (weapon == Weapon4_1.SPEARGUN)
				{
					need.add(Gear4_1.SPEARGUN);
				}
				else
				{
					need.add(Gear4_1.POLE_SPEAR);
				}
				break;
		}
		return need;
	}

	/** What's still missing for this trip (empty = good to go, apart from money). */
	public static List<Gear4_1> missing(SaveGame4_1 save, DiveSite4_1 site, GameMode4_1 mode, Weapon4_1 weapon)
	{
		List<Gear4_1> out = new ArrayList<>();
		for (Gear4_1 g : required(site, mode, weapon))
		{
			if (!save.owns(g))
			{
				out.add(g);
			}
		}
		return out;
	}

	public int drops()
	{
		return site.getDrops();
	}

	public DiveSite4_1 getSite()
	{
		return site;
	}

	public GameMode4_1 getMode()
	{
		return mode;
	}

	public DiveTime4_1 getTime()
	{
		return time;
	}

	public Weapon4_1 getWeapon()
	{
		return weapon;
	}

	public boolean hasFlashlight()
	{
		return flashlight;
	}

	public boolean hasLobsterBag()
	{
		return lobsterBag;
	}

	public boolean hasGauge()
	{
		return gauge;
	}

	public boolean hasReportCard()
	{
		return reportCard;
	}

	public boolean hasFloat()
	{
		return floatFlag;
	}

	public int getBreathSeconds()
	{
		return breathSeconds;
	}

	public boolean isPolluted()
	{
		return polluted;
	}
}
