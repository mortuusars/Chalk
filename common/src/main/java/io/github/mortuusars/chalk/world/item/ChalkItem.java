package io.github.mortuusars.chalk.world.item;

import io.github.mortuusars.chalk.Chalk;
import io.github.mortuusars.chalk.Config;
import io.github.mortuusars.chalk.world.chalk.Mark;
import io.github.mortuusars.chalk.world.chalk.MarkDrawingContext;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.CommonColors;
import net.minecraft.util.FastColor;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.DyedItemColor;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChalkItem extends Item implements MarkDrawable {
    public ChalkItem(Properties properties) {
        super(properties);
    }

    public int getColorFromDye(ItemStack stack, DyeColor dye) {
        return getColorFromDye(dye);
    }

    @Override
    public int getMarkDrawingColor(ItemStack stack) {
        return DyedItemColor.getOrDefault(stack, 0xFFFFFF);
    }

    public int getTintColor(ItemStack stack, int index) {
        return FastColor.ARGB32.opaque(getMarkDrawingColor(stack));
    }

    @Override
    public @NotNull String getDescriptionId(ItemStack stack) {
        if (Config.Server.DYED_CHALK_NAMES.get()) {
            if (!(stack.get(DataComponents.DYED_COLOR) instanceof DyedItemColor dyedColor)) {
                return "item.chalk.white_chalk";
            }

            if (Config.Server.CHALK_COLORS.inverse().get(dyedColor.rgb()) instanceof DyeColor dyeColor) {
                return "item.chalk." + dyeColor.getName() + "_chalk";
            }
        }

        return super.getDescriptionId(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltipComponents, TooltipFlag tooltipFlag) {
        if (!stack.has(DataComponents.DYED_COLOR)) {
            tooltipComponents.add(Component.translatable("item.chalk.chalk.tooltip.dyeable").withStyle(ChatFormatting.GRAY));
        }
    }

    // --

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand usedHand) {
        if (!Config.Server.CAN_EAT.get()) {
            return InteractionResultHolder.pass(player.getItemInHand(usedHand));
        }
        return super.use(level, player, usedHand);
    }

    @Override
    public @NotNull InteractionResult useOn(UseOnContext context) {
        ItemStack stack = context.getItemInHand();
        Player player = context.getPlayer();

        if (player == null) {
            return InteractionResult.FAIL;
        }

        MarkDrawingContext drawingContext = createMarkDrawingContext(player, context.getHand(),
              context.getClickLocation(), context.getClickedPos(), context.getClickedFace());

        if (!canDrawMark(player, drawingContext)) {
            return InteractionResult.FAIL;
        }

        if (player.isSecondaryUseActive()) {
            selectSymbolAndDraw(player, drawingContext);
            return InteractionResult.CONSUME;
        }

        if (drawMark(player, drawingContext, createRegularMark(player, drawingContext, stack))) {
            return InteractionResult.sidedSuccess(context.getLevel().isClientSide());
        }

        return InteractionResult.FAIL;
    }

    // -- Drawable

    @Override
    public void onMarkDrawn(Player player, MarkDrawingContext context, Mark mark) {
        MarkDrawable.super.onMarkDrawn(player, context, mark);
        ItemStack stack = player.getItemInHand(context.hand());
        onChalkMarkDrawn(player, context.hand(), stack, context.markPos(), context.markFacing(), mark);
        if (!player.isCreative()) {
            stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.hand()));
        }
    }

    public void onChalkMarkDrawn(Player player, InteractionHand hand, ItemStack stack, BlockPos markPos, Direction markFacing, Mark mark) {
        if (player instanceof ServerPlayer serverPlayer) {
            Chalk.CriteriaTriggers.MARK_DRAWN.get().trigger(serverPlayer, stack, markPos, mark, markPos.relative(markFacing.getOpposite()));
        }
    }

    public static Map<DyeColor, Integer> DEFAULT_COLORS = Util.make(new HashMap<>(), map -> {
        map.put(DyeColor.WHITE, 0xFFFFFF);
        map.put(DyeColor.LIGHT_GRAY, 0xBDBFBE);
        map.put(DyeColor.GRAY, 0x818285);
        map.put(DyeColor.BLACK, 0x2C2D2E);
        map.put(DyeColor.BROWN, 0xBF7B43);
        map.put(DyeColor.RED, 0xF55A49);
        map.put(DyeColor.ORANGE, 0xFF9A3D);
        map.put(DyeColor.YELLOW, 0xFFDB4A);
        map.put(DyeColor.LIME, 0xAAF048);
        map.put(DyeColor.GREEN, 0x78C73C);
        map.put(DyeColor.CYAN, 0x37DCD2);
        map.put(DyeColor.LIGHT_BLUE, 0x95E3FD);
        map.put(DyeColor.BLUE, 0x5583F8);
        map.put(DyeColor.PURPLE, 0xC061FF);
        map.put(DyeColor.MAGENTA, 0xF85EC4);
        map.put(DyeColor.PINK, 0xFF87A9);
    });

    public static int getColorFromDye(DyeColor dye) {
        return Config.Server.SPEC.isLoaded()
              ? Config.Server.CHALK_COLORS.getOrDefault(dye, dye.getTextureDiffuseColor())
              : DEFAULT_COLORS.getOrDefault(dye, dye.getTextureDiffuseColor());
    }

    public static ItemStack create(int color, int damage) {
        ItemStack stack = new ItemStack(Chalk.Items.CHALK.get());
        if (color != 0xFFFFFF) stack.set(DataComponents.DYED_COLOR, new DyedItemColor(color, true));
        if (damage > 0) stack.setDamageValue(damage);
        return stack;
    }

//    public static DyedItemColor applyDyes(DyedItemColor currentDye, List<DyeColor> dyes, ChalkItem chalkItem, ItemStack chalkStack) {
//        // Copied DyedItemColor#applyDyes to use the chalk colors instead of default ones
//        // Maybe there's a better way to do this, but I haven't found one
//
//        int redTotal = 0;
//        int greenTotal = 0;
//        int blueTotal = 0;
//        int intensityTotal = 0;
//        int colorCount = 0;
//        if (currentDye != null) {
//            int red = ARGB.red(currentDye.rgb());
//            int green = ARGB.green(currentDye.rgb());
//            int blue = ARGB.blue(currentDye.rgb());
//            intensityTotal += Math.max(red, Math.max(green, blue));
//            redTotal += red;
//            greenTotal += green;
//            blueTotal += blue;
//            colorCount++;
//        }
//
//        for (DyeColor dye : dyes) {
//            int color = chalkItem.getColorFromDye(chalkStack, dye); // A single line has changed from the original method
//            int red = ARGB.red(color);
//            int green = ARGB.green(color);
//            int blue = ARGB.blue(color);
//            intensityTotal += Math.max(red, Math.max(green, blue));
//            redTotal += red;
//            greenTotal += green;
//            blueTotal += blue;
//            colorCount++;
//        }
//
//        int red = redTotal / colorCount;
//        int green = greenTotal / colorCount;
//        int blue = blueTotal / colorCount;
//        float averageIntensity = (float)intensityTotal / colorCount;
//        float resultIntensity = Math.max(red, Math.max(green, blue));
//        red = (int)(red * averageIntensity / resultIntensity);
//        green = (int)(green * averageIntensity / resultIntensity);
//        blue = (int)(blue * averageIntensity / resultIntensity);
//        int rgb = ARGB.color(0, red, green, blue);
//        return new DyedItemColor(rgb);
//    }
}
