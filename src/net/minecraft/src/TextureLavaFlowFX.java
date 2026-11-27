package net.minecraft.src;

import com.pclewis.mcpatcher.mod.TileSize;

public class TextureLavaFlowFX extends TextureFX {
	protected float[] red = new float[TileSize.int_numPixels];
	protected float[] green = new float[TileSize.int_numPixels];
	protected float[] blue = new float[TileSize.int_numPixels];
	protected float[] alpha = new float[TileSize.int_numPixels];
	int tickCounter = 0;

	public TextureLavaFlowFX() {
		super(Block.lavaMoving.blockIndexInTexture + 1);
		this.tileSize = 2;
	}

	public void onTick() {
		++this.tickCounter;

		int var2;
		float var3;
		int var5;
		int var6;
		int var7;
		int var8;
		int var9;
		for(int var1 = 0; var1 < TileSize.int_size; ++var1) {
			for(var2 = 0; var2 < TileSize.int_size; ++var2) {
				var3 = 0.0F;
				int var4 = (int)(MathHelper.sin((float)var2 * (float)Math.PI * 2.0F / 16.0F) * 1.2F);
				var5 = (int)(MathHelper.sin((float)var1 * (float)Math.PI * 2.0F / 16.0F) * 1.2F);

				for(var6 = var1 - 1; var6 <= var1 + 1; ++var6) {
					for(var7 = var2 - 1; var7 <= var2 + 1; ++var7) {
						var8 = var6 + var4 & TileSize.int_sizeMinus1;
						var9 = var7 + var5 & TileSize.int_sizeMinus1;
						var3 += this.red[var8 + var9 * TileSize.int_size];
					}
				}

				this.green[var1 + var2 * TileSize.int_size] = var3 / 10.0F + (this.blue[(var1 & TileSize.int_sizeMinus1) + (var2 & TileSize.int_sizeMinus1) * TileSize.int_size] + this.blue[(var1 + 1 & TileSize.int_sizeMinus1) + (var2 & TileSize.int_sizeMinus1) * TileSize.int_size] + this.blue[(var1 + 1 & TileSize.int_sizeMinus1) + (var2 + 1 & TileSize.int_sizeMinus1) * TileSize.int_size] + this.blue[(var1 & TileSize.int_sizeMinus1) + (var2 + 1 & TileSize.int_sizeMinus1) * TileSize.int_size]) / 4.0F * 0.8F;
				this.blue[var1 + var2 * TileSize.int_size] += this.alpha[var1 + var2 * TileSize.int_size] * 0.01F;
				if(this.blue[var1 + var2 * TileSize.int_size] < 0.0F) {
					this.blue[var1 + var2 * TileSize.int_size] = 0.0F;
				}

				this.alpha[var1 + var2 * TileSize.int_size] -= 0.06F;
				if(Math.random() < 0.005D) {
					this.alpha[var1 + var2 * TileSize.int_size] = 1.5F;
				}
			}
		}

		float[] var11 = this.green;
		this.green = this.red;
		this.red = var11;

		for(var2 = 0; var2 < TileSize.int_numPixels; ++var2) {
			var3 = this.red[var2 - this.tickCounter / 3 * 16 & 255] * 2.0F;
			if(var3 > 1.0F) {
				var3 = 1.0F;
			}

			if(var3 < 0.0F) {
				var3 = 0.0F;
			}

			var5 = (int)(var3 * 100.0F + 155.0F);
			var6 = (int)(var3 * var3 * 255.0F);
			var7 = (int)(var3 * var3 * var3 * var3 * 128.0F);
			if(this.anaglyphEnabled) {
				var8 = (var5 * 30 + var6 * 59 + var7 * 11) / 100;
				var9 = (var5 * 30 + var6 * 70) / 100;
				int var10 = (var5 * 30 + var7 * 70) / 100;
				var5 = var8;
				var6 = var9;
				var7 = var10;
			}

			this.imageData[var2 * 4] = (byte)var5;
			this.imageData[var2 * 4 + 1] = (byte)var6;
			this.imageData[var2 * 4 + 2] = (byte)var7;
			this.imageData[var2 * 4 + 3] = -1;
		}

	}
}
