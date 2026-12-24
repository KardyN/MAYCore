/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may;

import com.mojang.logging.LogUtils;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.slf4j.Logger;
import tech.kardyn.may.client.MAYClientEventHandler;
import tech.kardyn.may.client.ClientProxy;
import tech.kardyn.may.common.MAYMenuTypes;
import tech.kardyn.may.common.block.MAYBlocks;
import tech.kardyn.may.common.component.food.MAYFoodTraits;
import tech.kardyn.may.common.crafting.MAYRecipeTypes;
import tech.kardyn.may.common.crafting.MAYRecipeSerializers;
import tech.kardyn.may.common.crafting.MAYResourceManagerReloadListener;
import tech.kardyn.may.common.item.MAYItems;
import tech.kardyn.may.common.multiblock.MAYMultiblocks;
import tech.kardyn.may.common.util.MAYAttachments;
import tech.kardyn.may.common.util.MAYInteractionManager;
import tech.kardyn.may.config.MAYConfig;
import tech.kardyn.may.network.PacketManager;

@Mod(MAYCore.MOD_ID)
public class MAYCore
{
    public static final String MOD_ID = "may";
    public static final String MOD_NAME = "Materials Around You";
    public static final Logger LOGGER = LogUtils.getLogger();

    public MAYCore(IEventBus modEventBus, ModContainer mod)
    {
        mod.registerConfig(ModConfig.Type.CLIENT, MAYConfig.CLIENT.spec());

        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(this::registerMenuScreens);
        modEventBus.addListener(PacketManager::setup);
        MAYBlocks.init(modEventBus);
        MAYItems.init(modEventBus);
        MAYAttachments.init(modEventBus);
        MAYFoodTraits.init(modEventBus);
        MAYMultiblocks.init(modEventBus);
        MAYRecipeTypes.init(modEventBus);
        MAYRecipeSerializers.init(modEventBus);
        MAYMenuTypes.forceClassLoad();
        MAYEventHandler.init();
        NeoForge.EVENT_BUS.addListener(this::addReloadListeners);
        NeoForge.EVENT_BUS.register(this);

        if (FMLEnvironment.dist == Dist.CLIENT)
        {
            MAYClientEventHandler.init();
        }
    }

    private void commonSetup(FMLCommonSetupEvent event)
    {
        MAYMultiblocks.setup(event);
        event.enqueueWork(MAYInteractionManager::init);
    }

    private void registerMenuScreens(RegisterMenuScreensEvent ev)
    {
        new ClientProxy().registerMenuScreens(ev);
    }

    @SubscribeEvent
    private void addReloadListeners(AddReloadListenerEvent event)
    {
        event.addListener(new MAYResourceManagerReloadListener(event.getServerResources()));
    }
}
