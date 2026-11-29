package com.sideflowgames.fulguritefusion.compat.jei;

import com.sideflowgames.fulguritefusion.FulguriteFusion;
import com.sideflowgames.fulguritefusion.ModBlocks;
import com.sideflowgames.fulguritefusion.ModItems;
import com.sideflowgames.fulguritefusion.compat.viewer.ViewerRecipes;
import com.sideflowgames.fulguritefusion.farm.FarmBlocks;
import com.sideflowgames.fulguritefusion.machine.MachineType;
import com.sideflowgames.fulguritefusion.pairing.PairingDiscoveries;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IRecipeManager;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

// JEI support (EMI shows JEI plugins too). JEI finds this class by its @JeiPlugin annotation, and only when JEI
// is installed, so nothing here loads without it.
//
// Pages: one per processing machine, the Fulgurite Charger, Storm Collider crafting, Fusion Pairings (each one
// hidden until the player has discovered it), the Storm Forge and the Titan Forge. Multiblocks get short hint
// pages; the guide book has the full build.
@JeiPlugin
public class FulguriteFusionJei implements IModPlugin {
    private static final Identifier UID = rl("jei_plugin");

    private static final Map<MachineType, IRecipeType<ViewerRecipes.Simple>> MACHINES = new EnumMap<>(MachineType.class);
    static {
        for (MachineType type : MachineType.values()) {
            MACHINES.put(type, IRecipeType.create(rl(type.id), ViewerRecipes.Simple.class));
        }
    }
    public static final IRecipeType<ViewerRecipes.Simple> CHARGER = IRecipeType.create(rl("fulgurite_charger"), ViewerRecipes.Simple.class);
    public static final IRecipeType<ViewerRecipes.Simple> COLLIDER = IRecipeType.create(rl("storm_collider"), ViewerRecipes.Simple.class);
    public static final IRecipeType<ViewerRecipes.Pairing> PAIRING = IRecipeType.create(rl("fusion_pairing"), ViewerRecipes.Pairing.class);
    public static final IRecipeType<ViewerRecipes.Forge> STORM_FORGE = IRecipeType.create(rl("storm_forge"), ViewerRecipes.Forge.class);
    public static final IRecipeType<ViewerRecipes.Forge> TITAN_FORGE = IRecipeType.create(rl("titan_forge"), ViewerRecipes.Forge.class);

    // The pairing pages as registered (JEI hides and shows these exact objects).
    private static List<ViewerRecipes.Pairing> pairings = List.of();
    private static IJeiRuntime runtime;
    private static boolean listening;

    private static Identifier rl(String path) {
        return Identifier.fromNamespaceAndPath(FulguriteFusion.MODID, path);
    }

    @Override
    public Identifier getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        for (MachineType type : MachineType.values()) {
            registration.addRecipeCategories(new SimpleCategory(gui, MACHINES.get(type), title(type), ViewerRecipes.machineIcon(type)));
        }
        registration.addRecipeCategories(
                new SimpleCategory(gui, CHARGER, "Fulgurite Charger", new ItemStack(ModBlocks.FULGURITE_CHARGER_ITEM.get())),
                new SimpleCategory(gui, COLLIDER, "Storm Collider", new ItemStack(ModBlocks.STORM_COLLIDER_ITEM.get())),
                new PairingCategory(gui, PAIRING, new ItemStack(ModItems.FUSION_FUEL.get())),
                new ForgeCategory(gui, STORM_FORGE, "Storm Forge", new ItemStack(ModBlocks.STORM_FORGE_ITEM.get())),
                new ForgeCategory(gui, TITAN_FORGE, "Titan Forge", new ItemStack(ModBlocks.TITAN_FORGE_ITEM.get())));
    }

    private static String title(MachineType type) {
        return switch (type) {
            case PRESS -> "Press";
            case FURNACE -> "Arc Furnace";
            case WIRE_EXTRUDER -> "Wire Extruder";
            case KILN -> "Kiln";
            case CRUSHER -> "Crusher";
            case BANBURY_MIXER -> "Banbury Mixer";
            case LATEX_VULCANIZER -> "Latex Vulcanizer";
        };
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        for (MachineType type : MachineType.values()) {
            registration.addRecipes(MACHINES.get(type), ViewerRecipes.machine(type));
        }
        registration.addRecipes(CHARGER, ViewerRecipes.charger());
        registration.addRecipes(COLLIDER, ViewerRecipes.colliderCrafting());
        pairings = ViewerRecipes.pairings();
        registration.addRecipes(PAIRING, pairings);
        registration.addRecipes(STORM_FORGE, ViewerRecipes.stormForge());
        registration.addRecipes(TITAN_FORGE, ViewerRecipes.titanForge());
        info(registration);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        for (MachineType type : MachineType.values()) {
            registration.addCraftingStation(MACHINES.get(type), ViewerRecipes.machineIcon(type));
        }
        // The Arc Furnace runs every smelting recipe too.
        registration.addCraftingStation(RecipeTypes.SMELTING, ModBlocks.ARC_FURNACE_ITEM.get());
        registration.addCraftingStation(CHARGER, ModBlocks.FULGURITE_CHARGER_ITEM.get());
        registration.addCraftingStation(COLLIDER, ModBlocks.STORM_COLLIDER_ITEM.get());
        registration.addCraftingStation(PAIRING, ModBlocks.STORM_COLLIDER_ITEM.get(), ModBlocks.FUSION_COLLIDER_ITEM.get());
        registration.addCraftingStation(STORM_FORGE, ModBlocks.STORM_FORGE_ITEM.get());
        registration.addCraftingStation(TITAN_FORGE, ModBlocks.TITAN_FORGE_ITEM.get());
    }

    // ---------- Pairings: shown once discovered ----------

    @Override
    public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
        runtime = jeiRuntime;
        if (!listening) {
            listening = true;
            PairingDiscoveries.onClientChange(() -> Minecraft.getInstance().execute(FulguriteFusionJei::updatePairings));
        }
        updatePairings();
    }

    @Override
    public void onRuntimeUnavailable() {
        runtime = null;
    }

    private static void updatePairings() {
        if (runtime == null) return;
        IRecipeManager manager = runtime.getRecipeManager();
        List<ViewerRecipes.Pairing> known = new ArrayList<>(), unknown = new ArrayList<>();
        for (ViewerRecipes.Pairing p : pairings) {
            (PairingDiscoveries.knownOnClient(p.pairing().id()) ? known : unknown).add(p);
        }
        if (!unknown.isEmpty()) manager.hideRecipes(PAIRING, unknown);
        if (!known.isEmpty()) manager.unhideRecipes(PAIRING, known);
    }

    // ---------- Hint pages ----------

    private static void info(IRecipeRegistration r) {
        String guide = "The Fulgurite Fusion guide book shows the full build.";
        for (MachineType type : MachineType.values()) {
            page(r, ViewerRecipes.machineIcon(type).getItem(),
                    "The controller of a " + (type.shape.size == 2 ? "2x2x2" : "3x3x3")
                            + " machine of Arc Casings, with power, input and output ports. It runs at the speed of its lowest casing.", guide);
        }
        page(r, ModBlocks.MINI_COLLIDER_ITEM.get(),
                "The center of a 7x7 ring: Fulgurite Ring blocks, a Collider Input and two Collider Injectors. Spark Cells race around the ring and collide here to make Fm.", guide);
        page(r, ModBlocks.STORM_COLLIDER_ITEM.get(),
                "Swap it in for the Mini Collider to turn the ring into a pairing machine. Load a material into each injector to see what they make together.", guide);
        page(r, ModBlocks.FUSION_COLLIDER_ITEM.get(),
                "The heart of the Fusion Reactor, in the middle of its blast chamber. Burns Fusion Fuel for huge amounts of Fm, and sometimes much worse.", guide);
        page(r, FarmBlocks.CONTROLLER_ITEM.get(),
                "Goes in the middle of one edge of a 5x5 or 7x7 farm floor of Galvanic Soil. Tesla Prongs shock the mobs it spawns, and a Farm Collector catches the drops.", guide);
        page(r, ModBlocks.LATEX_HARVESTER_ITEM.get(),
                "Place it against the base of a rubber tree and build its ring around the trunk. Taps the tree for latex.", guide);
        page(r, ModBlocks.STORM_FORGE_ITEM.get(),
                "The Forge Anvil sits on a floor of Tempered Arc Casing with a Conductor Pylon on each corner. Set the items on the anvil and feed it Fm.", guide);
        page(r, ModBlocks.TITAN_FORGE_ITEM.get(),
                "A bigger, hungrier forge built from Stormreach stone, with a Storm Pylon on each corner.", guide);
        page(r, ModBlocks.SKY_COLLECTOR_ITEM.get(),
                "Needs open sky. Gathers what falls from it, but only in the right place at the right time.");
    }

    private static void page(IRecipeRegistration r, ItemLike item, String... lines) {
        Component[] text = new Component[lines.length];
        for (int i = 0; i < lines.length; i++) text[i] = Component.literal(lines[i]);
        r.addIngredientInfo(item, text);
    }
}
