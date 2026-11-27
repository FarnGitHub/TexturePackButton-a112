package com.pclewis.mcpatcher.mod;

import com.pclewis.mcpatcher.MCPatcherUtils;
import farn.texturepack.TexturePackManager;
import farn.texturepack.Util;
import farn.texturepack.packs.AbstractTexturePack;
import farn.texturepack.packs.DefaultTexturePack;
import net.minecraft.client.Minecraft;
import net.minecraft.src.*;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

public class TextureUtils {

	private static final boolean animatedFire;
	private static final boolean animatedLava;
	private static final boolean animatedWater;
	private static final boolean customFire;
	private static final boolean customLava;
	private static final boolean customWater;

	public static final int LAVA_STILL_TEXTURE_INDEX = 14 * 16 + 13;  // Block.lavaStill.blockIndexInTexture
	public static final int LAVA_FLOWING_TEXTURE_INDEX = LAVA_STILL_TEXTURE_INDEX + 1; // Block.lavaMoving.blockIndexInTexture
	public static final int WATER_STILL_TEXTURE_INDEX = 12 * 16 + 13; // Block.waterStill.blockIndexInTexture
	public static final int WATER_FLOWING_TEXTURE_INDEX = WATER_STILL_TEXTURE_INDEX + 1; // Block.waterMoving.blockIndexInTexture
	public static final int FIRE_E_W_TEXTURE_INDEX = 16 + 15; // Block.fire.blockIndexInTexture;
	public static final int FIRE_N_S_TEXTURE_INDEX = FIRE_E_W_TEXTURE_INDEX + 16;

	private static final HashMap<String, Integer> expectedColumns = new HashMap<>();

	private static final boolean useTextureCache;
	private static AbstractTexturePack lastTexturePack = null;
	private static final HashMap<String, BufferedImage> cache = new HashMap<>();

	static {
		animatedFire = MCPatcherUtils.getBoolean(MCPatcherUtils.MODS.get("hdtextures"), "animatedFire", true);
		animatedLava = MCPatcherUtils.getBoolean(MCPatcherUtils.MODS.get("hdtextures"), "animatedLava", true);
		animatedWater = MCPatcherUtils.getBoolean(MCPatcherUtils.MODS.get("hdtextures"), "animatedWater", true);
		customFire = MCPatcherUtils.getBoolean(MCPatcherUtils.MODS.get("hdtextures"), "customFire", true);
		customLava = MCPatcherUtils.getBoolean(MCPatcherUtils.MODS.get("hdtextures"), "customLava", true);
		customWater = MCPatcherUtils.getBoolean(MCPatcherUtils.MODS.get("hdtextures"), "customWater", true);

		useTextureCache = MCPatcherUtils.getBoolean(MCPatcherUtils.MODS.get("hdtextures"), "useTextureCache", false);

		expectedColumns.put("/terrain.png", 16);
		expectedColumns.put("/gui/items.png", 16);
		expectedColumns.put("/misc/dial.png", 1);
		expectedColumns.put("/custom_lava_still.png", 1);
		expectedColumns.put("/custom_lava_flowing.png", 1);
		expectedColumns.put("/custom_water_still.png", 1);
		expectedColumns.put("/custom_water_flowing.png", 1);
		expectedColumns.put("/custom_fire_n_s.png", 1);
		expectedColumns.put("/custom_fire_e_w.png", 1);
		expectedColumns.put("/custom_portal.png", 1);
	}

	public static void setTileSize() {
		MCPatcherUtils.log("\nchanging skin to %s", getTexturePackName(getSelectedTexturePack()));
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
		minecraft.fontRenderer.initialize(minecraft.options, "/default.png", minecraft.renderEngine);
	}

	public static void registerTextureFX(java.util.List<TextureFX> textureList, TextureFX textureFX) {
		TextureFX fx = refreshTextureFX(textureFX);
		if (fx != null) {
			MCPatcherUtils.log("registering new TextureFX class %s", textureFX.getClass().getName());
			textureList.add(fx);
			fx.onTick();
		}
	}

	private static TextureFX refreshTextureFX(TextureFX textureFX) {
		if (textureFX instanceof TextureCompassFX ||
			textureFX instanceof TextureLavaFX ||
			textureFX instanceof TextureLavaFlowFX ||
			textureFX instanceof TextureWaterFX ||
			textureFX instanceof TextureWaterFlowFX ||
			textureFX instanceof TextureFlamesFX ||
			textureFX instanceof CustomAnimation) {
			return null;
		}
		Class<? extends TextureFX> textureFXClass = textureFX.getClass();
		for (int i = 0; i < 3; i++) {
			Constructor<? extends TextureFX> constructor;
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
				e.printStackTrace();
			}
		}
		if (textureFX.imageData.length != TileSize.int_numBytes) {
			MCPatcherUtils.log("resizing %s buffer from %d to %d bytes",
				textureFXClass.getName(), textureFX.imageData.length, TileSize.int_numBytes
			);
			textureFX.imageData = new byte[TileSize.int_numBytes];
		}
		return textureFX;
	}

	public static void refreshTextureFX(java.util.List<TextureFX> textureList) {
		MCPatcherUtils.log("refreshTextureFX()");

		ArrayList<TextureFX> savedTextureFX = new ArrayList<>();
		for (TextureFX t : textureList) {
			TextureFX fx = refreshTextureFX(t);
			if (fx != null) {
				savedTextureFX.add(fx);
			}
		}
		textureList.clear();

		textureList.add(new TextureCompassFX(getMinecraft()));

		AbstractTexturePack selectedTexturePack = getSelectedTexturePack();
		boolean isDefault = (selectedTexturePack == null || selectedTexturePack instanceof DefaultTexturePack);

		if (hasTexture("lava_still")) {
			textureList.add(new CustomAnimation(LAVA_STILL_TEXTURE_INDEX, 0, 1, "lava_still", -1, -1));
		} else if (animatedLava) {
			textureList.add(new TextureLavaFX());
		}

		if (hasTexture("lava_flowing")) {
			textureList.add(new CustomAnimation(LAVA_FLOWING_TEXTURE_INDEX, 0, 2, "lava_flowing", 3, 6));
		} else if (animatedLava) {
			textureList.add(new TextureLavaFlowFX());
		}

		if (hasTexture("water_still")) {
			textureList.add(new CustomAnimation(WATER_STILL_TEXTURE_INDEX, 0, 1, "water_still", -1, -1));
		} else if (animatedWater) {
			textureList.add(new TextureWaterFX());
		}

		if (hasTexture("water_flowing")) {
			textureList.add(new CustomAnimation(WATER_FLOWING_TEXTURE_INDEX, 0, 2, "water_flowing", 0, 0));
		} else if (animatedWater) {
			textureList.add(new TextureWaterFlowFX());
		}


		if (!isDefault && customFire && hasResource("/custom_fire_e_w.png") && hasResource("/custom_fire_n_s.png")) {
			textureList.add(new CustomAnimation(FIRE_N_S_TEXTURE_INDEX, 0, 1, "fire_n_s", 2, 4));
			textureList.add(new CustomAnimation(FIRE_E_W_TEXTURE_INDEX, 0, 1, "fire_e_w", 2, 4));
		} else if (animatedFire) {
			textureList.add(new TextureFlamesFX(0));
			textureList.add(new TextureFlamesFX(1));
		}

		textureList.addAll(savedTextureFX);

		for (TextureFX t : textureList) {
			t.onTick();
		}

		System.gc();
	}

	private static boolean hasTexture(String fxName) {
		InputStream stream = getResourceAsStream("/custom_" + fxName + ".png");
		boolean hasResource = stream != null;
		MCPatcherUtils.close(stream);
		return hasResource;
	}

	public static AbstractTexturePack getSelectedTexturePack() {
		return TexturePackManager.INSTANCE.current;
	}

	public static String getTexturePackName(AbstractTexturePack texturePack) {
		return texturePack == null ? "Default" : texturePack.name;
	}

	public static ByteBuffer getByteBuffer(ByteBuffer buffer, byte[] data) {
		buffer.clear();
		final int have = buffer.capacity();
		final int needed = data.length;
		if (needed > have || have >= 4 * needed) {
			MCPatcherUtils.log("resizing gl buffer from 0x%x to 0x%x", have, needed);
			buffer = GLAllocation.createDirectByteBuffer(needed);
		}
		buffer.put(data);
		buffer.position(0).limit(needed);
		TileSize.int_glBufferSize = needed;
		return buffer;
	}

	public static InputStream getResourceAsStream(AbstractTexturePack texturePack, String resource) {
		InputStream is = null;
		if (texturePack != null) {
			try {
				is = texturePack.getResourceAsStream(resource);
			} catch (Exception e) {
				e.printStackTrace();
			}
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

	public static InputStream getResourceAsStream(String resource) {
		return getResourceAsStream(getSelectedTexturePack(), resource);
	}

	public static BufferedImage getResourceAsBufferedImage(AbstractTexturePack texturePack, String resource) throws IOException {
		BufferedImage image = null;
		boolean cached = false;

		if (useTextureCache && texturePack == lastTexturePack) {
			image = cache.get(resource);
			if (image != null) {
				cached = true;
			}
		}

		if (image == null) {
			InputStream is = getResourceAsStream(texturePack, resource);
			if (is != null) {
				try {
					image = ImageIO.read(is);
				} finally {
					MCPatcherUtils.close(is);
				}
			}
		}

		if (image == null) {
			throw new IOException(resource + " image is null");
		}

		if (useTextureCache && !cached && texturePack != lastTexturePack) {
			MCPatcherUtils.log("clearing texture cache (%d items)", cache.size());
			cache.clear();
		}
		MCPatcherUtils.log("opened %s %dx%d from %s",
			resource, image.getWidth(), image.getHeight(), (cached ? "cache" : getTexturePackName(texturePack))
		);
		if (!cached) {
			Integer i = expectedColumns.get(resource);
			if (i != null && image.getWidth() != i * TileSize.int_size) {
				image = resizeImage(image, i * TileSize.int_size);
			}
			if (useTextureCache) {
				lastTexturePack = texturePack;
				cache.put(resource, image);
			}
		}

		return image;
	}

	public static BufferedImage getResourceAsBufferedImage(String resource) throws IOException {
		return getResourceAsBufferedImage(getSelectedTexturePack(), resource);
	}

	public static int getTileSize(AbstractTexturePack texturePack) {
		int size = 0;
		for (Map.Entry<String, Integer> entry : expectedColumns.entrySet()) {
			InputStream is = null;
			try {
				is = getResourceAsStream(texturePack, entry.getKey());
				if (is != null) {
					BufferedImage bi = ImageIO.read(is);
					int newSize = bi.getWidth() / entry.getValue();
					MCPatcherUtils.log("  %s tile size is %d", entry.getKey(), newSize);
					size = Math.max(size, newSize);
				}
			} catch (Exception e) {
				e.printStackTrace();
			} finally {
				MCPatcherUtils.close(is);
			}
		}
		return size > 0 ? size : 16;
	}

	public static int getTileSize() {
		return getTileSize(getSelectedTexturePack());
	}

	public static boolean hasResource(AbstractTexturePack texturePack, String resource) {
		InputStream is = getResourceAsStream(texturePack, resource);
		boolean has = (is != null);
		MCPatcherUtils.close(is);
		return has;
	}

	public static boolean hasResource(String s) {
		return hasResource(getSelectedTexturePack(), s);
	}

	private static BufferedImage resizeImage(BufferedImage image, int width) {
		int height = image.getHeight() * width / image.getWidth();
		MCPatcherUtils.log("  resizing to %dx%d", width, height);
		BufferedImage newImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics2D = newImage.createGraphics();
		graphics2D.drawImage(image, 0, 0, width, height, null);
		return newImage;
	}

	public static Minecraft getMinecraft() {
		return Util.getMC();
	}
}
