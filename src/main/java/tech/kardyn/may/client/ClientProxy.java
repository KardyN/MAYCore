/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.client;

import blusunrize.immersiveengineering.common.CommonProxy;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import tech.kardyn.may.client.gui.HeatExchangerScreen;
import tech.kardyn.may.common.MAYMenuTypes;

public class ClientProxy extends CommonProxy
{
    public void registerMenuScreens(RegisterMenuScreensEvent ev){
        ev.register(MAYMenuTypes.HEAT_EXCHANGER.getType(), HeatExchangerScreen::new);
    }
}
