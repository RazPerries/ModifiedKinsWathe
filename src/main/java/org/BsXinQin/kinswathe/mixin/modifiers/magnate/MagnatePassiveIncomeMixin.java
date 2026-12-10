package org.BsXinQin.kinswathe.mixin.modifiers.magnate;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerOutsideComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.gamemode.MurderGameMode;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import org.BsXinQin.kinswathe.KinsWatheRoles;
import org.agmas.harpymodloader.component.WorldModifierComponent;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.UUID;

@Mixin(MurderGameMode.class)
public abstract class MagnatePassiveIncomeMixin {

    @Inject(method = "tickServerGameLoop", at = @At("TAIL"))
    public void setMagnatePassiveIncome(@NotNull ServerWorld serverWorld, @NotNull GameWorldComponent gameComponent, CallbackInfo ci) {
        if (!gameComponent.isRunning()) return;
        WorldModifierComponent modifierComponent = WorldModifierComponent.KEY.get(serverWorld);
        List<UUID> magnatePlayers = modifierComponent.getAllWithModifier(KinsWatheRoles.MAGNATE);
        if (magnatePlayers.isEmpty()) return;

        for (UUID playerUUID : magnatePlayers) {
            PlayerEntity player = serverWorld.getPlayerByUuid(playerUUID);
            if (player == null || player.isSpectator() || !modifierComponent.isModifier(player, KinsWatheRoles.MAGNATE)
                    || PlayerOutsideComponent.KEY.get(player).getOutsideTicks() >= GameConstants.OUTSIDE_PENALTY_MINOR) continue;

            PlayerShopComponent.KEY.get(player).addToBalance(GameConstants.PASSIVE_MONEY_TICKER.apply(serverWorld.getTime()));
        }
    }
}