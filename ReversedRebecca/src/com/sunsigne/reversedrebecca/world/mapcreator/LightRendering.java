package com.sunsigne.reversedrebecca.world.mapcreator;

import java.awt.Graphics;
import java.awt.image.BufferedImage;

import com.sunsigne.reversedrebecca.physic.PhysicLaw;
import com.sunsigne.reversedrebecca.physic.PhysicLinker;
import com.sunsigne.reversedrebecca.ressources.layers.LAYER;
import com.sunsigne.reversedrebecca.system.Size;
import com.sunsigne.reversedrebecca.system.SystemAnalyzer;
import com.sunsigne.reversedrebecca.system.mainloop.TickFree;
import com.sunsigne.reversedrebecca.system.mainloop.Updatable;
import com.sunsigne.reversedrebecca.world.World;

public class LightRendering implements Updatable, TickFree {

	public LightRendering(World world, LAYER layer) {
		this.world = world;
		this.layer = layer;
	}

	private World world;

	public World getWorld() {
		return world;
	}

	public boolean isDownLayer() {
		return layer.getName().contains("down");
	}
	
	////////// PHYSICS ////////////

	@Override
	public PhysicLaw[] getPhysicLinker() {
		return PhysicLinker.LIGHT;
	}

	////////// RENDER ////////////

	private LAYER layer;

	@Override
	public void render(Graphics g) {
		if (SystemAnalyzer.isSystemUnderPerformant() && world.getLightLayer() != layer)
			return;
		
		BufferedImage img = world.getImageMap(layer);

		// prevent single black pixel
		if (img.getWidth() == 1 && img.getHeight() == 1)
			return;

		int pixel = 16;
		int ratio = Size.M / pixel;
		int width = img.getWidth() * ratio;
		int height = img.getHeight() * ratio;

		g.drawImage(img, 0, 0, width, height, null);
	}

}
