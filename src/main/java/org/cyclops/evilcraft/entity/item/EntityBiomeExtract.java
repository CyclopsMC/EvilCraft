package org.cyclops.evilcraft.entity.item;

import com.google.common.collect.Sets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.SectionPos;
import net.minecraft.network.protocol.game.ClientboundLevelChunkWithLightPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.apache.commons.lang3.tuple.Triple;
import org.cyclops.cyclopscore.client.particle.ParticleBlurData;
import org.cyclops.cyclopscore.helper.IModHelpers;
import org.cyclops.evilcraft.EvilCraft;
import org.cyclops.evilcraft.RegistryEntries;
import org.cyclops.evilcraft.core.algorithm.OrganicSpread;
import org.cyclops.evilcraft.core.entity.item.EntityThrowable;
import org.cyclops.evilcraft.item.ItemBiomeExtract;
import org.cyclops.evilcraft.network.packet.ResetChunkColorsPacket;

import java.util.Set;

/**
 * Entity for the {@link ItemBiomeExtract}.
 * @author rubensworks
 *
 */
public class EntityBiomeExtract extends EntityThrowable {

    private static final EntityDataAccessor<ItemStack> ITEMSTACK_INDEX = SynchedEntityData.<ItemStack>defineId(EntityBiomeExtract.class, EntityDataSerializers.ITEM_STACK);

    public EntityBiomeExtract(EntityType<? extends EntityThrowable> type, Level world) {
        super(type, world);
    }

    public EntityBiomeExtract(Level world) {
        this(RegistryEntries.ENTITY_BIOME_EXTRACT.get(), world);
    }

    public EntityBiomeExtract(Level world, LivingEntity entity) {
        this(world, entity, new ItemStack(RegistryEntries.ITEM_BIOME_EXTRACT));
    }

    public EntityBiomeExtract(Level world, LivingEntity entity, ItemStack stack) {
        super(RegistryEntries.ENTITY_BIOME_EXTRACT.get(), world, entity);
        setItemStack(stack);
    }

    @Override
    protected void onHit(final HitResult movingobjectposition) {
        if (!level().isClientSide() && movingobjectposition.getType() == HitResult.Type.BLOCK) {
            ItemStack itemStack = getItem();

            final Holder<Biome> biome = ItemBiomeExtract.getBiome(itemStack);
            if (biome != null) {
                // Update biome in organic spread
                Set<ChunkPos> updatedChunks = Sets.newHashSet();
                OrganicSpread spread = new OrganicSpread(level(), 2, 5, new OrganicSpread.IOrganicSpreadable() {
                    @Override
                    public boolean isDone(Level world, BlockPos location) {
                        return world.getBiome(location).is(biome);
                    }

                    @Override
                    public void spreadTo(Level world, BlockPos location) {
                        setBiome((ServerLevel) world, location, biome);
                        updatedChunks.add(ChunkPos.containing(location));
                        int color = biome.value().getFoliageColor();
                        showChangedBiome((ServerLevel) world, new BlockPos(location.getX(), ((BlockHitResult) movingobjectposition).getBlockPos().getY(),
                                location.getZ()), color);
                    }
                });
                BlockPos pos = BlockPos.containing(movingobjectposition.getLocation());
                for (int i = 0; i < 50; i++) {
                    spread.spreadTick(pos);
                }

                // Send chunk biome data to all players, and reset their grass colors
                if (!level().isClientSide()) {
                    for (ChunkPos chunkPos : updatedChunks) {
                        updateChunkAfterBiomeChange(level(), chunkPos);
                    }
                }
            }

            // Play sound and show particles of splash potion of harming
            this.level().globalLevelEvent(2002, blockPosition(), 16428);

            remove(RemovalReason.DISCARDED);
        }
    }

    /**
     * Set the biome for the given coordinates.
     * Make sure to send updates to clients after calling this using {@link EntityBiomeExtract#updateChunkAfterBiomeChange(Level, ChunkPos)}.
     * @param world The world.
     * @param posIn The position.
     * @param biome The biome to change to.
     */
    public static void setBiome(ServerLevel world, BlockPos posIn, Holder<Biome> biome) {
        ChunkAccess chunk = world.getChunk(SectionPos.blockToSectionCoord(posIn.getX()), SectionPos.blockToSectionCoord(posIn.getZ()), ChunkStatus.BIOMES, false);
        if (chunk instanceof ImposterProtoChunk) {
            chunk = ((ImposterProtoChunk) chunk).getWrapped();
        }
        if(chunk != null) {
            // Biomes are stored per block, so update the 4x4x4 cell around the position to keep the old spread granularity
            int y = Math.clamp(posIn.getY(), chunk.getMinY(), chunk.getMaxY());
            PalettedContainer<Holder<Biome>> biomes = (PalettedContainer<Holder<Biome>>) chunk.sections[chunk.getSectionIndex(y)].getBiomes();
            int x0 = SectionPos.sectionRelative(posIn.getX()) & ~3;
            int y0 = SectionPos.sectionRelative(y) & ~3;
            int z0 = SectionPos.sectionRelative(posIn.getZ()) & ~3;
            for (int dx = 0; dx < 4; dx++) {
                for (int dy = 0; dy < 4; dy++) {
                    for (int dz = 0; dz < 4; dz++) {
                        biomes.set(x0 + dx, y0 + dy, z0 + dz, biome);
                    }
                }
            }

            chunk.markUnsaved();
        } else {
            EvilCraft.clog("Tried changing biome at non-existing chunk for position " + posIn, org.apache.logging.log4j.Level.WARN);
        }
    }

    /**
     * This should be called after {@link EntityBiomeExtract#setBiome(ServerLevel, BlockPos, Holder)}
     * to notify players of biome change.
     * @param world The world.
     * @param chunkPos The chunk position in which one or more biome positions were changed.
     */
    public static void updateChunkAfterBiomeChange(Level world, ChunkPos chunkPos) {
        LevelChunk chunkSafe = world.getChunkSource().getChunk(chunkPos.x(), chunkPos.z(), false);
        ((ServerChunkCache) world.getChunkSource()).chunkMap.getPlayers(chunkPos, false).forEach((player) -> {
            player.connection.send(new ClientboundLevelChunkWithLightPacket(chunkSafe, ((ServerChunkCache) world.getChunkSource()).chunkMap.getLightEngine(), null, null));
            try {
                EvilCraft._instance.getPacketHandler().sendToPlayer(new ResetChunkColorsPacket(chunkPos.x(), chunkPos.z()), player);
            } catch (UnsupportedOperationException e) {
                // Can occur for players without a channel for this packet, such as during game testing
                e.printStackTrace();
            }
        });
    }

    private void showChangedBiome(ServerLevel world, BlockPos pos, int color) {
        Triple<Float, Float, Float> c = IModHelpers.get().getBaseHelpers().intToRGB(color);
        RandomSource rand = world.getRandom();
        for (int j = 0; j < 2 + rand.nextInt(5); j++) {
            float x = pos.getX() + -0.5F + rand.nextFloat();
            float y = pos.getY() + -0.5F + rand.nextFloat();
            float z = pos.getZ() + -0.5F + rand.nextFloat();

            float scale = 0.2F - rand.nextFloat() * 0.2F;
            float red = c.getLeft() + rand.nextFloat() * 0.1F;
            float green = c.getMiddle() + rand.nextFloat() * 0.1F;
            float blue = c.getRight() + rand.nextFloat() * 0.1F;
            float ageMultiplier = 10 + rand.nextInt(15);

            double motionX = -0.1F + rand.nextFloat() * 0.2F;
            double motionY = 0.1F + rand.nextFloat() * 0.2F;
            double motionZ = -0.1F + rand.nextFloat() * 0.2F;

            world.sendParticles(
                    new ParticleBlurData(red, green, blue, scale, ageMultiplier),
                    x, y, z, 1, motionX, motionY, motionZ, 0.1);
        }
    }

    @Override
    protected double getDefaultGravity() {
        // The bigger, the faster the entity falls to the ground
        return 0.1D;
    }

    @Override
    public ItemStack getItem() {
        return entityData.get(ITEMSTACK_INDEX);
    }

    private void setItemStack(ItemStack stack) {
        entityData.set(ITEMSTACK_INDEX, stack);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ITEMSTACK_INDEX, new ItemStack(RegistryEntries.ITEM_BIOME_EXTRACT));
    }
}
