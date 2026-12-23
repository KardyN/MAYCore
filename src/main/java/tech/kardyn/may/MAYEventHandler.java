/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may;

import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.slf4j.Logger;
import tech.kardyn.may.common.pollution.PollutionData;
import tech.kardyn.may.common.pollution.PollutionSavedData;
import tech.kardyn.may.network.ChunkPollutionPacket;

public final class MAYEventHandler
{
    public static final Logger LOGGER = LogUtils.getLogger();

    public static void init()
    {
        final IEventBus bus = NeoForge.EVENT_BUS;

        bus.addListener(MAYEventHandler::onChunkWatch);
        bus.addListener(MAYEventHandler::onLevelTick);
    }

    public static void onChunkWatch(ChunkWatchEvent.Watch event)
    {
        LevelChunk chunk = event.getChunk();
        PollutionData data = PollutionSavedData.get(event.getLevel()).getPollution(chunk.getPos());

        MAYCore.LOGGER.debug(
            "Sending pollution for {}: pm={}, co2={}, so2={}, no2={}",
            chunk.getPos(), data.pm(), data.co2(), data.so2(), data.no2()
        );

        PacketDistributor.sendToPlayer(
            event.getPlayer(),
            new ChunkPollutionPacket(chunk.getPos(), data.pm(), data.co2(), data.so2(), data.no2())
        );
    }

    public static void onLevelTick(LevelTickEvent.Post event)
    {
        Level level = event.getLevel();
        if (level instanceof ServerLevel serverLevel)
        {
            long currentTick = event.getLevel().getGameTime();
            if (currentTick % 100L == 0)
            {
                PollutionSavedData.get(serverLevel).updatePollution(serverLevel);
            }
        }
    }
}
