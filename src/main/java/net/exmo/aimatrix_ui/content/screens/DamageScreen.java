package net.exmo.aimatrix_ui.content.screens;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.exmo.aimatrix_ui.content.data.ClientDamageData;
import net.exmo.aimatrix_ui.content.data.DamageDisplayData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.client.gui.spectator.SpectatorMenu;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;

@Mod.EventBusSubscriber(value = Dist.CLIENT)
public class DamageScreen {
    public static final ResourceLocation HEALTH_BAR_TEXTURE = ResourceLocation.tryBuild("aimatrix_ui", "textures/overlay/tacz/health_bar.png");
    public static final ResourceLocation HEALTH_BAR_FULL_TEXTURE = ResourceLocation.tryBuild("aimatrix_ui", "textures/overlay/tacz/health_bar_full.png");
   // public static final ResourceLocation HEALTH_BAR_FULL_GRAY_TEXTURE = ResourceLocation.tryBuild("aimatrix_ui", "textures/overlay/tacz/health_bar_full_gray.png");
   // 动画相关变量
   private static float animatedHealth = 0.0f;
    private static float lastHealth = 0.0f;
    private static long lastHealthUpdateTime = 0;
    private static final long ANIMATION_DURATION = 450; // 血量变化动画持续时间（毫秒）

    // 高亮效果相关变量
    private static long highlightStartTime = 0;
    private static boolean isHighlighting = false;
    private static final long HIGHLIGHT_DURATION = 100; // 高亮效果总持续时间（毫秒）
    private static final long HIGHLIGHT_PEAK_TIME = 20; // 高亮达到峰值的时间（毫秒）
    private static final float MAX_HIGHLIGHT_ALPHA = 0.8f; // 最大高亮透明度

    // 恢复动画相关变量
    private static long healStartTime = 0; // 新增恢复动画计时
    private static float pendingHealAmount = 0.0f; // 新增待显示恢复量

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void eventHandler(RenderGuiEvent.Pre event) {
        int w = event.getWindow().getGuiScaledWidth();
        int h = event.getWindow().getGuiScaledHeight();

        List<UUID> toRemove = new ArrayList<>();
        ClientDamageData.DAMAGE_MAP.forEach((k, v) -> {

           if (System.currentTimeMillis() - v.getTimestamp() >= 4000 ) {
               toRemove.add( k);
           }
        });
        toRemove.forEach(ClientDamageData.DAMAGE_MAP::remove);


        GuiGraphics gg = event.getGuiGraphics();
        Font font = Minecraft.getInstance().font;
        RenderSystem.disableDepthTest();
        RenderSystem.depthMask(false);
        RenderSystem.enableBlend();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        RenderSystem.setShaderColor(1, 1, 1, 1);

        int centerX = w / 2;  // 准心X坐标
        int centerY = h / 2;  // 准心Y坐标
        renderDamage(gg, centerX, centerY, font);
        renderHealthBar(gg, centerX, h);


        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1, 1, 1, 1);
    }

    public static void renderHealthBar(GuiGraphics gg, int centerX, int h) {

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) {
            return;
        }
        if (player.isSpectator()) {
            return;
        }

        float currentHealth = player.getHealth();
        float maxHealth = player.getMaxHealth();
        float v = currentHealth / maxHealth;
        if (v >0.99) {
            v = 1.0f;
        }
        float targetHealthProgress = v;

        // 检测血量变化
        boolean healthChanged = currentHealth != lastHealth;
        if (healthChanged) {
            if (currentHealth > lastHealth) {
                // 新增恢复动画逻辑
                pendingHealAmount = currentHealth - lastHealth;
                healStartTime = System.currentTimeMillis();
            } else {
                // 原有高亮逻辑
                isHighlighting = true;
                highlightStartTime = System.currentTimeMillis();
            }
            lastHealth = currentHealth;
            lastHealthUpdateTime = System.currentTimeMillis();
        }

        // 更新高亮效果
        float highlightAlpha = 0.0f;
        if (isHighlighting) {
            long elapsedSinceHighlight = System.currentTimeMillis() - highlightStartTime;

            if (elapsedSinceHighlight < HIGHLIGHT_DURATION) {
                // 使用缓动函数创建平滑的高亮动画
                if (elapsedSinceHighlight < HIGHLIGHT_PEAK_TIME) {
                    // 上升阶段：从0到峰值
                    float progress = elapsedSinceHighlight / (float)HIGHLIGHT_PEAK_TIME;
                    // 使用二次缓动函数
                    highlightAlpha = MAX_HIGHLIGHT_ALPHA * progress * progress;
                } else {
                    // 下降阶段：从峰值到0
                    float progress = (elapsedSinceHighlight - HIGHLIGHT_PEAK_TIME) /
                            (float)(HIGHLIGHT_DURATION - HIGHLIGHT_PEAK_TIME);
                    // 使用二次缓动函数的反向
                    highlightAlpha = MAX_HIGHLIGHT_ALPHA * (1 - progress * progress);
                }
            } else {
                // 高亮结束
                isHighlighting = false;
                highlightAlpha = 0.0f;
            }
        }

        // 计算血量动画进度
        long elapsed = System.currentTimeMillis() - lastHealthUpdateTime;
        float animationProgress = Math.min(elapsed / (float)ANIMATION_DURATION, 1.0f);

        // 使用缓动函数使动画更平滑
        float easeOut = 1 - (1 - animationProgress) * (1 - animationProgress);

        // 更新动画血量
        if (animationProgress < 1.0f) {
            // 正在播放动画
            float startHealth = animatedHealth;
            animatedHealth = startHealth + (targetHealthProgress - startHealth) * easeOut;
        } else {
            // 动画结束，直接使用目标值
            animatedHealth = targetHealthProgress;
        }

        // 渲染血条背景 - 使用计算出的高亮透明度
        if (highlightAlpha > 0) {
            // 设置高亮颜色和透明度
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, highlightAlpha);
            gg.blit(HEALTH_BAR_TEXTURE, centerX - 106, h - 20, 0, 0, 212, 4, 212, 4);
            // 恢复默认颜色
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
        } else {
            // 正常渲染背景
            gg.blit(HEALTH_BAR_TEXTURE, centerX - 106, h - 20, 0, 0, 212, 4, 212, 4);
        }

        // 新增血量数字显示
        int currentDisplay = (int) Math.ceil(currentHealth); // 向上取整
        int maxDisplay = (int) maxHealth;
        String currentStr = String.valueOf(currentDisplay);
        String slashStr = " / ";
        player.isSpectator();

        String maxStr = String.valueOf(maxDisplay);
        
        Font font = Minecraft.getInstance().font;
        int textY = h - 34; // 数字显示在血条上方
        int totalWidth = font.width(currentStr) + font.width(slashStr) + font.width(maxStr);
        int textX = centerX - totalWidth / 2;

        gg.pose().pushPose();
        gg.pose().scale(1.2f, 1.2f, 1.0f);
        // 渲染当前血量
        gg.drawString(font, currentStr, textX/1.2f, textY/1.2f, v <=0.25 ? Color.red.getRGB() : 0xFFFFFF, true);
        // 渲染斜杠
        gg.drawString(font, slashStr, (textX + font.width(currentStr))/1.2f, textY/1.2f, 0xFFFFFF, true);
        gg.pose().popPose();
        // 渲染缩小的最大血量
        gg.pose().pushPose();
        gg.pose().translate((textX + font.width(currentStr) + font.width(slashStr)), textY, 0);
        gg.pose().scale(0.96f, 0.96f, 1.0f); // 缩小到80%
        gg.drawString(font, maxStr, 0, 0, Color.gray.getRGB(), true);
        gg.pose().popPose();


        // 修改血条颜色逻辑
        if (animatedHealth < 0.25f) {
            RenderSystem.setShaderColor(1.0f, 0.0f, 0.0f, 1.0f); // 红色
        } else {
            RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f); // 默认白色
        }
        gg.blit(HEALTH_BAR_FULL_TEXTURE, centerX - 106, h - 20, 0, 0, (int)(212 * animatedHealth), 4, 212, 4);
        RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f); // 恢复颜色

        // 新增恢复动画渲染
        if (pendingHealAmount > 0) {
            long healElapsed = System.currentTimeMillis() - healStartTime;
            if (healElapsed < 100) { // 0.1秒动画
                float healRatio = pendingHealAmount / maxHealth;
                int healWidth = (int)(212 * healRatio);
                int currentWidth = (int)(212 * animatedHealth);
                int healStartX = centerX - 106 + (currentWidth - healWidth);

                RenderSystem.setShaderColor(0.0f, 1.0f, 0.0f, 1.0f); // 绿色
                gg.blit(HEALTH_BAR_FULL_TEXTURE, healStartX, h - 20, 0, 0, healWidth, 4, 212, 4);
                RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f); // 恢复颜色
            } else {
                pendingHealAmount = 0.0f; // 重置恢复量
            }
        }
    }
    public static void renderDamage(GuiGraphics gg, int centerX, int centerY, Font font) {
        AtomicInteger textOffsetY = new AtomicInteger();  // 垂直偏移量

        ClientDamageData.DAMAGE_MAP.values().stream()
                .sorted(Comparator.comparing(DamageDisplayData::getTimestamp))
                .forEach(effect -> {
                    long elapsed = System.currentTimeMillis() - effect.getTimestamp();
                    
                    // 新增淡出逻辑：2000ms总显示时间，最后500ms开始淡出
                    float alpha = 1.0f;
                    if (elapsed >= 3700) {
                        alpha = Math.max(1.0f - ((elapsed - 3700) / 300f), 0.0f);
                    }

                    // 固定位置显示
                    String damageText = String.valueOf(((int) effect.getDamage()));
                    int textWidth = font.width(damageText);
                    int textX = centerX - textWidth - 26 - (effect.getDamage()<10 ? 2 : 0);
                    int textY = centerY - font.lineHeight/2 + textOffsetY.get() +1;

                    // 绘制文本
                    int baseColor = effect.isKill() ? 0xFF0000 : 0xFFFFFF;
                    int alphaValue = (int)(alpha * 255);
                    int colorWithAlpha = (alphaValue << 24) | (baseColor & 0x00FFFFFF);

                    gg.pose().pushPose();
                    gg.pose().translate(textX, textY, 0);
                    gg.pose().scale(1.0f, 1.0f, 1); // 固定缩放

                    gg.drawString(font, damageText,  effect.getDamage() <10 ? 1 : 0, 0, colorWithAlpha, true);
                    gg.pose().popPose();

                    textOffsetY.addAndGet(font.lineHeight);
                });
    }

}
