/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.mixin.minecraft;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.kardyn.may.common.pollution.IPollutionSource;

@Mixin(FireBlock.class)
public abstract class FireBlockMixin implements IPollutionSource
{
    @Override
    public float[] may$getPollutionPerTick()
    {
        return new float[] {0.0f, 0.5f, 0.2f, 0.1f};
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void may$tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random, CallbackInfo ci)
    {
        IPollutionSource.addPollution(level, pos, this.may$getPollutionPerTick()); // The delay is baked in getFireTickDelay.
    }
}
