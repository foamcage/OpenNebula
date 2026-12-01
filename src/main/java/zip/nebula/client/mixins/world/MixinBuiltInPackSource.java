package zip.nebula.client.mixins.world;

import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.client.resources.ClientPackSource;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.FilePackResources.FileResourcesSupplier;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.repository.BuiltInPackSource;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.Pack.Metadata;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.server.packs.FilePackResources;
@Mixin({BuiltInPackSource.class})
public class MixinBuiltInPackSource {
   @Inject(
      method = {"loadPacks"},
      at = {@At("RETURN")}
   )
   private void processNebulaResourcePackPath(Consumer consumer, CallbackInfo callbackInfo) {
      if (((Object)this) instanceof ClientPackSource) {
         String property = System.getProperty("nebula.resourcePackPath");
         if (property != null && !property.isBlank()) {
            PackLocationInfo packLocationInfo = new PackLocationInfo(
               "nebula_client_resources", Component.literal("Nebula Client Resources"), PackSource.BUILT_IN, Optional.empty()
            );
            consumer.accept(
               new Pack(
                  packLocationInfo,
                  new FileResourcesSupplier(Path.of(property)),
                  new Metadata(Component.empty(), PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of()),
                  new PackSelectionConfig(true, Position.BOTTOM, false)
               )
            );
         }
      }
   }
}
