package farn.texture_pack.impl;

import farn.texture_pack.screen.TexturePacksScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.ornithemc.osl.localization.impl.Locale;

public class ButtonImpl {

	public static void addButtonPauseScreen(Screen screen) {
		screen.buttons.add(new ButtonWidget(100, screen.width / 2 - 100, screen.height / 4 + 72, Locale.instance().getOrDefault("menu.mods", "Texture Pack")));
	}

	public static void addButtonTitleScreen(Screen screen) {
		ButtonWidget button = screen.buttons.get(2);
		button.message = Locale.instance().getOrDefault("menu.mods", "Texture Pack");
		button.active = true;
	}

	public static void clickButtonPauseScreen(Screen screen, ButtonWidget button) {
		if(button.id == 100) {
			screen.minecraft.openScreen(new TexturePacksScreen(screen));
		}
	}

	public static void clickButtonTitleScreen(Screen screen, ButtonWidget button) {
		if(button.id == 3) {
			screen.minecraft.openScreen(new TexturePacksScreen(screen));
		}
	}
}
