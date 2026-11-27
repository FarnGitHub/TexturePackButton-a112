package farn.texturepack.packs;

import java.awt.image.BufferedImage;
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import org.lwjgl.opengl.GL11;

public class ZippedTexturePack extends AbstractTexturePack {
	private ZipFile zipFile;
	private int iconTextureId = -1;
	private BufferedImage iconImage;
	private final File location;

	public ZippedTexturePack(File var1) {
		this.name = var1.getName();
		this.location = var1;
	}

	private String truncateString(String str) {
		if(str != null && str.length() > 34) {
			str = str.substring(0, 34);
		}

		return str;
	}

	public void readInfo(Minecraft mc) throws IOException {

		try(ZipFile zipFile = new ZipFile(this.location)) {

			try(BufferedReader reader = new BufferedReader(new InputStreamReader(zipFile.getInputStream(zipFile.getEntry("pack.txt"))))) {
				this.descriptionLine1 = this.truncateString(reader.readLine());
				this.descriptionLine2 = this.truncateString(reader.readLine());
			} catch (Exception ignored) {
			}

			try(InputStream icon = zipFile.getInputStream(zipFile.getEntry("pack.png"))) {
				this.iconImage = ImageIO.read(icon);
			} catch (Exception ignored) {
			}

		} catch (Exception ex) {
            //noinspection CallToPrintStackTrace
            ex.printStackTrace();
		}

	}

	public void beforeRemove(Minecraft mc) {
		if(this.iconImage != null) {
			mc.renderEngine.deleteTexture(this.iconTextureId);
		}

		this.close();
	}

	public void bindIcon(Minecraft mc) {
		if(this.iconImage != null && this.iconTextureId < 0) {
			this.iconTextureId = mc.renderEngine.allocateAndSetupTexture(this.iconImage);
		}

		if(this.iconImage != null) {
			mc.renderEngine.bindTexture(this.iconTextureId);
		} else {
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, mc.renderEngine.getTexture("/gui/unknown_pack.png"));
		}

	}

	public void load() {
		try {
			this.zipFile = new ZipFile(this.location);
		} catch (Exception ignored) {
		}

	}

	public void close() {
		try {
			this.zipFile.close();
		} catch (Exception ignored) {
		}

		this.zipFile = null;
	}

	public InputStream getResourceAsStream(String path) {
		try {
			ZipEntry entry = this.zipFile.getEntry(path.substring(1));
			if(entry != null) {
				return this.zipFile.getInputStream(entry);
			}
		} catch (Exception ignored) {
		}

		return AbstractTexturePack.class.getResourceAsStream(path);
	}
}
