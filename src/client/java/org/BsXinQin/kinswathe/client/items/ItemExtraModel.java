package org.BsXinQin.kinswathe.client.items;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import org.BsXinQin.kinswathe.KinsWathe;
import org.BsXinQin.kinswathe.roles.hacker.HackerPhoneComponent;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.UUID;

public class ItemExtraModel {

    public static Identifier getCooldownId() {
        return Identifier.of(KinsWathe.MOD_ID, "item_cooldown");
    }
    public static Identifier getKillerGroupId() {
        return Identifier.of(KinsWathe.MOD_ID, "killer_group");
    }
    public static Identifier getTrackedPlayer() {
        return Identifier.of(KinsWathe.MOD_ID, "tracked_player");
    }

    public static void registerExtraModel(@NotNull Item item) {
        ModelPredicateProviderRegistry.register(item, getCooldownId(), (itemStack, world, entity, seed) -> {
            if (MinecraftClient.getInstance().player == null) return 0.0F;
            return MinecraftClient.getInstance().player.getItemCooldownManager().isCoolingDown(item) ? 1.0F : 0.0F;
        });
        ModelPredicateProviderRegistry.register(item, getKillerGroupId(), (itemStack, world, entity, seed) -> {
            if (MinecraftClient.getInstance().player == null) return 0.0F;
            return HackerPhoneComponent.KEY.get(MinecraftClient.getInstance().player).groupKiller ? 1.0F : 0.0F;
        });
        ModelPredicateProviderRegistry.register(item, getTrackedPlayer(), (itemStack, world, entity, seed) -> {
            if (MinecraftClient.getInstance().player == null) return 0.0F;
            if (FabricLoader.getInstance().isModLoaded("noellesroles")) {
                try {
                    Class<?> TrapperComponentClass = Class.forName("org.agmas.noellesroles.trapper.TrapperPlayerComponent");
                    Field keyField = TrapperComponentClass.getField("KEY");
                    Object componentKey = keyField.get(null);
                    Method getComponentMethod = componentKey.getClass().getMethod("get", Object.class);
                    Object TrapperInstance = getComponentMethod.invoke(componentKey, MinecraftClient.getInstance().player);
                    Method getTrackedPlayer = TrapperComponentClass.getMethod("getTrackedPlayer");
                    UUID trackedPlayer = (UUID) getTrackedPlayer.invoke(TrapperInstance);
                    return !MinecraftClient.getInstance().player.getUuid().equals(trackedPlayer) ? 1.0F : 0.0F;
                } catch (NoSuchFieldException | ClassNotFoundException | InvocationTargetException |
                         IllegalAccessException | NoSuchMethodException ignored) {
                }
            }
            return 0.0F;
        });
    }
}