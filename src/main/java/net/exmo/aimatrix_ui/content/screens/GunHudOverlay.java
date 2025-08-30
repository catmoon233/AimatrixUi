package net.exmo.aimatrix_ui.content.screens;

import com.atsuishio.superbwarfare.init.ModItems;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.tacz.guns.GunMod;
import com.tacz.guns.api.TimelessAPI;
import com.tacz.guns.api.client.gameplay.IClientPlayerGunOperator;
import com.tacz.guns.api.entity.IGunOperator;
import com.tacz.guns.api.item.IAmmo;
import com.tacz.guns.api.item.IAmmoBox;
import com.tacz.guns.api.item.IGun;
import com.tacz.guns.api.item.gun.FireMode;
import com.tacz.guns.client.input.FireSelectKey;
import com.tacz.guns.client.input.ReloadKey;
import com.tacz.guns.client.resource.GunDisplayInstance;
import com.tacz.guns.client.resource.index.ClientGunIndex;
import com.tacz.guns.client.resource.pojo.display.gun.AmmoCountStyle;
import com.tacz.guns.config.client.RenderConfig;
import com.tacz.guns.resource.pojo.data.gun.Bolt;
import com.tacz.guns.resource.pojo.data.gun.GunData;
import com.tacz.guns.util.AttachmentDataUtils;
import net.exmo.aimatrix_ui.Aimatrix_ui;
import net.minecraft.SharedConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.TntBlock;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.gui.overlay.IGuiOverlay;
import net.minecraftforge.fml.ModList;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.text.DecimalFormat;

public class GunHudOverlay implements IGuiOverlay {
    private static final ResourceLocation SEMI = ResourceLocation.tryBuild(GunMod.MOD_ID, "textures/hud/fire_mode_semi.png");
    private static final ResourceLocation AUTO = ResourceLocation.tryBuild(GunMod.MOD_ID, "textures/hud/fire_mode_auto.png");
    private static final ResourceLocation BURST = ResourceLocation.tryBuild(GunMod.MOD_ID, "textures/hud/fire_mode_burst.png");
    private static final ResourceLocation ECONY = ResourceLocation.tryBuild(Aimatrix_ui.MODID, "textures/overlay/mode_ui/economy.png");
    private static final ResourceLocation BOMB = ResourceLocation.tryBuild(Aimatrix_ui.MODID, "textures/overlay/mode_ui/bomb.png");
    private static final ResourceLocation SWORD = ResourceLocation.tryBuild(Aimatrix_ui.MODID, "textures/overlay/mode_ui/iron_sword.png");
    private static final ResourceLocation SHEARS = ResourceLocation.tryBuild(Aimatrix_ui.MODID, "textures/overlay/mode_ui/shears.png");
    private static final ResourceLocation HEATBAR = ResourceLocation.tryBuild(GunMod.MOD_ID, "textures/hud/heat_bar.png");
    private static final ResourceLocation HEATBASE = ResourceLocation.tryBuild(GunMod.MOD_ID, "textures/hud/heat_base.png");
    public static final ResourceLocation ICON_BACKGROUND = ResourceLocation.tryBuild("aimatrix_ui", "textures/overlay/mode_ui/conquest_ally_low.png");
    public static final ResourceLocation ICON_BACKGROUND2 = ResourceLocation.tryBuild("aimatrix_ui", "textures/overlay/mode_ui/conquest_ally_low_f.png");

    private static final DecimalFormat CURRENT_AMMO_FORMAT = new DecimalFormat("");
    private static final DecimalFormat CURRENT_AMMO_FORMAT_PERCENT = new DecimalFormat("000%");
    private static final DecimalFormat INVENTORY_AMMO_FORMAT = new DecimalFormat("");
    private static long checkAmmoTimestamp = -1L;
    private static int cacheMaxAmmoCount = 0;
    private static int cacheInventoryAmmoCount = 0;

    private static final int MAX_AMMO_COUNT = 9999;
    /**
     * 判断字符串是否为整数，如果是则返回其值，否则返回 null。
     *
     * @param str 输入的字符串
     * @return 如果是整数，返回对应的整数值；否则返回 null
     */
    public static Integer getIntegerValue(String str) {
        if (str == null || str.isEmpty()) {
            return null; // 空字符串或 null 直接返回 null
        }
        try {
            // 尝试将字符串解析为整数
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            // 捕获异常，说明字符串不是有效的整数
            return null;
        }
    }
    public static ResourceLocation getKeyImage(String s){
        return ResourceLocation.tryBuild("aimatrix_ui", "textures/overlay/key_image/key_" + s + ".png");
    }
    public static void renderKey(GuiGraphics gg, KeyMapping keyMapping, int keyX, int keyY){
        String keyText = keyMapping.getTranslatedKeyMessage().getString().toLowerCase();
        // 按键背景
        //int textWidth = Minecraft.getInstance().font.width(keyText);
//        gg.fill(keyX - 1, keyY , keyX + 7, keyY + 8, Color.white.getRGB());
//
//        // 按键文字
//
//        Integer integerValue = getIntegerValue(keyText);
//        gg.drawString(Minecraft.getInstance().font, keyText, keyX + (integerValue!=null&&integerValue<10?1:0), keyY, Color.BLACK.getRGB(), false);
        gg.blit(getKeyImage(keyText), keyX-3, keyY, 0, 0, 10, 10, 10, 10);
    }
    @Override
    public void render(ForgeGui gui, GuiGraphics graphics, float partialTick, int width, int height) {
        width -= 12;
        height += 8;

        if (!RenderConfig.GUN_HUD_ENABLE.get()) {
            return;
        }

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (!(player instanceof IClientPlayerGunOperator)) {
            return;
        }
        ItemStack stack = player.getMainHandItem();
        Font font = mc.font;
        net.minecraft.client.Options options = Minecraft.getInstance().options;
        if ((stack.getItem() instanceof IGun iGun)) {


            ResourceLocation gunId = iGun.getGunId(stack);

            GunData gunData = TimelessAPI.getClientGunIndex(gunId).map(ClientGunIndex::getGunData).orElse(null);
            GunDisplayInstance display = TimelessAPI.getGunDisplay(stack).orElse(null);
            if (gunData == null || display == null) {
                return;
            }

            // 是否背包直读
            boolean useInventoryAmmo = iGun.useInventoryAmmo(stack);
            // 是否使用虚拟备弹
            boolean useDummyAmmo = iGun.useDummyAmmo(stack);
            // 是否完全过热
            boolean overheatLocked = gunData.hasHeatData() && iGun.isOverheatLocked(stack);
            // 当前枪械弹药数
            int ammoCount = useInventoryAmmo ? cacheInventoryAmmoCount + (iGun.hasBulletInBarrel(stack) && gunData.getBolt() != Bolt.OPEN_BOLT ? 1 : 0) :
                    iGun.getCurrentAmmoCount(stack) + (iGun.hasBulletInBarrel(stack) && gunData.getBolt() != Bolt.OPEN_BOLT ? 1 : 0);
            ammoCount = Math.min(ammoCount, MAX_AMMO_COUNT);
            // 弹药颜色
            int ammoCountColor;
            if (ammoCount < (cacheMaxAmmoCount * 0.25) && ammoCount < 10 || overheatLocked) {
                // 红色
                ammoCountColor = 0xFF5555;
            } else {
                // 如果背包直读并且使用虚拟备弹为青色，否则背包直读为黄色，其他为白色
                ammoCountColor = useInventoryAmmo && useDummyAmmo ? 0x55FFFF : useInventoryAmmo ? 0xFFFF55 : 0xFFFFFF;
            }
            // 备弹颜色
            int inventoryAmmoCountColor;
            if (!useInventoryAmmo && useDummyAmmo) {
                inventoryAmmoCountColor = 0x55FFFF;
            } else {
                inventoryAmmoCountColor = 0xAAAAAA;
            }

            // 当前枪械弹药数显示
            String currentAmmoCountText;
            if (display.getAmmoCountStyle() == AmmoCountStyle.PERCENT) {
                // 百分比模式
                currentAmmoCountText = CURRENT_AMMO_FORMAT_PERCENT.format((float) ammoCount / (cacheMaxAmmoCount == 0 ? 1f : cacheMaxAmmoCount));
            } else {
                // 普通模式
                currentAmmoCountText = CURRENT_AMMO_FORMAT.format(ammoCount);
            }

            // 备弹数显示 (背包直读模式不显示备弹)
            String inventoryAmmoCountText = useInventoryAmmo ? "" : INVENTORY_AMMO_FORMAT.format(cacheInventoryAmmoCount);
            if (!useInventoryAmmo && gunData.getReloadData().isInfinite()) {
                inventoryAmmoCountText = "∞";
            }

            // 计算弹药数
            handleCacheCount(player, stack, gunData, iGun, useInventoryAmmo);

            // 竖线
            //    graphics.fill(width - 75, height - 43, width - 74, height - 25, 0xFFFFFFFF);

            PoseStack poseStack = graphics.pose();


            // 数字
            poseStack.pushPose();
            poseStack.scale(1.5f, 1.5f, 1);
            graphics.drawString(font, currentAmmoCountText, (width - 60) / 1.5f, (height - 40) / 1.5f, ammoCountColor, false);
            poseStack.popPose();

            poseStack.pushPose();
            poseStack.scale(0.8f, 0.8f, 1);
            graphics.drawString(font, inventoryAmmoCountText, (width - 60 + mc.font.width(currentAmmoCountText) * 1.5f - mc.font.width(inventoryAmmoCountText) * 0.8f) / 0.8f, (int) ((height - 40 + font.lineHeight * 1.5) / 0.8f), inventoryAmmoCountColor, false);
            poseStack.popPose();

            ResourceLocation hudTexture = display.getHUDTexture();
            @Nullable ResourceLocation hudEmptyTexture = display.getHudEmptyTexture();

            if (ammoCount <= 0 || overheatLocked) {
                if (hudEmptyTexture == null) {
                    RenderSystem.setShaderColor(1, 0.3f, 0.3f, 1);
                } else {
                    hudTexture = hudEmptyTexture;
                }
            }
            // 渲染枪械图标
            graphics.blit(hudTexture, width - 117, height - 44, 0, 0, 39, 13, 39, 13);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            FireMode fireMode = IGun.getMainHandFireMode(player);
            ResourceLocation fireModeTexture = switch (fireMode) {
                case AUTO -> AUTO;
                case BURST -> BURST;
                default -> SEMI;
            };

            graphics.blit(fireModeTexture, (int) (width - 113), height - 29, 0, 0, 10, 10, 10, 10);
            graphics.fill(width - 113, height - 19, width - 103, height - 18, 0xFFFFFFFF);

        }
        if (player.getMainHandItem().getItem() == Items.IRON_SWORD){
            graphics.blit(SWORD, width - 109, height - 44, 0, 0, 39, 13, 39, 13);
        }
        if (!player.getInventory().getItem(0).isEmpty()) {
            renderKey(graphics, options.keyHotbarSlots[0], (int) (width - 100), height - 27);
        }
        if (!player.getInventory().getItem(1).isEmpty()) {
            renderKey(graphics, options.keyHotbarSlots[1], (int) (width - 92), height - 27);
        }
        if (!player.getInventory().getItem(2).isEmpty()) {
            renderKey(graphics, options.keyHotbarSlots[2], (int) (width - 84), height - 27);
        }
//        // 模组版本信息
//        String minecraftVersion = SharedConstants.getCurrentVersion().getName();
//        String modVersion = ModList.get().getModFileById(GunMod.MOD_ID).versionString();
//        String debugInfo = String.format("%s-%s", minecraftVersion, modVersion);
//        // 文本
//        poseStack.pushPose();
//        poseStack.scale(0.5f, 0.5f, 1);
//        graphics.drawString(font, debugInfo, (int) ((width - 70) / 0.5f), (int) ((height - 29f) / 0.5f), 0xffaaaaaa);
//        poseStack.popPose();


        // 渲染开火模式图标



        {
            ItemStack item1 = player.getInventory().getItem(8);
            if (!item1.isEmpty() && item1.getItem() == Items.CLOCK) {
                graphics.blit(ResourceLocation.tryBuild("aimatrix_ui", "textures/overlay/tacz/shop.png"), width - 22, height - 45, 0, 0, 16, 16, 16, 16);
                KeyMapping fifthHotbarKey = options.keyHotbarSlots[8];
                renderKey(graphics, fifthHotbarKey, width - 16, height - 28);
            }



            ItemStack item = player.getInventory().getItem(9);
            boolean isBlack = item.getItem() == Items.BLACK_STAINED_GLASS_PANE;
            if (!item.isEmpty() &&( item.getItem() == Items.LIME_STAINED_GLASS_PANE || item.getItem() == Items.RED_STAINED_GLASS_PANE || isBlack)) {
                graphics.pose().pushPose();

                graphics.pose().scale(0.9f, 0.9f, 1f);
                graphics.blit(ECONY, (int) ((int) (2/0.9)), (int) ((height-26)/0.9),0,0,16,16,16,16);
                graphics.drawString(font, String.valueOf((isBlack ? 0 : item.getCount())), (int) (18/0.9), (int) ((height- font.lineHeight-12)/0.9),Color.white.getRGB());
                graphics.pose().popPose();
            }
    }
        {
            ItemStack item = player.getInventory().getItem(5);
            ItemStack item1 = player.getInventory().getItem(6);
            if (!item.isEmpty()) {
                graphics.renderItem(item, (int) (width - 45), (int) (height - 72));
                renderKey(graphics, options.keyHotbarSlots[5], width - 40, height - 55);
            }
            if (!item1.isEmpty()) {
                graphics.renderItem(item1, (int) (width - 45), (int) (height - 102));
                renderKey(graphics, options.keyHotbarSlots[6], width - 40, height - 86);
            }
        }
        {



            ItemStack item = player.getInventory().getItem(3);
            if (!item.isEmpty()) {
                KeyMapping fifthHotbarKey = options.keyHotbarSlots[3];
                boolean b = item.getItem() == Items.TNT;
                boolean b1 = item.getItem() == Items.SHEARS;
                if (b || b1) {
                    graphics.blit(b ? BOMB : SHEARS, width-22+ (b ? -1 : 0), (int) (height - 104  ),0,0,20,20,20,20);
                    renderKey(graphics, fifthHotbarKey, width-16, height - 86);

                }
            }
    }

        // 图标渲染
        RenderSystem.enableDepthTest();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        ItemStack item = player.getInventory().getItem(18);

        if (!item.isEmpty()){
            float progress = Math.max(0, (float) player.experienceLevel / 100);
            progress = Math.min(1, progress);
            graphics.fill(width - 21 + (int) (16* progress), height - 73, (int) (width - 21 + 16), height - 74, Color.darkGray.getRGB());
            graphics.fill(width - 21, height - 73, width - 21 + (int) (16 * progress), height - 74, Color.white.getRGB());
            graphics.blit(progress==1 ? ICON_BACKGROUND : ICON_BACKGROUND2, width - 21, height - 72, 0, 0, 16, 16, 16, 16);

            graphics.pose().pushPose();
            graphics.pose().scale(0.8f, 0.8f, 1f);
            graphics.renderItem(item, (int) ((width - 19)/0.8f), (int) ((height - 70)/0.8f));
            graphics.pose().popPose();


            KeyMapping fifthHotbarKey = options.keyHotbarSlots[4];
            renderKey(graphics, fifthHotbarKey, width - 16, height - 55);
        }
        ProjectileStack projectileStack = ProjectileStack.fromPlayer(player);
        if (projectileStack != null) {
            projectileStack.render(graphics, width - 45, height - 45, font);
        }
        if ((stack.getItem() instanceof IGun iGun)) {

        }
        // 获取图标

    }

    enum ProjectileType{
        blu_mine,
        hand_grenade,
        rgo_grenade,
        smoke,
        portable_bunker

    }
    static record ProjectileStack(ProjectileType projectileType, int count,ItemStack itemStack){
        public void render(GuiGraphics graphics, int x, int y,Font font){
            net.minecraft.client.Options options = Minecraft.getInstance().options;
            KeyMapping fifthHotbarKey = options.keyHotbarSlots[7];
            graphics.blit(ResourceLocation.tryBuild("aimatrix_ui", "textures/overlay/tacz/" + projectileType.name() + ".png"), x, y, 0, 0, 16, 16, 16, 16);
            graphics.drawString(font ,String.valueOf(count), x + 15, y + 3, 0xFFFFFFFF);
            renderKey(graphics, fifthHotbarKey, x + 6, y+17);
        }
        public static ProjectileStack fromPlayer(LocalPlayer player){
            var item = player.getInventory().getItem(7);
            if (!item.isEmpty()) {
                Item theItem = item.getItem();
                if (theItem == ModItems.HAND_GRENADE.get()) {
                    return new ProjectileStack(ProjectileType.hand_grenade, item.getCount(), item);
                } else if (theItem == ModItems.BLU_43_MINE.get()) {
                    return new ProjectileStack(ProjectileType.blu_mine, item.getCount(), item);
                } else if (theItem == ModItems.RGO_GRENADE.get()) {
                    return new ProjectileStack(ProjectileType.rgo_grenade, item.getCount(), item);
                } else if (theItem == Items.SNOWBALL) {
                    return new ProjectileStack(ProjectileType.smoke, item.getCount(), item);
                }
            }
            return null;
        }
    }
    private static void handleCacheCount(LocalPlayer player, ItemStack stack, GunData gunData, IGun iGun, boolean useInventoryAmmo) {
        // 0.05 秒 (1 tick) 检查一次
        if ((System.currentTimeMillis() - checkAmmoTimestamp) > 50) {
            checkAmmoTimestamp = System.currentTimeMillis();
            // 当前枪械的总弹药数
            cacheMaxAmmoCount = AttachmentDataUtils.getAmmoCountWithAttachment(stack, gunData);
            // 玩家背包弹药数
            if (IGunOperator.fromLivingEntity(player).needCheckAmmo()) {
                if (iGun.useDummyAmmo(stack)) {
                    // 缓存虚拟弹药数
                    cacheInventoryAmmoCount = iGun.getDummyAmmoAmount(stack);
                } else {
                    // 缓存背包内的弹药数
                    handleInventoryAmmo(stack, player.getInventory());
                }
            } else {
                cacheInventoryAmmoCount = MAX_AMMO_COUNT;
            }
            if (useInventoryAmmo) {
                iGun.setCurrentAmmoCount(stack, cacheInventoryAmmoCount);
            }
        }
    }

    private static void handleInventoryAmmo(ItemStack stack, Inventory inventory) {
        cacheInventoryAmmoCount = 0;
        for (int i = 0; i < inventory.getContainerSize(); i++) {
            ItemStack inventoryItem = inventory.getItem(i);
            if (inventoryItem.getItem() instanceof IAmmo iAmmo && iAmmo.isAmmoOfGun(stack, inventoryItem)) {
                cacheInventoryAmmoCount += inventoryItem.getCount();
            }
            if (inventoryItem.getItem() instanceof IAmmoBox iAmmoBox && iAmmoBox.isAmmoBoxOfGun(stack, inventoryItem)) {
                // 创造模式弹药箱？直接返回 9999
                if (iAmmoBox.isAllTypeCreative(inventoryItem) || iAmmoBox.isCreative(inventoryItem)) {
                    cacheInventoryAmmoCount = 9999;
                    return;
                }
                cacheInventoryAmmoCount += iAmmoBox.getAmmoCount(inventoryItem);
            }
        }
    }
}
