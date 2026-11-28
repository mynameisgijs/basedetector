package com.basedetector;

import net.minecraft.block.Block;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import java.util.HashSet;
import java.util.Set;

public class ModConfig {
    public boolean chunkDetectionEnabled = true;
    public boolean blockEspEnabled = false;
    public Set<Block> espBlocks = new HashSet<>();

    public void addEspBlock(String blockId) {
        Identifier id = Identifier.tryParse(blockId);
        if (id != null && Registries.BLOCK.containsId(id)) {
            espBlocks.add(Registries.BLOCK.get(id));
        }
    }

    public void removeEspBlock(String blockId) {
        Identifier id = Identifier.tryParse(blockId);
        if (id != null) {
            espBlocks.remove(Registries.BLOCK.get(id));
        }
    }
}
