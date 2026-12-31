package miggy;

import net.minecraft.client.MinecraftClient;

public class Module {
    public final String name, category, description;
    public final boolean soloOnly;
    public boolean enabled, held;
    public int key = -1;

    public Module(String name, String category, String description, boolean soloOnly) {
        this.name = name; this.category = category;
        this.description = description; this.soloOnly = soloOnly;
    }
    public boolean active(MinecraftClient mc) {
        return enabled && (!soloOnly || mc.isInSingleplayer());
    }
}
