package com.sunsigne.reversedrebecca.object.puzzle.attack;

import com.sunsigne.reversedrebecca.puzzle.Puzzle;

public class AttackPlayerObject extends AttackLivingObject {

	public AttackPlayerObject(Puzzle puzzle, boolean critical) {
		super(puzzle, "rebecca", critical);
	}

}
