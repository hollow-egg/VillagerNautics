package dev.egg.villagernautics.block;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.VillagerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.NotNull;
import org.joml.Quaternionf;

public class VillagerBlockEntityRenderer implements BlockEntityRenderer<VillagerBlockEntity> {

    private static final ResourceLocation VILLAGER_BASE_SKIN = ResourceLocation.withDefaultNamespace("textures/entity/villager/villager.png");
    private final VillagerModel<?> villagerModel;

    public VillagerBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        villagerModel = new VillagerModel<>(context.bakeLayer(ModelLayers.VILLAGER));
    }

    @Override
    public void render(@NotNull VillagerBlockEntity villagerBlockEntity, float v, @NotNull PoseStack ps, @NotNull MultiBufferSource multiBufferSource, int i, int i1) {
        VertexConsumer vertexconsumer = multiBufferSource.getBuffer(this.villagerModel.renderType(VILLAGER_BASE_SKIN));

        ps.pushPose();
        ps.translate(0.5, -0.5, 0.5);

        Quaternionf facing = villagerBlockEntity.getBlockState().getValue(DirectionalBlock.FACING).getOpposite().getRotation();

        Quaternionf rotation = switch (villagerBlockEntity.getBlockState().getValue(VillagerBlock.ROTATION).getOpposite()) {
            case DOWN, UP, NORTH -> new Quaternionf();
            case SOUTH -> new Quaternionf().rotationY((float) Math.PI);
            case WEST -> new Quaternionf().rotationY((float) -Math.PI / 2);
            case EAST -> new Quaternionf().rotationY((float) Math.PI / 2);
        };

        ps.rotateAround(facing.mul(rotation), 0, 1, 0);
        villagerModel.renderToBuffer(ps, vertexconsumer, i, i1);
        ps.popPose();
    }

    @Override
    @NotNull
    public AABB getRenderBoundingBox(VillagerBlockEntity blockEntity) {
        BlockPos blockPos = blockEntity.getBlockPos();
        return new AABB(
                blockPos.getX() - 1,
                blockPos.getY() - 1,
                blockPos.getZ() - 1,
                blockPos.getX() + 1,
                blockPos.getY() + 1,
                blockPos.getZ() + 1
        );
    }
}
