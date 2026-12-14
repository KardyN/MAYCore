/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.client.gui;

import blusunrize.immersiveengineering.client.gui.IEContainerScreen;
import blusunrize.immersiveengineering.client.gui.info.EnergyInfoArea;
import blusunrize.immersiveengineering.client.gui.info.FluidInfoArea;
import blusunrize.immersiveengineering.client.gui.info.InfoArea;
import com.google.common.collect.ImmutableList;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import tech.kardyn.may.common.gui.HeatExchangerMenu;

import javax.annotation.Nonnull;

import java.util.List;

import static blusunrize.immersiveengineering.api.IEApi.ieLoc;
import static tech.kardyn.may.common.util.MAYResLocManager.mayResLoc;

public class HeatExchangerScreen extends IEContainerScreen<HeatExchangerMenu>
{
    public static final ResourceLocation TEXTURE = mayResLoc("textures/gui/heat_exchanger.png");
    private static final ResourceLocation TANK = ieLoc("refinery/tank_overlay");

    public HeatExchangerScreen(HeatExchangerMenu container, Inventory invPlayer, Component component)
    {
        super(container, invPlayer, component, TEXTURE);
    }

    @Nonnull
    @Override
    protected List<InfoArea> makeInfoAreas(){
        return ImmutableList.of(
            new FluidInfoArea(menu.tubeInput, new Rect2i(leftPos+16, topPos+20, 16, 47), 20, 51, TANK),
            new FluidInfoArea(menu.shellOutput, new Rect2i(leftPos+32, topPos+20, 16, 47), 20, 51, TANK),
            new FluidInfoArea(menu.tubeOutput, new Rect2i(leftPos+48, topPos+20, 16, 47), 20, 51, TANK),
            new FluidInfoArea(menu.shellInput, new Rect2i(leftPos+64, topPos+20, 16, 47), 20, 51, TANK),
            new EnergyInfoArea(leftPos+157, topPos+21, menu.energy)
        );
    }
}
