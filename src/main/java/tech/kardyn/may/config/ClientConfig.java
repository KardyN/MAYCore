/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.config;

import net.dries007.tfc.config.BaseConfig;
import net.neoforged.fml.loading.FMLEnvironment;

import java.util.function.Supplier;

public class ClientConfig extends BaseConfig
{
    public final Supplier<Boolean> enableDebug;

    ClientConfig(ConfigBuilder builder)
    {
        builder.push("general");
        enableDebug = builder.comment("Enables debugging tooltips, displayed information, and logging.").define("enableDebug", !FMLEnvironment.production);
        builder.pop();
    }
}
