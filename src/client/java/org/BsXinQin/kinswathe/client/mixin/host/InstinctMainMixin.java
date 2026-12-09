package org.BsXinQin.kinswathe.client.mixin.host;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerPsychoComponent;
import dev.doctor4t.wathe.client.WatheClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.BsXinQin.kinswathe.KinsWathe;
import org.BsXinQin.kinswathe.KinsWatheRoles;
import org.BsXinQin.kinswathe.component.ConfigWorldComponent;
import org.BsXinQin.kinswathe.roles.robot.RobotComponent;
import org.agmas.noellesroles.Noellesroles;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.*;

@Mixin(WatheClient.class)
public abstract class InstinctMainMixin {

    @Shadow
    public static KeyBinding instinctKeybind;

    @Inject(method = "isInstinctEnabled", at = @At("HEAD"), cancellable = true)
    private static void isInstinctEnabled(@NotNull CallbackInfoReturnable<Boolean> cir) {
        if (MinecraftClient.getInstance().player == null) return;
        if (!ConfigWorldComponent.KEY.get(MinecraftClient.getInstance().player.getWorld()).EnableAutoPsychoInstinct) return;
        PlayerPsychoComponent playerPsycho = PlayerPsychoComponent.KEY.get(MinecraftClient.getInstance().player);
        if (WatheClient.isPlayerAliveAndInSurvival() && playerPsycho.psychoTicks > 0) {
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "getInstinctHighlight", at = @At("HEAD"), cancellable = true)
    private static void getInstinctHighlight(@NotNull Entity target, @NotNull CallbackInfoReturnable<Integer> cir) {
        if (MinecraftClient.getInstance().player == null) return;
        GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(MinecraftClient.getInstance().player.getWorld());
        if (target instanceof PlayerEntity targetEntity) {
            if (!targetEntity.isSpectator() && WatheClient.isInstinctEnabled()) {
                Role role = gameWorldComponent.getRole(targetEntity);
                if (role != null) {
                    if (WatheClient.isKiller() && WatheClient.isPlayerAliveAndInSurvival()) {
                        if (KinsWatheRoles.KILLER_NEUTRAL_ROLES.contains(role)) {
                            cir.setReturnValue(new Color(255, 90, 40).getRGB());
                            cir.cancel();
                        }
                    }
                }
            }
        }
    }

    @ModifyReturnValue(method = "isNightVisionEnabled", at = @At("RETURN"))
    private static boolean roleNightVision(boolean original) {
        if (WatheClient.isPlayerAliveAndInSurvival()) {
            GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(MinecraftClient.getInstance().player.getWorld());
            if (gameWorldComponent.isRole(MinecraftClient.getInstance().player, KinsWatheRoles.ROBOT) && RobotComponent.KEY.get(MinecraftClient.getInstance().player).calibrationTicks > 0) {
                return true;
            }
        }
        return original;
    }
}