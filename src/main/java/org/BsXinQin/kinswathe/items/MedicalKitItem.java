package org.BsXinQin.kinswathe.items;

import dev.doctor4t.wathe.cca.PlayerPoisonComponent;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.BsXinQin.kinswathe.KinsWatheItems;
import org.jetbrains.annotations.NotNull;

import java.awt.*;

public class MedicalKitItem extends Item {

    public MedicalKitItem(@NotNull Settings settings) {super(settings);}


    @Override
    public TypedActionResult<ItemStack> use(@NotNull World world, PlayerEntity player, Hand hand) {
        if (player.getWorld().isClient) return TypedActionResult.pass(player.getStackInHand(hand));
        ItemStack itemStack = player.getStackInHand(hand);
        if (player.isSneaking()) {
            KinsWatheItems.setItemAfterUsing(player, this, null);
            player.sendMessage(Text.literal("You used the Medkit on yourself.").withColor(Color.GREEN.getRGB()), true);
            PlayerPoisonComponent.KEY.get(player).reset();
            player.playSoundToPlayer(SoundEvents.ENTITY_HORSE_ARMOR, SoundCategory.PLAYERS, 1.0f, 1.0f);
            return TypedActionResult.success(itemStack);
        }
        return TypedActionResult.pass(itemStack);
    }

    @Override
    public ActionResult useOnEntity(ItemStack stack, @NotNull PlayerEntity player, @NotNull LivingEntity entity, Hand hand) {
        if (player.getItemCooldownManager().isCoolingDown(this)) return ActionResult.FAIL;
        if (!player.getWorld().isClient && entity instanceof @NotNull PlayerEntity targetPlayer) {
            PlayerPoisonComponent targetPoison = PlayerPoisonComponent.KEY.get(targetPlayer);
            KinsWatheItems.setItemAfterUsing(player, this, null);
            targetPoison.reset();
            player.playSoundToPlayer(SoundEvents.ENTITY_HORSE_ARMOR, SoundCategory.PLAYERS, 1.0f, 1.0f);
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }
}