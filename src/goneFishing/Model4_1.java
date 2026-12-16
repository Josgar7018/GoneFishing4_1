package goneFishing;

import java.awt.Color;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

/**
 * All the game rules and game state for one trip (the "M" in Model-View-Controller).
 * It never draws or plays anything; DisplayGame4_1 reads it, draws it and
 * plays the sounds it asks for.
 *
 * A trip is several breath holds ("drops"). Each breath hold lasts 20-25
 * seconds. Press E to go up for air, breathe up on the surface, SPACE to
 * drop again. Run out of air underwater and you black out.
 *
 * Mistakes don't end the dive: your dive buddy (or the boat captain) tells
 * you right away and gives you a quick lesson at the next breathe-up. The
 * game warden checks your whole catch at the dock when the trip is over.
 */
public class Model4_1 {

	public enum Outcome { NONE, SURFACED, BLACKOUT }

	public enum Phase { DIVING, SURFACE }

	/** Everything the game warden can write you up for, with the fine. */
	public enum Violation {
		NONE(0, "", false),
		PROTECTED_SPECIES(250, "Protected species", false),
		SHORT_FISH(120, "Undersized fish", false),
		OVER_LIMIT(120, "Over the bag limit", false),
		SHORT_LOBSTER(120, "Undersized lobster", true),
		SPEARED_LOBSTER(150, "Lobster taken with a spear", true),
		OVER_LOBSTER_LIMIT(120, "Over the lobster limit", true),
		NO_REPORT_CARD(100, "No lobster report card", true),
		NO_GAUGE(80, "No lobster gauge", true);

		private final int fine;
		private final String shortName;
		private final boolean lobsterRule;

		Violation(int fine, String shortName, boolean lobsterRule)
		{
			this.fine = fine;
			this.shortName = shortName;
			this.lobsterRule = lobsterRule;
		}

		public int getFine()
		{
			return fine;
		}

		public String getShortName()
		{
			return shortName;
		}

		public boolean isLobsterRule()
		{
			return lobsterRule;
		}
	}

	public static final int LOBSTER_LIMIT = 7;
	public static final int MEXICO_LIMIT = 5;
	public static final double LIGHT_RADIUS = 190;
	public static final double DIM_RADIUS = 60;          // no dive light: you can barely see your own hand
	public static final int BREATHE_UP_FRAMES = GamePanel4_1.FPS * 4;
	public static final int PHOTO_SHOTS = 6;
	public static final int PHOTO_CAP = 6;               // the surf shop never pays more than $6 for one photo
	public static final double WAVE_CHANCE = 0.3;        // chance a big set rolls through during a shore breathe-up
	public static final int WAVE_WARNING = 80;           // frames to duck dive before it hits
	public static final double WAVE_TAKES_GUN = 0.5;
	public static final double SHARK_TAKES_GUN = 0.3;
	public static final int VIEW_W = 320;                // camera viewfinder size
	public static final int VIEW_H = 210;
	public static final double FOCUS_SPEED = 1 / 66.0;
	public static final double FOCUS_MAX = 1.2;
	public static final double SHARP_BAND = 0.06;
	public static final double SOFT_BAND = 0.15;
	private static final double HIT_TOLERANCE = 6;

	private static final Color GOOD = new Color(120, 255, 140);
	private static final Color WARN = new Color(255, 200, 90);
	private static final Color BAD = new Color(255, 80, 70);
	private static final Color INFO = new Color(150, 220, 255);

	/** A spear, pole-spear thrust or hand grab on its way to the crosshair. */
	public static final class Shot {
		private final double startX;
		private final double startY;
		private final double targetX;
		private final double targetY;
		private final int duration;
		private final boolean grab;
		private int age;

		Shot(double startX, double startY, double targetX, double targetY, int duration, boolean grab)
		{
			this.startX = startX;
			this.startY = startY;
			this.targetX = targetX;
			this.targetY = targetY;
			this.duration = duration;
			this.grab = grab;
		}

		public double progress()
		{
			return Math.min(1.0, age / (double) duration);
		}

		public double currentX()
		{
			return startX + (targetX - startX) * progress();
		}

		public double currentY()
		{
			return startY + (targetY - startY) * progress();
		}

		public double angle()
		{
			return Math.atan2(targetX - startX, startY - targetY);
		}

		public boolean isGrab()
		{
			return grab;
		}
	}

	/** Short visual effects: hit burst, zap, camera flash, shark bite, floating text. */
	public static final class Effect {
		public enum Type { IMPACT, SHOCK, TEXT, FLASH, BITE, FOAM }

		private final Type type;
		private final double x;
		private final double y;
		private final String text;
		private final Color color;
		private final int life;
		private int age;

		Effect(Type type, double x, double y, String text, Color color, int life)
		{
			this.type = type;
			this.x = x;
			this.y = y;
			this.text = text;
			this.color = color;
			this.life = life;
		}

		public Type getType()
		{
			return type;
		}

		public double getX()
		{
			return x;
		}

		public double getY()
		{
			return y;
		}

		public String getText()
		{
			return text;
		}

		public Color getColor()
		{
			return color;
		}

		public int getAge()
		{
			return age;
		}

		public int getLife()
		{
			return life;
		}
	}

	/** A legal fish on your stringer. */
	public static final class Kept {
		private final Species4_1 species;
		private final double size;
		private final int value;

		Kept(Species4_1 species, double size, int value)
		{
			this.species = species;
			this.size = size;
			this.value = value;
		}

		public Species4_1 getSpecies()
		{
			return species;
		}

		public double getSize()
		{
			return size;
		}

		public int getValue()
		{
			return value;
		}
	}

	/** One photo from the camera. DisplayGame4_1 attaches a thumbnail picture. */
	public static final class Photo {
		public enum Quality { SHARP, SOFT, BLURRY }

		private final List<Species4_1> subjects;
		private final int value;
		private final Quality quality;
		private final double x;
		private final double y;
		private Species4_1 main;
		private BufferedImage thumbnail;

		Photo(List<Species4_1> subjects, int value, Quality quality, double x, double y)
		{
			this.subjects = subjects;
			this.value = value;
			this.quality = quality;
			this.x = x;
			this.y = y;
		}

		public List<Species4_1> getSubjects()
		{
			return Collections.unmodifiableList(subjects);
		}

		public int getValue()
		{
			return value;
		}

		public Quality getQuality()
		{
			return quality;
		}

		public double getX()
		{
			return x;
		}

		public double getY()
		{
			return y;
		}

		public boolean hasMammal()
		{
			for (Species4_1 s : subjects)
			{
				if (s.isMammal())
				{
					return true;
				}
			}
			return false;
		}

		public BufferedImage getThumbnail()
		{
			return thumbnail;
		}

		public void setThumbnail(BufferedImage thumbnail)
		{
			this.thumbnail = thumbnail;
		}
	}

	/** Something illegal you did. The warden finds every one of these at the dock. */
	public static final class Citation {
		private final Violation type;
		private final Species4_1 species;   // null for lobster violations
		private final double size;

		Citation(Violation type, Species4_1 species, double size)
		{
			this.type = type;
			this.species = species;
			this.size = size;
		}

		public Violation getType()
		{
			return type;
		}

		public Species4_1 getSpecies()
		{
			return species;
		}

		public double getSize()
		{
			return size;
		}

		/** One line for the citation paper and the buddy's warning. */
		public String headline(boolean mexico)
		{
			switch (type)
			{
				case PROTECTED_SPECIES:
					return species.getShortName() + (species.isMammal() ? ": protected marine mammal!" : ": protected!");
				case SHORT_FISH:
					return "Short " + species.getShortName().toLowerCase() + ": " + Species4_1.inches(size) + " (min "
							+ Species4_1.inches(species.getMinSize()) + ")";
				case OVER_LIMIT:
					return mexico ? "Fish over Mexico's limit of 5" : "Over the " + species.getShortName().toLowerCase() + " limit ("
							+ species.getBagLimit() + ")";
				case SHORT_LOBSTER:
					return String.format("Short lobster: %.2f in. (min 3.25)", size);
				case SPEARED_LOBSTER:
					return "Speared a lobster (hands only!)";
				case OVER_LOBSTER_LIMIT:
					return "Lobster over the limit of " + LOBSTER_LIMIT;
				case NO_GAUGE:
					return "Kept a lobster with no gauge";
				case NO_REPORT_CARD:
					return "Kept a lobster with no report card";
				default:
					return "";
			}
		}

		/** What your buddy or the captain teaches you about it. */
		public String[] lesson(boolean mexico)
		{
			switch (type)
			{
				case PROTECTED_SPECIES:
					return species.getFacts();
				case SHORT_FISH:
					return new String[] { species.getShortName() + " must be " + Species4_1.inches(species.getMinSize()) + " or longer.",
						"Far-away fish look small and close ones look big.", "Hover on a fish and read the size before you shoot." };
				case OVER_LIMIT:
					return mexico ? new String[] { "In Mexico it's 5 fish total per day,", "any species. Count your stringer." }
							: new String[] { "The daily limit for " + species.getShortName().toLowerCase() + " is " + species.getBagLimit() + ".",
								"Count your stringer before every shot." };
				case SHORT_LOBSTER:
					return new String[] { "Measure in the water: 3-1/4 in. carapace,", "eye socket to the back of the shell.",
						"Short ones go right back in the crack (X)." };
				case SPEARED_LOBSTER:
					return new String[] { "In California, divers take lobsters", "by hand only. Never spear a bug." };
				case OVER_LOBSTER_LIMIT:
					return new String[] { "7 lobsters per person, per day.", "Full bag? Head for the surface." };
				case NO_GAUGE:
					return new String[] { "Lobster divers must carry a gauge", "and measure every bug. $10 at the shop." };
				default:
					return new String[] { "You need a Spiny Lobster Report Card", "to take lobsters. Get one at the shop." };
			}
		}
	}

	private final Trip4_1 trip;
	private final GameMode4_1 mode;
	private final Weapon4_1 weapon;
	private final DiveTime4_1 diveTime;
	private final int width;
	private final int height;
	private final Random rng;
	private final PlayerEntity4_1 player;
	private final FlashLightEntity4_1 light;
	private final List<FishEntity4_1> fish = new ArrayList<>();
	private final List<LobsterEntity4_1> lobsters = new ArrayList<>();
	private final List<Kept> kept = new ArrayList<>();
	private final List<Double> lobsterBag = new ArrayList<>();
	private final List<Photo> photos = new ArrayList<>();
	private final List<Effect> effects = new ArrayList<>();
	private final List<String> sounds = new ArrayList<>();

	private Shot shot;
	private LobsterEntity4_1 measuring;
	private double measuringSize;
	private int measureAge;
	private final int airMax;
	private int air;
	private Phase phase = Phase.DIVING;
	private double recovery;
	private boolean recoveredSaid;
	private int dropIndex = 1;
	private final int dropsTotal;
	private int phaseFrames;
	private long frames;
	private int spawnTimer;
	private Outcome outcome = Outcome.NONE;
	private final List<Citation> citations = new ArrayList<>();
	private final List<Kept> illegalFish = new ArrayList<>();      // speared by mistake: the warden seizes these
	private final List<Double> illegalBugs = new ArrayList<>();
	private Citation lesson;           // shown by your buddy / the captain at the next breathe-up
	private boolean askOpen;           // Q at the surface: ask about sizes and limits
	private int waveAt = -1;           // frame of this breathe-up when a set wave rolls in (-1 = none)
	private int waveWarn;
	private boolean lostWeapon;
	private String lostReason = "";
	private int endTimer;
	private boolean noBagEnding;
	private String message = "";
	private Color messageColor = Color.WHITE;
	private int messageTimer;
	private SharkEntity4_1 shark;
	private boolean sharkRolled;
	private int sharkCheckAt;
	private int sharksPushed;
	private int stolenCount;
	private boolean focusing;
	private double focus;
	private double sweetSpot = 0.6;
	private int shotsLeft = PHOTO_SHOTS;
	private Photo newPhoto;

	/** Practice dive with every piece of gear (used by tests). */
	public Model4_1(Weapon4_1 weapon, DiveTime4_1 diveTime, int width, int height)
	{
		this(Trip4_1.allGear(GameMode4_1.SPEARFISHING, weapon, diveTime), width, height, new Random());
	}

	public Model4_1(Weapon4_1 weapon, DiveTime4_1 diveTime, int width, int height, Random rng)
	{
		this(Trip4_1.allGear(GameMode4_1.SPEARFISHING, weapon, diveTime), width, height, rng);
	}

	public Model4_1(GameMode4_1 mode, Weapon4_1 weapon, DiveTime4_1 diveTime, int width, int height, Random rng)
	{
		this(Trip4_1.allGear(mode, weapon, diveTime), width, height, rng);
	}

	public Model4_1(Trip4_1 trip, int width, int height, Random rng)
	{
		this.trip = trip;
		this.mode = trip.getMode();
		this.weapon = trip.getWeapon();
		this.diveTime = trip.getTime();
		this.width = width;
		this.height = height;
		this.rng = rng;
		this.airMax = trip.getBreathSeconds() * GamePanel4_1.FPS;
		this.air = airMax;
		this.dropsTotal = trip.drops();
		this.player = new PlayerEntity4_1(this.weapon, width, height);
		double radius = trip.hasFlashlight() ? LIGHT_RADIUS : DIM_RADIUS;
		this.light = new FlashLightEntity4_1(width / 2.0, height * 0.45, radius, 8, width, height);
		for (int i = 0; i < 5; i++)
		{
			spawnFish(true);
		}
		placeLobsters();
		sharkCheckAt = GamePanel4_1.FPS * (4 + rng.nextInt(6));
		if (mode == GameMode4_1.LOBSTER)
		{
			say(trip.hasFlashlight() ? "Lobster night. Find them with your light, SPACE to grab."
					: "No dive light... you can barely see. SPACE to grab.", Color.WHITE);
		}
		else if (mode == GameMode4_1.PHOTO)
		{
			say("Photo dive. Hold SPACE to focus, let go in the green to shoot.", Color.WHITE);
		}
		else if (diveTime == DiveTime4_1.NIGHT)
		{
			say(trip.hasFlashlight() ? "Night dive. Use W A S D to aim your light." : "No dive light! It's almost pitch black.", Color.WHITE);
		}
		else
		{
			say("Day dive. Know your target and its size.", Color.WHITE);
		}
	}

	private void placeLobsters()
	{
		if (diveTime != DiveTime4_1.NIGHT || trip.getSite().isMexico())
		{
			return;   // lobsters stay hidden during the day (and Mexican licenses don't cover them)
		}
		int count = mode == GameMode4_1.LOBSTER ? 7 : trip.getSite().isLobsterOk() ? 3 : 1;
		for (int i = 0; i < count; i++)
		{
			double x = width * (0.08 + 0.84 * (i + 0.5) / count) + (rng.nextDouble() - 0.5) * 50;
			double y = height - 112 + (rng.nextDouble() - 0.5) * 24;
			boolean present = mode == GameMode4_1.LOBSTER || rng.nextDouble() < 0.7;
			lobsters.add(new LobsterEntity4_1(x, y, randomCarapace(), rng, present, width));
		}
	}

	/** Lobster sizes cluster around the legal limit, so you really have to measure. */
	private double randomCarapace()
	{
		return Math.max(2.6, Math.min(4.6, 3.3 + rng.nextGaussian() * 0.38));
	}

	// ------------------------------------------------------------ main loop

	/** One frame of game logic. Called 60 times a second by DisplayGame4_1. */
	public void update(Controller4_1 c)
	{
		frames++;
		updateFish();
		updateEffects();
		updateLobsters();
		if (messageTimer > 0)
		{
			messageTimer--;
		}
		updateShark();
		if (outcome != Outcome.NONE)
		{
			endTimer++;
			return;
		}
		if (phase == Phase.SURFACE)
		{
			updateSurface(c);
			return;
		}
		phaseFrames++;

		air--;
		if (air == airMax / 4)
		{
			say("LOW AIR! Press E to go up.", BAD);
		}
		if (air < airMax / 4 && frames % 60 == 0)
		{
			sounds.add("heartbeat");
		}
		if (air <= 0)
		{
			air = 0;
			say("You blacked out...", BAD);
			sounds.add("blackout");
			end(Outcome.BLACKOUT);
			return;
		}

		if (measuring != null)
		{
			measureAge++;
			player.update();
			if (c.consume(KeyEvent.VK_K))
			{
				keepLobster();
			}
			else if (c.consume(KeyEvent.VK_X))
			{
				releaseLobster();
			}
			c.consume(KeyEvent.VK_SPACE);
			c.consume(KeyEvent.VK_G);
			c.consume(KeyEvent.VK_E);
			return;
		}

		player.move(c.axis(KeyEvent.VK_LEFT, KeyEvent.VK_RIGHT), c.axis(KeyEvent.VK_UP, KeyEvent.VK_DOWN));
		if (diveTime == DiveTime4_1.NIGHT)
		{
			if (trip.hasFlashlight())
			{
				light.move(c.axis(KeyEvent.VK_A, KeyEvent.VK_D), c.axis(KeyEvent.VK_W, KeyEvent.VK_S));
			}
			else
			{
				light.setX(player.getX());   // no dive light: only a faint glow where you look
				light.setY(player.getY());
			}
		}
		player.update();
		updateShot();
		if (outcome != Outcome.NONE)
		{
			return;
		}

		switch (mode)
		{
			case LOBSTER:
				if (c.consume(KeyEvent.VK_SPACE))
				{
					startGrab();
				}
				break;
			case PHOTO:
				updateCamera(c);
				break;
			default:
				updateSpearfishing(c);
				break;
		}
		if (outcome != Outcome.NONE)
		{
			return;
		}
		if (c.consume(KeyEvent.VK_E))
		{
			goUp();
			return;
		}
		spawnTimer--;
		if (spawnTimer <= 0)
		{
			spawnFish(false);
		}
	}

	private void updateShot()
	{
		if (shot == null)
		{
			return;
		}
		shot.age++;
		if (shot.age >= shot.duration)
		{
			Shot done = shot;
			shot = null;
			if (done.grab)
			{
				resolveGrab(done.targetX, done.targetY);
			}
			else
			{
				resolveHit(done.targetX, done.targetY, done.angle());
			}
		}
	}

	private void updateSpearfishing(Controller4_1 c)
	{
		if (c.consume(KeyEvent.VK_SPACE))
		{
			shoot();
		}
		if (c.consume(KeyEvent.VK_G) && shot == null)
		{
			if (lobsters.isEmpty())
			{
				say(diveTime == DiveTime4_1.DAY ? "No lobsters out during the day. Try a night dive."
						: "No lobsters around here.", Color.LIGHT_GRAY);
			}
			else
			{
				sounds.add("thrust");
				resolveGrab(player.getX(), player.getY());
			}
		}
		if (c.consume(KeyEvent.VK_R))
		{
			if (player.startReload())
			{
				sounds.add("reload");
				say("Reloading...", INFO);
			}
			else if (weapon == Weapon4_1.SPEARGUN && player.getState() == PlayerEntity4_1.State.READY)
			{
				say("Already loaded.", Color.LIGHT_GRAY);
			}
		}
	}

	// ------------------------------------------------------------ breath holds

	/** E underwater: head up for a breath (or end the trip after the last drop). */
	private void goUp()
	{
		focusing = false;
		sounds.add("surface");
		if (dropIndex >= dropsTotal)
		{
			say("Last breath hold. Heading in.", INFO);
			end(Outcome.SURFACED);
			return;
		}
		phase = Phase.SURFACE;
		phaseFrames = 0;
		recovery = 0;
		recoveredSaid = false;
		askOpen = false;
		waveWarn = 0;
		waveAt = waveSite() && rng.nextDouble() < WAVE_CHANCE ? 20 + rng.nextInt(140) : -1;
		sounds.add("gasp");
		say(lesson != null ? (isCaptain() ? "The captain wants a word..." : "Your buddy wants a word...")
				: "Breathe up... rest before the next drop.", INFO);
	}

	private void updateSurface(Controller4_1 c)
	{
		phaseFrames++;
		recovery = Math.min(1.0, recovery + 1.0 / BREATHE_UP_FRAMES);
		if (recovery >= 1.0 && !recoveredSaid)
		{
			recoveredSaid = true;
			say("Breathed up. SPACE to drop again.", GOOD);
		}
		if (c.consume(KeyEvent.VK_Q))
		{
			askOpen = !askOpen;
			sounds.add("click");
		}
		if (waveAt >= 0 && phaseFrames == waveAt)
		{
			waveWarn = WAVE_WARNING;
			askOpen = false;
			sounds.add("surface");
			say("BIG SET WAVE! Duck dive under it: SPACE!", WARN);
		}
		if (waveWarn > 0)
		{
			waveWarn--;
			if (waveWarn == 0)
			{
				waveAt = -1;
				waveHits();
				if (outcome != Outcome.NONE)
				{
					return;
				}
			}
		}
		if (c.consume(KeyEvent.VK_SPACE))
		{
			boolean ducked = waveWarn > 0;
			drop();
			if (ducked)
			{
				say("You duck dove under the wave. Nice.", GOOD);
			}
		}
		else if (c.consume(KeyEvent.VK_E))
		{
			say("Heading in.", INFO);
			end(Outcome.SURFACED);
		}
		c.consume(KeyEvent.VK_G);
		c.consume(KeyEvent.VK_R);
		spawnTimer--;
		if (spawnTimer <= 0)
		{
			spawnFish(false);
		}
	}

	/** Shore dives with a spear in your hand: waves can rip it away. */
	private boolean waveSite()
	{
		return trip.getSite().getTravel() == DiveSite4_1.Travel.TRUCK
				&& (weapon == Weapon4_1.POLE_SPEAR || weapon == Weapon4_1.SPEARGUN);
	}

	private void waveHits()
	{
		effects.add(new Effect(Effect.Type.FOAM, width / 2.0, height / 2.0, null, Color.WHITE, 70));
		sounds.add("bubbles");
		recovery = 0;
		recoveredSaid = false;
		if (!trip.hasFloat() && rng.nextDouble() < WAVE_TAKES_GUN)
		{
			loseWeapon("wave", "The wave ripped your " + weapon.getDisplayName().toLowerCase() + " away! Swim in.");
		}
		else
		{
			say(trip.hasFloat() ? "Rolled! Your gun stayed clipped to the float line." : "Rolled by the wave! You held on to your gun.", WARN);
		}
	}

	private void loseWeapon(String reason, String text)
	{
		lostWeapon = true;
		lostReason = reason;
		say(text, BAD);
		end(Outcome.SURFACED);
	}

	/** Test helper: a set wave starts rolling in right now. */
	void testWave()
	{
		waveAt = phaseFrames + 1;
	}

	private void drop()
	{
		double r = Math.max(0.35, recovery);
		lesson = null;   // you heard the lesson
		askOpen = false;
		waveAt = -1;
		waveWarn = 0;
		dropIndex++;
		phase = Phase.DIVING;
		phaseFrames = 0;
		air = (int) Math.round(airMax * r);
		sharkRolled = false;
		sharkCheckAt = GamePanel4_1.FPS * (3 + rng.nextInt(7));
		sounds.add("bubbles");
		if (recovery < 0.999)
		{
			say("Rushed your breathe-up: only " + Math.round(r * 100) + "% air.", WARN);
		}
		else
		{
			say("Dive " + dropIndex + " of " + dropsTotal + ".", Color.WHITE);
		}
	}

	// ------------------------------------------------------------ spearfishing

	private void shoot()
	{
		if (shot != null)
		{
			return;
		}
		if (!player.canShoot())
		{
			if (player.getState() == PlayerEntity4_1.State.EMPTY)
			{
				say("Empty! Press R to reload.", new Color(255, 180, 60));
			}
			return;
		}
		player.fire();
		sounds.add(weapon == Weapon4_1.SPEARGUN ? "shot" : "thrust");
		int duration = weapon == Weapon4_1.SPEARGUN ? 10 : 5;
		shot = new Shot(player.muzzleX(), player.muzzleY(), player.getX(), player.getY(), duration, false);
	}

	/** Collision detection: what (if anything) did the spear hit? */
	private void resolveHit(double px, double py, double angle)
	{
		if (!isLitAt(px, py))
		{
			say(trip.hasFlashlight() ? "Too dark to see a target. Light it up first (W A S D)." : "Too dark! You need a dive light.", WARN);
			sounds.add("miss");
			return;
		}
		if (shark != null && shark.isApproaching() && shark.hitTest(px, py, HIT_TOLERANCE))
		{
			shark.pushAway();
			sharkTurned("Bonk! It turned away.");
			return;
		}
		FishEntity4_1 target = fishAt(px, py, HIT_TOLERANCE);
		LobsterEntity4_1 lobster = lobsterAt(px, py, HIT_TOLERANCE);
		if (lobster != null && (target == null || target.getDepth() <= 1.0))
		{
			lobster.take();
			effects.add(new Effect(Effect.Type.IMPACT, px, py, null, Color.WHITE, 16));
			sounds.add("hit");
			illegalBugs.add(lobster.getCarapace());
			cite(Violation.SPEARED_LOBSTER, null, lobster.getCarapace());
			return;
		}
		if (target == null)
		{
			say("Missed!", Color.LIGHT_GRAY);
			sounds.add("miss");
			return;
		}
		if (target.getDepth() < weapon.getMinDepth())
		{
			say("Too far for the pole spear. Wait for a closer fish.", WARN);
			sounds.add("miss");
			return;
		}
		target.spear(px, py, angle);
		effects.add(new Effect(Effect.Type.IMPACT, px, py, null, Color.WHITE, 16));
		sounds.add("hit");
		Species4_1 s = target.getSpecies();
		double size = target.getSize();
		if (s.isProtected())
		{
			bust(Violation.PROTECTED_SPECIES, s, size, s.getDisplayName() + " is PROTECTED!");
			return;
		}
		if (!s.isLegalSize(size))
		{
			bust(Violation.SHORT_FISH, s, size, "Short! " + s.getShortName() + " must be " + Species4_1.inches(s.getMinSize()));
			return;
		}
		if (trip.getSite().isMexico() && kept.size() + illegalFish.size() >= MEXICO_LIMIT)
		{
			bust(Violation.OVER_LIMIT, s, size, "That's fish number " + (MEXICO_LIMIT + 1) + ". Mexico's limit is 5!");
			return;
		}
		if (!trip.getSite().isMexico() && countKept(s) >= s.getBagLimit())
		{
			bust(Violation.OVER_LIMIT, s, size, "Over the limit! Only " + s.getBagLimit() + " " + s.getShortName() + " per day.");
			return;
		}
		int value = s.priceFor(size);
		kept.add(new Kept(s, size, value));
		effects.add(new Effect(Effect.Type.TEXT, px, py - 30, "+$" + value + " " + s.getShortName() + " " + Species4_1.inches(size), GOOD, 80));
		if (s == Species4_1.ELECTRIC_RAY)
		{
			air = Math.max(1, air - airMax / 5);
			effects.add(new Effect(Effect.Type.SHOCK, px, py, null, Color.YELLOW, 24));
			sounds.add("zap");
			say("ZAP! The electric ray shocked you. -20% air", new Color(255, 240, 90));
		}
		else
		{
			sounds.add("catch");
			if (trip.getSite().isMexico() && kept.size() == MEXICO_LIMIT)
			{
				say("That's 5 fish: Mexico's spearfishing limit. Press E.", GOOD);
			}
			else
			{
				say("Nice shot! " + s.getShortName() + ", " + Species4_1.inches(size), GOOD);
			}
		}
	}

	/** A wrong fish goes on your stringer anyway (it's dead), and your buddy tells you about it. */
	private void bust(Violation v, Species4_1 s, double size, String text)
	{
		illegalFish.add(new Kept(s, size, 0));
		cite(v, s, size);
	}

	private void cite(Violation v, Species4_1 s, double size)
	{
		Citation c = new Citation(v, s, size);
		citations.add(c);
		lesson = c;
		sounds.add("buzzer");
		effects.add(new Effect(Effect.Type.TEXT, player.getX(), player.getY() - 40, "ILLEGAL!", BAD, 80));
		say((isCaptain() ? "The captain saw that: " : "Your buddy shakes his head: ") + c.headline(trip.getSite().isMexico()), BAD);
	}

	/** Boat trips have a captain watching; shore dives have your dive buddy. */
	public boolean isCaptain()
	{
		DiveSite4_1.Travel t = trip.getSite().getTravel();
		return t == DiveSite4_1.Travel.CHARTER || t == DiveSite4_1.Travel.BAJA;
	}

	private int countKept(Species4_1 s)
	{
		int n = 0;
		for (Kept k : kept)
		{
			if (k.species == s)
			{
				n++;
			}
		}
		return n;
	}

	private FishEntity4_1 fishAt(double px, double py, double tol)
	{
		FishEntity4_1 target = null;
		for (FishEntity4_1 f : fish)
		{
			if (f.hitTest(px, py, tol) && (target == null || f.getDepth() > target.getDepth()))
			{
				target = f;   // closest fish under the crosshair wins
			}
		}
		return target;
	}

	private LobsterEntity4_1 lobsterAt(double px, double py, double tol)
	{
		for (LobsterEntity4_1 l : lobsters)
		{
			if (l.grabbable(px, py, tol))
			{
				return l;
			}
		}
		return null;
	}

	/** True if you can see this spot: always in the day, only inside your light at night. */
	public boolean isLitAt(double px, double py)
	{
		return diveTime == DiveTime4_1.DAY || light.isLit(px, py);
	}

	// ------------------------------------------------------------ camera (La Jolla)

	private void updateCamera(Controller4_1 c)
	{
		boolean down = c.isDown(KeyEvent.VK_SPACE);
		c.consume(KeyEvent.VK_SPACE);
		if (shotsLeft <= 0)
		{
			if (down && messageTimer < 60)
			{
				say("Memory card full! Press E to head up.", WARN);
			}
			focusing = false;
			return;
		}
		if (down)
		{
			if (!focusing)
			{
				focusing = true;
				focus = 0;
				sweetSpot = 0.45 + rng.nextDouble() * 0.35;
			}
			focus = Math.min(FOCUS_MAX, focus + FOCUS_SPEED);
		}
		else if (focusing)
		{
			focusing = false;
			takePhoto();
		}
	}

	private void takePhoto()
	{
		shotsLeft--;
		player.fire();
		sounds.add("shutter");
		double d = Math.abs(focus - sweetSpot);
		Photo.Quality q = d <= SHARP_BAND ? Photo.Quality.SHARP : d <= SOFT_BAND ? Photo.Quality.SOFT : Photo.Quality.BLURRY;
		double px = player.getX();
		double py = player.getY();
		List<Species4_1> subjects = new ArrayList<>();
		double sum = 0;
		for (FishEntity4_1 f : framed())
		{
			subjects.add(f.getSpecies());
			sum += f.getSpecies().getPhotoValue() * Math.max(0.6, Math.min(1.4, f.getDepth()));
		}
		double mult = q == Photo.Quality.SHARP ? 1.0 : q == Photo.Quality.SOFT ? 0.45 : 0.12;
		double raw = subjects.isEmpty() ? 0 : Math.min(PHOTO_CAP, sum * (1 + 0.3 * (subjects.size() - 1)) * mult);
		Species4_1 main = null;
		for (Species4_1 s : subjects)
		{
			if (main == null || s.getPhotoValue() > main.getPhotoValue())
			{
				main = s;
			}
		}
		int repeats = 0;
		for (Photo old : photos)
		{
			if (main != null && old.main == main)
			{
				repeats++;   // the surf shop already has this one: each repeat sells for half
			}
		}
		int value = (int) Math.round(raw * Math.pow(0.5, repeats));
		Photo p = new Photo(subjects, value, q, px, py);
		p.main = main;
		photos.add(p);
		newPhoto = p;
		effects.add(new Effect(Effect.Type.FLASH, px, py, null, Color.WHITE, 12));
		String label = q == Photo.Quality.SHARP ? "SHARP!" : q == Photo.Quality.SOFT ? "a bit soft" : "BLURRY";
		if (subjects.isEmpty())
		{
			say("Just water. Frame an animal first!", Color.LIGHT_GRAY);
		}
		else
		{
			if (repeats > 0)
			{
				label += " (repeat)";
			}
			effects.add(new Effect(Effect.Type.TEXT, px, py - VIEW_H / 2.0 - 42, "+$" + value + "  " + label,
					q == Photo.Quality.SHARP ? GOOD : q == Photo.Quality.SOFT ? WARN : BAD, 80));
			say(subjects.size() + (subjects.size() == 1 ? " animal" : " animals") + " in frame, " + label
					+ "  (" + shotsLeft + " shots left)", q == Photo.Quality.BLURRY ? WARN : GOOD);
		}
	}

	/** Animals whose middle is inside the viewfinder right now. */
	public List<FishEntity4_1> framed()
	{
		List<FishEntity4_1> out = new ArrayList<>();
		for (FishEntity4_1 f : fish)
		{
			if (!f.isSpeared() && Math.abs(f.getX() - player.getX()) <= VIEW_W / 2.0
					&& Math.abs(f.getY() - player.getY()) <= VIEW_H / 2.0)
			{
				out.add(f);
			}
		}
		return out;
	}

	// ------------------------------------------------------------ the taxman (shark)

	private void updateShark()
	{
		if (shark == null)
		{
			if (mode == GameMode4_1.SPEARFISHING && outcome == Outcome.NONE && phase == Phase.DIVING
					&& !sharkRolled && phaseFrames >= sharkCheckAt)
			{
				sharkRolled = true;
				if (hasCatch() && rng.nextDouble() < sharkChance())
				{
					spawnShark();
				}
			}
			return;
		}
		boolean pointed = outcome == Outcome.NONE && phase == Phase.DIVING && measuring == null
				&& shark.hitTest(player.getX(), player.getY(), 16) && isLitAt(player.getX(), player.getY());
		SharkEntity4_1.Event ev = shark.update(pointed);
		if (ev == SharkEntity4_1.Event.TURNED)
		{
			sharkTurned("You stared it down. It turned away!");
		}
		else if (ev == SharkEntity4_1.Event.BIT)
		{
			stolenCount += kept.size() + lobsterBag.size() + illegalFish.size();
			kept.clear();
			lobsterBag.clear();
			illegalFish.clear();   // the warden still hears about it from your buddy
			sounds.add("chomp");
			effects.add(new Effect(Effect.Type.BITE, width / 2.0, height / 2.0, null, Color.RED, 30));
			say("The taxman took your whole catch!", BAD);
			if (outcome == Outcome.NONE && (weapon == Weapon4_1.POLE_SPEAR || weapon == Weapon4_1.SPEARGUN)
					&& !trip.hasFloat() && rng.nextDouble() < SHARK_TAKES_GUN)
			{
				loseWeapon("shark", "It bit your " + weapon.getDisplayName().toLowerCase() + " and swam off with it! Swim in.");
			}
		}
		if (shark.isGone())
		{
			shark = null;
		}
	}

	private void sharkTurned(String text)
	{
		sharksPushed++;
		sounds.add("tailflip");
		effects.add(new Effect(Effect.Type.TEXT, shark.getX(), shark.getY() - 60, "PUSHED AWAY!", GOOD, 70));
		say(text, GOOD);
	}

	private boolean hasCatch()
	{
		return !kept.isEmpty() || !lobsterBag.isEmpty() || !illegalFish.isEmpty();
	}

	/** Not too often: about 1 in 3 breath holds with fish on you, half that with a float. */
	double sharkChance()
	{
		double chance = trip.hasFloat() ? 0.15 : 0.32;
		if (trip.getSite().isOffshore())
		{
			chance *= 1.4;
		}
		if (diveTime == DiveTime4_1.NIGHT)
		{
			chance *= 0.6;
		}
		return chance;
	}

	void spawnShark()
	{
		shark = new SharkEntity4_1(width * (0.3 + rng.nextDouble() * 0.4), height * (0.32 + rng.nextDouble() * 0.22), rng);
		sounds.add("shark");
		say("SHARK! Point your " + weapon.getDisplayName().toLowerCase() + " at it!", WARN);
	}

	// ------------------------------------------------------------ lobsters

	private void updateLobsters()
	{
		for (LobsterEntity4_1 l : lobsters)
		{
			l.update(light.getX(), light.getY(), light.getRadius(), diveTime == DiveTime4_1.NIGHT);
			if (l.consumeBoltEvent())
			{
				sounds.add("tailflip");
				if (outcome == Outcome.NONE && measuring == null)
				{
					say("It bolted! Don't blind it: use the edge of your light.", WARN);
				}
			}
			if (l.readyToRespawn())
			{
				l.respawn(randomCarapace());   // a new lobster moves into the empty crack
			}
		}
	}

	private void startGrab()
	{
		if (shot != null || !player.canShoot())
		{
			return;
		}
		player.fire();
		sounds.add("thrust");
		shot = new Shot(player.muzzleX(), player.muzzleY(), player.getX(), player.getY(), 8, true);
	}

	/** Grabbing by hand: only lobsters that are out of the crack, and only if you can see them. */
	private void resolveGrab(double px, double py)
	{
		if (!isLitAt(px, py))
		{
			say(trip.hasFlashlight() ? "Too dark to see. Light it up first (W A S D)." : "Too dark! You need a dive light.", WARN);
			sounds.add("miss");
			return;
		}
		LobsterEntity4_1 target = lobsterAt(px, py, 12);
		if (target == null)
		{
			boolean antennae = false;
			for (LobsterEntity4_1 l : lobsters)
			{
				antennae |= l.antennaeAt(px, py, 10);
			}
			if (antennae)
			{
				say("Just antennae. Wait for it to come out of the crack.", WARN);
			}
			else if (fishAt(px, py, HIT_TOLERANCE) != null)
			{
				say("You can't grab fish. Lobsters only!", WARN);
			}
			else
			{
				say("Nothing there to grab.", Color.LIGHT_GRAY);
			}
			sounds.add("miss");
			return;
		}
		double chance;
		if (target.isTwitching())
		{
			chance = 0.5;   // already spooked: harder to catch
		}
		else if (target.getState() == LobsterEntity4_1.State.PEEKING)
		{
			chance = 0.7;
		}
		else
		{
			chance = 0.85;
		}
		if (rng.nextDouble() > chance)
		{
			if (target.startle())
			{
				say("Missed! It tail-flipped away.", WARN);
			}
			else
			{
				say("Missed! It shot back into the crack.", WARN);
				sounds.add("miss");
			}
			return;
		}
		target.take();
		measuring = target;
		measuringSize = target.getCarapace();
		measureAge = 0;
		sounds.add("grab");
		say(trip.hasGauge() ? "Got one! Measure it:  K = keep   X = release" : "Got one! No gauge... K = keep   X = release", Color.WHITE);
	}

	private void keepLobster()
	{
		double size = measuringSize;
		measuring = null;
		Violation v = Violation.NONE;
		if (lobsterBag.size() + illegalBugs.size() >= LOBSTER_LIMIT)
		{
			v = Violation.OVER_LOBSTER_LIMIT;
		}
		else if (size < LobsterEntity4_1.LEGAL_SIZE)
		{
			v = Violation.SHORT_LOBSTER;
		}
		else if (!trip.hasGauge())
		{
			v = Violation.NO_GAUGE;
		}
		else if (!trip.hasReportCard())
		{
			v = Violation.NO_REPORT_CARD;
		}
		sounds.add("keep");
		if (v != Violation.NONE)
		{
			illegalBugs.add(size);
			cite(v, null, size);
		}
		else
		{
			lobsterBag.add(size);
			int value = lobsterPrice(size);
			effects.add(new Effect(Effect.Type.TEXT, player.getX(), player.getY() - 30,
					"+$" + value + " Spiny Lobster (" + inches(size) + ")", GOOD, 80));
		}
		if (!trip.hasLobsterBag())
		{
			noBagEnding = true;
			say("No lobster bag! You swim it in by hand. Trip over.", WARN);
			end(Outcome.SURFACED);
			return;
		}
		if (v == Violation.NONE)
		{
			if (lobsterBag.size() == LOBSTER_LIMIT)
			{
				say("Limit of " + LOBSTER_LIMIT + " lobsters! Press E to head up.", GOOD);
			}
			else
			{
				say("Legal! " + inches(size) + ". Into the bag.", GOOD);
			}
		}
	}

	private void releaseLobster()
	{
		double size = measuringSize;
		measuring = null;
		sounds.add("release");
		if (size < LobsterEntity4_1.LEGAL_SIZE)
		{
			say("Good call. It was " + inches(size) + ". Too short.", GOOD);
		}
		else
		{
			say("That one was legal (" + inches(size) + "). Let go anyway.", Color.LIGHT_GRAY);
		}
	}

	public static int lobsterPrice(double size)
	{
		return 30 + (int) ((size - LobsterEntity4_1.LEGAL_SIZE) / 0.25) * 8;
	}

	public static String inches(double size)
	{
		return String.format("%.2f in.", size);
	}

	// ------------------------------------------------------------ helpers

	private void end(Outcome o)
	{
		outcome = o;
		endTimer = 0;
		focusing = false;
	}

	private void spawnFish(boolean onScreen)
	{
		spawnTimer = 25 + rng.nextInt(40);
		int alive = 0;
		boolean bigShark = false;
		for (FishEntity4_1 f : fish)
		{
			if (!f.isSpeared())
			{
				alive++;
				bigShark |= f.getSpecies() == Species4_1.WHITE_SHARK;
			}
		}
		int target = mode == GameMode4_1.LOBSTER ? 6 : diveTime == DiveTime4_1.DAY ? 9 : 11;
		if (trip.isPolluted())
		{
			target -= 3;   // dirty water: fewer fish
		}
		if (alive >= target)
		{
			return;
		}
		Species4_1 s = trip.getSite().randomSpecies(rng);
		if (s == Species4_1.WHITE_SHARK && (bigShark || onScreen))
		{
			s = Species4_1.GARIBALDI;
		}
		int dir = rng.nextBoolean() ? 1 : -1;
		double depth;
		if (s == Species4_1.WHITE_SHARK)
		{
			depth = 0.7 + rng.nextDouble() * 0.35;
		}
		else if (s.isMammal())
		{
			depth = 0.55 + rng.nextDouble() * 0.6;   // seals cruise by in the background, sometimes close
		}
		else
		{
			depth = 0.6 + rng.nextDouble() * 0.75;
		}
		double speed = s.randomSpeed(rng) * diveTime.getFishSpeed() * (0.6 + 0.4 * depth);
		double y = s.randomY(rng, height);
		FishEntity4_1 f = new FishEntity4_1(s, 0, y, dir, depth, speed, rng.nextDouble() * Math.PI * 2, s.randomSize(rng));
		double x;
		if (onScreen)
		{
			x = width * (0.12 + rng.nextDouble() * 0.76);
		}
		else
		{
			x = dir > 0 ? -f.getWidth() / 2 - 10 : width + f.getWidth() / 2 + 10;
		}
		f.setX(x);
		fish.add(f);
		if (s == Species4_1.WHITE_SHARK && mode == GameMode4_1.SPEARFISHING)
		{
			say("White shark! Stay calm... and don't shoot it.", WARN);
		}
		if (s.isMammal() && !onScreen && rng.nextInt(3) == 0)
		{
			sounds.add("seal");
		}
	}

	private void updateFish()
	{
		Iterator<FishEntity4_1> it = fish.iterator();
		while (it.hasNext())
		{
			FishEntity4_1 f = it.next();
			f.update();
			if (f.isGone(width))
			{
				it.remove();
			}
		}
	}

	private void updateEffects()
	{
		Iterator<Effect> it = effects.iterator();
		while (it.hasNext())
		{
			Effect e = it.next();
			e.age++;
			if (e.age >= e.life)
			{
				it.remove();
			}
		}
	}

	private void say(String text, Color color)
	{
		message = text;
		messageColor = color;
		messageTimer = 150;
	}

	// ------------------------------------------------------------ test helpers (package-private)

	/** Test helper: put a fish exactly where a test wants it. */
	void testAddFish(FishEntity4_1 f)
	{
		fish.add(f);
	}

	/** Test helper: a fish already on your stringer. */
	void testKeep(Species4_1 s, double size)
	{
		kept.add(new Kept(s, size, s.priceFor(size)));
	}

	/** Test helper: pretend you just grabbed a lobster of this size. */
	void testGrabLobster(double size)
	{
		measuring = new LobsterEntity4_1(width / 2.0, height - 112, size, rng, true, width);
		measuringSize = size;
		measureAge = 0;
	}

	// ------------------------------------------------------------ getters

	/** Sounds requested since the last call (DisplayGame4_1 plays them). */
	public List<String> drainSounds()
	{
		List<String> out = new ArrayList<>(sounds);
		sounds.clear();
		return out;
	}

	/** The photo just taken (once), so the view can attach a thumbnail. */
	public Photo consumeNewPhoto()
	{
		Photo p = newPhoto;
		newPhoto = null;
		return p;
	}

	/** Fish sorted far to near, so close fish are drawn on top. */
	public List<FishEntity4_1> getFishByDepth()
	{
		List<FishEntity4_1> sorted = new ArrayList<>(fish);
		sorted.sort(Comparator.comparingDouble(FishEntity4_1::getDepth));
		return sorted;
	}

	/** The fish under your crosshair that you can see (for the name + size label), or null. */
	public FishEntity4_1 getHoverFish()
	{
		if (phase != Phase.DIVING || measuring != null || outcome != Outcome.NONE || mode == GameMode4_1.LOBSTER)
		{
			return null;
		}
		if (!isLitAt(player.getX(), player.getY()))
		{
			return null;
		}
		return fishAt(player.getX(), player.getY(), 10);
	}

	public List<FishEntity4_1> getFish()
	{
		return Collections.unmodifiableList(fish);
	}

	public List<LobsterEntity4_1> getLobsters()
	{
		return Collections.unmodifiableList(lobsters);
	}

	public boolean hasLobsters()
	{
		return !lobsters.isEmpty();
	}

	public List<Kept> getKept()
	{
		return Collections.unmodifiableList(kept);
	}

	/** Species on your stringer (for drawing). */
	public List<Species4_1> getCaught()
	{
		List<Species4_1> out = new ArrayList<>();
		for (Kept k : kept)
		{
			out.add(k.species);
		}
		return out;
	}

	public List<Double> getLobsterBag()
	{
		return Collections.unmodifiableList(lobsterBag);
	}

	public List<Photo> getPhotos()
	{
		return Collections.unmodifiableList(photos);
	}

	public int getFishValue()
	{
		int sum = 0;
		for (Kept k : kept)
		{
			sum += k.value;
		}
		return sum;
	}

	public int getLobsterValue()
	{
		int sum = 0;
		for (double size : lobsterBag)
		{
			sum += lobsterPrice(size);
		}
		return sum;
	}

	public int getPhotoValue()
	{
		int sum = 0;
		for (Photo p : photos)
		{
			sum += p.value;
		}
		return sum;
	}

	/** Dollar value of everything you're carrying right now. */
	public int getScore()
	{
		return getFishValue() + getLobsterValue() + getPhotoValue();
	}

	public List<Effect> getEffects()
	{
		return Collections.unmodifiableList(effects);
	}

	public PlayerEntity4_1 getPlayer()
	{
		return player;
	}

	public FlashLightEntity4_1 getLight()
	{
		return light;
	}

	public SharkEntity4_1 getShark()
	{
		return shark;
	}

	public Shot getShot()
	{
		return shot;
	}

	public boolean isMeasuring()
	{
		return measuring != null;
	}

	public double getMeasuringSize()
	{
		return measuringSize;
	}

	public int getMeasureAge()
	{
		return measureAge;
	}

	public double getAirFraction()
	{
		return air / (double) airMax;
	}

	public double getAirSeconds()
	{
		return air / (double) GamePanel4_1.FPS;
	}

	public Phase getPhase()
	{
		return phase;
	}

	public double getRecovery()
	{
		return recovery;
	}

	public int getDropIndex()
	{
		return dropIndex;
	}

	/** Frames since the current dive or breathe-up started. */
	public int getPhaseFramesForView()
	{
		return phaseFrames;
	}

	public int getDropsTotal()
	{
		return dropsTotal;
	}

	public boolean isFocusing()
	{
		return focusing;
	}

	public double getFocus()
	{
		return focus;
	}

	public double getSweetSpot()
	{
		return sweetSpot;
	}

	public int getShotsLeft()
	{
		return shotsLeft;
	}

	public int getSharksPushed()
	{
		return sharksPushed;
	}

	public int getStolenCount()
	{
		return stolenCount;
	}

	public Outcome getOutcome()
	{
		return outcome;
	}

	public boolean isOver()
	{
		return outcome != Outcome.NONE;
	}

	public boolean isNoBagEnding()
	{
		return noBagEnding;
	}

	public int getEndTimer()
	{
		return endTimer;
	}

	public List<Citation> getCitations()
	{
		return Collections.unmodifiableList(citations);
	}

	public boolean hasViolations()
	{
		return !citations.isEmpty();
	}

	/** The first violation (or NONE). */
	public Violation getViolation()
	{
		return citations.isEmpty() ? Violation.NONE : citations.get(0).type;
	}

	public Species4_1 getIllegalCatch()
	{
		return citations.isEmpty() ? null : citations.get(0).species;
	}

	public double getViolationSize()
	{
		return citations.isEmpty() ? 0 : citations.get(0).size;
	}

	public List<Kept> getIllegalFish()
	{
		return Collections.unmodifiableList(illegalFish);
	}

	public List<Double> getIllegalBugs()
	{
		return Collections.unmodifiableList(illegalBugs);
	}

	/** The mistake your buddy / the captain explains at the surface (null = none). */
	public Citation getLesson()
	{
		return lesson;
	}

	public boolean isAskOpen()
	{
		return askOpen;
	}

	/** Frames left to duck dive before a set wave hits (0 = no wave coming). */
	public int getWaveWarn()
	{
		return waveWarn;
	}

	public boolean isLostWeapon()
	{
		return lostWeapon;
	}

	/** "wave" or "shark". */
	public String getLostReason()
	{
		return lostReason;
	}

	public String getMessage()
	{
		return message;
	}

	public Color getMessageColor()
	{
		return messageColor;
	}

	public int getMessageTimer()
	{
		return messageTimer;
	}

	public int getSecondsUnderwater()
	{
		return (int) (frames / GamePanel4_1.FPS);
	}

	public Trip4_1 getTrip()
	{
		return trip;
	}

	public GameMode4_1 getMode()
	{
		return mode;
	}

	public Weapon4_1 getWeapon()
	{
		return weapon;
	}

	public DiveTime4_1 getDiveTime()
	{
		return diveTime;
	}
}
