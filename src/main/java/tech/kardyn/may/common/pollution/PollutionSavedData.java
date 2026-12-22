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
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;

public final class PollutionSavedData extends SavedData
{
    public static final String ID = "may_pollution";
    public static final Factory<PollutionSavedData> FACTORY =
        new Factory<>(PollutionSavedData::new, PollutionSavedData::load, null);
    public static final double HOTSPOT_THRESHOLD = 100.0;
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
}
