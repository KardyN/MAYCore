/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.mixin.tfc;

import net.dries007.tfc.client.overworld.LevelRendererExtension;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import tech.kardyn.may.client.overworld.ClientPollution;

@Mixin(LevelRendererExtension.class)
public abstract class LevelRendererExtensionMixin
{
    @Redirect(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getSkyColor(Lnet/minecraft/world/phys/Vec3;F)Lnet/minecraft/world/phys/Vec3;"))
    private static Vec3 may$getSkyColor(ClientLevel instance, Vec3 pos, float partialTick)
    {
        Vec3 originalValue = instance.getSkyColor(pos, partialTick);

        return ClientPollution.applySkyColorTint(originalValue);
    }
}
