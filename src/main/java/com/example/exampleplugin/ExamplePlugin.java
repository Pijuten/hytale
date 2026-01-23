package com.example.exampleplugin;


import com.hypixel.hytale.component.ComponentType;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.server.core.plugin.JavaPlugin;
import com.hypixel.hytale.server.core.plugin.JavaPluginInit;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;

public class ExamplePlugin extends JavaPlugin {
    private static ExamplePlugin instance;
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();
    private ComponentType<EntityStore, QuickStackComponent> quickStackComponentType;

    public ExamplePlugin(JavaPluginInit init) {
        super(init);
        LOGGER.atInfo().log("Hello from %s version %s", this.getName(), this.getManifest().getVersion().toString());
    }

    @Override
    protected void setup() {
        instance = this;
        this.getCommandRegistry().registerCommand(new ExampleCommand(this.getName(), this.getManifest().getVersion().toString()));
        this.quickStackComponentType = this.getEntityStoreRegistry().registerComponent(QuickStackComponent.class, QuickStackComponent::new);
        this.getEntityStoreRegistry().registerSystem(new QuickStackSystem());
    }

    public static ExamplePlugin getInstant() {
        return instance;
    }

    public ComponentType<EntityStore, QuickStackComponent> getQuickStackComponentType() {
        return this.quickStackComponentType;
    }
}
