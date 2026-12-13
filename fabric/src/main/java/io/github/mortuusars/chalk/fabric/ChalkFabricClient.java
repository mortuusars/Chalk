package io.github.mortuusars.chalk.fabric;

import fuzs.forgeconfigapiport.fabric.api.v6.client.ConfigScreenFactoryRegistry;
import io.github.mortuusars.chalk.Chalk;
import io.github.mortuusars.chalk.ChalkClient;
import io.github.mortuusars.chalk.client.ChalkBoxGlowingProperty;
import io.github.mortuusars.chalk.client.ChalkBoxTintSource;
import io.github.mortuusars.chalk.client.gui.screens.ChalkBoxScreen;
import io.github.mortuusars.chalk.client.render.MarkBlockColor;
import io.github.mortuusars.chalk.fabric.client.FabricMarkModel;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import io.github.mortuusars.chalk.world.inventory.ChalkBoxMenu;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import fuzs.forgeconfigapiport.fabric.neoforge.client.gui.ConfigurationScreen;

public class ChalkFabricClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ModelLoadingPlugin.register(pluginContext -> pluginContext.modifyBlockModelAfterBake().register((model, context) ->
              context.state().is(Chalk.Blocks.MARK.get())
                    ? new FabricMarkModel(model, context.baker().interner())
                    : model));

        ChalkClient.init();

        ConfigScreenFactoryRegistry.INSTANCE.register(Chalk.ID, ConfigurationScreen::new);

        Registry.register(BuiltInClientRegistries.ITEM_TINT_SOURCE_TYPE, Chalk.resource("chalk_box_chalk_color"), ChalkBoxTintSource.CODEC);
        Registry.register(BuiltInClientRegistries.SELECT_ITEM_MODEL_PROPERTY_TYPE, Chalk.resource("glowing"), ChalkBoxGlowingProperty.TYPE);

        BlockColorRegistry.register(MarkBlockColor.allFaces(), Chalk.Blocks.MARK.get());

        MenuScreens.ScreenConstructor<ChalkBoxMenu, ChalkBoxScreen> chalkBoxScreen = ChalkBoxScreen::new;
        Registry.register(BuiltInClientRegistries.MENU_SCREEN, BuiltInRegistries.MENU.getKey(Chalk.MenuTypes.CHALK_BOX.get()), chalkBoxScreen);
    }
}
