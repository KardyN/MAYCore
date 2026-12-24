/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.client.overworld;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import tech.kardyn.may.common.pollution.PollutionData;
import tech.kardyn.may.common.util.MAYAttachments;

public final class ClientPollution
{
    private static final float MIN = 50.0f;
    private static final float MAX = 500.0f;
    private static final float TRANSITION_SPEED = 0.02f;

    private static final Vec3 PM_POLLUTION_TINT = new Vec3(0.45, 0.38, 0.32);
    private static final Vec3 SO2_POLLUTION_TINT = new Vec3(0.56, 0.59, 0.62);
    private static final Vec3 NO2_POLLUTION_TINT = new Vec3(0.55, 0.34, 0.23);

    private static float currentPMStrength;
    private static float currentSO2Strength;
    private static float currentNO2Strength;

    public static float getCurrentPMStrength()
    {
        return currentPMStrength;
    }

    public static float getCurrentSO2Strength()
    {
        return currentSO2Strength;
    }

    public static float getCurrentNO2Strength()
    {
        return currentNO2Strength;
    }

    private static float smoothStrength(float pollution)
    {
        if (Float.isNaN(pollution)) return 0.0f;

        float clamped = Mth.clamp((pollution - MIN) / (MAX - MIN), 0.0f, 1.0f);
        return clamped * clamped * (3 - 2 *clamped);
    }

    public static Vec3 applySkyColorTint(Vec3 originalValue)
    {
        float total = currentPMStrength + currentSO2Strength + currentNO2Strength;
        if (total <= 0.0) return originalValue;

        Vec3 targetTint = PM_POLLUTION_TINT.scale(currentPMStrength)
            .add(SO2_POLLUTION_TINT.scale(currentSO2Strength))
            .add(NO2_POLLUTION_TINT.scale(currentNO2Strength))
            .scale(1.0 / total);

        float delta = 1.0f
            - (1.0f - currentPMStrength)
            * (1.0f - currentSO2Strength)
            * (1.0f - currentNO2Strength);

        return originalValue.lerp(targetTint, delta);
    }

    public static void update()
    {
        Minecraft minecraft = Minecraft.getInstance();

        if (minecraft.level == null)
        {
            currentPMStrength = 0.0f;
            currentSO2Strength = 0.0f;
            currentNO2Strength = 0.0f;
            return;
        }

        PollutionData data = minecraft.level.getChunkAt(
            BlockPos.containing(minecraft.gameRenderer.getMainCamera().getPosition())
            ).getData(MAYAttachments.POLLUTION.get());

        currentPMStrength = Mth.lerp(TRANSITION_SPEED, currentPMStrength, smoothStrength(data.pm()));
        currentSO2Strength = Mth.lerp(TRANSITION_SPEED, currentSO2Strength, smoothStrength(data.so2()));
        currentNO2Strength = Mth.lerp(TRANSITION_SPEED, currentNO2Strength, smoothStrength(data.no2()));
    }
}
