package io.github.niterux.mcpatcherfabric.mixin.hdtextures;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import com.pclewis.mcpatcher.mod.TextureUtils;
import com.pclewis.mcpatcher.mod.TileSize;
import io.github.niterux.mcpatcherfabric.hdtextures.ResizeTile;
import net.minecraft.client.render.platform.MemoryTracker;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.util.List;

@Mixin(value = TextureManager.class, priority = 1100)
public abstract class TextureManagerMixin implements ResizeTile {
	@Shadow
	private ByteBuffer imageBuffer;

	@Shadow
	private List<DynamicTexture> dynamicTextures;

	@Shadow
	private boolean blur;

	@Override
	public void mcpatcherfabric$setTileSize() {
		this.imageBuffer = MemoryTracker.createByteBuffer(TileSize.int_glBufferSize);
		TextureUtils.refreshTextureFX(this.dynamicTextures);
	}

	@Inject(method = "<init>", at = @At(value = "TAIL"))
	private void fieldFix(CallbackInfo info) {
		imageBuffer = MemoryTracker.createByteBuffer(TileSize.int_glBufferSize);
	}

	@ModifyArg(method = "load(Ljava/lang/String;)I", at = @At(value = "INVOKE", target = "Ljava/lang/Class;getResourceAsStream(Ljava/lang/String;)Ljava/io/InputStream;"), index = 0)
	private String mcpatcherGetResourceStringLoad(String path, @Share("resourcePath") LocalRef<String> resourcePath) {
		resourcePath.set(path);
		return path;
	}

	@WrapOperation(method = "load(Ljava/lang/String;)I", at = @At(value = "INVOKE", target = "Ljavax/imageio/ImageIO;read(Ljava/io/InputStream;)Ljava/awt/image/BufferedImage;"))
	private BufferedImage mcpatcherFixImageReadLoad(InputStream input, Operation<BufferedImage> original, @Share("resourcePath") LocalRef<String> resourcePath) throws IOException {
		return TextureUtils.getResourceAsBufferedImage(resourcePath.get(), input);
	}


	@ModifyArg(method = "reload()V", at = @At(value = "INVOKE", target = "Ljava/lang/Class;getResourceAsStream(Ljava/lang/String;)Ljava/io/InputStream;"), index = 0)
	private String mcpatcherGetResourceStringReload(String path, @Share("resourcePath") LocalRef<String> resourcePath) {
		resourcePath.set(path);
		return path;
	}

	@WrapOperation(method = "reload()V", at = @At(value = "INVOKE", target = "Ljavax/imageio/ImageIO;read(Ljava/io/InputStream;)Ljava/awt/image/BufferedImage;"))
	private BufferedImage mcpatcherFixImageReadReload(InputStream input, Operation<BufferedImage> original, @Share("resourcePath") LocalRef<String> resourcePath) throws IOException {
		return TextureUtils.getResourceAsBufferedImage(resourcePath.get(), input);
	}


	@WrapOperation(method="reload", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/texture/TextureManager;load(Ljava/awt/image/BufferedImage;I)V", ordinal = 1))
	public void mcpatcherFixBlurTexture(TextureManager instance, BufferedImage image, int id, Operation<Void> original, @Local(type=String.class) String resourcePath) {
		if(resourcePath.startsWith("%%")) {
			this.blur = true;
			original.call(instance, image, id);
			this.blur = false;
		} else {
			original.call(instance, image, id);
		}
	}

	@Inject(method = {"load(Ljava/awt/image/BufferedImage;I)V"}, at = @At(value = "INVOKE", target = "java/nio/ByteBuffer.clear ()Ljava/nio/Buffer;", shift = At.Shift.AFTER, ordinal = 0))
	private void resizeTextureBufferBind(CallbackInfo ci, @Local(ordinal = 0) byte[] byArray) {
		if (this.imageBuffer.capacity() != byArray.length) this.imageBuffer = MemoryTracker.createByteBuffer(byArray.length);
	}

	@Inject(method = "tick()V", at = @At(value = "INVOKE", target = "java/nio/ByteBuffer.clear ()Ljava/nio/Buffer;", shift = At.Shift.AFTER, ordinal = 0))
	private void resizeTextureBufferTick(CallbackInfo ci, @Local(ordinal = 0) DynamicTexture textureAtlas) {
		if (this.imageBuffer.capacity() != textureAtlas.pixels.length)
			this.imageBuffer = MemoryTracker.createByteBuffer(textureAtlas.pixels.length);
	}

	@WrapOperation(method = "addDynamicTexture", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z"))
	private boolean mcpatcherRegisterSprite(List<DynamicTexture> instance, Object sprite, Operation<Boolean> original) {
		TextureUtils.registerTextureFX(instance, (DynamicTexture) sprite);
		return true;
	}

	@WrapOperation(method = "addDynamicTexture", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/texture/DynamicTexture;tick()V"))
	private void mcpatcherRemoveSpriteTick(DynamicTexture instance, Operation<Void> original) {
	}

	@ModifyExpressionValue(method = "tick()V", at = {@At(value = "CONSTANT", args = "intValue=16", ordinal = 1), @At(value = "CONSTANT", args = "intValue=16", ordinal = 2), @At(value = "CONSTANT", args = "intValue=16", ordinal = 4), @At(value = "CONSTANT", args = "intValue=16", ordinal = 5), @At(value = "CONSTANT", args = "intValue=16", ordinal = 6), @At(value = "CONSTANT", args = "intValue=16", ordinal = 7), @At(value = "CONSTANT", args = "intValue=16", ordinal = 12), @At(value = "CONSTANT", args = "intValue=16", ordinal = 13)})
	private int mcpatcherUseProperTileSize(int original) {
		return TileSize.int_size;
	}
}
