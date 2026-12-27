package earth.terrarium.pastel.attachments.data.azure_dike;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import earth.terrarium.pastel.attachments.data.AttachmentUtil;
import earth.terrarium.pastel.entity.entity.DarkStakeEntity;
import earth.terrarium.pastel.progression.PastelCriteria;
import earth.terrarium.pastel.registries.PastelEntityAttributes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.attachment.IAttachmentCopyHandler;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Optional;

// TODO: The azure dike impl is dogshit. Rewrite ASAP.
public class AzureDikeData implements DikeShieldData {

    public static final Codec<AzureDikeData> CODEC = RecordCodecBuilder
        .create(
            i -> i
                .group(
                    Codec.FLOAT
                        .fieldOf(
                            "currentProt"
                        )
                        .forGetter(AzureDikeData::getCurrentProtection),
                    Codec.INT
                        .fieldOf(
                            "rechargeDelay"
                        )
                        .forGetter(AzureDikeData::getCurrentRechargeDelay)
                )
                .apply(i, AzureDikeData::new)
        );

    public static final AttachmentType<AzureDikeData> ATTACHMENT = AttachmentType
        .builder(AzureDikeData::new)
        .serialize(CODEC)
        .build();

    private float currentProt = 0;

    private int rechargeDelay = 0;

    public AzureDikeData() {
    }

    public AzureDikeData(
        float currentProt,
        int rechargeDelay
    ) {
        this.currentProt = currentProt;
        this.rechargeDelay = rechargeDelay;
    }

    @Override
    public float getCurrentProtection() {
        return this.currentProt;
    }

    @Override
    public float getMaxProtection(LivingEntity provider) {
        if (!provider.getAttributes().hasAttribute(PastelEntityAttributes.AZURE_DIKE_MAX))
            return (float) PastelEntityAttributes.DEFAULT_AZURE_DIKE_MAX;
        return (float) provider.getAttributeValue(PastelEntityAttributes.AZURE_DIKE_MAX);
    }

    @Override
    public int getTicksPerPointOfRecharge(LivingEntity provider) {
        if (!provider.getAttributes().hasAttribute(PastelEntityAttributes.AZURE_DIKE_MAX))
            return (int) (1 / PastelEntityAttributes.DEFAULT_AZURE_DIKE_RECHARGE);
        var rate = provider.getAttributeValue(PastelEntityAttributes.AZURE_DIKE_RECHARGE);
        return (int) Math.max(1, 1 / rate);
    }

    @Override
    public int getCurrentRechargeDelay() {
        return this.rechargeDelay;
    }

    @Override
    public int getRechargeDelayTicksAfterGettingHit(LivingEntity provider) {
        if (!provider.getAttributes().hasAttribute(PastelEntityAttributes.AZURE_DIKE_MAX))
            return (int) (1 / PastelEntityAttributes.DEFAULT_AZURE_DIKE_RECOVERY);
        var rate = provider.getAttributeValue(PastelEntityAttributes.AZURE_DIKE_RECOVERY);
        return (int) Math.max(1, 1 / rate);
    }

    @Override
    public float absorbDamage(LivingEntity provider, float incomingDamage, boolean effective) {
        if (incomingDamage == 0)
            return 0;
        int dikePenetration = effective ? 2 : 1;
        this.rechargeDelay = effective ? 200 : this.getRechargeDelayTicksAfterGettingHit(provider);
        if (this.currentProt > 0) {
            float absorbedDamage = Math.min(currentProt / dikePenetration, incomingDamage);
            this.currentProt -= absorbedDamage * dikePenetration;

            return incomingDamage - absorbedDamage;
        } else {
            return incomingDamage;
        }
    }

    public void serverTick(LivingEntity provider) {
        float maxProt = this.getMaxProtection(provider);
        if (this.rechargeDelay > 0) {
            this.rechargeDelay--;
        } else if (this.currentProt > maxProt) {
            // when removing equipment
            this.currentProt = maxProt;
            sync(provider);
        } else if (this.currentProt < maxProt) {
            // dark stakes slow dike regen nearby
            int rechargeTicks = this.getTicksPerPointOfRecharge(provider);
            if (provider
                .level()
                .getRandom()
                .nextBoolean() && !provider
                    .level()
                    .getEntitiesOfClass(
                        DarkStakeEntity.class,
                        provider
                            .getBoundingBox()
                            .inflate(DarkStakeEntity.EFFECT_RADIUS)
                    )
                    .isEmpty()) {
                this.rechargeDelay = rechargeTicks;
                sync(provider);
            } else {
                currentProt = Math.min(maxProt, currentProt + 1);
                this.rechargeDelay = rechargeTicks;

                sync(provider);
                if (provider instanceof ServerPlayer serverPlayerEntity) {
                    PastelCriteria.AZURE_DIKE_CHARGE
                        .trigger(
                            serverPlayerEntity,
                            this.currentProt,
                            rechargeTicks,
                            1
                        );
                }
            }
        }
    }

    public void sync(LivingEntity provider) {
        AttachmentUtil.syncToTracking(new Payload(provider.getId(), this), provider.level(), provider.blockPosition());
    }

    public record Payload(
        int entityId,
        float currentProt,
        int rechargeDelay
    ) implements CustomPacketPayload {

        public Payload(int entityId, AzureDikeData attachment) {
            this(
                entityId,
                attachment.currentProt,
                attachment.rechargeDelay
            );
        }

        public static final StreamCodec<FriendlyByteBuf, Payload> CODEC = StreamCodec
            .composite(
                ByteBufCodecs.INT,
                Payload::entityId,
                ByteBufCodecs.FLOAT,
                Payload::currentProt,
                ByteBufCodecs.INT,
                Payload::rechargeDelay,
                Payload::new
            );

        public static final CustomPacketPayload.Type<Payload> TYPE = AttachmentUtil.create("dike");

        public static void execute(Payload payload, IPayloadContext context) {
            var level = context
                .player()
                .level();
            Optional
                .ofNullable(level.getEntity(payload.entityId))
                .ifPresent(
                    e -> e
                        .setData(
                            ATTACHMENT,
                            new AzureDikeData(
                                payload.currentProt,
                                payload.rechargeDelay
                            )
                        )
                );
        }

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
