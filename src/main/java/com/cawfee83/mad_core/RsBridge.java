package com.cawfee83.mad_core;

import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.api.network.energy.EnergyNetworkComponent;
import com.refinedmods.refinedstorage.api.network.impl.node.SimpleNetworkNode;
import com.refinedmods.refinedstorage.api.network.node.GraphNetworkComponent;
import com.refinedmods.refinedstorage.api.network.node.NetworkNodeActor;
import com.refinedmods.refinedstorage.api.network.storage.StorageNetworkComponent;
import com.refinedmods.refinedstorage.common.Platform;
import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.security.PlatformSecurityNetworkComponent;
import com.refinedmods.refinedstorage.common.api.support.network.InWorldNetworkNodeContainer;
import com.refinedmods.refinedstorage.common.api.support.network.NetworkNodeContainerProvider;
import com.refinedmods.refinedstorage.neoforge.api.RefinedStorageNeoForgeApi;
import java.util.List;
import java.util.function.Function;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

/** The optional RS2 adapter. Machine settings and inventories are owned by the MAD block entities. */
final class RsBridge implements RsAccess {
    private static final ResourceLocation OPEN_PERMISSION = ResourceLocation.fromNamespaceAndPath("refinedstorage", "open");
    private static final ResourceLocation SPEED_UPGRADE = ResourceLocation.fromNamespaceAndPath("refinedstorage", "speed_upgrade");

    private final BlockEntity blockEntity;
    private final SimpleNetworkNode node = new SimpleNetworkNode(0);
    private final NetworkNodeActor actor = new NetworkNodeActor(node);
    private final NetworkNodeContainerProvider provider;
    private boolean attached;
    private boolean detached;
    private Network paidNetwork;
    private long paidAt = Long.MIN_VALUE;

    private RsBridge(BlockEntity blockEntity) {
        this.blockEntity = blockEntity;
        var api = RefinedStorageApi.INSTANCE;
        provider = api.createNetworkNodeContainerProvider();
        provider.addContainer(api.createNetworkNodeContainer(blockEntity, node).keyProvider(() -> blockEntity).build());
    }

    static RsAccess create(BlockEntity blockEntity) {
        return new RsBridge(blockEntity);
    }

    static void registerCapabilities(RegisterCapabilitiesEvent event) {
        register(event, MadCore.ENCASED_CABLE_BE.get(), EncasedCableEntity::rs);
    }

    private static <T extends BlockEntity> void register(RegisterCapabilitiesEvent event, BlockEntityType<T> type,
                                                          Function<T, RsAccess> access) {
        event.registerBlockEntity(RefinedStorageNeoForgeApi.INSTANCE.getNetworkNodeContainerProviderCapability(),
            type, (entity, side) -> {
                if (entity.isRemoved() || !(access.apply(entity) instanceof RsBridge bridge)) {
                    return null;
                }
                return bridge.detached ? null : bridge.provider;
            });
    }

    static boolean isSpeedUpgrade(ItemStack stack) {
        return !stack.isEmpty() && SPEED_UPGRADE.equals(BuiltInRegistries.ITEM.getKey(stack.getItem()));
    }

    @Override
    public void attach() {
        Level level = blockEntity.getLevel();
        if (attached || level == null) {
            return;
        }
        attached = true;
        detached = false;
        level.invalidateCapabilities(blockEntity.getBlockPos());
        provider.initialize(level, null);
    }

    @Override
    public void detach() {
        if (detached) {
            return;
        }
        detached = true;
        attached = false;
        paidNetwork = null;
        Level level = blockEntity.getLevel();
        if (level != null) {
            // Hide the node before RS searches for the components left after removal.
            level.invalidateCapabilities(blockEntity.getBlockPos());
            provider.remove(level);
        }
    }

    @Override
    public void invalidate() {
        detach();
    }

    @Override
    public void tick() {
        Network network = node.getNetwork();
        if (!attached || network == null || !(blockEntity.getLevel() instanceof ServerLevel level)) {
            return;
        }
        long time = level.getGameTime();
        if (paidAt == time && paidNetwork == network) {
            return;
        }
        long cost = energyUsage();
        node.setEnergyUsage(cost);
        var energy = network.getComponent(EnergyNetworkComponent.class);
        if (RefinedStorageApi.INSTANCE.isEnergyRequired() && energy.getStored() < Math.max(1L, cost)) {
            return;
        }
        if (cost > 0) {
            energy.extract(cost);
        }
        paidAt = time;
        paidNetwork = network;
    }

    private long energyUsage() {
        return switch (blockEntity) {
            case EncasedCableEntity ignored -> Platform.INSTANCE.getConfig().getCable().getEnergyUsage();
            default -> 1;
        };
    }

    @Override
    public boolean powered() {
        Network network = node.getNetwork();
        if (!attached || network == null || !(blockEntity.getLevel() instanceof ServerLevel level)) {
            return false;
        }
        return paidNetwork == network && paidAt == level.getGameTime()
            || !RefinedStorageApi.INSTANCE.isEnergyRequired()
            || network.getComponent(EnergyNetworkComponent.class).getStored() >= Math.max(1L, energyUsage());
    }

    static boolean cableConnects(BlockState state, LevelAccessor world, BlockPos origin, Direction side) {
        BlockPos neighbor = origin.relative(side);
        if (!(world instanceof Level level) || !level.hasChunkAt(neighbor)) {
            return false;
        }
        var provider = level.getCapability(RefinedStorageNeoForgeApi.INSTANCE.getNetworkNodeContainerProviderCapability(),
            neighbor, side.getOpposite());
        return provider != null && provider.getContainers().stream()
            .anyMatch(container -> container.canAcceptIncomingConnection(side.getOpposite(), state));
    }

    @Override public List<BlockEntity> peers() { return List.of(); }

    @Override
    public boolean allowed(Player player) {
        Network network = node.getNetwork();
        if (network == null || !(player instanceof ServerPlayer serverPlayer)) {
            return true;
        }
        var permission = RefinedStorageApi.INSTANCE.getPermissionRegistry().get(OPEN_PERMISSION).orElseThrow();
        return network.getComponent(PlatformSecurityNetworkComponent.class).isAllowed(permission, serverPlayer);
    }

    @Override
    public InteractionResult modify(Player player, Runnable action) {
        if (blockEntity.getLevel() != null && blockEntity.getLevel().isClientSide()) {
            return InteractionResult.SUCCESS;
        }
        if (!allowed(player)) {
            if (player instanceof ServerPlayer serverPlayer) {
                RefinedStorageApi.INSTANCE.sendNoPermissionToOpenMessage(serverPlayer,
                    Component.translatable(blockEntity.getBlockState().getBlock().getDescriptionId()));
            }
            return InteractionResult.SUCCESS;
        }
        action.run();
        return InteractionResult.SUCCESS;
    }

    private StorageNetworkComponent storage() {
        Network network = node.getNetwork();
        return network == null || !powered() ? null : network.getComponent(StorageNetworkComponent.class);
    }

    @Override
    public ItemStack extract(ItemStack stack, int count, boolean simulate) {
        var storage = storage();
        if (storage == null || stack.isEmpty() || count <= 0) {
            return ItemStack.EMPTY;
        }
        var resource = RefinedStorageApi.INSTANCE.getItemResourceFactory().create(stack);
        if (resource.isEmpty()) {
            return ItemStack.EMPTY;
        }
        long extracted = storage.extract(resource.get().resource(), count,
            simulate ? Action.SIMULATE : Action.EXECUTE, actor);
        return stack.copyWithCount((int) extracted);
    }

    @Override
    public int count(ItemStack stack) {
        var storage = storage();
        if (storage == null || stack.isEmpty()) {
            return 0;
        }
        return RefinedStorageApi.INSTANCE.getItemResourceFactory().create(stack)
            .map(resource -> (int) Math.min(Integer.MAX_VALUE, storage.get(resource.resource())))
            .orElse(0);
    }

    @Override
    public ItemStack simulateInsert(ItemStack stack) {
        return insert(stack, Action.SIMULATE);
    }

    @Override
    public ItemStack insert(ItemStack stack) {
        return insert(stack, Action.EXECUTE);
    }

    private ItemStack insert(ItemStack stack, Action action) {
        var storage = storage();
        if (storage == null || stack.isEmpty()) {
            return stack;
        }
        var resource = RefinedStorageApi.INSTANCE.getItemResourceFactory().create(stack);
        if (resource.isEmpty()) {
            return stack;
        }
        long inserted = storage.insert(resource.get().resource(), stack.getCount(), action, actor);
        return stack.copyWithCount(stack.getCount() - (int) inserted);
    }
}
