package farn.texturepack.packs;

import java.awt.image.BufferedImage;
import java.io.IOException;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;

public class DefaultTexturePack extends AbstractTexturePack {
	private int texturePackName = -1;
	private BufferedImage texturePackThumbnail;

	public DefaultTexturePack() {
		this.name = "Default";
		this.descriptionLine1 = "The default look of Minecraft";

		try {
			this.texturePackThumbnail = ImageIO.read(getResourceAsStream("/pack.png"));
		} catch (IOException var2) {
			var2.printStackTrace();
		}

	}

	public void beforeRemove(Minecraft mc) {
		if(this.texturePackThumbnail != null) {
			mc.renderEngine.deleteTexture(this.texturePackName);
		}

	}

	public void bindIcon(Minecraft mc) {
		if(this.texturePackThumbnail != null && this.texturePackName < 0) {
			this.texturePackName = mc.renderEngine.allocateAndSetupTexture(this.texturePackThumbnail);
		}

		if(this.texturePackThumbnail != null) {
			mc.renderEngine.bindTexture(this.texturePackName);
		} else {
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, mc.renderEngine.getTexture("/gui/unknown_pack.png"));
		}

	}
}
