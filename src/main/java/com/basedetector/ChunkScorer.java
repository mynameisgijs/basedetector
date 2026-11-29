package com.basedetector;

import net.minecraft.block.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.*;
import net.minecraft.world.chunk.WorldChunk;
import java.util.*;

public class ChunkScorer {

    private static final Set<Block> BASE_BLOCKS = new HashSet<>(Arrays.asList(
        Blocks.CHEST, Blocks.FURNACE, Blocks.CRAFTING_TABLE,
        Blocks.BED, Blocks.HOPPER, Blocks.ANVIL,
        Blocks.ENCHANTING_TABLE, Blocks.BREWING_STAND,
        Blocks.BARREL, Blocks.SMOKER, Blocks.BLAST_FURNACE,
        Blocks.TRAPPED_CHEST, Blocks.ENDER_CHEST,
        Blocks.BEACON, Blocks.CONDUIT,
        Blocks.IRON_DOOR, Blocks.OAK_DOOR, Blocks.SPRUCE_DOOR,
        Blocks.DARK_OAK_DOOR, Blocks.ACACIA_DOOR,
        Blocks.IRON_BARS, Blocks.DISPENSER, Blocks.DROPPER,
        Blocks.OBSERVER, Blocks.PISTON, Blocks.STICKY_PISTON,
        Blocks.LANTERN, Blocks.SEA_LANTERN, Blocks.GLOWSTONE,
        Blocks.JACK_O_LANTERN, Blocks.SHROOMLIGHT
    ));

    private static final Set<Block> SECONDARY_BLOCKS = new HashSet<>(Arrays.asList(
        Blocks.TORCH, Blocks.WALL_TORCH,
        Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.BIRCH_PLANKS,
        Blocks.DARK_OAK_PLANKS, Blocks.ACACIA_PLANKS, Blocks.JUNGLE_PLANKS,
        Blocks.OAK_LOG, Blocks.SPRUCE_LOG, Blocks.BIRCH_LOG,
        Blocks.COBBLESTONE, Blocks.STONE_BRICKS,
        Blocks.GLASS, Blocks.GLASS_PANE,
        Blocks.OAK_FENCE, Blocks.SPRUCE_FENCE, Blocks.COBBLESTONE_WALL
    ));

    private static final Map<ChunkPos, Float> chunkScores = new HashMap<>();
    private static final Map<ChunkPos, Long> lastScan = new
