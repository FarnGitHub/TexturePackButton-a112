package farn.texture_pack.util;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.ornithemc.osl.resource.loader.impl.DefaultTexturePack;
import net.ornithemc.osl.resource.loader.impl.TexturePack;
import org.lwjgl.opengl.GL11;

import javax.imageio.ImageIO;
import java.io.InputStream;

public class TexturePackInfo {
	public final String id;
	public final String name;
	public final String descriptionLine1;
	public final String descriptionLine2;
	private final int icon;

	private static final Object2IntMap<String> cached = new Object2IntOpenHashMap<>();

	public TexturePackInfo(String id, TexturePack pack) {
		this.id = id;
		this.name = pack.getName();
		this.descriptionLine1 = pack.descriptionLine1;
		this.descriptionLine2 = pack.descriptionLine2;
		if(pack instanceof DefaultTexturePack)
			this.icon = TexturePacks.load("/pack.png");
		else
			this.icon = cached.computeIfAbsent(id, idr -> {
				try(InputStream stream = pack.getResource("/pack.png")) {
					return TexturePacks.load(ImageIO.read(stream));
				} catch (Exception ignored) {
					return -1;
				}
			});
	}

	public void bindIcon() {
		int texture = this.icon > -1 ? this.icon : TexturePacks.load("/gui/unknown_pack.png");
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
	}
}
