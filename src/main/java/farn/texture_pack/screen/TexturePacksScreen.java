package farn.texture_pack.screen;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.OptionButtonWidget;
import net.ornithemc.osl.localization.impl.Locale;
import org.lwjgl.Sys;

public class TexturePacksScreen extends Screen {
	protected Screen parent;

	private final TexturePackListWidget list = new TexturePackListWidget();

	private String TITLE = "Select Texture Pack";
	private String PLACE_HERE = "(Place texture pack files here)";

	public TexturePacksScreen(Screen parent) {
		this.parent = parent;
	}

	@Override
	public void init() {
		this.buttons.clear();
		Locale locale = Locale.instance();
		String OPEN_FOLDER = locale.getOrDefault("texturePack.openFolder", "Open texture pack folder");
		String DONE = locale.getOrDefault("texturePack.done", "Done");
		this.TITLE = locale.getOrDefault("texturePack.title", "Select Texture Pack");
		this.PLACE_HERE = locale.getOrDefault("texturePack.done", "(Place texture pack files here)");
		this.list.init(this);
		this.buttons.add(new OptionButtonWidget(5, this.width / 2 - 154, this.height - 48, OPEN_FOLDER));
		this.buttons.add(new OptionButtonWidget(6, this.width / 2 + 4, this.height - 48, DONE));
	}

	@Override
	protected void buttonClicked(ButtonWidget button) {
		if (button.active) {
			if (button.id == 5) {
				Path dir = FabricLoader.getInstance().getGameDir().resolve("texturepacks");
				try {
					Desktop.getDesktop().open(dir.toFile());
				} catch (IOException ignored) {
					Sys.openURL("file://" + dir.toAbsolutePath());
				}
			} else if (button.id == 6) {
				this.minecraft.openScreen(this.parent);
			}
		}
	}

	@Override
	public void render(int mouseX, int mouseY, float tickDelta) {
		this.list.render(mouseX, mouseY);
		this.drawCenteredString(this.textRenderer, this.TITLE, this.width / 2, 16, 16777215);
		this.drawCenteredString(this.textRenderer, this.PLACE_HERE, this.width / 2 - 77, this.height - 26, 8421504);
		super.render(mouseX, mouseY, tickDelta);
	}

	@Override
	public void tick() {
		this.list.tick();
		super.tick();
	}

	@Override
	public void removed() {
		this.minecraft.reloadResources();
	}
}
