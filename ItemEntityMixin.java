package dev.qlx.mixin;

import dev.qlx.Config;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.BlockItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Stops the constant spinning of dropped items (Lying) or slows it down (Levitate). */
@Mixin(ItemEntity.class)
public class ItemEntityMixin {

    @Inject(method = "getRotation", at = @At("HEAD"), cancellable = true)
    private void qlx$rot(float tickDelta, CallbackInfoReturnable<Float> cir) {
        int mode = Config.ground;
        if (mode == 0) return;
        ItemEntity self = (ItemEntity) (Object) this;
        if (mode == 1) {
            cir.setReturnValue(self.getStack().getItem() instanceof BlockItem ? self.uniqueOffset : 0f);
        } else {
            cir.setReturnValue((self.getItemAge() + tickDelta) / 45f + self.uniqueOffset);
        }
    }
}
