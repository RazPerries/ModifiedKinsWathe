package org.BsXinQin.kinswathe.entities;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.agmas.noellesroles.Noellesroles;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

public class CaptureDeviceEntity extends Entity {

    public void initDataTracker(DataTracker.Builder builder) {}

    public UUID mineOwner;
    public UUID trackedPlayer;

    public CaptureDeviceEntity(@NotNull EntityType<?> type, @NotNull World world) {
        super(type, world);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getWorld().isClient) return;
        if (GameWorldComponent.KEY.get(getWorld()).getGameStatus() == GameWorldComponent.GameStatus.STARTING
                || GameWorldComponent.KEY.get(getWorld()).getGameStatus() == GameWorldComponent.GameStatus.STOPPING) {
            discard();
            return;
        }
        if (this.age <= 3 * 20) return;
        if (this.mineOwner == null) return;
        if (this.trackedPlayer == null) this.trackedPlayer = mineOwner;
        if (this.isSelectiveTarget()) {
            if (this.age >= 40*20) {
                if (getWorld().getPlayerByUuid(mineOwner) != null) {
                    getWorld().getPlayerByUuid(mineOwner).sendMessage(Text.literal("A trap has expired.").withColor(Noellesroles.TRAPPER.color()), true);
                }
                this.discard();
            }
        } else if (!this.isSelectiveTarget()) {
            if (this.age >= 80*20) {
                if (getWorld().getPlayerByUuid(mineOwner) != null) {
                    getWorld().getPlayerByUuid(mineOwner).sendMessage(Text.literal("A trap has expired.").withColor(Noellesroles.TRAPPER.color()), true);
                }
                this.discard();
            }
        }
        List<PlayerEntity> players = getWorld().getEntitiesByClass(PlayerEntity.class, getBoundingBox().expand(0), (player) -> {
            if (!this.isSelectiveTarget()) {
                return !GameFunctions.isPlayerSpectatingOrCreative(player) && !player.isSneaking() && !player.getUuid().equals(mineOwner);
            } else {
                return !GameFunctions.isPlayerSpectatingOrCreative(player) && !player.isSneaking() && player.getUuid().equals(trackedPlayer);
            }
        });

        if (!players.isEmpty()) {
            PlayerEntity target = players.get(this.getWorld().random.nextInt(players.size()));
            PlayerEntity mineOwnerEntity = this.getWorld().getPlayerByUuid(this.mineOwner);
            if (target != null) {
                if (!this.isSelectiveTarget()) target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 5 * 20, 2));
                else target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 10 * 20, 2));
                this.getWorld().playSound(null, this.getBlockPos(), SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.PLAYERS, 0.8F, 1.5F);
                if (GameFunctions.isPlayerAliveAndSurvival(mineOwnerEntity)) {
                    mineOwnerEntity.sendMessage(Text.literal("A player was caught in a trap.").withColor(Noellesroles.TRAPPER.color()), true);
                    mineOwnerEntity.playSoundToPlayer(SoundEvents.BLOCK_NOTE_BLOCK_BANJO.value(), SoundCategory.PLAYERS, 1.0F, 1.5F);
                }
            }
            this.discard();
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (!player.getWorld().isClient) {
            if (!player.isSpectator()) {
                player.getWorld().playSound(this, getBlockPos(), SoundEvents.ENTITY_ZOMBIE_ATTACK_IRON_DOOR, SoundCategory.MASTER, 0.3f, 1.5f);
                this.discard();
            }
        }
        return ActionResult.SUCCESS;
    }

    @Override
    public boolean canHit() {
        return true;
    }

    public void setOwner(@NotNull UUID mineOwner) {
        this.mineOwner = mineOwner;
    }

    public boolean isSelectiveTarget() {
        return !trackedPlayer.equals(mineOwner);
    }

    @Override
    protected void writeCustomDataToNbt(@NotNull NbtCompound nbt) {
        if (this.mineOwner != null) nbt.putUuid("mineOwner", this.mineOwner);
        if (this.trackedPlayer != null) nbt.putUuid("trackedPlayer", this.trackedPlayer);
    }

    @Override
    protected void readCustomDataFromNbt(@NotNull NbtCompound nbt) {
        this.mineOwner = nbt.contains("mineOwner") ? nbt.getUuid("mineOwner") : this.mineOwner;
        this.trackedPlayer = nbt.contains("trackedPlayer") ? nbt.getUuid("trackedPlayer") : this.mineOwner;
    }
}