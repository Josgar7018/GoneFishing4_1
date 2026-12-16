package goneFishing;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

/**
 * The dive sites on the San Diego map. Each one has its own trip cost,
 * travel animation, scenery, rules and fish.
 */
public enum DiveSite4_1 {

	MISSION_BEACH("Mission Beach", "Sandy shore dive", Travel.TRUCK, Scenery.SAND, 0, 762, 352, 4,
			true, false, false, false, false, 0.55,
			"HALIBUT:14,ROUND_STINGRAY:13,ELECTRIC_RAY:7,KELP_BASS:7,SCORPIONFISH:4,WHITE_SEABASS:2,SHEEPHEAD:2,GARIBALDI:4,WHITE_SHARK:2",
			"Free and close to home. Sand flats:",
			"halibut and rays. After rain the water",
			"gets dirty and you can get sick."),
	MISSION_JETTY("Mission Bay Jetty", "Rocky jetty, boat traffic", Travel.TRUCK, Scenery.JETTY, 5, 748, 412, 4,
			true, true, false, false, false, 0.30,
			"KELP_BASS:14,SHEEPHEAD:10,SCORPIONFISH:12,MORAY_EEL:10,GARIBALDI:16,HALIBUT:4,ROUND_STINGRAY:4,ELECTRIC_RAY:3,GIANT_SEA_BASS:2",
			"Boulders full of calicos and bugs.",
			"Boats pass right over you: stay low.",
			"Good for Lobster Night."),
	LA_JOLLA("La Jolla Cove", "Marine reserve: photos only", Travel.TRUCK, Scenery.COVE, 5, 714, 224, 4,
			false, false, true, false, false, 0.25,
			"GARIBALDI:20,SEA_LION:7,HARBOR_SEAL:6,GIANT_SEA_BASS:6,SHEEPHEAD:9,KELP_BASS:8,MORAY_EEL:5,ROUND_STINGRAY:4,HALIBUT:3,WHITE_SEABASS:2,YELLOWTAIL:2",
			"A State Marine Reserve: taking",
			"anything is illegal. Bring a camera,",
			"swim with seals. Photos pay pocket change."),
	POINT_LOMA("Point Loma Kelp", "Charter boat to the kelp beds", Travel.CHARTER, Scenery.KELP, 120, 700, 512, 5,
			true, true, false, false, true, 0,
			"WHITE_SEABASS:10,YELLOWTAIL:10,KELP_BASS:12,SHEEPHEAD:10,HALIBUT:4,GARIBALDI:10,GIANT_SEA_BASS:5,YELLOWEYE_ROCKFISH:4,SCORPIONFISH:6,WHITE_SHARK:2,MORAY_EEL:4,ELECTRIC_RAY:3",
			"Big kelp forest off Point Loma.",
			"White seabass and yellowtail. The",
			"captain wants you to bring a speargun."),
	CATALINA("Catalina Island", "Ferry ride, crystal-clear water", Travel.FERRY, Scenery.ISLAND, 90, 220, 128, 5,
			false, false, false, false, true, 0,
			"WHITE_SEABASS:10,YELLOWTAIL:8,SHEEPHEAD:12,KELP_BASS:12,GARIBALDI:18,GIANT_SEA_BASS:8,MORAY_EEL:6,SCORPIONFISH:5,ELECTRIC_RAY:3,YELLOWEYE_ROCKFISH:3,WHITE_SHARK:1",
			"Take the ferry across the channel.",
			"Clear blue water and big fish, but",
			"garibaldi everywhere. Watch your aim."),
	BAJA("Islas Todos Santos, Baja", "Drive south + panga ride", Travel.BAJA, Scenery.BAJA, 150, 248, 640, 5,
			false, false, false, true, true, 0,
			"YELLOWTAIL:14,SHEEPHEAD:14,WHITE_SEABASS:8,KELP_BASS:12,GARIBALDI:10,GIANT_SEA_BASS:4,SCORPIONFISH:8,MORAY_EEL:6,HALIBUT:4,ROUND_STINGRAY:3",
			"Mexican rules: freedive only, 5 fish",
			"per day, fish only (no lobsters).",
			"You need a Mexican fishing license.");

	public enum Travel { TRUCK, CHARTER, FERRY, BAJA }

	public enum Scenery { SAND, JETTY, COVE, KELP, ISLAND, BAJA }

	private final String displayName;
	private final String subtitle;
	private final Travel travel;
	private final Scenery scenery;
	private final int cost;
	private final int mapX;
	private final int mapY;
	private final int drops;
	private final boolean nightOk;
	private final boolean lobsterOk;
	private final boolean photoOnly;
	private final boolean mexico;
	private final boolean offshore;
	private final double sickChance;    // chance of getting sick if you dive here during a rain advisory
	private final Map<Species4_1, Integer> weights = new EnumMap<>(Species4_1.class);
	private final int totalWeight;
	private final String[] blurb;

	DiveSite4_1(String displayName, String subtitle, Travel travel, Scenery scenery, int cost, int mapX, int mapY,
			int drops, boolean nightOk, boolean lobsterOk, boolean photoOnly, boolean mexico, boolean offshore,
			double sickChance, String fish, String... blurb)
	{
		this.displayName = displayName;
		this.subtitle = subtitle;
		this.travel = travel;
		this.scenery = scenery;
		this.cost = cost;
		this.mapX = mapX;
		this.mapY = mapY;
		this.drops = drops;
		this.nightOk = nightOk;
		this.lobsterOk = lobsterOk;
		this.photoOnly = photoOnly;
		this.mexico = mexico;
		this.offshore = offshore;
		this.sickChance = sickChance;
		this.blurb = blurb;
		int total = 0;
		for (String part : fish.split(","))
		{
			String[] kv = part.split(":");
			int w = Integer.parseInt(kv[1]);
			weights.put(Species4_1.valueOf(kv[0]), w);
			total += w;
		}
		this.totalWeight = total;
	}

	/** Picks a species using this site's mix (common fish show up more). */
	public Species4_1 randomSpecies(Random rng)
	{
		int roll = rng.nextInt(totalWeight);
		for (Map.Entry<Species4_1, Integer> e : weights.entrySet())
		{
			roll -= e.getValue();
			if (roll < 0)
			{
				return e.getKey();
			}
		}
		return Species4_1.GARIBALDI;
	}

	/** Species that live here, most common first (for the map card). */
	public List<Species4_1> getSpecies()
	{
		List<Species4_1> list = new ArrayList<>(weights.keySet());
		list.sort((a, b) -> weights.get(b) - weights.get(a));
		return list;
	}

	public boolean hasSpecies(Species4_1 s)
	{
		return weights.containsKey(s);
	}

	/** Which trip modes this site offers. */
	public List<GameMode4_1> getModes()
	{
		List<GameMode4_1> modes = new ArrayList<>();
		if (photoOnly)
		{
			modes.add(GameMode4_1.PHOTO);
			return modes;
		}
		modes.add(GameMode4_1.SPEARFISHING);
		if (lobsterOk)
		{
			modes.add(GameMode4_1.LOBSTER);
		}
		return modes;
	}

	/** True if a rain advisory makes the water dirty here (shore sites only). */
	public boolean affectedByRain()
	{
		return sickChance > 0;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	public String getSubtitle()
	{
		return subtitle;
	}

	public Travel getTravel()
	{
		return travel;
	}

	public Scenery getScenery()
	{
		return scenery;
	}

	public int getCost()
	{
		return cost;
	}

	public int getMapX()
	{
		return mapX;
	}

	public int getMapY()
	{
		return mapY;
	}

	public int getDrops()
	{
		return drops;
	}

	public boolean isNightOk()
	{
		return nightOk;
	}

	public boolean isLobsterOk()
	{
		return lobsterOk;
	}

	public boolean isPhotoOnly()
	{
		return photoOnly;
	}

	public boolean isMexico()
	{
		return mexico;
	}

	public boolean isOffshore()
	{
		return offshore;
	}

	public double getSickChance()
	{
		return sickChance;
	}

	public String[] getBlurb()
	{
		return blurb.clone();
	}
}
