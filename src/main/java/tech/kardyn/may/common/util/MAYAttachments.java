/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.common.util;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import tech.kardyn.may.MAYCore;
import tech.kardyn.may.common.pollution.PollutionData;

import java.util.function.Supplier;

public class MAYAttachments
{
    public static final DeferredRegister<AttachmentType<?>> ATTACHMENT_TYPES = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, MAYCore.MOD_ID);

    public static final Supplier<AttachmentType<PollutionData>> POLLUTION = ATTACHMENT_TYPES.register(
        "pollution", () -> AttachmentType.builder(() -> new PollutionData(0.0f, 0.0f, 0.0f, 0.0f))
            .serialize(PollutionData.CODEC)
            .build()
    );

    public static void init(IEventBus modEventBus)
    {
        ATTACHMENT_TYPES.register(modEventBus);
    }
}
