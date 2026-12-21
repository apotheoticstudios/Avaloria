package io.github.soldierdonkey2.avaloria.compat.jei;

import io.github.soldierdonkey2.avaloria.Avaloria;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;

/**
 * The core mod's single JEI plugin ({@code avaloria:jei}). JEI finds it by its annotation and only
 * when JEI is installed, so nothing else in the mod references it. Each feature adds one
 * {@link JeiModule} in {@link #MODULES}; see docs/features/jei-compat.md.
 */
@JeiPlugin
public class AvaloriaJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = new ResourceLocation(Avaloria.MOD_ID, "jei");

    /**
     * Feature modules: the mod they need (null = none) and a factory. A module that touches another
     * mod's classes is created only when that mod is loaded, so its class never loads otherwise.
     */
    private static final List<ModuleEntry> MODULES = List.of(
            new ModuleEntry("monsterexpansion", () -> new FoundryTransfer()),
            new ModuleEntry(null, () -> new ScrappingJei()),
            new ModuleEntry(null, () -> new PotionInfoJei()));

    private final List<JeiModule> modules = new ArrayList<>();

    public AvaloriaJeiPlugin() {
        for (ModuleEntry entry : MODULES) {
            if (entry.requiredMod() == null || ModList.get().isLoaded(entry.requiredMod())) {
                modules.add(entry.factory().get());
            }
        }
        Avaloria.LOGGER.info("{}: {} module(s): {}", UID, modules.size(),
                modules.stream().map(m -> m.getClass().getSimpleName()).toList());
    }

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        modules.forEach(m -> m.registerCategories(registration));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        modules.forEach(m -> m.registerRecipes(registration));
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        modules.forEach(m -> m.registerRecipeCatalysts(registration));
    }

    @Override
    public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
        modules.forEach(m -> m.registerRecipeTransferHandlers(registration));
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        modules.forEach(m -> m.registerGuiHandlers(registration));
    }

    private record ModuleEntry(String requiredMod, Supplier<JeiModule> factory) {}
}
