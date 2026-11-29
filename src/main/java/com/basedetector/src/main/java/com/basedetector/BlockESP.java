package com.basedetector;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.GameRenderer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.*;
import net.minecraft.world.chunk.WorldChunk;
import org.joml.Matrix4f;
import java.util.*;

public class BlockESP {

    private static final List<BlockPos> targets = new ArrayList<>();
    private static long lastScan = 0;
    private static final long SCAN_INTERVAL_MS = 2000;

    public static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (client.world == null || client.player == null) return;
        if (BaseDetectorMod.config.espBlocks.isEmpty()) return;

        long now = System.currentTimeMillis();
        if (now - lastScan > SCAN_INTERVAL_MS) {
            lastScan = now;
            scanBlocks(client);
        }

        Camera camera = context.camera();
        Vec3d camPos = camera.getPos();
        MatrixStack matrices = context.matrixStack();

        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.lineWidth(1.5f);

        Tessellator tessellator = Tessellator.getInstance();
        BufferBuilder buffer = tessellator.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        Matrix4f matrix = matrices.peek().getPositionMatrix();

        for (BlockPos pos : targets) {
            double dx = pos.getX() - camPos.x;
            double dy = pos.getY() - camPos.y;
            double dz = pos.getZ() - camPos.z;
            double dist = Math.sqrt(dx*dx + dy*dy + dz*dz);
            if (dist > 128) continue;
            drawBox(buffer, matrix, (float)dx, (float)dy, (float)dz, 1f, 0.3f, 0.9f, 1f);
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());

        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void scanBlocks(MinecraftClient client) {
        targets.clear();
        ChunkPos playerChunk = client.player.getChunkPos();
        int radius = 6;

        for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
                int chunkX = playerChunk.x + dx;
                int chunkZ = playerChunk.z + dz;
                WorldChunk chunk = client.world.getChunk(chunkX, chunkZ);
                int minY = client.world.getBottomY();
                int maxY = client.world.getTopY();
                int startX = chunkX * 16;
                int startZ = chunkZ * 16;

                for (int x = 0; x < 16; x++) {
                    for (int y = minY; y < maxY; y++) {
                        for (int z = 0; z < 16; z++) {
                            BlockPos bp = new BlockPos(startX + x, y, startZ + z);
                            if (BaseDetectorMod.config.espBlocks.contains(
                                    chunk.getBlockState(bp).getBlock())) {
                                targets.add(bp);
                            }
                        }
                    }
                }
            }
        }
    }

    private static void drawBox(BufferBuilder buf, Matrix4f mat,
                                float x, float y, float z,
                                float r, float g, float b, float a) {
        int[][] edges = {
            {0,0,0,1,0,0},{1,0,0,1,1,0},{1,1,0,0,1,0},{0,1,0,0,0,0},
            {0,0,1,1,0,1},{1,0,1,1,1,1},{1,1,1,0,1,1},{0,1,1,0,0,1},
            {0,0,0,0,0,1},{1,0,0,1,0,1},{1,1,0,1,1,1},{0,1,0,0,1,1}
        };
        for (int[] e : edges) {
            buf.vertex(mat, x+e[0], y+e[1], z+e[2]).color(r,g,b,a);
            buf.vertex(mat, x+e[3], y+e[4], z+e[5]).color(r,g,b,a);
        }
    }
}