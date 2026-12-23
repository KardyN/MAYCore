/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.common.pollution;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import static java.lang.Math.max;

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

    public PollutionData()
    {
        this.pm = 0.0f;
        this.co2 = 0.0f;
        this.so2 = 0.0f;
        this.no2 = 0.0f;
    }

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

    public PollutionData copy()
    {
        return new PollutionData(this.pm, this.co2, this.so2, this.no2);
    }

    public void set(float pm, float co2, float so2, float no2)
    {
        this.pm = pm;
        this.co2 = co2;
        this.so2 = so2;
        this.no2 = no2;
    }

    public void set(float[] data)
    {
        this.pm = data[0];
        this.co2 = data[1];
        this.so2 = data[2];
        this.no2 = data[3];
    }

    public void add(float pm, float co2, float so2, float no2)
    {
        this.pm += pm;
        this.co2 += co2;
        this.so2 += so2;
        this.no2 += no2;
    }

    public void add(float[] data)
    {
        this.pm += data[0];
        this.co2 += data[1];
        this.so2 += data[2];
        this.no2 += data[3];
    }

    public void add(float delta)
    {
        this.pm += delta;
        this.co2 += delta;
        this.so2 += delta;
        this.no2 += delta;
    }

    public void resetNegativeValues()
    {
        this.pm = max(pm, 0.0f);
        this.co2 = max(co2, 0.0f);
        this.so2 = max(so2, 0.0f);
        this.no2 = max(no2, 0.0f);
    }
}
