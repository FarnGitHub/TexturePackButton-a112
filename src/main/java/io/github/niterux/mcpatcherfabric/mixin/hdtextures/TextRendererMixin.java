package io.github.niterux.mcpatcherfabric.mixin.hdtextures;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.pclewis.mcpatcher.mod.TextureUtils;
import farn.texture_pack.util.TexturePacks;
import net.minecraft.client.options.GameOptions;
import net.minecraft.client.render.TextRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

@Mixin(TextRenderer.class)
public class TextRendererMixin {

	@WrapOperation(method = "<init>", at = @At(value = "INVOKE", target = "Ljavax/imageio/ImageIO;read(Ljava/io/InputStream;)Ljava/awt/image/BufferedImage;"))
	private BufferedImage useCachedFontImage(InputStream input, Operation<BufferedImage> original, GameOptions options, String fontPath) throws IOException {
		return TextureUtils.getResourceAsBufferedImage(fontPath);
	}

}


