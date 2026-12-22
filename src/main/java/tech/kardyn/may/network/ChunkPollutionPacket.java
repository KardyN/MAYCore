/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.network;

import io.netty.buffer.ByteBuf;
import net.dries007.tfc.network.StreamCodecs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import org.jetbrains.annotations.NotNull;
import tech.kardyn.may.common.pollution.PollutionData;
import tech.kardyn.may.common.util.MAYAttachments;
import tech.kardyn.may.common.util.MAYResLocManager;

public record ChunkPollutionPacket(ChunkPos pos, float pm, float co2, float so2, float no2) implements CustomPacketPayload
{
    public static final CustomPacketPayload.Type<ChunkPollutionPacket> TYPE = new CustomPacketPayload.Type<>(MAYResLocManager.mayResLoc("chunk_watch"));
    public static final StreamCodec<ByteBuf, ChunkPollutionPacket> CODEC = new StreamCodec<>()
    {
        @Override
        public @NotNull ChunkPollutionPacket decode(@NotNull ByteBuf byteBuf)
        {
            ChunkPos pos = StreamCodecs.CHUNK_POS.decode(byteBuf);
            float pm = ByteBufCodecs.FLOAT.decode(byteBuf);
            float co2 = ByteBufCodecs.FLOAT.decode(byteBuf);
            float so2 = ByteBufCodecs.FLOAT.decode(byteBuf);
            float no2 = ByteBufCodecs.FLOAT.decode(byteBuf);
            return new ChunkPollutionPacket(pos, pm, co2, so2, no2);
        }

        @Override
        public void encode(ByteBuf o, ChunkPollutionPacket chunkPollutionPacket)
        {
            StreamCodecs.CHUNK_POS.encode(o, chunkPollutionPacket.pos);
            ByteBufCodecs.FLOAT.encode(o, chunkPollutionPacket.pm);
            ByteBufCodecs.FLOAT.encode(o, chunkPollutionPacket.co2);
            ByteBufCodecs.FLOAT.encode(o, chunkPollutionPacket.so2);
            ByteBufCodecs.FLOAT.encode(o, chunkPollutionPacket.no2);
        }
    };

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type()
    {
        return TYPE;
    }

    public void handle()
    {
        final ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return;
        final LevelChunk chunk = level.getChunk(pos.x, pos.z);
        PollutionData pollution = chunk.getData(MAYAttachments.POLLUTION.get());

        pollution.update(pm, co2, so2, no2);
        chunk.setData(MAYAttachments.POLLUTION.get(), pollution);
    }
}
