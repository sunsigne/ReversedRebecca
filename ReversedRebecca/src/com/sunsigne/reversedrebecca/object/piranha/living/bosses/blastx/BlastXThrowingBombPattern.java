package com.sunsigne.reversedrebecca.object.piranha.living.bosses.blastx;

import com.sunsigne.reversedrebecca.object.hostile.RollingBomb;
import com.sunsigne.reversedrebecca.object.loot.HeartLoot;
import com.sunsigne.reversedrebecca.object.piranha.living.bosses.BossObject;
import com.sunsigne.reversedrebecca.object.piranha.living.bosses.BossPattern;
import com.sunsigne.reversedrebecca.object.piranha.living.player.Player;
import com.sunsigne.reversedrebecca.pattern.RandomGenerator;
import com.sunsigne.reversedrebecca.pattern.player.PlayerFinder;
import com.sunsigne.reversedrebecca.system.DifficultyOption;
import com.sunsigne.reversedrebecca.system.DifficultyOption.GAME_DIFFICULTY;

public class BlastXThrowingBombPattern extends BossPattern {

	protected BlastXThrowingBombPattern(BossObject boss, int pattern_time_in_sec, int delay_between_two_attacks) {
		super(boss, pattern_time_in_sec, delay_between_two_attacks);
		heart_event = new RandomGenerator().getIntBetween(3, 8);
	}

	public BlastXThrowingBombPattern(BossObject boss) {
		this(boss, 8, 40);
	}

	////////// TICK ////////////

	private int time;

	private int heart_event;
	private int count;

	@Override
	public void tick() {
		super.tick();

		Player player = new PlayerFinder().getPlayer();
		if (player == null)
			return;

		time++;
		if (time < getDelayBetweenTwoAttacks())
			return;

		time = 0;
		count++;

		if (count == heart_event && DifficultyOption.getDifficulty() != GAME_DIFFICULTY.HARD)
			throwingHeart(player);
		else
			attack(player);
	}

	private void throwingHeart(Player player) {
		boolean bonus = DifficultyOption.getDifficulty() == GAME_DIFFICULTY.EASY;
		var heart = new HeartLoot(getBoss().getX(), getBoss().getY(), bonus);
		heart.movingtoPlayer(0.25f);
		player.getHandler().addObject(heart);
	}

	protected void attack(Player player) {
		var bomb = new RollingBomb(getBoss().getX(), getBoss().getY());
		bomb.movingtoPlayer();
		player.getHandler().addObject(bomb);
	}

}
