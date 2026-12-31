package com.sunsigne.reversedrebecca.object.puzzle.attack;

import com.sunsigne.reversedrebecca.object.characteristics.CollisionDetector;
import com.sunsigne.reversedrebecca.object.puzzle.PuzzleObject;
import com.sunsigne.reversedrebecca.physic.PhysicLaw;
import com.sunsigne.reversedrebecca.physic.PhysicLinker;
import com.sunsigne.reversedrebecca.puzzle.Puzzle;
import com.sunsigne.reversedrebecca.system.mainloop.RenderFree;
import com.sunsigne.reversedrebecca.system.mainloop.TickFree;

public class AttackCardScannerObject extends PuzzleObject implements TickFree, RenderFree, CollisionDetector {

	public AttackCardScannerObject(Puzzle puzzle, boolean critical, int x, int y, ATTACK_CARD_TYPE type) {
		super(puzzle, critical, x, y);
		this.type = type;
	}

	////////// CARD ////////////

	private ATTACK_CARD_TYPE type;

	public ATTACK_CARD_TYPE getType() {
		return type;
	}

	////////// PHYSICS ////////////

	@Override
	public PhysicLaw[] getPhysicLinker() {
		return PhysicLinker.PUZZLE_COLLISION;
	}

}
