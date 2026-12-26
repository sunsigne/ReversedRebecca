package com.sunsigne.reversedrebecca.object.menu;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.sunsigne.reversedrebecca.object.GameObject;
import com.sunsigne.reversedrebecca.object.characteristics.Facing.DIRECTION;
import com.sunsigne.reversedrebecca.pattern.render.TextDecoration;
import com.sunsigne.reversedrebecca.physic.PhysicLaw;
import com.sunsigne.reversedrebecca.physic.PhysicLinker;
import com.sunsigne.reversedrebecca.ressources.FilePath;
import com.sunsigne.reversedrebecca.ressources.images.ImageTask;
import com.sunsigne.reversedrebecca.ressources.lang.Translatable;
import com.sunsigne.reversedrebecca.ressources.menu.comic.Comic;
import com.sunsigne.reversedrebecca.ressources.menu.comic.ComicTask;
import com.sunsigne.reversedrebecca.system.Size;
import com.sunsigne.reversedrebecca.system.Window;
import com.sunsigne.reversedrebecca.system.mainloop.TickFree;

public class ComicObject extends GameObject implements TickFree {

	public ComicObject(Comic comic) {
		super(Window.WIDHT / 2 - 4 * Size.M, 10, 8 * Size.M, 6 * Size.XL);
		this.comic = comic;
		this.locked = comic.isLocked();
		getImage(0);
	}

	private Comic comic;
	private boolean locked;

	////////// NAME ////////////

	@Override
	public String toString() {
		var clazz = "COMIC";
		return clazz + " " + comic.getName().toUpperCase() + " : " + getX() + "-" + getY();
	}

	////////// TEXT ////////////

	private String text;
	private ComicLine[] lines;

	public String getText() {
		if (text == null) {
			if (locked)
				return text;

			Translatable translate = new Translatable();

			String value = comic.getName() + "_locked";
			text = translate.getTranslatedText(value, FilePath.COMIC);

			lines = new ComicLine[30];
			for (int index = 0; index < 30; index++) {

				String data = translate.getStrictTranslatedText(comic.getName() + "_" + index, FilePath.COMIC);
				if (data.isEmpty())
					break;

				lines[index] = new ComicLine(data);
			}
		}

		return text;
	}

	////////// PHYSICS ////////////

	@Override
	public PhysicLaw[] getPhysicLinker() {
		return PhysicLinker.MENU;
	}

	////////// TEXTURE ////////////

	private BufferedImage[] pages;

	private BufferedImage getImage(int page) {
		if (pages != null)
			return pages[page];

		pages = new BufferedImage[3];
		String path = "bonus/" + new ComicTask().COMICS + "/";

		pages[0] = new ImageTask().loadImage(path + comic.getName().toLowerCase(), getWidth(), getHeight(), 0.15f,
				true);
		pages[1] = new ImageTask().loadImage(path + comic.getName().toLowerCase() + "_1", getWidth(), getHeight(),
				0.15f, true);
		pages[2] = new ImageTask().loadImage(path + comic.getName().toLowerCase() + "_2", getWidth(), getHeight(),
				0.15f, true);

		return pages[page];
	}

	////////// RENDER ////////////

	@Override
	public void render(Graphics g) {
		int gap = 420;

		if (getImage(0) != null)
			g.drawImage(getImage(0), getX(), getY(), getWidth(), getHeight(), null);
		else {
			g.drawImage(getImage(1), getX() - gap, getY(), getWidth(), getHeight(), null);
			g.drawImage(getImage(2), getX() + gap, getY(), getWidth(), getHeight(), null);
		}

		getText();
		if (lines != null)
			drawText(g);

		// refresh();
	}

	private void drawText(Graphics g) {
		for (int index = 0; index < 30; index++) {
			if (lines[index] == null)
				break;

			String[] tempLines = lines[index].getText().split("@");
			for (int line = 0; line < tempLines.length; line++) {
				int[] rect = { lines[index].getX(), lines[index].getY() + line * lines[index].getHeight(), 0, 0 };
				new TextDecoration().drawCenteredString(g, lines[index].getFont(), tempLines[line], Color.BLACK,
						DIRECTION.NULL, rect);
			}
		}
	}
	
	public void refresh() {
		lines = null;
		text = null;
	}

}
