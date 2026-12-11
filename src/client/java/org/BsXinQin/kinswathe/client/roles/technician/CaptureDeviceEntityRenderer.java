package org.BsXinQin.kinswathe.client.roles.technician;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.client.WatheClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory;
import net.minecraft.client.render.item.ItemRenderer;
import net.minecraft.client.render.model.json.ModelTransformationMode;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
import org.BsXinQin.kinswathe.KinsWatheItems;
import org.BsXinQin.kinswathe.entities.CaptureDeviceEntity;
import org.agmas.noellesroles.Noellesroles;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class CaptureDeviceEntityRenderer extends EntityRenderer<CaptureDeviceEntity> {

    private final ItemRenderer itemRenderer;
    private final float scale;

    public CaptureDeviceEntityRenderer(@NotNull EntityRendererFactory.@NotNull Context context, float scale) {
        super(context);
        this.itemRenderer = context.getItemRenderer();
        this.scale = scale;

    }

    public CaptureDeviceEntityRenderer(@NotNull EntityRendererFactory.@NotNull Context context) {
        this(context, 1.0F);
    }

    @Override
    public Identifier getTexture(@NotNull CaptureDeviceEntity entity) {
        return PlayerScreenHandler.BLOCK_ATLAS_TEXTURE;
    }

    @Override
    public void render(@NotNull CaptureDeviceEntity entity, float yaw, float tickDelta, @NotNull MatrixStack matrices, @NotNull VertexConsumerProvider vertexConsumers, int light) {
        if (MinecraftClient.getInstance().player == null) return;
        GameWorldComponent gameWorld = GameWorldComponent.KEY.get(MinecraftClient.getInstance().player.getWorld());
        UUID mineOwner = entity.getOwner();
        UUID trackedPlayer = entity.getTrackedPlayer();
        if ((entity.age >= 2 || !(this.dispatcher.camera.getFocusedEntity().squaredDistanceTo(entity) < (double)12.25F)) && (gameWorld.isRole(MinecraftClient.getInstance().player, Noellesroles.TRAPPER) || MinecraftClient.getInstance().player.getUuid().equals(mineOwner) || WatheClient.isPlayerSpectatingOrCreative()
                || (entity.age <= 3 * 20 && !GameWorldComponent.KEY.get(MinecraftClient.getInstance().player.getWorld()).isInnocent(MinecraftClient.getInstance().player))
                || (MinecraftClient.getInstance().player.squaredDistanceTo(entity) < (1.3 * 5.0) && (mineOwner == null || mineOwner.equals(trackedPlayer)))
                || (MinecraftClient.getInstance().player.squaredDistanceTo(entity) < (1.3 * 5.0) && MinecraftClient.getInstance().player.getUuid().equals(trackedPlayer)))) {
            matrices.push();
            matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-entity.getYaw()));
            matrices.translate(0.0F, (float) entity.hashCode() % 24.0F * 1.0E-4F, 0.0F);
            matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(90.0F));
            matrices.scale(this.scale * 0.4F, this.scale * 0.4F, this.scale * 0.4F);
            this.itemRenderer.renderItem(KinsWatheItems.CAPTURE_DEVICE.getDefaultStack(), ModelTransformationMode.FIXED, light, OverlayTexture.DEFAULT_UV, matrices, vertexConsumers, entity.getWorld(), entity.getId());
            matrices.pop();
            super.render(entity, yaw, tickDelta, matrices, vertexConsumers, light);
        }
    }
}