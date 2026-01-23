package com.example.exampleplugin;

import com.hypixel.hytale.component.Component;
import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import org.jspecify.annotations.Nullable;

public class QuickStackComponent implements Component<EntityStore> {
    private ComponentType<EntityStore, QuickStackComponent> quickStackComponentType;

    private float distance;

    public static ComponentType<EntityStore, QuickStackComponent> getComponentType() {
        return ExamplePlugin.getInstant().getQuickStackComponentType();
    }

    public QuickStackComponent(QuickStackComponent quickStackComponent) {
        this.distance = quickStackComponent.distance;
    }

    public QuickStackComponent(float distance) {
        this.distance = distance;
    }

    public QuickStackComponent() {
        this.distance = 100.0f;
    }

    public float getDistance() {
        return distance;
    }

    @Override
    public @Nullable Component<EntityStore> clone() {
        return new QuickStackComponent(this);
    }
}
