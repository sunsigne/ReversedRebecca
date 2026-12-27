package com.sunsigne.reversedrebecca.object.menu;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;

import com.sunsigne.reversedrebecca.object.GameObject;
import com.sunsigne.reversedrebecca.object.characteristics.Facing.DIRECTION;
import com.sunsigne.reversedrebecca.pattern.render.TextDecoration;
import com.sunsigne.reversedrebecca.physic.PhysicLaw;
import com.sunsigne.reversedrebecca.physic.PhysicLinker;
import com.sunsigne.reversedrebecca.ressources.FilePath;
import com.sunsigne.reversedrebecca.ressources.font.FontTask;
import com.sunsigne.reversedrebecca.ressources.images.ImageTask;
import com.sunsigne.reversedrebecca.ressources.images.SheetableImage;
import com.sunsigne.reversedrebecca.ressources.lang.Translatable;
import com.sunsigne.reversedrebecca.ressources.menu.comic.Comic;
import com.sunsigne.reversedrebecca.ressources.menu.comic.ComicTask;
import com.sunsigne.reversedrebecca.system.Size;
import com.sunsigne.reversedrebecca.system.Window;
import com.sunsigne.reversedrebecca.system.mainloop.TickFree;

public class ComicObject extends GameObject implements TickFree, SheetableImage {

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
		if (text != null)
			return text;

		Translatable translate = new Translatable();
		text = translate.getTranslatedText(comic.getName() + "_locked", FilePath.COMIC);

		lines = new ComicLine[30];
		for (int index = 0; index < 30; index++) {

			String data = translate.getStrictTranslatedText(comic.getName() + "_" + index, FilePath.COMIC);
			if (data.isEmpty())
				break;

			lines[index] = new ComicLine(data);
		}

		return text;
	}

	////////// PHYSICS ////////////

	@Override
	public PhysicLaw[] getPhysicLinker() {
		return PhysicLinker.MENU;
	}

	////////// TEXTURE ////////////

	private final Font fontText = new FontTask().createNewFont("dogicabold.ttf", 36f);

	private BufferedImage[] pages;
	private BufferedImage lock;

	@Override
	public int getSheetColCriterion() {
		return 1;
	}

	@Override
	public int getSheetRowCriterion() {
		return 1;
	}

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

		lock = getSheetSubImage(new ImageTask().loadImage("textures/animation/door_unlock"));

		return pages[page];
	}

	////////// RENDER ////////////

	@Override
	public void render(Graphics g) {
		String text = getText();
		g.setColor(new Color(0, 0, 0, 192));

		Graphics2D g2d = (Graphics2D) g;
		RenderingHints hints = g2d.getRenderingHints();
		g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
		drawComics(g2d);
		g2d.setRenderingHints(hints);
		// refresh();
		
		if (locked) {
			drawLocked(g, text);
			return;
		}
		
		if (lines != null)
			drawText(g);
	}

	public void refresh() {
		lines = null;
		text = null;
	}

	private void drawComics(Graphics2D g2d) {
		int gap = 420;

		if (getImage(0) != null) {
			if (locked)
				g2d.fillRect(getX(), getY(), getWidth(), getHeight());
			else
				g2d.drawImage(getImage(0), getX(), getY(), getWidth(), getHeight(), null);
		}

		else {
			if (locked) {
				g2d.fillRect(getX() - gap, getY(), getWidth(), getHeight());
				g2d.fillRect(getX() + gap, getY(), getWidth(), getHeight());
			} else {
				g2d.drawImage(getImage(1), getX() - gap, getY(), getWidth(), getHeight(), null);
				g2d.drawImage(getImage(2), getX() + gap, getY(), getWidth(), getHeight(), null);
			}
		}
	}

	private void drawLocked(Graphics g, String text) {
		Color text_color = Color.WHITE;
		Color shadow_color = Color.BLACK;
		int[] rect = new int[] { getX(), getY(), getWidth(), getHeight() };
		int x = getX() + 3 * Size.M + 11;
		int gap = (int) Math.pow(g.getFontMetrics(fontText).stringWidth(text), 0.94f);
		
		g.drawImage(lock, x - gap, getY() + 400, Size.XL, Size.XL, null);
		g.drawImage(lock, x + gap, getY() + 400, Size.XL, Size.XL, null);
		new TextDecoration().drawShadowedString(g, fontText, text, text_color, shadow_color, DIRECTION.NULL, rect);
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

}
