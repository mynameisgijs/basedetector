package com.basedetector;

import net.minecraft.block.*;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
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
        Blocks.BEACON, Blocks.IRON_DOOR, Blocks.OAK_DOOR,
        Blocks.SPRUCE_DOOR, Blocks.DARK_OAK_DOOR,
        Blocks.IRON_BARS, Blocks.DISPENSER, Blocks.DROPPER,
        Blocks.OBSERVER, Blocks.PISTON, Blocks.STICKY_PISTON,
        Blocks.LANTERN, Blocks.SEA_LANTERN, Blocks.GLOWSTONE
    ));

    private static final Set<Block> SECONDARY_BLOCKS = new HashSet<>(Arrays.asList(
        Blocks.TORCH, Blocks.WALL_TORCH,
        Blocks.OAK_PLANKS, Blocks.SPRUCE_PLANKS, Blocks.BIRCH_PLANKS,
        Blocks.OAK_LOG, Blocks.SPRUCE_LOG, Blocks.BIRCH_LOG,
        Blocks.COBBLESTONE, Blocks.STONE_BRICKS,
        Blocks.GLASS, Blocks.GLASS_PANE,
        Blocks.OAK_FENCE, Blocks.COBBLESTONE_WALL
    ));

    private static final Map<ChunkPos, Float> chunkScores = new HashMap<>();
    private static final Map<ChunkPos, Long> lastScan = new HashMap<>();
    private static final long SCAN_INTERVAL_MS = 3000;

    public static void tick(MinecraftClient client) {
        if (client.world == null || client.player == null) return;
        ChunkPos playerChunk = client.player.getChunkPos();
        int radius = 4;
        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                ChunkPos pos = new ChunkPos(playerChunk.x + dx, playerChunk.z + dz);
                long now = System.currentTimeMillis();
                if (lastScan.getOrDefault(pos, 0L) + SCAN_INTERVAL_MS > now) continue;
                lastScan.put(pos, now);
                WorldChunk chunk = client.world.getChunk(pos.x, pos.z);
                chunkScores.put(pos, scoreChunk(chunk, pos, client));
            }
        }
    }

    private static float scoreChunk(WorldChunk chunk, ChunkPos pos, MinecraftClient client) {
        int primary = 0, secondary = 0;
        int minY = client.world.getBottomY();
        int maxY = client.world.getTopY();
        for (int x = 0; x < 16; x++) {
            for (int y = minY; y < maxY; y++) {
                for (int z = 0; z < 16; z++) {
                    Block b = chunk.getBlockState(new BlockPos(pos.getStartX()+x, y, pos.getStartZ()+z)).getBlock();
                    if (BASE_BLOCKS.contains(b)) primary++;
                    else if (SECONDARY_BLOCKS.contains(b)) secondary++;
                }
            }
        }
        float score = Math.min(((primary * 8f) + secondary) / 800f * 100f, 100f);
        if (primary >= 5 && score < 15f) score = 15f;
        return score;
    }

    public static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;
        Camera camera = context.camera();
        Vec3d camPos = camera.getPos();
        Vec3d lookDir = client.player.getRotationVec(context.tickCounter().getTickDelta(false));
        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider.Immediate immediate = client.getBufferBuilders().getEntityVertexConsumers();

        for (Map.Entry<ChunkPos, Float> entry : chunkScores.entrySet()) {
            ChunkPos pos = entry.getKey();
            float score = entry.getValue();
            if (score < 5f) continue;
            double cx = pos.getStartX() + 8, cy = 64, cz = pos.getStartZ() + 8;
            Vec3d toChunk = new Vec3d(cx - camPos.x, cy - camPos.y, cz - camPos.z);
            double dist = toChunk.length();
            if (dist > 256 || lookDir.dotProduct(toChunk.normalize()) < 0.966) continue;
            matrices.push();
            matrices.translate(cx - camPos.x, cy - camPos.y, cz - camPos.z);
            matrices.multiply(camera.getRotation());
            float scale = (float)(dist * 0.025f);
            matrices.scale(-scale, -scale, scale);
            String label = String.format("BASE %.0f%%", score);
            int color = score >= 75 ? 0xFF4444 : score >= 45 ? 0xFFAA00 : 0x44FF44;
            client.textRenderer.draw(
                label, -client.textRenderer.getWidth(label) / 2f, 0, color, true,
                matrices.peek().getPositionMatrix(), immediate,
                TextRenderer.TextLayerType.NORMAL, 0,
                net.minecraft.client.render.LightmapTextureManager.MAX_LIGHT_COORDINATE
            );
            matrices.pop();
        }
        immediate.draw();
    }

    public static Map<ChunkPos, Float> getScores() {
        return Collections.unmodifiableMap(chunkScores);
    }
}