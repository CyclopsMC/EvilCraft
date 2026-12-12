package org.cyclops.evilcraft.network.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.cyclops.cyclopscore.network.CodecField;
import org.cyclops.cyclopscore.network.PacketCodec;
import org.cyclops.evilcraft.Reference;
import org.cyclops.evilcraft.RegistryEntries;
import org.cyclops.evilcraft.core.helper.ParticleHelpers;

/**
 * Packet for playing a sound at a location.
 * @author rubensworks
 *
 */
public class SanguinaryPedestalBlockReplacePacket extends PacketCodec<SanguinaryPedestalBlockReplacePacket> {

    public static final Type<SanguinaryPedestalBlockReplacePacket> ID = new Type<>(Identifier.fromNamespaceAndPath(Reference.MOD_ID, "sanguinary_pedestal_block_replace"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SanguinaryPedestalBlockReplacePacket> CODEC = getCodec(SanguinaryPedestalBlockReplacePacket::new);

    public static final int RANGE = 15;

    @CodecField
    private double x = 0;
    @CodecField
    private double y = 0;
    @CodecField
    private double z = 0;

    /**
     * Empty packet.
     */
    public SanguinaryPedestalBlockReplacePacket() {
        super(ID);
    }

    @Override
    public boolean isAsync() {
        return false;
    }

    public SanguinaryPedestalBlockReplacePacket(double x, double y, double z) {
        super(ID);
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public void actionClient(Level world, Player player) {
        RegistryEntries.BLOCK_BLOOD_STAIN.get().defaultBlockState().getSounds(world, BlockPos.containing(x, y, z), player).breakSound()
                .ifPresent(sound -> world.playLocalSound(x, y, z, sound.value(), SoundSource.BLOCKS, 0.1F + world.getRandom().nextFloat() * 0.5F,
                        0.9F + world.getRandom().nextFloat() * 0.1F, false));
        ParticleHelpers.spawnBloodSplashParticles(world, new BlockPos((int) x, (int) y + 1, (int) z), 3 + world.getRandom().nextInt(2), 1 + world.getRandom().nextInt(2));
    }

    @Override
    public void actionServer(Level world, ServerPlayer player) {

    }

}
