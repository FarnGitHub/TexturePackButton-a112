package farn.texture_pack.util;

import com.pclewis.mcpatcher.mod.TextureUtils;
import io.github.niterux.mcpatcherfabric.hdtextures.ResizeTile;
import net.minecraft.client.Minecraft;
import net.ornithemc.osl.lifecycle.api.client.MinecraftInstance;
import net.ornithemc.osl.resource.loader.api.resource.repository.ResourcePackRepository;
import net.ornithemc.osl.resource.loader.api.resource.repository.ResourcePackSummary;
import net.ornithemc.osl.resource.loader.impl.access.GameOptionsAccess;
import net.ornithemc.osl.resource.loader.impl.resource.manager.SimpleReloadableResourceManager;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

@SuppressWarnings("resource")
public class TexturePacks {

	public static Collection<ResourcePackSummary> getAvailablePacks() {
		return ResourcePackRepository.client().getAvailablePacks();
	}

	public static Collection<ResourcePackSummary> getSelectedPacks() {
		return ResourcePackRepository.client().getSelectedPacks();
	}

	public static InputStream getResource(String path) throws IOException {
		return SimpleReloadableResourceManager.client().getResource(path);
	}

	public static boolean hasResource(String path) {
		return SimpleReloadableResourceManager.client().hasResource(path);
	}

	public static int load(BufferedImage bufferedImage) {
		return MinecraftInstance.get().textureManager.load(bufferedImage);
	}

	public static int load(String path) {
		return MinecraftInstance.get().textureManager.load(path);
	}

	public static void mcpatcherReload() {
		Minecraft mc = MinecraftInstance.get();
		TextureUtils.setTileSize();
		((ResizeTile)mc.textureManager).mcpatcherfabric$setTileSize();
		TextureUtils.setFontRenderer(mc);
	}

	public static String getCurrent() {
		return ((GameOptionsAccess)MinecraftInstance.get().options).osl$resource_loader$getSkin();
	}

}
