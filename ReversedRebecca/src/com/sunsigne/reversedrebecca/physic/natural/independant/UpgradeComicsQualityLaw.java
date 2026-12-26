package com.sunsigne.reversedrebecca.physic.natural.independant;

import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import com.sunsigne.reversedrebecca.object.menu.ComicObject;
import com.sunsigne.reversedrebecca.system.mainloop.Updatable;

public class UpgradeComicsQualityLaw extends IndependantLaw {

	////////// INDEPENDANT LAW ////////////

	private static IndependantLaw independantLaw = new UpgradeComicsQualityLaw();

	@Override
	public IndependantLaw getIndependantLaw() {
		return independantLaw;
	}

	////////// TICK ////////////

	@Override
	public void tick(Updatable object) {

	}

	////////// RENDER ////////////

	private static RenderingHints hints;

	@Override
	public void beforeObjectRender(Graphics g, Updatable object) {
		if (object instanceof ComicObject == false)
			return;

		Graphics2D g2d = (Graphics2D) g;
		hints = g2d.getRenderingHints();
		g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.setRenderingHint(RenderingHints.KEY_ALPHA_INTERPOLATION, RenderingHints.VALUE_ALPHA_INTERPOLATION_QUALITY);
	}

	@Override
	public void afterObjectRender(Graphics g, Updatable object) {
		if (object instanceof ComicObject == false)
			return;

		Graphics2D g2d = (Graphics2D) g;
		g2d.setRenderingHints(hints);
	}

}
