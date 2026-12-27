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
import net.minecraft.world.item.TooltipFlag;
import top.theillusivec4.curios.api.SlotContext;

import java.util.List;

public class AzureDikeCoreItem extends PastelTrinketItem {

    public static ResourceLocation AZURE_DIKE_MAX_ATTRIBUTE_ID = PastelCommon.locate("core_azure_dike_max");
    public static ResourceLocation AZURE_DIKE_RECHARGE_ATTRIBUTE_ID = PastelCommon.locate("core_azure_dike_recharge");
    public static ResourceLocation AZURE_DIKE_RECOVERY_ATTRIBUTE_ID = PastelCommon.locate("core_azure_dike_recovery");
    public static final float AZURE_DIKE_MAX_MULT = 2F;
    public static final float AZURE_DIKE_RECHARGE = 1.5F;
    public static final float AZURE_DIKE_RECOVERY = 1.5F;

    public AzureDikeCoreItem(Properties settings, ResourceLocation unlockIdentifier) {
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
                        new AttributeModifier(AZURE_DIKE_MAX_ATTRIBUTE_ID, AZURE_DIKE_MAX_MULT - 1, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)
                );
        modifiers
                .put(
                        PastelEntityAttributes.AZURE_DIKE_RECHARGE,
                        new AttributeModifier(AZURE_DIKE_RECHARGE_ATTRIBUTE_ID, AZURE_DIKE_RECHARGE - 1, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)
                );
        modifiers
                .put(
                        PastelEntityAttributes.AZURE_DIKE_RECOVERY,
                        new AttributeModifier(AZURE_DIKE_RECOVERY_ATTRIBUTE_ID, AZURE_DIKE_RECOVERY - 1, AttributeModifier.Operation.ADD_MULTIPLIED_BASE)
                );
        return modifiers;
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag type) {
        tooltip.add(Component.translatable("item.pastel.azuresque_dike_core.tooltip"));
        tooltip.add(Component.translatable("item.pastel.azuresque_dike_core.tooltip2"));
        tooltip.add(Component.translatable("item.pastel.azuresque_dike_core.tooltip3"));
    }
}
