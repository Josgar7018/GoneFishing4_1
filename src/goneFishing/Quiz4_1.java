package goneFishing;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * The dive shop quizzes. Before the shop worker sells you a license he asks
 * "Do you even know what you're hunting?" and slaps a fish on the measuring
 * board: keep it, too short, or protected? You have a few seconds per card.
 * Get 4 of 5 right to buy.
 */
public final class Quiz4_1 {

	public enum Kind {
		FISH("FISHING LICENSE QUIZ", "Do you even know what you're hunting?"),
		LOBSTER("LOBSTER CARD QUIZ", "Bugs have rules too, bro. Show me."),
		MEXICO("MEXICO LICENSE QUIZ", "Different country, different rules."),
		SAFETY("FREEDIVING COURSE EXAM", "Last thing before your certificate."),
		CAPTAIN("DECKHAND SHIFT", "My divers are coming up. Tell 'em what they can keep."),
		WARDEN("WARDEN RIDE-ALONG", "Let's check some coolers at the dock. Be fair, be sharp.");

		private final String title;
		private final String greeting;

		Kind(String title, String greeting)
		{
			this.title = title;
			this.greeting = greeting;
		}

		public String getTitle()
		{
			return title;
		}

		public String getGreeting()
		{
			return greeting;
		}

		/** Paid shifts (only when you're broke) instead of a license quiz. */
		public boolean isShift()
		{
			return this == CAPTAIN || this == WARDEN;
		}

		/** How many cards: 5 for a shop quiz, 8 for a shift. */
		public int length()
		{
			return isShift() ? SHIFT_LENGTH : LENGTH;
		}
	}

	public enum Type { BOARD, GAUGE, CHOICE }

	public static final int LENGTH = 5;
	public static final int SHIFT_LENGTH = 8;
	public static final int SHIFT_PAY_PER_CARD = 5;
	public static final int PASS = 4;
	public static final int BOARD_SECONDS = 6;
	public static final int CHOICE_SECONDS = 10;
	public static final String[] BOARD_OPTIONS = { "KEEP", "TOO SHORT", "PROTECTED" };
	public static final String[] GAUGE_OPTIONS = { "KEEP", "TOO SHORT" };

	/** One quiz card. */
	public static final class Question {
		private final Type type;
		private final Species4_1 species;
		private final double size;
		private final String prompt;
		private final String[] options;
		private final int answer;
		private final String explain;

		Question(Type type, Species4_1 species, double size, String prompt, String[] options, int answer, String explain)
		{
			this.type = type;
			this.species = species;
			this.size = size;
			this.prompt = prompt;
			this.options = options;
			this.answer = answer;
			this.explain = explain;
		}

		public Type getType()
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

		public String getPrompt()
		{
			return prompt;
		}

		public String[] getOptions()
		{
			return options.clone();
		}

		public int getAnswer()
		{
			return answer;
		}

		public String getExplain()
		{
			return explain;
		}

		public int seconds()
		{
			return type == Type.CHOICE ? CHOICE_SECONDS : BOARD_SECONDS;
		}
	}

	private Quiz4_1()
	{
	}

	/** Five shuffled questions for one quiz. */
	public static List<Question> make(Kind kind, Random rng)
	{
		List<Question> q = new ArrayList<>();
		switch (kind)
		{
			case FISH:
				List<Species4_1> sized = new ArrayList<>();
				for (Species4_1 s : Species4_1.values())
				{
					if (s.getMinSize() > 0)
					{
						sized.add(s);
					}
				}
				Collections.shuffle(sized, rng);
				for (int i = 0; i < 3; i++)
				{
					q.add(board(sized.get(i % sized.size()), rng, i % 2 == 0));
				}
				q.add(board(rng.nextBoolean() ? Species4_1.SCORPIONFISH : Species4_1.MORAY_EEL, rng, true));
				Species4_1[] protectedFish = { Species4_1.GARIBALDI, Species4_1.GIANT_SEA_BASS, Species4_1.YELLOWEYE_ROCKFISH };
				q.add(board(protectedFish[rng.nextInt(protectedFish.length)], rng, true));
				break;
			case LOBSTER:
				for (int i = 0; i < 3; i++)
				{
					q.add(gauge(rng, i == 1));
				}
				q.addAll(pick(LOBSTER_RULES, 2, rng));
				break;
			case MEXICO:
				q.addAll(pick(MEXICO_RULES, LENGTH, rng));
				break;
			case CAPTAIN:
			case WARDEN:
				List<Species4_1> fish = new ArrayList<>();
				for (Species4_1 s : Species4_1.values())
				{
					if (s.getMinSize() > 0)
					{
						fish.add(s);
					}
				}
				Collections.shuffle(fish, rng);
				int boards = kind == Kind.CAPTAIN ? 6 : 5;
				for (int i = 0; i < boards; i++)
				{
					q.add(board(fish.get(i % fish.size()), rng, i % 2 == 0));
				}
				Species4_1[] extra = { Species4_1.GARIBALDI, Species4_1.GIANT_SEA_BASS, Species4_1.YELLOWEYE_ROCKFISH,
					Species4_1.SCORPIONFISH, Species4_1.MORAY_EEL };
				q.add(board(extra[rng.nextInt(3)], rng, true));
				if (kind == Kind.CAPTAIN)
				{
					q.add(board(extra[3 + rng.nextInt(2)], rng, true));
				}
				else
				{
					q.add(gauge(rng, false));
					q.add(gauge(rng, true));
				}
				break;
			default:
				q.addAll(pick(SAFETY_RULES, LENGTH, rng));
				break;
		}
		Collections.shuffle(q, rng);
		return q;
	}

	/** A fish on the measuring board. legalHint=true makes it slightly more likely to be legal. */
	static Question board(Species4_1 s, Random rng, boolean legalHint)
	{
		String[] opts = BOARD_OPTIONS.clone();
		if (s.isProtected())
		{
			double size = s.randomSize(rng);
			return new Question(Type.BOARD, s, size, "Keep it, too short, or protected?", opts, 2,
					s.getDisplayName() + " is protected. Never take one, any size.");
		}
		if (s.getMinSize() <= 0)
		{
			double size = s.randomSize(rng);
			return new Question(Type.BOARD, s, size, "Keep it, too short, or protected?", opts, 0,
					s.getDisplayName() + " has no size limit. Keep it.");
		}
		double offset = 0.5 + rng.nextInt(6) * 0.5;               // 0.5 to 3 inches from the limit
		boolean legal = rng.nextDouble() < (legalHint ? 0.6 : 0.4);
		double size = s.getMinSize() + (legal ? offset : -offset);
		String limit = Species4_1.inches(s.getMinSize());
		String explain = legal
				? s.getShortName() + " must be " + limit + " This one is " + Species4_1.inches(size) + " Keep!"
				: s.getShortName() + " must be " + limit + " This one is only " + Species4_1.inches(size);
		return new Question(Type.BOARD, s, size, "Keep it, too short, or protected?", opts, legal ? 0 : 1, explain);
	}

	static Question gauge(Random rng, boolean close)
	{
		double offset = close ? 0.0625 + rng.nextInt(2) * 0.0625 : 0.125 + rng.nextInt(4) * 0.125;
		boolean legal = rng.nextBoolean();
		double size = LobsterEntity4_1.LEGAL_SIZE + (legal ? offset : -offset);
		String explain = String.format("Carapace %.2f in. The minimum is 3.25 in. %s", size, legal ? "Keep!" : "Let it go.");
		return new Question(Type.GAUGE, null, size, "Measure the carapace. Keep it?", GAUGE_OPTIONS.clone(), legal ? 0 : 1, explain);
	}

	private static Question choice(String prompt, int answer, String explain, String... options)
	{
		return new Question(Type.CHOICE, null, 0, prompt, options, answer, explain);
	}

	private static List<Question> pick(Question[] pool, int n, Random rng)
	{
		List<Question> all = new ArrayList<>();
		Collections.addAll(all, pool);
		Collections.shuffle(all, rng);
		return new ArrayList<>(all.subList(0, Math.min(n, all.size())));
	}

	private static final Question[] LOBSTER_RULES = {
		choice("How can a diver take a spiny lobster in California?", 1,
				"Divers may only use their hands. No spears, no hooks.",
				"With a spear", "By hand only", "With a hook"),
		choice("What's the daily bag limit for spiny lobster?", 1,
				"Seven lobsters per person, per day.",
				"5", "7", "10"),
		choice("Where do you measure a lobster's carapace?", 0,
				"From the back of the eye socket to the back edge of the body shell.",
				"Eye socket to back of body shell", "Tip of tail to antennae", "Across the tail fan"),
		choice("What do you have to carry while lobster diving?", 2,
				"A measuring gauge AND your Spiny Lobster Report Card.",
				"Just a flashlight", "A spear", "A gauge and your report card"),
		choice("You grab a short lobster. What do you do?", 0,
				"Measure it in the water and let undersized ones go right away.",
				"Release it right there in the water", "Bring it up to measure", "Keep it if it's close"),
	};

	private static final Question[] MEXICO_RULES = {
		choice("Can you spearfish on scuba in Mexico?", 1,
				"Spearfishing is only allowed while freediving (holding your breath).",
				"Yes", "No, freediving only", "Only at night"),
		choice("Spearfishing limit in Mexico?", 0,
				"Five fish per day for underwater fishing.",
				"5 fish per day", "10 fish per day", "No limit"),
		choice("Does a Mexican fishing license let you take lobster?", 1,
				"The license covers finfish only. No lobsters, crabs or shellfish.",
				"Yes", "No, fish only", "Only small ones"),
		choice("Which spearguns are allowed in Mexico?", 0,
				"Rubber band or spring powered guns only.",
				"Rubber band or spring guns", "Gas (CO2) guns", "Any kind"),
		choice("Which of these is never allowed to take in Mexico?", 2,
				"Sea turtles, marine mammals and totoaba are off limits.",
				"Yellowtail", "Sheephead", "Sea turtles"),
		choice("Who needs a license to spearfish in Mexican waters?", 0,
				"Every diver who fishes needs their own license.",
				"Every diver who fishes", "Only the boat captain", "Nobody"),
	};

	private static final Question[] SAFETY_RULES = {
		choice("The golden rule of freediving?", 0,
				"Never dive alone. One up, one down: your buddy watches every dive.",
				"One up, one down", "Hyperventilate first", "Always go deeper"),
		choice("Should you hyperventilate before a dive?", 1,
				"No. It hides the urge to breathe and can make you black out.",
				"Yes, for more air", "No, it can cause blackout", "Only on deep dives"),
		choice("How long should you rest on the surface?", 2,
				"Rest at least twice as long as your last dive.",
				"5 seconds", "Not at all", "About twice your dive time"),
		choice("Where does shallow water blackout usually happen?", 0,
				"Near the surface, on the way up, when the pressure drops.",
				"Near the surface on the way up", "At the bottom", "Back on the boat"),
		choice("Your buddy blacks out. First thing?", 1,
				"Get their face out of the water, take off their mask, and talk to them.",
				"Grab their speargun", "Get their face out of the water", "Swim for help alone"),
		choice("You feel your diaphragm twitching. You should...", 2,
				"Contractions mean it's time to head up. Don't push it.",
				"Stay down longer", "Shoot one more fish", "Start heading up"),
	};
}
