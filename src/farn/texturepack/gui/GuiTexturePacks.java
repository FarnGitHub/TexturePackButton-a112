package farn.texturepack.gui;

import java.util.List;

import farn.texturepack.TexturePackManager;
import farn.texturepack.packs.AbstractTexturePack;
import net.minecraft.src.GuiButton;
import net.minecraft.src.GuiScreen;
import net.minecraft.src.GuiSmallButton;
import net.minecraft.src.Tessellator;
import org.lwjgl.Sys;
import org.lwjgl.opengl.GL11;

public class GuiTexturePacks extends GuiScreen {
	protected GuiScreen parent;
	private int tick = -1;
	private GuiTexturePackSlots slots;

	public GuiTexturePacks(GuiScreen parent) {
		this.parent = parent;
	}

	@SuppressWarnings("unchecked")
    public void initGui() {
		this.controlList.add(new GuiSmallButton(5, this.width / 2 - 154, this.height - 48, "Open texture pack folder"));
		this.controlList.add(new GuiSmallButton(6, this.width / 2 + 4, this.height - 48, "Done"));
		TexturePackManager.INSTANCE.updateAvaliableTexturePacks();
		this.slots = new GuiTexturePackSlots();
		this.slots.registerScrollButtons(7, 8);
	}

	public void onGuiClosed() {
		super.onGuiClosed();
	}

	protected void actionPerformed(GuiButton button) {
		if(button.enabled) {
			if(button.id == 5) {
				Sys.openURL("file://" + TexturePackManager.INSTANCE.directory.getAbsolutePath());
			} else if(button.id == 6) {
				this.mc.renderEngine.refreshTextures();
				this.mc.displayGuiScreen(this.parent);
			} else {
				this.slots.actionPerformed(button);
			}
		}

	}

	public void drawScreen(int x, int y, float tick) {
		this.slots.drawScreen(x, y, tick);
		if(this.tick <= 0) {
			TexturePackManager.INSTANCE.updateAvaliableTexturePacks();
			this.tick += 20;
		}

		this.drawCenteredString(this.fontRenderer, "Select Texture Pack", this.width / 2, 16, 16777215);
		this.drawCenteredString(this.fontRenderer, "(Place texture pack files here)", this.width / 2 - 77, this.height - 26, 8421504);
		super.drawScreen(x, y, tick);
	}

	public void updateScreen() {
		super.updateScreen();
		--this.tick;
	}

	class GuiTexturePackSlots extends GuiSlot {

		public GuiTexturePackSlots() {
			super(GuiTexturePacks.this.mc, GuiTexturePacks.this.width, GuiTexturePacks.this.height, 32, GuiTexturePacks.this.height - 55 + 4, 36);
		}

		protected int getSize() {
			return getPacks().size();
		}

		protected void elementClicked(int index, boolean var2) {
			TexturePackManager.INSTANCE.setTexturePack(getPacks().get(index));
			GuiTexturePacks.this.mc.renderEngine.refreshTextures();
		}

		protected boolean isSelected(int index) {
			return TexturePackManager.INSTANCE.current == getPacks().get(index);
		}

		protected int getContentHeight() {
			return this.getSize() * 36;
		}

		protected void drawBackground() {
			GuiTexturePacks.this.drawDefaultBackground();
		}

		protected void drawSlot(int index, int x, int y, int z, Tessellator tess) {
			AbstractTexturePack pack = TexturePackManager.INSTANCE.availableTexturePacks().get(index);
			pack.bindIcon(GuiTexturePacks.this.mc);
			GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
			tess.startDrawingQuads();
			tess.setColorOpaque_I(16777215);
			tess.addVertexWithUV(x, y + z, 0.0D, 0.0D, 1.0D);
			tess.addVertexWithUV(x + 32, y + z, 0.0D, 1.0D, 1.0D);
			tess.addVertexWithUV(x + 32, y, 0.0D, 1.0D, 0.0D);
			tess.addVertexWithUV(x, y, 0.0D, 0.0D, 0.0D);
			tess.draw();
			GuiTexturePacks.this.drawString(GuiTexturePacks.this.mc.fontRenderer, pack.name, x + 32 + 2, y + 1, 16777215);
			GuiTexturePacks.this.drawString(GuiTexturePacks.this.mc.fontRenderer, pack.descriptionLine1, x + 32 + 2, y + 12, 8421504);
			GuiTexturePacks.this.drawString(GuiTexturePacks.this.mc.fontRenderer, pack.descriptionLine2, x + 32 + 2, y + 12 + 10, 8421504);
		}

		private List<AbstractTexturePack> getPacks() {
			return TexturePackManager.INSTANCE.availableTexturePacks();
		}
	}
}
