package com.sunsigne.reversedrebecca.ressources.images;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.Transparency;
import java.awt.image.BufferedImage;
import java.awt.image.ConvolveOp;
import java.awt.image.Kernel;
import java.io.File;
import java.net.URL;

import javax.imageio.ImageIO;

import com.sunsigne.reversedrebecca.ressources.FilePath;
import com.sunsigne.reversedrebecca.system.Size;

public class ImageTask {

	public BufferedImage loadImage(String path) {
		return loadImage(path, false);
	}

	// use this very function only if you know what you're doing
	public BufferedImage loadImage(String path, boolean nullIfError) {

		BufferedImage image = null;
		String path0 = "/" + FilePath.RESSOURCES_PATH + path + ".png";

		image = ImageList.getImageFromPath(path0);
		if (image != null)
			return image;

		try {
			URL url = new File((new File(FilePath.LOC.toURI())).getParent() + path0).toURI().toURL();
			image = ImageIO.read(url);
		} catch (Exception e) {
			if (nullIfError)
				return null;
			e.printStackTrace();
			image = drawMissingTexture();
		}

		ImageList.registerImage(path0, image);
		return image;
	}

	// usefull function for high quality images (ex : comics)
	public BufferedImage loadImage(String path, int width, int height, float blur, boolean nullIfError) {

		String path0 = "/" + FilePath.RESSOURCES_PATH + path + ".png";
		String resizedKey = path0 + "_" + width + "x" + height;

		BufferedImage resizedImage = ImageList.getImageFromPath(resizedKey);
		if (resizedImage != null)
			return resizedImage;

		BufferedImage original = loadImage(path, nullIfError);
		if (original == null)
			return null;

		if (original.getWidth() == width && original.getHeight() == height)
			return original;

		resizedImage = resizeImage(original, width, height, blur);
		ImageList.registerImage(resizedKey, resizedImage);
		return resizedImage;
	}

	private BufferedImage resizeImage(BufferedImage image, int width, int height, float blur) {
		if (image == null)
			return null;

		int type = (image.getTransparency() == Transparency.OPAQUE) ? BufferedImage.TYPE_INT_RGB
				: BufferedImage.TYPE_INT_ARGB;

		BufferedImage current = image;
		int w = image.getWidth();
		int h = image.getHeight();

		// Réduction par paliers de 50 % si l'image d'origine est plus de 2x trop grande
		while (w > width * 2 || h > height * 2) {
			w = Math.max(width, w / 2);
			h = Math.max(height, h / 2);

			BufferedImage step = new BufferedImage(w, h, type);
			Graphics2D g2d = step.createGraphics();
			g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
			g2d.drawImage(current, 0, 0, w, h, null);
			g2d.dispose();
			current = step;
		}

		// Application du flou paramétrable (entre 0.0f et 1.0f)
		if (blur > 0f) {
			float strength = Math.min(1.0f, blur);
			float center = 1.0f - (strength * 0.8f);
			float side = (1.0f - center) / 8.0f;

			float[] matrix = { side, side, side, side, center, side, side, side, side };

			Kernel kernel = new Kernel(3, 3, matrix);
			ConvolveOp op = new ConvolveOp(kernel, ConvolveOp.EDGE_NO_OP, null);
			current = op.filter(current, null);
		}

		// Rendu final en haute qualité (Bicubique)
		BufferedImage resized = new BufferedImage(width, height, type);
		Graphics2D g2d = resized.createGraphics();
		g2d.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
		g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		g2d.drawImage(current, 0, 0, width, height, null);
		g2d.dispose();

		return resized;
	}

	public BufferedImage drawMissingTexture() {
		return drawMissingTexture(Size.XS, Size.XS);
	}

	public BufferedImage drawMissingTexture(int width, int height) {

		BufferedImage img = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		Graphics2D g2d = img.createGraphics();

		g2d.setColor(Color.magenta);
		g2d.fillRect(0, 0, width, height);
		g2d.setColor(Color.black);
		g2d.fillRect(width / 2, 0, width / 2, height / 2);
		g2d.fillRect(0, height / 2, width / 2, height / 2);
		g2d.dispose();

		return img;
	}

	public BufferedImage drawCopyOf(BufferedImage image) {
		BufferedImage copy = new BufferedImage(image.getWidth(), image.getHeight(), BufferedImage.TYPE_INT_ARGB);
		Graphics2D g2d = copy.createGraphics();
		g2d.drawImage(image, 0, 0, null);
		g2d.dispose();
		return copy;
	}

}
