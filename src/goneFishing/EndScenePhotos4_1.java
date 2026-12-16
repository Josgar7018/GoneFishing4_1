package goneFishing;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * After a La Jolla photo dive: your best shots land on the table as
 * polaroids, with what each one sold for.
 */
public class EndScenePhotos4_1 extends EndScene4_1 {

	private static final long serialVersionUID = 1L;

	private static final int SHOW = 5;

	private final List<Model4_1.Photo> best = new ArrayList<>();

	public EndScenePhotos4_1(View4_1 view, Model4_1 model, TripReport4_1 report)
	{
		super(view, model, report);
		best.addAll(model.getPhotos());
		best.sort((a, b) -> b.getValue() - a.getValue());
		while (best.size() > SHOW)
		{
			best.remove(best.size() - 1);
		}
	}

	@Override
	protected String startSound()
	{
		return "shutter";
	}

	@Override
	protected void drawScene(Graphics2D g)
	{
		drawCover(g, Assets4_1.get("bg_table.png"));
		dim(g, 40);
		int n = best.size();
		if (n == 0)
		{
			drawFit(g, Assets4_1.get("gear_camera.png"), centerX(), centerY() + 20, 200, 200);
			return;
		}
		double step = 250;
		double startX = centerX() - (n - 1) * step / 2;
		for (int i = 0; i < n; i++)
		{
			int appear = 20 + i * 14;
			if (tick < appear)
			{
				continue;
			}
			double t = Math.min(1.0, (tick - appear) / 16.0);
			double drop = 1 - (1 - t) * (1 - t);
			double cx = startX + i * step;
			double cy = centerY() - 10 - 240 * (1 - drop);
			drawPolaroid(g, best.get(i), cx, cy, (i % 2 == 0 ? -0.05 : 0.04));
		}
	}

	private void drawPolaroid(Graphics2D g, Model4_1.Photo p, double cx, double cy, double angle)
	{
		int w = 228;
		int h = 214;
		AffineTransform old = g.getTransform();
		g.translate(cx, cy);
		g.rotate(angle);
		g.setColor(new Color(0, 0, 0, 90));
		g.fillRect(-w / 2 + 6, -h / 2 + 8, w, h);
		g.setColor(new Color(250, 248, 240));
		g.fillRect(-w / 2, -h / 2, w, h);
		BufferedImage thumb = p.getThumbnail();
		int tw = w - 20;
		int th = 136;
		if (thumb != null)
		{
			g.drawImage(thumb, -w / 2 + 10, -h / 2 + 10, tw, th, null);
		}
		else
		{
			g.setColor(new Color(40, 110, 160));
			g.fillRect(-w / 2 + 10, -h / 2 + 10, tw, th);
			if (!p.getSubjects().isEmpty())
			{
				drawFit(g, p.getSubjects().get(0).image(0, true), 0, -h / 2.0 + 10 + th / 2.0, tw - 20, th - 20);
			}
		}
		Color q = p.getQuality() == Model4_1.Photo.Quality.SHARP ? new Color(30, 140, 60)
				: p.getQuality() == Model4_1.Photo.Quality.SOFT ? new Color(170, 120, 20) : new Color(180, 50, 40);
		drawTextLeft(g, "$" + p.getValue(), -w / 2.0 + 12, h / 2.0 - 40, 22, new Color(40, 40, 60));
		drawTextRight(g, p.getQuality().name(), w / 2.0 - 12, h / 2.0 - 40, 16, q);
		drawText(g, subjects(p), 0, h / 2.0 - 14, 13, new Color(70, 70, 90));
		g.setTransform(old);
	}

	private static String subjects(Model4_1.Photo p)
	{
		if (p.getSubjects().isEmpty())
		{
			return "just water";
		}
		Map<String, Integer> counts = new LinkedHashMap<>();
		for (Species4_1 s : p.getSubjects())
		{
			counts.merge(s.getShortName(), 1, Integer::sum);
		}
		StringBuilder sb = new StringBuilder();
		for (Map.Entry<String, Integer> e : counts.entrySet())
		{
			if (sb.length() > 0)
			{
				sb.append(", ");
			}
			sb.append(e.getKey());
			if (e.getValue() > 1)
			{
				sb.append(" x").append(e.getValue());
			}
		}
		String text = sb.toString();
		return text.length() > 26 ? text.substring(0, 25) + "..." : text;
	}

	@Override
	protected String title()
	{
		return model.getPhotoValue() > 0 ? "PHOTO SALE!" : "NO KEEPERS";
	}

	@Override
	protected Color titleColor()
	{
		return new Color(255, 222, 110);
	}

	@Override
	protected String[] lines()
	{
		int n = model.getPhotos().size();
		if (model.getPhotoValue() <= 0)
		{
			return new String[] { n == 0 ? "You didn't take a single photo." : "Nothing sharp enough to sell.",
				"Frame an animal, hold SPACE, let go in the green." };
		}
		return new String[] {
			"You sold " + n + (n == 1 ? " photo" : " photos") + " to the La Jolla surf shop for $" + model.getPhotoValue() + ".",
			"Reserves are where the big fish live. Look, don't take."
		};
	}
}
