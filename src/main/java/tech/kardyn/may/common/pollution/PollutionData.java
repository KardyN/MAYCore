/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.common.pollution;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public final class PollutionData
{
    public static final Codec<PollutionData> CODEC =
        RecordCodecBuilder.create(pollutionDataInstance -> pollutionDataInstance.group(
            Codec.FLOAT.fieldOf("pm").forGetter(PollutionData::pm),
            Codec.FLOAT.fieldOf("co2").forGetter(PollutionData::co2),
            Codec.FLOAT.fieldOf("so2").forGetter(PollutionData::so2),
            Codec.FLOAT.fieldOf("no2").forGetter(PollutionData::no2)
        ).apply(pollutionDataInstance, PollutionData::new));

    private float pm;
    private float co2;
    private float so2;
    private float no2;

    public PollutionData(float pm, float co2, float so2, float no2)
    {
        this.pm = pm;
        this.co2 = co2;
        this.so2 = so2;
        this.no2 = no2;
    }

    public float pm() { return pm;}
    public float co2() { return co2;}
    public float so2() { return so2;}
    public float no2() { return no2;}

    public void update(float pm, float co2, float so2, float no2)
    {
        this.pm = pm;
        this.co2 = co2;
        this.so2 = so2;
        this.no2 = no2;
    }
}
