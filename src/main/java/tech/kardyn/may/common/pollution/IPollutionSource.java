/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.common.pollution;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import tech.kardyn.may.network.ChunkPollutionPacket;

public interface IPollutionSource
{
    long may$getNextPollutionTick();
    void may$setNextPollutionTick(Level level, long currentTick);

    default boolean may$canTickPollution(Level level)
    {
        long currentTick = level.getGameTime();

        if (currentTick < may$getNextPollutionTick()) return false;
        may$setNextPollutionTick(level, currentTick);
        return true;
    }

    default float[] may$getPollutionPerTick()
    {
        return new float[] {0.0f, 0.0f, 0.0f, 0.0f};
    }

    default long may$getPollutionTickDelay(RandomSource random)
    {
        return (long) 30 + random.nextInt(10);
    }

    static void addPollution(Level level, BlockPos pos, float[] delta)
    {
        ChunkPos chunkPos = new ChunkPos(pos);
        PollutionData data = PollutionSavedData.get((ServerLevel) level).addPollution(chunkPos, delta);
        PacketDistributor.sendToPlayersTrackingChunk(
            (ServerLevel) level,
            chunkPos,
            new ChunkPollutionPacket(chunkPos, data.pm(), data.co2(), data.so2(), data.no2()));
    }
}
