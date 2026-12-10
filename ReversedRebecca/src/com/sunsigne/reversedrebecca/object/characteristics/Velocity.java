package com.sunsigne.reversedrebecca.object.characteristics;

import com.sunsigne.reversedrebecca.object.piranha.living.player.Player;
import com.sunsigne.reversedrebecca.pattern.player.PlayerFinder;
import com.sunsigne.reversedrebecca.system.mainloop.Updatable;

public interface Velocity extends Position, Updatable {

	////////// VELOCICY ////////////

	default int getSpeed() {
		return getSize() / 16;
	}

	int getVelX();

	int getVelY();

	void setVelX(int velX);

	void setVelY(int velY);

	default boolean isMotionlessbyX() {
		return getVelX() == 0;
	}

	default boolean isMotionlessbyY() {
		return getVelY() == 0;
	}

	default boolean isMotionless() {
		return isMotionlessbyX() && isMotionlessbyY();
	}

	default void setMotionless() {
		setVelX(0);
		setVelY(0);
	}

	////////// MOUVEMENT ////////////

	default void movingtoPlayer() {
		Player player = new PlayerFinder().getPlayer();
		if (player == null)
			return;

		float diffX = getX() - player.getX();
		float diffY = getY() - player.getY();
		float distance = (float) Math.sqrt(Math.pow(diffX, 2) + Math.pow(diffY, 2)) / 6;

		setVelX(getSpeed() * Math.round((-1 / distance) * diffX));
		setVelY(getSpeed() * Math.round((-1 / distance) * diffY));
	}
	
	default void movingtoPlayer(float speed) {
		Player player = new PlayerFinder().getPlayer();
		if (player == null)
			return;

		float diffX = getX() - player.getX();
		float diffY = getY() - player.getY();
		float distance = (float) Math.sqrt(Math.pow(diffX, 2) + Math.pow(diffY, 2)) / 6;

		setVelX((int) (speed * getSpeed() * Math.round((-1 / distance) * diffX)));
		setVelY((int) (speed * getSpeed() * Math.round((-1 / distance) * diffY)));
	}

}
