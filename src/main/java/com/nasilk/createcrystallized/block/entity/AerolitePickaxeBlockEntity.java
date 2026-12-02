package com.nasilk.createcrystallized.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.Clearable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector3f;

public class AerolitePickaxeBlockEntity extends BlockEntity implements Clearable {
    /// Stored ItemStack to be returned on block removal
    private ItemStack stack = ItemStack.EMPTY;
    public void setStack(ItemStack stack) {
        this.stack = stack.copy();
    }
    public ItemStack getStack() {
        return this.stack;
    }
    public ItemStack popStack() {
        ItemStack result = this.stack.copy();
        this.stack = ItemStack.EMPTY;
        return result;
    }

    /// Rendering position relative to world block position
    private final Vector3f position = new Vector3f(0, 0, 0);
    public void setPosition(Vector3f position) {
        this.position.set(position);
    }
    public Vector3f getPosition() {
        return this.position;
    }

    /// Rendering forward direction relative to world axes
    private final Vector3f direction = new Vector3f(0, 1, 0);
    public void setDirection(Vector3f direction) {
        this.direction.set(direction);
    }
    public Vector3f getDirection() {
        return this.direction;
    }


    public AerolitePickaxeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }


    // DATA PERSISTENCE
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.stack.isEmpty()) tag.put("Stack", this.stack.save(registries));
        tag.putFloat("RelPositionX", this.position.x);
        tag.putFloat("RelPositionY", this.position.y);
        tag.putFloat("RelPositionZ", this.position.z);
        tag.putFloat("DirectionX", this.direction.x);
        tag.putFloat("DirectionY", this.direction.y);
        tag.putFloat("DirectionZ", this.direction.z);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.stack = tag.contains("Stack") ?
            ItemStack.parse(registries, tag.getCompound("Stack")).orElse(ItemStack.EMPTY) :
            ItemStack.EMPTY;
        if (tag.contains("RelPositionX") && tag.contains("RelPositionY") && tag.contains("RelPositionZ")) {
            this.position.set(tag.getFloat("RelPositionX"), tag.getFloat("RelPositionY"), tag.getFloat("RelPositionZ"));
        } else this.position.set(0, 0, 0);
        if (tag.contains("DirectionX") && tag.contains("DirectionY") && tag.contains("DirectionZ")) {
            this.direction.set(tag.getFloat("DirectionX"), tag.getFloat("DirectionY"), tag.getFloat("DirectionZ"));
        } else this.direction.set(0, 1, 0);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void clearContent() {
        this.stack = ItemStack.EMPTY;
        this.position.set(0, 0, 0);
        this.direction.set(0, 1, 0);
        this.setChanged();
    }
}
