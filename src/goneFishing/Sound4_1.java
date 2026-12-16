package goneFishing;

import java.io.BufferedInputStream;
import java.io.File;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;

/**
 * Sound effects and the looping ambient music.
 * Every effect gets 3 copies so the same sound can overlap itself.
 * If the computer has no sound device, the game just runs silently.
 * Press M anywhere to mute / unmute.
 */
public final class Sound4_1 {

	public static final String[] EFFECTS = {
		"shot", "thrust", "reload", "hit", "miss", "zap", "bubbles", "whistle", "grab",
		"keep", "catch", "release", "heartbeat", "surface", "click", "blackout", "tailflip",
		"cash", "shutter", "focus", "shark", "chomp", "seal", "horn", "achievement", "gasp", "engine", "buzzer"
	};

	private static final String MUSIC_FILE = "music_ambient.wav";
	private static final int VOICES = 3;
	private static final float EFFECT_GAIN_DB = -4f;
	private static final float MUSIC_GAIN_DB = -12f;

	private static final Map<String, Clip[]> CLIPS = new HashMap<>();
	private static final Map<String, Integer> NEXT = new HashMap<>();
	private static Clip music;
	private static volatile boolean enabled = true;
	private static boolean muted;

	private Sound4_1()
	{
	}

	/** Loads everything up front (called by the loading screen). */
	public static synchronized void preloadAll()
	{
		for (String e : EFFECTS)
		{
			clips(e);
		}
		musicClip();
	}

	public static synchronized void play(String name)
	{
		if (!enabled || muted)
		{
			return;
		}
		Clip[] pool = clips(name);
		if (pool == null)
		{
			return;
		}
		int i = NEXT.getOrDefault(name, 0);
		NEXT.put(name, (i + 1) % pool.length);
		Clip c = pool[i];
		c.stop();
		c.setFramePosition(0);
		c.start();
	}

	public static synchronized void startMusic()
	{
		if (!enabled || muted)
		{
			return;
		}
		Clip m = musicClip();
		if (m != null && !m.isRunning())
		{
			m.loop(Clip.LOOP_CONTINUOUSLY);
		}
	}

	public static synchronized void toggleMute()
	{
		muted = !muted;
		if (music != null)
		{
			if (muted)
			{
				music.stop();
			}
			else
			{
				music.loop(Clip.LOOP_CONTINUOUSLY);
			}
		}
	}

	public static synchronized boolean isMuted()
	{
		return muted;
	}

	/** Used by tests to run without any sound device. */
	public static void setEnabled(boolean on)
	{
		enabled = on;
	}

	private static Clip[] clips(String name)
	{
		if (CLIPS.containsKey(name))
		{
			return CLIPS.get(name);
		}
		Clip[] pool = new Clip[VOICES];
		for (int i = 0; i < VOICES; i++)
		{
			pool[i] = open("sfx_" + name + ".wav", EFFECT_GAIN_DB);
			if (pool[i] == null)
			{
				pool = null;
				break;
			}
		}
		CLIPS.put(name, pool);
		return pool;
	}

	private static Clip musicClip()
	{
		if (music == null && enabled)
		{
			music = open(MUSIC_FILE, MUSIC_GAIN_DB);
		}
		return music;
	}

	private static Clip open(String file, float gainDb)
	{
		if (!enabled)
		{
			return null;
		}
		try (AudioInputStream in = stream(file))
		{
			if (in == null)
			{
				System.err.println("Missing sound: " + file + "  (copy it into the src folder)");
				return null;
			}
			Clip clip = AudioSystem.getClip();
			clip.open(in);
			if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN))
			{
				FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
				gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), gainDb)));
			}
			return clip;
		}
		catch (Exception | LinkageError e)
		{
			System.err.println("Sound is off (" + e.getClass().getSimpleName() + "): " + e.getMessage());
			enabled = false;
			return null;
		}
	}

	private static AudioInputStream stream(String file) throws Exception
	{
		InputStream res = Sound4_1.class.getResourceAsStream("/" + file);
		if (res != null)
		{
			return AudioSystem.getAudioInputStream(new BufferedInputStream(res));
		}
		File f = new File("src" + File.separator + file);
		if (f.exists())
		{
			return AudioSystem.getAudioInputStream(f);
		}
		return null;
	}
}
