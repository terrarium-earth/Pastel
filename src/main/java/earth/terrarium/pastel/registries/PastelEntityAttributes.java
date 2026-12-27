package earth.terrarium.pastel.registries;

import earth.terrarium.pastel.PastelCommon;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public class PastelEntityAttributes {

    public static final ResourceLocation CRIT_MODIFIER_ID = PastelCommon.locate("crit_modifier");

    public static final ResourceLocation REACH_MODIFIER_ID = PastelCommon.locate("reach_modifier");

    private static final DeferredRegister<Attribute> REGISTER = DeferredRegister
        .create(
            Registries.ATTRIBUTE,
            PastelCommon.MOD_ID
        );

    /**
     * How vulnerable the entity is to sleep effects. The sleep effects use this value as a multiplier
     * <1 means it is more resistant than the default, getting weaker effects
     * >1 means it is more vulnerable
     */
    public static final Holder<Attribute> MENTAL_PRESENCE = REGISTER
        .register(
            "mental_presence",
            () -> new RangedAttribute(
                "attribute.name.pastel.mental_presence",
                1.0,
                0,
                1024
            )
        );

    public static final double DEFAULT_AZURE_DIKE_MAX = 0.0;

    public static final Holder<Attribute> AZURE_DIKE_MAX = REGISTER
        .register(
            "azure_dike_max",
            () -> new RangedAttribute(
                "attribute.name.pastel.azure_dike_max",
                DEFAULT_AZURE_DIKE_MAX,
                0,
                1024
            ) {
                @Override
                public MutableComponent toComponent(AttributeModifier modif, TooltipFlag flag) {
                    if (modif.operation() != AttributeModifier.Operation.ADD_VALUE) return DISCARDED_COMPONENT;
                    return Component.translatable("item.pastel.azure_dike_provider.tooltip", (int) modif.amount());
                }
            }.setSyncable(true)
        );

    public static final double DEFAULT_AZURE_DIKE_RECHARGE = 0.025;

    public static final Holder<Attribute> AZURE_DIKE_RECHARGE = REGISTER
        .register(
            "azure_dike_recharge",
            () -> new RangedAttribute(
                "attribute.name.pastel.azure_dike_recharge",
                DEFAULT_AZURE_DIKE_RECHARGE,
                0,
                1024
            ) {
                @Override
                public MutableComponent toComponent(AttributeModifier modif, TooltipFlag flag) {
                    return DISCARDED_COMPONENT;
                }
            }
        );

    public static final double DEFAULT_AZURE_DIKE_RECOVERY = 0.005;

    public static final Holder<Attribute> AZURE_DIKE_RECOVERY = REGISTER
        .register(
            "azure_dike_recovery",
            () -> new RangedAttribute(
                "attribute.name.pastel.azure_dike_recovery",
                DEFAULT_AZURE_DIKE_RECOVERY,
                0,
                1024
            ) {
                @Override
                public MutableComponent toComponent(AttributeModifier modif, TooltipFlag flag) {
                    return DISCARDED_COMPONENT;
                }
            }
        );

    public static void register(IEventBus bus) {
        REGISTER.register(bus);
        bus.addListener(PastelEntityAttributes::modifyAttributes);
    }

    private static void modifyAttributes(EntityAttributeModificationEvent event) {
        event.getTypes().forEach(entityType -> {
            if (!event.has(entityType, PastelEntityAttributes.MENTAL_PRESENCE)) {
                event.add(entityType, PastelEntityAttributes.MENTAL_PRESENCE);
            }
            if (!event.has(entityType, PastelEntityAttributes.AZURE_DIKE_MAX)) {
                event.add(entityType, PastelEntityAttributes.AZURE_DIKE_MAX);
            }
            if (!event.has(entityType, PastelEntityAttributes.AZURE_DIKE_RECHARGE)) {
                event.add(entityType, PastelEntityAttributes.AZURE_DIKE_RECHARGE);
            }
            if (!event.has(entityType, PastelEntityAttributes.AZURE_DIKE_RECOVERY)) {
                event.add(entityType, PastelEntityAttributes.AZURE_DIKE_RECOVERY);
            }
        });
    }

    public static final MutableComponent DISCARDED_COMPONENT = Component.empty();
}
