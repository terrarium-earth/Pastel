package earth.terrarium.pastel.blocks.redstone;

import earth.terrarium.pastel.capabilities.SidedCapabilityProvider;
import earth.terrarium.pastel.inventories.Pastel3x3ContainerScreenHandler;
import earth.terrarium.pastel.registries.PastelBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class BlockPlacerBlockEntity extends DispenserBlockEntity implements SidedCapabilityProvider {

    public BlockPlacerBlockEntity(BlockPos pos, BlockState state) {
        super(PastelBlockEntities.BLOCK_PLACER.get(), pos, state);
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("block.pastel.block_placer");
    }

    @Override
    protected AbstractContainerMenu createMenu(int syncId, Inventory playerInventory) {
        return Pastel3x3ContainerScreenHandler.createTier1(syncId, playerInventory, this);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        super.setItem(slot, stack);
        notifyInventoryChanged();
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack removed = super.removeItem(slot, amount);
        notifyInventoryChanged();
        return removed;
    }

    @Override
    public void clearContent() {
        super.clearContent();
        notifyInventoryChanged();
    }

    // Automation (hoppers, Pastel network nodes) inserts and extracts through the handler
    // returned below, which mutates the backing list directly and bypasses the Container
    // mutators above. Without this notification such changes neither mark the block entity
    // dirty nor tell a comparator reading this block that its analog output may have changed,
    // unlike items moved by a player through the GUI.
    void notifyInventoryChanged() {
        setChanged();
        if (level != null && !level.isClientSide) {
            level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override
    public IItemHandler exposeItemHandlers(Direction dir) {
        return new ItemStackHandler(getItems()) {
            @Override
            public void onContentsChanged(int slot) {
                super.onContentsChanged(slot);
                notifyInventoryChanged();
            }
        };
    }
}
