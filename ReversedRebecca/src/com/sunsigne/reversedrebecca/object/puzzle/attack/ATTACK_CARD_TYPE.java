package com.sunsigne.reversedrebecca.object.puzzle.attack;

import java.awt.image.BufferedImage;

import com.sunsigne.reversedrebecca.pattern.RandomGenerator;
import com.sunsigne.reversedrebecca.ressources.images.ImageTask;
import com.sunsigne.reversedrebecca.ressources.images.SheetableImage;
import com.sunsigne.reversedrebecca.system.mainloop.PhysicFree;
import com.sunsigne.reversedrebecca.system.mainloop.RenderFree;
import com.sunsigne.reversedrebecca.system.mainloop.TickFree;

public enum ATTACK_CARD_TYPE implements SheetableImage, PhysicFree, TickFree, RenderFree {
	SHOVEL("shovel"), SHIELD("shield");

	private String tool;

	ATTACK_CARD_TYPE(String tool) {
		this.tool = tool;
	}

	public String getName() {
		return tool;
	}

	public static ATTACK_CARD_TYPE getRandom() {
		return new RandomGenerator().getBoolean() ? ATTACK_CARD_TYPE.SHOVEL : ATTACK_CARD_TYPE.SHIELD;
	}

	////////// TEXTURE ////////////

	@Override
	public int getSheetSize() {
		return 3 * 16;
	}

	@Override
	public int getSheetColCriterion() {
		switch (tool) {
		case "hand":
			return 1;
		case "shovel":
			return 2;
		case "digpick":
			return 3;
		case "pickaxe":
			return 4;
		case "axe":
			return 5;
		case "sword":
			return 6;
		case "critical":
			return 7;
		}
		return 0;
	}

	@Override
	public int getSheetRowCriterion() {
		return 1;
	}

	private BufferedImage image;

	public BufferedImage getImage() {
		if (image == null) {
			BufferedImage sheet = new ImageTask().loadImage("textures/puzzle/" + "dig_tool");
			image = getSheetSubImage(sheet);
		}
		return image;
	}

}
