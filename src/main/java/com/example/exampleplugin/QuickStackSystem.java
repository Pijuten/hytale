package com.example.exampleplugin;

import com.hypixel.hytale.builtin.crafting.state.BenchState;
import com.hypixel.hytale.builtin.mounts.MountedComponent;
import com.hypixel.hytale.component.*;
import com.hypixel.hytale.component.query.Query;
import com.hypixel.hytale.component.spatial.SpatialResource;
import com.hypixel.hytale.component.system.RefChangeSystem;
import com.hypixel.hytale.component.system.RefSystem;
import com.hypixel.hytale.logger.HytaleLogger;
import com.hypixel.hytale.math.shape.Box;
import com.hypixel.hytale.math.vector.Transform;
import com.hypixel.hytale.math.vector.Vector3d;
import com.hypixel.hytale.math.vector.Vector3f;
import com.hypixel.hytale.server.core.asset.type.blockhitbox.BlockBoundingBoxes;
import com.hypixel.hytale.server.core.entity.entities.Player;
import com.hypixel.hytale.server.core.inventory.ItemStack;
import com.hypixel.hytale.server.core.inventory.container.CombinedItemContainer;
import com.hypixel.hytale.server.core.inventory.container.ItemContainer;
import com.hypixel.hytale.server.core.universe.PlayerRef;
import com.hypixel.hytale.server.core.universe.Universe;
import com.hypixel.hytale.server.core.universe.world.World;
import com.hypixel.hytale.server.core.universe.world.meta.BlockState;
import com.hypixel.hytale.server.core.universe.world.meta.BlockStateModule;
import com.hypixel.hytale.server.core.universe.world.meta.state.ItemContainerState;
import com.hypixel.hytale.server.core.universe.world.storage.ChunkStore;
import com.hypixel.hytale.server.core.universe.world.storage.EntityStore;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectList;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;

import javax.annotation.Nonnull;
import java.util.ArrayList;
import java.util.List;

public class QuickStackSystem extends RefChangeSystem <EntityStore, QuickStackComponent> {
    private static final HytaleLogger LOGGER = HytaleLogger.forEnclosingClass();

    public static final Query<EntityStore> QUERY = Query.and(QuickStackComponent.getComponentType(), PlayerRef.getComponentType());
    @Override
    public @NonNull ComponentType<EntityStore, QuickStackComponent> componentType() {
        return QuickStackComponent.getComponentType();
    }
    public QuickStackSystem() {}

    @Override
    public void onComponentAdded(@NonNull Ref<EntityStore> ref, @NonNull QuickStackComponent component, @NonNull Store<EntityStore> store, @NonNull CommandBuffer<EntityStore> commandBuffer) {
        this.getNearestChest(ref, store, component);
        commandBuffer.removeComponent(ref, QuickStackComponent.getComponentType());
    }

    private void getNearestChest(@NonNull Ref<EntityStore> ref, @NonNull Store<EntityStore> store, @NonNull QuickStackComponent component) {

        Player playerComponent = store.getComponent(ref, Player.getComponentType());
        assert playerComponent != null;
        var inventory = playerComponent.getInventory();

        CombinedItemContainer backPackAndInventory = new CombinedItemContainer(inventory.getStorage(), inventory.getBackpack());
        if(backPackAndInventory.isEmpty())
            return;

        PlayerRef playerRef = store.getComponent(ref, PlayerRef.getComponentType());

        assert playerRef != null;
        var chests = getContainersAroundPlayer(playerRef, component);
        LOGGER.atInfo().log("Chest count: "+String.valueOf(chests.size()));
        if(chests.isEmpty())
            return;
        List<ItemStack> ItemsInInventory = new ArrayList<>();
        for (short i = 0; i < backPackAndInventory.getCapacity(); i++) {
            ItemStack itemStack = backPackAndInventory.getItemStack(i);
            assert itemStack != null;
            if(!itemStack.isEmpty()){
                ItemsInInventory.add(itemStack);
            }
        }
        for(ItemContainer chest: chests){
            chest.isEmpty();
            if(chest.getCapacity()==0 || chest.isEmpty())
                return;

        }
    }

    @Override
    public void onComponentSet(@NonNull Ref<EntityStore> var1, @Nullable QuickStackComponent var2, @NonNull QuickStackComponent var3, @NonNull Store<EntityStore> var4, @NonNull CommandBuffer<EntityStore> var5) {

    }

    @Override
    public void onComponentRemoved(@NonNull Ref<EntityStore> var1, @NonNull QuickStackComponent var2, @NonNull Store<EntityStore> var3, @NonNull CommandBuffer<EntityStore> var4) {

    }

    @Override
    public @Nullable Query<EntityStore> getQuery() {
        return QUERY;
    }

    protected static List<ItemContainer> getContainersAroundPlayer(@Nonnull PlayerRef ref, QuickStackComponent component) {
        List<ItemContainer> containers = new ObjectArrayList<>();
        assert ref.getWorldUuid() != null;
        World world = Universe.get().getWorld(ref.getWorldUuid());
        Store<ChunkStore> store = world.getChunkStore().getStore();
        float limit = component.getDistance();
        double horizontalRadius = world.getGameplayConfig().getCraftingConfig().getBenchMaterialHorizontalChestSearchRadius();
        double verticalRadius = world.getGameplayConfig().getCraftingConfig().getBenchMaterialVerticalChestSearchRadius();
        Vector3d pos = ref.getTransform().getPosition();
        SpatialResource<Ref<ChunkStore>, ChunkStore> blockStateSpatialStructure = store.getResource(BlockStateModule.get().getItemContainerSpatialResourceType());
        ObjectList<Ref<ChunkStore>> results = SpatialResource.getThreadLocalReferenceList();
        blockStateSpatialStructure.getSpatialStructure()
                .ordered3DAxis(pos, horizontalRadius , verticalRadius, horizontalRadius, results);
        if (!results.isEmpty()) {
            double minX = pos.x - horizontalRadius;
            double minY = pos.y - verticalRadius;
            double minZ = pos.z - horizontalRadius;
            double maxX = pos.x  + horizontalRadius;
            double maxY = pos.y  + verticalRadius;
            double maxZ = pos.z+ horizontalRadius;

            for (Ref<ChunkStore> items : results) {
                if (BlockState.getBlockState(items, items.getStore()) instanceof ItemContainerState chest) {
                    Vector3d chestPos = chest.getCenteredBlockPosition();
                    if (chestPos.x >= minX && chestPos.x <= maxX && chestPos.y >= minY && chestPos.y <= maxY && chestPos.z >= minZ && chestPos.z <= maxZ) {
                        containers.add(chest.getItemContainer());
                        if (containers.size() >= limit) {
                            break;
                        }
                    }
                }
            }
        }

        return containers;
    }
}
