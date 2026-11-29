package io.github.niterux.mcpatcherfabric.mixin.hdtextures;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import farn.texture_pack.util.TexturePacks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.texture.DynamicTexture;
import net.minecraft.client.render.texture.TextureManager;
import net.ornithemc.osl.resource.loader.api.client.ClientResourceLoaderEvents;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Minecraft.class, priority = 900)
public class MinecraftMixin {

	@Inject(method = "init()V", at = @At(value = "FIELD", target = "Lnet/minecraft/client/Minecraft;textureManager:Lnet/minecraft/client/render/texture/TextureManager;", opcode = Opcodes.PUTFIELD))
	public void beforeTextureManager(CallbackInfo info) {
		ClientResourceLoaderEvents.END_RESOURCE_RELOAD.register((manager, context) -> TexturePacks.mcpatcherReload());
	}

	@WrapOperation(method = "init()V", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/texture/TextureManager;addDynamicTexture(Lnet/minecraft/client/render/texture/DynamicTexture;)V"))
	private void cancelAddSprite(TextureManager instance, DynamicTexture texture, Operation<Void> original) {
	}
}
