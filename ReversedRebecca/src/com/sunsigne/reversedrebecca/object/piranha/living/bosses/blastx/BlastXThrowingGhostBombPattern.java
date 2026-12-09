package com.sunsigne.reversedrebecca.object.piranha.living.bosses.blastx;

import com.sunsigne.reversedrebecca.object.hostile.GhostBomb;
import com.sunsigne.reversedrebecca.object.piranha.living.bosses.BossObject;
import com.sunsigne.reversedrebecca.object.piranha.living.player.Player;
import com.sunsigne.reversedrebecca.pattern.RandomGenerator;
import com.sunsigne.reversedrebecca.pattern.list.GameList;
import com.sunsigne.reversedrebecca.pattern.list.LISTTYPE;

public class BlastXThrowingGhostBombPattern extends BlastXThrowingBombPattern {

	public BlastXThrowingGhostBombPattern(BossObject boss) {
		super(boss, 8, 120);
		list = new GameList<>(LISTTYPE.LINKED);
	}

	private GameList<GhostBomb> list;

	////////// TICK ////////////

	@Override
	public void tick() {
		super.tick();

		if (list.getList().size() < 20)
			createOneBomb();
	}

	private void createOneBomb() {
		var rad = new RandomGenerator();
		var bomb = new GhostBomb(getBoss().getX(), getBoss().getY());
		int velX;
		int velY;

		do {
			velX = rad.getIntBetween(-28, 28);
			velY = rad.getIntBetween(-28, 28);
		} while (Math.abs(velX) + Math.abs(velY) < 15);

		bomb.setVelX(velX);
		bomb.setVelY(velY);
		list.addObject(bomb);
	}

	@Override
	protected void attack(Player player) {
		for (GhostBomb tempBomb : list.getList())
			player.getHandler().addObject(tempBomb);

		list.clear();
	}

}
