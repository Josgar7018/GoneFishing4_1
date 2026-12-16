package goneFishing;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;

/**
 * Your career: money, gear, licenses, the fish you've caught, the sites you've
 * dived, achievements and the weather. Saved in a small text file in your home
 * folder (.gonefishin41_save.properties) after every trip and every purchase.
 * Run with -Dgonefishin.save=somefile to use a different file.
 */
public final class SaveGame4_1 {

	public static final int START_MONEY = 100;
	public static final double CLEAN_BONUS_RATE = 0.15;  // clean catch: +15% of what your fish and bugs sold for
	public static final int CLEAN_BONUS_MIN = 5;
	private static final String SALT = "gone-fishin-4.1|kelp|garibaldi|one-up-one-down";
	public static final int LIMIT_BONUS = 20;
	public static final int MEXICO_LIMIT_BONUS = 25;
	public static final int BUG_LIMIT_BONUS = 40;
	public static final int TROPHY_BONUS = 25;
	public static final double TROPHY_BUG = 4.25;
	public static final int DOCTOR_BILL = 60;
	public static final double RAIN_CHANCE = 0.15;
	public static final int ADVISORY_DAYS = 3;     // San Diego County: stay out of the water 72 hours after rain
	public static final int CLEAN_STREAK = 10;
	public static final int HIGH_ROLLER = 1000;
	public static final double BIG_SEABASS = 40;

	private final File file;   // null = memory only (tests)
	private int money;
	private int day;
	private int advisory;      // days of rain advisory left, including today
	private int trips;
	private int cleanStreak;
	private int earned;
	private int sharksPushed;
	private int fishTotal;
	private int bugsTotal;
	private int photosTotal;
	private int citations;
	private int blackouts;
	private int sickTimes;
	private int stolen;
	private int earnedShifts;
	private boolean modded;            // the save file was edited by hand (the checksum didn't match)
	private String tripSite = "";      // set while a paid trip is in progress
	private int pendingFine;           // fines the warden will hand you even if you quit mid-trip
	private final EnumSet<Gear4_1> pendingTake = EnumSet.noneOf(Gear4_1.class);
	private Gear4_1 pendingLost;
	private boolean caughtLobster;
	private final EnumSet<Gear4_1> owned = EnumSet.noneOf(Gear4_1.class);
	private final EnumSet<Gear4_1> everOwned = EnumSet.noneOf(Gear4_1.class);
	private final EnumSet<Species4_1> caught = EnumSet.noneOf(Species4_1.class);
	private final EnumSet<DiveSite4_1> visited = EnumSet.noneOf(DiveSite4_1.class);
	private final EnumSet<Achievement4_1> achievements = EnumSet.noneOf(Achievement4_1.class);
	private final Map<DiveSite4_1, Integer> best = new EnumMap<>(DiveSite4_1.class);

	private SaveGame4_1(File file)
	{
		this.file = file;
		reset();
	}

	public static File defaultFile()
	{
		String custom = System.getProperty("gonefishin.save");
		return custom != null ? new File(custom) : new File(System.getProperty("user.home"), ".gonefishin41_save.properties");
	}

	/** Loads the save file (or starts a new career if there isn't one). */
	public static SaveGame4_1 load()
	{
		return load(defaultFile());
	}

	public static SaveGame4_1 load(File f)
	{
		SaveGame4_1 s = new SaveGame4_1(f);
		if (f != null && f.exists())
		{
			Properties p = new Properties();
			try (InputStream in = new FileInputStream(f))
			{
				p.load(in);
				s.read(p);
			}
			catch (IOException | RuntimeException e)
			{
				System.err.println("Couldn't read the save file, starting fresh: " + e.getMessage());
				s.reset();
			}
		}
		return s;
	}

	/** A new career that is never written to disk (used by tests). */
	public static SaveGame4_1 fresh()
	{
		return new SaveGame4_1(null);
	}

	/** New career: $100, a pole spear, day 1, clear skies. */
	public void reset()
	{
		money = START_MONEY;
		day = 1;
		advisory = 0;
		trips = 0;
		cleanStreak = 0;
		earned = 0;
		sharksPushed = 0;
		fishTotal = 0;
		bugsTotal = 0;
		photosTotal = 0;
		citations = 0;
		blackouts = 0;
		sickTimes = 0;
		stolen = 0;
		earnedShifts = 0;
		modded = false;
		clearTrip();
		caughtLobster = false;
		owned.clear();
		everOwned.clear();
		caught.clear();
		visited.clear();
		achievements.clear();
		best.clear();
		give(Gear4_1.POLE_SPEAR);
	}

	// ------------------------------------------------------------ file

	private void read(Properties p)
	{
		money = num(p, "money", START_MONEY);
		day = num(p, "day", 1);
		advisory = num(p, "advisory", 0);
		trips = num(p, "trips", 0);
		cleanStreak = num(p, "cleanStreak", 0);
		earned = num(p, "earned", 0);
		sharksPushed = num(p, "sharksPushed", 0);
		fishTotal = num(p, "fishTotal", 0);
		bugsTotal = num(p, "bugsTotal", 0);
		photosTotal = num(p, "photosTotal", 0);
		citations = num(p, "citations", 0);
		blackouts = num(p, "blackouts", 0);
		sickTimes = num(p, "sickTimes", 0);
		stolen = num(p, "stolen", 0);
		earnedShifts = num(p, "earnedShifts", 0);
		modded = Boolean.parseBoolean(p.getProperty("modded", "false")) || !checksum(p).equals(p.getProperty("check", ""));
		tripSite = p.getProperty("tripSite", "");
		pendingFine = num(p, "pendingFine", 0);
		readSet(p, "pendingTake", pendingTake, Gear4_1.class);
		try
		{
			String lost = p.getProperty("pendingLost", "");
			pendingLost = lost.isEmpty() ? null : Gear4_1.valueOf(lost);
		}
		catch (IllegalArgumentException e)
		{
			pendingLost = null;
		}
		caughtLobster = Boolean.parseBoolean(p.getProperty("caughtLobster", "false"));
		readSet(p, "owned", owned, Gear4_1.class);
		readSet(p, "everOwned", everOwned, Gear4_1.class);
		readSet(p, "caught", caught, Species4_1.class);
		readSet(p, "visited", visited, DiveSite4_1.class);
		readSet(p, "achievements", achievements, Achievement4_1.class);
		for (DiveSite4_1 site : DiveSite4_1.values())
		{
			int b = num(p, "best." + site.name(), 0);
			if (b > 0)
			{
				best.put(site, b);
			}
		}
	}

	private static int num(Properties p, String key, int fallback)
	{
		try
		{
			return Integer.parseInt(p.getProperty(key, Integer.toString(fallback)).trim());
		}
		catch (NumberFormatException e)
		{
			return fallback;
		}
	}

	private static <E extends Enum<E>> void readSet(Properties p, String key, EnumSet<E> set, Class<E> type)
	{
		set.clear();
		String v = p.getProperty(key, "").trim();
		if (v.isEmpty())
		{
			return;
		}
		for (String part : v.split(","))
		{
			try
			{
				set.add(Enum.valueOf(type, part.trim()));
			}
			catch (IllegalArgumentException e)
			{
				// an old or hand-edited name: skip it
			}
		}
	}

	private static String join(Collection<? extends Enum<?>> items)
	{
		StringBuilder sb = new StringBuilder();
		for (Enum<?> e : items)
		{
			if (sb.length() > 0)
			{
				sb.append(',');
			}
			sb.append(e.name());
		}
		return sb.toString();
	}

	/** Writes everything to the save file (does nothing for memory-only saves). */
	public void save()
	{
		if (file == null)
		{
			return;
		}
		Properties p = new Properties();
		p.setProperty("money", Integer.toString(money));
		p.setProperty("day", Integer.toString(day));
		p.setProperty("advisory", Integer.toString(advisory));
		p.setProperty("trips", Integer.toString(trips));
		p.setProperty("cleanStreak", Integer.toString(cleanStreak));
		p.setProperty("earned", Integer.toString(earned));
		p.setProperty("sharksPushed", Integer.toString(sharksPushed));
		p.setProperty("fishTotal", Integer.toString(fishTotal));
		p.setProperty("bugsTotal", Integer.toString(bugsTotal));
		p.setProperty("photosTotal", Integer.toString(photosTotal));
		p.setProperty("citations", Integer.toString(citations));
		p.setProperty("blackouts", Integer.toString(blackouts));
		p.setProperty("sickTimes", Integer.toString(sickTimes));
		p.setProperty("stolen", Integer.toString(stolen));
		p.setProperty("earnedShifts", Integer.toString(earnedShifts));
		p.setProperty("modded", Boolean.toString(modded));
		p.setProperty("tripSite", tripSite);
		p.setProperty("pendingFine", Integer.toString(pendingFine));
		p.setProperty("pendingTake", join(pendingTake));
		p.setProperty("pendingLost", pendingLost == null ? "" : pendingLost.name());
		p.setProperty("caughtLobster", Boolean.toString(caughtLobster));
		p.setProperty("owned", join(owned));
		p.setProperty("everOwned", join(everOwned));
		p.setProperty("caught", join(caught));
		p.setProperty("visited", join(visited));
		p.setProperty("achievements", join(achievements));
		for (Map.Entry<DiveSite4_1, Integer> e : best.entrySet())
		{
			p.setProperty("best." + e.getKey().name(), Integer.toString(e.getValue()));
		}
		p.setProperty("check", checksum(p));
		try (OutputStream out = new FileOutputStream(file))
		{
			p.store(out, "Gone Fishin' 4.1 save file. Edit it by hand and your career gets marked MODDED.");
		}
		catch (IOException e)
		{
			System.err.println("Couldn't save the game: " + e.getMessage());
		}
	}

	/**
	 * A fingerprint of everything in the save. If someone edits the file by
	 * hand (money=999999), the fingerprint no longer matches and the career is
	 * marked MODDED. It won't stop a determined hacker, but it stops casual edits.
	 */
	static String checksum(Properties p)
	{
		List<String> keys = new ArrayList<>(p.stringPropertyNames());
		keys.remove("check");
		java.util.Collections.sort(keys);
		StringBuilder sb = new StringBuilder(SALT);
		for (String k : keys)
		{
			sb.append('|').append(k).append('=').append(p.getProperty(k));
		}
		try
		{
			byte[] hash = java.security.MessageDigest.getInstance("SHA-256")
					.digest(sb.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8));
			StringBuilder hex = new StringBuilder();
			for (int i = 0; i < 12; i++)
			{
				hex.append(String.format("%02x", hash[i]));
			}
			return hex.toString();
		}
		catch (java.security.NoSuchAlgorithmException e)
		{
			return Integer.toHexString(sb.toString().hashCode());
		}
	}

	public boolean isModded()
	{
		return modded;
	}

	// ------------------------------------------------------------ quitting mid-trip

	private void clearTrip()
	{
		tripSite = "";
		pendingFine = 0;
		pendingTake.clear();
		pendingLost = null;
	}

	/**
	 * Called during a dive whenever you break a rule or lose your gun, so
	 * closing the game can't erase it: the penalties are already on disk.
	 */
	public void recordPending(Model4_1 m)
	{
		int fine = 0;
		pendingTake.clear();
		for (Model4_1.Citation c : m.getCitations())
		{
			fine += c.getType().getFine();
			Gear4_1 g = confiscatedGear(c.getType(), m.getWeapon());
			if (g != null && owns(g))
			{
				pendingTake.add(g);
			}
		}
		pendingFine = fine;
		Gear4_1 weapon = m.getWeapon() == Weapon4_1.SPEARGUN ? Gear4_1.SPEARGUN
				: m.getWeapon() == Weapon4_1.POLE_SPEAR ? Gear4_1.POLE_SPEAR : null;
		pendingLost = m.isLostWeapon() ? weapon : null;
		save();
	}

	/**
	 * If the game was closed in the middle of a trip, hand out the penalties
	 * that were already recorded. Returns a message for the map, or null.
	 */
	public String settleAbandoned(Random rng)
	{
		if (tripSite.isEmpty())
		{
			return null;
		}
		String site = tripSite;
		int fine = pendingFine;
		List<String> gone = new ArrayList<>();
		for (Gear4_1 g : pendingTake)
		{
			if (owned.remove(g))
			{
				gone.add(g.getDisplayName());
			}
		}
		if (pendingLost != null && owned.remove(pendingLost))
		{
			gone.add(pendingLost.getDisplayName() + " (lost)");
		}
		money -= fine;
		if (fine > 0)
		{
			citations++;
			cleanStreak = 0;
		}
		clearTrip();
		nextDay(rng);
		save();
		if (fine == 0 && gone.isEmpty())
		{
			return null;
		}
		String name;
		try
		{
			name = DiveSite4_1.valueOf(site).getDisplayName();
		}
		catch (IllegalArgumentException e)
		{
			name = "your last dive";
		}
		return "You bailed on your trip to " + name + ", but the warden still got the report: -$" + fine
				+ (gone.isEmpty() ? "" : ", gone: " + String.join(", ", gone));
	}

	// ------------------------------------------------------------ shop

	public boolean owns(Gear4_1 g)
	{
		return owned.contains(g);
	}

	public boolean canAfford(int dollars)
	{
		return money >= dollars;
	}

	/** Buys an item if you can afford it and don't own it yet. */
	public boolean buy(Gear4_1 g)
	{
		if (owns(g) || money < g.getPrice())
		{
			return false;
		}
		money -= g.getPrice();
		give(g);
		save();
		return true;
	}

	void give(Gear4_1 g)
	{
		owned.add(g);
		everOwned.add(g);
	}

	/** True if you own something to spear fish with. */
	public boolean hasWeapon()
	{
		return owns(Gear4_1.POLE_SPEAR) || owns(Gear4_1.SPEARGUN);
	}

	/**
	 * Safety net so you can never get stuck: no weapon and no money to buy
	 * one = your buddy lends you his old pole spear. Returns true if he did.
	 */
	public boolean buddyLoan()
	{
		if (!hasWeapon() && money < Gear4_1.POLE_SPEAR.getPrice())
		{
			give(Gear4_1.POLE_SPEAR);
			save();
			return true;
		}
		return false;
	}

	/**
	 * Broke = there's no trip you can take today AND you can't afford a fishing
	 * license. Only then can you pick up a paid shift (deckhand or warden
	 * ride-along), so you can't get stuck, but you can't farm money either.
	 */
	public boolean isBroke()
	{
		for (DiveSite4_1 site : DiveSite4_1.values())
		{
			if (!canAfford(site.getCost()))
			{
				continue;
			}
			for (GameMode4_1 m : site.getModes())
			{
				for (Weapon4_1 w : new Weapon4_1[] { Weapon4_1.POLE_SPEAR, Weapon4_1.SPEARGUN })
				{
					if (Trip4_1.missing(this, site, m, w).isEmpty())
					{
						return false;
					}
				}
			}
		}
		return money < Gear4_1.FISHING_LICENSE.getPrice();
	}

	/** A paid shift: pay depends on how many calls you got right. Takes a day. */
	public void workShift(int pay, Random rng)
	{
		money += pay;
		earnedShifts += pay;
		nextDay(rng);
		save();
	}

	/** Pays for a trip. False if you can't afford it. */
	public boolean payTrip(DiveSite4_1 site)
	{
		if (money < site.getCost())
		{
			return false;
		}
		money -= site.getCost();
		clearTrip();
		tripSite = site.name();
		save();
		return true;
	}

	/** Called after a shop quiz. Returns achievements this unlocked. */
	public List<Achievement4_1> quizDone(int correct)
	{
		List<Achievement4_1> news = new ArrayList<>();
		if (correct >= Quiz4_1.LENGTH && achievements.add(Achievement4_1.QUIZ_ACE))
		{
			news.add(Achievement4_1.QUIZ_ACE);
		}
		news.addAll(checkAchievements());
		save();
		return news;
	}

	// ------------------------------------------------------------ days + weather

	/** Moves to the next day. It may rain, which starts a 3-day advisory. Returns true if it rained. */
	public boolean nextDay(Random rng)
	{
		day++;
		if (advisory > 0)
		{
			advisory--;
			return false;
		}
		if (rng.nextDouble() < RAIN_CHANCE)
		{
			advisory = ADVISORY_DAYS;
			return true;
		}
		return false;
	}

	public boolean isAdvisory()
	{
		return advisory > 0;
	}

	public int getAdvisoryDays()
	{
		return advisory;
	}

	/** For tests and the "it rained" demo. */
	void setAdvisory(int days)
	{
		advisory = days;
	}

	// ------------------------------------------------------------ after a trip

	/**
	 * Settles a finished trip: the game warden checks your whole catch at the
	 * dock (fines, seized fish, confiscated gear), the legal catch or photos
	 * are sold, bonuses are paid, lost gear is gone, you might get sick, the
	 * calendar moves, your logbook and achievements update. Then it saves.
	 */
	public TripReport4_1 finishTrip(Model4_1 m, Trip4_1 trip, Random rng)
	{
		TripReport4_1 r = new TripReport4_1();
		r.moneyBefore = money;
		DiveSite4_1 site = trip.getSite();
		visited.add(site);
		trips++;
		boolean blackout = m.getOutcome() == Model4_1.Outcome.BLACKOUT;
		clearTrip();   // this trip is being settled the normal way
		boolean warden = m.hasViolations();   // even after a blackout: your buddy has to report what you shot
		r.warden = warden;
		TripReport4_1.Tone good = TripReport4_1.Tone.GOOD;
		TripReport4_1.Tone bad = TripReport4_1.Tone.BAD;

		int fishValue = m.getFishValue();
		int bugValue = m.getLobsterValue();
		int photoValue = m.getPhotoValue();
		int bonus = 0;
		if (blackout)
		{
			if (fishValue + bugValue + photoValue > 0 || !m.getIllegalFish().isEmpty())
			{
				r.add("Catch lost (your buddy dragged you in)", 0, bad);
			}
			blackouts++;
		}
		else
		{
			if (fishValue > 0)
			{
				r.add("Sushi sales (" + m.getKept().size() + " fish)", fishValue, good);
			}
			if (bugValue > 0)
			{
				r.add("Lobster sales (" + m.getLobsterBag().size() + ")", bugValue, good);
			}
			if (photoValue > 0)
			{
				r.add("Photo sales (" + m.getPhotos().size() + ")", photoValue, good);
			}
			r.sales = fishValue + bugValue + photoValue;
			for (Model4_1.Kept k : m.getKept())
			{
				if (caught.add(k.getSpecies()))
				{
					r.newSpecies.add(k.getSpecies());
				}
			}
			if (!m.getLobsterBag().isEmpty() && !caughtLobster)
			{
				caughtLobster = true;
				r.newBug = true;
			}
			fishTotal += m.getKept().size();
			bugsTotal += m.getLobsterBag().size();
			photosTotal += m.getPhotos().size();

			// fish market bonuses (fishing is how you really make money)
			if (!warden && fishValue + bugValue > 0)
			{
				int clean = cleanBonus(fishValue + bugValue);
				bonus += clean;
				r.add("Clean catch bonus (+15%)", clean, good);
			}
			if (site.isMexico())
			{
				if (m.getKept().size() >= Model4_1.MEXICO_LIMIT)
				{
					bonus += MEXICO_LIMIT_BONUS;
					r.add("Limit bonus: 5 fish in Mexico", MEXICO_LIMIT_BONUS, good);
				}
			}
			else
			{
				for (Species4_1 s : Species4_1.values())
				{
					int n = 0;
					for (Model4_1.Kept k : m.getKept())
					{
						if (k.getSpecies() == s)
						{
							n++;
						}
					}
					if (s.getBagLimit() > 0 && n >= s.getBagLimit())
					{
						bonus += LIMIT_BONUS;
						r.add("Limit bonus: " + n + " " + s.getShortName().toLowerCase(), LIMIT_BONUS, good);
					}
				}
			}
			if (m.getLobsterBag().size() >= Model4_1.LOBSTER_LIMIT)
			{
				bonus += BUG_LIMIT_BONUS;
				r.add("Limit bonus: 7 lobsters", BUG_LIMIT_BONUS, good);
			}
			for (Model4_1.Kept k : m.getKept())
			{
				if (k.getSize() >= k.getSpecies().getTrophySize())
				{
					bonus += TROPHY_BONUS;
					r.add("Trophy " + k.getSpecies().getShortName().toLowerCase() + " (" + Species4_1.inches(k.getSize()) + ")",
							TROPHY_BONUS, good);
				}
			}
			for (double size : m.getLobsterBag())
			{
				if (size >= TROPHY_BUG)
				{
					bonus += TROPHY_BONUS;
					r.add(String.format("Trophy lobster (%.2f in.)", size), TROPHY_BONUS, good);
				}
			}
		}
		r.bonus = bonus;
		if (m.getStolenCount() > 0)
		{
			r.add("The taxman took " + m.getStolenCount() + " fish", 0, bad);
			stolen += m.getStolenCount();
		}
		sharksPushed += m.getSharksPushed();

		Gear4_1 weaponGear = m.getWeapon() == Weapon4_1.SPEARGUN ? Gear4_1.SPEARGUN
				: m.getWeapon() == Weapon4_1.POLE_SPEAR ? Gear4_1.POLE_SPEAR : null;
		if (m.isLostWeapon() && weaponGear != null && owned.remove(weaponGear))
		{
			r.lost = weaponGear;
			r.add("Lost: " + weaponGear.getDisplayName() + (m.getLostReason().equals("shark") ? " (shark)" : " (wave)"), 0, bad);
		}

		if (warden)
		{
			for (Model4_1.Citation c : m.getCitations())
			{
				r.fine += c.getType().getFine();
				r.add("Fine: " + c.headline(site.isMexico()), -c.getType().getFine(), bad);
				Gear4_1 taken = confiscatedGear(c.getType(), m.getWeapon());
				if (taken != null && !r.confiscated.contains(taken) && owned.remove(taken))
				{
					r.confiscated.add(taken);
				}
			}
			int seized = m.getIllegalFish().size() + m.getIllegalBugs().size();
			if (seized > 0)
			{
				r.add("Seized by the warden: " + seized + (seized == 1 ? " animal" : " animals"), 0, bad);
			}
			for (Gear4_1 g : r.confiscated)
			{
				r.add("Confiscated: " + g.getDisplayName(), 0, bad);
			}
			citations += m.getCitations().size();
			cleanStreak = 0;
		}
		else if (!blackout && fishValue + bugValue > 0)
		{
			cleanStreak++;   // only trips where you actually sold a legal catch count
		}
		earned += r.sales + bonus;
		money += r.sales + bonus - r.fine;

		if (trip.isPolluted() && rng.nextDouble() < site.getSickChance())
		{
			r.sick = true;
			r.doctor = DOCTOR_BILL;
			money -= DOCTOR_BILL;
			sickTimes++;
			r.add("Doctor (sick from dirty water)", -DOCTOR_BILL, bad);
		}
		nextDay(rng);
		if (r.sick)
		{
			nextDay(rng);   // two days in bed
			nextDay(rng);
		}
		if (r.sales + bonus > best.getOrDefault(site, 0) && !blackout)
		{
			best.put(site, r.sales + bonus);
			r.newBest = true;
		}

		// trip-only achievements
		List<Achievement4_1> before = new ArrayList<>(achievements);
		if (!blackout)
		{
			if (!m.getKept().isEmpty())
			{
				achievements.add(Achievement4_1.FIRST_FISH);
			}
			if (!m.getLobsterBag().isEmpty())
			{
				achievements.add(Achievement4_1.FIRST_BUG);
			}
			if (m.getLobsterBag().size() >= Model4_1.LOBSTER_LIMIT && !warden)
			{
				achievements.add(Achievement4_1.BUG_LIMIT);
			}
			for (Model4_1.Kept k : m.getKept())
			{
				if (k.getSpecies() == Species4_1.WHITE_SEABASS && k.getSize() >= BIG_SEABASS)
				{
					achievements.add(Achievement4_1.BIG_ONE);
				}
			}
			for (Model4_1.Photo p : m.getPhotos())
			{
				if (p.getQuality() == Model4_1.Photo.Quality.SHARP && p.getSubjects().size() >= 3)
				{
					achievements.add(Achievement4_1.SHUTTERBUG);
				}
				if (p.getQuality() == Model4_1.Photo.Quality.SHARP && p.hasMammal())
				{
					achievements.add(Achievement4_1.SEAL_SELFIE);
				}
			}
		}
		checkAchievements();
		for (Achievement4_1 a : Achievement4_1.values())
		{
			if (achievements.contains(a) && !before.contains(a))
			{
				r.unlocked.add(a);
			}
		}
		r.moneyAfter = money;
		r.dayAfter = day;
		save();
		return r;
	}

	/** +15% of what your legal fish and bugs sold for (at least $5). */
	public static int cleanBonus(int sales)
	{
		return Math.max(CLEAN_BONUS_MIN, (int) Math.round(sales * CLEAN_BONUS_RATE));
	}

	/** Which gear the warden takes for each kind of violation. */
	static Gear4_1 confiscatedGear(Model4_1.Violation v, Weapon4_1 weapon)
	{
		if (v.isLobsterRule() && v != Model4_1.Violation.SPEARED_LOBSTER)
		{
			return Gear4_1.LOBSTER_BAG;
		}
		switch (weapon)
		{
			case SPEARGUN:
				return Gear4_1.SPEARGUN;
			case POLE_SPEAR:
				return Gear4_1.POLE_SPEAR;
			default:
				return Gear4_1.LOBSTER_BAG;
		}
	}

	/** Unlocks the progress achievements you've earned. Returns the new ones. */
	public List<Achievement4_1> checkAchievements()
	{
		List<Achievement4_1> news = new ArrayList<>();
		unlockIf(news, Achievement4_1.TAXMAN, sharksPushed >= 3);
		unlockIf(news, Achievement4_1.BY_THE_BOOK, cleanStreak >= CLEAN_STREAK);
		unlockIf(news, Achievement4_1.HIGH_ROLLER, earned >= HIGH_ROLLER);
		unlockIf(news, Achievement4_1.ALL_FISH, fishCaughtCount() >= Species4_1.targetCount());
		unlockIf(news, Achievement4_1.ALL_GEAR, everOwned.size() >= Gear4_1.values().length);
		unlockIf(news, Achievement4_1.ALL_TRIPS, visited.size() >= DiveSite4_1.values().length);
		boolean all = true;
		for (Achievement4_1 a : Achievement4_1.values())
		{
			if (a != Achievement4_1.ULTIMATE && !achievements.contains(a))
			{
				all = false;
			}
		}
		unlockIf(news, Achievement4_1.ULTIMATE, all);
		return news;
	}

	/** Test helper. */
	void grantAchievement(Achievement4_1 a)
	{
		achievements.add(a);
	}

	/** Test helper. */
	void markCaught(Species4_1 s)
	{
		caught.add(s);
	}

	private void unlockIf(List<Achievement4_1> news, Achievement4_1 a, boolean condition)
	{
		if (condition && achievements.add(a))
		{
			news.add(a);
		}
	}

	// ------------------------------------------------------------ getters

	public int fishCaughtCount()
	{
		int n = 0;
		for (Species4_1 s : caught)
		{
			if (s.isTarget())
			{
				n++;
			}
		}
		return n;
	}

	public boolean hasCaught(Species4_1 s)
	{
		return caught.contains(s);
	}

	public boolean hasCaughtLobster()
	{
		return caughtLobster;
	}

	public boolean hasVisited(DiveSite4_1 site)
	{
		return visited.contains(site);
	}

	public boolean hasAchievement(Achievement4_1 a)
	{
		return achievements.contains(a);
	}

	public int achievementCount()
	{
		return achievements.size();
	}

	public boolean everOwned(Gear4_1 g)
	{
		return everOwned.contains(g);
	}

	public int everOwnedCount()
	{
		return everOwned.size();
	}

	public int visitedCount()
	{
		return visited.size();
	}

	public boolean hasProgress()
	{
		return trips > 0 || day > 1 || money != START_MONEY || owned.size() > 1 || !achievements.isEmpty();
	}

	public int getBest(DiveSite4_1 site)
	{
		return best.getOrDefault(site, 0);
	}

	public int getMoney()
	{
		return money;
	}

	/** Tests and cheats only. */
	void setMoney(int money)
	{
		this.money = money;
	}

	public int getDay()
	{
		return day;
	}

	public int getTrips()
	{
		return trips;
	}

	public int getCleanStreak()
	{
		return cleanStreak;
	}

	public int getEarned()
	{
		return earned;
	}

	public int getSharksPushed()
	{
		return sharksPushed;
	}

	public int getFishTotal()
	{
		return fishTotal;
	}

	public int getBugsTotal()
	{
		return bugsTotal;
	}

	public int getPhotosTotal()
	{
		return photosTotal;
	}

	public int getCitations()
	{
		return citations;
	}

	public int getBlackouts()
	{
		return blackouts;
	}

	public int getSickTimes()
	{
		return sickTimes;
	}

	public int getStolen()
	{
		return stolen;
	}

	public int getEarnedShifts()
	{
		return earnedShifts;
	}

	public File getFile()
	{
		return file;
	}
}
