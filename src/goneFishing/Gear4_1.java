package goneFishing;

/**
 * Everything the dive shop sells. Every item changes the game:
 *  - weapons decide which fish you can reach and which trips you can take,
 *  - the dive light is the only way to see at night,
 *  - no lobster bag = you can only carry one lobster, then the dive is over,
 *  - fins and the freediving course make your breath hold longer,
 *  - licenses unlock trips, and the shop worker quizzes you before selling one.
 */
public enum Gear4_1 {

	POLE_SPEAR("Pole Spear", "icon_polespear.png", 40, null,
			"Your starter. Short range:", "close fish only. No reloading."),
	SPEARGUN("Speargun", "icon_speargun.png", 180, null,
			"Long range: near and far fish.", "Boat charters require one."),
	FLASHLIGHT("Dive Light", "gear_flashlight.png", 60, null,
			"Night dives are pitch black", "without it. Aim it with W A S D."),
	LOBSTER_GAUGE("Lobster Gauge", "gear_gauge.png", 10, null,
			"Measures the carapace. The law", "says lobster divers must carry one."),
	LOBSTER_BAG("Lobster Bag", "gear_bag.png", 25, null,
			"Holds your bugs. No bag = you", "carry one in your hand and go home."),
	FLOAT("Float + Dive Flag", "gear_float.png", 45, null,
			"Catch rides on the float: half the sharks.", "Float line: waves and sharks can't take your gun."),
	FINS("Freedive Fins", "gear_fins.png", 90, null,
			"Long blades, less work per kick.", "+3 seconds of breath hold."),
	CAMERA("Underwater Camera", "gear_camera.png", 150, null,
			"For La Jolla Cove, a marine", "reserve. Sell your best shots."),
	COURSE("Freediving Course", "gear_course.png", 120, Quiz4_1.Kind.SAFETY,
			"Breathe-ups and blackout safety.", "+2 seconds of breath hold."),
	FISHING_LICENSE("CA Fishing License", "gear_license.png", 50, Quiz4_1.Kind.FISH,
			"Required to take any fish", "or lobster in California."),
	LOBSTER_CARD("Lobster Report Card", "gear_report_card.png", 30, Quiz4_1.Kind.LOBSTER,
			"Required to take spiny lobster.", "Unlocks Lobster Night."),
	MEXICO_LICENSE("Mexico Fishing License", "gear_mexico.png", 40, Quiz4_1.Kind.MEXICO,
			"Required to spearfish in Baja.", "Covers fish only, no lobsters.");

	private final String displayName;
	private final String icon;
	private final int price;
	private final Quiz4_1.Kind quiz;
	private final String[] lines;

	Gear4_1(String displayName, String icon, int price, Quiz4_1.Kind quiz, String... lines)
	{
		this.displayName = displayName;
		this.icon = icon;
		this.price = price;
		this.quiz = quiz;
		this.lines = lines;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	public String getIcon()
	{
		return icon;
	}

	public int getPrice()
	{
		return price;
	}

	/** The quiz the shop worker gives you before selling this (null = no quiz). */
	public Quiz4_1.Kind getQuiz()
	{
		return quiz;
	}

	public String[] getLines()
	{
		return lines.clone();
	}

	public boolean isWeapon()
	{
		return this == POLE_SPEAR || this == SPEARGUN;
	}

	/** Gear the warden can take. Licenses and courses can't be confiscated in this game. */
	public boolean canBeConfiscated()
	{
		return quiz == null && this != FINS && this != FLOAT;
	}
}
