package zip.nebula.client.config.sharing;

import androidx.compose.foundation.layout.RowScope;
import androidx.compose.runtime.Composable;
import androidx.compose.runtime.ComposableTarget;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.functions.Function5;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.module.ModuleBase;
import zip.nebula.client.util.player.MinecraftAccessor;

public final class ConfigSharingComposables {
   public static final ConfigSharingComposables INSTANCE = new ConfigSharingComposables();
   public static Function2 activeTabContentLambda = ComposableLambdaKt.composableLambdaInstance(-888450905, false, ((kotlin.jvm.functions.Function2) (composer, number) -> ConfigSharingComposables.renderActiveTabContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
   public static Function5 exportModuleRowLambda = ComposableLambdaKt.composableLambdaInstance(1430386869, false, ((kotlin.jvm.functions.Function5) (rowScope, sharingEntry, boolVal, composer, number) -> ConfigSharingComposables.renderExportModuleRow((androidx.compose.foundation.layout.RowScope) rowScope, (SharingEntry) sharingEntry, ((java.lang.Boolean) boolVal).booleanValue(), (androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

   public final Function2 getActiveTabContentLambda() {
      return activeTabContentLambda;
   }

   public final Function5 getExportModuleRowLambda() {
      return exportModuleRowLambda;
   }

   public static final Unit closeScreen() {
      MinecraftAccessor.getInstance().gui.setScreen(null);
      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderActiveTabContent(Composer composer, int idx) {
      if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
         composer.startMovableGroup(897175642, ConfigSharingScreen.resolveCount(ConfigSharingScreen.INSTANCE));
         switch (ConfigSharingScreen.resolveConfigSharingScreen(ConfigSharingScreen.INSTANCE)) {
            case EXPORT:
               composer.startReplaceGroup(897178042);
               boolean flag = false;
               boolean matched = false;
               Object obj = composer.rememberedValue();
               boolean matched2 = false;
               Object item;
               if (obj == Composer.Companion.getEmpty()) {
                  Function0 action = ConfigSharingComposables::closeScreen;
                  composer.updateRememberedValue(action);
                  item = action;
               } else {
                  item = obj;
               }

               ConfigSharingUi.renderSectionPrimary((Function0)item, composer, 6);
               composer.endReplaceGroup();
               break;
            case IMPORT:
               composer.startReplaceGroup(897180787);
               ConfigSharingScreen.renderSection(ConfigSharingScreen.INSTANCE, composer, 6);
               composer.endReplaceGroup();
               break;
            default:
               composer.startReplaceGroup(897176589);
               composer.endReplaceGroup();
               throw new NoWhenBranchMatchedException();
         }

         composer.endMovableGroup();
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   @Composable
   @ComposableTarget(
      applier = "androidx.compose.ui.UiComposable"
   )
   public static final Unit renderExportModuleRow(RowScope rowScope, SharingEntry sharingEntry, boolean flag, Composer composer, int idx) {
      int index = idx;
      if ((idx & 6) == 0) {
         index = idx | (composer.changed(rowScope) ? 4 : 2);
      }

      if ((idx & 48) == 0) {
         index |= ((idx & 64) == 0 ? composer.changed(sharingEntry) : composer.changedInstance(sharingEntry)) ? 32 : 16;
      }

      if (composer.shouldExecute((index & 1043) != 1042, index & 1)) {
         ConfigSharingUi.renderSectionPrimary(
            rowScope, sharingEntry, composer, 14 & index | (SharingEntry.STABLE_MASK | ConfigManager.STABILITY_FLAGS | ModuleBase.STABILITY_FLAGS) << 3 | 112 & index
         );
      } else {
         composer.skipToGroupEnd();
      }

      return Unit.INSTANCE;
   }

   
}
