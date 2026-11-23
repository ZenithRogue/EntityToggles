package dev.zenithknight.mcmods.entitytoggles.mixins;

import com.google.common.collect.Iterables;
import com.google.common.collect.LinkedHashMultiset;
import com.google.common.collect.Multiset;
import com.google.common.collect.Multisets;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MapItem.class)
public class MapItemMixin {
    @WrapOperation(method = "inventoryTick", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/MapItem;update(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/level/saveddata/maps/MapItemSavedData;)V"))
    private void inventoryTickMixin(MapItem instance, Level level, Entity entity, MapItemSavedData data, Operation<Void> original){
        if (entity instanceof ArmorStand && entity.entityTags().contains("map")){
            updateCustom(level, entity, data);
        } else {
            original.call(instance,level,entity,data);
        }
    }

    public void updateCustom(final Level level, final Entity entity, final MapItemSavedData data) {
        if (level.dimension() == data.dimension) {
            int scale = 1 << data.scale;
            int centerX = data.centerX;
            int centerZ = data.centerZ;
            int entityImgX = Mth.floor(entity.getX() - centerX) / scale + 64;
            int entityImgY = Mth.floor(entity.getZ() - centerZ) / scale + 64;
            int radius = 128 / scale;
            if (level.dimensionType().hasCeiling()) {
                radius /= 2;
            }

            BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
            BlockPos.MutableBlockPos belowPos = new BlockPos.MutableBlockPos();
            boolean foundConsecutiveChanges = false;

            for (int imgX = entityImgX - radius + 1; imgX < entityImgX + radius; imgX++) {
                if (true || foundConsecutiveChanges) {
                    foundConsecutiveChanges = false;
                    double previousAverageAreaHeight = 0.0;

                    for (int imgY = entityImgY - radius - 1; imgY < entityImgY + radius; imgY++) {
                        if (imgX >= 0 && imgY >= -1 && imgX < 128 && imgY < 128) {
                            int distanceToPlayerSqr = Mth.square(imgX - entityImgX) + Mth.square(imgY - entityImgY);
                            boolean ditherBlack = distanceToPlayerSqr > (radius - 2) * (radius - 2);
                            int averagingAreaMinX = (centerX / scale + imgX - 64) * scale;
                            int averagingAreaMinZ = (centerZ / scale + imgY - 64) * scale;
                            Multiset<MapColor> colorCount = LinkedHashMultiset.create();
                            LevelChunk chunk = level.getChunk(SectionPos.blockToSectionCoord(averagingAreaMinX), SectionPos.blockToSectionCoord(averagingAreaMinZ));
                            if (!chunk.isEmpty()) {
                                int waterDepth = 0;
                                double averageAreaHeight = 0.0;
                                if (level.dimensionType().hasCeiling()) {
                                    int ceilingNoise = averagingAreaMinX + averagingAreaMinZ * 231871;
                                    ceilingNoise = ceilingNoise * ceilingNoise * 31287121 + ceilingNoise * 11;
                                    if ((ceilingNoise >> 20 & 1) == 0) {
                                        colorCount.add(Blocks.DIRT.defaultBlockState().getMapColor(level, BlockPos.ZERO), 10);
                                    } else {
                                        colorCount.add(Blocks.STONE.defaultBlockState().getMapColor(level, BlockPos.ZERO), 100);
                                    }

                                    averageAreaHeight = 100.0;
                                } else {
                                    for (int averagingAreaDeltaX = 0; averagingAreaDeltaX < scale; averagingAreaDeltaX++) {
                                        for (int averagingAreaDeltaZ = 0; averagingAreaDeltaZ < scale; averagingAreaDeltaZ++) {
                                            blockPos.set(averagingAreaMinX + averagingAreaDeltaX, 0, averagingAreaMinZ + averagingAreaDeltaZ);
                                            int columnY = chunk.getHeight(Heightmap.Types.WORLD_SURFACE, blockPos.getX(), blockPos.getZ()) + 1;
                                            BlockState state;
                                            if (columnY <= level.getMinY()) {
                                                state = Blocks.BEDROCK.defaultBlockState();
                                            } else {
                                                do {
                                                    blockPos.setY(--columnY);
                                                    state = chunk.getBlockState(blockPos);
                                                } while (state.getMapColor(level, blockPos) == MapColor.NONE && columnY > level.getMinY());

                                                if (columnY > level.getMinY() && !state.getFluidState().isEmpty()) {
                                                    int solidY = columnY - 1;
                                                    belowPos.set(blockPos);

                                                    BlockState belowBlock;
                                                    do {
                                                        belowPos.setY(solidY--);
                                                        belowBlock = chunk.getBlockState(belowPos);
                                                        waterDepth++;
                                                    } while (solidY > level.getMinY() && !belowBlock.getFluidState().isEmpty());

                                                    state = this.getCorrectStateForFluidBlock(level, state, blockPos);
                                                }
                                            }

                                            data.checkBanners(level, blockPos.getX(), blockPos.getZ());
                                            averageAreaHeight += (double)columnY / (scale * scale);
                                            colorCount.add(state.getMapColor(level, blockPos));
                                        }
                                    }
                                }

                                waterDepth /= scale * scale;
                                MapColor color = Iterables.getFirst(Multisets.copyHighestCountFirst(colorCount), MapColor.NONE);
                                MapColor.Brightness brightness;
                                if (color == MapColor.WATER) {
                                    double diff = waterDepth * 0.1 + (imgX + imgY & 1) * 0.2;
                                    if (diff < 0.5) {
                                        brightness = MapColor.Brightness.HIGH;
                                    } else if (diff > 0.9) {
                                        brightness = MapColor.Brightness.LOW;
                                    } else {
                                        brightness = MapColor.Brightness.NORMAL;
                                    }
                                } else {
                                    double diff = (averageAreaHeight - previousAverageAreaHeight) * 4.0 / (scale + 4) + ((imgX + imgY & 1) - 0.5) * 0.4;
                                    if (diff > 0.6) {
                                        brightness = MapColor.Brightness.HIGH;
                                    } else if (diff < -0.6) {
                                        brightness = MapColor.Brightness.LOW;
                                    } else {
                                        brightness = MapColor.Brightness.NORMAL;
                                    }
                                }

                                previousAverageAreaHeight = averageAreaHeight;
                                if (imgY >= 0 && distanceToPlayerSqr < radius * radius && (!ditherBlack || (imgX + imgY & 1) != 0)) {
                                    foundConsecutiveChanges |= data.updateColor(imgX, imgY, color.getPackedId(brightness));
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    @Shadow
    private BlockState getCorrectStateForFluidBlock(final Level level, final BlockState state, final BlockPos pos) {
        FluidState fluidState = state.getFluidState();
        return !fluidState.isEmpty() && !state.isFaceSturdy(level, pos, Direction.UP) ? fluidState.createLegacyBlock() : state;
    }
}
