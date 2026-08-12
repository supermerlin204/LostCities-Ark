package merlin204.lostcitiesark.varia;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class ComponentFactory {

    public static MutableComponent translatable(String key) {
        return Component.translatable(key);
    }

    public static MutableComponent translatable(String key, Object... arguments) {
        return Component.translatable(key, arguments);
    }

    public static MutableComponent translatableWithFallback(String key, String fallback) {
        return Component.translatableWithFallback(key, fallback);
    }

    public static MutableComponent literal(String text) {
        return Component.literal(text);
    }

    public static MutableComponent keybind(String keybind) {
        return Component.keybind(keybind);
    }
}
