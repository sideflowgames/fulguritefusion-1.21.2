package com.sideflowgames.fulguritefusion.compat.viewer;

import com.sideflowgames.fulguritefusion.block.ColliderCoreBlockEntity;
import com.sideflowgames.fulguritefusion.block.ColliderInjectorBlockEntity;
import com.sideflowgames.fulguritefusion.block.EuConverterBlockEntity;
import com.sideflowgames.fulguritefusion.block.FeConverterBlockEntity;
import com.sideflowgames.fulguritefusion.block.FulguriteChargerBlockEntity;
import com.sideflowgames.fulguritefusion.block.FusionColliderBlockEntity;
import com.sideflowgames.fulguritefusion.block.MachineConnectorBlockEntity;
import com.sideflowgames.fulguritefusion.block.MachineControllerBlockEntity;
import com.sideflowgames.fulguritefusion.block.ReactorConsoleBlockEntity;
import com.sideflowgames.fulguritefusion.block.SkyCollectorBlockEntity;
import com.sideflowgames.fulguritefusion.block.StormBatteryBlockEntity;
import com.sideflowgames.fulguritefusion.block.StormForgeBlockEntity;
import com.sideflowgames.fulguritefusion.block.StormFurnaceBlockEntity;
import com.sideflowgames.fulguritefusion.farm.ShockFarmControllerBlockEntity;
import com.sideflowgames.fulguritefusion.harvester.LatexHarvesterBlockEntity;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.ArrayList;
import java.util.List;

// The lines a block info overlay (Jade) shows for the block the player looks at. Built on the server from the same
// status text the blocks give when right-clicked, split into one line per part. Nothing here depends on Jade.
public final class BlockInfo {
    private BlockInfo() {}

    // Leading labels dropped from status text, because the overlay already names the block.
    private static final String[] LABELS = {"Charger: ", "Mini Collider: ", "Storm Collider: ", "FE Converter: ",
            "EU Converter: ", "Collider Injector: ", "Fusion Reactor: ", "Reactor Console: ", "Machine Connector: "};

    // Empty if this isn't one of our blocks (or has nothing to say).
    public static List<String> lines(BlockEntity be) {
        List<String> out = new ArrayList<>();
        if (be == null || be.getLevel() == null) return out;
        try {
            if (be instanceof MachineControllerBlockEntity m) {
                split(out, m.statusText(), be);
                out.addAll(m.extraLines());
            } else if (be instanceof ColliderCoreBlockEntity c) split(out, c.statusText(), be);
            else if (be instanceof ColliderInjectorBlockEntity c) split(out, c.statusText(), be);
            else if (be instanceof EuConverterBlockEntity c) split(out, c.statusText(), be);
            else if (be instanceof FeConverterBlockEntity c) split(out, c.statusText(), be);
            else if (be instanceof FulguriteChargerBlockEntity c) split(out, c.statusText(), be);
            else if (be instanceof FusionColliderBlockEntity c) split(out, c.statusText(), be);
            else if (be instanceof ReactorConsoleBlockEntity c) split(out, c.statusText(), be);
            else if (be instanceof MachineConnectorBlockEntity c) split(out, c.statusText(), be);
            else if (be instanceof StormBatteryBlockEntity c) split(out, c.statusText(), be);
            else if (be instanceof StormFurnaceBlockEntity c) split(out, c.statusText(), be);
            else if (be instanceof StormForgeBlockEntity f) {
                for (Component line : f.statusLines()) out.add(line.getString());
            } else if (be instanceof LatexHarvesterBlockEntity h) split(out, h.statusLine(), be);
            else if (be instanceof ShockFarmControllerBlockEntity f) split(out, f.statusLine().getString(), be);
            else if (be instanceof SkyCollectorBlockEntity s && !s.status().isEmpty()) out.add(capital(s.status()));
        } catch (RuntimeException e) {
            // A half-built or unloading structure: show nothing rather than break the overlay.
            out.clear();
        }
        return out;
    }

    private static void split(List<String> out, String text, BlockEntity be) {
        String name = be.getBlockState().getBlock().getName().getString() + ": ";
        if (text.startsWith(name)) text = text.substring(name.length());
        for (String label : LABELS) {
            if (text.startsWith(label)) {
                text = text.substring(label.length());
                break;
            }
        }
        for (String part : text.split(" \\| ")) {
            if (!part.isBlank()) out.add(capital(part.trim()));
        }
    }

    private static String capital(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
