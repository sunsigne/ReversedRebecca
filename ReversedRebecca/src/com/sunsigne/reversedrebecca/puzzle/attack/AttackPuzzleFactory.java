package com.sunsigne.reversedrebecca.puzzle.attack;

import com.sunsigne.reversedrebecca.characteristics.tools.ToolPlayer;
import com.sunsigne.reversedrebecca.object.characteristics.Difficulty.LVL;
import com.sunsigne.reversedrebecca.object.puzzler.PuzzlerObject.DEV_LVL;
import com.sunsigne.reversedrebecca.pattern.listener.GenericListener;
import com.sunsigne.reversedrebecca.pattern.listener.GenericListenerBoolean;
import com.sunsigne.reversedrebecca.puzzle.Puzzle;
import com.sunsigne.reversedrebecca.puzzle.PuzzleFactory;
import com.sunsigne.reversedrebecca.puzzle.attack.difficulty.CyanAttackPuzzle;

public class AttackPuzzleFactory implements PuzzleFactory {

	////////// PUZZLE ////////////

	@Override
	public Puzzle createPuzzle(DEV_LVL devDifficulty, LVL difficulty, ToolPlayer toolPlayer,
			GenericListenerBoolean actionOnWinning, GenericListener actionOnLosing) {

		switch (difficulty) {
		case PURPLE:
			autoWin(actionOnWinning);
		default:
			return new CyanAttackPuzzle(toolPlayer, actionOnWinning, actionOnLosing);
		}
	}

	////////// SOUND ////////////

	@Override
	public String getOpeningSound() {
		return "sword";
	}

	@Override
	public String getVictorySound() {
		return "metal_bonk";
	}

}
