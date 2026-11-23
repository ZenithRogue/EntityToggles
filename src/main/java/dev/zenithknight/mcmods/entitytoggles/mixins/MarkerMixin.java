package dev.zenithknight.mcmods.entitytoggles.mixins;

import com.google.common.collect.Iterables;
import com.google.common.collect.LinkedHashMultiset;
import com.google.common.collect.Multiset;
import com.google.common.collect.Multisets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Marker;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(Marker.class)
public abstract class MarkerMixin extends Entity {
    public MarkerMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
    private void readAdditionalSaveDataMixing(ValueInput input, CallbackInfo ci){
//        CustomData map_data = input.read("map", CustomData.CODEC).orElse(CustomData.EMPTY);
//        if (!map_data.isEmpty()){
//            CompoundTag map = map_data.copyTag();
//            int mapInt = map.getIntOr("map", 0);
//            int colorInt = map.getIntOr("color", 0);
//            int x = map.getIntOr("x", 0);
//            int y = map.getIntOr("y", 0);
//            MapItemSavedData mapData = this.level().getMapData(new MapId(mapInt));
//            if (mapData != null) {
//                mapData.setColor(x, y, (byte) colorInt);
//            }
//        }
        Optional<Integer> mapInt = input.getInt("update_map");
        mapInt.ifPresent(this::updateMap);
    }

    private void updateMap(Integer integer) {
        Level level = this.level();
        MapItemSavedData data = level.getMapData(new MapId(integer));
        if (level.dimension() == data.dimension && !data.locked) {
            int scale = 1 << data.scale;
            int centerX = data.centerX;
            int centerZ = data.centerZ;

            BlockPos.MutableBlockPos blockPos = new BlockPos.MutableBlockPos();
            BlockPos.MutableBlockPos belowPos = new BlockPos.MutableBlockPos();

            for (int imgX = 0; imgX < 128; imgX++) {
                double previousAverageAreaHeight = 0.0;
                for (int imgY = 0; imgY < 128; imgY++) {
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
                        data.updateColor(imgX, imgY, color.getPackedId(brightness));
                    }
                }
            }
        }
    }
    private BlockState getCorrectStateForFluidBlock(final Level level, final BlockState state, final BlockPos pos) {
        FluidState fluidState = state.getFluidState();
        return !fluidState.isEmpty() && !state.isFaceSturdy(level, pos, Direction.UP) ? fluidState.createLegacyBlock() : state;
    }
}
