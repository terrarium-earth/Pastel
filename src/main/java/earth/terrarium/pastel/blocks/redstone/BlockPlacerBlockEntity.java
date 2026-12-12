package earth.terrarium.pastel.blocks.redstone;

import earth.terrarium.pastel.capabilities.SidedCapabilityProvider;
import earth.terrarium.pastel.capabilities.item.FriendlyStackHandler;
import earth.terrarium.pastel.inventories.Pastel3x3ContainerScreenHandler;
import earth.terrarium.pastel.registries.PastelBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.IItemHandler;

public class BlockPlacerBlockEntity extends DispenserBlockEntity implements SidedCapabilityProvider {
    public FriendlyStackHandler inventory = new FriendlyStackHandler(getItems());

    public BlockPlacerBlockEntity(BlockPos pos, BlockState state) {
        super(PastelBlockEntities.BLOCK_PLACER.get(), pos, state);
        inventory.addListener(i -> {
            setChanged();
        });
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
    public IItemHandler exposeItemHandlers(Direction dir) {
        return inventory;
    }
}
