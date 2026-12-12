package earth.terrarium.pastel.mixin;

import earth.terrarium.pastel.registries.PastelItems;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(
    BowItem.class
)
public class BowItemMixin {

    @ModifyVariable(
        method = "shootProjectile", at = @At(
            "HEAD"
        ), ordinal = 0, argsOnly = true
    )
    public float arrowhead$handleBowSpeed(
        float originalSpeed,
        LivingEntity shooter,
        Projectile projectile,
        int index,
        float speed,
        float divergence,
        float yaw,
        LivingEntity target
    ) {
        ItemStack activeStack = shooter.getUseItem();
        if (activeStack.getItem() == PastelItems.BEDROCK_BOW.get()) {
            originalSpeed *= 1.3F;
        }
        return originalSpeed;
    }

    @ModifyVariable(
        method = "shootProjectile", at = @At(
            "HEAD"
        ), ordinal = 1, argsOnly = true
    )
    public float arrowhead$handleBowDivergence(
        float originalDivergence,
        LivingEntity shooter,
        Projectile projectile,
        int index,
        float speed,
        float divergence,
        float yaw,
        LivingEntity target
    ) {
        ItemStack activeStack = shooter.getUseItem();
        if (activeStack.getItem() == PastelItems.BEDROCK_BOW.get()) {
            originalDivergence *= 0.8F;
        }
        return originalDivergence;
    }
}
