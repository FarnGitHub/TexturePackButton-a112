package io.github.niterux.mcpatcherfabric.mixin.hdtextures;

import com.pclewis.mcpatcher.mod.TileSize;
import net.minecraft.client.render.texture.DynamicTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(DynamicTexture.class)
public class DynamicTextureMixin {
	@SuppressWarnings("unused")
	@Shadow
	public byte[] pixels = new byte[TileSize.int_numBytes];
}
