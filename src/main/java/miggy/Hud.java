package miggy;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;

public class Hud {
    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        var p = mc.player;
        if (p == null || mc.options.hudHidden) return;
        var entry = mc.getNetworkHandler().getPlayerListEntry(p.getUuid());
        double speed = Math.hypot(p.getX() - p.lastX, p.getZ() - p.lastZ) * 20;
        panel(ctx, mc, "Miggy Hacks", 4, 4, 0xFFB388FF);
        panel(ctx, mc, "FPS " + mc.getCurrentFps() + "  Ping " + (entry == null ? 0 : entry.getLatency()), 4, 18, -1);
        panel(ctx, mc, String.format("XYZ %.1f %.1f %.1f  %s", p.getX(), p.getY(), p.getZ(),
                p.getHorizontalFacing().asString()), 4, 32, -1);
        panel(ctx, mc, String.format("Speed %.1f b/s", speed), 4, 46, -1);
        int y = 4;
        for (Module m : MiggyHacks.MODULES) {
            if (!m.active(mc)) continue;
            int x = ctx.getScaledWindowWidth() - mc.textRenderer.getWidth(m.name) - 10;
            panel(ctx, mc, m.name, x, y, 0xFFB388FF);
            y += 14;
        }
        var t = MiggyHacks.target;
        if (t != null) panel(ctx, mc, String.format("%s  %.1f HP  %.1fm", t.getName().getString(),
                t.getHealth(), p.distanceTo(t)),
                ctx.getScaledWindowWidth() / 2 + 12, ctx.getScaledWindowHeight() / 2 + 12, -1);
    }

    private static void panel(DrawContext ctx, MinecraftClient mc, String s, int x, int y, int color) {
        ctx.fill(x, y, x + mc.textRenderer.getWidth(s) + 6, y + 13, 0xB0101018);
        ctx.drawTextWithShadow(mc.textRenderer, s, x + 3, y + 3, color);
    }
}
