package farn.texture_pack.mixin;

import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import farn.texture_pack.impl.ButtonImpl;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin extends Screen {

	@Inject(method="init", at = @At("TAIL"))
	public void texturepack$init(CallbackInfo ci) {
		ButtonImpl.addButtonTitleScreen(this);
	}

	@Inject(method = "buttonClicked", at = @At("TAIL"))
	public void texturepack$buttonClicked(ButtonWidget button, CallbackInfo ci) {
		ButtonImpl.clickButtonTitleScreen(this, button);
	}
}
