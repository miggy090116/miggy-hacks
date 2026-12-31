package miggy;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;

public class ClickGui extends Screen {
    private Module binding;
    public ClickGui() { super(Text.literal("Miggy Hacks")); }

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        int x = width / 2 - 110, y = height / 2 - 50;
        ctx.fill(x - 6, y - 22, x + 226, y + 100, 0xE0101018);
        ctx.drawTextWithShadow(textRenderer, "Miggy Hacks", x, y - 14, 0xFFB388FF);
        for (Module m : MiggyHacks.MODULES) {
            ctx.fill(x, y, x + 220, y + 18, m.enabled ? 0xFF5E35B1 : 0xFF262633);
            String key = binding == m ? "press a key..." : m.key < 0 ? "" : "[" + m.key + "]";
            ctx.drawTextWithShadow(textRenderer, m.category + " | " + m.name + " " + key, x + 5, y + 5, -1);
            if (mx >= x && mx < x + 220 && my >= y && my < y + 18)
                ctx.drawTextWithShadow(textRenderer, m.description, x, height / 2 + 56, 0xFFAAAAAA);
            y += 20;
        }
        ctx.drawTextWithShadow(textRenderer, "Left: toggle   Right: set key", x, height / 2 + 40, 0xFF777788);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        int x = width / 2 - 110, y = height / 2 - 50;
        for (Module m : MiggyHacks.MODULES) {
            if (click.x() >= x && click.x() < x + 220 && click.y() >= y && click.y() < y + 18) {
                if (click.button() == 1) binding = m;
                else { m.enabled = !m.enabled; MiggyHacks.save(); }
                return true;
            }
            y += 20;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        if (binding == null) return super.keyPressed(input);
        binding.key = input.key() == 256 ? -1 : input.key(); // Esc clears
        binding = null;
        MiggyHacks.save();
        return true;
    }

    @Override
    public boolean shouldPause() { return false; }
}
