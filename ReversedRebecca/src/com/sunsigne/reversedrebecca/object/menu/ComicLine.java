package com.sunsigne.reversedrebecca.object.menu;

import java.awt.Font;

import com.sunsigne.reversedrebecca.object.characteristics.Position;

public class ComicLine implements Position {

	public ComicLine(String data) {
		String[] values = data.split("\\*");
		setX(Integer.parseInt(values[0]));
		setY(Integer.parseInt(values[1]));
		h = Integer.parseInt(values[2]);
		font = new Font("arial", 1, Integer.parseInt(values[3]));
		text = values[4];
	}
	
	////////// POSITION ////////////

	private int x, y;

	@Override
	public int getX() {
		return x;
	}

	@Override
	public int getY() {
		return y;
	}

	@Override
	public void setX(int x) {
		this.x = x;
	}

	@Override
	public void setY(int y) {
		this.y = y;
	}

	////////// SIZE ////////////

	private int w, h;

	@Override
	public int getWidth() {
		return w;
	}

	@Override
	public int getHeight() {
		return h;
	}

	////////// TEXT ////////////
	
	private Font font;
	
	public Font getFont() {
		return font;
	}
	
	private String text;
	
	public String getText() {
		return text;
	}
	
}
