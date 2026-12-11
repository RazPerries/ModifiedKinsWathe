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
import org.agmas.noellesroles.trapper.TrapperPlayerComponent;
import org.jetbrains.annotations.NotNull;

public class CaptureDeviceItem extends Item implements AdventureUsable {

    public CaptureDeviceItem(@NotNull Settings settings) {
        super(settings);
    }

    @Override
    public @NotNull ActionResult useOnBlock(@NotNull ItemUsageContext context) {
        PlayerEntity player = context.getPlayer();
        World world = player.getWorld();
        if (!world.isClient) {
            if (player.getItemCooldownManager().isCoolingDown(this)) return ActionResult.PASS;
            if (GameWorldComponent.KEY.get(context.getWorld()).getGameStatus() == GameWorldComponent.GameStatus.STOPPING)
                return ActionResult.PASS;
            if (context.getSide() == Direction.UP) {
                KinsWatheItems.setItemAfterUsing(player, this, context.getHand());
                Vec3d spawnPos = context.getHitPos();
                CaptureDeviceEntity entity = KinsWatheEntities.CAPTURE_DEVICE.create(world);
                player.playSoundToPlayer(SoundEvents.BLOCK_LANTERN_PLACE, SoundCategory.PLAYERS, 0.5F, 1.0F);
                entity.setPosition(spawnPos.getX(), spawnPos.getY(), spawnPos.getZ());
                entity.setYaw(player.getHeadYaw());
                entity.setOwner(player.getUuid());
                if (FabricLoader.getInstance().isModLoaded("noellesroles")) {
                    entity.setTrackedPlayer(TrapperPlayerComponent.KEY.get(player).getTrackedPlayer());
                    TrapperPlayerComponent.KEY.get(player).setTrackedPlayer(player.getUuid());
                } else {
                    entity.setTrackedPlayer(player.getUuid());
                }
                world.spawnEntity(entity);
                return ActionResult.SUCCESS;
            }
        }
        return ActionResult.PASS;
    }

    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
        if (FabricLoader.getInstance().isModLoaded("noellesroles")) {
            if (!user.getWorld().isClient) {
                if (entity instanceof PlayerEntity playerEntity) {
                    if (user.isCreative() && user.isSneaking()) return ActionResult.PASS;
                    TrapperPlayerComponent.KEY.get(user).setTrackedPlayer(playerEntity.getUuid());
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
                    TrapperPlayerComponent trapperPlayerComponent = TrapperPlayerComponent.KEY.get(user);
                    if (!trapperPlayerComponent.getTrackedPlayer().equals(user.getUuid())) {
                        trapperPlayerComponent.setTrackedPlayer(user.getUuid());
                        user.playSoundToPlayer(SoundEvents.BLOCK_DISPENSER_DISPENSE, SoundCategory.PLAYERS, 0.5F, 1.0F);
                        user.sendMessage(Text.literal("Cleared player selective activation").withColor(Noellesroles.TRAPPER.color()), true);
                        return TypedActionResult.success(user.getStackInHand(hand));
                    }
                }
            }
        }
        return TypedActionResult.pass(user.getStackInHand(hand));
    }
}