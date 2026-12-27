package sectorvisual;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record Msg(String data) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<Msg> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("sectorvisual", "main"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Msg> CODEC =
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8, Msg::data, Msg::new);

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() { return TYPE; }
}
