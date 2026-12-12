package com.nasilk.createcrystallized.item.embeddable;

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
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public abstract class EmbeddableBlockEntity extends BlockEntity implements Clearable {
    private static final Vector3fc UP = new Vector3f(0, 1, 0);
    private static final Vector3fc FORWARD_AXIS = new Vector3f(0, 1, 0);
    private static final Vector3fc ROLL_AXIS = new Vector3f(1, 0, 0);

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
    private final Vector3f position = new Vector3f().zero();
    public void setPosition(Vector3f position) {
        this.position.set(position);
    }
    public Vector3f getPosition() {
        return new Vector3f(this.position);
    }

    /// Permanent rendering forward direction relative to world axes
    private final Vector3f direction = new Vector3f(FORWARD_AXIS);
    public void setDirection(Vector3f direction) {
        this.direction.set(direction);
    }
    public Vector3f getDirection() {
        return new Vector3f(this.direction);
    }

    /// Permanent rendering local-up reference
    private final Vector3f localUp = new Vector3f(UP);
    public void setLocalUp(Vector3f localUp) {
        this.localUp.set(localUp);
    }
    public Vector3f getLocalUp() {
        return new Vector3f(this.localUp);
    }

    /// Permanent rendering orientation
    private final Quaternionf orientation = new Quaternionf();
    public void updateOrientation() {
        // Get local-up axis (thanks sable), direction, and relative position copies
        Vector3f localUp = this.getLocalUp();
        Vector3f direction = this.getDirection();

        // Compute forward rotation from local-up (alignment quaternion)
        Quaternionf alignment = new Quaternionf().rotationTo(FORWARD_AXIS, direction);

        // Compute current roll (perpendicular to forward, should point up)
        Vector3f currentRoll = new Vector3f(ROLL_AXIS).rotate(alignment);
        if (Math.abs(localUp.dot(direction)) > 0.999f) localUp.set(currentRoll); // Handle parallel local-up and direction

        // Compute angle between current roll and local-up (desired roll)
        float rollOffset = (float) Math.atan2(                       // atan2(0, 1) = 0
            direction.dot(new Vector3f(currentRoll).cross(localUp)), // 0 if localUp = currentRoll
            currentRoll.dot(localUp)                                 // 1 if localUp = currentRoll
        );
        Quaternionf roll = new Quaternionf().rotationAxis(rollOffset, direction);

        // Combine roll quaternion and alignment quaternion (Q_align := Q_roll * Q_align; premul order)
        alignment.premul(roll);
        this.orientation.set(alignment);
    }
    public Quaternionf getOrientation() {
        return new Quaternionf(this.orientation);
    }


    public EmbeddableBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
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
        } else this.position.zero();
        if (tag.contains("DirectionX") && tag.contains("DirectionY") && tag.contains("DirectionZ")) {
            this.direction.set(tag.getFloat("DirectionX"), tag.getFloat("DirectionY"), tag.getFloat("DirectionZ"));
        } else this.direction.set(FORWARD_AXIS);
        if (tag.contains("LocalUpX") && tag.contains("LocalUpY") && tag.contains("LocalUpZ")) {
            this.localUp.set(tag.getFloat("LocalUpX"), tag.getFloat("LocalUpY"), tag.getFloat("LocalUpZ"));
        } else this.localUp.set(UP);
        this.updateOrientation();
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
        this.position.zero();
        this.direction.set(FORWARD_AXIS);
        this.localUp.set(UP);
        this.updateOrientation();
        this.setChanged();
    }
}
