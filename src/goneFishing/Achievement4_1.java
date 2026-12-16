package goneFishing;

/**
 * The goal of the game: unlock every achievement and become the
 * Ultimate Spearo. Catch every fish, own every piece of gear, dive every site.
 */
public enum Achievement4_1 {

	FIRST_FISH("First Blood", "Spear your first legal fish."),
	FIRST_BUG("Bug Catcher", "Keep your first legal lobster."),
	BUG_LIMIT("Limit of Bugs", "Keep 7 lobsters in one night."),
	BIG_ONE("The Big One", "Land a white seabass 40 inches or longer."),
	SHUTTERBUG("Shutterbug", "Take a sharp photo with 3 or more animals in it."),
	SEAL_SELFIE("Seal of Approval", "Take a sharp photo of a seal or sea lion."),
	TAXMAN("Not Today, Taxman", "Push away 3 sharks with your speargun."),
	BY_THE_BOOK("By the Book", "Sell a legal catch 10 trips in a row, no citations."),
	QUIZ_ACE("Know Your Fish", "Ace a dive shop quiz: 5 out of 5."),
	HIGH_ROLLER("High Roller", "Earn $1,000 from your catch (shifts don't count)."),
	ALL_FISH("Fish Collector", "Catch every kind of legal fish."),
	ALL_GEAR("Fully Geared", "Own every item in the dive shop."),
	ALL_TRIPS("Explorer", "Dive every site on the map."),
	ULTIMATE("Ultimate Spearo", "Unlock every other achievement.");

	private final String title;
	private final String description;

	Achievement4_1(String title, String description)
	{
		this.title = title;
		this.description = description;
	}

	public String getTitle()
	{
		return title;
	}

	public String getDescription()
	{
		return description;
	}
}
