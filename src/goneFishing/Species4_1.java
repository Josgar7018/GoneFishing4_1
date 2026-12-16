package goneFishing;

import java.awt.image.BufferedImage;
import java.util.Random;

/**
 * Every animal you can meet underwater: its rules (protected? size limit?
 * bag limit?), what it sells for, what a photo of it is worth, how big it
 * usually is, and how it swims.
 *
 * Kind:
 *   FISH      = legal target (counts for the Fish Collector achievement)
 *   PROTECTED = taking one is illegal: game warden
 *   MAMMAL    = seals and sea lions: protected too, but great photos
 */
public enum Species4_1 {

	//  name, sprite, kind, width, minSpeed, maxSpeed, minY, maxY, weight, price $, photo $, min size in., avg size, size spread, bag limit
	GARIBALDI("Garibaldi", "garibaldi", Kind.PROTECTED, 110, 1.2, 2.0, 0.15, 0.75, 18, 0, 1, 0, 10, 1.5, 0,
			"California's state marine fish.",
			"Common in kelp forests, but taking",
			"or keeping one is illegal."),
	GIANT_SEA_BASS("Giant Sea Bass", "giant_sea_bass", Kind.PROTECTED, 280, 0.8, 1.3, 0.25, 0.70, 6, 0, 6, 0, 55, 10, 0,
			"Can grow past 7 feet and 500 pounds",
			"and live more than 75 years.",
			"Taking one is illegal in California."),
	WHITE_SHARK("White Shark", "white_shark", Kind.PROTECTED, 400, 1.6, 2.4, 0.15, 0.55, 3, 0, 10, 0, 96, 14, 0,
			"Fully protected in California.",
			"Stay calm, keep eye contact,",
			"and give it space."),
	YELLOWEYE_ROCKFISH("Yelloweye Rockfish", "yelloweye_rockfish", Kind.PROTECTED, 120, 1.0, 1.6, 0.40, 0.80, 8, 0, 3, 0, 20, 3, 0,
			"Bright yellow eyes. Can live",
			"for over 100 years.",
			"Keeping one is illegal year-round."),
	SCORPIONFISH("California Scorpionfish", "scorpionfish", Kind.FISH, 115, 0.7, 1.2, 0.55, 0.85, 14, 30, 1, 0, 11, 1.8, 5,
			"Legal target and great eating.",
			"Venomous spines: handle with care.",
			"No size limit. Daily limit is 5."),
	ROUND_STINGRAY("Round Stingray", "round_stingray", Kind.FISH, 125, 1.0, 1.6, 0.65, 0.88, 10, 20, 1, 0, 12, 2, 10,
			"Legal target.",
			"Venomous tail barb: watch the tail",
			"when you bring it in."),
	ELECTRIC_RAY("Pacific Electric Ray", "electric_ray", Kind.FISH, 150, 0.8, 1.3, 0.45, 0.85, 7, 10, 2, 0, 32, 6, 10,
			"Legal, but it fights back.",
			"One zap can knock the air out of you.",
			"In this game a hit costs 20% air."),
	MORAY_EEL("California Moray", "moray_eel", Kind.FISH, 240, 0.9, 1.4, 0.72, 0.88, 10, 25, 2, 0, 34, 6, 10,
			"Legal target. Usually hides in",
			"rock cracks with its mouth open.",
			"Sharp teeth: keep your hands clear."),
	WHITE_SEABASS("White Seabass", "white_seabass", Kind.FISH, 270, 1.0, 1.6, 0.25, 0.65, 6, 70, 4, 28, 33, 6.5, 3,
			"The prize fish of the kelp forest.",
			"Legal at 28 inches or longer.",
			"Limit 3 (1 in SoCal, Mar 15 - Jun 15)."),
	YELLOWTAIL("Yellowtail", "yellowtail", Kind.FISH, 230, 2.2, 3.2, 0.15, 0.50, 5, 55, 3, 0, 30, 4.5, 10,
			"Fast, hard-pulling jack.",
			"Cruises through open water in schools.",
			"Check current limits before you dive."),
	SHEEPHEAD("California Sheephead", "sheephead", Kind.FISH, 140, 0.9, 1.4, 0.45, 0.80, 10, 35, 2, 12, 14, 2.6, 2,
			"Big teeth for crunching urchins.",
			"Starts life female, can turn male.",
			"Legal at 12 inches. Limit 2 in SoCal."),
	KELP_BASS("Kelp Bass", "kelp_bass", Kind.FISH, 125, 1.0, 1.6, 0.30, 0.75, 12, 25, 1, 14, 15.5, 2.2, 5,
			"Also called calico bass.",
			"Legal at 14 inches.",
			"Limit 5 (kelp + sand bass combined)."),
	HALIBUT("California Halibut", "halibut", Kind.FISH, 170, 0.6, 1.0, 0.80, 0.90, 8, 45, 2, 22, 25, 4, 5,
			"Flatfish that hides on the sand.",
			"Both eyes on one side of its head.",
			"Legal at 22 inches. Limit 5 in SoCal."),
	HARBOR_SEAL("Harbor Seal", "harbor_seal", Kind.MAMMAL, 250, 1.6, 2.6, 0.20, 0.70, 0, 0, 5, 0, 60, 6, 0,
			"Spotted and shy. They haul out",
			"on the beach at La Jolla's Children's Pool.",
			"Marine mammals: look, never touch."),
	SEA_LION("California Sea Lion", "sea_lion", Kind.MAMMAL, 290, 2.0, 3.0, 0.15, 0.65, 0, 0, 4, 0, 78, 8, 0,
			"Playful and loud. Has little ear flaps",
			"and swims with its big front flippers.",
			"Marine mammals: look, never touch.");

	public enum Kind { FISH, PROTECTED, MAMMAL }

	public static final int FRAMES = 6;

	private final String displayName;
	private final String key;
	private final Kind kind;
	private final int screenWidth;     // width on screen (pixels) for an average-size fish at depth 1.0
	private final double minSpeed;
	private final double maxSpeed;
	private final double minY;         // swim band, as a fraction of screen height
	private final double maxY;
	private final int spawnWeight;     // only used by the title screen; dive sites have their own mix
	private final int price;           // dollars for an average-size fish turned into sushi
	private final int photoValue;      // dollars for a sharp, close photo of one
	private final double minSize;      // inches, 0 = no size limit
	private final double avgSize;
	private final double sizeSpread;
	private final int bagLimit;        // per day in California, 0 = can't keep any
	private final String[] facts;

	Species4_1(String displayName, String key, Kind kind, int screenWidth, double minSpeed, double maxSpeed,
			double minY, double maxY, int spawnWeight, int price, int photoValue, double minSize, double avgSize,
			double sizeSpread, int bagLimit, String... facts)
	{
		this.displayName = displayName;
		this.key = key;
		this.kind = kind;
		this.screenWidth = screenWidth;
		this.minSpeed = minSpeed;
		this.maxSpeed = maxSpeed;
		this.minY = minY;
		this.maxY = maxY;
		this.spawnWeight = spawnWeight;
		this.price = price;
		this.photoValue = photoValue;
		this.minSize = minSize;
		this.avgSize = avgSize;
		this.sizeSpread = sizeSpread;
		this.bagLimit = bagLimit;
		this.facts = facts;
	}

	public String frameName(int frame)
	{
		return "fish_" + key + "_" + frame + ".png";
	}

	public BufferedImage image(int frame, boolean facingRight)
	{
		String name = frameName(frame % FRAMES);
		return facingRight ? Assets4_1.get(name) : Assets4_1.flipped(name);
	}

	/** Title-screen fish (legal and protected fish, no mammals). */
	public static Species4_1 random(Random rng)
	{
		int total = 0;
		for (Species4_1 s : values())
		{
			total += s.spawnWeight;
		}
		int roll = rng.nextInt(total);
		for (Species4_1 s : values())
		{
			roll -= s.spawnWeight;
			if (roll < 0)
			{
				return s;
			}
		}
		return GARIBALDI;
	}

	public double randomSpeed(Random rng)
	{
		return minSpeed + rng.nextDouble() * (maxSpeed - minSpeed);
	}

	public double randomY(Random rng, int screenHeight)
	{
		return screenHeight * (minY + rng.nextDouble() * (maxY - minY));
	}

	/** A random length in inches. Sizes cluster around the size limit, so you have to look. */
	public double randomSize(Random rng)
	{
		double s = avgSize + rng.nextGaussian() * sizeSpread;
		s = Math.max(avgSize * 0.55, Math.min(avgSize * 1.6, s));
		return Math.round(s * 4) / 4.0;   // quarter inches
	}

	/** A fish this long or longer earns a trophy bonus at the fish market. */
	public double getTrophySize()
	{
		return Math.round((avgSize + 1.3 * sizeSpread) * 2) / 2.0;
	}

	/** What the sushi from this fish sells for: bigger fish, more money. */
	public int priceFor(double size)
	{
		return (int) Math.round(price * size / avgSize);
	}

	/** True if a fish this long can be kept (no size limit, or at/over the limit). */
	public boolean isLegalSize(double size)
	{
		return size >= minSize;
	}

	public boolean isTarget()
	{
		return kind == Kind.FISH;
	}

	public boolean isProtected()
	{
		return kind != Kind.FISH;
	}

	public boolean isMammal()
	{
		return kind == Kind.MAMMAL;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	/** Short name for tight spaces ("Kelp Bass", "Sheephead"). */
	public String getShortName()
	{
		return displayName.replace("California ", "").replace("Pacific ", "");
	}

	public Kind getKind()
	{
		return kind;
	}

	public int getScreenWidth()
	{
		return screenWidth;
	}

	public int getPrice()
	{
		return price;
	}

	public int getPhotoValue()
	{
		return photoValue;
	}

	public double getMinSize()
	{
		return minSize;
	}

	public double getAvgSize()
	{
		return avgSize;
	}

	public int getBagLimit()
	{
		return bagLimit;
	}

	public String[] getFacts()
	{
		return facts.clone();
	}

	/** Legal fish only: how many kinds there are to collect. */
	public static int targetCount()
	{
		int n = 0;
		for (Species4_1 s : values())
		{
			if (s.isTarget())
			{
				n++;
			}
		}
		return n;
	}

	public static String inches(double size)
	{
		return (size == Math.floor(size) ? String.valueOf((int) size) : String.valueOf(size)) + " in.";
	}
}
