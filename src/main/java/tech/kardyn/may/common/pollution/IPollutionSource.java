/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.common.pollution;

import com.mojang.logging.LogUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;
import tech.kardyn.may.common.util.MAYAttachments;
import tech.kardyn.may.network.ChunkPollutionPacket;

public interface IPollutionSource
{
    Logger LOGGER = LogUtils.getLogger();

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

    static void addPollution(Level level, BlockPos pos, float[] deltaPollution)
    {
        ChunkAccess chunk = level.getChunk(pos);
        AttachmentType<PollutionData> pollutionAttachment = MAYAttachments.POLLUTION.get();
        PollutionData pollution = chunk.getData(pollutionAttachment);

        pollution.update(
            pollution.pm() + deltaPollution[0],
            pollution.co2() + deltaPollution[1],
            pollution.so2() + deltaPollution[2],
            pollution.no2() + deltaPollution[3]
        );
        chunk.setData(pollutionAttachment, pollution);
        PacketDistributor.sendToPlayersTrackingChunk((ServerLevel) level, chunk.getPos(), new ChunkPollutionPacket(chunk.getPos(), pollution.pm(), pollution.co2(), pollution.so2(), pollution.no2()));
    }
}
