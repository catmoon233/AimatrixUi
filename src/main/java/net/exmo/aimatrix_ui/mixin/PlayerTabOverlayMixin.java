package net.exmo.aimatrix_ui.mixin;

import net.exmo.aimatrix_ui.content.data.PlayerStats;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerTabOverlay;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.Scoreboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * @author canyuesama
 */
@Mixin(PlayerTabOverlay.class)
public class PlayerTabOverlayMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    public void render(GuiGraphics gg, int screenWidth, Scoreboard scoreboard, Objective objective, CallbackInfo ci) {
        // 取消原Tab渲染
        ci.cancel();

        Minecraft mc = Minecraft.getInstance();
        Font font = mc.font;

        // 定义颜色常量
        final int BG_COLOR = 0xFF303030;  // 暗灰色背景
        final int PANEL_COLOR = 0xFF505050; // 灰色面板
        final int TEXT_COLOR = 0xFFFFFFFF; // 白色文字

        // 计算面板尺寸
        int panelWidth = 150;
        int panelHeight = 120;
        int padding = 10;

        // 左侧面板（红队）
        gg.fill(padding, padding, padding + panelWidth, padding + panelHeight, 0xFF8B0000); // 红色背景
        gg.fill(padding + 2, padding + 2, padding + panelWidth - 2, padding + panelHeight - 2, BG_COLOR);

        // 右侧面板（蓝队）
        gg.fill(screenWidth - padding - panelWidth, padding,
                screenWidth - padding, padding + panelHeight, 0xFF00008B);
        gg.fill(screenWidth - padding - panelWidth + 2, padding + 2,
                screenWidth - padding - 2, padding + panelHeight - 2, BG_COLOR);

        // 绘制标题
        gg.drawString(font, "RED TEAM", padding + 10, padding + 5, TEXT_COLOR);
        gg.drawString(font, "BLUE TEAM", screenWidth - padding - panelWidth + 10, padding + 5, TEXT_COLOR);

        // 模拟玩家数据（需要根据实际数据源调整）
        List<PlayerStats> redPlayers = getTeamPlayers("Red");
        List<PlayerStats> bluePlayers = getTeamPlayers("Blue");

        // 绘制红队玩家
        int yOffset = 25;
        for (PlayerStats player : redPlayers) {
            drawPlayerStats(gg, font, player, padding + 5, padding + yOffset, TEXT_COLOR);
            yOffset += 15;
        }

        // 绘制蓝队玩家
        yOffset = 25;
        for (PlayerStats player : bluePlayers) {
            drawPlayerStats(gg, font, player, screenWidth - padding - panelWidth + 5, padding + yOffset, TEXT_COLOR);
            yOffset += 15;
        }
    }

    // 绘制单个玩家的KDA信息
    private void drawPlayerStats(GuiGraphics gg, Font font, PlayerStats stats, int x, int y, int color) {
        String kdaText = String.format("%s  K:%d D:%d A:%d",
                stats.name, stats.kills, stats.deaths, stats.assists);
        gg.drawString(font, kdaText, x, y, color);
    }

    // 模拟玩家数据类


    // 模拟数据获取方法（需要根据实际游戏逻辑替换）
    private List<PlayerStats> getTeamPlayers(String team) {
        // 实际开发中应从游戏数据中获取
        List<PlayerStats> players = new ArrayList<>();
        if (team.equals("red")) {
            players.add(new PlayerStats("Player1", 5, 3, 2));
            players.add(new PlayerStats("Player2", 3, 4, 1));
        } else {
            players.add(new PlayerStats("Player3", 4, 2, 3));
            players.add(new PlayerStats("Player4", 2, 5, 4));
        }
        return players;
    }
}
