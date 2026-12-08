package com.sunsigne.reversedrebecca.object.piranha.living.bosses.blastx;

import com.sunsigne.reversedrebecca.object.hostile.FallingBomb;
import com.sunsigne.reversedrebecca.object.piranha.living.bosses.BossObject;
import com.sunsigne.reversedrebecca.object.piranha.living.bosses.BossRestPattern;
import com.sunsigne.reversedrebecca.system.mainloop.Handler;

public class BlastXRestPattern extends BossRestPattern {

	public BlastXRestPattern(BossObject boss) {
		super(boss);
	}

	public BlastXRestPattern(BossObject boss, int pattern_time_in_sec, int delay_between_two_attacks) {
		super(boss, pattern_time_in_sec, delay_between_two_attacks);
	}

	////////// TICK ////////////

	private boolean flag;

	@Override
	public void tick() {
		super.tick();

		if (flag)
			return;

		flag = true;
		Handler handler = getBoss().getHandler();
		int x = getBoss().getX();
		int y = getBoss().getY();
		handler.addObject(new FallingBomb(x, y));
	}

}
