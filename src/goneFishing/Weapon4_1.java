package goneFishing;

/** What the diver holds: a pole spear or speargun (spearfishing), bare hands (lobsters) or a camera (La Jolla). */
public enum Weapon4_1 {

	POLE_SPEAR("Pole Spear", "icon_polespear.png", 0.95, 2, 5,
			"No reloading: thrust again fast.",
			"Short range: close (big) fish only."),
	SPEARGUN("Speargun", "icon_speargun.png", 0.0, 5, 2,
			"Long range: hits near and far fish.",
			"Press R to reload after every shot."),
	HANDS("Hands", "lobster_walk_0.png", 0.0, 1, 5,
			"Grab lobsters by hand.",
			"Measure, then keep or release."),
	CAMERA("Camera", "gear_camera.png", 0.0, 4, 3,
			"Hold SPACE to focus, let go to shoot.",
			"Let go in the green zone = sharp photo.");

	private final String displayName;
	private final String icon;
	private final double minDepth;   // fish must be at least this close (depth scale) to be hit
	private final int range;         // 1-5, shown as a stat bar
	private final int speed;         // 1-5, shown as a stat bar
	private final String[] lines;

	Weapon4_1(String displayName, String icon, double minDepth, int range, int speed, String... lines)
	{
		this.displayName = displayName;
		this.icon = icon;
		this.minDepth = minDepth;
		this.range = range;
		this.speed = speed;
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

	public double getMinDepth()
	{
		return minDepth;
	}

	public int getRange()
	{
		return range;
	}

	public int getSpeed()
	{
		return speed;
	}

	public String[] getLines()
	{
		return lines.clone();
	}
}
