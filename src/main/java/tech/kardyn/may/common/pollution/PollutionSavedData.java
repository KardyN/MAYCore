/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.common.pollution;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import tech.kardyn.may.network.ChunkPollutionPacket;

import java.util.HashMap;
import java.util.Map;

public final class PollutionSavedData extends SavedData
{
    public static final String ID = "may_pollution";
    public static final Factory<PollutionSavedData> FACTORY =
        new Factory<>(PollutionSavedData::new, PollutionSavedData::load, null);
    private final Map<Long, PollutionData> pollutionByChunk = new HashMap<>();

    public static PollutionSavedData get(ServerLevel level)
    {
        return level.getDataStorage().computeIfAbsent(FACTORY, ID);
    }

    private static PollutionSavedData load(CompoundTag compoundTag, HolderLookup.Provider provider)
    {
        PollutionSavedData data = new PollutionSavedData();
        ListTag entries = compoundTag.getList("chunks", ListTag.TAG_COMPOUND);

        for (int i = 0; i < entries.size(); i++)
        {
            CompoundTag entry = entries.getCompound(i);
            long key = ChunkPos.asLong(entry.getInt("x"), entry.getInt("z"));
            PollutionData value = new PollutionData(
                entry.getFloat("pm"),
                entry.getFloat("co2"),
                entry.getFloat("so2"),
                entry.getFloat("no2")
            );
            data.pollutionByChunk.put(key, value);
        }
        return data;
    }

    @Override
    public @NotNull CompoundTag save(CompoundTag compoundTag, HolderLookup.@NotNull Provider provider)
    {
        ListTag entries = new ListTag();

        pollutionByChunk.forEach((key, value) ->
        {
            ChunkPos pos = new ChunkPos(key);
            CompoundTag entry = new CompoundTag();
            entry.putInt("x", pos.x);
            entry.putInt("z", pos.z);
            entry.putFloat("pm", value.pm());
            entry.putFloat("co2", value.co2());
            entry.putFloat("so2", value.so2());
            entry.putFloat("no2", value.no2());
            entries.add(entry);
        });

        compoundTag.put("chunks", entries);
        return compoundTag;
    }

    public boolean contains(ChunkPos pos)
    {
        return pollutionByChunk.containsKey(ChunkPos.asLong(pos.x, pos.z));
    }

    public PollutionData getPollution(ChunkPos pos)
    {
        PollutionData data = pollutionByChunk.get(ChunkPos.asLong(pos.x, pos.z));
        return data == null ? new PollutionData() : data.copy();
    }

    public void setPollution(ChunkPos pos, PollutionData data)
    {
        long key = ChunkPos.asLong(pos.x, pos.z);
        pollutionByChunk.put(key, data.copy());
        setDirty();
    }

    public PollutionData addPollution(ChunkPos pos, float[] delta)
    {
        long key = ChunkPos.asLong(pos.x, pos.z);
        PollutionData data = pollutionByChunk.computeIfAbsent(key, k -> new PollutionData());
        data.add(delta);
        setDirty();
        return data.copy();
    }

    public void updatePollution(ServerLevel serverLevel)
    {
        final float dissipationRate = 0.01f;
        final float diffusionFraction = 0.1f;

        Map<Long, float[]> deltaMap = new HashMap<>();

        for (Map.Entry<Long, PollutionData> entry : pollutionByChunk.entrySet())
        {
            long key = entry.getKey();
            ChunkPos pos = new ChunkPos(key);
            PollutionData data = entry.getValue();
            long[] neighbouringChunks = {
                ChunkPos.asLong(pos.x + 1, pos.z), // E
                ChunkPos.asLong(pos.x - 1, pos.z), // W
                ChunkPos.asLong(pos.x, pos.z + 1), // S
                ChunkPos.asLong(pos.x, pos.z - 1)  // N
            };

            data.add(-dissipationRate);

            data.resetNegativeValues();

            float[] pollution = { data.pm(), data.co2(), data.so2(), data.no2()};

            for (int i = 0; i < 4; i++)
            {
                float delta = pollution[i] * diffusionFraction;
                deltaMap.computeIfAbsent(key, k -> new float[4])[i] -= delta;
                delta /= 4.0f;
                for (long neighbour : neighbouringChunks)
                {
                    deltaMap.computeIfAbsent(neighbour, k -> new float[4])[i] += delta;
                }
            }
        }

        for (Map.Entry<Long, float[]> entry : deltaMap.entrySet())
        {
            long key = entry.getKey();
            float[] deltas = entry.getValue();

            this.pollutionByChunk.computeIfAbsent(key, k -> new PollutionData()).add(deltas);
        }

        for (Map.Entry<Long, PollutionData> entry : this.pollutionByChunk.entrySet())
        {
            long key = entry.getKey();
            ChunkPos pos = new ChunkPos(key);
            PollutionData data = entry.getValue();

            PacketDistributor.sendToPlayersTrackingChunk(
                serverLevel,
                pos,
                new ChunkPollutionPacket(pos, data.pm(), data.co2(), data.so2(), data.no2())
            );
        }

        setDirty();
    }
}
