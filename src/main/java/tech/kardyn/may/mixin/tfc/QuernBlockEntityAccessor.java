/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.mixin.tfc;

import net.dries007.tfc.common.blockentities.QuernBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(QuernBlockEntity.class)
public interface QuernBlockEntityAccessor
{
    @Accessor("recipeTimer")
    float may$getRecipeTimer();
}
