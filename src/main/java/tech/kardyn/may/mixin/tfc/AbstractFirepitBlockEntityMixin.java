/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.mixin.tfc;

import net.dries007.tfc.common.blockentities.AbstractFirepitBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.kardyn.may.common.pollution.IPollutionSource;

@Mixin(AbstractFirepitBlockEntity.class)
public class AbstractFirepitBlockEntityMixin implements IPollutionSource
{
    @Shadow private float dirtiness;

    @Override
    public float[] may$getPollutionPerTick()
    {
        float pollution = Mth.clamp(dirtiness, 0.0f, 1.0f);
        return new float[] {0.0f, pollution, 0.2f*pollution, 0.1f*pollution};
    }

    @Inject(method = "serverTick", at = @At("TAIL"))
    private static void may$serverTick(Level level, BlockPos pos, BlockState state, AbstractFirepitBlockEntity<?> firepit, CallbackInfo ci)
    {
        float[] pollution = ((IPollutionSource) firepit).may$getPollutionPerTick();
        IPollutionSource.addPollution(level, pos, pollution);
    }
}
