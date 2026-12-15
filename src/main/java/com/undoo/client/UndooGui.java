
package com.undoo.client;

import com.undoo.client.modules.Module;
import com.undoo.client.modules.ModuleCategory;
import com.undoo.client.modules.ModuleManager;
import com.undoo.client.modules.settings.Setting;

import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.math.MathHelper;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class UndooGui extends GuiScreen {

    private static final int PURPLE = 0xFFA45CFF;
    private static final int BG = 0xF5101018;
    private static final int PANEL = 0xFF191923;
    private static final int ROW = 0xFF242430;
    private static final int TEXT = 0xFFF2F0F7;
    private static final int MUTED = 0xFF898797;

    private static final int HEADER = 36;
    private static final int SIDEBAR = 112;
    private static final int ROW_HEIGHT = 34;

    private ModuleCategory selectedCategory = ModuleCategory.MOVEMENT;

    private final Map<String, Float> toggleAnimations =
        new HashMap<String, Float>();

    private final Map<String, Float> expandAnimations =
        new HashMap<String, Float>();

    private final Map<String, Boolean> expandTargets =
        new HashMap<String, Boolean>();

    private final List<Module> visibleModules =
        new ArrayList<Module>();

    private int guiX;
    private int guiY;
    private int guiWidth;
    private int guiHeight;

    private int scroll;
    private int maxScroll;

    private boolean draggingWindow;
    private boolean draggingScrollbar;
    private boolean closing;

    private int dragOffsetX;
    private int dragOffsetY;

    private float animation;
    private long lastFrame;

    @Override
    public void initGui() {
        ScaledResolution sr = new ScaledResolution(mc);

        guiWidth = Math.min(440, sr.getScaledWidth() - 16);
        guiHeight = Math.min(270, sr.getScaledHeight() - 16);

        guiX = (sr.getScaledWidth() - guiWidth) / 2;
        guiY = (sr.getScaledHeight() - guiHeight) / 2;

        animation = 0.0F;
        closing = false;
        lastFrame = System.currentTimeMillis();
        scroll = 0;
    }

    private void updateAnimations(float delta) {
        float speed = Math.min(1.0F, delta * 12.0F);

        for (Module module : ModuleManager.getModules()) {
            String name = module.getName();

            float current = toggleAnimations.containsKey(name)
                ? toggleAnimations.get(name) : 0.0F;

            float target = module.isEnabled() ? 1.0F : 0.0F;

            current += (target - current) * speed;
            toggleAnimations.put(name, current);

            float expanded = expandAnimations.containsKey(name)
                ? expandAnimations.get(name) : 0.0F;

            float expandTarget = Boolean.TRUE.equals(
                expandTargets.get(name)
            ) ? 1.0F : 0.0F;

            expanded += (expandTarget - expanded) * speed;
            expandAnimations.put(name, expanded);
        }
    }

    private float getExpand(Module module) {
        Float value = expandAnimations.get(module.getName());
        return value == null ? 0.0F : value;
    }

    private int getModuleHeight(Module module) {
        return ROW_HEIGHT + (int)(
            module.getSettings().size() * 22 * getExpand(module)
        );
    }

    private void closeAnimated() {
        closing = true;
    }
        @Override
    public void drawScreen(
        int mouseX,
        int mouseY,
        float partialTicks
    ) {
        long now = System.currentTimeMillis();
        float delta = Math.min((now - lastFrame) / 1000.0F, 0.05F);
        lastFrame = now;

        if (closing) {
            animation = Math.max(0.0F, animation - delta * 5.0F);
            if (animation <= 0.0F) {
                mc.displayGuiScreen(null);
                return;
            }
        } else {
            animation = Math.min(1.0F, animation + delta * 5.0F);
        }

        updateAnimations(delta);

        float eased = animation * animation * (3.0F - 2.0F * animation);

        drawDefaultBackground();
        GlStateManager.pushMatrix();

        float scale = 0.94F + eased * 0.06F;

        GlStateManager.translate(
            guiX + guiWidth / 2.0F,
            guiY + guiHeight / 2.0F,
            0.0F
        );
        GlStateManager.scale(scale, scale, 1.0F);
        GlStateManager.translate(
            -(guiX + guiWidth / 2.0F),
            -(guiY + guiHeight / 2.0F),
            0.0F
        );

        drawRect(guiX, guiY, guiX + guiWidth, guiY + guiHeight, BG);
        drawRect(guiX, guiY, guiX + guiWidth, guiY + 3, PURPLE);

        drawHeader();
        drawSidebar();
        drawModules(mouseX, mouseY);

        GlStateManager.popMatrix();
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private void drawHeader() {
        drawRect(guiX, guiY + 3, guiX + guiWidth,
            guiY + HEADER, PANEL);

        fontRenderer.drawString("UNDOO CLIENT", guiX + 12,
            guiY + 14, TEXT);
        fontRenderer.drawString("BETA", guiX + 116,
            guiY + 14, PURPLE);
        fontRenderer.drawString("Telegram link",
            guiX + guiWidth - 105, guiY + 14, MUTED);

        drawRect(guiX, guiY + HEADER,
            guiX + guiWidth, guiY + HEADER + 1, 0xFF353541);
    }

    private void drawSidebar() {
        int top = guiY + HEADER + 1;

        drawRect(guiX, top, guiX + SIDEBAR,
            guiY + guiHeight, 0xFF15151E);

        int itemY = top + 13;

        for (ModuleCategory category : ModuleCategory.values()) {
            boolean selected = category == selectedCategory;

            if (selected) {
                drawRect(guiX + 6, itemY - 5,
                    guiX + SIDEBAR - 7, itemY + 19, 0xFF332143);
                drawRect(guiX + 6, itemY - 5,
                    guiX + 9, itemY + 19, PURPLE);
            }

            fontRenderer.drawString(
                category.getDisplayName(),
                guiX + 18,
                itemY + 3,
                selected ? TEXT : MUTED
            );

            itemY += 29;
        }

        drawRect(guiX + 10, guiY + guiHeight - 28,
            guiX + SIDEBAR - 10, guiY + guiHeight - 27,
            0xFF353541);

        fontRenderer.drawString("Settings", guiX + 18,
            guiY + guiHeight - 19, MUTED);
    }

    private void drawModules(int mouseX, int mouseY) {
        int contentX = guiX + SIDEBAR + 12;
        int contentY = guiY + HEADER + 12;
        int contentWidth = guiWidth - SIDEBAR - 29;

        visibleModules.clear();

        for (Module module : ModuleManager.getModules()) {
            if (module.getCategory() == selectedCategory) {
                visibleModules.add(module);
            }
        }

        int totalHeight = 0;

        for (Module module : visibleModules) {
            totalHeight += getModuleHeight(module);
        }

        int availableHeight = guiHeight - HEADER - 22;
        maxScroll = Math.max(0, totalHeight - availableHeight);
        scroll = Math.max(0, Math.min(scroll, maxScroll));

        if (visibleModules.isEmpty()) {
            fontRenderer.drawString("No modules available",
                contentX + 8, contentY + 8, MUTED);
        }

        int rowY = contentY - scroll;

        for (Module module : visibleModules) {
            int height = getModuleHeight(module);

            if (rowY + height > guiY + HEADER
                && rowY < guiY + guiHeight) {
                drawModuleRow(module, contentX, rowY, contentWidth);
            }

            rowY += height;
        }

        drawScrollbar();
    }

    private void drawModuleRow(
        Module module,
        int x,
        int y,
        int width
    ) {
        String name = module.getName();

        Float toggleValue = toggleAnimations.get(name);
        float toggle = toggleValue == null ? 0.0F : toggleValue;
        float expanded = getExpand(module);

        drawRect(x, y, x + width, y + 29, ROW);

        fontRenderer.drawString(name, x + 8, y + 10,
            module.isEnabled() ? TEXT : MUTED);

        int toggleX = x + width - 38;
        int toggleY = y + 8;

        drawRect(toggleX, toggleY, toggleX + 28,
            toggleY + 13,
            module.isEnabled() ? 0xFF62418A : 0xFF393945);

        int knobX = toggleX + 2 + (int)(toggle * 15.0F);

        drawRect(knobX, toggleY + 2, knobX + 9,
            toggleY + 11,
            module.isEnabled() ? PURPLE : 0xFFAAAAAA);

        fontRenderer.drawString(
            expanded > 0.5F ? "-" : "+",
            x + width - 49,
            y + 10,
            PURPLE
        );

        if (expanded > 0.01F) {
            int settingsY = y + 30;

            for (Setting<?> setting : module.getSettings()) {
                drawRect(x, settingsY, x + width,
                    settingsY + 22, 0xFF181821);

                fontRenderer.drawString(
                    setting.getName(),
                    x + 8,
                    settingsY + 7,
                    MUTED
                );

                fontRenderer.drawString(
                    String.valueOf(setting.getValue()),
                    x + width - 58,
                    settingsY + 7,
                    PURPLE
                );

                settingsY += 22;
            }
        }
    }

    private void drawScrollbar() {
        if (maxScroll <= 0) return;

        int x = guiX + guiWidth - 9;
        int top = guiY + HEADER + 8;
        int bottom = guiY + guiHeight - 8;
        int trackHeight = bottom - top;

        drawRect(x, top, x + 3, bottom, 0xFF353541);

        int thumbHeight = Math.max(22,
            trackHeight * trackHeight / (trackHeight + maxScroll));

        int thumbY = top + (int)(
            (trackHeight - thumbHeight)
            * ((float) scroll / maxScroll)
        );

        drawRect(x - 2, thumbY, x + 5,
            thumbY + thumbHeight, PURPLE);
    }
    private void updateScrollFromMouse(int mouseY) {
        if (maxScroll <= 0) {
            scroll = 0;
            return;
        }

        int top = guiY + HEADER + 8;
        int bottom = guiY + guiHeight - 8;
        int trackHeight = bottom - top;

        if (trackHeight <= 0) return;

        int thumbHeight = Math.max(22,
            trackHeight * trackHeight / (trackHeight + maxScroll));

        int available = trackHeight - thumbHeight;
        if (available <= 0) return;

        int thumbY = Math.max(top,
            Math.min(mouseY - thumbHeight / 2, bottom - thumbHeight));

        scroll = (int)(((float)(thumbY - top) / available) * maxScroll);
        scroll = Math.max(0, Math.min(scroll, maxScroll));
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int mouseButton)
        throws IOException {

        if (mouseButton != 0) {
            super.mouseClicked(mouseX, mouseY, mouseButton);
            return;
        }

        // Перетаскивание окна за верхнюю панель
        if (mouseY >= guiY && mouseY <= guiY + HEADER
            && mouseX >= guiX && mouseX <= guiX + guiWidth) {

            draggingWindow = true;
            dragOffsetX = mouseX - guiX;
            dragOffsetY = mouseY - guiY;
            return;
        }

        // Выбор категории
        int sidebarTop = guiY + HEADER + 1;
        int itemY = sidebarTop + 13;

        for (ModuleCategory category : ModuleCategory.values()) {
            if (mouseX >= guiX + 6
                && mouseX <= guiX + SIDEBAR - 7
                && mouseY >= itemY - 5
                && mouseY <= itemY + 19) {

                selectedCategory = category;
                scroll = 0;
                return;
            }

            itemY += 29;
        }

        // Перетаскивание полосы прокрутки
        if (maxScroll > 0) {
            int scrollbarX = guiX + guiWidth - 11;

            if (mouseX >= scrollbarX - 2
                && mouseX <= scrollbarX + 5
                && mouseY >= guiY + HEADER + 8
                && mouseY <= guiY + guiHeight - 8) {

                draggingScrollbar = true;
                updateScrollFromMouse(mouseY);
                return;
            }
        }

        // Нажатия на модули
        int contentX = guiX + SIDEBAR + 12;
        int contentY = guiY + HEADER + 12;
        int contentWidth = guiWidth - SIDEBAR - 29;

        int rowY = contentY - scroll;

        for (Module module : visibleModules) {
            int rowHeight = getModuleHeight(module);

            if (mouseX >= contentX && mouseX <= contentX + contentWidth
                && mouseY >= rowY && mouseY <= rowY + 29) {

                int plusX = contentX + contentWidth - 49;
                int toggleX = contentX + contentWidth - 38;

                if (mouseX >= plusX && mouseX < toggleX) {
                    boolean expanded = Boolean.TRUE.equals(
                        expandTargets.get(module.getName())
                    );

                    expandTargets.put(module.getName(), !expanded);
                    return;
                }

                if (mouseX >= toggleX && mouseX <= toggleX + 30) {
                    module.toggle();
                    return;
                }
            }

            rowY += rowHeight;
        }

        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    protected void mouseClickMove(
        int mouseX,
        int mouseY,
        int clickedMouseButton,
        long timeSinceLastClick
    ) {
        if (draggingWindow) {
            guiX = mouseX - dragOffsetX;
            guiY = mouseY - dragOffsetY;

            guiX = Math.max(0,
                Math.min(guiX, width - guiWidth));

            guiY = Math.max(0,
                Math.min(guiY, height - guiHeight));
        }

        if (draggingScrollbar) {
            updateScrollFromMouse(mouseY);
        }

        super.mouseClickMove(
            mouseX,
            mouseY,
            clickedMouseButton,
            timeSinceLastClick
        );
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        draggingWindow = false;
        draggingScrollbar = false;

        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected void keyTyped(char typedChar, int keyCode)
        throws IOException {

        if (keyCode == 1) {
            closeAnimated();
            return;
        }

        super.keyTyped(typedChar, keyCode);
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
