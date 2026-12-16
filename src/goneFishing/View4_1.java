package goneFishing;

import java.util.Random;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

/**
 * LAUNCH PAGE (run this one). Owns the window, the save file, and decides
 * which screen is showing.
 *
 * Flow:
 *   Loading -> Title -> San Diego Map
 *   Map -> Dive Shop (-> Quiz before licenses)  |  Logbook  |  Shifts (only when broke)
 *   Map -> Plan Trip -> Lesson -> Travel (truck / charter / ferry / Baja)
 *       -> Drop-in -> Dive -> Ending (sushi, photos, warden check at the dock, blackout)
 *       -> (Sick day) -> (Ultimate Spearo!) -> Map
 */
public class View4_1 {

	private final JFrame window;
	private final Controller4_1 controller = new Controller4_1();
	private final Random rng = new Random();
	private final SaveGame4_1 save;
	private GamePanel4_1 current;
	private Trip4_1 trip;
	private DiveSite4_1 selectedSite = DiveSite4_1.MISSION_BEACH;
	private String mapNotice;

	public static void main(String[] args)
	{
		SwingUtilities.invokeLater(() -> new View4_1(true).start());
	}

	/** @param withWindow false is only used for testing without a screen. */
	public View4_1(boolean withWindow)
	{
		this(withWindow, SaveGame4_1.load());
	}

	public View4_1(boolean withWindow, SaveGame4_1 save)
	{
		window = withWindow ? new JFrame("Gone Fishin' 4.1") : null;
		this.save = save;
	}

	public void start()
	{
		window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		window.setResizable(false);
		showScreen(new LoadingScreen4_1(this, LoadingScreen4_1.Mode.PRELOAD, "LOADING THE REEF", this::showTitle));
		window.pack();
		window.setLocationRelativeTo(null);
		window.setVisible(true);
		current.requestFocusInWindow();
	}

	/** Swaps the current screen for a new one and stops the old one's game loop. */
	public void showScreen(GamePanel4_1 next)
	{
		if (current != null)
		{
			current.stop();
		}
		current = next;
		if (window == null)
		{
			return;   // tests step screens by hand
		}
		window.setContentPane(next);
		window.revalidate();
		window.repaint();
		next.start();
		SwingUtilities.invokeLater(next::requestFocusInWindow);
	}

	// ------------------------------------------------------------ screen flow

	public void showTitle()
	{
		settleAbandonedTrip();
		Sound4_1.startMusic();
		showScreen(new DisplayAnimation4_1(this));
	}

	public void newGame()
	{
		save.reset();
		save.save();
		selectedSite = DiveSite4_1.MISSION_BEACH;
		mapNotice = "New career! $" + SaveGame4_1.START_MONEY + " and a pole spear. Get your fishing license at the Dive Shop.";
		showMap();
	}

	/** Closed the game mid-trip? The penalties you already earned still apply. */
	private void settleAbandonedTrip()
	{
		String bailed = save.settleAbandoned(rng);
		if (bailed != null)
		{
			mapNotice = bailed;
		}
	}

	public void showMap()
	{
		settleAbandonedTrip();
		if (save.buddyLoan())
		{
			mapNotice = "No weapon and no money? Your buddy lent you his old pole spear.";
		}
		showScreen(new MapScreen4_1(this));
	}

	public void showShop()
	{
		showScreen(new DiveShop4_1(this));
	}

	public void showQuiz(Gear4_1 item)
	{
		showScreen(new QuizScreen4_1(this, item));
	}

	/** Paid shift (only offered when you're broke): deckhand or warden ride-along. */
	public void showShift(Quiz4_1.Kind job)
	{
		showScreen(new QuizScreen4_1(this, job));
	}

	public void showLogbook()
	{
		showScreen(new LogbookScreen4_1(this));
	}

	public void planTrip(DiveSite4_1 site)
	{
		selectedSite = site;
		showScreen(new TripSetup4_1(this, site));
	}

	/** Pays for the trip and starts the lesson. */
	public void beginTrip(Trip4_1 planned)
	{
		if (!save.payTrip(planned.getSite()))
		{
			return;
		}
		trip = planned;
		showLesson();
	}

	public void showLesson()
	{
		showScreen(new DisplayLesson4_1(this));
	}

	public void startTravel()
	{
		showScreen(new TravelScreen4_1(this, trip));
	}

	public void startDive()
	{
		if (trip.getTime() == DiveTime4_1.DAY)
		{
			showScreen(new AnimateDayTime4_1(this));
		}
		else
		{
			showScreen(new AnimateNightTime4_1(this));
		}
	}

	public void showGame()
	{
		showScreen(new DisplayGame4_1(this, new Model4_1(trip, GamePanel4_1.WIDTH, GamePanel4_1.HEIGHT, rng)));
	}

	/** Settles the trip (money, fines, logbook) and shows the matching ending. */
	public void showEnding(Model4_1 model)
	{
		TripReport4_1 report = save.finishTrip(model, trip, rng);
		if (report.isWarden())
		{
			showScreen(new EndSceneGameWarden4_1(this, model, report));   // the warden checked your catch at the dock
			return;
		}
		switch (model.getOutcome())
		{
			case BLACKOUT:
				showScreen(new EndSceneBlackOut4_1(this, model, report));
				break;
			default:
				if (model.getMode() == GameMode4_1.PHOTO)
				{
					showScreen(new EndScenePhotos4_1(this, model, report));
				}
				else
				{
					showScreen(new EndSceneSushi4_1(this, model, report));
				}
				break;
		}
	}

	/** After an ending: sick day, then the Ultimate Spearo celebration, then the map. */
	public void afterEnding(TripReport4_1 report)
	{
		if (report != null && report.isSick())
		{
			showScreen(new SickScreen4_1(this, report));
		}
		else
		{
			afterSick(report);
		}
	}

	public void afterSick(TripReport4_1 report)
	{
		if (report != null && report.isUltimate())
		{
			showScreen(new UltimateScreen4_1(this));
		}
		else
		{
			showMap();
		}
	}

	public void showUltimate()
	{
		showScreen(new UltimateScreen4_1(this));
	}

	public void quit()
	{
		System.exit(0);
	}

	// ------------------------------------------------------------ shared state

	public Controller4_1 getController()
	{
		return controller;
	}

	public SaveGame4_1 getSave()
	{
		return save;
	}

	public Random getRng()
	{
		return rng;
	}

	public Trip4_1 getTrip()
	{
		return trip;
	}

	public void setTrip(Trip4_1 trip)
	{
		this.trip = trip;
	}

	public DiveSite4_1 getSelectedSite()
	{
		return selectedSite;
	}

	public void setSelectedSite(DiveSite4_1 site)
	{
		selectedSite = site;
	}

	/** A one-time message for the map (shown once, then cleared). */
	public String takeMapNotice()
	{
		String n = mapNotice;
		mapNotice = null;
		return n;
	}

	public void setMapNotice(String notice)
	{
		mapNotice = notice;
	}

	public GamePanel4_1 getCurrent()
	{
		return current;
	}
}
