package ru.rashid;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.*;
import net.minecraft.resources.Identifier;
import net.minecraft.util.RandomSource;
import org.lwjgl.glfw.GLFW;
import java.io.*;
import java.nio.file.*;
import java.util.Properties;

public class Rashid implements ClientModInitializer {
    public static final String[] NAMES = {"Выкл", "Зима", "Осень", "Сакура", "Ночь", "Закат"};
    public static final int[] SKY = {0, 0xFFB8D0E8, 0xFFC98B55, 0xFFF4B6D2, 0xFF0B1030, 0xFFFF7A45};
    public static int preset = 0, theme = 5, key = GLFW.GLFW_KEY_RIGHT_SHIFT, amount = 6;
    public static boolean cooldown = false;
    public static final int[] LEAVES = {0, 0xFFE8F2F8, 0xFFD9772B, 0xFFF2A7C6, 0xFF2E4A6B, 0xFFC9A13B};
    public static final int[] WATER = {0, 0xFF9CCBEA, 0xFF6E6A45, 0xFF8FB8E8, 0xFF14234A, 0xFFB5657A};
    private static int shown = 0;
    private static boolean wasDown;
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("rashid.properties");

    @Override
    public void onInitializeClient() {
        load();
        ClientTickEvents.END_CLIENT_TICK.register(this::tick);
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("rashid", "cooldown"), (g, delta) -> {
            Minecraft mc = Minecraft.getInstance();
            if (!cooldown || mc.player == null) return;
            float p = mc.player.getAttackStrengthScale(0);
            int x = g.guiWidth() / 2 - 20, y = g.guiHeight() / 2 + 14;
            g.fill(x, y, x + 40, y + 3, 0x90000000);
            g.fill(x, y, x + (int) (40 * p), y + 3, ClickGui.THEMES[theme]);
        });
    }

    private void tick(Minecraft mc) {
        boolean down = InputConstants.isKeyDown(mc.getWindow(), key);
        if (down && !wasDown && mc.screen == null) mc.setScreen(new ClickGui());
        wasDown = down;
        if (mc.level != null && shown != preset) {
            shown = preset;
            mc.level.clearTintCaches();
            mc.levelRenderer.allChanged();
        }
        if (preset == 0 || preset == 5 || mc.level == null || mc.player == null || mc.isPaused()) return;
        RandomSource r = mc.level.random;
        ParticleOptions type = switch (preset) {
            case 1 -> ParticleTypes.SNOWFLAKE;
            case 2 -> ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, 0xFFD9772B);
            case 3 -> ParticleTypes.CHERRY_LEAVES;
            default -> ParticleTypes.END_ROD;
        };
        double wind = Math.sin(mc.level.getGameTime() / 120.0) * 0.04;
        int count = preset == 1 ? amount * 5 : preset == 4 ? amount / 3 : amount;
        for (int i = 0; i < count; i++) {
            double x = mc.player.getX() + r.nextDouble() * 32 - 16;
            double y = mc.player.getY() + r.nextDouble() * 12;
            double z = mc.player.getZ() + r.nextDouble() * 32 - 16;
            if (!mc.level.canSeeSky(BlockPos.containing(x, y, z))) continue;
            Particle p = mc.particleEngine.createParticle(type, x, y, z, 0, 0, 0);
            if (p == null || preset != 1) continue;
            p.setLifetime(120 + r.nextInt(80));
            p.scale(0.5f + r.nextFloat() * 0.8f);
            p.setParticleSpeed(wind + (r.nextDouble() - 0.5) * 0.06, -0.06 - r.nextDouble() * 0.04,
                    (r.nextDouble() - 0.5) * 0.06);
        }
    }

    public static void save() {
        Properties p = new Properties();
        p.setProperty("preset", "" + preset);
        p.setProperty("theme", "" + theme);
        p.setProperty("key", "" + key);
        p.setProperty("amount", "" + amount);
        p.setProperty("cooldown", "" + cooldown);
        try (Writer w = Files.newBufferedWriter(FILE)) { p.store(w, "Rashid"); }
        catch (IOException e) { e.printStackTrace(); }
    }

    private static void load() {
        if (!Files.exists(FILE)) return;
        Properties p = new Properties();
        try (Reader in = Files.newBufferedReader(FILE)) {
            p.load(in);
            preset = Math.floorMod(Integer.parseInt(p.getProperty("preset", "0")), NAMES.length);
            theme = Math.floorMod(Integer.parseInt(p.getProperty("theme", "5")), ClickGui.THEMES.length);
            key = Integer.parseInt(p.getProperty("key", "" + key));
            amount = Integer.parseInt(p.getProperty("amount", "6"));
            cooldown = Boolean.parseBoolean(p.getProperty("cooldown"));
        } catch (IOException | NumberFormatException e) { e.printStackTrace(); }
    }
}
