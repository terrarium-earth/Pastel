package earth.terrarium.pastel.attachments.data.azure_dike;

import earth.terrarium.pastel.PastelCommon;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

public interface DikeShieldData {

    ResourceLocation AZURE_DIKE_BAR_TEXTURE = PastelCommon.locate("textures/gui/azure_dike_overlay.png");

    float getCurrentProtection();

    float getMaxProtection(LivingEntity provider);

    int getTicksPerPointOfRecharge(LivingEntity provider);

    int getCurrentRechargeDelay();

    int getRechargeDelayTicksAfterGettingHit(LivingEntity provider);

    float absorbDamage(LivingEntity provider, float incomingDamage, boolean effective);
}
