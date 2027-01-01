package com.sunsigne.reversedrebecca.world.mapcreator.mappable.puzzler;

import com.sunsigne.reversedrebecca.object.characteristics.Difficulty.LVL;
import com.sunsigne.reversedrebecca.object.characteristics.Facing.DIRECTION;
import com.sunsigne.reversedrebecca.object.puzzler.COLOR;
import com.sunsigne.reversedrebecca.object.puzzler.PuzzlerObject;
import com.sunsigne.reversedrebecca.object.puzzler.PuzzlerObject.DEV_LVL;
import com.sunsigne.reversedrebecca.object.puzzler.attacker.AttackerObject;
import com.sunsigne.reversedrebecca.world.mapcreator.MapCreator;
import com.sunsigne.reversedrebecca.world.mapcreator.mappable.Mappable;

public class MappableAttacker implements MappablePuzzler {

	private MappableAttacker() {
		new MapCreator().getList().addObject(this);
	}

	private static Mappable mappable = new MappableAttacker();

	@Override
	public Mappable getMappable() {
		return mappable;
	}

	////////// MAPPABLE ////////////

	@Override
	public PuzzlerObject getPuzzlerObject(DEV_LVL devDifficulty, LVL difficulty, COLOR color, DIRECTION facing,
			boolean horizontal, int x, int y) {
		if (devDifficulty != null)
			return new AttackerObject(devDifficulty, x, y);

		else
			return new AttackerObject(difficulty, x, y);
	}

	@Override
	public int[] rgbCode() {
		// blue = 0 to 10
		int[] rgb = { 11, 255, -1 };
		return rgb;
	}

}
