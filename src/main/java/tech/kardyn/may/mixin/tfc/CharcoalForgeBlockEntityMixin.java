/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.mixin.tfc;

import net.dries007.tfc.common.blockentities.CharcoalForgeBlockEntity;
import net.dries007.tfc.common.blocks.devices.CharcoalForgeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import tech.kardyn.may.common.pollution.IPollutionSource;

@Mixin(CharcoalForgeBlockEntity.class)
public abstract class CharcoalForgeBlockEntityMixin implements IPollutionSource
{
    @Unique private long may$nextPollutionTick = Long.MIN_VALUE;

    @Override
    public long may$getNextPollutionTick()
    {
        return may$nextPollutionTick;
    }

    @Override
    public void may$setNextPollutionTick(Level level, long currentTick)
    {
        may$nextPollutionTick = level.getGameTime() + may$getPollutionTickDelay(level.random);
    }

    @Override
    public float[] may$getPollutionPerTick()
    {
        return new float[] {0.0f, 0.5f, 0.2f, 0.1f};
    }

    @Inject(method = "serverTick", at = @At(value = "TAIL"))
    private static void may$serverTick(Level level, BlockPos pos, BlockState state, CharcoalForgeBlockEntity forge, CallbackInfo ci)
    {
        if (state.getValue(CharcoalForgeBlock.HEAT) > 0)
        {
            IPollutionSource source = (IPollutionSource) forge;
            if (source.may$canTickPollution(level))
            {
                float[] pollution = source.may$getPollutionPerTick();
                IPollutionSource.addPollution(level, pos, pollution);
            }
        }
    }
}
