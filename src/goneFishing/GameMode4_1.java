package goneFishing;

/** What you're hunting on a trip: fish (spear), lobsters (hands) or photos (camera). */
public enum GameMode4_1 {

	SPEARFISHING("Spearfishing", "icon_polespear.png",
			"Spear legal fish. Know the size limits.",
			"Night dives have lobsters too (G grabs)."),
	LOBSTER("Lobster Night", "lobster_walk_0.png",
			"Night dive, hands only.",
			"Find, grab, measure. Limit 7."),
	PHOTO("Photo Dive", "gear_camera.png",
			"Camera only: it's a marine reserve.",
			"More animals + sharper focus = more money.");

	private final String displayName;
	private final String icon;
	private final String[] lines;

	GameMode4_1(String displayName, String icon, String... lines)
	{
		this.displayName = displayName;
		this.icon = icon;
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

	public String[] getLines()
	{
		return lines.clone();
	}
}
