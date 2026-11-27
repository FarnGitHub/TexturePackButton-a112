package farn.texturepack.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.src.GuiButton;
import net.minecraft.src.Tessellator;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

@SuppressWarnings("unused")
public abstract class GuiSlot {
	private final Minecraft mc;
	private final int width;
	private final int height;
	protected final int top;
	protected final int bottom;
	private final int right;
	private final int left;
	protected final int posZ;
	private int scrollUpButtonID;
	private int scrollDownButtonID;
	private float initialClickY = -2.0F;
	private float scrollMultiplier;
	private float amountScrolled;
	private int selectedElement = -1;
	private long lastClicked = 0L;
	private boolean field_25123_p = true;
	private boolean field_27262_q;
	private int field_27261_r;

	public GuiSlot(Minecraft var1, int var2, int var3, int var4, int var5, int var6) {
		this.mc = var1;
		this.width = var2;
		this.height = var3;
		this.top = var4;
		this.bottom = var5;
		this.posZ = var6;
		this.left = 0;
		this.right = var2;
	}

	public void func_27258_a(boolean var1) {
		this.field_25123_p = var1;
	}

	protected void func_27259_a(boolean var1, int var2) {
		this.field_27262_q = var1;
		this.field_27261_r = var2;
		if(!var1) {
			this.field_27261_r = 0;
		}

	}

	protected abstract int getSize();

	protected abstract void elementClicked(int var1, boolean var2);

	protected abstract boolean isSelected(int var1);

	protected int getContentHeight() {
		return this.getSize() * this.posZ + this.field_27261_r;
	}

	protected abstract void drawBackground();

	protected abstract void drawSlot(int var1, int var2, int var3, int var4, Tessellator var5);

	protected void func_27260_a(int var1, int var2, Tessellator var3) {
	}

	protected void func_27255_a(int var1, int var2) {
	}

	protected void func_27257_b(int var1, int var2) {
	}

	public int func_27256_c(int var1, int var2) {
		int var3 = this.width / 2 - 110;
		int var4 = this.width / 2 + 110;
		int var5 = var2 - this.top - this.field_27261_r + (int)this.amountScrolled - 4;
		int var6 = var5 / this.posZ;
		return var1 >= var3 && var1 <= var4 && var6 >= 0 && var5 >= 0 && var6 < this.getSize() ? var6 : -1;
	}

	public void registerScrollButtons(int var2, int var3) {
		this.scrollUpButtonID = var2;
		this.scrollDownButtonID = var3;
	}

	private void bindAmountScrolled() {
		int var1 = this.getContentHeight() - (this.bottom - this.top - 4);
		if(var1 < 0) {
			var1 /= 2;
		}

		if(this.amountScrolled < 0.0F) {
			this.amountScrolled = 0.0F;
		}

		if(this.amountScrolled > (float)var1) {
			this.amountScrolled = (float)var1;
		}

	}

	public void actionPerformed(GuiButton var1) {
		if(var1.enabled) {
			if(var1.id == this.scrollUpButtonID) {
				this.amountScrolled -= (float)(this.posZ * 2 / 3);
				this.initialClickY = -2.0F;
				this.bindAmountScrolled();
			} else if(var1.id == this.scrollDownButtonID) {
				this.amountScrolled += (float)(this.posZ * 2 / 3);
				this.initialClickY = -2.0F;
				this.bindAmountScrolled();
			}
		}

	}

	public void drawScreen(int var1, int var2, float var3) {
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_TEXTURE_BIT);
		this.drawBackground();
		int var4 = this.getSize();
		int var5 = this.width / 2 + 124;
		int var6 = var5 + 6;
		int var7;
		int var8;
		int var9;
		int var10;
		int var11;
		if(Mouse.isButtonDown(0)) {
			if(this.initialClickY == -1.0F) {
				boolean var12 = true;
				if(var2 >= this.top && var2 <= this.bottom) {
					int var13 = this.width / 2 - 110;
					var7 = this.width / 2 + 110;
					var8 = var2 - this.top - this.field_27261_r + (int)this.amountScrolled - 4;
					var9 = var8 / this.posZ;
					if(var1 >= var13 && var1 <= var7 && var9 >= 0 && var8 >= 0 && var9 < var4) {
						boolean var14 = var9 == this.selectedElement && System.currentTimeMillis() - this.lastClicked < 250L;
						this.elementClicked(var9, var14);
						this.selectedElement = var9;
						this.lastClicked = System.currentTimeMillis();
					} else if(var1 >= var13 && var1 <= var7 && var8 < 0) {
						this.func_27255_a(var1 - var13, var2 - this.top + (int)this.amountScrolled - 4);
						var12 = false;
					}

					if(var1 >= var5 && var1 <= var6) {
						this.scrollMultiplier = -1.0F;
						var11 = this.getContentHeight() - (this.bottom - this.top - 4);
						if(var11 < 1) {
							var11 = 1;
						}

						var10 = (int)((float)((this.bottom - this.top) * (this.bottom - this.top)) / (float)this.getContentHeight());
						if(var10 < 32) {
							var10 = 32;
						}

						if(var10 > this.bottom - this.top - 8) {
							var10 = this.bottom - this.top - 8;
						}

						this.scrollMultiplier /= (float)(this.bottom - this.top - var10) / (float)var11;
					} else {
						this.scrollMultiplier = 1.0F;
					}

					if(var12) {
						this.initialClickY = (float)var2;
					} else {
						this.initialClickY = -2.0F;
					}
				} else {
					this.initialClickY = -2.0F;
				}
			} else if(this.initialClickY >= 0.0F) {
				this.amountScrolled -= ((float)var2 - this.initialClickY) * this.scrollMultiplier;
				this.initialClickY = (float)var2;
			}
		} else {
			this.initialClickY = -1.0F;
		}

		this.bindAmountScrolled();
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_FOG);
		Tessellator var16 = Tessellator.instance;
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, this.mc.renderEngine.getTexture("/dirt.png"));
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		float var17 = 32.0F;
		var16.startDrawingQuads();
		var16.setColorOpaque_I(2105376);
		var16.addVertexWithUV(this.left, this.bottom, 0.0D, (float)this.left / var17, (float)(this.bottom + (int)this.amountScrolled) / var17);
		var16.addVertexWithUV(this.right, this.bottom, 0.0D, (float)this.right / var17, (float)(this.bottom + (int)this.amountScrolled) / var17);
		var16.addVertexWithUV(this.right, this.top, 0.0D, (float)this.right / var17, (float)(this.top + (int)this.amountScrolled) / var17);
		var16.addVertexWithUV(this.left, this.top, 0.0D, (float)this.left / var17, (float)(this.top + (int)this.amountScrolled) / var17);
		var16.draw();
		var7 = this.width / 2 - 92 - 16;
		var8 = this.top + 4 - (int)this.amountScrolled;
		if(this.field_27262_q) {
			this.func_27260_a(var7, var8, var16);
		}

		int var18;
		for(var9 = 0; var9 < var4; ++var9) {
			var11 = var8 + var9 * this.posZ + this.field_27261_r;
			var10 = this.posZ - 4;
			if(var11 <= this.bottom && var11 + var10 >= this.top) {
				if(this.field_25123_p && this.isSelected(var9)) {
					var18 = this.width / 2 - 110;
					int var15 = this.width / 2 + 110;
					GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
					GL11.glDisable(GL11.GL_TEXTURE_2D);
					var16.startDrawingQuads();
					var16.setColorOpaque_I(8421504);
					var16.addVertexWithUV(var18, var11 + var10 + 2, 0.0D, 0.0D, 1.0D);
					var16.addVertexWithUV(var15, var11 + var10 + 2, 0.0D, 1.0D, 1.0D);
					var16.addVertexWithUV(var15, var11 - 2, 0.0D, 1.0D, 0.0D);
					var16.addVertexWithUV(var18, var11 - 2, 0.0D, 0.0D, 0.0D);
					var16.setColorOpaque_I(0);
					var16.addVertexWithUV(var18 + 1, var11 + var10 + 1, 0.0D, 0.0D, 1.0D);
					var16.addVertexWithUV(var15 - 1, var11 + var10 + 1, 0.0D, 1.0D, 1.0D);
					var16.addVertexWithUV(var15 - 1, var11 - 1, 0.0D, 1.0D, 0.0D);
					var16.addVertexWithUV(var18 + 1, var11 - 1, 0.0D, 0.0D, 0.0D);
					var16.draw();
					GL11.glEnable(GL11.GL_TEXTURE_2D);
				}

				this.drawSlot(var9, var7, var11, var10, var16);
			}
		}

		GL11.glDisable(GL11.GL_DEPTH_TEST);
		byte var19 = 4;
		this.overlayBackground(0, this.top, 255, 255);
		this.overlayBackground(this.bottom, this.height, 255, 255);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glShadeModel(GL11.GL_SMOOTH);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		var16.startDrawingQuads();
		this.setColorRGBA_I(var16, 0, 0);
		var16.addVertexWithUV(this.left, this.top + var19, 0.0D, 0.0D, 1.0D);
		var16.addVertexWithUV(this.right, this.top + var19, 0.0D, 1.0D, 1.0D);
		this.setColorRGBA_I(var16, 0, 255);
		var16.addVertexWithUV(this.right, this.top, 0.0D, 1.0D, 0.0D);
		var16.addVertexWithUV(this.left, this.top, 0.0D, 0.0D, 0.0D);
		var16.draw();
		var16.startDrawingQuads();
		this.setColorRGBA_I(var16, 0, 255);
		var16.addVertexWithUV(this.left, this.bottom, 0.0D, 0.0D, 1.0D);
		var16.addVertexWithUV(this.right, this.bottom, 0.0D, 1.0D, 1.0D);
		this.setColorRGBA_I(var16, 0, 0);
		var16.addVertexWithUV(this.right, this.bottom - var19, 0.0D, 1.0D, 0.0D);
		var16.addVertexWithUV(this.left, this.bottom - var19, 0.0D, 0.0D, 0.0D);
		var16.draw();
		var11 = this.getContentHeight() - (this.bottom - this.top - 4);
		if(var11 > 0) {
			var10 = (this.bottom - this.top) * (this.bottom - this.top) / this.getContentHeight();
			if(var10 < 32) {
				var10 = 32;
			}

			if(var10 > this.bottom - this.top - 8) {
				var10 = this.bottom - this.top - 8;
			}

			var18 = (int)this.amountScrolled * (this.bottom - this.top - var10) / var11 + this.top;
			if(var18 < this.top) {
				var18 = this.top;
			}

			var16.startDrawingQuads();
			this.setColorRGBA_I(var16, 0, 255);
			var16.addVertexWithUV(var5, this.bottom, 0.0D, 0.0D, 1.0D);
			var16.addVertexWithUV(var6, this.bottom, 0.0D, 1.0D, 1.0D);
			var16.addVertexWithUV(var6, this.top, 0.0D, 1.0D, 0.0D);
			var16.addVertexWithUV(var5, this.top, 0.0D, 0.0D, 0.0D);
			var16.draw();
			var16.startDrawingQuads();
			this.setColorRGBA_I(var16, 8421504, 255);
			var16.addVertexWithUV(var5, var18 + var10, 0.0D, 0.0D, 1.0D);
			var16.addVertexWithUV(var6, var18 + var10, 0.0D, 1.0D, 1.0D);
			var16.addVertexWithUV(var6, var18, 0.0D, 1.0D, 0.0D);
			var16.addVertexWithUV(var5, var18, 0.0D, 0.0D, 0.0D);
			var16.draw();
			var16.startDrawingQuads();
			this.setColorRGBA_I(var16, 12632256, 255);
			var16.addVertexWithUV(var5, var18 + var10 - 1, 0.0D, 0.0D, 1.0D);
			var16.addVertexWithUV(var6 - 1, var18 + var10 - 1, 0.0D, 1.0D, 1.0D);
			var16.addVertexWithUV(var6 - 1, var18, 0.0D, 1.0D, 0.0D);
			var16.addVertexWithUV(var5, var18, 0.0D, 0.0D, 0.0D);
			var16.draw();
		}

		this.func_27257_b(var1, var2);
		GL11.glEnable(GL11.GL_TEXTURE_2D);
		GL11.glShadeModel(GL11.GL_FLAT);
		GL11.glEnable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glPopAttrib();
	}

	@SuppressWarnings("SameParameterValue")
    private void overlayBackground(int var1, int var2, int var3, int var4) {
		Tessellator var5 = Tessellator.instance;
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, this.mc.renderEngine.getTexture("/dirt.png"));
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		float var6 = 32.0F;
		var5.startDrawingQuads();
		this.setColorRGBA_I(var5, 4210752, var4);
		var5.addVertexWithUV(0.0D, var2, 0.0D, 0.0D, (float)var2 / var6);
		var5.addVertexWithUV(this.width, var2, 0.0D, (float)this.width / var6, (float)var2 / var6);
		this.setColorRGBA_I(var5, 4210752, var3);
		var5.addVertexWithUV(this.width, var1, 0.0D, (float)this.width / var6, (float)var1 / var6);
		var5.addVertexWithUV(0.0D, var1, 0.0D, 0.0D, (float)var1 / var6);
		var5.draw();
	}

	public void setColorRGBA_I(Tessellator tess, int i1, int i2) {
		int i3 = i1 >> 16 & 255;
		int i4 = i1 >> 8 & 255;
		int i5 = i1 & 255;
		tess.setColorRGBA(i3, i4, i5, i2);
	}
}
