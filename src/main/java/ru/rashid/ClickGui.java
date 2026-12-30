package ru.rashid;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import java.util.*;

public class ClickGui extends Screen {
    public static final int[] THEMES = {0xFFE04848, 0xFFF26A0F, 0xFFF5CC11, 0xFF2FA36B, 0xFF6DD5F5, 0xFF3358D4, 0xFF654DC4};
    private static final String[] TABS = {"Visual", "Combat", "Settings"};
    private static int tab = 0;
    private boolean binding;
    private double clickX;

    private record Button(int x, int y, int w, int h, String text, int kind, boolean on, Runnable action) {}

    public ClickGui() { super(Component.literal("Rashid")); }

    private int left() { return width / 2 - 150; }
    private int top() { return height / 2 - 105; }

    private List<Button> buttons() {
        int x = left(), y = top();
        List<Button> list = new ArrayList<>();
        for (int i = 0; i < TABS.length; i++) {
            int n = i;
            list.add(new Button(x + 12 + i * 93, y + 30, 90, 18, TABS[i], 0, tab == i, () -> tab = n));
        }
        if (tab == 0) {
            for (int i = 0; i < Rashid.NAMES.length; i++) {
                int n = i;
                list.add(new Button(x + 12 + i % 3 * 93, y + 58 + i / 3 * 54, 90, 48, Rashid.NAMES[i], 4,
                        Rashid.preset == i, () -> Rashid.preset = n));
            }
            list.add(new Button(x + 12, y + 172, 276, 20, "Частиц: " + Rashid.amount, 1, false,
                    () -> Rashid.amount = 3 + (int) Math.round(Math.max(0, Math.min(1, (clickX - x - 12) / 276)) * 12)));
        } else if (tab == 1) {
            list.add(new Button(x + 12, y + 58, 276, 22, "Индикатор кулдауна", 2, Rashid.cooldown,
                    () -> Rashid.cooldown = !Rashid.cooldown));
        } else {
            for (int i = 0; i < THEMES.length; i++) {
                int n = i;
                list.add(new Button(x + 12 + i * 24, y + 62, 16, 16, "", 3, Rashid.theme == i, () -> Rashid.theme = n));
            }
            String name = InputConstants.Type.KEYSYM.getOrCreate(Rashid.key).getDisplayName().getString();
            list.add(new Button(x + 12, y + 96, 276, 22, binding ? "Нажми клавишу..." : "Открытие: " + name, 0,
                    binding, () -> binding = true));
        }
        return list;
    }

    private static void round(GuiGraphics g, int x, int y, int w, int h, int color) {
        g.fill(x + 3, y, x + w - 3, y + h, color);
        g.fill(x + 1, y + 1, x + 3, y + h - 1, color);
        g.fill(x + w - 3, y + 1, x + w - 1, y + h - 1, color);
        g.fill(x, y + 3, x + 1, y + h - 3, color);
        g.fill(x + w - 1, y + 3, x + w, y + h - 3, color);
    }

    @Override
    public void renderBackground(GuiGraphics g, int mx, int my, float delta) {
        g.fillGradient(0, 0, width, height, 0x60103A70, 0xC0061428);
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        int x = left(), y = top(), accent = THEMES[Rashid.theme];
        round(g, x - 1, y - 1, 302, 212, accent);
        round(g, x, y, 300, 210, 0xF50C1A30);
        g.drawCenteredString(font, "R A S H I D", x + 150, y + 12, 0xFF8FD4FF);
        for (Button b : buttons()) {
            if (b.kind == 3) {
                if (b.on) round(g, b.x - 2, b.y - 2, 20, 20, 0xFFFFFFFF);
                round(g, b.x, b.y, 16, 16, THEMES[(b.x - x - 12) / 24]);
                continue;
            }
            boolean hover = mx >= b.x && mx < b.x + b.w && my >= b.y && my < b.y + b.h;
            if (b.on) round(g, b.x - 1, b.y - 1, b.w + 2, b.h + 2, accent);
            round(g, b.x, b.y, b.w, b.h, hover ? 0xFF1F3A66 : 0xFF142848);
            if (b.kind == 4) {
                int i = (b.y - y - 58) / 54 * 3 + (b.x - x - 12) / 93;
                if (i > 0) {
                    g.fill(b.x + 6, b.y + 6, b.x + b.w - 6, b.y + 20, Rashid.SKY[i]);
                    g.fill(b.x + 6, b.y + 20, b.x + b.w - 6, b.y + 28, Rashid.LEAVES[i]);
                }
                g.drawCenteredString(font, b.text, b.x + b.w / 2, b.y + 34, 0xFFFFFFFF);
                continue;
            }
            g.drawString(font, b.text, b.x + 8, b.y + 7, 0xFFFFFFFF);
            if (b.kind == 1) g.fill(b.x + 4, b.y + b.h - 3, b.x + 4 + (b.w - 8) * (Rashid.amount - 3) / 12, b.y + b.h - 1, accent);
            if (b.kind == 2) {
                round(g, b.x + b.w - 30, b.y + 6, 22, 10, b.on ? accent : 0xFF3A4A66);
                round(g, b.x + b.w - (b.on ? 18 : 29), b.y + 7, 9, 8, 0xFFFFFFFF);
            }
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean doubled) {
        clickX = e.x();
        for (Button b : buttons()) {
            if (e.x() >= b.x && e.x() < b.x + b.w && e.y() >= b.y && e.y() < b.y + b.h) {
                b.action.run();
                Rashid.save();
                return true;
            }
        }
        return super.mouseClicked(e, doubled);
    }

    @Override
    public boolean keyPressed(KeyEvent e) {
        if (binding) {
            if (e.key() != 256) { Rashid.key = e.key(); Rashid.save(); }
            binding = false;
            return true;
        }
        return super.keyPressed(e);
    }

    @Override
    public boolean isPauseScreen() { return false; }
}
