package com.sunsigne.reversedrebecca.puzzle.attack.difficulty;

import com.sunsigne.reversedrebecca.characteristics.tools.ToolPlayer;
import com.sunsigne.reversedrebecca.object.puzzle.attack.ATTACK_CARD_TYPE;
import com.sunsigne.reversedrebecca.object.puzzle.attack.AttackCardObject;
import com.sunsigne.reversedrebecca.object.puzzle.attack.AttackLivingObject;
import com.sunsigne.reversedrebecca.pattern.listener.GenericListener;
import com.sunsigne.reversedrebecca.pattern.listener.GenericListenerBoolean;
import com.sunsigne.reversedrebecca.puzzle.Puzzle;
import com.sunsigne.reversedrebecca.puzzle.attack.AttackPuzzle;

public class EasiestAttackPuzzle extends AttackPuzzle {

	public EasiestAttackPuzzle(ToolPlayer toolPlayer, GenericListenerBoolean actionOnWinning,
			GenericListener actionOnLosing) {
		super(toolPlayer, actionOnWinning, actionOnLosing);
	}

	////////// PUZZLE ////////////

	private AttackLivingObject player;

	@Override
	public AttackLivingObject getPlayer() {
		if (player != null)
			return player;

		player = new AttackLivingObject(this, "rebecca", isCritical, ATTACK_CARD_TYPE.SHIELD);
		return getPlayer();
	}

	private AttackLivingObject fighter;

	@Override
	public AttackLivingObject getFighter() {
		if (fighter != null)
			return fighter;

		fighter = new AttackLivingObject(this, "policegrade", isCritical, ATTACK_CARD_TYPE.SHOVEL);
		return getFighter();
	}

	@Override
	public AttackCardObject getCard(Puzzle puzzle, boolean critical, int x, int y, ATTACK_CARD_TYPE type) {
		return new AttackCardObject(puzzle, critical, x, y, type);
	}

	@Override
	public int getCardAmount() {
		return 3;
	}

	@Override
	public void createPuzzle() {
		createPlayer();
		createFighter();
		createCards();
	}

}
