package com.nasilk.createcrystallized.client.particle;

import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class DensiteParticle extends TerrainParticle {
    protected DensiteParticle(
        ClientLevel level,
        BlockState state,
        double x, double y, double z,
        double xSpeed, double ySpeed, double zSpeed
    ) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed, state);
        this.hasPhysics = true; // Run collision
        this.friction = 0.6f; // Scatter speed (lower -> faster), default 0.98f
        this.gravity = 0.15f; // Drop speed (higher -> faster), default 0.06f
        this.lifetime = (int) (30.0f / (this.random.nextFloat() * 0.9f + 0.1f)); // Particle lifetime in ticks, default (int) (4.0F / (this.random.nextFloat() * 0.9F + 0.1F));
        this.quadSize = 0.2f * (this.random.nextFloat() * 0.5f + 0.5f); // Particle size, default 0.1F * (this.random.nextFloat() * 0.5F + 0.5F) * 2.0F;
        this.xd = xSpeed * 0.2d; // x starting speed
        this.yd = ySpeed * 0.05d; // y starting speed
        this.zd = zSpeed * 0.2d; // z starting speed
    }
    
    @Override
    public void tick() {
        // Get starting positions
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;

        // Kill expired particles
        if (this.age++ >= this.lifetime) {
            this.remove();
            return;
        }

        // Apply downward acceleration and move
        this.yd -= this.gravity;
        this.move(this.xd, this.yd,this.zd);

        // onGround & falling logic
        if (this.onGround) {
            this.xd = 0.0d;
            this.zd = 0.0d;
        } else {
            this.xd *= this.friction;
            this.yd *= this.friction;
            this.zd *= this.friction;
        }

        // Fade out slowly
        if (this.age > this.lifetime * 0.8d) {
            this.alpha = (this.lifetime - this.age) / (this.lifetime * 0.2f);
        }
    }


    public static class Provider implements ParticleProvider<SimpleParticleType> {
        final BlockEntry<Block> blockEntry;
        public Provider(SpriteSet ignored, BlockEntry<Block> blockEntry) {
            this.blockEntry = blockEntry;
        }

        @Nullable
        @Override
        public Particle createParticle(
            SimpleParticleType simpleParticleType,
            ClientLevel clientLevel,
            double x, double y, double z,
            double xSpeed, double ySpeed, double zSpeed
        ) {
            return new DensiteParticle(
                clientLevel,
                blockEntry.getDefaultState(),
                x, y, z,
                xSpeed, ySpeed, zSpeed
            );
        }
    }
}
