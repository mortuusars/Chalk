package io.github.mortuusars.chalk.mixin.chalk_dyeing;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.mortuusars.chalk.world.item.ChalkItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.crafting.DyeRecipe;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.List;

@Mixin(DyeRecipe.class)
public class DyeRecipeMixin {
    @SuppressWarnings("LocalMayUseName")
    @WrapOperation(method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;)Lnet/minecraft/world/item/ItemStack;",
          at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/DyedItemColor;applyDyes(Lnet/minecraft/world/item/component/DyedItemColor;Ljava/util/List;)Lnet/minecraft/world/item/component/DyedItemColor;"))
    private DyedItemColor wrapApplyDyes(@Nullable DyedItemColor currentDye, List<DyeColor> dyes, Operation<DyedItemColor> original,
                                        @Local(ordinal = 0) ItemStack targetStack) {
        if (targetStack.getItem() instanceof ChalkItem chalkItem) {
            return ChalkItem.applyDyes(currentDye, dyes, chalkItem, targetStack);
        }
        return original.call(currentDye, dyes);
    }
}
