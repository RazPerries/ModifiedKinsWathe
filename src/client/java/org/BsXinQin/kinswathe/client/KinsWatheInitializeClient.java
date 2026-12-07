package org.BsXinQin.kinswathe.client;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.client.util.WatheItemTooltips;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.BsXinQin.kinswathe.KinsWathe;
import org.BsXinQin.kinswathe.KinsWatheEntities;
import org.BsXinQin.kinswathe.KinsWatheItems;
import org.BsXinQin.kinswathe.KinsWatheRoles;
import org.BsXinQin.kinswathe.client.items.ItemExtraModel;
import org.BsXinQin.kinswathe.client.roles.technician.CaptureDeviceEntityRenderer;
import org.BsXinQin.kinswathe.packet.host.AbilityC2SPacket;
import org.agmas.noellesroles.client.NoellesrolesClient;
import org.lwjgl.glfw.GLFW;

public class KinsWatheInitializeClient {

    public static KeyBinding abilityBind;
    public static long BLACKOUT_TIME = 0;

    /// 设置技能按键
    public static void registerAbilityKey() {
        if (FabricLoader.getInstance().isModLoaded("noellesroles")) {
            if (abilityBind == null) ClientTickEvents.START_CLIENT_TICK.register(client -> {
                abilityBind = NoellesrolesClient.abilityBind;
            });
        } else if (!FabricLoader.getInstance().isModLoaded("noellesroles") && FabricLoader.getInstance().isModLoaded("starexpress")) {
            abilityBind = KeyBindingHelper.registerKeyBinding(new KeyBinding("key." + KinsWathe.MOD_ID + ".ability", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_R, "category.wathe.keybinds"));
        } else {
            abilityBind = KeyBindingHelper.registerKeyBinding(new KeyBinding("key." + KinsWathe.MOD_ID + ".ability", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.wathe.keybinds"));
        }
    }

    /// 设置有技能的角色
    public static void setRoleAbilityPackets() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (abilityBind == null) return;
            if (abilityBind.isPressed()) {
                client.execute(() -> {
                    if (MinecraftClient.getInstance().player == null) return;
                    GameWorldComponent gameWorld = GameWorldComponent.KEY.get(MinecraftClient.getInstance().player.getWorld());
                    boolean sendAbilityPacket = false;
                    Role[] rolesWithAbility = new Role[]{
                            KinsWatheRoles.HUNTER,
                            KinsWatheRoles.ROBOT,
                    };
                    for (Role role : rolesWithAbility) {
                        if (gameWorld.isRole(MinecraftClient.getInstance().player, role)) sendAbilityPacket = true;
                    }
                    if (!sendAbilityPacket) return;
                    ClientPlayNetworking.send(new AbilityC2SPacket());
                });
            }
        });
    }

    /// 注册实体渲染
    public static void registerEntityRender() {
        EntityRendererRegistry.register(KinsWatheEntities.CAPTURE_DEVICE, CaptureDeviceEntityRenderer::new);
    }

    /// 添加物品描述和模型
    public static void addItemTipAndModel() {
        ItemTooltipCallback.EVENT.register(((itemStack, tooltipContext, tooltipType, list) -> {
            //添加KinsWathe物品描述
            WatheItemTooltips.addCooldownText(KinsWatheItems.BLOWGUN, list, itemStack);
            WatheItemTooltips.addCooldownText(KinsWatheItems.CAPTURE_DEVICE, list, itemStack);
            WatheItemTooltips.addCooldownText(KinsWatheItems.HUNTING_KNIFE, list, itemStack);
            WatheItemTooltips.addCooldownText(KinsWatheItems.KNOCKOUT_DRUG, list, itemStack);
            WatheItemTooltips.addCooldownText(KinsWatheItems.MEDICAL_KIT, list, itemStack);
            WatheItemTooltips.addCooldownText(KinsWatheItems.PAN, list, itemStack);
            WatheItemTooltips.addCooldownText(KinsWatheItems.PILL, list, itemStack);
            WatheItemTooltips.addCooldownText(KinsWatheItems.POISON_INJECTOR, list, itemStack);
            WatheItemTooltips.addCooldownText(KinsWatheItems.SULFURIC_ACID_BARREL, list, itemStack);
            WatheItemTooltips.addCooldownText(KinsWatheItems.WRENCH, list, itemStack);
            WatheItemTooltips.addCooldownText(KinsWatheItems.ICON_ABILITY_COOLDOWN_REFRESH, list, itemStack);
            WatheItemTooltips.addCooldownText(KinsWatheItems.ICON_POTION_EFFECT_REFRESH, list, itemStack);
            WatheItemTooltips.addCooldownText(KinsWatheItems.ICON_POWER_RESTORATION, list, itemStack);
            WatheItemTooltips.addCooldownText(KinsWatheItems.ICON_WEAPON_COOLDOWN_REFRESH, list, itemStack);

            WatheItemTooltips.addTooltipForItem(KinsWatheItems.BLOWGUN, itemStack, list);
            WatheItemTooltips.addTooltipForItem(KinsWatheItems.CAPTURE_DEVICE, itemStack, list);
            WatheItemTooltips.addTooltipForItem(KinsWatheItems.HUNTING_KNIFE, itemStack, list);
            WatheItemTooltips.addTooltipForItem(KinsWatheItems.KNOCKOUT_DRUG, itemStack, list);
            WatheItemTooltips.addTooltipForItem(KinsWatheItems.MEDICAL_KIT, itemStack, list);
            WatheItemTooltips.addTooltipForItem(KinsWatheItems.PAN, itemStack, list);
            WatheItemTooltips.addTooltipForItem(KinsWatheItems.PILL, itemStack, list);
            WatheItemTooltips.addTooltipForItem(KinsWatheItems.POISON_INJECTOR, itemStack, list);
            WatheItemTooltips.addTooltipForItem(KinsWatheItems.SULFURIC_ACID_BARREL, itemStack, list);
            WatheItemTooltips.addTooltipForItem(KinsWatheItems.WRENCH, itemStack, list);
            WatheItemTooltips.addTooltipForItem(KinsWatheItems.ICON_ABILITY_COOLDOWN_REFRESH, itemStack, list);
            WatheItemTooltips.addTooltipForItem(KinsWatheItems.ICON_POTION_EFFECT_REFRESH, itemStack, list);
            WatheItemTooltips.addTooltipForItem(KinsWatheItems.ICON_POWER_RESTORATION, itemStack, list);
            WatheItemTooltips.addTooltipForItem(KinsWatheItems.ICON_WEAPON_COOLDOWN_REFRESH, itemStack, list);
        }));
        //注册物品额外材质
        ItemExtraModel.registerExtraModel(KinsWatheItems.PHONE);
        ItemExtraModel.registerExtraModel(KinsWatheItems.POISON_INJECTOR);
        ItemExtraModel.registerExtraModel(KinsWatheItems.CAPTURE_DEVICE);
    }

    public static void init() {
        //设置技能按键
        registerAbilityKey();
        //添加有技能的角色
        setRoleAbilityPackets();
        //注册实体渲染
        registerEntityRender();
        //添加物品描述和模型
        addItemTipAndModel();
    }
}