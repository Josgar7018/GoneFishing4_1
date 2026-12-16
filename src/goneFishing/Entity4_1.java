package goneFishing;

import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

/**
 * Base class for everything that moves in the game.
 * x and y are the CENTER of the entity, and every entity has its own position.
 */
public abstract class Entity4_1 {

	protected double x;
	protected double y;
	protected double width;
	protected double height;
	protected double speed;

	protected Entity4_1(double x, double y, double width, double height, double speed)
	{
		this.x = x;
		this.y = y;
		this.width = width;
		this.height = height;
		this.speed = speed;
	}

	public abstract void update();

	public abstract void draw(Graphics2D g);

	public Rectangle2D getBounds()
	{
		return new Rectangle2D.Double(x - width / 2, y - height / 2, width, height);
	}

	public double getX()
	{
		return x;
	}

	public void setX(double x)
	{
		this.x = x;
	}

	public double getY()
	{
		return y;
	}

	public void setY(double y)
	{
		this.y = y;
	}

	public double getWidth()
	{
		return width;
	}

	public double getHeight()
	{
		return height;
	}

	public double getSpeed()
	{
		return speed;
	}

	public void setSpeed(double speed)
	{
		this.speed = speed;
	}

	protected static double clamp(double v, double min, double max)
	{
		return Math.max(min, Math.min(max, v));
	}
}
