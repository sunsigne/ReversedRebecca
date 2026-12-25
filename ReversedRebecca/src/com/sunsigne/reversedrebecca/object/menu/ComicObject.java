package com.sunsigne.reversedrebecca.object.menu;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;

import com.sunsigne.reversedrebecca.object.GameObject;
import com.sunsigne.reversedrebecca.object.characteristics.Facing.DIRECTION;
import com.sunsigne.reversedrebecca.pattern.render.TextDecoration;
import com.sunsigne.reversedrebecca.physic.PhysicLaw;
import com.sunsigne.reversedrebecca.physic.PhysicLinker;
import com.sunsigne.reversedrebecca.ressources.FilePath;
import com.sunsigne.reversedrebecca.ressources.font.FontTask;
import com.sunsigne.reversedrebecca.ressources.lang.Translatable;
import com.sunsigne.reversedrebecca.ressources.menu.comic.Comic;
import com.sunsigne.reversedrebecca.system.Size;
import com.sunsigne.reversedrebecca.system.Window;
import com.sunsigne.reversedrebecca.system.mainloop.TickFree;

public class ComicObject extends GameObject implements TickFree {

	public ComicObject(Comic comic) {
		super(Window.WIDHT / 2 + Size.L, 160, 5 * Size.XL, Size.L);
		this.comic = comic;
		this.locked = comic.isLocked();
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

	public String getText() {
		if (text == null) {
			if (locked)
				return text;

			String value = comic.getName() + "_text";
			text = new Translatable().getTranslatedText(value, FilePath.COMIC);
		}

		return text;
	}

	////////// PHYSICS ////////////

	@Override
	public PhysicLaw[] getPhysicLinker() {
		return PhysicLinker.MENU;
	}

	////////// TEXTURE ////////////

	private final Font fontText = new FontTask().createNewFont("dogicabold.ttf", 18f);

	////////// RENDER ////////////

	@Override
	public void render(Graphics g) {
		//var image = locked ? achievement.getImage() : achievement.getImageLocked();
		//g.drawImage(image, getX(), getY(), getWidth(), getHeight(), null);

		if (locked)
			drawText(g);
	}

	private void drawText(Graphics g) {
		Color text_color = Color.WHITE;
		Color shadow_color = Color.BLACK;
		int[] rect = new int[] { getX() + Size.XL + 2, getY() + getHeight(), getWidth(), getHeight() };
		new TextDecoration().drawShadowedString(g, fontText, getText(), text_color, shadow_color, DIRECTION.LEFT, rect);

	}

}
