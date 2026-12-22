/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.client;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.CustomizeGuiOverlayEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import tech.kardyn.may.common.pollution.PollutionData;
import tech.kardyn.may.common.util.MAYAttachments;

import java.util.Locale;

public final class MAYClientEventHandler
{
    public static final Logger LOGGER = LogUtils.getLogger();

    public static void init()
    {
        final IEventBus bus = NeoForge.EVENT_BUS;

        bus.addListener(MAYClientEventHandler::onDebugText);
    }

    public static void onDebugText(CustomizeGuiOverlayEvent.DebugText event)
    {
        Level level = Minecraft.getInstance().level;
        LocalPlayer player = Minecraft.getInstance().player;
        assert level != null;
        assert player != null;
        PollutionData data = level.getChunkAt(player.blockPosition()).getData(MAYAttachments.POLLUTION.get());
        event.getLeft().add(String.format(Locale.ROOT, "MAY Pollution: PM %.2f | CO₂ %.2f | SO₂ %.2f | NO₂ %.2f", data.pm(), data.co2(), data.so2(), data.no2()));
    }
}
