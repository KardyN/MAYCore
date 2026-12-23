/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.mixin.tfc;


import net.dries007.tfc.client.particle.TFCParticles;
import net.dries007.tfc.common.blocks.devices.BlastFurnaceBlock;
import net.dries007.tfc.util.Helpers;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BlastFurnaceBlock.class)
public abstract class BlastFurnaceBlockMixin
{
    @Shadow public static int getChimneyLevels(Level level, BlockPos pos) {throw new UnsupportedOperationException("Implemented via mixin");}

    @Inject(method = "animateTick", at = @At(value = "TAIL"))
    private static void may$animateTick(BlockState state, Level level, BlockPos pos, RandomSource random, CallbackInfo ci)
    {
        double x = (double) pos.getX() + 0.5;
        double y = (double) pos.getY() + getChimneyLevels(level, pos);
        double z = (double) pos.getZ() + 0.5;

        for (int i = 0; i < 1 + random.nextInt(3); i++)
        {
            level.addAlwaysVisibleParticle(TFCParticles.SMOKE_4.get(), x + (double)(Helpers.triangle(random) * 0.5F), y + random.nextDouble(), z + (double)(Helpers.triangle(random) * 0.5F), 0.0, 0.07, 0.0);
        }
    }
}
