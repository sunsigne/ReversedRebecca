package com.sunsigne.reversedrebecca.object.menu.buttons;

import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

import com.sunsigne.reversedrebecca.pattern.render.TextDecoration;
import com.sunsigne.reversedrebecca.system.controllers.keyboard.KeyboardController;
import com.sunsigne.reversedrebecca.system.controllers.keyboard.KeyboardEvent;
import com.sunsigne.reversedrebecca.system.controllers.mouse.MouseController;
import com.sunsigne.reversedrebecca.system.mainloop.Game;

public class TextInputButton extends TitleScreenButton implements KeyboardEvent {

	public TextInputButton(int x, int y, int w, int h, int maxLines, int maxLength) {
		this(x, y, w, h, maxLines, maxLength, 0, maxLength);
	}

	public TextInputButton(int x, int y, int w, int h, int maxLines, int maxLength, int firstLineOffset,
			int firstLineMaxLength) {
		super("", x, y, w, h, null, null, false);
		this.maxLines = maxLines;
		this.maxLength = maxLength;
		this.firstLineOffset = firstLineOffset;
		this.firstLineMaxLength = firstLineMaxLength;
		running = this;

		setFacing(DIRECTION.LEFT);
	}

	////////// TEXT ////////////

	private StringBuilder text = new StringBuilder();
	private int maxLines;
	private int maxLength;
	private int firstLineOffset;
	private int firstLineMaxLength;

	public void setText(String text) {
		this.text = new StringBuilder(text);
		refreshText();
	}

	public String getInputText() {
		return text.toString();
	}

	private void refreshText() {
		resetCursorBlink();
		text.toString();
	}

	private boolean canInsert(char character) {
		StringBuilder temp = new StringBuilder(text);
		temp.insert(cursorPosition, character);

		String[] lines = temp.toString().split("\n", -1);

		if (lines.length > maxLines)
			return false;

		int visualLines = 0;

		for (int i = 0; i < lines.length; i++) {
			String line = lines[i];
			int max = i == 0 ? firstLineMaxLength : maxLength;

			if (line.isEmpty()) {
				visualLines++;
				continue;
			}

			while (line.length() > max) {
				visualLines++;
				line = line.substring(max);
				max = maxLength;
			}

			visualLines++;
		}

		return visualLines <= maxLines;
	}

	////////// SOUND ////////////

	public String getSound() {
		return "button_validate";
	}

	////////// TICK ////////////

	private final int BLINKING_TIME = 2 * Game.SEC / 3;
	private int time = BLINKING_TIME;
	private boolean cursorVisible = true;

	@Override
	public void tick() {
		time--;
		if (time > 0)
			return;

		time = BLINKING_TIME;
		cursorVisible = !cursorVisible;
	}

	////////// RENDER ////////////

	@Override
	public void render(Graphics g) {
		super.render(g);
		drawText(g);

		if (cursorVisible == false || running != this)
			return;

		Graphics2D g2 = (Graphics2D) g;
		FontMetrics metrics = g.getFontMetrics(getFont());

		int cursorX = 2 + getCursorX(g);
		int cursorY = getCursorY(g);

		g2.setColor(getTextColor());
		g2.drawLine(cursorX, cursorY, cursorX, cursorY + metrics.getHeight() + 5);
	}

	public void drawText(Graphics g) {
		String[] lines = getVisualLines();
		int[] rect = getRect();
		rect[2] = 415;
		rect[3] = 80;

		for (int i = 0; i < lines.length; i++) {
			int[] lineRect = { rect[0] + (i == 0 ? firstLineOffset : 0), rect[1] + i * 6 * rect[3] / 10, rect[2],
					rect[3] };

			new TextDecoration().drawShadowedString(g, getFont(), lines[i], getTextColor(), getShadowColor(),
					getFacing(), lineRect);
		}
	}

	private String[] getVisualLines() {
		String[] manualLines = text.toString().split("\n", -1);
		List<String> visualLines = new ArrayList<>();

		for (int i = 0; i < manualLines.length; i++) {
			String line = manualLines[i];
			int max = i == 0 ? firstLineMaxLength : maxLength;

			if (line.isEmpty()) {
				visualLines.add("");
				continue;
			}

			while (line.length() > max) {
				visualLines.add(line.substring(0, max));
				line = line.substring(max);
				max = this.maxLength;
			}

			visualLines.add(line);
		}

		return visualLines.toArray(new String[0]);
	}

	////////// KEYBOARD ////////////

	private KeyboardController keyboardController = new KeyboardController(this);

	@Override
	public KeyboardController getKeyBoardController() {
		return keyboardController;
	}

	@Override
	public void keyPressed(KeyEvent e) {
		if (running != this)
			return;

		int keyCode = e.getKeyCode();

		switch (keyCode) {
		case KeyEvent.VK_LEFT:
			if (cursorPosition > 0)
				cursorPosition--;
			refreshText();
			return;

		case KeyEvent.VK_RIGHT:
			if (cursorPosition < text.length())
				cursorPosition++;
			refreshText();
			return;

		case KeyEvent.VK_HOME:
			cursorPosition = 0;
			refreshText();
			return;

		case KeyEvent.VK_END:
			cursorPosition = text.length();
			refreshText();
			return;

		case KeyEvent.VK_BACK_SPACE:
			if (cursorPosition > 0) {
				text.deleteCharAt(cursorPosition - 1);
				cursorPosition--;
				refreshText();
			}
			return;

		case KeyEvent.VK_DELETE:
			if (cursorPosition < text.length()) {
				text.deleteCharAt(cursorPosition);
				refreshText();
			}
			return;

		case KeyEvent.VK_ENTER:
			if (canInsert('\n')) {
				text.insert(cursorPosition, '\n');
				cursorPosition++;
				refreshText();
			}
		}

		char character = e.getKeyChar();

		if (character == KeyEvent.CHAR_UNDEFINED)
			return;

		if (Character.isISOControl(character))
			return;

		if (!canInsert(character))
			return;

		text.insert(cursorPosition, character);
		cursorPosition++;

		refreshText();
	}

	@Override
	public void keyReleased(KeyEvent e) {

	}

	////////// MOUSE ////////////

	private MouseController mouseController = new MouseController(this);

	@Override
	public MouseController getMouseController() {
		return mouseController;
	}

	private static TextInputButton running;

	@Override
	public void mousePressed(MouseEvent e) {
		super.mousePressed(e);

		if (isSelected()) {
			running = this;
			resetCursorBlink();
		}
	}

	@Override
	public void mouseReleased(MouseEvent e) {

	}

	////////// CURSOR ////////////

	private class CursorLocation {
		int line;
		int column;

		CursorLocation(int line, int column) {
			this.line = line;
			this.column = column;
		}
	}

	private int cursorPosition = text.length();

	private int getCursorX(Graphics g) {
		FontMetrics metrics = g.getFontMetrics(getFont());
		CursorLocation location = getCursorLocation();

		String[] lines = getVisualLines();
		int lineIndex = Math.min(location.line, lines.length - 1);
		String currentLine = lines[lineIndex].substring(0, Math.min(location.column, lines[lineIndex].length()));

		int offset = location.line == 0 ? firstLineOffset : 0;

		return getX() + offset + metrics.stringWidth(currentLine);
	}

	private int getCursorY(Graphics g) {
		FontMetrics metrics = g.getFontMetrics(getFont());
		CursorLocation location = getCursorLocation();
		int h = 80;
		return getY() + (h - metrics.getHeight()) / 2 + location.line * 6 * h / 10;
	}

	private void resetCursorBlink() {
		cursorVisible = true;
		time = BLINKING_TIME;
	}

	private CursorLocation getCursorLocation() {
		String beforeCursor = text.substring(0, cursorPosition);
		String[] manualLines = beforeCursor.split("\n", -1);

		int visualLine = 0;
		int column = 0;

		for (int i = 0; i < manualLines.length; i++) {
			String line = manualLines[i];
			int max = i == 0 ? firstLineMaxLength : maxLength;

			while (line.length() > max) {
				visualLine++;
				line = line.substring(max);
				max = maxLength;
			}

			column = line.length();

			if (i < manualLines.length - 1) {
				visualLine++;
				column = 0;
			}
		}
		return new CursorLocation(visualLine, column);
	}

}