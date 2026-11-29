// src/com/emojipet/gui/ImageLoader.java
package com.emojipet.gui;

import com.emojipet.model.Item;
import com.emojipet.model.Mood;
import com.emojipet.model.StatType;
import java.awt.Image;
import java.net.URL;
import java.util.HashMap;
import java.util.Map;
import javax.swing.ImageIcon;

// Loads every picture once and keeps it in a cache.
// All pictures live in src/images/... so they are packed inside the .jar.
// If a picture has not been drawn yet, a stand-in from PlaceholderArt is used
// (pets, backgrounds, ui) or null is returned (small icons) so buttons just show text.
public class ImageLoader {
    private static final Map<String, Image> cache = new HashMap<String, Image>();

    // the real picture, or null if the file is not in src/images yet
    public static Image find(String path) {
        if (cache.containsKey(path)) {
            return cache.get(path);
        }
        Image img = null;
        URL url = ImageLoader.class.getResource(path);
        if (url != null) {
            img = new ImageIcon(url).getImage();
        }
        cache.put(path, img);
        return img;
    }

    public static Image pet(String species, Mood mood) {
        Image img = find("/images/pets/" + species + "/" + mood.getImageFile());
        if (img == null) {
            String key = "drawn/pet/" + species + "/" + mood.name();
            if (!cache.containsKey(key)) {
                cache.put(key, PlaceholderArt.pet(species, mood));
            }
            img = cache.get(key);
        }
        return img;
    }

    public static Image thumb(String species) {
        Image img = find("/images/pets/" + species + "/thumb.png");
        return img != null ? img : pet(species, Mood.HAPPY);
    }

    public static Image background(String name) {
        Image img = find("/images/backgrounds/" + name + ".png");
        if (img == null) {
            String key = "drawn/bg/" + name;
            if (!cache.containsKey(key)) {
                cache.put(key, PlaceholderArt.background(name));
            }
            img = cache.get(key);
        }
        return img;
    }

    public static Image ui(String name) {
        Image img = find("/images/ui/" + name + ".png");
        if (img == null) {
            String key = "drawn/ui/" + name;
            if (!cache.containsKey(key)) {
                cache.put(key, PlaceholderArt.ui(name));
            }
            img = cache.get(key);
        }
        return img;
    }

    public static Image coin() {
        Image img = find("/images/icons/actions/coin.png");
        return img != null ? img : ui("coin");
    }

    // small icons: null when the picture does not exist yet
    public static ImageIcon actionIcon(String name, int size) {
        return scaled(find("/images/icons/actions/" + name + ".png"), size);
    }

    public static ImageIcon statIcon(StatType t, int size) {
        return scaled(find("/images/icons/stats/" + t.getIconFile()), size);
    }

    public static ImageIcon itemIcon(Item item, int size) {
        return scaled(find("/images/items/" + item.getIconFile()), size);
    }

    public static ImageIcon scaled(Image img, int size) {
        if (img == null) {
            return null;
        }
        return new ImageIcon(img.getScaledInstance(size, size, Image.SCALE_SMOOTH));
    }
}
