package com.sunsigne.reversedrebecca.object.menu.buttons;

public class TitleScreenText extends TitleScreenButton {

	public TitleScreenText(String text, int x, int y) {
		this(text, x, y, 415, 80, true);
	}

	public TitleScreenText(String text, int x, int y, int w, int h, boolean autoUpperCase) {
		super(text, x, y, w, h, null, null, autoUpperCase);
	}

	////////// NAME ////////////

	public String toString() {
		var clazz = "TEXT ";
		return clazz + text.toUpperCase() + " : " + getX() + "-" + getY();
	}

	////////// TEXT ////////////

	public void setText(String text) {
		this.text = isAutoUpperCase() ? text.toUpperCase() : text;
	}

	////////// MOUSE ////////////

	@Override
	public boolean isClickable() {
		return false;
	}

}
