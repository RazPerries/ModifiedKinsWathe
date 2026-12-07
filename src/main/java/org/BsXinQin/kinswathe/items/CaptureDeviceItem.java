package org.BsXinQin.kinswathe.items;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.util.AdventureUsable;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.BsXinQin.kinswathe.KinsWatheEntities;
import org.BsXinQin.kinswathe.KinsWatheItems;
import org.BsXinQin.kinswathe.entities.CaptureDeviceEntity;
import org.agmas.noellesroles.Noellesroles;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.UUID;

public class CaptureDeviceItem extends Item implements AdventureUsable {

    public CaptureDeviceItem(@NotNull Settings settings) {
        super(settings);
    }

    @Override
    public @NotNull ActionResult useOnBlock(@NotNull ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        World world = player.getWorld();
        if (player.getItemCooldownManager().isCoolingDown(this)) return ActionResult.PASS;
        if (GameWorldComponent.KEY.get(context.getWorld()).getGameStatus() == GameWorldComponent.GameStatus.STOPPING) return ActionResult.PASS;
        if (context.getSide() == Direction.UP) {
            KinsWatheItems.setItemAfterUsing(player, this, context.getHand());
            if (!world.isClient) {
                Vec3d spawnPos = context.getHitPos();
                CaptureDeviceEntity entity = KinsWatheEntities.CAPTURE_DEVICE.create(world);
                player.playSoundToPlayer(SoundEvents.BLOCK_LANTERN_PLACE, SoundCategory.PLAYERS, 0.5F, 1.0F);
                entity.setPosition(spawnPos.x, spawnPos.y, spawnPos.z);
                entity.setYaw(player.getHeadYaw());
                entity.setOwner(player.getUuid());
                if (FabricLoader.getInstance().isModLoaded("noellesroles")) {
                    try {
                        Class<?> TrapperComponentClass = Class.forName("org.agmas.noellesroles.trapper.TrapperPlayerComponent");
                        Field keyField = TrapperComponentClass.getField("KEY");
                        Object componentKey = keyField.get(null);
                        Method getComponentMethod = componentKey.getClass().getMethod("get", Object.class);
                        Object TrapperInstance = getComponentMethod.invoke(componentKey, player);
                        Method getTrackedPlayer = TrapperComponentClass.getMethod("getTrackedPlayer");
                        Method setTrackedPlayer = TrapperComponentClass.getMethod("setTrackedPlayer", UUID.class);
                        entity.trackedPlayer = (UUID) getTrackedPlayer.invoke(TrapperInstance);
                        setTrackedPlayer.invoke(TrapperInstance, player.getUuid());
                    } catch (NoSuchFieldException | ClassNotFoundException | InvocationTargetException |
                             IllegalAccessException | NoSuchMethodException ignored) {
                    }
                }
                world.spawnEntity(entity);
            }
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
        if (FabricLoader.getInstance().isModLoaded("noellesroles")) {
            if (!user.getWorld().isClient) {
                if (entity instanceof PlayerEntity playerEntity) {
                    if (user.isCreative() && user.isSneaking()) return ActionResult.PASS;
                    try {
                        Class<?> TrapperComponentClass = Class.forName("org.agmas.noellesroles.trapper.TrapperPlayerComponent");
                        Field keyField = TrapperComponentClass.getField("KEY");
                        Object componentKey = keyField.get(null);
                        Method getComponentMethod = componentKey.getClass().getMethod("get", Object.class);
                        Object TrapperInstance = getComponentMethod.invoke(componentKey, user);
                        Method setTrackedPlayer = TrapperComponentClass.getMethod("setTrackedPlayer", UUID.class);
                        setTrackedPlayer.invoke(TrapperInstance, playerEntity.getUuid());
                    } catch (NoSuchFieldException | ClassNotFoundException | InvocationTargetException |
                             IllegalAccessException | NoSuchMethodException ignored) {
                    }
                    user.playSoundToPlayer(SoundEvents.BLOCK_DISPENSER_DISPENSE, SoundCategory.PLAYERS, 0.5F, 1.0F);
                    user.sendMessage(Text.literal("Configured to detect selected player.").withColor(Noellesroles.TRAPPER.color()), true);
                    return ActionResult.SUCCESS;
                }
            }
        }
        return ActionResult.PASS;
    }

    @Override
    public TypedActionResult<ItemStack> use(@NotNull World world, @NotNull PlayerEntity user, Hand hand) {
        if (FabricLoader.getInstance().isModLoaded("noellesroles")) {
                if (!world.isClient) {
                    if (user.isSneaking()) {
                        try {
                            Class<?> TrapperComponentClass = Class.forName("org.agmas.noellesroles.trapper.TrapperPlayerComponent");
                            Field keyField = TrapperComponentClass.getField("KEY");
                            Object componentKey = keyField.get(null);
                            Method getComponentMethod = componentKey.getClass().getMethod("get", Object.class);
                            Object TrapperInstance = getComponentMethod.invoke(componentKey, user);
                            Method getTrackedPlayer = TrapperComponentClass.getMethod("getTrackedPlayer");
                            Method setTrackedPlayer = TrapperComponentClass.getMethod("setTrackedPlayer", UUID.class);
                            UUID trackedPlayerUUID = (UUID) getTrackedPlayer.invoke(TrapperInstance);
                            if (!trackedPlayerUUID.equals(user.getUuid())) {
                                setTrackedPlayer.invoke(TrapperInstance, user.getUuid());
                                user.playSoundToPlayer(SoundEvents.BLOCK_DISPENSER_DISPENSE, SoundCategory.PLAYERS, 0.5F, 1.0F);
                                user.sendMessage(Text.literal("Cleared player selective activation").withColor(Noellesroles.TRAPPER.color()), true);
                                return TypedActionResult.success(user.getStackInHand(hand));
                            }
                        } catch (NoSuchFieldException | ClassNotFoundException | InvocationTargetException |
                                 IllegalAccessException | NoSuchMethodException ignored) {
                    }
                }
            }
        }
        return TypedActionResult.pass(user.getStackInHand(hand));
    }
}