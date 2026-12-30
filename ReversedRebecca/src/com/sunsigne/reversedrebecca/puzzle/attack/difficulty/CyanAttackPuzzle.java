package com.sunsigne.reversedrebecca.puzzle.attack.difficulty;

import com.sunsigne.reversedrebecca.characteristics.tools.ToolPlayer;
import com.sunsigne.reversedrebecca.object.puzzle.attack.AttackLivingObject;
import com.sunsigne.reversedrebecca.object.puzzle.attack.AttackPlayerObject;
import com.sunsigne.reversedrebecca.pattern.listener.GenericListener;
import com.sunsigne.reversedrebecca.pattern.listener.GenericListenerBoolean;
import com.sunsigne.reversedrebecca.puzzle.attack.AttackPuzzle;

public class CyanAttackPuzzle extends AttackPuzzle {

	public CyanAttackPuzzle(ToolPlayer toolPlayer, GenericListenerBoolean actionOnWinning,
			GenericListener actionOnLosing) {
		super(toolPlayer, actionOnWinning, actionOnLosing);
	}

	////////// PUZZLE ////////////

	@Override
	public AttackLivingObject getPlayer() {
		return new AttackPlayerObject(this, isCritical);
	}

	@Override
	public AttackLivingObject getFighter() {
		return new AttackLivingObject(this, "policegrade", isCritical);
	}

	@Override
	public void createPuzzle() {
		createPlayer();
		createFighter();
	}

}
