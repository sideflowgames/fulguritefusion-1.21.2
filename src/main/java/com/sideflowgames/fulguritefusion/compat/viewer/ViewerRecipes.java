package com.sideflowgames.fulguritefusion.compat.viewer;

import com.sideflowgames.fulguritefusion.ModBlocks;
import com.sideflowgames.fulguritefusion.ModItems;
import com.sideflowgames.fulguritefusion.block.FulguriteChargerBlockEntity;
import com.sideflowgames.fulguritefusion.block.MachineControllerBlockEntity;
import com.sideflowgames.fulguritefusion.block.StormColliderBlockEntity;
import com.sideflowgames.fulguritefusion.forge.ForgeRecipes;
import com.sideflowgames.fulguritefusion.forge.TitanForgeRecipes;
import com.sideflowgames.fulguritefusion.item.FusionFuelItem;
import com.sideflowgames.fulguritefusion.machine.MachineType;
import com.sideflowgames.fulguritefusion.pairing.Pairings;
import com.sideflowgames.fulguritefusion.power.WireTier;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
import java.util.List;

// Every Fulgurite Fusion recipe that isn't a vanilla recipe type, as plain lists of item stacks, for recipe
// viewers (JEI, and EMI through JEI). Nothing here depends on JEI, so it is safe to load without it.
//
// The recipes themselves live in the machines (MachineType, ForgeRecipes, ...). Keep these lists in step
// when a machine's recipes change.
public final class ViewerRecipes {
    private ViewerRecipes() {}

    // inputs: one list of choices per input slot (shown cycling). note: an extra line under the recipe, or "".
    public record Simple(List<List<ItemStack>> inputs, List<ItemStack> outputs, String note) {}

    // A Storm Forge or Titan Forge recipe: every part goes on the anvil together.
    public record Forge(String name, List<List<ItemStack>> parts, ItemStack result, int fmCost) {}

    // A pairing of two exotic materials in the Storm Collider (or the big reactor).
    public record Pairing(Pairings.Pairing pairing, ItemStack a, ItemStack b, ItemStack fuel) {}

    // ---------- Processing machines ----------

    public static List<Simple> machine(MachineType type) {
        List<Simple> out = new ArrayList<>();
        switch (type) {
            case PRESS -> {
                add(out, Items.COPPER_INGOT, 1, ModItems.COPPER_SHEET.get(), 1);
                add(out, Items.IRON_INGOT, 1, ModItems.IRON_SHEET.get(), 1);
                add(out, Items.GOLD_INGOT, 1, ModItems.GOLD_SHEET.get(), 1);
                add(out, ModItems.SILVER_INGOT.get(), 1, ModItems.SILVER_SHEET.get(), 1);
                add(out, ModItems.MAGNETITE_INGOT.get(), 1, ModItems.MAGNETITE_PLATE.get(), 1);
                add(out, ModItems.FULGURITE_SHARD.get(), 4, ModItems.FULGURITE.get(), 1);
            }
            case WIRE_EXTRUDER -> {
                add(out, ModItems.COPPER_SHEET.get(), 1, ModItems.RAW_WIRE.get(), 2);
                out.add(new Simple(List.of(one(ModItems.RAW_WIRE.get(), 2), one(ModItems.IRON_SHEET.get(), 1)),
                        List.of(new ItemStack(ModItems.RAW_REINFORCED_WIRE.get(), 2)), ""));
                for (WireTier tier : WireTier.values()) {
                    if (tier.insulated) continue;
                    int n = new int[]{4, 2, 1}[tier.gauge];
                    out.add(new Simple(List.of(one(ModItems.wireItem(tier), n), one(ModItems.MALLEABLE_RUBBER.get(), 1)),
                            List.of(new ItemStack(ModItems.wireItem(tier.insulatedVersion()), n)), ""));
                }
            }
            case KILN -> {
                add(out, ModItems.FULGURITE.get(), 2, ModItems.COIL_SEGMENT.get(), 1);
                out.add(new Simple(List.of(one(Items.SAND, 1), one(ModItems.FULGURITE_SHARD.get(), 1)),
                        List.of(new ItemStack(ModBlocks.FULGURITE_BLAST_GLASS_ITEM.get(), 4)), ""));
                out.add(new Simple(List.of(one(Items.COBBLED_DEEPSLATE, 1), one(ModItems.FULGURITE_SHARD.get(), 1)),
                        List.of(new ItemStack(ModBlocks.REINFORCED_FULGURITE_ITEM.get(), 4)), ""));
            }
            case CRUSHER -> {
                add(out, ModBlocks.RAW_FULGURITE_ITEM.get(), 1, ModItems.FULGURITE_SHARD.get(), 10);
                add(out, Items.RAW_IRON, 1, ModItems.CRUSHED_IRON.get(), 2);
                add(out, Items.RAW_COPPER, 1, ModItems.CRUSHED_COPPER.get(), 2);
                add(out, Items.RAW_GOLD, 1, ModItems.CRUSHED_GOLD.get(), 2);
                add(out, ModItems.RAW_MAGNETITE.get(), 1, ModItems.CRUSHED_MAGNETITE.get(), 2);
                add(out, ModItems.RAW_ARGENTITE.get(), 1, ModItems.CRUSHED_ARGENTITE.get(), 2);
                out.add(new Simple(List.of(stacks(ModBlocks.MAGNETITE_ORE_ITEM.get(), ModBlocks.DEEPSLATE_MAGNETITE_ORE_ITEM.get(),
                        ModBlocks.STORMSTONE_MAGNETITE_ORE_ITEM.get())), List.of(new ItemStack(ModItems.RAW_MAGNETITE.get(), 2)), ""));
                out.add(new Simple(List.of(stacks(ModBlocks.ARGENTITE_ORE_ITEM.get(), ModBlocks.DEEPSLATE_ARGENTITE_ORE_ITEM.get(),
                        ModBlocks.STORMSTONE_ARGENTITE_ORE_ITEM.get())), List.of(new ItemStack(ModItems.RAW_ARGENTITE.get(), 2)), ""));
                ore(out, Items.RAW_IRON, 2, Items.IRON_ORE, Items.DEEPSLATE_IRON_ORE);
                ore(out, Items.RAW_COPPER, 6, Items.COPPER_ORE, Items.DEEPSLATE_COPPER_ORE);
                ore(out, Items.RAW_GOLD, 2, Items.GOLD_ORE, Items.DEEPSLATE_GOLD_ORE);
                ore(out, Items.COAL, 2, Items.COAL_ORE, Items.DEEPSLATE_COAL_ORE);
                ore(out, Items.REDSTONE, 8, Items.REDSTONE_ORE, Items.DEEPSLATE_REDSTONE_ORE);
                ore(out, Items.LAPIS_LAZULI, 8, Items.LAPIS_ORE, Items.DEEPSLATE_LAPIS_ORE);
                ore(out, Items.DIAMOND, 2, Items.DIAMOND_ORE, Items.DEEPSLATE_DIAMOND_ORE);
                ore(out, Items.EMERALD, 2, Items.EMERALD_ORE, Items.DEEPSLATE_EMERALD_ORE);
                ore(out, Items.QUARTZ, 2, Items.NETHER_QUARTZ_ORE);
                ore(out, Items.GOLD_NUGGET, 8, Items.NETHER_GOLD_ORE);
                ore(out, Items.NETHERITE_SCRAP, 2, Items.ANCIENT_DEBRIS);
                add(out, Items.STONE, 1, Items.COBBLESTONE, 1);
                add(out, Items.COBBLESTONE, 1, Items.GRAVEL, 1);
                out.add(new Simple(List.of(one(Items.GRAVEL, 1)), List.of(new ItemStack(Items.SAND), new ItemStack(Items.FLINT)),
                        "Flint: 50% chance"));
                add(out, Items.SANDSTONE, 1, Items.SAND, 4);
                add(out, Items.RED_SANDSTONE, 1, Items.RED_SAND, 4);
            }
            case BANBURY_MIXER -> add(out, ModItems.DRIED_RUBBER.get(), 1, ModItems.MALLEABLE_RUBBER.get(), 1);
            case LATEX_VULCANIZER -> out.add(new Simple(List.of(one(ModItems.LATEX_BUCKET.get(), 1)),
                    List.of(new ItemStack(ModItems.DRIED_RUBBER.get(), MachineControllerBlockEntity.RUBBER_PER_RUN)),
                    "1 bucket of latex (piped in or from a bucket)"));
            // The Arc Furnace runs every smelting recipe; the viewer shows it on the vanilla smelting page.
            // This is its one extra recipe.
            case FURNACE -> out.add(new Simple(List.of(one(ModItems.LATEX_BUCKET.get(), 1)),
                    List.of(new ItemStack(ModItems.DRIED_RUBBER.get(), 2), new ItemStack(Items.BUCKET)), ""));
        }
        return out;
    }

    public static ItemStack machineIcon(MachineType type) {
        return new ItemStack(switch (type) {
            case PRESS -> ModBlocks.PRESS_ITEM.get();
            case FURNACE -> ModBlocks.ARC_FURNACE_ITEM.get();
            case WIRE_EXTRUDER -> ModBlocks.WIRE_EXTRUDER_ITEM.get();
            case KILN -> ModBlocks.KILN_ITEM.get();
            case CRUSHER -> ModBlocks.CRUSHER_ITEM.get();
            case BANBURY_MIXER -> ModBlocks.BANBURY_MIXER_ITEM.get();
            case LATEX_VULCANIZER -> ModBlocks.LATEX_VULCANIZER_ITEM.get();
        });
    }

    // ---------- Fulgurite Charger ----------

    public static List<Simple> charger() {
        return List.of(new Simple(List.of(one(ModItems.EMPTY_SPARK_CELL.get(), 1)), List.of(new ItemStack(ModItems.SPARK_CELL.get())),
                String.format("%,d Fm", FulguriteChargerBlockEntity.fmPerCell())));
    }

    // ---------- Storm Collider ----------

    public static List<Simple> colliderCrafting() {
        List<Simple> out = new ArrayList<>();
        for (Item[] r : StormColliderBlockEntity.craftingPairs()) {
            out.add(new Simple(List.of(one(r[0], 1), one(r[1], 1)), List.of(new ItemStack(r[2])), ""));
        }
        return out;
    }

    public static List<Pairing> pairings() {
        List<Pairing> out = new ArrayList<>();
        for (Pairings.Pairing p : Pairings.all()) {
            ItemStack fuel = p.tier() == Pairings.Tier.FIZZLE || p.tier() == Pairings.Tier.WILDCARD
                    ? ItemStack.EMPTY : FusionFuelItem.create(p.id(), p.id());
            out.add(new Pairing(p, new ItemStack(ModItems.MATERIALS[p.a()].get()), new ItemStack(ModItems.MATERIALS[p.b()].get()), fuel));
        }
        return out;
    }

    // ---------- Storm Forge and Titan Forge ----------

    public static List<Forge> stormForge() {
        return forge(ForgeRecipes.all());
    }

    public static List<Forge> titanForge() {
        return forge(TitanForgeRecipes.all());
    }

    private static List<Forge> forge(List<ForgeRecipes.Recipe> recipes) {
        List<ItemStack> candidates = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item != Items.AIR) candidates.add(new ItemStack(item));
        }
        // Fuel capsules only exist with a pairing on them, so add one of each result.
        for (Pairings.Pairing p : Pairings.all()) candidates.add(FusionFuelItem.create(p.id(), p.id()));

        List<Forge> out = new ArrayList<>();
        for (ForgeRecipes.Recipe r : recipes) {
            List<List<ItemStack>> parts = new ArrayList<>();
            List<ForgeRecipes.Part> all = new ArrayList<>();
            all.add(r.base());
            all.addAll(r.others());
            for (ForgeRecipes.Part part : all) {
                List<ItemStack> matches = new ArrayList<>();
                for (ItemStack c : candidates) {
                    if (part.test().test(c)) matches.add(c.copyWithCount(part.count()));
                }
                parts.add(matches);
            }
            out.add(new Forge(r.name(), parts, new ItemStack(r.result().get()), r.fmCost()));
        }
        return out;
    }

    // ---------- Helpers ----------

    private static void add(List<Simple> out, Item in, int inCount, Item result, int outCount) {
        out.add(new Simple(List.of(one(in, inCount)), List.of(new ItemStack(result, outCount)), ""));
    }

    private static void ore(List<Simple> out, Item result, int count, Item... ores) {
        out.add(new Simple(List.of(stacks(ores)), List.of(new ItemStack(result, count)), ""));
    }

    private static List<ItemStack> one(Item item, int count) {
        return List.of(new ItemStack(item, count));
    }

    private static List<ItemStack> stacks(Item... items) {
        List<ItemStack> out = new ArrayList<>();
        for (Item i : items) out.add(new ItemStack(i));
        return out;
    }
}
