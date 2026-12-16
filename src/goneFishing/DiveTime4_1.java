package goneFishing;

/** Day or night dive. */
public enum DiveTime4_1 {

	DAY("Day Dive", "icon_sun", "bg_day.png", 1.5,
			"Clear water. Fish are fast and spooky.",
			"No flashlight needed."),
	NIGHT("Night Dive", "icon_moon", "bg_night.png", 1.0,
			"Pitch black. Fish are slow and calm.",
			"Aim your flashlight with W A S D.");

	private final String displayName;
	private final String iconPrefix;
	private final String background;
	private final double fishSpeed;
	private final String[] lines;

	DiveTime4_1(String displayName, String iconPrefix, String background, double fishSpeed, String... lines)
	{
		this.displayName = displayName;
		this.iconPrefix = iconPrefix;
		this.background = background;
		this.fishSpeed = fishSpeed;
		this.lines = lines;
	}

	public String getDisplayName()
	{
		return displayName;
	}

	public String getIconPrefix()
	{
		return iconPrefix;
	}

	public String getBackground()
	{
		return background;
	}

	public double getFishSpeed()
	{
		return fishSpeed;
	}

	public String[] getLines()
	{
		return lines.clone();
	}
}
