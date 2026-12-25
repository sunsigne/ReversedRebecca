package com.sunsigne.reversedrebecca.menu.submenu.bonus;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.HashMap;

import com.sunsigne.reversedrebecca.menu.MenuScreen;
import com.sunsigne.reversedrebecca.menu.submenu.BonusScreen;
import com.sunsigne.reversedrebecca.menu.submenu.SubMenuScreen;
import com.sunsigne.reversedrebecca.object.characteristics.Facing.DIRECTION;
import com.sunsigne.reversedrebecca.object.menu.ComicObject;
import com.sunsigne.reversedrebecca.object.menu.buttons.ButtonObject;
import com.sunsigne.reversedrebecca.object.menu.buttons.TitleScreenButton;
import com.sunsigne.reversedrebecca.object.menu.buttons.TitleScreenText;
import com.sunsigne.reversedrebecca.pattern.listener.GenericListener;
import com.sunsigne.reversedrebecca.ressources.FilePath;
import com.sunsigne.reversedrebecca.ressources.lang.Translatable;
import com.sunsigne.reversedrebecca.ressources.layers.LAYER;
import com.sunsigne.reversedrebecca.ressources.menu.UnlockableList;
import com.sunsigne.reversedrebecca.ressources.menu.comic.Comic;
import com.sunsigne.reversedrebecca.ressources.sound.SoundTask;
import com.sunsigne.reversedrebecca.ressources.sound.SoundTask.SOUNDTYPE;
import com.sunsigne.reversedrebecca.system.Window;
import com.sunsigne.reversedrebecca.system.controllers.gamepad.ButtonEvent;
import com.sunsigne.reversedrebecca.system.controllers.mouse.PresetMousePos;

public class ComicsScreen extends SubMenuScreen {

	public ComicsScreen() {
		this(BACK, 0);
	}

	protected ComicsScreen(PresetMousePos defaultPreset, int listStart) {
		super(defaultPreset);
		this.listStart = listStart;

		loadComics();
		loadText();
		createLeftArrowButton(DIRECTION.LEFT);
		createRightArrowButton(DIRECTION.RIGHT);
	}

	////////// NAME ////////////

	@Override
	public String getName() {
		return "back";
	}

	////////// SUB MENU ////////////

	@Override
	protected MenuScreen getPreviousMenu() {
		return new BonusScreen(BACK);
	}

	////////// TEXT ////////////

	private void loadText() {
		String title = new Translatable().getTranslatedText(comic.getName() + "_title", FilePath.COMIC);
		TitleScreenText comic_title = new TitleScreenText(title, Window.WIDHT / 2 - 208, 22);
		LAYER.MENU.addObject(comic_title);
	}

	////////// COMICS ////////////

	private Comic comic;

	protected int listStart;

	private int getListEnd() {
		return listStart + Math.min(1, UnlockableList.getComicList().getList().size() - listStart);
	}

	private void loadComics() {
		var list = UnlockableList.getComicList();
		for (int index = listStart; index < getListEnd(); index++) {
			comic = list.getList().get(index);
			ComicObject comic_object = new ComicObject(comic);
			LAYER.MENU.addObject(comic_object);
		}
	}

	////////// BUTTONS ////////////

	private void createArrowButton(String text, DIRECTION direction, int x, GenericListener onPress) {
		ButtonObject button = new TitleScreenButton(text, Window.WIDHT / 2 + x - 75, 980, 60, 60, onPress, null);
		((TitleScreenButton) button).setFontSize(40f);
		arrow_buttons.put(direction, button);
		LAYER.MENU.addObject(button);
	}

	private void createLeftArrowButton(DIRECTION direction) {
		if (listStart == 0)
			return;

		GenericListener onPress = () -> showPreviousComics();
		createArrowButton("<", direction, -210, onPress);
	}

	private void createRightArrowButton(DIRECTION direction) {
		if (getListEnd() >= UnlockableList.getComicList().getList().size())
			return;

		GenericListener onPress = () -> showNextComics();
		createArrowButton(">", direction, 210 + 75, onPress);
	}

	////////// BUTTON ACTION ////////////

	private int step = 1;

	private void showNextComics() {
		new ComicsScreen(BACK, listStart + step);
	}

	private void showPreviousComics() {
		new ComicsScreen(BACK, listStart - step);
	}

	////////// RENDER ////////////

	@Override
	public void render(Graphics g) {
		drawTransluantLayer((Graphics2D) g);
	}

	////////// PRESET MOUSE POS ////////////

	private HashMap<DIRECTION, ButtonObject> arrow_buttons = new HashMap<>();

	////////// GAMEPAD ////////////

	@Override
	public void buttonPressed(ButtonEvent e) {
		if (pressingButton())
			return;

		if (isPresetNull())
			setPreset(BACK);
		else if (e.getKey() == ButtonEvent.B) {
			setPreset(BACK, false);
			buttons.get(BACK).mousePressed(null);
		}

		else if (getPreset() == BACK)
			backPressed(e);
	}

	private void backPressed(ButtonEvent e) {
		if (e.getKey() == ButtonEvent.LEFT) {
			if (listStart != 0) {
				var sound = arrow_buttons.get(DIRECTION.LEFT).getSound();
				new SoundTask().playSound(SOUNDTYPE.SOUND, sound);
				showPreviousComics();
			}
		}

		else if (e.getKey() == ButtonEvent.RIGHT) {
			if (getListEnd() < UnlockableList.getComicList().getList().size()) {
				var sound = arrow_buttons.get(DIRECTION.RIGHT).getSound();
				new SoundTask().playSound(SOUNDTYPE.SOUND, sound);
				showNextComics();
			}
		}

		else if (e.getKey() == ButtonEvent.A)
			buttons.get(BACK).mousePressed(null);
	}

}
