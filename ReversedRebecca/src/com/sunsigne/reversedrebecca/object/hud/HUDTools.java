package com.sunsigne.reversedrebecca.object.hud;

import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.util.HashMap;
import java.util.Map;

import com.sunsigne.reversedrebecca.characteristics.tools.CowboyToolPlayer;
import com.sunsigne.reversedrebecca.characteristics.tools.ToolList;
import com.sunsigne.reversedrebecca.characteristics.tools.ToolPlayer;
import com.sunsigne.reversedrebecca.object.GameObject;
import com.sunsigne.reversedrebecca.object.characteristics.Blinking;
import com.sunsigne.reversedrebecca.object.characteristics.Difficulty.LVL;
import com.sunsigne.reversedrebecca.object.characteristics.interactive.ActionOption;
import com.sunsigne.reversedrebecca.object.characteristics.interactive.ActionOption.ACTION_DESIGN;
import com.sunsigne.reversedrebecca.pattern.cycloid.Cycloid;
import com.sunsigne.reversedrebecca.pattern.list.GameList;
import com.sunsigne.reversedrebecca.pattern.list.LISTTYPE;
import com.sunsigne.reversedrebecca.physic.PhysicLaw;
import com.sunsigne.reversedrebecca.physic.PhysicLinker;
import com.sunsigne.reversedrebecca.physic.debug.MultiToolMode;
import com.sunsigne.reversedrebecca.ressources.images.ImageTask;
import com.sunsigne.reversedrebecca.system.Size;
import com.sunsigne.reversedrebecca.system.Window;

public class HUDTools extends GameObject implements HUD, Blinking {

	private HUDTools() {
		super(0, Window.HEIGHT - Size.M - 10, Size.M, Size.M);
		HUDList.getList().addObject(this);
		loadImages(null);
		setVisible(true);
	}

	private boolean isNumberSettings() {
		return ActionOption.getDesign() == ACTION_DESIGN.NUMBER;
	}

	////////// NAME ////////////

	@Override
	public String toString() {
		var clazz = "HUD TOOL : ";
		var result = clazz;

		var list = ToolList.getList();

		for (ToolPlayer tempTool : list.getList()) {
			var name = tempTool.getName().toUpperCase();
			var lvl = tempTool.getDifficulty().getName().toUpperCase();
			var maxlvl = tempTool.getMaxDifficulty().getName().toUpperCase();
			result = result.concat(name + " : " + lvl + "/" + maxlvl + " - ");
		}

		return result;
	}

	////////// HUD ////////////

	private static HUD hud = new HUDTools();

	@Override
	public HUD getHUD() {
		return hud;
	}

	private boolean visible;

	@Override
	public boolean isVisible() {
		return visible;
	}

	@Override
	public void setVisible(boolean visible) {
		this.visible = visible;
	}

	////////// PHYSICS ////////////

	@Override
	public PhysicLaw[] getPhysicLinker() {
		return PhysicLinker.HUD;
	}

	////////// BLINKING ////////////

	@Override
	public int getTotalBlinkingTime() {
		return 80 + Blinking.super.getTotalBlinkingTime();
	}

	private Cycloid<Boolean> blinking = new Cycloid<Boolean>(false, true);

	@Override
	public Cycloid<Boolean> getBlinking() {
		return blinking;
	}

	private int time;

	@Override
	public int getBlinkingTime() {
		return time;
	}

	@Override
	public void setBlinkingTime(int time) {
		this.time = time;
	}

	////////// TEXTURE ////////////

	private Map<BufferedImage, BufferedImage> map = new HashMap<>();
	private GameList<BufferedImage> images = new GameList<>(LISTTYPE.ARRAY);
	private BufferedImage blinking_tool_image;

	@Override
	public int getSheetColCriterion() {
		return -1;
	}

	@Override
	public int getSheetRowCriterion() {
		return -1;
	}

	@Override
	public int getSheetSize() {
		return 32;
	}

	private BufferedImage loadBatteryImage(LVL maxDifficulty, LVL difficulty) {
		if (MultiToolMode.debugMode.getDebugMode().getState())
			difficulty = maxDifficulty = LVL.RED;

		String number = isNumberSettings() ? "_number" : "";
		BufferedImage sheet = new ImageTask().loadImage("textures/hud/" + "batteries" + number);
		BufferedImage image = getSheetSubImage(sheet, difficulty.ordinal() + 1, maxDifficulty.ordinal(),
				getSheetWidth(), getSheetHeight());

		return image;
	}

	public void loadImages(ToolPlayer tool) {
		map.clear();
		images.clear();

		var list = ToolList.getList();
		ImageTask task = new ImageTask();

		for (ToolPlayer tempTool : list.getList()) {
			if (isHiddenTool(tempTool))
				continue;

			BufferedImage sheet = null;
			String number = isNumberSettings() ? "_number" : "";
			int col = isNumberSettings() ? 1 + tempTool.getDifficulty().ordinal() : 1;
			sheet = task.loadImage("textures/tools/" + "tool" + number);
			BufferedImage tool_image = getSheetSubImage(sheet, col, tempTool.getNum(), 16, 16);
			BufferedImage battery_image = loadBatteryImage(tempTool.getMaxDifficulty(), tempTool.getDifficulty());

			images.addObject(tool_image);
			images.addObject(battery_image);

			if (tool == null)
				continue;

			if (tool.getName() != tempTool.getName())
				continue;

			setBlinking();
			sheet = task.loadImage("textures/tools/" + "highlight" + number);
			blinking_tool_image = getSheetSubImage(sheet, 1, tempTool.getNum(), 18, 18);
			map.put(tool_image, blinking_tool_image);
		}
	}

	private boolean isHiddenTool(ToolPlayer tool) {
		if (MultiToolMode.debugMode.getDebugMode().getState() && tool instanceof CowboyToolPlayer == false)
			return false;
		
		String cur = tool.getDifficulty().getName().toUpperCase();
		String d_cur = tool.getDefaultStartDifficulty().toUpperCase();
		String max = tool.getMaxDifficulty().getName().toUpperCase();
		String d_max = tool.getDefaultMaxDifficulty().toUpperCase();

		if (cur.equalsIgnoreCase(d_cur) && max.equalsIgnoreCase(d_max))
			return true;

		if (tool.getNum() <= 0)
			return true;

		return false;
	}
	
	////////// RENDER ////////////

	@Override
	public void render(Graphics g) {
		if (isVisible() == false)
			return;

		int size = images.getList().size();

		for (int index = 0; index < size; index += 2) {
			try {

				// tool
				g.drawImage(images.getList().get(index), getX() + index * getWidth(), getY(), getWidth(), getHeight(),
						null);

				// blinking
				if (map.get(images.getList().get(index)) != null)
					drawHighlight(g, blinking_tool_image, index * getWidth(), 0, 0, 0);

				// battery
				g.drawImage(images.getList().get(index + 1), getX() + (1 + index) * getWidth() - Size.XL / 8, getY(),
						getWidth(), getHeight(), null);

			} catch (IndexOutOfBoundsException e) {
				// can occurs when MultiToolMode is used
			}
		}
	}

}
