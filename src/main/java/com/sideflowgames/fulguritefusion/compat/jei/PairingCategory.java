package com.sideflowgames.fulguritefusion.compat.jei;

import com.sideflowgames.fulguritefusion.ModItems;
import com.sideflowgames.fulguritefusion.compat.viewer.ViewerRecipes;
import com.sideflowgames.fulguritefusion.pairing.Pairings;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.world.item.ItemStack;

import java.util.List;

// Fusion pairings in the Storm Collider. Each page only shows once this player has seen that pairing burn in the
// big reactor (see FulguriteFusionJei); until then it stays a discovery.
public class PairingCategory implements IRecipeCategory<ViewerRecipes.Pairing> {
    private static final int SLOT = 18;
    private static final int ARROW_X = 2 * SLOT + 8;
    private static final int OUT_X = ARROW_X + 24 + 8;
    public static final int WIDTH = 160;
    public static final int HEIGHT = SLOT + 36;

    private final IRecipeType<ViewerRecipes.Pairing> type;
    private final IDrawable icon;

    public PairingCategory(IGuiHelper gui, IRecipeType<ViewerRecipes.Pairing> type, ItemStack icon) {
        this.type = type;
        this.icon = gui.createDrawableItemStack(icon);
    }

    @Override
    public IRecipeType<ViewerRecipes.Pairing> getRecipeType() {
        return type;
    }

    @Override
    public Component getTitle() {
        return Component.literal("Fusion Pairings");
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, ViewerRecipes.Pairing recipe, IFocusGroup focuses) {
        builder.addInputSlot(1, 1).setStandardSlotBackground().addItemStack(recipe.a());
        builder.addInputSlot(SLOT + 1, 1).setStandardSlotBackground().addItemStack(recipe.b());
        if (!recipe.fuel().isEmpty()) {
            builder.addOutputSlot(OUT_X + 1, 1).setOutputSlotBackground().addItemStack(recipe.fuel());
        }
        ItemStack byproduct = byproduct(recipe.pairing().id());
        if (!byproduct.isEmpty()) {
            builder.addOutputSlot(OUT_X + SLOT + 1, 1).setOutputSlotBackground().addItemStack(byproduct);
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, ViewerRecipes.Pairing recipe, IFocusGroup focuses) {
        builder.addRecipeArrow().setPosition(ARROW_X, 1);
        Pairings.Pairing p = recipe.pairing();
        String yield = switch (p.tier()) {
            case FIZZLE -> "No reaction: the materials are wasted";
            case WILDCARD -> "Random result each time";
            default -> String.format("Reactor yield: %,d Fm", p.fuelFm());
        };
        List<FormattedText> lines = List.of(
                Component.literal(p.name() + " (" + p.tier().display() + ")"),
                Component.literal(yield),
                Component.literal(p.effect()));
        builder.addText(lines, WIDTH, 34).setPosition(0, SLOT + 3).setColor(0xFF505050).setShadow(false);
    }

    // The fixed byproducts (see StormColliderBlockEntity.byproduct).
    private static ItemStack byproduct(int id) {
        return switch (id) {
            case 5 -> new ItemStack(ModItems.RESONANT_SHARD.get());
            case 14 -> new ItemStack(ModItems.PEARL_EMBER.get());
            case 18 -> new ItemStack(ModItems.PRIME_SPARK_FRAGMENT.get());
            case 60 -> new ItemStack(ModItems.LIVING_SPARK.get());
            default -> ItemStack.EMPTY;
        };
    }
}
