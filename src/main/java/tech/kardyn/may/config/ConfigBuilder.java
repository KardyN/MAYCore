/*
 * MAYCore  Copyright (C) 2026 KardyN
 * The following code is licensed under GNU General Public License v3.0
 * Find full license text at project root or at https://www.gnu.org/licenses/gpl-3.0.txt
 */

package tech.kardyn.may.config;

import net.dries007.tfc.config.TFCConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * Copied from {@link net.dries007.tfc.config.ConfigBuilder}
 */
public class ConfigBuilder
{
    private final ModConfigSpec.Builder builder;
    private final ConfigBuilder.Factory factory;
    private final String translationKeyPrefix;
    private boolean emptyLineAdded;

    public ConfigBuilder(ModConfigSpec.Builder builder, ConfigBuilder.Factory factory, String translationKeyPrefix)
    {
        this.builder = builder;
        this.factory = factory;
        this.translationKeyPrefix = translationKeyPrefix;
        this.emptyLineAdded = false;
    }

    public ConfigBuilder push(String path) { builder.push(path); return this; }
    public ConfigBuilder swap(String path) { builder.pop().push(path); return this; }
    public ConfigBuilder pop() { builder.pop(); return this; }
    public ConfigBuilder pop(int n)
    {
        for (int i = 0; i < n; i++) pop();
        return this;
    }

    public ConfigBuilder comment(String... text)
    {
        if (!emptyLineAdded)
        {
            builder.comment("");
            emptyLineAdded = true;
        }
        for (String line : text)
        {
            builder.comment(" " + line);
        }
        return this;
    }

    public Supplier<Boolean> define(String path, boolean value)
    {
        return factory.create(begin(path).define(path, value));
    }

    public Supplier<Integer> define(String path, int value, int min, int max)
    {
        return factory.create(begin(path).defineInRange(path, value, min, max));
    }

    public Supplier<Integer> define(String path, int value)
    {
        return factory.create(begin(path).define(path, value));
    }

    public Supplier<Double> define(String path, double value, double min, double max)
    {
        return factory.create(begin(path).defineInRange(path, value, min, max));
    }

    public Supplier<String> define(String path, String value)
    {
        return factory.create(begin(path).define(path, value));
    }

    public <E extends Enum<E>> Supplier<E> define(String path, E value)
    {
        return factory.create(begin(path).defineEnum(path, value));
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public Supplier<List<String>> define(String path, List<String> value, Predicate<String> predicate)
    {
        return (Supplier) factory.create(begin(path).defineListAllowEmpty(path, new ArrayList<>(value), String::new, o -> o instanceof String s && predicate.test(s)));
    }

    /**
     * Changed hardcoded tfc namespace to may
     */
    private ModConfigSpec.Builder begin(String path)
    {
        builder.translation("may.config." + translationKeyPrefix + "." + path);
        emptyLineAdded = false;
        return builder;
    }

    public interface Factory
    {
        <T, V extends ModConfigSpec.ConfigValue<T>> Supplier<T> create(V value);
    }

    public record CommonValue<T>(ModConfigSpec.ConfigValue<T> value) implements Supplier<T>
    {
        @Override
        public T get()
        {
            return TFCConfig.COMMON.spec().isLoaded() ? value.get() : value.getDefault();
        }
    }

    public record ClientValue<T>(ModConfigSpec.ConfigValue<T> value) implements Supplier<T>
    {
        @Override
        public T get()
        {
            return TFCConfig.CLIENT.spec().isLoaded() ? value.get() : value.getDefault();
        }
    }

    public record ServerValue<T>(ModConfigSpec.ConfigValue<T> value) implements Supplier<T>
    {
        @Override
        public T get()
        {
            return TFCConfig.SERVER.spec().isLoaded() ? value.get() : value.getDefault();
        }
    }
}
