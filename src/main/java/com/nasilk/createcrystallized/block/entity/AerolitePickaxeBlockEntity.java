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
        this.stack = stack;
    }
    public ItemStack getStack() {
        return this.stack;
    }
    public ItemStack popStack() {
        ItemStack result = this.stack.copy(); // Return a copy since we're changing the stored one
        this.stack = ItemStack.EMPTY;
        return result;
    }

    /// Permanent rendering position relative to world block position
    private final Vector3f position = new Vector3f(0, 0, 0);
    public void setPosition(Vector3f position) {
        this.position.set(position);
    }
    public Vector3f getPosition() {
        return new Vector3f(this.position);
    }

    /// Permanent rendering forward direction relative to world axes
    private final Vector3f direction = new Vector3f(0, 1, 0);
    public void setDirection(Vector3f direction) {
        this.direction.set(direction);
    }
    public Vector3f getDirection() {
        return new Vector3f(this.direction);
    }

    /// Permanent rendering local-up reference
    private final Vector3f localUp = new Vector3f(0, 1, 0);
    public void setLocalUp(Vector3f localUp) {
        this.localUp.set(localUp);
    }
    public Vector3f getLocalUp() {
        return new Vector3f(this.localUp);
    }


    public AerolitePickaxeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }


    // DATA PERSISTENCE
    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!this.stack.isEmpty()) tag.put("Stack", this.stack.save(registries));
        tag.putFloat("PositionX", this.position.x);
        tag.putFloat("PositionY", this.position.y);
        tag.putFloat("PositionZ", this.position.z);
        tag.putFloat("DirectionX", this.direction.x);
        tag.putFloat("DirectionY", this.direction.y);
        tag.putFloat("DirectionZ", this.direction.z);
        tag.putFloat("LocalUpX", this.localUp.x);
        tag.putFloat("LocalUpY", this.localUp.y);
        tag.putFloat("LocalUpZ", this.localUp.z);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        this.stack = tag.contains("Stack") ?
            ItemStack.parse(registries, tag.getCompound("Stack")).orElse(ItemStack.EMPTY) :
            ItemStack.EMPTY;
        if (tag.contains("PositionX") && tag.contains("PositionY") && tag.contains("PositionZ")) {
            this.position.set(tag.getFloat("PositionX"), tag.getFloat("PositionY"), tag.getFloat("PositionZ"));
        } else this.position.set(0, 0, 0);
        if (tag.contains("DirectionX") && tag.contains("DirectionY") && tag.contains("DirectionZ")) {
            this.direction.set(tag.getFloat("DirectionX"), tag.getFloat("DirectionY"), tag.getFloat("DirectionZ"));
        } else this.direction.set(0, 1, 0);
        if (tag.contains("LocalUpX") && tag.contains("LocalUpY") && tag.contains("LocalUpZ")) {
            this.localUp.set(tag.getFloat("LocalUpX"), tag.getFloat("LocalUpY"), tag.getFloat("LocalUpZ"));
        } else this.localUp.set(0, 1, 0);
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
        this.localUp.set(0, 1, 0);
        this.setChanged();
    }
}
