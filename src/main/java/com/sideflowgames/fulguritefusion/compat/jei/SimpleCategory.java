package com.sideflowgames.fulguritefusion.compat.jei;

import com.sideflowgames.fulguritefusion.compat.viewer.ViewerRecipes;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.List;

// One page layout for every simple machine: up to 2 inputs, an arrow, up to 2 outputs, and a line of text under
// them (Fm cost, a chance, ...).
public class SimpleCategory implements IRecipeCategory<ViewerRecipes.Simple> {
    private static final int SLOT = 18;
    private static final int ARROW_X = 2 * SLOT + 8;
    private static final int OUT_X = ARROW_X + 24 + 8;
    public static final int WIDTH = OUT_X + 2 * SLOT + 2;
    public static final int HEIGHT = SLOT + 14;

    private final IRecipeType<ViewerRecipes.Simple> type;
    private final Component title;
    private final IDrawable icon;

    public SimpleCategory(IGuiHelper gui, IRecipeType<ViewerRecipes.Simple> type, String title, ItemStack icon) {
        this.type = type;
        this.title = Component.literal(title);
        this.icon = gui.createDrawableItemStack(icon);
    }

    @Override
    public IRecipeType<ViewerRecipes.Simple> getRecipeType() {
        return type;
    }

    @Override
    public Component getTitle() {
        return title;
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
    public void setRecipe(IRecipeLayoutBuilder builder, ViewerRecipes.Simple recipe, IFocusGroup focuses) {
        List<List<ItemStack>> inputs = recipe.inputs();
        // One input sits next to the arrow; two sit side by side.
        int inX = inputs.size() == 1 ? SLOT : 0;
        for (int i = 0; i < inputs.size(); i++) {
            builder.addInputSlot(inX + i * SLOT + 1, 1).setStandardSlotBackground().addItemStacks(inputs.get(i));
        }
        for (int i = 0; i < recipe.outputs().size(); i++) {
            builder.addOutputSlot(OUT_X + i * SLOT + 1, 1).setOutputSlotBackground().addItemStack(recipe.outputs().get(i));
        }
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, ViewerRecipes.Simple recipe, IFocusGroup focuses) {
        builder.addRecipeArrow().setPosition(ARROW_X, 1);
        if (!recipe.note().isEmpty()) {
            builder.addText(Component.literal(recipe.note()), WIDTH, 10).setPosition(0, SLOT + 4)
                    .setColor(0xFF606060).setShadow(false);
        }
    }
}
