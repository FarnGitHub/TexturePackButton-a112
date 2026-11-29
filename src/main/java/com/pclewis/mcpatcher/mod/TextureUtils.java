package com.pclewis.mcpatcher.mod;

import com.pclewis.mcpatcher.MCPatcherUtils;
import farn.texture_pack.util.TexturePacks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.TextRenderer;
import net.minecraft.client.render.texture.*;
import net.ornithemc.osl.lifecycle.api.client.MinecraftInstance;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class TextureUtils {

	public static final int LAVA_STILL_TEXTURE_INDEX = 14 * 16 + 13;  // Block.lavaStill.blockIndexInTexture
	public static final int LAVA_FLOWING_TEXTURE_INDEX = LAVA_STILL_TEXTURE_INDEX + 1; // Block.lavaMoving.blockIndexInTexture
	public static final int WATER_STILL_TEXTURE_INDEX = 12 * 16 + 13; // Block.waterStill.blockIndexInTexture
	public static final int WATER_FLOWING_TEXTURE_INDEX = WATER_STILL_TEXTURE_INDEX + 1; // Block.waterMoving.blockIndexInTexture
	public static final int FIRE_E_W_TEXTURE_INDEX = 16 + 15; // Block.fire.blockIndexInTexture;
	public static final int FIRE_N_S_TEXTURE_INDEX = FIRE_E_W_TEXTURE_INDEX + 16;

	private static final HashMap<String, Integer> expectedColumns = new HashMap<>();

	static {
		expectedColumns.put("/terrain.png", 16);
		expectedColumns.put("/gui/items.png", 16);
		expectedColumns.put("/custom_lava_still.png", 1);
		expectedColumns.put("/custom_lava_flowing.png", 1);
		expectedColumns.put("/custom_water_still.png", 1);
		expectedColumns.put("/custom_water_flowing.png", 1);
		expectedColumns.put("/custom_fire_n_s.png", 1);
		expectedColumns.put("/custom_fire_e_w.png", 1);
	}

	public static void setTileSize() {
		int size = getTileSize();
		if (size == TileSize.int_size) {
			MCPatcherUtils.log("tile size %d unchanged", size);
		} else {
			MCPatcherUtils.log("setting tile size to %d (was %d)", size, TileSize.int_size);
			TileSize.setTileSize(size);
		}
	}

	public static void setFontRenderer(Minecraft minecraft) {
		MCPatcherUtils.log("setFontRenderer()");
		reInitializeTextRenderer(minecraft.options, "/default.png", minecraft.textureManager);

	}

	public static void registerTextureFX(java.util.List<DynamicTexture> textureList, DynamicTexture textureFX) {
		DynamicTexture fx = refreshTextureFX(textureFX);
		if (fx != null) {
			MCPatcherUtils.log("registering new TextureFX class %s", textureFX.getClass().getName());
			textureList.add(fx);
			fx.tick();
		}
	}

	private static DynamicTexture refreshTextureFX(DynamicTexture textureFX) {
		if (textureFX instanceof CompassSprite ||
			textureFX instanceof LavaSprite ||
			textureFX instanceof LavaSideSprite ||
			textureFX instanceof WaterSprite ||
			textureFX instanceof WaterSideSprite ||
			textureFX instanceof FireSprite ||
			textureFX instanceof CustomAnimation) {
			return null;
		}
		Class<? extends DynamicTexture> textureFXClass = textureFX.getClass();
		for (int i = 0; i < 3; i++) {
			Constructor<? extends DynamicTexture> constructor;
			try {
				switch (i) {
					case 0:
						constructor = textureFXClass.getConstructor(Minecraft.class, Integer.TYPE);
						return constructor.newInstance(getMinecraft(), TileSize.int_size);

					case 1:
						constructor = textureFXClass.getConstructor(Minecraft.class);
						return constructor.newInstance(getMinecraft());

					case 2:
						constructor = textureFXClass.getConstructor();
						return constructor.newInstance();

					default:
						break;
				}
			} catch (NoSuchMethodException | IllegalAccessException ignored) {
			} catch (Exception e) {
				//noinspection CallToPrintStackTrace
				e.printStackTrace();
			}
		}
		if (textureFX.pixels.length != TileSize.int_numBytes) {
			MCPatcherUtils.log("resizing %s buffer from %d to %d bytes",
				textureFXClass.getName(), textureFX.pixels.length, TileSize.int_numBytes
			);
			textureFX.pixels = new byte[TileSize.int_numBytes];
		}
		return textureFX;
	}

	public static void refreshTextureFX(java.util.List<DynamicTexture> textureList) {
		MCPatcherUtils.log("refreshTextureFX()");

		ArrayList<DynamicTexture> savedTextureFX = new ArrayList<>();
		for (DynamicTexture t : textureList) {
			DynamicTexture fx = refreshTextureFX(t);
			if (fx != null) {
				savedTextureFX.add(fx);
			}
		}
		textureList.clear();

		textureList.add(new CompassSprite(getMinecraft()));

		if (hasResource("/custom_lava_still.png") && hasResource("/custom_lava_flowing.png")) {
			textureList.add(new CustomAnimation(LAVA_STILL_TEXTURE_INDEX, 0, 1, "lava_still", -1, -1));
			textureList.add(new CustomAnimation(LAVA_FLOWING_TEXTURE_INDEX, 0, 2, "lava_flowing", 3, 6));
		} else {
			textureList.add(new LavaSprite());
			textureList.add(new LavaSideSprite());
		}

		if (hasResource("/custom_water_still.png") && hasResource("/custom_water_flowing.png")) {
			textureList.add(new CustomAnimation(WATER_STILL_TEXTURE_INDEX, 0, 1, "water_still", -1, -1));
			textureList.add(new CustomAnimation(WATER_FLOWING_TEXTURE_INDEX, 0, 2, "water_flowing", 0, 0));
		} else {
			textureList.add(new WaterSprite());
			textureList.add(new WaterSideSprite());
		}

		if (hasResource("/custom_fire_e_w.png") && hasResource("/custom_fire_n_s.png")) {
			textureList.add(new CustomAnimation(FIRE_N_S_TEXTURE_INDEX, 0, 1, "fire_n_s", 2, 4));
			textureList.add(new CustomAnimation(FIRE_E_W_TEXTURE_INDEX, 0, 1, "fire_e_w", 2, 4));
		} else {
			textureList.add(new FireSprite(0));
			textureList.add(new FireSprite(1));
		}

		textureList.addAll(savedTextureFX);

		for (DynamicTexture t : textureList) {
			t.tick();
		}

		System.gc();
	}

	public static InputStream getResourceAsStream(String resource) {
		InputStream is = null;
		try {
			is = TexturePacks.getResource(resource);
		} catch (Exception e) {
			//noinspection CallToPrintStackTrace
			e.printStackTrace();
		}
		if (is == null) {
			is = TextureUtils.class.getResourceAsStream(resource);
		}
		if (is == null && !resource.startsWith("/custom_")) {
			is = Thread.currentThread().getContextClassLoader().getResourceAsStream(resource);
			MCPatcherUtils.warn("falling back on thread class loader for %s: %s",
				resource, (is == null ? "failed" : "success")
			);
		}
		return is;
	}

	public static BufferedImage getResourceAsBufferedImage(String resource) throws IOException {
		return TextureUtils.getResourceAsBufferedImage(resource, getResourceAsStream(resource));
	}

	public static BufferedImage getResourceAsBufferedImage(String resource, InputStream is) throws IOException {
		BufferedImage image;
		try {
			image = ImageIO.read(is);
		} finally {
			MCPatcherUtils.close(is);
		}

		if (image == null) {
			throw new IOException(resource + " image is null");
		}

		MCPatcherUtils.log("opened %s %dx%d", resource, image.getWidth(), image.getHeight());
		Integer i = expectedColumns.get(resource);
		if (i != null && image.getWidth() != i * TileSize.int_size) {
			image = resizeImage(image, i * TileSize.int_size);
		}

		return image;
	}

	public static int getTileSize() {
		int size = 0;
		for (Map.Entry<String, Integer> entry : expectedColumns.entrySet()) {
			if(!hasResource(entry.getKey())) continue;
			InputStream is = null;
			try {
				is = getResourceAsStream(entry.getKey());
				if (is != null) {
					BufferedImage bi = ImageIO.read(is);
					int newSize = bi.getWidth() / entry.getValue();
					MCPatcherUtils.log("  %s tile size is %d", entry.getKey(), newSize);
					size = Math.max(size, newSize);
				}
			} catch (Exception e) {
				//noinspection CallToPrintStackTrace
				e.printStackTrace();
			} finally {
				MCPatcherUtils.close(is);
			}
		}
		return size > 0 ? size : 16;
	}



	public static boolean hasResource(String resource) {
		return TexturePacks.hasResource(resource);
	}

	public static BufferedImage resizeImage(BufferedImage image, int width) {
		int height = image.getHeight() * width / image.getWidth();
		MCPatcherUtils.log("  resizing to %dx%d", width, height);
		BufferedImage newImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics2D = newImage.createGraphics();
		graphics2D.drawImage(image, 0, 0, width, height, null);
		return newImage;
	}

	public static void reInitializeTextRenderer(GameOptions options, String fontPath, TextureManager textureManager) {
		TextRenderer newRenderer = new TextRenderer(options, fontPath, textureManager);
		int oldTex = getMinecraft().textRenderer.boundTexture;
		for (Field declaredField : TextRenderer.class.getDeclaredFields()) {
			declaredField.setAccessible(true);
			try {
				declaredField.set(getMinecraft().textRenderer, declaredField.get(newRenderer));
			} catch (IllegalAccessException e) {
				//noinspection CallToPrintStackTrace
				e.printStackTrace();
			}
		}
		getMinecraft().textureManager.release(oldTex);
	}

	public static Minecraft getMinecraft() {
		return MinecraftInstance.get();
	}


}
