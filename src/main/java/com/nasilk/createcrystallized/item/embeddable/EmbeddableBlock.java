package com.nasilk.createcrystallized.item.embeddable;

import com.simibubi.create.foundation.block.IBE;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.DirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Vector3d;
import org.joml.Vector3f;
import java.util.function.BiConsumer;

public abstract class EmbeddableBlock<BE extends EmbeddableBlockEntity, IE extends EmbeddableItemEntity<?>> extends DirectionalBlock implements IBE<BE> {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    private static final int THICKNESS = 1;
    private static final VoxelShape NORTH_SHAPE = Block.box(1, 1, 16 - THICKNESS, 15, 15, 16);
    private static final VoxelShape SOUTH_SHAPE = Block.box(1, 1, 0, 15, 15, THICKNESS);
    private static final VoxelShape EAST_SHAPE = Block.box(0, 1, 1, THICKNESS, 15, 15);
    private static final VoxelShape WEST_SHAPE = Block.box(16 - THICKNESS, 1, 1, 16, 15, 15);
    private static final VoxelShape UP_SHAPE = Block.box(1, 0, 1, 15, THICKNESS, 15);
    private static final VoxelShape DOWN_SHAPE = Block.box(1, 16 - THICKNESS, 1, 15, 16, 15);

    public EmbeddableBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getNearestLookingDirection().getOpposite();
        return this.defaultBlockState().setValue(FACING, facing);
    }


    /// SHAPE
    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShapeForDirection(state.getValue(FACING));
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShapeForDirection(state.getValue(FACING));
    }

    private static VoxelShape getShapeForDirection(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH_SHAPE;
            case SOUTH -> SOUTH_SHAPE;
            case EAST -> EAST_SHAPE;
            case WEST -> WEST_SHAPE;
            case UP -> UP_SHAPE;
            case DOWN -> DOWN_SHAPE;
        };
    }


    /// REMOVAL
    // Break pickaxe block if supporting block is removed (level.destroyBlock calls onRemove)
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block neighborBlock, BlockPos neighborPos, boolean movedByPiston) {
        super.neighborChanged(state, level, pos, neighborBlock, neighborPos, movedByPiston);
        if (level.isClientSide) return;
        Direction facing = state.getValue(FACING);
        BlockPos supportPos = pos.relative(facing.getOpposite());
        if (neighborPos.equals(supportPos) && !canSurvive(state, level, pos)) level.destroyBlock(pos, false);
    }

    // Spawn pickaxe projectile on accidental removals (runs AFTER playerWillDestroy and useWithoutItem)
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            if (level instanceof ServerLevel serverLevel) release(serverLevel, pos);
            addParticles(level, pos);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    // Drop the stack if a player directly destroys the pickaxe block
    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof EmbeddableBlockEntity be) {
            ItemStack stack = be.popStack();
            be.setChanged();
            if (!stack.isEmpty()) Block.popResource(level, pos, stack);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    // Add the stack to player inventory on right click
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide) return InteractionResult.SUCCESS;
        if (level.getBlockEntity(pos) instanceof EmbeddableBlockEntity be) {
            ItemStack stack = be.popStack();
            be.setChanged();
            if (!stack.isEmpty() && !player.addItem(stack)) Block.popResource(level, pos, stack);
            level.destroyBlock(pos, false);
        }
        return InteractionResult.CONSUME;
    }

    // Handle explosions
    @Override
    protected void onExplosionHit(BlockState state, Level level, BlockPos pos, Explosion explosion, BiConsumer<ItemStack, BlockPos> dropConsumer) {
        // Validate entity and held stack
        if (level.getBlockEntity(pos) instanceof EmbeddableBlockEntity be) {
            ItemStack stack = be.popStack();
            be.setChanged();
            if (!stack.isEmpty()) dropConsumer.accept(stack, pos);
        }
        super.onExplosionHit(state, level, pos, explosion, dropConsumer);
    }


    /// ENTITIES
    @Override
    public abstract Class<BE> getBlockEntityClass();

    @Override
    public abstract BlockEntityType<? extends BE> getBlockEntityType();

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return null;
    }


    /// HELPERS
    // Determine if a change should break the pickaxe block
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        BlockPos supportPos = pos.relative(facing.getOpposite());
        return level.getBlockState(supportPos).isFaceSturdy(level, supportPos, facing);
    }

    // Release the stack as a projectile
    private void release(ServerLevel level, BlockPos pos) {
        // Validate entity and held stack
        if (!(level.getBlockEntity(pos) instanceof EmbeddableBlockEntity be)) return;
        ItemStack stack = be.popStack();
        be.setChanged();
        if (stack.isEmpty()) return;

        // Get global spawn position
        Vector3f relPosition = be.getPosition();
        Vec3 position = Vec3.atLowerCornerWithOffset(pos, relPosition.x, relPosition.y, relPosition.z);
        SubLevel subLevel = Sable.HELPER.getContaining(level, pos);
        if (subLevel != null) position = subLevel.logicalPose().transformPosition(position);

        // Create entity
        IE itemEntity = this.getItemEntity(level, position.x, position.y, position.z, stack);
        Vector3d direction = new Vector3d(
            level.random.nextGaussian(),
            level.random.nextGaussian(),
            level.random.nextGaussian()
        ).normalize();
        itemEntity.shoot(direction.x, direction.y, direction.z, 0.5f, 0.0f);
        itemEntity.pickup = AbstractArrow.Pickup.DISALLOWED;

        // Play effects on success, drop stack on fail
        if (level.addFreshEntity(itemEntity)) {
            level.sendParticles(
                this.getReleaseParticle(),
                pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d, 8,
                0.5d, 0.5d, 0.5d, 0.5d
            );
            level.playSound(
                null,
                pos.getX() + 0.5d, pos.getY() + 0.5d, pos.getZ() + 0.5d,
                this.getReleaseSound(), SoundSource.PLAYERS,
                0.6f, 1.0f
            );
        } else Block.popResource(level, pos, stack);
    }

    abstract protected <T extends ParticleOptions> T getReleaseParticle();
    abstract protected SoundEvent getReleaseSound();

    abstract protected IE getItemEntity(Level level, double x, double y, double z, ItemStack stack);


    /// PARTICLES
    protected void addParticles(Level level, BlockPos pos) {
        if (level instanceof ServerLevel serverLevel) serverLevel.sendParticles(
            this.getDust(),
            pos.getX() + 0.5d,
            pos.getY() + 0.5d,
            pos.getZ() + 0.5d,
            8,0.5d,0.5d,0.5d,0.5d
        );
    }

    protected DustParticleOptions getDust() { // OVERRIDE ME
        return new DustParticleOptions(new Vector3f(0.55f, 0.65f, 0.85f),1.2f);
    }
}
