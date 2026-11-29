package com.basedetector;

import com.mojang.blaze3d.systems.RenderSystem;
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
