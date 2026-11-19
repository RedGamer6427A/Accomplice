package dev.redgamer6427a.accomplice.datagen;

import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricLanguageProvider;
import net.minecraft.core.HolderLookup;
import org.jspecify.annotations.NonNull;

import java.util.concurrent.CompletableFuture;

public class AccompliceEnglishLangProvider extends FabricLanguageProvider {

    protected AccompliceEnglishLangProvider(FabricPackOutput packOutput,
                                            CompletableFuture<HolderLookup.Provider> registryLookup) {
        super(packOutput, registryLookup);
    }

    @Override
    public void generateTranslations(HolderLookup.@NonNull Provider registryLookup, TranslationBuilder translationBuilder) {
        translationBuilder.add("key.accomplice.toggle_voting_menu", "Toggle Voting Menu");
        translationBuilder.add("key.category.accomplice.main", "Accomplice");
    }
}
