package earth.terrarium.pastel.items.trinkets;

import com.google.common.collect.Multimap;
import earth.terrarium.pastel.PastelCommon;
import earth.terrarium.pastel.api.energy.color.InkColors;
import earth.terrarium.pastel.api.energy.storage.FixedSingleInkStorage;
import earth.terrarium.pastel.registries.PastelEntityAttributes;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.SlotContext;

import java.util.List;

public class AzureDikeAmuletItem extends InkDrainTrinketItem {

    public static ResourceLocation AZURE_DIKE_MAX_ATTRIBUTE_ID = PastelCommon.locate("amulet_azure_dike_max");

    public AzureDikeAmuletItem(Properties settings, ResourceLocation unlockIdentifier) {
        super(settings, unlockIdentifier, InkColors.BLUE);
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
                        new AttributeModifier(AZURE_DIKE_MAX_ATTRIBUTE_ID, getDike(stack), AttributeModifier.Operation.ADD_VALUE)
                );
        return modifiers;
    }

    @Override
    public List<Component> getAttributesTooltip(List<Component> tooltips, TooltipContext context, ItemStack stack) {
        var result =  super.getAttributesTooltip(tooltips, context, stack);
        result.add(Component.translatable("item.pastel.azure_dike_provider.tooltip", getDike(stack)));
        return result;
    }

    public float getDike(ItemStack stack) {
        FixedSingleInkStorage inkStorage = getEnergyStorage(stack);
        long storedInk = inkStorage.getEnergy(inkStorage.getStoredColor());
        if (storedInk < 100) {
            return 0;
        } else {
            return 2 + 2 * (float) (Math.log(storedInk / 100.0f) / Math.log(8));
        }
    }
}
