package com.sunsigne.reversedrebecca.object.piranha.living.bosses.blastx;

import com.sunsigne.reversedrebecca.object.piranha.living.LivingOption;
import com.sunsigne.reversedrebecca.object.piranha.living.LivingOption.LIVING_TYPE;
import com.sunsigne.reversedrebecca.object.piranha.living.bosses.BossObject;
import com.sunsigne.reversedrebecca.object.piranha.living.bosses.BossPattern;
import com.sunsigne.reversedrebecca.object.piranha.living.bosses.BossRestPattern;
import com.sunsigne.reversedrebecca.pattern.GameTimer;
import com.sunsigne.reversedrebecca.pattern.RandomGenerator;
import com.sunsigne.reversedrebecca.pattern.list.GameList;
import com.sunsigne.reversedrebecca.pattern.list.LISTTYPE;
import com.sunsigne.reversedrebecca.pattern.list.ListCloner;
import com.sunsigne.reversedrebecca.system.DifficultyOption;
import com.sunsigne.reversedrebecca.system.DifficultyOption.GAME_DIFFICULTY;

public class BlastXBoss extends BossObject {

	public BlastXBoss(int x, int y) {
		super("blast-x" + (LivingOption.getType() == LIVING_TYPE.FEMALE ? "_x" : ""), x, y);
	}

	////////// STATE ////////////

	@Override
	public int get_num_of_patterns_before_resting() {
		switch (DifficultyOption.getDifficulty()) {
		case EASY:
			return 1;
		case NORMAL:
			return 2;
		case HARD:
			return 3;
		default:
			return 2;
		}
	}

	@Override
	public boolean updateFacingPlayer() {
		return true;
	}

	////////// EVOLUTION ////////////

	@Override
	protected void start(BossPattern pattern, int delay) {
		super.start(pattern, delay);

		// game is set to easy
		if (DifficultyOption.getDifficulty() == GAME_DIFFICULTY.EASY)
			return;

		// boss is resting
		if (pattern instanceof BossRestPattern)
			return;

		// no handler found
		var handler = getHandler();
		if (handler == null)
			return;

		BossPattern secondPattern = null;

		// double pattern case
		if (getEvolution() > 1 || DifficultyOption.getDifficulty() == GAME_DIFFICULTY.HARD) {
			do {
				secondPattern = getRandomPattern();
			} while (secondPattern.getClass() == pattern.getClass());
			BossPattern finalSecondPattern = secondPattern;
			finalSecondPattern.setActionWhenFinished(null);
			new GameTimer(delay, () -> handler.addObject(finalSecondPattern));
		}

		BossPattern thirdPattern = null;

		// triple pattern case
		if (getEvolution() > 1 && DifficultyOption.getDifficulty() == GAME_DIFFICULTY.HARD) {
			do {
				thirdPattern = getRandomPattern();
			} while (thirdPattern.getClass() == pattern.getClass()
					|| thirdPattern.getClass() == secondPattern.getClass());
			BossPattern finalThirdPattern = thirdPattern;
			finalThirdPattern.setActionWhenFinished(null);
			new GameTimer(delay, () -> handler.addObject(finalThirdPattern));
		}
	}

	////////// PATTERN ////////////

	@Override
	public int get_recovery_time_betweem_two_single_patterns() {
		return 90;
	}

	@Override
	public BossRestPattern getRestPattern() {
		return new BlastXRestPattern(this);
	}

	private GameList<BossPattern> list;

	@Override
	public BossPattern getRandomPattern() {
		if (list == null)
			list = new GameList<BossPattern>(LISTTYPE.ARRAY);

		if (list.getList().isEmpty()) {
			list.addObject(new BlastXBombFromSkyPattern(this));
			list.addObject(new BlastXThrowingBombPattern(this));
			// list.addObject(new BlastXThrowingCurvedBombPattern(this));
			// list.addObject(new BlastXThrowingBigBangBombPattern(this));
			list.addObject(new BlastXThrowingBigBombPattern(this));
			list.addObject(new BlastXThrowingGhostBombPattern(this));
		}

		BossPattern pattern = new RandomGenerator().getElementFromList(list);
		list.removeObject(pattern);
		return pattern;
	}

	////////// TICK ////////////

	@Override
	public void interrupt() {
		var list = new ListCloner().deepCloneByClass(getHandler(), BossPattern.class);
		list.getList().forEach(tempPattern -> tempPattern.interrupt());
	}

}
