package com.undoo.client;

import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.Minecraft;
import org.lwjgl.input.Mouse;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class UndooGui extends GuiScreen {
    private static final int PANEL_W = 206, PANEL_H = 226, HEADER = 24, ROW_H = 22;
    private static final String[] TABS = {"Movement", "Player", "Render", "World", "Sounds", "Settings"};
    private int tab, scroll, x, y, dragX, dragY;
    private boolean dragging;
    private final List<GuiButton> moduleButtons = new ArrayList<GuiButton>();
    private static final String[] MOVEMENT = {"Fly", "Speed", "Sprint", "NoFall"};
    private static final String[] EMPTY = {};

    @Override public void initGui() {
        x = UndooConfig.menuX >= 0 ? Math.min(UndooConfig.menuX, Math.max(0, width - PANEL_W)) : (width - PANEL_W) / 2;
        y = UndooConfig.menuY >= 0 ? Math.min(UndooConfig.menuY, Math.max(0, height - PANEL_H)) : (height - PANEL_H) / 2;
        rebuildButtons();
    }

    private void rebuildButtons() {
        buttonList.clear(); moduleButtons.clear();
        buttonList.add(new GuiButton(100, x + 7, y + HEADER + 4, PANEL_W - 14, 20, "Category: " + TABS[tab] + "  <  >"));
        if (tab == 0) {
            String[] names = MOVEMENT;
            int visible = 7;
            for (int i = scroll; i < Math.min(names.length, scroll + visible); i++) {
                GuiButton b = new GuiButton(i, x + 8, y + HEADER + 29 + (i - scroll) * ROW_H, PANEL_W - 16, 20, "");
                moduleButtons.add(b); buttonList.add(b);
            }
        } else if (tab == 5) {
            buttonList.add(new GuiButton(200, x + 8, y + 57, PANEL_W - 16, 20, "Accent color: cycle"));
            buttonList.add(new GuiButton(201, x + 8, y + 81, PANEL_W - 16, 20, "Opacity: " + UndooConfig.alpha));
            buttonList.add(new GuiButton(202, x + 8, y + 105, PANEL_W - 16, 20, "Save config"));
        } else {
            buttonList.add(new GuiButton(300, x + 8, y + 60, PANEL_W - 16, 20, tab == 4 ? "Sounds: see sounds/ folder" : "No modules in this category yet"));
        }
        buttonList.add(new GuiButton(999, x + 8, y + PANEL_H - 27, PANEL_W - 16, 20, "Close"));
        refresh();
    }

    private void refresh() {
        for (GuiButton b : moduleButtons) {
            String name = MOVEMENT[b.id];
            boolean on = name.equals("Fly") ? UndooConfig.fly : name.equals("Speed") ? UndooConfig.speed : name.equals("Sprint") ? UndooConfig.sprint : UndooConfig.noFall;
            b.displayString = name + "  " + (on ? "ON" : "OFF") + "   [tap]";
        }
    }

    @Override protected void actionPerformed(GuiButton b) throws IOException {
        if (b.id == 999) { UndooConfig.save(); mc.displayGuiScreen(null); return; }
        if (b.id == 100) { tab = (tab + 1) % TABS.length; scroll = 0; rebuildButtons(); return; }
        if (b.id == 200) { UndooConfig.accent = (UndooConfig.accent + 0x332211) & 0xFFFFFF; rebuildButtons(); return; }
        if (b.id == 201) { UndooConfig.alpha = UndooConfig.alpha >= 240 ? 80 : UndooConfig.alpha + 40; rebuildButtons(); return; }
        if (b.id == 202) { UndooConfig.save(); return; }
        if (tab == 0 && b.id >= 0 && b.id < MOVEMENT.length) {
            switch (b.id) {
                case 0: UndooConfig.fly = !UndooConfig.fly; break;
                case 1: UndooConfig.speed = !UndooConfig.speed; break;
                case 2: UndooConfig.sprint = !UndooConfig.sprint; break;
                case 3: UndooConfig.noFall = !UndooConfig.noFall; break;
            }
            UndooConfig.save(); refresh();
        }
    }

    @Override public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        int a = (UndooConfig.alpha & 255) << 24;
        drawRect(x, y, x + PANEL_W, y + PANEL_H, a | 0x17171D);
        drawRect(x, y, x + PANEL_W, y + HEADER, 0xFF000000 | (UndooConfig.accent & 0xFFFFFF));
        drawString(fontRenderer, "UNDOO CLIENT 1.1", x + 8, y + 8, 0xFFFFFF);
        drawString(fontRenderer, "Drag header | swipe list", x + 8, y + PANEL_H - 43, 0xAAAAAA);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override protected void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        if (mouseButton == 0 && mouseY >= y && mouseY <= y + HEADER && mouseX >= x && mouseX <= x + PANEL_W) {
            dragging = true; dragX = mouseX - x; dragY = mouseY - y; return;
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override protected void mouseClickMove(int mouseX, int mouseY, int clickedMouseButton, long timeSinceLastClick) {
        if (dragging) { x = Math.max(0, Math.min(width - PANEL_W, mouseX - dragX)); y = Math.max(0, Math.min(height - PANEL_H, mouseY - dragY)); }
        else if (clickedMouseButton == 0 && tab == 0 && moduleButtons.size() > 0) {
            // Touch/drag scrolling is intentionally bounded to the category list.
            if (mouseY < y + 55) scroll = Math.max(0, scroll - 1);
            if (mouseY > y + PANEL_H - 50) scroll = Math.min(Math.max(0, MOVEMENT.length - 1), scroll + 1);
        }
    }

    @Override protected void mouseReleased(int mouseX, int mouseY, int state) {
        if (dragging) { dragging = false; UndooConfig.menuX = x; UndooConfig.menuY = y; UndooConfig.save(); }
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel != 0 && tab == 0) {
            scroll = Math.max(0, Math.min(MOVEMENT.length - 1, scroll + (wheel < 0 ? 1 : -1)));
            rebuildButtons();
        }
    }

    @Override public boolean doesGuiPauseGame() { return false; }
}
