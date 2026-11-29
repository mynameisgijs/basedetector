package com.basedetector;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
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
        if (now - lastScan > SCAN_INTERVAL_MS) { lastScan = now; scanBlocks(client); }
        Camera camera = context.camera();
        Vec3d camPos = camera.getPos();
        MatrixStack matrices = context.matrixStack();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableDepthTest();
        RenderSystem.lineWidth(1.5f);
        Tessellator tess = Tessellator.getInstance();
        BufferBuilder buf = tess.begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);
        Matrix4f mat = matrices.peek().getPositionMatrix();
        for (BlockPos pos : targets) {
            double dx = pos.getX() - camPos.x, dy = pos.getY() - camPos.y, dz = pos.getZ() - camPos.z;
            if (Math.sqrt(dx*dx+dy*dy+dz*dz) > 128) continue;
            drawBox(buf, mat, (float)dx, (float)dy, (float)dz, 1f, 0.3f, 0.9f, 1f);
        }
        BufferRenderer.drawWithGlobalProgram(buf.end());
        RenderSystem.enableDepthTest();
        RenderSystem.disableBlend();
    }

    private static void scanBlocks(MinecraftClient client) {
        targets.clear();
        ChunkPos playerChunk = client.player.getChunkPos();
        for (int dx = -6; dx <= 6; dx++) {
            for (int dz = -6; dz <= 6; dz++) {
                int cx = playerChunk.x+dx, cz = playerChunk.z+dz;
                WorldChunk chunk = client.world.getChunk(cx, cz);
                int minY = client.world.getBottomY(), maxY = client.world.getTopY();
                int sx = cx*16, sz = cz*16;
                for (int x = 0; x < 16; x++)
                    for (int y = minY; y < maxY; y++)
                        for (int z = 0; z < 16; z++) {
                            BlockPos bp = new BlockPos(sx+x, y, sz+z);
                            if (BaseDetectorMod.config.espBlocks.contains(chunk.getBlockState(bp).getBlock()))
                                targets.add(bp);
                        }
            }
        }
    }

    private static void drawBox(BufferBuilder buf, Matrix4f mat, float x, float y, float z, float r, float g, float b, float a) {
        int[][] e = {{0,0,0,1,0,0},{1,0,0,1,1,0},{1,1,0,0,1,0},{0,1,0,0,0,0},{0,0,1,1,0,1},{1,0,1,1,1,1},{1,1,1,0,1,1},{0,1,1,0,0,1},{0,0,0,0,0,1},{1,0,0,1,0,1},{1,1,0,1,1,1},{0,1,0,0,1,1}};
        for (int[] i : e) { buf.vertex(mat,x+i[0],y+i[1],z+i[2]).color(r,g,b,a); buf.vertex(mat,x+i[3],y+i[4],z+i[5]).color(r,g,b,a); }
    }
}