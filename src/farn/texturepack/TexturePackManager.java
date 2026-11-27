package farn.texturepack;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.pclewis.mcpatcher.mod.TextureUtils;
import farn.texturepack.packs.AbstractTexturePack;
import farn.texturepack.packs.DefaultTexturePack;
import farn.texturepack.packs.ZippedTexturePack;
import net.minecraft.client.Minecraft;

public final class TexturePackManager {
	public static final TexturePackManager INSTANCE = new TexturePackManager();

	private final Minecraft mc = Util.getMC();
	private final AbstractTexturePack defaultTexturePack = new DefaultTexturePack();
	private final List<AbstractTexturePack> texturePacks = new ArrayList<>();
	private final Map<String, AbstractTexturePack> texturePackMap = new HashMap<>();
	public final File directory = new File(Minecraft.getMinecraftDir(), "texturepacks");
	public final File savedFile = new File(Minecraft.getMinecraftDir(), "texturepack_save.txt");

	public AbstractTexturePack current;
	private String currentName = loadTexturePack();

	private TexturePackManager() {
		if(!this.directory.exists()) {
            //noinspection ResultOfMethodCallIgnored
            this.directory.mkdirs();
		}

		this.updateAvaliableTexturePacks();
		this.current.load();
	}

	@SuppressWarnings("UnusedReturnValue")
    public boolean setTexturePack(AbstractTexturePack pack) {
		if(pack == this.current) {
			return false;
		} else {
			this.current.close();
			this.currentName = pack.name;
			this.current = pack;
			this.current.load();
			TextureUtils.setTileSize();
			this.mc.renderEngine.setTileSize();
			TextureUtils.setFontRenderer(mc);
			this.saveTexturePack();
			return true;
		}
	}

	public void updateAvaliableTexturePacks() {
		ArrayList<AbstractTexturePack> packs = new ArrayList<>();
		this.current = null;
		packs.add(this.defaultTexturePack);
		if(this.directory.exists() && this.directory.isDirectory()) {
			File[] files = this.directory.listFiles();
			if(files != null) {
				for (File file : files) {
					if (file.isFile() && file.getName().toLowerCase().endsWith(".zip")) {
						String path = file.getName() + ":" + file.length() + ":" + file.lastModified();

						try {
							if (!this.texturePackMap.containsKey(path)) {
								ZippedTexturePack pack = new ZippedTexturePack(file);
								pack.path = path;
								this.texturePackMap.put(path, pack);
								pack.readInfo(this.mc);
							}

							AbstractTexturePack pack = this.texturePackMap.get(path);
							if (pack.name.equals(this.currentName)) {
								this.current = pack;
							}

							packs.add(pack);
						} catch (IOException ex) {
							//noinspection CallToPrintStackTrace
							ex.printStackTrace();
						}
					}
				}
			}
		}

		if(this.current == null) {
			this.current = this.defaultTexturePack;
		}

		this.texturePacks.removeAll(packs);

        for (AbstractTexturePack pack : this.texturePacks) {
            pack.beforeRemove(this.mc);
            this.texturePackMap.remove(pack.path);
        }

		this.texturePacks.addAll(packs);
	}

	public List<AbstractTexturePack> availableTexturePacks() {
		return this.texturePacks;
	}

	public void saveTexturePack() {
		if(this.currentName == null) this.currentName = "default";

		try(FileWriter writer = new FileWriter(savedFile)) {
			writer.write(this.currentName);
		} catch (IOException ex) {
			//noinspection CallToPrintStackTrace
			ex.printStackTrace();
		}

	}

	public String loadTexturePack() {
		if(savedFile.exists()) {
			try(BufferedReader var1 = new BufferedReader(new FileReader(savedFile))) {
				return var1.readLine();
			} catch (IOException ex) {
				//noinspection CallToPrintStackTrace
				ex.printStackTrace();
			}
		} else saveTexturePack();

		return "default";
	}
}
