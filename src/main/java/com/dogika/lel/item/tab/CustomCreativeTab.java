package com.dogika.lel.item.tab;

import com.dogika.lel.mixininterfaces.SpriteContentsExtension;
import com.dogika.lel.mixininterfaces.TickerExtension;
import com.dogika.lel.registry.ModComponents;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

public class CustomCreativeTab {
    public static int CURRENT_ROW = 0;
    public static final Object2IntOpenHashMap<ResourceLocation> SECTION_Y_VALUES = new Object2IntOpenHashMap<>();

    private static int darken(int color, float factor) {
        int a = (color >> 24) & 0xFF;
        int r = (int) (((color >> 16) & 0xFF) * (1.0f - factor));
        int g = (int) (((color >> 8) & 0xFF) * (1.0f - factor));
        int b = (int) ((color & 0xFF) * (1.0f - factor));
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static void renderBanners(final CreativeModeInventoryScreen screen, final GuiGraphics graphics, int mouseX, int mouseY) {
        final PoseStack ps = graphics.pose();
        ps.pushPose();

        RenderSystem.enableDepthTest();
        RenderSystem.setShaderColor(1, 1, 1, 1);

        int left = screen.getGuiLeft() + 8;
        int top = screen.getGuiTop() + 17;
        ps.translate(left, top, 0);

        final List<Map.Entry<ResourceLocation, ModTabSection>> sections = SectionManager.SECTIONS.entrySet().stream()
                .sorted(Map.Entry.comparingByValue())
                .toList();

        for (final Map.Entry<ResourceLocation, ModTabSection> entry : sections) {
            ResourceLocation id = entry.getKey();

            ModTabSection section = entry.getValue();

            int yValue = SECTION_Y_VALUES.getInt(id);
            final int sectionRow = (yValue - CURRENT_ROW);
            if(sectionRow < 0 || sectionRow > 4) continue;

            Font font = Minecraft.getInstance().font;
            int x = 0;
            int y = sectionRow * 18;
            int w = 162;
            int h = 18;

            ResourceLocation bannerTexture = section.sprite();

            if(section.animateOnHover()) {
                boolean isHovering = mouseX >= left + x && mouseX <= left + x + w && mouseY >= top + y && mouseY <= top + y + h;
                setPlaying(bannerTexture, isHovering);
            }

            graphics.blitSprite(bannerTexture, x, y, w, h);

            Component text = section.title().text();
            int textWidth = font.width(text);

            graphics.fill(x + 2, y + 2, x + textWidth + 8, y + h - 2, section.title().background());

            int light = section.title().color();
            int dark = section.title().secondaryColor().orElse(darken(light, 0.2f));
            drawAuraText(graphics, text, dark, light, x + 5, y + 5);
        }
        ps.popPose();
        RenderSystem.disableDepthTest();
    }

    public static void drawAuraText(GuiGraphics graphics, Component text, int color1, int color2, int x, int y) {
        Font font = Minecraft.getInstance().font;
        Window window = Minecraft.getInstance().getWindow();
        float scale = (float) window.getGuiScale();

        graphics.drawString(font, text, x, y, color1, false);

        PoseStack ps = graphics.pose();
        ps.pushPose();
        ps.translate(0, 0, 1);
        Matrix4f pose = ps.last().copy().pose();
        Vector3f position = pose.transformPosition(new Vector3f(x, y, 0));
        Vector3f corner = pose.transformPosition(new Vector3f(x + font.width(text), y + font.lineHeight / 1.8f, 0));

        position.mul(scale);
        corner.mul(scale);
        int height = (int) (corner.y - position.y);
        int width = (int) (corner.x - position.x);
        RenderSystem.enableScissor(
                (int) position.x,
                window.getHeight() - (int) position.y - height,
                width,
                height
        );

        graphics.drawString(font, text, x, y, color2, false);

        RenderSystem.disableScissor();
        ps.popPose();
    }

    public static void processItems(final Iterable<ItemStack> itemsToProcess, Function<ResourceLocation, ModTabSection> sectionLookup, final Consumer<ItemStack> displayItems, final Consumer<ItemStack> searchItems) {
        SECTION_Y_VALUES.clear();

        final Map<ModTabSection, List<ItemStack>> sectionMap = new HashMap<>();

        final Map<ModTabSection, ResourceLocation> sectionToIdMap = new HashMap<>();

        for (ItemStack stack : itemsToProcess) {
            ResourceLocation sectionId = stack.get(ModComponents.TAB_SECTION_ID.get());
            if (sectionId == null) continue;

            ModTabSection section = sectionLookup.apply(sectionId);
            if (section != null) {
                sectionMap.computeIfAbsent(section, (s) -> new LinkedList<>()).add(stack);
                sectionToIdMap.putIfAbsent(section, sectionId);
            }
        }

        for (int i = 0; i < 9; i++) {
            displayItems.accept(ItemStack.EMPTY);
        }

        int y = 0;
        final List<ModTabSection> sectionKeys = sectionMap.keySet().stream().sorted().toList();

        for (int index = 0; index < sectionKeys.size(); index++) {
            final ModTabSection key = sectionKeys.get(index);
            final ResourceLocation id = sectionToIdMap.get(key);

            if (id != null) {
                SECTION_Y_VALUES.put(id, y);
            }

            int itemCount = 0;
            final List<ItemStack> sectionItems = sectionMap.get(key);
            for (ItemStack item : sectionItems) {
                displayItems.accept(item);
                searchItems.accept(item);
                itemCount++;
            }

            final int rowCount = (int) Math.ceil(itemCount / 9.0f);
            y += rowCount + 1;

            if (index == sectionKeys.size() - 1) {
                break;
            }

            int padding = 9 - (itemCount % 9);
            if (padding < 9) {
                padding += 9;
            }
            for (int i = 0; i < padding; i++) {
                displayItems.accept(ItemStack.EMPTY);
            }
        }
    }

    public static void setPlaying(ResourceLocation resourceLocation, boolean playing) {
        TextureAtlasSprite sprite = Minecraft.getInstance().getGuiSprites().getSprite(resourceLocation);

        TickerExtension ticker = ((SpriteContentsExtension) sprite.contents()).lel$getTicker();
        if(ticker != null) {
            ticker.lel$setPlaying(playing);
        }
    }
}