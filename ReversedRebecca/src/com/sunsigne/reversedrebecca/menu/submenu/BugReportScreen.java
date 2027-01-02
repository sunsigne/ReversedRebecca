package com.sunsigne.reversedrebecca.menu.submenu;

import com.sunsigne.reversedrebecca.menu.MenuScreen;
import com.sunsigne.reversedrebecca.menu.TitleScreen;
import com.sunsigne.reversedrebecca.object.characteristics.Facing.DIRECTION;
import com.sunsigne.reversedrebecca.object.menu.buttons.ButtonObject;
import com.sunsigne.reversedrebecca.object.menu.buttons.TextInputButton;
import com.sunsigne.reversedrebecca.object.menu.buttons.TitleScreenButton;
import com.sunsigne.reversedrebecca.object.menu.buttons.TitleScreenText;
import com.sunsigne.reversedrebecca.pattern.listener.GenericListener;
import com.sunsigne.reversedrebecca.ressources.layers.LAYER;
import com.sunsigne.reversedrebecca.system.bug.BUG_TYPE;
import com.sunsigne.reversedrebecca.system.bug.WebTask;
import com.sunsigne.reversedrebecca.system.controllers.gamepad.ButtonEvent;

public class BugReportScreen extends SubMenuScreen {

	public BugReportScreen() {
		super(BACK);
		bug_type = BUG_TYPE.BUG;
		loadText();

		createLeftArrowButton(DIRECTION.LEFT);
		createRightArrowButton(DIRECTION.RIGHT);
		createTextInputButtons();
		createSendButton();
	}

	////////// NAME ////////////

	@Override
	public String getName() {
		return "bug_xxl";
	}

	////////// SUB MENU ////////////

	@Override
	protected MenuScreen getPreviousMenu() {
		return new TitleScreen(TitleScreen.PLAY);
	}

	////////// TEXT ////////////

	private TitleScreenText bug;

	private void loadText() {
		bug = new TitleScreenText(translate(bug_type.getName()), 325 + 416 - 269 + gap, 308);
		LAYER.MENU.addObject(bug);

		TitleScreenText title = new TitleScreenText(translate("title") + " : ", 192 + gap, 406);
		title.setFacing(DIRECTION.LEFT);
		LAYER.MENU.addObject(title);

		TitleScreenText description = new TitleScreenText(translate("description") + " : ", 192 + gap, 406 + 80);
		description.setFacing(DIRECTION.LEFT);
		description.setFontSize(24f);
		LAYER.MENU.addObject(description);
	}

	////////// BUTTONS ////////////

	private static final int gap = 278;

	private void createArrowButton(String text, DIRECTION direction, int x, int y, GenericListener onPress) {
		ButtonObject button = new TitleScreenButton(text, 710 - 269 + x, 439 + y, 60, 60, onPress, null);
		((TitleScreenButton) button).setFontSize(40f);
		LAYER.MENU.addObject(button);
	}

	private void createLeftArrowButton(DIRECTION direction) {
		GenericListener onPress = () -> choosePreviousBugType();
		createArrowButton("<", direction, 525 - gap, -104 - 14, onPress);
	}

	private void createRightArrowButton(DIRECTION direction) {
		GenericListener onPress = () -> chooseNextBugType();
		createArrowButton(">", direction, 450 + gap, -104 - 14, onPress);
	}

	private TextInputButton titleInput;
	private TextInputButton descriptionInput;

	private void createTextInputButtons() {
		int offset = 333;
		descriptionInput = new TextInputButton(525 + gap - offset, 406 + 80, 1000, 260, 5, 41, offset, 27);
		descriptionInput.setFontSize(24f);
		LAYER.MENU.addObject(descriptionInput);
		
		offset = 278;
		titleInput = new TextInputButton(470 + gap - offset, 406, 1000, 80, 1, 20, offset, 20);
		LAYER.MENU.addObject(titleInput);

	}

	private void createSendButton() {
		GenericListener onPress = () -> sendReport();
		ButtonObject button = new TitleScreenButton(translate("SendButton"), 325 + 416 - 269 + gap, 775, 415, 80,
				onPress, null) {

			@Override
			public String getSound() {
				return "button_validate";
			}
		};

		LAYER.MENU.addObject(button);
	}

	////////// BUTTON ACTION ////////////

	private BUG_TYPE bug_type;

	private void choosePreviousBugType() {
		bug_type = bug_type.getPrevious();
		bug.setText(translate(bug_type.getName()));
	}

	private void chooseNextBugType() {
		bug_type = bug_type.getNext();
		bug.setText(translate(bug_type.getName()));
	}

	private void sendReport() {
		new WebTask().sendReport(bug_type, titleInput.getInputText(), descriptionInput.getInputText());
	}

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
	}

}
