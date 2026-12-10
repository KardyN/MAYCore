/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.mixin.create;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.simibubi.create.compat.jei.CreateJEI;
import com.simibubi.create.compat.jei.category.CreateRecipeCategory;
import net.minecraft.world.item.crafting.RecipeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.function.Supplier;

@Mixin(value = CreateJEI.class, remap = false)
public abstract class CreateJEIMixin
{
    @WrapOperation(method = "loadCategories",at = @At(value = "INVOKE", target = "Lcom/simibubi/create/compat/jei/category/CreateRecipeCategory$Builder;addTypedRecipesExcluding(Ljava/util/function/Supplier;Ljava/util/function/Supplier;)Lcom/simibubi/create/compat/jei/category/CreateRecipeCategory$Builder;"))
    private CreateRecipeCategory.Builder<?> skipMillingRecipesForCrusher(CreateRecipeCategory.Builder<?> instance, Supplier<RecipeType<?>> recipeType, Supplier<RecipeType<?>> excluded, Operation<CreateRecipeCategory.Builder<?>> original)
    {
        return instance;
    }
}
