package com.basedetector.gui;

import com.basedetector.BaseDetectorMod;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class BaseDetectorScreen extends Screen {

    private TextFieldWidget blockInput;

    public BaseDetectorScreen() {
        super(Text.literal("Base Detector"));
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int startY = height / 2 - 80;

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Chunk Detection: " + (BaseDetectorMod.config.chunkDetectionEnabled ? "§aON" : "§cOFF")),
            btn -> {
                BaseDetectorMod.config.chunkDetectionEnabled = !BaseDetectorMod.config.chunkDetectionEnabled;
                btn.setMessage(Text.literal("Chunk Detection: " + (BaseDetectorMod.config.chunkDetectionEnabled ? "§aON" : "§cOFF")));
            }
        ).dimensions(cx - 100, startY, 200, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Block ESP: " + (BaseDetectorMod.config.blockEspEnabled ? "§aON" : "§cOFF")),
            btn -> {
                BaseDetectorMod.config.blockEspEnabled = !BaseDetectorMod.config.blockEspEnabled;
                btn.setMessage(Text.literal("Block ESP: " + (BaseDetectorMod.config.blockEspEnabled ? "§aON" : "§cOFF")));
            }
        ).dimensions(cx - 100, startY + 28, 200, 20).build());

        blockInput = new TextFieldWidget(
            textRenderer, cx - 100, startY + 60, 200, 20,
            Text.literal("Block ID")
        );
        blockInput.setMaxLength(64);
        blockInput.setPlaceholder(Text.literal("minecraft:chest"));
        addDrawableChild(blockInput);

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Add Block"),
            btn -> {
                String text = blockInput.getText().trim();
                if (!text.isEmpty()) {
                    BaseDetectorMod.config.addEspBlock(text);
                    blockInput.setText("");
                }
            }
        ).dimensions(cx - 100, startY + 88, 95, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Clear All"),
            btn -> BaseDetectorMod.config.espBlocks.clear()
        ).dimensions(cx + 5, startY + 88, 95, 20).build());

        addDrawableChild(ButtonWidget.builder(
            Text.literal("Close"),
            btn -> close()
        ).dimensions(cx - 40, startY + 120, 80, 20).build());
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        context.drawCenteredTextWithShadow(textRenderer, title, width / 2, height / 2 - 100, 0xFFFFFF);

        int y = height / 2 + 50;
        context.drawTextWithShadow(textRenderer, Text.literal("§7ESP Blocks:"), width / 2 - 100, y, 0xAAAAAA);

        int i = 0;
        for (var block : BaseDetectorMod.config.espBlocks) {
            if (i >= 5) {
                context.drawTextWithShadow(textRenderer,
                    Text.literal("§7...and " + (BaseDetectorMod.config.espBlocks.size() - 5) + " more"),
                    width / 2 - 100, y + 12 + (i * 10), 0x888888);
                break;
            }
            context.drawTextWithShadow(textRenderer,
                Text.literal("§b" + block.toString().replace("Block{", "").replace("}", "")),
                width / 2 - 100, y + 12 + (i * 10), 0xFFFFFF);
            i++;
        }

        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
