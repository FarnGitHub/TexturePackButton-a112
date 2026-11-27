package farn.texturepack.packs;

import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.Minecraft;

public abstract class AbstractTexturePack {
	public String name;
	public String descriptionLine1;
	public String descriptionLine2;
	public String path;

	public void load() {
	}

	public void close() {
	}

	public void readInfo(Minecraft mc) throws IOException {
	}

	public void beforeRemove(Minecraft mc) {
	}

	public void bindIcon(Minecraft mc) {
	}

	public InputStream getResourceAsStream(String path) {
		return AbstractTexturePack.class.getResourceAsStream(path);
	}
}
