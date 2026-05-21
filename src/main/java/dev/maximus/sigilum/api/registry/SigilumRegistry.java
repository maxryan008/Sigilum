package dev.maximus.sigilum.api.registry;

import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

public final class SigilumRegistry<T> {
    private final String name;
    private final Map<ResourceLocation, T> values = new LinkedHashMap<>();

    public SigilumRegistry(String name) {
        this.name = name;
    }

    public T register(ResourceLocation id, T value) {
        if (this.values.containsKey(id)) {
            throw new IllegalArgumentException("Duplicate Sigilum registry entry in " + this.name + ": " + id);
        }

        this.values.put(id, value);
        return value;
    }

    public Optional<T> get(ResourceLocation id) {
        return Optional.ofNullable(this.values.get(id));
    }

    public boolean contains(ResourceLocation id) {
        return this.values.containsKey(id);
    }

    public Collection<T> values() {
        return this.values.values();
    }

    public Collection<ResourceLocation> ids() {
        return this.values.keySet();
    }
}