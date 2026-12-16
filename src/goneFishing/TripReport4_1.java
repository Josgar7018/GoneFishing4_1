package goneFishing;

import java.util.ArrayList;
import java.util.List;

/**
 * What a trip did to your bank account and your logbook: sales, fines,
 * confiscated gear, doctor bills, new fish, new achievements.
 * Built by SaveGame4_1.finishTrip() and shown by the ending screens.
 */
public final class TripReport4_1 {

	public enum Tone { GOOD, BAD, INFO }

	/** One line of the money ledger. */
	public static final class Line {
		private final String label;
		private final int amount;
		private final Tone tone;

		Line(String label, int amount, Tone tone)
		{
			this.label = label;
			this.amount = amount;
			this.tone = tone;
		}

		public String getLabel()
		{
			return label;
		}

		public int getAmount()
		{
			return amount;
		}

		public Tone getTone()
		{
			return tone;
		}
	}

	final List<Line> lines = new ArrayList<>();
	final List<Gear4_1> confiscated = new ArrayList<>();
	final List<Achievement4_1> unlocked = new ArrayList<>();
	final List<Species4_1> newSpecies = new ArrayList<>();
	int sales;
	int bonus;
	int fine;
	int doctor;
	int moneyBefore;
	int moneyAfter;
	int dayAfter;
	boolean sick;
	boolean warden;
	Gear4_1 lost;
	boolean newBest;
	boolean newBug;

	void add(String label, int amount, Tone tone)
	{
		lines.add(new Line(label, amount, tone));
	}

	public List<Line> getLines()
	{
		return lines;
	}

	public List<Gear4_1> getConfiscated()
	{
		return confiscated;
	}

	public List<Achievement4_1> getUnlocked()
	{
		return unlocked;
	}

	public List<Species4_1> getNewSpecies()
	{
		return newSpecies;
	}

	public int getSales()
	{
		return sales;
	}

	public int getFine()
	{
		return fine;
	}

	public int getBonus()
	{
		return bonus;
	}

	/** True if the warden found something illegal in your catch. */
	public boolean isWarden()
	{
		return warden;
	}

	/** Gear lost to a wave or a shark (null = none). */
	public Gear4_1 getLost()
	{
		return lost;
	}

	public int getDoctor()
	{
		return doctor;
	}

	public int getMoneyBefore()
	{
		return moneyBefore;
	}

	public int getMoneyAfter()
	{
		return moneyAfter;
	}

	public int getDayAfter()
	{
		return dayAfter;
	}

	public boolean isSick()
	{
		return sick;
	}

	public boolean isNewBest()
	{
		return newBest;
	}

	public boolean isNewBug()
	{
		return newBug;
	}

	public boolean isUltimate()
	{
		return unlocked.contains(Achievement4_1.ULTIMATE);
	}

	public static String money(int dollars)
	{
		return (dollars < 0 ? "-$" : "$") + String.format("%,d", Math.abs(dollars));
	}
}
