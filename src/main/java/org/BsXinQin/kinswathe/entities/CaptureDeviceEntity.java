package org.BsXinQin.kinswathe.entities;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.agmas.noellesroles.Noellesroles;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.UUID;

public class CaptureDeviceEntity extends Entity {
    private static final TrackedData<String> mineOwner = DataTracker.registerData(CaptureDeviceEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> trackedPlayer = DataTracker.registerData(CaptureDeviceEntity.class, TrackedDataHandlerRegistry.STRING);

    public void initDataTracker(DataTracker.Builder builder) {
        builder.add(mineOwner, "");
        builder.add(trackedPlayer, "");
    }

    public CaptureDeviceEntity(@NotNull EntityType<?> type, @NotNull World world) {
        super(type, world);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.getOwner() == null) {
            this.discard();
            return;
        }
        if (this.getWorld().isClient) return;
        if (GameWorldComponent.KEY.get(getWorld()).getGameStatus() == GameWorldComponent.GameStatus.STARTING
                || GameWorldComponent.KEY.get(getWorld()).getGameStatus() == GameWorldComponent.GameStatus.STOPPING) {
            discard();
            return;
        }
        if (this.age <= 3 * 20) return;
        if (this.getOwner() == null) return;
        if (this.getTrackedPlayer() == null) this.setTrackedPlayer(this.getOwner());
        if (this.isSelectiveTarget()) {
            if (this.age >= 40*20) {
                if (GameFunctions.isPlayerAliveAndSurvival(getWorld().getPlayerByUuid(getOwner()))) {
                    getWorld().getPlayerByUuid(this.getOwner()).sendMessage(Text.literal("A trap has expired.").withColor(Noellesroles.TRAPPER.color()), true);
                }
                this.discard();
            }
        } else if (!this.isSelectiveTarget()) {
            if (this.age >= 80*20) {
                if (GameFunctions.isPlayerAliveAndSurvival(getWorld().getPlayerByUuid(getOwner()))) {
                    getWorld().getPlayerByUuid(this.getOwner()).sendMessage(Text.literal("A trap has expired.").withColor(Noellesroles.TRAPPER.color()), true);
                }
                this.discard();
            }
        }
        List<PlayerEntity> players = getWorld().getEntitiesByClass(PlayerEntity.class, getBoundingBox().expand(0.5F, 1, 0.5F), (player) -> {
            if (!this.isSelectiveTarget()) {
                return !GameFunctions.isPlayerSpectatingOrCreative(player) && !player.isSneaking()
                        && !player.getUuid().equals(this.getOwner()) && hasLineofSight(player);
            } else {
                return !GameFunctions.isPlayerSpectatingOrCreative(player) && !player.isSneaking()
                        && player.getUuid().equals(this.getTrackedPlayer()) && hasLineofSight(player);
            }
        });

        if (!players.isEmpty()) {
            PlayerEntity target = players.get(this.getWorld().random.nextInt(players.size()));
            PlayerEntity mineOwnerEntity = this.getWorld().getPlayerByUuid(this.getOwner());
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
            if (!player.isSpectator() && player.getMainHandStack().isEmpty() && this.age > 8) {
                player.getWorld().playSound(this, getBlockPos(), SoundEvents.ENTITY_ZOMBIE_ATTACK_IRON_DOOR, SoundCategory.MASTER, 0.3f, 1.5f);
                this.discard();
                return ActionResult.SUCCESS;
            }
        }
        return ActionResult.PASS;
    }

    @Override
    public boolean canHit() {
        return true;
    }

    public void setOwner(UUID owner) {
        this.dataTracker.set(mineOwner, owner.toString());
    }

    public void setTrackedPlayer(UUID player) {
        this.dataTracker.set(trackedPlayer, player.toString());
    }

    public UUID getOwner() {
        if (!this.dataTracker.get(mineOwner).isEmpty()) return UUID.fromString(this.dataTracker.get(mineOwner));
        else return null;
    }

    public boolean hasLineofSight(PlayerEntity caughtPlayer) {
        Vec3d minePos = this.getPos();
        Vec3d playerPos = caughtPlayer.getEyePos();
        BlockHitResult hitResult = this.getWorld().raycast(new RaycastContext(minePos, playerPos, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, this));
        return hitResult == null || hitResult.getPos().equals(playerPos);
    }


    public UUID getTrackedPlayer() {
        if (!this.dataTracker.get(trackedPlayer).isEmpty()) return UUID.fromString(this.dataTracker.get(trackedPlayer));
        else return null;
    }

    public boolean isSelectiveTarget() {
        return !this.getTrackedPlayer().equals(this.getOwner());
    }

    @Override
    protected void writeCustomDataToNbt(@NotNull NbtCompound nbt) {
        if (this.getOwner() != null) nbt.putUuid("mineOwner", this.getOwner());
        if (this.getTrackedPlayer() != null) nbt.putUuid("trackedPlayer", this.getOwner());
    }

    @Override
    protected void readCustomDataFromNbt(@NotNull NbtCompound nbt) {
        if (nbt.contains("mineOwner")) this.dataTracker.set(mineOwner, nbt.getString("mineOwner"));
        if (nbt.contains("trackedPlayer")) this.dataTracker.set(trackedPlayer, nbt.getString("trackedPlayer"));
    }
}