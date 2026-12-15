package com.almarel.orion.visualization.packet;

import com.github.retrooper.packetevents.event.PacketSendEvent;
import com.github.retrooper.packetevents.netty.buffer.ByteBufHelper;
import com.github.retrooper.packetevents.protocol.packettype.PacketType;
import com.github.retrooper.packetevents.wrapper.PacketWrapper;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerChunkData;
import com.github.retrooper.packetevents.wrapper.play.server.WrapperPlayServerUnloadChunk;

/** Reads only the eight-byte chunk header, never chunk sections/light/NBT or a rewritten payload. 1.20.5+. */
final class PacketChunkCoordinates {
    record Chunk(int x, int z) { }
    private PacketChunkCoordinates() { }

    static Chunk read(PacketSendEvent event) {
        // Honour an earlier plugin's decoded/modified coordinates without decoding the chunk ourselves.
        if (event.getLastUsedWrapper() instanceof WrapperPlayServerChunkData data) {
            return new Chunk(data.getColumn().getX(), data.getColumn().getZ());
        }
        if (event.getLastUsedWrapper() instanceof WrapperPlayServerUnloadChunk unload) {
            return new Chunk(unload.getChunkX(), unload.getChunkZ());
        }
        Object buffer = event.getByteBuf();
        int index = ByteBufHelper.readerIndex(buffer);
        try {
            // PE resets the reader to the packet body before each listener; packet ID is already consumed.
            if (event.getPacketType() == PacketType.Play.Server.CHUNK_DATA) {
                return new Chunk(ByteBufHelper.readInt(buffer), ByteBufHelper.readInt(buffer));
            }
            long key = ByteBufHelper.readLong(buffer); // UNLOAD_CHUNK: packed x/z since 1.20.2.
            return new Chunk(PacketWrapper.getChunkX(key), PacketWrapper.getChunkZ(key));
        } finally {
            ByteBufHelper.readerIndex(buffer, index);
        }
    }
}
