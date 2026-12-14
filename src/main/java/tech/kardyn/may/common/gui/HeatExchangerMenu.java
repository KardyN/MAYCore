/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.common.gui;

import blusunrize.immersiveengineering.api.energy.IMutableEnergyStorage;
import blusunrize.immersiveengineering.api.energy.MutableEnergyStorage;
import blusunrize.immersiveengineering.common.gui.IEContainerMenu;
import blusunrize.immersiveengineering.common.gui.sync.GenericContainerData;
import flaxbeard.immersivepetroleum.common.util.inventory.FluidTankFiltered;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.energy.IEnergyStorage;
import tech.kardyn.may.common.multiblock.logic.HeatExchangerLogic;

public class HeatExchangerMenu extends IEContainerMenu {
    public final IEnergyStorage energy;
    public final FluidTankFiltered tubeInput;
    public final FluidTankFiltered tubeOutput;
    public final FluidTankFiltered shellInput;
    public final FluidTankFiltered shellOutput;

    private HeatExchangerMenu(IEContainerMenu.MenuContext ctx, IMutableEnergyStorage energy, HeatExchangerLogic.Tanks tanks) {
        super(ctx);
        this.energy = energy;
        this.tubeInput = tanks.tubeInput();
        this.tubeOutput = tanks.tubeOutput();
        this.shellInput = tanks.shellInput();
        this.shellOutput = tanks.shellOutput();
        this.addGenericData(GenericContainerData.energy(energy));
        this.addGenericData(this.tubeInput.getContainerData());
        this.addGenericData(this.tubeOutput.getContainerData());
        this.addGenericData(this.shellInput.getContainerData());
        this.addGenericData(this.shellOutput.getContainerData());
    }

    public static HeatExchangerMenu makeServer(MenuType<?> type, int id, Inventory invPlayer, IEContainerMenu.MultiblockMenuContext<HeatExchangerLogic.State> ctx) {
        HeatExchangerLogic.State state = ctx.mbContext().getState();
        return new HeatExchangerMenu(multiblockCtx(type, id, ctx), state.getEnergy(), state.tanks);
    }

    public static HeatExchangerMenu makeClient(MenuType<?> type, int id, Inventory invPlayer) {
        return new HeatExchangerMenu(
            clientCtx(type, id),
            new MutableEnergyStorage(HeatExchangerLogic.ENERGY_CAPACITY),
            new HeatExchangerLogic.Tanks());
    }
}
