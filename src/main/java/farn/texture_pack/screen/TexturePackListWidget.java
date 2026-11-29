package farn.texture_pack.screen;


import farn.texture_pack.util.TexturePackInfo;
import farn.texture_pack.util.TexturePacks;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.render.vertex.Tesselator;
import net.ornithemc.osl.resource.loader.api.resource.pack.ResourcePack;
import net.ornithemc.osl.resource.loader.api.resource.repository.ResourcePackRepository;
import net.ornithemc.osl.resource.loader.api.resource.repository.ResourcePackSummary;
import net.ornithemc.osl.resource.loader.impl.DefaultTexturePack;
import net.ornithemc.osl.resource.loader.impl.TexturePack;
import net.ornithemc.osl.resource.loader.impl.access.GameOptionsAccess;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class TexturePackListWidget {
	private int width;
	private int height;
	protected int minY;
	protected int maxY;
	private int maxX;
	private int minX;
	protected int entryHeight;
	private float mouseYStart = -2.0F;
	private float scrollSpeedMultiplier;
	private float scrollAmount;

	private Screen screen;
	public List<TexturePackInfo> packs = new ArrayList<>();
	public TexturePackInfo selected = null;

	private byte tick;

	public void init(Screen screen) {
		this.screen = screen;
		this.width = screen.width;
		this.height = screen.height;
		this.minY = 32;
		this.maxY = screen.height - 55 + 4;
		this.entryHeight = 36;
		this.minX = 0;
		this.maxX = screen.width;
		this.updateList();
	}

	private TexturePackInfo getTexturePack(int index) {
		return this.packs.get(index);
	}

	protected void entryClicked(int index) {
		this.setTexturePacks(getTexturePack(index));
		this.updateList();
	}

	protected boolean isEntrySelected(int index) {
		return this.selected == getTexturePack(index);
	}

	protected int getHeight() {
		return this.packs.size() * 36;
	}

	protected void renderBackground() {
		screen.renderBackground();
	}

	protected void renderEntry(int index, int x, int y, int height, Tesselator tesselator) {
		TexturePackInfo info = getTexturePack(index);
		info.bindIcon();
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		tesselator.begin();
		tesselator.color(16777215);
		tesselator.vertex(x, y + height, 0.0, 0.0, 1.0);
		tesselator.vertex(x + 32, y + height, 0.0, 1.0, 1.0);
		tesselator.vertex(x + 32, y, 0.0, 1.0, 0.0);
		tesselator.vertex(x, y, 0.0, 0.0, 0.0);
		tesselator.end();
		screen.drawString(screen.minecraft.textRenderer, info.name, x + 32 + 2, y + 1, 16777215);
		screen.drawString(screen.minecraft.textRenderer, info.descriptionLine1, x + 32 + 2, y + 12, 8421504);
		screen.drawString(screen.minecraft.textRenderer, info.descriptionLine2, x + 32 + 2, y + 12 + 10, 8421504);
	}

	public int getEntryAt(int x, int y) {
		int i = this.width / 2 - 110;
		int j = this.width / 2 + 110;
		int k = y - this.minY + (int)this.scrollAmount - 4;
		int l = k / this.entryHeight;
		return x >= i && x <= j && l >= 0 && k >= 0 && l < this.packs.size() ? l : -1;
	}

	/**
	 * prevents you from scrolling out too far
	 */
	private void capScrolling() {
		int i = this.getHeight() - (this.maxY - this.minY - 4);
		if (i < 0) {
			i /= 2;
		}

		if (this.scrollAmount < 0.0F) {
			this.scrollAmount = 0.0F;
		}

		if (this.scrollAmount > i) {
			this.scrollAmount = i;
		}
	}

	public void render(int mouseX, int mouseY) {
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_TEXTURE_BIT);
		this.renderBackground();
		int size = this.packs.size();
		int scrollXMin = this.width / 2 + 124;
		int scrollXMax = scrollXMin + 6;
		if (Mouse.isButtonDown(0)) {
			if (this.mouseYStart == -1.0F) {
				if (mouseY >= this.minY && mouseY <= this.maxY) {
					int entry = getEntryAt(mouseX, mouseY);
					if(entry != -1) {
						this.entryClicked(entry);
					}

					if (mouseX >= scrollXMin && mouseX <= scrollXMax) {
						this.scrollSpeedMultiplier = -1.0F;
						int u = this.getHeight() - (this.maxY - this.minY - 4);
						if (u < 1) {
							u = 1;
						}

						int x = (int)((float)((this.maxY - this.minY) * (this.maxY - this.minY)) / this.getHeight());
						if (x < 32) {
							x = 32;
						}

						if (x > this.maxY - this.minY - 8) {
							x = this.maxY - this.minY - 8;
						}

						this.scrollSpeedMultiplier = this.scrollSpeedMultiplier / ((float)(this.maxY - this.minY - x) / u);
					} else {
						this.scrollSpeedMultiplier = 1.0F;
					}

					this.mouseYStart = mouseY;
				} else {
					this.mouseYStart = -2.0F;
				}
			} else if (this.mouseYStart >= 0.0F) {
				this.scrollAmount = this.scrollAmount - (mouseY - this.mouseYStart) * this.scrollSpeedMultiplier;
				this.mouseYStart = mouseY;
			}
		} else {
			this.mouseYStart = -1.0F;
		}

		this.capScrolling();
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_FOG);
		Tesselator tesselator = Tesselator.INSTANCE;
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, screen.minecraft.textureManager.load("/dirt.png"));
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		tesselator.begin();
		tesselator.color(2105376);
		tesselator.vertex(this.minX, this.maxY, 0.0, this.minX / 32.0F, (this.maxY + (int)this.scrollAmount) / 32.0F);
		tesselator.vertex(this.maxX, this.maxY, 0.0, this.maxX / 32.0F, (this.maxY + (int)this.scrollAmount) / 32.0F);
		tesselator.vertex(this.maxX, this.minY, 0.0, this.maxX / 32.0F, (this.minY + (int)this.scrollAmount) / 32.0F);
		tesselator.vertex(this.minX, this.minY, 0.0, this.minX / 32.0F, (this.minY + (int)this.scrollAmount) / 32.0F);
		tesselator.end();
		int o = this.width / 2 - 92 - 16;
		int q = this.minY + 4 - (int)this.scrollAmount;

		for (int s = 0; s < size; s++) {
			int v = q + s * this.entryHeight;
			int y = this.entryHeight - 4;
			if (v <= this.maxY && v + y >= this.minY) {
				if (this.isEntrySelected(s)) {
					int a = this.width / 2 - 110;
					int c = this.width / 2 + 110;
					GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
					GL11.glDisable(GL11.GL_TEXTURE_2D);
					tesselator.begin();
					tesselator.color(8421504);
					tesselator.vertex(a, v + y + 2, 0.0, 0.0, 1.0);
					tesselator.vertex(c, v + y + 2, 0.0, 1.0, 1.0);
					tesselator.vertex(c, v - 2, 0.0, 1.0, 0.0);
					tesselator.vertex(a, v - 2, 0.0, 0.0, 0.0);
					tesselator.color(0);
					tesselator.vertex(a + 1, v + y + 1, 0.0, 0.0, 1.0);
					tesselator.vertex(c - 1, v + y + 1, 0.0, 1.0, 1.0);
					tesselator.vertex(c - 1, v - 1, 0.0, 1.0, 0.0);
					tesselator.vertex(a + 1, v - 1, 0.0, 0.0, 0.0);
					tesselator.end();
					GL11.glEnable(GL11.GL_TEXTURE_2D);
				}

				this.renderEntry(s, o, v, y, tesselator);
			}
		}

		GL11.glDisable(GL11.GL_DEPTH_TEST);
		this.renderHoleBackground(0, this.minY, 255, 255);
		this.renderHoleBackground(this.maxY, this.height, 255, 255);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		tesselator.begin();
		color(tesselator, 0, 0);
		tesselator.vertex(this.minX, this.minY + 4, 0.0, 0.0, 1.0);
		tesselator.vertex(this.maxX, this.minY + 4, 0.0, 1.0, 1.0);
		color(tesselator, 0, 255);
		tesselator.vertex(this.maxX, this.minY, 0.0, 1.0, 0.0);
		tesselator.vertex(this.minX, this.minY, 0.0, 0.0, 0.0);
		tesselator.end();
		tesselator.begin();
		color(tesselator, 0, 255);
		tesselator.vertex(this.minX, this.maxY, 0.0, 0.0, 1.0);
		tesselator.vertex(this.maxX, this.maxY, 0.0, 1.0, 1.0);
		color(tesselator, 0, 0);
		tesselator.vertex(this.maxX, this.maxY - 4, 0.0, 1.0, 0.0);
		tesselator.vertex(this.minX, this.maxY - 4, 0.0, 0.0, 0.0);
		tesselator.end();
		int maxScroll = this.getHeight() - (this.maxY - this.minY - 4);
		if (maxScroll > 0) {
			int z = (this.maxY - this.minY) * (this.maxY - this.minY) / this.getHeight();
			if (z < 32) {
				z = 32;
			}

			if (z > this.maxY - this.minY - 8) {
				z = this.maxY - this.minY - 8;
			}

			int b = (int)this.scrollAmount * (this.maxY - this.minY - z) / maxScroll + this.minY;
			if (b < this.minY) {
				b = this.minY;
			}

			tesselator.begin();
			color(tesselator, 0, 255);
			tesselator.vertex(scrollXMin, this.maxY, 0.0, 0.0, 1.0);
			tesselator.vertex(scrollXMax, this.maxY, 0.0, 1.0, 1.0);
			tesselator.vertex(scrollXMax, this.minY, 0.0, 1.0, 0.0);
			tesselator.vertex(scrollXMin, this.minY, 0.0, 0.0, 0.0);
			tesselator.end();
			tesselator.begin();
			color(tesselator, 8421504, 255);
			tesselator.vertex(scrollXMin, b + z, 0.0, 0.0, 1.0);
			tesselator.vertex(scrollXMax, b + z, 0.0, 1.0, 1.0);
			tesselator.vertex(scrollXMax, b, 0.0, 1.0, 0.0);
			tesselator.vertex(scrollXMin, b, 0.0, 0.0, 0.0);
			tesselator.end();
			tesselator.begin();
			color(tesselator, 12632256, 255);
			tesselator.vertex(scrollXMin, b + z - 1, 0.0, 0.0, 1.0);
			tesselator.vertex(scrollXMax - 1, b + z - 1, 0.0, 1.0, 1.0);
			tesselator.vertex(scrollXMax - 1, b, 0.0, 1.0, 0.0);
			tesselator.vertex(scrollXMin, b, 0.0, 0.0, 0.0);
			tesselator.end();
		}

		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glPopAttrib();
	}

	@SuppressWarnings("SameParameterValue")
	private void renderHoleBackground(int top, int bottom, int topAlpha, int bottomAlpha) {
		Tesselator tesselator = Tesselator.INSTANCE;
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, screen.minecraft.textureManager.load("/dirt.png"));
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		float f = 32.0F;
		tesselator.begin();
		color(tesselator, 4210752, bottomAlpha);
		tesselator.vertex(0.0, bottom, 0.0, 0.0, bottom / f);
		tesselator.vertex(this.width, bottom, 0.0, this.width / f, bottom / f);
		color(tesselator, 4210752, topAlpha);
		tesselator.vertex(this.width, top, 0.0, this.width / f, top / f);
		tesselator.vertex(0.0, top, 0.0, 0.0, top / f);
		tesselator.end();
	}

	public void color(Tesselator tess, int rgb, int a) {
		int i = rgb >> 16 & 0xFF;
		int j = rgb >> 8 & 0xFF;
		int k = rgb & 0xFF;
		tess.color(i, j, k, a);
	}

	public void updateList() {
		this.selected = null;
		List<TexturePackInfo> tempList = new ArrayList<>();
		TexturePackInfo defPack = null;
		for(ResourcePackSummary summary : TexturePacks.getAvailablePacks()) {
			try(ResourcePack pack = summary.open()) {
				if(pack instanceof TexturePack) {
					TexturePackInfo info = new TexturePackInfo(summary.getId(), (TexturePack) pack);
					tempList.add(info);
					if(pack instanceof DefaultTexturePack) {
						defPack = info;
					} else if(TexturePacks.getSelectedPacks().contains(summary)) {
						this.selected = info;
					}
				}
			}
		}

		packs = tempList;

		if(this.selected == null) {
			this.selected = defPack;
		}
	}

	private void setTexturePacks(TexturePackInfo info) {
		((GameOptionsAccess)screen.minecraft.options).osl$resource_loader$setSkin(info.name);
		screen.minecraft.options.save();
		ResourcePackRepository.client().setSelectedPacks(Collections.singleton(info.id));
		screen.minecraft.reloadResources();
	}

	public void tick() {
		if(++tick % 20 == 0) this.updateList();
	}
}
