package com.sunsigne.reversedrebecca.world.controllers;

import java.awt.event.KeyEvent;

import com.sunsigne.reversedrebecca.object.menu.buttons.TextInputButton;
import com.sunsigne.reversedrebecca.ressources.Save;
import com.sunsigne.reversedrebecca.ressources.layers.LAYER;
import com.sunsigne.reversedrebecca.system.mainloop.Updatable;
import com.sunsigne.reversedrebecca.world.World;

public class UserCanInputRestart extends WorldControllers {

	private static WorldControllers worldKeyboard = new UserCanInputRestart();

	@Override
	public WorldControllers getWorldControllers() {
		return worldKeyboard;
	}

	////////// KEYBOARD ////////////

	@Override
	public boolean devOnly() {
		return true;
	}

	@Override
	public void inputPressed(int key, int button) {
		if (key == KeyEvent.VK_BACK_SPACE) {
			for (Updatable tempUpdatable : LAYER.MENU.getHandler().getList())
				if (tempUpdatable instanceof TextInputButton)
					return;

			new World(new Save().getLevel(false));
		}
	}

	@Override
	public void inputReleased(int key, int button) {

	}

}
