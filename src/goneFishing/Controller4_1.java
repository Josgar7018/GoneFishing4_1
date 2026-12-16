package goneFishing;

import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.util.HashSet;
import java.util.Set;

/**
 * Keyboard input. Tracks which keys are held down (for smooth movement)
 * and which keys were just pressed (for one-shot actions like shooting).
 *
 * Arrows = aim, W A S D = flashlight, SPACE = shoot, R = reload,
 * E = surface, P = pause, ENTER = continue, ESC = back.
 */
public class Controller4_1 implements KeyListener {

	private final Set<Integer> held = new HashSet<>();
	private final Set<Integer> pressed = new HashSet<>();

	@Override
	public void keyTyped(KeyEvent e)
	{
	}

	@Override
	public void keyPressed(KeyEvent e)
	{
		press(e.getKeyCode());
	}

	@Override
	public void keyReleased(KeyEvent e)
	{
		release(e.getKeyCode());
	}

	/** Holding a key down repeats keyPressed; only the first one counts as a "press". */
	public void press(int code)
	{
		if (held.add(code))
		{
			pressed.add(code);
		}
	}

	public void release(int code)
	{
		held.remove(code);
	}

	public boolean isDown(int code)
	{
		return held.contains(code);
	}

	/** True once per key press, then false until the key is pressed again. */
	public boolean consume(int code)
	{
		return pressed.remove(code);
	}

	/** -1, 0 or +1 depending on which of two keys is held. */
	public int axis(int negativeKey, int positiveKey)
	{
		int value = 0;
		if (isDown(negativeKey))
		{
			value--;
		}
		if (isDown(positiveKey))
		{
			value++;
		}
		return value;
	}

	public void reset()
	{
		held.clear();
		pressed.clear();
	}
}
