package io.github.niterux.mcpatcherfabric.mixin.hdtextures;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.pclewis.mcpatcher.mod.TileSize;
import net.minecraft.client.render.ItemInHandRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin(ItemInHandRenderer.class)
public class HeldItemRendererMixin {
	@ModifyExpressionValue(method = "render", at = {@At(value = "CONSTANT", args = "intValue=16", ordinal = 1), @At(value = "CONSTANT", args = "intValue=16", ordinal = 3), @At(value = "CONSTANT", args = "intValue=16", ordinal = 6), @At(value = "CONSTANT", args = "intValue=16", ordinal = 8)}, slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;getSprite()I")))
	private int fixVertexInts(int original){
		return TileSize.int_size;
	}
	@ModifyExpressionValue(method = "render", at = @At(value = "CONSTANT", args = "floatValue=256.0f"))
	private float fixVertexFloatSize16(float original){
		return TileSize.float_size16;
	}
	@ModifyExpressionValue(method = "render", at = {@At(value = "CONSTANT", args = "intValue=16", ordinal = 4),@At(value = "CONSTANT", args = "intValue=16", ordinal = 9)})
	private int fixBleeding(int original){
		return TileSize.int_size;
	}

	@ModifyExpressionValue(method = "render", at = @At(value = "CONSTANT", args = "intValue=16"), slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/vertex/Tesselator;normal(FFF)V", ordinal = 2)))
	private int fixPixelLoop(int original){
		return TileSize.int_size;
	}
	@ModifyExpressionValue(method = "render", at = @At(value = "CONSTANT", args = "floatValue=16.0f"), slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/vertex/Tesselator;normal(FFF)V", ordinal = 2)))
	private float fixPixelLoopFloatSize(float original){
		return TileSize.float_size;
	}
	@ModifyExpressionValue(method = "render", at = @At(value = "CONSTANT", args = "floatValue=0.001953125f"), slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/vertex/Tesselator;normal(FFF)V", ordinal = 2)))
	private float fixPixelLoopTexNudge(float original){
		return TileSize.float_texNudge;
	}
	@ModifyExpressionValue(method = "render", at = @At(value = "CONSTANT", args = "floatValue=0.0625f"), slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/vertex/Tesselator;normal(FFF)V", ordinal = 2)))
	private float fixPixelLoopReciprocal(float original){
		return TileSize.float_reciprocal;
	}

}
