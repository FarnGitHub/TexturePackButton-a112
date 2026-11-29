package farn.texture_pack.mixin;

import farn.texture_pack.impl.ButtonImpl;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.menu.GameMenuScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameMenuScreen.class)
public class PauseScreenMixin extends Screen {

	@Inject(method = "init", at = @At("TAIL"))
	public void texturepack$init(CallbackInfo ci) {
		ButtonImpl.addButtonPauseScreen(this);
	}

	@Inject(method = "buttonClicked", at = @At("TAIL"))
	public void texturepack$buttonClicked(ButtonWidget button, CallbackInfo ci) {
		ButtonImpl.clickButtonPauseScreen(this, button);
	}
}
