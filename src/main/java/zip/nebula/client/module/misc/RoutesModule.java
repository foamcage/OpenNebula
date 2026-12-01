package zip.nebula.client.module.misc;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.quoted.Quoted;
import java.util.List;
import java.util.Optional;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.optionals.OptionalsKt;
import kotlin.text.StringsKt;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.routes.engine.ObstacleRenderingFeature;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.RouteRegistry;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.feature.routes.RouteSharingCodec;
import zip.nebula.client.feature.routes.editor.RouteSharingScreen;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;

public final class RoutesModule extends FeatureModule {
   public static final RoutesModule INSTANCE = new RoutesModule();
   public static final String WAYPOINTS_LABEL = "waypoints";
   public static final Role REQUIRED_ROLE = Role.Premium;
   public static List items;
   public static List primaryItems;
   @Override
   public Role getRequiredRole() {
      return REQUIRED_ROLE;
   }

   @Override
   public String getIconName() {
      return WAYPOINTS_LABEL;
   }

   @Override
   public List getEventListeners() {
      ensureListsInitialized();
      return items;
   }

   @Override
   public List getFeatures() {
      ensureListsInitialized();
      return primaryItems;
   }

   public RoutesModule() {
      super("Misc", "Routes", "Custom route builder and editor for the macros.");
   }


   @Command(
      name = "nebula routes"
   )
   public final static class RoutesCommand {
      public static final RoutesModule.RoutesCommand INSTANCE = new RoutesModule.RoutesCommand();

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "test"
      )
      public final void executeTest(
         @Arg("route") @Quoted String str,
         @Arg("loop") Optional optional,
         @Arg("oneWaypoint") Optional optional2,
         @Arg("detectIndex") Optional optional3,
         @Arg("tryAnyVisible") Optional optional4,
         @Arg("tryToLastPoint") Optional optional5,
         @Arg("shouldWarp") Optional optional6
      ) {
         NamedSettingOption text = RouteRegistry.INSTANCE.getText(str);
         if (text != null) {
            NamedSettingOption namedSettingOption = text;
            RouteRenderingFeature.INSTANCE.setRouteData(namedSettingOption instanceof RouteBase ? (RouteBase)namedSettingOption : null);
            RouteExecutor.INSTANCE
               .processTarget(
                  namedSettingOption,
                  new RouteExecutor.RouteExecutorSettings((Boolean)OptionalsKt.getOrDefault(optional, false), (Boolean)OptionalsKt.getOrDefault(optional2, false), (Boolean)OptionalsKt.getOrDefault(optional3, true), (Boolean)OptionalsKt.getOrDefault(optional4, false), (Boolean)OptionalsKt.getOrDefault(optional5, false), (Boolean)OptionalsKt.getOrDefault(optional6, false))
               );
         }
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "render"
      )
      public final void executeRender(@Arg("route") @Quoted String str) {
         NamedSettingOption text = RouteRegistry.INSTANCE.getText(str);
         RouteRenderingFeature.INSTANCE.setRouteData(text instanceof RouteBase ? (RouteBase)text : null);
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "export"
      )
      public final void executeExport() {
         RouteSharingScreen.INSTANCE.processTarget();
         NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, RouteSharingScreen.INSTANCE);
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "reload"
      )
      public final void executeReload() {
         RouteRegistry.INSTANCE.reloadAllRoutes();
         NebulaChatLogger.processTextAlternate("Routes", "Reloaded " + RouteRegistry.INSTANCE.getCount() + " routes");
      }

      @dev.rollczi.litecommands.annotations.execute.Execute(
         name = "import"
      )
      public final void executeImport() {
         String clipboard = MinecraftAccessor.getInstance().keyboardHandler.getClipboard();
         if (StringsKt.isBlank(clipboard)) {
            NebulaChatLogger.processTextSecondary("Routes", "Clipboard is empty. Copy a route string first.");
         } else {
            List list = RouteSharingCodec.decodeRouteShareString(clipboard);
            if (list != null) {
               List list2 = list;
               RouteSharingScreen.INSTANCE.applyItems(list2);
               NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, RouteSharingScreen.INSTANCE);
            }
         }
      }
   }

   private static volatile boolean listsInitialized = false;

   private static synchronized void ensureListsInitialized() {
      if (listsInitialized) {
         return;
      }
         Object[] objs = new Object[]{
            RouteRegistry.INSTANCE, RouteExecutor.INSTANCE, RouteRenderingFeature.INSTANCE, ObstacleRenderingFeature.INSTANCE, RouteEditorFeature.INSTANCE
         };
         items = CollectionsKt.listOf(objs);
         objs = new Object[]{RoutesModule.RoutesCommand.INSTANCE, RouteBuilderCommand.INSTANCE};
         primaryItems = CollectionsKt.listOf(objs);
      listsInitialized = true;
   }
}
