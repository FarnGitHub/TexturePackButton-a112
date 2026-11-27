package farn.texturepack;

import net.minecraft.client.Minecraft;
import net.minecraft.src.ItemRenderer;
import net.minecraft.src.RenderManager;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.lang.reflect.Field;

public class Util {
    private static Minecraft mc;
    public static final BufferedImage missingTextureImage = new BufferedImage(64, 64, 2);

    static {
        Graphics graphic = missingTextureImage.getGraphics();
        graphic.setColor(Color.WHITE);
        graphic.fillRect(0, 0, 64, 64);
        graphic.setColor(Color.BLACK);
        graphic.drawString("missingtex", 1, 10);
        graphic.dispose();

    }

    public static Minecraft getMC() {
        if(mc == null) {
            findMC();
        }

        return mc;
    }

    private static void findMC() {
        try {
            ThreadGroup group = Thread.currentThread().getThreadGroup();
            Thread[] threads = new Thread[group.activeCount()];
            group.enumerate(threads);

            for (Thread thread : threads) {
                if (thread.getName().equals("Minecraft main thread")) {
                    Field target = Thread.class.getDeclaredField("target");
                    target.setAccessible(true);
                    mc = (Minecraft) target.get(thread);
                    break;
                }
            }
        } catch (Exception e) {
            //noinspection CallToPrintStackTrace
            e.printStackTrace();
        }

        if(mc == null) {
            for(Field field : ItemRenderer.class.getDeclaredFields()) {
                if(field.getType() == Minecraft.class) {
                    field.setAccessible(true);
                    try {
                        mc = (Minecraft) field.get(RenderManager.instance.itemRenderer);
                    } catch (IllegalAccessException e) {
                        throw new RuntimeException(e);
                    }
                }
            }
        }
    }

}
