package goneFishing;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import javax.imageio.ImageIO;

/**
 * Loads every image once and keeps it in memory.
 * Images live in the src folder, next to the goneFishing package folder.
 */
public final class Assets4_1 {

	private static final Map<String, BufferedImage> CACHE = new ConcurrentHashMap<>();
	private static final Map<String, BufferedImage> FLIPPED = new ConcurrentHashMap<>();

	private Assets4_1()
	{
	}

	/** Returns an image by file name, e.g. "bg_day.png". */
	public static BufferedImage get(String name)
	{
		return CACHE.computeIfAbsent(name, Assets4_1::load);
	}

	/** Returns one frame of an animation, e.g. frame("kelp", 2) -> kelp_2.png. */
	public static BufferedImage frame(String prefix, int index)
	{
		return get(prefix + "_" + index + ".png");
	}

	/** Mirror image (used for fish swimming left). */
	public static BufferedImage flipped(String name)
	{
		return FLIPPED.computeIfAbsent(name, n -> {
			BufferedImage src = get(n);
			BufferedImage out = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
			Graphics2D g = out.createGraphics();
			g.drawImage(src, src.getWidth(), 0, -src.getWidth(), src.getHeight(), null);
			g.dispose();
			return out;
		});
	}

	private static BufferedImage load(String name)
	{
		// 1) from the classpath (Eclipse copies src/*.png into bin/)
		try (InputStream in = Assets4_1.class.getResourceAsStream("/" + name))
		{
			if (in != null)
			{
				BufferedImage img = ImageIO.read(in);
				if (img != null)
				{
					return toArgb(img);
				}
			}
		}
		catch (IOException e)
		{
			// fall through and try the file system
		}
		// 2) straight from the src folder (working directory = project folder)
		File file = new File("src" + File.separator + name);
		try
		{
			if (file.exists())
			{
				BufferedImage img = ImageIO.read(file);
				if (img != null)
				{
					return toArgb(img);
				}
			}
		}
		catch (IOException e)
		{
			// fall through to the placeholder
		}
		System.err.println("Missing image: " + name + "  (copy it into the src folder)");
		return placeholder();
	}

	private static BufferedImage toArgb(BufferedImage img)
	{
		if (img.getType() == BufferedImage.TYPE_INT_ARGB)
		{
			return img;
		}
		BufferedImage out = new BufferedImage(img.getWidth(), img.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = out.createGraphics();
		g.drawImage(img, 0, 0, null);
		g.dispose();
		return out;
	}

	private static BufferedImage placeholder()
	{
		BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = img.createGraphics();
		for (int y = 0; y < 32; y += 8)
		{
			for (int x = 0; x < 32; x += 8)
			{
				g.setColor(((x + y) / 8) % 2 == 0 ? Color.MAGENTA : Color.BLACK);
				g.fillRect(x, y, 8, 8);
			}
		}
		g.dispose();
		return img;
	}

	/** Every image the game uses, so the loading screen can load them all up front. */
	public static List<String> allImageNames()
	{
		List<String> names = new ArrayList<>();
		for (Species4_1 s : Species4_1.values())
		{
			for (int i = 0; i < Species4_1.FRAMES; i++)
			{
				names.add(s.frameName(i));
			}
		}
		addFrames(names, "diver_swim", 8);
		addFrames(names, "diver_limp", 4);
		names.add("pov_speargun_loaded.png");
		names.add("pov_speargun_empty.png");
		addFrames(names, "pov_speargun_fire", 3);
		addFrames(names, "pov_speargun_reload", 4);
		names.add("pov_polespear_ready.png");
		addFrames(names, "pov_polespear_thrust", 3);
		addFrames(names, "pov_polespear_recock", 3);
		names.add("spear_fly.png");
		names.add("icon_speargun.png");
		names.add("icon_polespear.png");
		addFrames(names, "icon_sun", 2);
		addFrames(names, "icon_moon", 2);
		names.add("crosshair.png");
		addFrames(names, "bubble", 4);
		addFrames(names, "bubble_pop", 3);
		addFrames(names, "impact", 4);
		addFrames(names, "shock", 3);
		names.add("bg_day.png");
		names.add("bg_night.png");
		names.add("bg_table.png");
		names.add("bg_dock.png");
		addFrames(names, "kelp", 4);
		addFrames(names, "title_logo", 4);
		names.add("sushi_board.png");
		addFrames(names, "nigiri", 4);
		names.add("chopsticks.png");
		names.add("ramen_cup.png");
		addFrames(names, "warden", 4);
		names.add("citation.png");
		addFrames(names, "lobster_walk", 4);
		addFrames(names, "lobster_peek", 4);
		addFrames(names, "lobster_antennae", 4);
		names.add("lobster_cooked.png");
		names.add("reef_crack.png");
		addFrames(names, "pov_hand", 3);
		addFrames(names, "lobster_flip", 3);
		// 4.0
		names.add("map_sd.png");
		addFrames(names, "shark_front", 4);
		addFrames(names, "shark_bite", 2);
		addFrames(names, "shark_side", 6);
		for (String hull : new String[] { "skiff", "charter", "ferry", "panga" })
		{
			names.add("hull_" + hull + ".png");
		}
		names.add("rocks_jetty.png");
		names.add("rocks_jetty_b.png");
		names.add("sand_floor.png");
		addFrames(names, "trash_bag", 4);
		names.add("trash_bottle.png");
		names.add("trash_can.png");
		addFrames(names, "travel_truck", 4);
		names.add("travel_ferry.png");
		names.add("travel_charter.png");
		names.add("travel_panga.png");
		names.add("palm.png");
		names.add("island.png");
		names.add("lighthouse.png");
		addFrames(names, "dolphin", 3);
		addFrames(names, "gull", 2);
		names.add("bg_shop.png");
		addFrames(names, "clerk", 4);
		for (Gear4_1 g : Gear4_1.values())
		{
			names.add(g.getIcon());
		}
		names.add("icon_lock.png");
		names.add("icon_trophy.png");
		names.add("icon_trophy_gray.png");
		addFrames(names, "icon_rain", 2);
		names.add("pin_ready.png");
		names.add("pin_locked.png");
		names.add("pin_selected.png");
		names.add("pov_camera.png");
		addFrames(names, "sick_bed", 2);
		// 4.1
		addFrames(names, "buddy", 3);
		addFrames(names, "captain", 3);
		return names;
	}

	private static void addFrames(List<String> names, String prefix, int count)
	{
		for (int i = 0; i < count; i++)
		{
			names.add(prefix + "_" + i + ".png");
		}
	}
}
