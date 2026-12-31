package miggy;

import java.io.*;
import java.nio.file.*;
import java.util.*;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.*;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.EntityHitResult;

public class MiggyHacks implements ClientModInitializer {
    public static final Module SPRINT = new Module("Sprint", "Movement", "Sprints while moving forward", false);
    public static final Module BRIGHT = new Module("Fullbright", "Visuals", "Night vision (singleplayer)", true);
    public static final Module AURA = new Module("KillAura", "Combat", "Hits nearby hostile mobs (singleplayer)", true);
    public static final Module TRIGGER = new Module("TriggerBot", "Combat", "Hits the mob you aim at (singleplayer)", true);
    public static final List<Module> MODULES = List.of(AURA, TRIGGER, SPRINT, BRIGHT);
    public static LivingEntity target;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("miggyhacks.properties");
    private boolean menuHeld, nightVision;

    @Override
    public void onInitializeClient() {
        load();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        ClientLifecycleEvents.CLIENT_STOPPING.register(mc -> save());
        HudElementRegistry.addLast(Identifier.of("miggyhacks", "hud"), (ctx, t) -> Hud.render(ctx));
    }

    private void tick(MinecraftClient mc) {
        target = null;
        if (mc.player == null || mc.world == null) return;
        boolean menu = InputUtil.isKeyPressed(mc.getWindow(), 344); // Right Shift
        if (menu && !menuHeld && mc.currentScreen == null) mc.setScreen(new ClickGui());
        menuHeld = menu;
        for (Module m : MODULES) {
            boolean down = m.key >= 0 && InputUtil.isKeyPressed(mc.getWindow(), m.key);
            if (down && !m.held && mc.currentScreen == null) { m.enabled = !m.enabled; save(); }
            m.held = down;
        }
        if (SPRINT.active(mc) && mc.player.forwardSpeed > 0) mc.player.setSprinting(true);

        if (BRIGHT.active(mc)) {
            if (!mc.player.hasStatusEffect(StatusEffects.NIGHT_VISION) || nightVision) {
                mc.player.addStatusEffect(new StatusEffectInstance(StatusEffects.NIGHT_VISION, 400, 0, false, false));
                nightVision = true;
            }
        } else if (nightVision) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
            nightVision = false;
        }

        if (mc.currentScreen != null) return;
        if (AURA.active(mc)) {
            double best = 9; // 3 blocks, squared
            for (var e : mc.world.getEntities()) {
                if (e instanceof HostileEntity h && h.isAlive() && mc.player.canSee(h)
                        && mc.player.squaredDistanceTo(h) < best) {
                    best = mc.player.squaredDistanceTo(h);
                    target = h;
                }
            }
        }
        if (target == null && TRIGGER.active(mc) && mc.crosshairTarget instanceof EntityHitResult hit
                && hit.getEntity() instanceof HostileEntity h) target = h;
        if (target != null && mc.player.getAttackCooldownProgress(0) >= 1) {
            mc.interactionManager.attackEntity(mc.player, target);
            mc.player.swingHand(Hand.MAIN_HAND);
        }
    }

    public static void save() {
        Properties p = new Properties();
        for (Module m : MODULES) p.setProperty(m.name, m.enabled + "," + m.key);
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, "Miggy Hacks"); }
        catch (IOException e) { System.err.println("Miggy save failed: " + e); }
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader r = Files.newBufferedReader(FILE)) {
            p.load(r);
            for (Module m : MODULES) {
                String[] v = p.getProperty(m.name, "false,-1").split(",");
                m.enabled = Boolean.parseBoolean(v[0]);
                m.key = Integer.parseInt(v[1]);
            }
        } catch (IOException | RuntimeException e) { System.err.println("Miggy load failed: " + e); }
    }
}
