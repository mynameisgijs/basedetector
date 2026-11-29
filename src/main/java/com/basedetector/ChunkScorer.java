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
                float score = scoreChunk(chunk, pos, client);
                chunkScores.put(pos, score);
            }
        }
    }

    private static float scoreChunk(WorldChunk chunk, ChunkPos pos, MinecraftClient client) {
        int primaryCount = 0;
        int secondaryCount = 0;
        int minY = client.world.getBottomY();
        int maxY = client.world.getTopY();

        for (int x = 0; x < 16; x++) {
            for (int y = minY; y < maxY; y++) {
                for (int z = 0; z < 16; z++) {
                    Block block = chunk.getBlockState(new BlockPos(
                        pos.getStartX() + x, y, pos.getStartZ() + z
                    )).getBlock();

                    if (BASE_BLOCKS.contains(block)) primaryCount++;
                    else if (SECONDARY_BLOCKS.contains(block)) secondaryCount++;
                }
            }
        }

        float raw = (primaryCount * 8f) + (secondaryCount * 1f);
        float score = Math.min((raw / 800f) * 100f, 100f);
        if (primaryCount >= 5 && score < 15f) score = 15f;

        return score;
    }

    public static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.player == null || client.world == null) return;

        Camera camera = context.camera();
        Vec3d camPos = camera.getPos();
        Vec3d lookDir = client.player.getRotationVec(context.tickCounter().getTickDelta(false));

        MatrixStack matrices = context.matrixStack();
        VertexConsumerProvider.Immediate immediate =
            client.getBufferBuilders().getEntityVertexConsumers();

        for (Map.Entry<ChunkPos, Float> entry : chunkScores.entrySet()) {
            ChunkPos pos = entry.getKey();
            float score = entry.getValue();
            if (score < 5f) continue;

            double cx = pos.getStartX() + 8;
            double cy = 64;
            double cz = pos.getStartZ() + 8;

            Vec3d toChunk = new Vec3d(cx - camPos.x, cy - camPos.y, cz - camPos.z);
            double dist = toChunk.length();
            if (dist > 256) continue;

            Vec3d normToChunk = toChunk.normalize();
            double dot = lookDir.dotProduct(normToChunk);
            if (dot < 0.966) continue;

            matrices.push();
            matrices.translate(cx - camPos.x, cy - camPos.y, cz - camPos.z);
            matrices.multiply(camera.getRotation());
            float scale = (float) (dist * 0.025f);
            matrices.scale(-scale, -scale, scale);

            String label = String.format("BASE %.0f%%", score);
            int color = scoreColor(score);

            client.textRenderer.draw(
                Text.literal(label),
                -client.textRenderer.getWidth(label) / 2f,
                0,
                color,
                true,
                matrices.peek().getPositionMatrix(),
                immediate,
                net.minecraft.client.render.LightmapTextureManager.MAX_LIGHT_COORDINATE
            );

            matrices.pop();
        }

        immediate.draw();
    }

    private static int scoreColor(float score) {
        if (score >= 75) return 0xFF4444;
        if (score >= 45) return 0xFFAA00;
        return 0x44FF44;
    }

    public static Map<ChunkPos, Float> getScores() {
        return Collections.unmodifiableMap(chunkScores);
    }
}
