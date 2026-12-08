package com.sunsigne.reversedrebecca.object.piranha.living.bosses.doubley;

import com.sunsigne.reversedrebecca.object.piranha.living.bosses.BossObject;
import com.sunsigne.reversedrebecca.object.piranha.living.bosses.BossRestPattern;
import com.sunsigne.reversedrebecca.object.piranha.living.bosses.doubley.DoubleYFeeling.DOUBLE_Y_CONDITION;
import com.sunsigne.reversedrebecca.pattern.GameTimer;
import com.sunsigne.reversedrebecca.pattern.listener.GenericListener;
import com.sunsigne.reversedrebecca.piranha.condition.global.BossCondition;
import com.sunsigne.reversedrebecca.system.mainloop.Game;

public class DoubleYRestPattern extends BossRestPattern {
	
	public DoubleYRestPattern(BossObject boss) {
		this(boss, 4, 3);
	}

	public DoubleYRestPattern(BossObject boss, int pattern_time_in_sec, int time_before_reappearing_in_sec) {
		super(boss, pattern_time_in_sec, -1);

		GenericListener listener = getActionWhenFinished();
		setActionWhenFinished(() -> {
			listener.doAction();

			int x = getBoss().getX();
			int y = getBoss().getY();
			getBoss().setX(-100);
			getBoss().setY(-100);

			GenericListener tp = () -> {
				getBoss().setX(x);
				getBoss().setY(y);
			};
			
			new GameTimer(time_before_reappearing_in_sec * Game.SEC, tp);
		});
	}

	////////// TICK ////////////

	private boolean flag;

	@Override
	public void tick() {
		super.tick();

		if (flag)
			return;

		flag = true;
		getBoss().setMotionless();
		((DoubleYFeeling) getBoss()).setDoubleYCondition(DOUBLE_Y_CONDITION.TIRED);
		new BossCondition().registerValue("REST");

	}

}
