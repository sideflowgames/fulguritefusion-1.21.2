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

// Storm Forge and Titan Forge: every part goes on the anvil together (up to 6, in two rows of 3), then the forge
// pours in the Fm cost.
public class ForgeCategory implements IRecipeCategory<ViewerRecipes.Forge> {
    private static final int SLOT = 18;
    private static final int ARROW_X = 3 * SLOT + 8;
    private static final int OUT_X = ARROW_X + 24 + 8;
    public static final int WIDTH = OUT_X + SLOT + 26;
    public static final int HEIGHT = 2 * SLOT + 14;

    private final IRecipeType<ViewerRecipes.Forge> type;
    private final Component title;
    private final IDrawable icon;

    public ForgeCategory(IGuiHelper gui, IRecipeType<ViewerRecipes.Forge> type, String title, ItemStack icon) {
        this.type = type;
        this.title = Component.literal(title);
        this.icon = gui.createDrawableItemStack(icon);
    }

    @Override
    public IRecipeType<ViewerRecipes.Forge> getRecipeType() {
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
    public void setRecipe(IRecipeLayoutBuilder builder, ViewerRecipes.Forge recipe, IFocusGroup focuses) {
        for (int i = 0; i < recipe.parts().size() && i < 6; i++) {
            builder.addInputSlot((i % 3) * SLOT + 1, (i / 3) * SLOT + 1).setStandardSlotBackground()
                    .addItemStacks(recipe.parts().get(i));
        }
        builder.addOutputSlot(OUT_X + 1, SLOT / 2 + 1).setOutputSlotBackground().addItemStack(recipe.result());
        builder.setShapeless();
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, ViewerRecipes.Forge recipe, IFocusGroup focuses) {
        builder.addRecipeArrow().setPosition(ARROW_X, SLOT / 2 + 1);
        builder.addText(Component.literal(String.format("%,d Fm", recipe.fmCost())), WIDTH, 10)
                .setPosition(0, 2 * SLOT + 4).setColor(0xFF606060).setShadow(false);
    }
}
