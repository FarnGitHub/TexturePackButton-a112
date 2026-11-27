package net.minecraft.src;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.IntBuffer;

import com.pclewis.mcpatcher.mod.TextureUtils;
import org.lwjgl.opengl.GL11;

public class FontRenderer {
	private int[] charWidth = new int[256];
	public int fontTextureName = 0;
	private int fontDisplayLists;
	private IntBuffer buffer = GLAllocation.createDirectIntBuffer(1024);

	public FontRenderer(GameSettings var1, String var2, RenderEngine var3) {
		this.initialize(var1, var2, var3);
	}

	public void drawStringWithShadow(String var1, int var2, int var3, int var4) {
		this.renderString(var1, var2 + 1, var3 + 1, var4, true);
		this.drawString(var1, var2, var3, var4);
	}

	public void drawString(String var1, int var2, int var3, int var4) {
		this.renderString(var1, var2, var3, var4, false);
	}

	public void renderString(String var1, int var2, int var3, int var4, boolean var5) {
		if(var1 != null) {
			int var6;
			if(var5) {
				var6 = var4 & -16777216;
				var4 = (var4 & 16579836) >> 2;
				var4 += var6;
			}

			GL11.glBindTexture(GL11.GL_TEXTURE_2D, this.fontTextureName);
			float var10 = (float)(var4 >> 16 & 255) / 255.0F;
			float var7 = (float)(var4 >> 8 & 255) / 255.0F;
			float var8 = (float)(var4 & 255) / 255.0F;
			float var9 = (float)(var4 >> 24 & 255) / 255.0F;
			if(var9 == 0.0F) {
				var9 = 1.0F;
			}

			GL11.glColor4f(var10, var7, var8, var9);
			this.buffer.clear();
			GL11.glPushMatrix();
			GL11.glTranslatef((float)var2, (float)var3, 0.0F);

			for(var6 = 0; var6 < var1.length(); ++var6) {
				int var11;
				for(; var1.charAt(var6) == 167 && var1.length() > var6 + 1; var6 += 2) {
					var11 = "0123456789abcdef".indexOf(var1.toLowerCase().charAt(var6 + 1));
					if(var11 < 0 || var11 > 15) {
						var11 = 15;
					}

					this.buffer.put(this.fontDisplayLists + 256 + var11 + (var5 ? 16 : 0));
					if(this.buffer.remaining() == 0) {
						this.buffer.flip();
						GL11.glCallLists(this.buffer);
						this.buffer.clear();
					}
				}

				var11 = " !\"#$%&\'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_\'abcdefghijklmnopqrstuvwxyz{|}~\u2302\u00c7\u00fc\u00e9\u00e2\u00e4\u00e0\u00e5\u00e7\u00ea\u00eb\u00e8\u00ef\u00ee\u00ec\u00c4\u00c5\u00c9\u00e6\u00c6\u00f4\u00f6\u00f2\u00fb\u00f9\u00ff\u00d6\u00dc\u00f8\u00a3\u00d8\u00d7\u0192\u00e1\u00ed\u00f3\u00fa\u00f1\u00d1\u00aa\u00ba\u00bf\u00ae\u00ac\u00bd\u00bc\u00a1\u00ab\u00bb".indexOf(var1.charAt(var6));
				if(var11 >= 0) {
					this.buffer.put(this.fontDisplayLists + var11 + 32);
				}

				if(this.buffer.remaining() == 0) {
					this.buffer.flip();
					GL11.glCallLists(this.buffer);
					this.buffer.clear();
				}
			}

			this.buffer.flip();
			GL11.glCallLists(this.buffer);
			GL11.glPopMatrix();
		}
	}

	public int getStringWidth(String var1) {
		if(var1 == null) {
			return 0;
		} else {
			int var2 = 0;

			for(int var3 = 0; var3 < var1.length(); ++var3) {
				if(var1.charAt(var3) == 167) {
					++var3;
				} else {
					int var4 = " !\"#$%&\'()*+,-./0123456789:;<=>?@ABCDEFGHIJKLMNOPQRSTUVWXYZ[\\]^_\'abcdefghijklmnopqrstuvwxyz{|}~\u2302\u00c7\u00fc\u00e9\u00e2\u00e4\u00e0\u00e5\u00e7\u00ea\u00eb\u00e8\u00ef\u00ee\u00ec\u00c4\u00c5\u00c9\u00e6\u00c6\u00f4\u00f6\u00f2\u00fb\u00f9\u00ff\u00d6\u00dc\u00f8\u00a3\u00d8\u00d7\u0192\u00e1\u00ed\u00f3\u00fa\u00f1\u00d1\u00aa\u00ba\u00bf\u00ae\u00ac\u00bd\u00bc\u00a1\u00ab\u00bb".indexOf(var1.charAt(var3));
					if(var4 >= 0) {
						var2 += this.charWidth[var4 + 32];
					}
				}
			}

			return var2;
		}
	}

	public void initialize(GameSettings gameSettings1, String string2, RenderEngine renderEngine3) {
		this.charWidth = new int[256];
		this.fontTextureName = 0;
		this.buffer = GLAllocation.createDirectIntBuffer(1024);

		BufferedImage bufferedImage4;
		try {
			bufferedImage4 = TextureUtils.getResourceAsBufferedImage(string2);
		} catch (IOException iOException18) {
			throw new RuntimeException(iOException18);
		}

		int i5 = bufferedImage4.getWidth();
		int i6 = bufferedImage4.getHeight();
		int[] i7 = new int[i5 * i6];
		bufferedImage4.getRGB(0, 0, i5, i6, i7, 0, i5);

		int i9;
		int i10;
		int i11;
		int i12;
		int i15;
		int i16;
		for(int i8 = 0; i8 < 256; ++i8) {
			i9 = i8 % 16;
			i10 = i8 / 16;

			for(i11 = i5 / 16 - 1; i11 >= 0; --i11) {
				i12 = i9 * (i5 / 16) + i11;
				boolean z13 = true;

				for(int i14 = 0; i14 < i5 / 16 && z13; ++i14) {
					i15 = (i10 * (i5 / 16) + i14) * i5;
					i16 = i7[i12 + i15] & 255;
					if(i16 > 0) {
						z13 = false;
					}
				}

				if(!z13) {
					break;
				}
			}

			if(i8 == 32) {
				i11 = i5 / 64;
			}

			this.charWidth[i8] = (128 * i11 + 256) / i5;
		}

		this.fontTextureName = renderEngine3.allocateAndSetupTexture(bufferedImage4);
		this.fontDisplayLists = GLAllocation.generateDisplayLists(288);
		Tessellator tessellator19 = Tessellator.instance;

		for(i9 = 0; i9 < 256; ++i9) {
			GL11.glNewList(this.fontDisplayLists + i9, GL11.GL_COMPILE);
			tessellator19.startDrawingQuads();
			i10 = i9 % 16 * 8;
			i11 = i9 / 16 * 8;
			float f20 = 7.99F;
			float f21 = 0.0F;
			float f23 = 0.0F;
			tessellator19.addVertexWithUV(0.0D, 0.0F + f20, 0.0D, (float)i10 / 128.0F + f21, ((float)i11 + f20) / 128.0F + f23);
			tessellator19.addVertexWithUV(0.0F + f20, 0.0F + f20, 0.0D, ((float)i10 + f20) / 128.0F + f21, ((float)i11 + f20) / 128.0F + f23);
			tessellator19.addVertexWithUV(0.0F + f20, 0.0D, 0.0D, ((float)i10 + f20) / 128.0F + f21, (float)i11 / 128.0F + f23);
			tessellator19.addVertexWithUV(0.0D, 0.0D, 0.0D, (float)i10 / 128.0F + f21, (float)i11 / 128.0F + f23);
			tessellator19.draw();
			GL11.glTranslatef((float)this.charWidth[i9], 0.0F, 0.0F);
			GL11.glEndList();
		}

		for(i9 = 0; i9 < 32; ++i9) {
			i10 = (i9 >> 3 & 1) * 85;
			i11 = (i9 >> 2 & 1) * 170 + i10;
			i12 = (i9 >> 1 & 1) * 170 + i10;
			int i22 = (i9 & 1) * 170 + i10;
			if(i9 == 6) {
				i11 += 85;
			}

			boolean z24 = i9 >= 16;
			if(gameSettings1.anaglyph) {
				i15 = (i11 * 30 + i12 * 59 + i22 * 11) / 100;
				i16 = (i11 * 30 + i12 * 70) / 100;
				int i17 = (i11 * 30 + i22 * 70) / 100;
				i11 = i15;
				i12 = i16;
				i22 = i17;
			}

			if(z24) {
				i11 /= 4;
				i12 /= 4;
				i22 /= 4;
			}

			GL11.glNewList(this.fontDisplayLists + 256 + i9, GL11.GL_COMPILE);
			GL11.glColor3f((float)i11 / 255.0F, (float)i12 / 255.0F, (float)i22 / 255.0F);
			GL11.glEndList();
		}

	}
}
