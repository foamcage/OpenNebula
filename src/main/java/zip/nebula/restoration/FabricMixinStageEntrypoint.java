package zip.nebula.restoration;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.util.HexFormat;
import net.fabricmc.loader.api.entrypoint.PreLaunchEntrypoint;
import org.spongepowered.asm.mixin.Mixins;
import org.spongepowered.asm.mixin.transformer.Config;

public final class FabricMixinStageEntrypoint implements PreLaunchEntrypoint {
   private static String checkedInput(String str, String str2) throws Exception {
      Path path = Path.of(System.getProperty(str)).toRealPath();
      MessageDigest instance = MessageDigest.getInstance("SHA-256");

      try (InputStream inputStream = Files.newInputStream(path)) {
         byte[] byteVals = new byte[65536];

         int idx;
         while ((idx = inputStream.read(byteVals)) != -1) {
            instance.update(byteVals, 0, idx);
         }
      }

      if (!HexFormat.of().formatHex(instance.digest()).equals(str2)) {
         throw new IllegalStateException("Fixture input identity differs: " + str);
      } else {
         return path.toString();
      }
   }

   @Override
   public void onPreLaunch() {
      System.err.println("NEBULA_MIXIN_STAGE_FIXTURE: product-native-load-not-invoked; client-initialization-not-completed");

      try {
         Class.forName("zip.nebula.loader.Loader", true, FabricMixinStageEntrypoint.class.getClassLoader());
         System.err.println("NEBULA_MIXIN_STAGE_FIXTURE: local-loader-component-initialization-returned; product-load-not-invoked");
         NativeLiteralTable.installFromProperties();
         NativeLiteralTable.installAdditionalCodeTables();
         NativeLiteralTable.bindVerifiedStartupHelper();
         NativeLiteralTable.observeStartupReferences();
         Path path = Path.of(System.getProperty("nebula.offline.resourcePack")).toRealPath();
         MessageDigest instance = MessageDigest.getInstance("SHA-256");

         try (InputStream inputStream = Files.newInputStream(path)) {
            byte[] byteVals = new byte[65536];

            int idx;
            while ((idx = inputStream.read(byteVals)) != -1) {
               instance.update(byteVals, 0, idx);
            }
         }

         if (!HexFormat.of().formatHex(instance.digest()).equals("d4642de65b94269ed067735b970920f163053cc239bdaa17af890fd8de4e0b57")) {
            throw new IllegalStateException("Resource fixture identity differs");
         } else {
            System.setProperty("nebula.resourcePackPath", path.toString());
            Mixins.addConfiguration("nebula.mixins.json");
            long count = Mixins.getConfigs().stream().filter(((java.util.function.Predicate) config -> FabricMixinStageEntrypoint.lambda$onPreLaunch$0((org.spongepowered.asm.mixin.transformer.Config) config))).count();
            if (count != 1L) {
               throw new IllegalStateException("Original configuration was not queued exactly once");
            } else {
               System.err.println("NEBULA_MIXIN_STAGE_FIXTURE: original-configuration-queued; full-client-readiness-unverified");
            }
         }
      } catch (Exception ex) {
         throw new IllegalStateException("Mixin stage fixture failed", ex);
      }
   }

   public static boolean lambda$onPreLaunch$0(Config config) {
      return config.getName().equals("nebula.mixins.json");
   }
}
