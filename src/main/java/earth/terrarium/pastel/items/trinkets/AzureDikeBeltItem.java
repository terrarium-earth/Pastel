package earth.terrarium.pastel.items.trinkets;

import com.google.common.collect.Multimap;
import earth.terrarium.pastel.PastelCommon;
import earth.terrarium.pastel.registries.PastelEntityAttributes;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

import java.util.List;

public class AzureDikeBeltItem extends PastelTrinketItem {

    public static ResourceLocation AZURE_DIKE_MAX_ATTRIBUTE_ID = PastelCommon.locate("belt_azure_dike_max");
    public static ResourceLocation AZURE_DIKE_RECOVERY_ATTRIBUTE_ID = PastelCommon.locate("belt_azure_dike_recovery");
    public static final float AZURE_DIKE_MAX = 8F;
    public static final float AZURE_DIKE_RECOVERY = 2.5F;

    public AzureDikeBeltItem(Properties settings, ResourceLocation unlockIdentifier) {
        super(settings, unlockIdentifier);
    }

    @Override
    public Multimap<Holder<Attribute>, AttributeModifier> getAttributeModifiers(
            SlotContext slotContext,
            ResourceLocation id,
            ItemStack stack
    ) {
        Multimap<Holder<Attribute>, AttributeModifier> modifiers = super.getAttributeModifiers(slotContext, id, stack);
        modifiers
                .put(
                        PastelEntityAttributes.AZURE_DIKE_MAX,
                        new AttributeModifier(AZURE_DIKE_MAX_ATTRIBUTE_ID, AZURE_DIKE_MAX, AttributeModifier.Operation.ADD_VALUE)
                );
        modifiers
                .put(
                        PastelEntityAttributes.AZURE_DIKE_RECOVERY,
                        new AttributeModifier(AZURE_DIKE_RECOVERY_ATTRIBUTE_ID, AZURE_DIKE_RECOVERY - 1, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)
                );
        return modifiers;
    }

    @Override
    public List<Component> getAttributesTooltip(List<Component> tooltips, TooltipContext context, ItemStack stack) {
        var result =  super.getAttributesTooltip(tooltips, context, stack);
        result.add(Component.translatable("item.pastel.azure_dike_provider.tooltip", AZURE_DIKE_MAX));
        return result;
    }
}
