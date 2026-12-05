package com.eeeab.animate.client.gui;

import com.eeeab.animate.server.animation.AnimatedEntity;
import com.eeeab.animate.server.animation.Animation;
import com.eeeab.animate.server.inventory.AnimationControllerMenu;
import com.eeeab.animate.server.message.MessagePlayAnimation;
import com.eeeab.eeeabsmobs.EEEABMobs;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import org.apache.commons.lang3.ArrayUtils;
import org.jetbrains.annotations.NotNull;

import java.util.regex.Pattern;

public class AnimationControllerScreen extends AbstractContainerScreen<AnimationControllerMenu> {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath(EEEABMobs.MOD_ID, "textures/gui/animation_controller.png");
    private static final Pattern NUMBER_PATTERN = Pattern.compile("-?\\d+");
    private final Entity animationEntity;
    private final Component chatComponent;
    EditBox animationIndexEdit;
    Button playButton;

    public AnimationControllerScreen(AnimationControllerMenu container, Inventory inventory, Component text) {
        super(container, inventory, text, 80, 83);
        this.chatComponent = text;
        this.animationEntity = container.animationEntity;
    }

    @Override
    public void extractBackground(@NotNull GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY, float partialTicks) {
        super.extractBackground(guiGraphics, mouseX, mouseY, partialTicks);
        guiGraphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == InputConstants.KEY_ESCAPE) {
            return close();
        }
        if (animationIndexEdit.isFocused()) {
            return animationIndexEdit.keyPressed(event);
        }
        return super.keyPressed(event);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor guiGraphics, int mouseX, int mouseY) {
        guiGraphics.text(this.font, this.chatComponent, this.imageWidth / 2 - this.font.width(this.chatComponent) / 2, 6, 0xFF404040, false);
    }

    @Override
    public void onClose() {
        super.onClose();
    }

    @Override
    public void init() {
        super.init();
        animationIndexEdit = new EditBox(this.font, this.leftPos + 9, this.topPos + 32, 61, 18, Component.empty()) {
            @Override
            public void moveCursorTo(int pos, boolean select) {
                super.moveCursorTo(pos, select);
                doSuggestionMsg();
            }

            @Override
            public void insertText(@NotNull String text) {
                super.insertText(text);
                doSuggestionMsg();
            }

            private void doSuggestionMsg() {
                int length = -1;
                if (animationEntity instanceof AnimatedEntity animatedEntity && animatedEntity.getAnimations() != null) {
                    length = animatedEntity.getAnimations().length;
                }
                setSuggestion(getValue().isEmpty() ? Component.literal(length > 0 ? "index[0-" + length + ")" : "index[0]").getString() : null);
            }
        };
        animationIndexEdit.setMaxLength(4);
        this.addRenderableWidget(this.animationIndexEdit);
        playButton = Button.builder(Component.literal("play"), e -> {
            if (animationEntity instanceof AnimatedEntity animatedEntity) {
                String value = animationIndexEdit.getValue();
                Animation[] animations = animatedEntity.getAnimations();
                if (animations != null && isInteger(value)) {
                    int index = Integer.parseInt(value);
                    if (index >= 0 && index < animations.length) {
                        Animation animation = animations[index];
                        Animation nowAnimation = animatedEntity.getAnimation();
                        if (animation != null && (AnimatedEntity.NO_ANIMATION == nowAnimation || nowAnimation.isLooping())) {
                            ClientPacketDistributor.sendToServer(new MessagePlayAnimation(animationEntity.getId(), ArrayUtils.indexOf(animations, animation)));
                            close();
                        }
                    }
                }
                e.playDownSound(Minecraft.getInstance().getSoundManager());
            }
        }).bounds(this.leftPos + 17, this.topPos + 57, 46, 20).build();
        this.addRenderableWidget(playButton);
    }

    private boolean close() {
        if (this.minecraft != null && this.minecraft.player != null) {
            this.minecraft.player.closeContainer();
            return true;
        }
        return false;
    }

    private static boolean isInteger(String str) {
        return str != null && NUMBER_PATTERN.matcher(str).matches();
    }
}
