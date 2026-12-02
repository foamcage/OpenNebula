package zip.nebula.client.feature.routes.editor;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;

import zip.nebula.client.util.kotlin.ComposeTextUnitReflectBridge;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import androidx.compose.ui.geometry.Rect;
import androidx.compose.ui.scene.ComposeScene;
import androidx.compose.ui.unit.IntSize;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.ListIterator;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.MutablePropertyReference1Impl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.lwjgl.glfw.GLFW;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
import zip.nebula.client.config.setting.Keybind;
import zip.nebula.client.config.setting.KeybindSetting;
import zip.nebula.client.config.setting.MultiSelectSetting;
import zip.nebula.client.config.setting.NamedSettingOption;
import zip.nebula.client.config.setting.OrderableMultiSelectSetting;
import zip.nebula.client.config.setting.RangeSliderSetting;
import zip.nebula.client.config.setting.RouteOptionSetting;
import zip.nebula.client.config.setting.SettingCategory;
import zip.nebula.client.config.setting.SliderSetting;
import zip.nebula.client.config.setting.StringListSetting;
import zip.nebula.client.config.setting.TextSetting;
import zip.nebula.client.config.setting.ToggleSetting;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.InputEvents.ClickInteractionEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.KeyPressedEvent;
import zip.nebula.client.event.InputEvents.KeyStateEvent;
import zip.nebula.client.event.RenderEvents.Render2DEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.misc.RoutesModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.input.ComposeInputBridge;
import zip.nebula.client.ui.compose.runtime.ComposeOverlayWidget;
import zip.nebula.client.ui.hud.layout.HudLayout;
import zip.nebula.client.ui.hud.layout.HudLayoutRegistry;
import zip.nebula.client.ui.hud.core.HudOverlayRenderer;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.ComposeUnits;
import zip.nebula.client.feature.routes.RouteRegistry;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.RouteBuilderCommand;
import zip.nebula.client.feature.routes.engine.RouteExecutor;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.waypoint.AotvWaypoint;
import zip.nebula.client.feature.routes.waypoint.EtherwarpWaypoint;
import zip.nebula.client.feature.routes.waypoint.ItemPlaceWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypoint;
import zip.nebula.client.feature.routes.waypoint.RouteWaypointTemplates;
import zip.nebula.client.feature.routes.waypoint.WaitForPositionWaypoint;
import zip.nebula.client.feature.routes.waypoint.WaitTimeWaypoint;
import zip.nebula.client.feature.routes.waypoint.WalkWaypoint;
public final class RouteEditorFeature implements FeatureBase, SettingsOwner {
   public static final RouteEditorFeature INSTANCE = new RouteEditorFeature();
   public static final KProperty[] DELEGATED_PROPERTIES = new KProperty[]{
         new PropertyReference1Impl(
            RouteEditorFeature.class, "panelKey", "getPanelKey()Lzip/nebula/client/config/setting/Keybind;", 0
         ),
         new MutablePropertyReference1Impl(RouteEditorFeature.class, "showShortcuts", "getShowShortcuts()Z", 0)
      };
   public static final Color accentColor = new Color(255, 85, 85);
   public static final SettingCategory routeEditorCategory = ConfigManager.getOrCreateCategoryWithDefaults(RoutesModule.INSTANCE.getConfigManager(), "Route Editor", null, 2, null);
   public static final KeybindSetting panelKeySetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE,
      InputController.INSTANCE.getKeyFromCode(342),
      "Panel Key",
      "Hold it to use the editor's panel with the mouse, or tap it to keep the panel open.",
      ((kotlin.jvm.functions.Function1) boolVal -> RouteEditorFeature.resolveEnabled(((java.lang.Boolean) boolVal).booleanValue())),
      null,
      null,
      48,
      null
   );
   public static final HudPanelEntry hudPanel = new HudPanelEntry("Route Editor", ((kotlin.jvm.functions.Function0) RouteEditorFeature::isStatePrimary), ((kotlin.jvm.functions.Function0) RouteEditorFeature::hasStatePrimary), RouteEditorFeature.RouteEditorRootComposable.INSTANCE.getComposableLambda());
   public static final List items = CollectionsKt.listOf(hudPanel);
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf(null);
   public static final MutableIntState counterState = SnapshotIntStateKt.mutableIntStateOf(-1);
   public static final MutableState primaryUiState = ComposeStateUtils.mutableStateOf(RouteEditorFeature.Mode.Walk);
   public static final MutableState secondaryUiState = ComposeStateUtils.mutableStateOf(null);
   public static final ToggleSetting showShortcutsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Show Shortcuts", null, ((kotlin.jvm.functions.Function0) RouteEditorFeature::isStateAlternate), null, 20, null
   );
   public static final MutableState alternateUiState = ComposeStateUtils.mutableStateOf(MapsKt.emptyMap());
   public static final MutableState fallbackUiState = ComposeStateUtils.mutableStateOf(false);
   public static boolean enabled;
   public static final MutableIntState primaryCounterState = SnapshotIntStateKt.mutableIntStateOf(0);
   public static RouteEditorFeature.Aim nestedState;
   public static final MutableState extendedUiState = ComposeStateUtils.mutableStateOf(null);
   public static String activeRouteName;
   public static Function1 transformCallback;
   public static final ArrayDeque pendingQueue = new ArrayDeque();
   public static final ArrayDeque primaryPendingQueue = new ArrayDeque();
   public static String statusOverlayText;
   public static long timestamp;
   public static long primaryTimestamp;
   public static RouteDraft builderSession;
   public static int count;
   public static final HashMap entryMap = new HashMap();
   public static boolean primaryEnabled;
   public static boolean secondaryEnabled;

   public final RouteEditorFeature.Mode getState() {
      State state = primaryUiState;
      return (RouteEditorFeature.Mode)state.getValue();
   }

   @Subscribe
   public final void onRender3DEvent(Render3DEvent render3DEvent) {
        RouteEditorTasks.onRender3DEvent(this, render3DEvent);
    }

   public final void processCount(int idx, RouteWaypoint routeWaypoint) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         this.processBuilderSession(routeDraft.insertWaypoint(idx, routeWaypoint), "Add " + RouteWaypointTemplates.resolveWalk(RouteWaypointTemplates.resolveWaypointNode(routeWaypoint)) + " #" + (idx + 1), idx);
      }
   }

   public final void resetState() {
      if (this.getBuilderSession() != null
         && MacroLifecycleManager.INSTANCE.getActiveMacro() == null
         && MinecraftAccessor.getInstance().gui.screen() == null
         && !MinecraftAccessor.getInstance().gui.hud.isHidden()) {
         HudLayoutRegistry.INSTANCE.applyHudPanel(hudPanel);
         NebulaRuntime.processGui(MinecraftAccessor.getInstance().gui, new RouteEditorFeature.RouteEditorScreen());
      }
   }

   Boolean resolveActive(BlockPos pos, BlockPos pos2) {
      if (MinecraftAccessor.getLevel().isLoaded(pos) && MinecraftAccessor.getLevel().isLoaded(pos2)) {
         Map map = entryMap;
         Pair pair = TuplesKt.to(pos, pos2);
         Object obj = map.get(pair);
         Object item;
         if (obj == null) {
            Boolean boolVal = Rotation.Companion.applyWithDefaults(
                  Rotation.COMPANION, pos2, INSTANCE.resolvePosition(pos), false, 0.0, 0.0F, 12, null
               )
               != null;
            map.put(pair, boolVal);
            item = boolVal;
         } else {
            item = obj;
         }

         return (Boolean)item;
      } else {
         return null;
      }
   }

   @Subscribe
   public final void onStart(ClientTickEvent.Start start) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         int idx = count++;
         if (count % 200 == 0) {
            entryMap.clear();
         }

         if (routeDraft != builderSession || count % 20 == 0) {
            builderSession = routeDraft;
            this.updateLookupMap(this.resolveLookupMap(routeDraft));
         }
      }
   }

   public final void applyTarget(RouteEditorFeature.Mode mode) {
      if (this.getItems().contains(mode)) {
         this.updateState(mode);
      }
   }

   public final void processCountAlt(int idx, BlockPos pos) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         List list = (List)routeDraft.getAnchors().get(idx);
         if (list == null) {
            list = CollectionsKt.emptyList();
         }

         List list2 = CollectionsKt.minus(list, pos);
         invokeWithDefaults(
            this,
            RouteDraft.copyWithDefaults(
               routeDraft,
               null,
               null,
               null,
               null,
               null,
               list2.isEmpty() ? MapsKt.minus(routeDraft.getAnchors(), Integer.valueOf(idx)) : MapsKt.plus(routeDraft.getAnchors(), TuplesKt.to(idx, list2)),
               null,
               95,
               null
            ),
            "Remove an anchor of #" + (idx + 1),
            0,
            4,
            null
         );
      }
   }

   public final void applyTargetAlt(SkyBlockProfileTracker.Stage stage) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         if (stage != routeDraft.getIsland()) {
            invokeWithDefaults(this, RouteDraft.copyWithDefaults(routeDraft, null, null, null, null, stage, null, null, 111, null), "Set the island", 0, 4, null);
         }
      }
   }

   Vec3 resolvePosition(BlockPos pos) {
      VoxelShape collisionShape = MinecraftAccessor.getLevel().getBlockState(pos).getCollisionShape(MinecraftAccessor.getLevel(), pos);
      double value = collisionShape.isEmpty() ? 1.0 : collisionShape.max(Axis.Y);
      return new Vec3((double)pos.getX() + 0.5, (double)pos.getY() + value + 1.27, (double)pos.getZ() + 0.5);
   }

   void clickFactor(float floatVal) {
      MinecraftAccessor.getPlayer().playSound((SoundEvent)SoundEvents.UI_BUTTON_CLICK.value(), 0.25F, floatVal);
   }

   Keybind getPanelKey() {
      return (Keybind)panelKeySetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   Pair resolvePair() {
        return RouteEditorTasks.resolvePair(this);
    }

   public final void applyCount(int idx) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         if (idx > 0) {
            this.processBuilderSession(
               routeDraft.swapWaypoints(idx, idx - 1),
               "Move #" + (idx + 1) + " up",
               this.getCount() == idx ? idx - 1 : (this.getCount() == idx - 1 ? idx : this.getCount())
            );
         }
      }
   }

   @Subscribe
   public final void onKeyPressedEvent(KeyPressedEvent keyPressedEvent) {
      if (this.getBuilderSession() != null && !this.hasState() && this.isCount(keyPressedEvent.getKey().getValue())) {
         keyPressedEvent.cancel();
      }
   }

   public final HudPanelEntry getHudPanel() {
      return hudPanel;
   }

   public final boolean isText(String str) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 == null) {
         return false;
      } else {
         RouteDraft routeDraft = builderSession2;
         if (Objects.equals(str, routeDraft.getName())) {
            return true;
         } else if (!StringsKt.isBlank(str) && !this.isTextPrimary(str)) {
            invokeWithDefaults(
               this, RouteDraft.copyWithDefaults(routeDraft, str, null, null, null, null, null, null, 126, null), "Rename to " + str, 0, 4, null
            );
            return true;
         } else {
            NebulaChatLogger.processTextSecondary(
               "Route Editor", StringsKt.isBlank(str) ? "The route needs a name." : "A route named \"" + str + "\" already exists."
            );
            return false;
         }
      }
   }

   public static void invokeWithDefaults(RouteEditorFeature panelKeyFeature, String str, long longVal, int idx, Object obj) {
      if ((idx & 2) != 0) {
         longVal = 1200L;
      }

      panelKeyFeature.processText(str, longVal);
   }

   public final void applyText(String str) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         if (!Objects.equals(str, routeDraft.getWarpCommand())) {
            invokeWithDefaults(
               this, RouteDraft.copyWithDefaults(routeDraft, null, null, null, str, null, null, null, 119, null), "Set the warp command", 0, 4, null
            );
         }
      }
   }

   public final boolean isState() {
      return !Objects.equals(this.getBuilderSession(), this.resolveBuilderSession());
   }

   void updateBuilderSession(RouteDraft routeDraft) {
      MutableState state = uiState;
      state.setValue(routeDraft);
   }


   public final String getText() {
      State state = secondaryUiState;
      return (String)state.getValue();
   }

   public static void invokeWithDefaults(RouteEditorFeature panelKeyFeature, int idx, int index, Object obj) {
      if ((index & 1) != 0) {
         idx = -1;
      }

      panelKeyFeature.applyCountFallback(idx);
   }

   @Subscribe
   public final void onRender2DEvent(Render2DEvent render2DEvent) {
      if (this.getBuilderSession() != null && !this.hasState()) {
         Pair pair = this.resolvePair();
         if (pair != null) {
            Pair pair2 = pair;
            String str = (String)pair2.component1();
            Color color = (Color)pair2.component2();
            render2DEvent.getDrawContext()
               .centeredText(MinecraftAccessor.getInstance().font, str, render2DEvent.getScreenWidth() / 2, render2DEvent.getScreenHeight() / 2 + 12, color.getRGB());
         }
      }
   }

   public final Color resolveAccentColor(RouteEditorFeature.Mode mode) {
      RouteBuilderCommand.Mode nestedState2 = mode.getNestedState();
      return (nestedState2 == null ? -1 : RouteEditorFeature.StateData.SECONDARY_COUNT_ARRAY[nestedState2.ordinal()]) == -1
         ? (mode == RouteEditorFeature.Mode.Anchor ? RouteRenderingFeature.INSTANCE.getAnchorColor() : RouteRenderingFeature.INSTANCE.getTreeCenterColor())
         : RouteRenderingFeature.INSTANCE.resolveAccentColor(nestedState2);
   }

   public static final boolean isStatePrimary() {
      return true;
   }

   void processCount(int idx) {
      MutableIntState intState = counterState;
      intState.setIntValue(idx);
   }

   void updateState(RouteEditorFeature.Mode mode) {
      MutableState state = primaryUiState;
      state.setValue(mode);
   }

   public final void processRedo() {
      this.processPendingQueue(primaryPendingQueue, pendingQueue, "Redo");
   }

   void updateText(String str) {
      MutableState state = secondaryUiState;
      state.setValue(str);
   }

   public final void applyEnabled(boolean flag) {
      List items2 = this.getItems();
      int idx = items2.indexOf(this.getState()) + (flag ? 1 : -1);
      int count2 = items2.size();
      int index = idx % count2;
      this.updateState((RouteEditorFeature.Mode)items2.get(index + (count2 & ((index ^ count2) & (index | -index)) >> 31)));
   }

   public final boolean getShowShortcuts() {
      return (Boolean)showShortcutsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   boolean hasBlockPos(BlockPos pos) {
        return RouteEditorTasks.hasBlockPos(this, pos);
    }

   @JvmStatic
   public static final boolean isCount(int idx, int index) {
      RouteDraft builderSession2 = INSTANCE.getBuilderSession();
      if (builderSession2 == null) {
         return false;
      } else {
         RouteDraft routeDraft = builderSession2;
         if (idx == 256 && index == 1 && MinecraftAccessor.getInstance().gui.screen() == null) {
            long nowMs = System.currentTimeMillis();
            if (INSTANCE.isState() && nowMs > primaryTimestamp) {
               primaryTimestamp = nowMs + 2500L;
               INSTANCE.processText("Esc again to discard your changes", 2500L);
               return true;
            } else {
               if (INSTANCE.isState()) {
                  NebulaChatLogger.processTextPrimary("Route Editor", "Discarded the changes to \"" + routeDraft.getName() + "\".");
               }

               INSTANCE.openTarget();
               return true;
            }
         } else {
            return false;
         }
      }
   }

   public final boolean isStateSecondary() {
      State state = fallbackUiState;
      return (Boolean)state.getValue();
   }

   public final List resolveItems(RouteBuilderCommand.PrimaryMode primaryMode) {
      Iterable entries = RouteEditorFeature.Mode.getEntries();
      Collection list = new ArrayList();

      for (Object item : entries) {
         RouteEditorFeature.Mode mode = (RouteEditorFeature.Mode)item;

         if (switch (RouteEditorFeature.StateData.PRIMARY_COUNT_ARRAY[mode.ordinal()]) {
            case 1 -> primaryMode == RouteBuilderCommand.PrimaryMode.Mining;
            case 2 -> primaryMode == RouteBuilderCommand.PrimaryMode.Foraging;
            default -> true;
         }) {
            list.add(item);
         }
      }

      return (List)list;
   }


   public final void setShowShortcuts(boolean flag) {
      showShortcutsSetting.setValueDelegate(this, DELEGATED_PROPERTIES[1], Boolean.valueOf(flag));
   }



   public final void applyCountPrimary(int idx) {
      RouteEditorFeature.Mode orNull = (RouteEditorFeature.Mode)CollectionsKt.getOrNull(this.getItems(), idx);
      if (orNull != null) {
         RouteEditorFeature.Mode mode = orNull;
         INSTANCE.updateState(mode);
      }
   }

   void processBlockPos(BlockPos pos) {
        RouteEditorTasks.processBlockPos(this, pos);
    }

   public final void processUndo() {
      this.processPendingQueue(pendingQueue, primaryPendingQueue, "Undo");
   }

   public final Map getLookupMap() {
      State state = alternateUiState;
      return (Map)state.getValue();
   }

   public final void applyCountSecondary(int idx) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         this.processCount(RangesKt.coerceIn(idx, -1, CollectionsKt.getLastIndex(routeDraft.getWaypoints())));
      }
   }

   public final void applyCountAlternate(int idx) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         if (idx < CollectionsKt.getLastIndex(routeDraft.getWaypoints())) {
            this.processBuilderSession(
               routeDraft.swapWaypoints(idx, idx + 1),
               "Move #" + (idx + 1) + " down",
               this.getCount() == idx ? idx + 1 : (this.getCount() == idx + 1 ? idx : this.getCount())
            );
         }
      }
   }

   void processBuilderSession(RouteDraft routeDraft, String str, int idx) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft2 = builderSession2;
         pendingQueue.addLast(new RouteEditorFeature.Step(routeDraft2, this.getCount(), str));
         if (pendingQueue.size() > 50) {
            pendingQueue.removeFirst();
         }

         primaryPendingQueue.clear();
         this.updateBuilderSession(routeDraft);
         this.processCount(RangesKt.coerceIn(idx, -1, CollectionsKt.getLastIndex(routeDraft.getWaypoints())));
         primaryTimestamp = 0L;
         this.processTargetPrimary();
      }
   }

   public final void processCountPrimary(int idx, BlockPos pos) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         List list = (List)routeDraft.getAnchors().get(idx);
         if (list == null) {
            list = CollectionsKt.emptyList();
         }

         List list2 = list;
         if (!list2.contains(pos)) {
            invokeWithDefaults(
               this,
               RouteDraft.copyWithDefaults(
                  routeDraft, null, null, null, null, null, MapsKt.plus(routeDraft.getAnchors(), TuplesKt.to(idx, CollectionsKt.plus(list2, pos))), null, 95, null
               ),
               "Add an anchor to #" + (idx + 1),
               0,
               4,
               null
            );
         }
      }
   }

   void processText(String str, long longVal) {
      statusOverlayText = str;
      timestamp = System.currentTimeMillis() + longVal;
   }

   public final boolean isCount(int idx) {
      int[] idxs = new int[]{341, 345};
      boolean isInt = this.isInt(idxs);
      if (isInt && idx == 90) {
         this.processUndo();
      } else if (isInt && idx == 89) {
         this.processRedo();
      } else if (isInt && idx == 83) {
         this.processTargetAlternate();
      } else if (idx == 261) {
         this.processTarget();
      } else if (idx == 91) {
         this.applyCountSecondary(this.getCount() - 1);
      } else {
         if (idx != 93) {
            return false;
         }

         this.applyCountSecondary(this.getCount() + 1);
      }

      return true;
   }

   public final void applyCountFallback(int idx) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         if (RouteExecutor.INSTANCE.isRunning()) {
            RouteExecutor.INSTANCE.stopTask();
         } else if (routeDraft.getWaypoints().isEmpty()) {
            NebulaChatLogger.processTextSecondary("Route Editor", "Add a waypoint first.");
         } else {
            if (this.isStateSecondary()) {
               MinecraftAccessor.getInstance().gui.setScreen(null);
            }

            RouteExecutor.INSTANCE.processTarget();
            if (idx < 0) {
               RouteExecutor.INSTANCE
                  .processTarget(
                     routeDraft.toRoute(),
                     new RouteExecutor.RouteExecutorSettings(false, false, false, false, false, false, null, null, null, null, null, 0.0, null, null, 16383, null)
                  );
            } else {
               RouteExecutor.INSTANCE
                  .processTarget(
                     new SimpleRoute(routeDraft.getName(), CollectionsKt.drop(routeDraft.getWaypoints(), idx)),
                     new RouteExecutor.RouteExecutorSettings(false)
                  );
            }
         }
      }
   }

   void processTarget() {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         List waypoints = builderSession2.getWaypoints();
         if (waypoints != null) {
            RouteWaypoint orNull = (RouteWaypoint)CollectionsKt.getOrNull(waypoints, this.getCount());
            if (orNull != null) {
               RouteWaypoint routeWaypoint = orNull;
               invokeWithDefaults(this, "Removed " + RouteWaypointTemplates.resolveWalk(RouteWaypointTemplates.resolveWaypointNode(routeWaypoint)) + " #" + (this.getCount() + 1), 0L, 2, null);
               this.applyCountExtended(this.getCount());
               return;
            }
         }
      }
   }

   public final List getItems() {
      RouteDraft builderSession2 = this.getBuilderSession();
      return this.resolveItems(builderSession2 != null ? builderSession2.getType() : null);
   }

   public static void invokeWithDefaults(RouteEditorFeature panelKeyFeature, RouteDraft routeDraft, String str, int idx, int index, Object obj) {
      if ((index & 4) != 0) {
         idx = panelKeyFeature.getCount();
      }

      panelKeyFeature.processBuilderSession(routeDraft, str, idx);
   }

   public static final boolean isStateAlternate() {
      return true;
   }

   void processTargetPrimary() {
      RouteEditorFeature.Step step = (RouteEditorFeature.Step)pendingQueue.lastOrNull();
      this.updateText(step != null ? step.getLabel() : null);
   }

   Integer resolveIndex(BlockPos pos) {
      Object builderSession2 = this.getBuilderSession();
      if (builderSession2 == null) {
         return null;
      } else {
         RouteDraft routeDraft = ((RouteDraft) builderSession2);
         if (routeDraft.getType() != RouteBuilderCommand.PrimaryMode.Foraging) {
            return null;
         } else {
            Iterable entries = routeDraft.getTreeCenters().entrySet();
            Iterator it = entries.iterator();

            builderSession2 = null;
            while (it.hasNext()) {
                  Object obj = it.next();
                  Entry entry = (Entry)obj;
                  if (!Objects.equals(entry.getValue(), pos)) {
                     continue;
                  }

                  builderSession2 = obj;
                  break;
               }

            return (java.util.Map.Entry)(builderSession2) != null ? (Integer)((java.util.Map.Entry)(builderSession2)).getKey() : null;
         }
      }
   }

   void updateBuilderSessionPrimary(RouteDraft routeDraft) {
      MutableState state = extendedUiState;
      state.setValue(routeDraft);
   }

   void updateLookupMap(Map map) {
      MutableState state = alternateUiState;
      state.setValue(map);
   }


   boolean hasState() {
      return RouteExecutor.INSTANCE.isRunning() || MacroLifecycleManager.INSTANCE.getActiveMacro() != null;
   }

   public final void logRouteEditor(RouteBuilderCommand.PrimaryMode primaryMode, String str) {
      if (RouteRegistry.INSTANCE.getText(str) != null) {
         NebulaChatLogger.processTextSecondary("Route Editor", "Route \"" + str + "\" already exists. Edit it instead.");
      } else {
         invokeWithDefaultsAlt(this, new RouteDraft(str, primaryMode), null, null, 4, null);
      }
   }

   RouteEditorFeature.Aim resolveTarget() {
      BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
         RaycastUtil.INSTANCE,
         MinecraftAccessor.getPlayer().getEyePosition(),
         Rotation.COMPANION.getRotationSecondary(),
         100.0,
         true,
         false,
         false,
         false,
         null,
         240,
         null
      );
      return blockHitResult.getType() == Type.MISS
         ? null
         : new RouteEditorFeature.Aim(
            blockHitResult.getBlockPos(), this.getState() == RouteEditorFeature.Mode.Etherwarp ? RaycastUtil.INSTANCE.isValidEtherwarpTarget(blockHitResult.getBlockPos()) : null
         );
   }

   @Override
   public SettingCategory getSettingCategory() {
      return routeEditorCategory;
   }


   @Subscribe
   public final void onStartAttack(ClickInteractionEvent.StartAttack startAttack) {
      if (this.getBuilderSession() != null && !this.hasState()) {
         RouteEditorFeature.Aim aim = this.resolveTarget();
         if (aim != null) {
            RouteEditorFeature.Aim aim2 = aim;
            startAttack.cancel();
            this.processBlockPos(aim2.getPos());
         }
      }
   }



   public final boolean isType(com.mojang.blaze3d.platform.InputConstants.Type type, int idx) {
      return this.getPanelKey().getKey().getType() == type && this.getPanelKey().getKey().getValue() == idx;
   }








   @Override
   public List getFeatureSettings() {
      return items;
   }

   public final void processTargetSecondary() {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         this.processBuilderSession(
            RouteDraft.copyWithDefaults(routeDraft, null, null, CollectionsKt.emptyList(), null, null, MapsKt.emptyMap(), MapsKt.emptyMap(), 27, null),
            "Clear the waypoints",
            -1
         );
      }
   }

   RouteDraft resolveBuilderSession() {
      State state = extendedUiState;
      return (RouteDraft)state.getValue();
   }

   void processPendingQueue(ArrayDeque arrayDeque, ArrayDeque arrayDeque2, String str) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         RouteEditorFeature.Step step = (RouteEditorFeature.Step)arrayDeque.removeLastOrNull();
         if (step == null) {
            invokeWithDefaults(this, "Nothing to " + str.toLowerCase(Locale.ROOT), 0L, 2, null);
         } else {
            RouteEditorFeature.Step step2 = step;
            arrayDeque2.addLast(new RouteEditorFeature.Step(routeDraft, this.getCount(), step2.getLabel()));
            this.updateBuilderSession(step2.getDraft());
            this.processCount(step2.getSelected());
            if (!this.getItems().contains(this.getState())) {
               this.updateState(RouteEditorFeature.Mode.Walk);
            }

            this.processTargetPrimary();
            invokeWithDefaults(this, str + ": " + step2.getLabel(), 0L, 2, null);
         }
      }
   }

   public final void processCountSecondary(int idx, BlockPos pos) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         if (!Objects.equals(routeDraft.getTreeCenters().get(idx), pos)) {
            invokeWithDefaults(
               this,
               RouteDraft.copyWithDefaults(
                  routeDraft,
                  null,
                  null,
                  null,
                  null,
                  null,
                  null,
                  pos == null ? MapsKt.minus(routeDraft.getTreeCenters(), Integer.valueOf(idx)) : MapsKt.plus(routeDraft.getTreeCenters(), TuplesKt.to(idx, pos)),
                  63,
                  null
               ),
               pos == null ? "Remove the tree of #" + (idx + 1) : "Set the tree of #" + (idx + 1),
               0,
               4,
               null
            );
         }
      }
   }

   public final void applyCountExtended(int idx) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         RouteWaypoint orNull = (RouteWaypoint)CollectionsKt.getOrNull(routeDraft.getWaypoints(), idx);
         if (orNull != null) {
            RouteWaypoint routeWaypoint = orNull;
            this.processBuilderSession(
               routeDraft.removeWaypoint(idx),
               "Remove " + RouteWaypointTemplates.resolveWalk(RouteWaypointTemplates.resolveWaypointNode(routeWaypoint)) + " #" + (idx + 1),
               this.getCount() >= idx ? this.getCount() - 1 : this.getCount()
            );
         }
      }
   }

   public final boolean isStateFallback() {
      return switch (RouteEditorFeature.StateData.COUNT_ARRAY[this.getPanelKey().getKey().getType().ordinal()]) {
         case 1 -> {
            int[] idxs = new int[]{this.getPanelKey().getKey().getValue()};
            yield this.isInt(idxs);
         }
         case 2 -> GLFW.glfwGetMouseButton(MinecraftAccessor.getInstance().getWindow().handle(), this.getPanelKey().getKey().getValue()) == 1;
         default -> false;
      };
   }

   public static final boolean hasStatePrimary() {
      return INSTANCE.getBuilderSession() != null;
   }

   public final void processBuilderSession(RouteDraft routeDraft, Function1 callback) {
      this.processBuilderSessionAlt(routeDraft, null, callback);
   }

   public final RouteWaypoint resolveWaypointNode(RouteBuilderCommand.Mode mode, BlockPos pos) {
      return switch (RouteEditorFeature.StateData.SECONDARY_COUNT_ARRAY[mode.ordinal()]) {
         case 1 -> (RouteWaypoint)(new WalkWaypoint(pos));
         case 2 -> (RouteWaypoint)(new AotvWaypoint(pos));
         case 3 -> (RouteWaypoint)(new EtherwarpWaypoint(pos));
         case 4 -> (RouteWaypoint)(new WaitTimeWaypoint(pos, DurationKt.toDuration(1, DurationUnit.SECONDS), null));
         case 5 -> (RouteWaypoint)(new WaitForPositionWaypoint(pos, 5.0, DurationKt.toDuration(10, DurationUnit.SECONDS)));
         case 6 -> (RouteWaypoint)(new ItemPlaceWaypoint(pos, SkyBlockItemUtils.resolveText(MinecraftAccessor.getPlayer().getMainHandItem())));
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public final BlockPos getBlockPos() {
      RouteEditorFeature.Aim aim = this.resolveTarget();
      return aim != null ? aim.getPos() : null;
   }

   @Subscribe
   public final void onKeyStateEvent(KeyStateEvent keyStateEvent) {
      if (this.getBuilderSession() != null && keyStateEvent.isState() && keyStateEvent.getKey().getValue() == 83) {
         int[] idxs = new int[]{341, 345};
         if (this.isInt(idxs)) {
            keyStateEvent.cancel();
         }
      }
   }

   Integer resolveIndexPrimary(BlockPos pos) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 == null) {
         return null;
      } else {
         RouteDraft routeDraft = builderSession2;
         RouteWaypoint orNull = (RouteWaypoint)CollectionsKt.getOrNull(routeDraft.getWaypoints(), this.getCount());
         int idx;
         if (Objects.equals(orNull != null ? orNull.getPos() : null, pos)) {
            idx = this.getCount();
         } else {
            List waypoints = routeDraft.getWaypoints();
            ListIterator listIterator = waypoints.listIterator(waypoints.size());

            while (true) {
               if (!listIterator.hasPrevious()) {
                  idx = -1;
                  break;
               }

               RouteWaypoint routeWaypoint = (RouteWaypoint)listIterator.previous();
               if (Objects.equals(routeWaypoint.getPos(), pos)) {
                  idx = listIterator.nextIndex();
                  break;
               }
            }
         }

         int index = idx;
         Integer intVal = index;
         int index2 = intVal.intValue();
         return index2 >= 0 ? intVal : null;
      }
   }

   @Subscribe
   public final void onStartUseItem(ClickInteractionEvent.StartUseItem startUseItem) {
      if (this.getBuilderSession() != null && !this.hasState() && !MinecraftAccessor.getPlayer().isShiftKeyDown()) {
         if (secondaryEnabled) {
            startUseItem.cancel();
         } else if (!primaryEnabled) {
            RouteEditorFeature.Aim aim = this.resolveTarget();
            if (aim != null) {
               RouteEditorFeature.Aim aim2 = aim;
               if (this.hasBlockPos(aim2.getPos())) {
                  secondaryEnabled = true;
                  startUseItem.cancel();
               }
            }
         }
      }
   }

   public final void openTarget() {
      if (this.isStateSecondary()) {
         MinecraftAccessor.getInstance().gui.setScreen(null);
      }

      this.updateBuilderSession(null);
      this.updateBuilderSessionPrimary(null);
      activeRouteName = null;
      transformCallback = null;
      pendingQueue.clear();
      primaryPendingQueue.clear();
      this.processTargetPrimary();
      this.updateLookupMap(MapsKt.emptyMap());
   }

   public final void applyEnabledPrimary(boolean flag) {
      MutableState state = fallbackUiState;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   @Subscribe
   public final void onEnd(ClientTickEvent.End end) {
      primaryEnabled = MinecraftAccessor.getInstance().options.keyUse.isDown();
      if (!primaryEnabled) {
         secondaryEnabled = false;
      }
   }

   public final void logRouteEditor(NamedSettingOption namedSettingOption) {
      if (!(namedSettingOption instanceof RouteBase)) {
         NebulaChatLogger.processTextSecondary("Route Editor", "\"" + namedSettingOption.getDisplayName() + "\" is a multi route. Edit the routes inside it.");
      } else {
         invokeWithDefaultsAlt(this, RouteDraft.COMPANION.fromRoute((RouteBase)namedSettingOption), namedSettingOption.getDisplayName(), null, 4, null);
      }
   }

   public static void invokeWithDefaultsAlt(RouteEditorFeature panelKeyFeature, RouteDraft routeDraft, String str, Function1 callback, int idx, Object obj) {
      if ((idx & 4) != 0) {
         callback = null;
      }

      panelKeyFeature.processBuilderSessionAlt(routeDraft, str, callback);
   }

   public final void processTargetAlternate() {
        RouteEditorTasks.processTargetAlternate(this);
    }

   public final void applyWaypointNode(RouteWaypoint routeWaypoint) {
      this.processCount(this.getCount() + 1, routeWaypoint);
   }

   public final int getCount() {
      IntState intState = counterState;
      return intState.getIntValue();
   }

   public final String getTextPrimary() {
      return this.getPanelKey().getText();
   }

   void processCountPrimary(int idx) {
      MutableIntState intState = primaryCounterState;
      intState.setIntValue(idx);
   }

   public final void applyTimestamp(long longVal) {
      long timestampPrimary = HudLayoutRegistry.INSTANCE.getTimestampPrimary();
      if (!ComposeTextUnitReflectBridge.IntSize_equals_impl0(timestampPrimary, ComposeUnits.intSizeZero())) {
         int idx = (int)(longVal >> 32);
         int index = 0;
         float amount = Float.intBitsToFloat(idx);
         int index2 = (int)(timestampPrimary >> 32);
         long timestamp2 = hudPanel.getTimestamp();
         float amount2 = RangesKt.coerceIn(amount, 0.0F, (float)RangesKt.coerceAtLeast(index2 - (int)(timestamp2 >> 32), 0));
         index = (int)(longVal & 4294967295L);
         amount = Float.intBitsToFloat(index);
         index2 = (int)(timestampPrimary & 4294967295L);
         long timestamp3 = hudPanel.getTimestamp();
         float amount3 = RangesKt.coerceIn(amount, 0.0F, (float)RangesKt.coerceAtLeast(index2 - (int)(timestamp3 & 4294967295L), 0));
         HudPanelEntry hudPanelEntry = hudPanel;
         HudLayout state = hudPanel.getState();
         if (state == null) {
            state = new HudLayout(0.0F, 0.0F);
         }

         float amount4 = amount2 / (float)((int)(timestampPrimary >> 32));
         hudPanelEntry.updateState(
            HudLayout.copyWithDefaults(state, amount4, amount3 / (float)((int)(timestampPrimary & 4294967295L)), 0.0F, 0.0F, 0.0F, 0.0F, 0.0F, 112, null)
         );
      }
   }

   @Subscribe
   public final void onPickBlock(ClickInteractionEvent.PickBlock pickBlock) {
      if (this.getBuilderSession() != null && !this.hasState()) {
         pickBlock.cancel();
         this.applyEnabled(!MinecraftAccessor.getPlayer().isShiftKeyDown());
      }
   }

   boolean isInt(int... idxs) {
      int[] idxs2 = idxs;
      int idx = 0;
      int length = idxs.length;

      boolean flag;
      flag = false;
      for (; idx < length; idx++) {

         int index = idxs2[idx];
         if (GLFW.glfwGetKey(MinecraftAccessor.getInstance().getWindow().handle(), index) == 1) {
            flag = true;
            break;
         }

         }

      return flag;
   }

   public final void setEnabled(boolean flag) {
      enabled = flag;
   }

   public final void processCountPrimaryAlt(int idx, RouteWaypoint routeWaypoint) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         RouteWaypoint orNull = (RouteWaypoint)CollectionsKt.getOrNull(routeDraft.getWaypoints(), idx);
         if (orNull != null) {
            RouteWaypoint routeWaypoint2 = orNull;
            if (!Objects.equals(routeWaypoint2, routeWaypoint)) {
               String str = RouteWaypointTemplates.resolveWaypointNode(routeWaypoint2) != RouteWaypointTemplates.resolveWaypointNode(routeWaypoint)
                  ? "Make #" + (idx + 1) + " " + RouteWaypointTemplates.resolveWalk(RouteWaypointTemplates.resolveWaypointNode(routeWaypoint))
                  : (!Objects.equals(routeWaypoint2.getPos(), routeWaypoint.getPos()) ? "Move #" + (idx + 1) : "Edit #" + (idx + 1));
               invokeWithDefaults(this, routeDraft.replaceWaypoint(idx, routeWaypoint), str, 0, 4, null);
            }
         }
      }
   }

   public final boolean hasStateSecondary() {
      return transformCallback != null;
   }

   public final void applyTargetExtra(RouteBuilderCommand.PrimaryMode primaryMode) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         if (primaryMode != routeDraft.getType()) {
            invokeWithDefaults(
               this,
               RouteDraft.copyWithDefaults(routeDraft, null, primaryMode, null, null, null, null, null, 125, null),
               "Make it a " + primaryMode.name() + " route",
               0,
               4,
               null
            );
            if (!this.getItems().contains(this.getState())) {
               this.updateState(RouteEditorFeature.Mode.Walk);
            }
         }
      }
   }

   Integer resolveIndexSecondary(BlockPos pos) {
      Object builderSession2 = this.getBuilderSession();
      if (builderSession2 == null) {
         return null;
      } else {
         RouteDraft routeDraft = ((RouteDraft) builderSession2);
         if (routeDraft.getType() != RouteBuilderCommand.PrimaryMode.Mining) {
            return null;
         } else {
            Iterable iterable = CollectionsKt.plus(CollectionsKt.listOf(Integer.valueOf(this.getCount())), routeDraft.getAnchors().keySet());
            Iterator it = iterable.iterator();

            builderSession2 = null;
            while (it.hasNext()) {
                  Object obj = it.next();
                  int idx = ((Number)obj).intValue();
                  List list = (List)routeDraft.getAnchors().get(idx);
                  if (!(list != null) || (!list.contains(pos))) {
                     continue;
                  }

                  builderSession2 = obj;
                  break;
               }

            return (java.lang.Integer)(builderSession2);
         }
      }
   }

   public final boolean isEnabled() {
      return enabled;
   }

   Map resolveLookupMap(RouteDraft routeDraft) {
        return RouteEditorTasks.resolveLookupMap(this, routeDraft);
    }

   @Subscribe
   public final void onContinueAttack(ClickInteractionEvent.ContinueAttack continueAttack) {
      if (this.getBuilderSession() != null && !this.hasState()) {
         continueAttack.cancel();
      }
   }

   public final void processTargetFallback() {
      enabled = false;
      int countPrimary = this.getCountPrimary();
      this.processCountPrimary(countPrimary + 1);
   }

   public final RouteDraft getBuilderSession() {
      State state = uiState;
      return (RouteDraft)state.getValue();
   }

   public final void applyCountInternal(int idx) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         if (routeDraft.getAnchors().containsKey(idx)) {
            invokeWithDefaults(
               this,
               RouteDraft.copyWithDefaults(routeDraft, null, null, null, null, null, MapsKt.minus(routeDraft.getAnchors(), Integer.valueOf(idx)), null, 95, null),
               "Clear the anchors of #" + (idx + 1),
               0,
               4,
               null
            );
         }
      }
   }

   public final int getCountPrimary() {
      IntState intState = primaryCounterState;
      return intState.getIntValue();
   }


   public static final Unit resolveEnabled(boolean flag) {
      if (flag) {
         INSTANCE.resetState();
      }

      return Unit.INSTANCE;
   }

   void processBuilderSessionAlt(RouteDraft routeDraft, String str, Function1 callback) {
      RouteDraft builderSession2 = this.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft2 = INSTANCE.isState() ? builderSession2 : null;
         if (routeDraft2 != null) {
            NebulaChatLogger.processTextSecondary("Route Editor", "Save or close \"" + routeDraft2.getName() + "\" first.");
            return;
         }
      }

      RouteRenderingFeature.INSTANCE.setRouteData(null);
      this.updateBuilderSession(routeDraft);
      this.updateBuilderSessionPrimary(routeDraft);
      activeRouteName = str;
      transformCallback = callback;
      this.processCount(CollectionsKt.getLastIndex(routeDraft.getWaypoints()));
      if (!this.getItems().contains(this.getState())) {
         this.updateState(RouteEditorFeature.Mode.Walk);
      }

      pendingQueue.clear();
      primaryPendingQueue.clear();
      this.processTargetPrimary();
      builderSession = null;
      entryMap.clear();
      HudLayoutRegistry.INSTANCE.applyHudPanel(hudPanel);
      NebulaChatLogger.processText(
         "Route Editor",
         "Editing \""
            + routeDraft.getName()
            + "\". Left click a block to add a waypoint, right click one to remove it. Hold "
            + this.getTextPrimary()
            + " for the panel, Esc closes the editor."
      );
   }

   boolean isTextPrimary(String str) {
      NamedSettingOption text = RouteRegistry.INSTANCE.getText(str);
      return text != null && !Objects.equals(text.getDisplayName(), activeRouteName);
   }

   public final boolean isDistance(double doubleVal, double doubleVal2) {
      int guiScale = MinecraftAccessor.getInstance().getWindow().getGuiScale();
      if (!MinecraftAccessor.getInstance().gui.hud.isHidden() && HudLayoutRegistry.INSTANCE.isHudPanel(hudPanel)) {
         Rect rect = HudLayoutRegistry.INSTANCE.resolveBoundsRect(hudPanel);
         boolean flag;
         if (rect != null) {
            float amount = (float)(doubleVal * (double)guiScale);
            float amount2 = (float)(doubleVal2 * (double)guiScale);
            long val = (long)Float.floatToRawIntBits(amount);
            long val2 = (long)Float.floatToRawIntBits(amount2);
            flag = ComposeUnits.rectContains(rect, ComposeUnits.offset(val << 32 | val2 & 4294967295L));
         } else {
            flag = false;
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   public static final class Aim {
      public final BlockPos pos;
      public final Boolean canLand;

      public final BlockPos getPos() {
         return this.pos;
      }

      public Aim(BlockPos pos2, Boolean canLand2) {
         this.pos = pos2;
         this.canLand = canLand2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RouteEditorFeature.Aim)) {
            return false;
         } else {
            RouteEditorFeature.Aim aim = (RouteEditorFeature.Aim)other;
            return (Objects.equals(this.pos, aim.pos)) && (Objects.equals(this.canLand, aim.canLand));
         }
      }

      @Override
      public String toString() {
         return "Aim(pos=" + this.pos + ", canLand=" + this.canLand + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.pos.hashCode();
         return idx * 31 + (this.canLand == null ? 0 : this.canLand.hashCode());
      }

      public final Boolean canLand() {
         return this.canLand;
      }
   }

   public static final class StateData {
      public static final int[] COUNT_ARRAY;
      public static final int[] PRIMARY_COUNT_ARRAY;
      public static final int[] SECONDARY_COUNT_ARRAY;

      static {
         int[] idxs = new int[com.mojang.blaze3d.platform.InputConstants.Type.values().length];

         try {
            idxs[com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM.ordinal()] = 1;
         } catch (NoSuchFieldError ex) {
         }

         try {
            idxs[com.mojang.blaze3d.platform.InputConstants.Type.MOUSE.ordinal()] = 2;
         } catch (NoSuchFieldError ex2) {
         }

         COUNT_ARRAY = idxs;
         idxs = new int[RouteEditorFeature.Mode.values().length];

         try {
            idxs[RouteEditorFeature.Mode.Anchor.ordinal()] = 1;
         } catch (NoSuchFieldError ex3) {
         }

         try {
            idxs[RouteEditorFeature.Mode.TreeCenter.ordinal()] = 2;
         } catch (NoSuchFieldError ex4) {
         }

         PRIMARY_COUNT_ARRAY = idxs;
         idxs = new int[RouteBuilderCommand.Mode.values().length];

         try {
            idxs[RouteBuilderCommand.Mode.Walk.ordinal()] = 1;
         } catch (NoSuchFieldError ex5) {
         }

         try {
            idxs[RouteBuilderCommand.Mode.Aotv.ordinal()] = 2;
         } catch (NoSuchFieldError ex6) {
         }

         try {
            idxs[RouteBuilderCommand.Mode.Etherwarp.ordinal()] = 3;
         } catch (NoSuchFieldError ex7) {
         }

         try {
            idxs[RouteBuilderCommand.Mode.WaitTime.ordinal()] = 4;
         } catch (NoSuchFieldError ex8) {
         }

         try {
            idxs[RouteBuilderCommand.Mode.WaitForPosition.ordinal()] = 5;
         } catch (NoSuchFieldError ex9) {
         }

         try {
            idxs[RouteBuilderCommand.Mode.ItemPlace.ordinal()] = 6;
         } catch (NoSuchFieldError ex10) {
         }

         SECONDARY_COUNT_ARRAY = idxs;
      }
   }

   public static enum Mode {
      Walk("Walk", RouteBuilderCommand.Mode.Walk),
      Aotv("AOTV", RouteBuilderCommand.Mode.Aotv),
      Etherwarp("Etherwarp", RouteBuilderCommand.Mode.Etherwarp),
      ItemPlace("Item", RouteBuilderCommand.Mode.ItemPlace),
      WaitTime("Wait", RouteBuilderCommand.Mode.WaitTime),
      WaitForPosition("Wait Pos", RouteBuilderCommand.Mode.WaitForPosition),
      Anchor("Anchor", null),
      TreeCenter("Tree", null);

      public final String text;
      public final RouteBuilderCommand.Mode nestedState;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());


      private Mode(String text2, RouteBuilderCommand.Mode nestedState2) {
         this.text = text2;
         this.nestedState = nestedState2;
      }

      public static EnumEntries getEntries() {
         return ENTRIES;
      }

      public final String getText() {
         return this.text;
      }

      public final RouteBuilderCommand.Mode getNestedState() {
         return this.nestedState;
      }
   }

   public static final class Step {
      public final RouteDraft draft;
      public final int selected;
      public final String label;

      public Step(RouteDraft draft2, int selected2, String label2) {
         this.draft = draft2;
         this.selected = selected2;
         this.label = label2;
      }

      public final RouteDraft getDraft() {
         return this.draft;
      }

      public final int getSelected() {
         return this.selected;
      }

      public final String getLabel() {
         return this.label;
      }

      @Override
      public String toString() {
         String label2 = this.label;
         int selected2 = this.selected;
         RouteDraft draft2 = this.draft;
         return "Step(draft=" + draft2 + ", selected=" + selected2 + ", label=" + label2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.draft.hashCode();
         idx = idx * 31 + Integer.hashCode(this.selected);
         return idx * 31 + this.label.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof RouteEditorFeature.Step)) {
            return false;
         } else {
            RouteEditorFeature.Step step = (RouteEditorFeature.Step)other;
            if (!Objects.equals(this.draft, step.draft)) {
               return false;
            } else {
               return !(this.selected != step.selected) && (Objects.equals(this.label, step.label));
            }
         }
      }
   }

   public final static class RouteEditorRootComposable {
      public static final RouteEditorFeature.RouteEditorRootComposable INSTANCE = new RouteEditorFeature.RouteEditorRootComposable();
      public static Function2 composableLambda = ComposableLambdaKt.composableLambdaInstance(-1547955963, false, ((kotlin.jvm.functions.Function2) (composer, number) -> RouteEditorFeature.RouteEditorRootComposable.renderContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public final Function2 getComposableLambda() {
         return composableLambda;
      }

      public static final Unit renderContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            RouteEditorOverlayUi.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }
   }

   public final static class RouteEditorScreen extends Screen {
      public final long timestamp = System.currentTimeMillis();
      public boolean enabled = RouteEditorFeature.INSTANCE.isStateFallback();
      public final ComposeOverlayWidget composeWidget = new ComposeOverlayWidget(
         this.title, ((kotlin.jvm.functions.Function0) RouteEditorFeature.RouteEditorScreen::resolveComposeScene), ((kotlin.jvm.functions.Function2) (_a0, _a1) -> ((RouteEditorFeature)(RouteEditorFeature.INSTANCE)).isDistance(KotlinReflectBridge.unboxDouble(_a0), KotlinReflectBridge.unboxDouble(_a1)))
      );
      public final ComposeInputBridge editorState = new ComposeInputBridge(((kotlin.jvm.functions.Function0) RouteEditorFeature.RouteEditorScreen::resolveComposeScenePrimary));

      public RouteEditorScreen() {
         super(Component.literal("Route Editor"));
      }

      @Override
      public void init() {
         this.addRenderableWidget(this.composeWidget);
      }

      @Override
      public void added() {
         super.added();
         RouteEditorFeature.INSTANCE.applyEnabledPrimary(true);
      }

      @Override
      public void removed() {
         this.composeWidget.closeComposeScene();
         RouteEditorFeature.INSTANCE.processTargetFallback();
         RouteEditorFeature.INSTANCE.applyEnabledPrimary(false);
         super.removed();
      }

      @Override
      public boolean isPauseScreen() {
         return false;
      }

      @Override
      public void extractBackground(GuiGraphicsExtractor graphics, int idx, int index, float floatVal) {
      }

      @Override
      public boolean mouseClicked(MouseButtonEvent mouseButtonEvent, boolean flag) {
         if (RouteEditorFeature.INSTANCE.isType(com.mojang.blaze3d.platform.InputConstants.Type.MOUSE, mouseButtonEvent.button())) {
            return this.isState();
         } else if (super.mouseClicked(mouseButtonEvent, flag)) {
            return true;
         } else {
            RouteEditorFeature.INSTANCE.processTargetFallback();
            return true;
         }
      }

      @Override
      public boolean mouseReleased(MouseButtonEvent mouseButtonEvent) {
         return RouteEditorFeature.INSTANCE.isType(com.mojang.blaze3d.platform.InputConstants.Type.MOUSE, mouseButtonEvent.button()) && this.enabled
            ? this.isStatePrimary()
            : super.mouseReleased(mouseButtonEvent);
      }

      @Override
      public boolean mouseScrolled(double doubleVal, double doubleVal2, double doubleVal3, double doubleVal4) {
         if (super.mouseScrolled(doubleVal, doubleVal2, doubleVal3, doubleVal4)) {
            return true;
         } else {
            RouteEditorFeature.INSTANCE.applyEnabled(doubleVal4 < 0.0);
            return true;
         }
      }

      @Override
      public boolean keyPressed(KeyEvent keyEvent) {
         if (RouteEditorFeature.INSTANCE.isEnabled()) {
            if (keyEvent.key() == 256) {
               RouteEditorFeature.INSTANCE.processTargetFallback();
            } else {
               this.editorState.onKeyPressed(keyEvent);
            }

            return true;
         } else if (RouteEditorFeature.INSTANCE.isType(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, keyEvent.key())) {
            return this.isState();
         } else {
            int idx = keyEvent.key();
            if ((49 <= idx) && (idx < 58)) {
               RouteEditorFeature.INSTANCE.applyCountPrimary(keyEvent.key() - 49);
               return true;
            } else {
               return RouteEditorFeature.INSTANCE.isCount(keyEvent.key()) || super.keyPressed(keyEvent);
            }
         }
      }

      @Override
      public boolean keyReleased(KeyEvent keyEvent) {
         if (RouteEditorFeature.INSTANCE.isType(com.mojang.blaze3d.platform.InputConstants.Type.KEYSYM, keyEvent.key()) && this.enabled) {
            return this.isStatePrimary();
         } else {
            if (RouteEditorFeature.INSTANCE.isEnabled()) {
               this.editorState.onKeyReleased(keyEvent);
            }

            return true;
         }
      }

      private boolean isState() {
         if (!this.enabled) {
            this.onClose();
         }

         return true;
      }

      private boolean isStatePrimary() {
         this.enabled = false;
         if (!RouteEditorFeature.INSTANCE.isEnabled() && System.currentTimeMillis() - this.timestamp > 250L) {
            this.onClose();
         }

         return true;
      }

      @Override
      public boolean charTyped(CharacterEvent characterEvent) {
         if (RouteEditorFeature.INSTANCE.isEnabled()) {
            this.editorState.onCharTyped(characterEvent);
         }

         return true;
      }

      public static final ComposeScene resolveComposeScene() {
         return HudOverlayRenderer.INSTANCE.getOrCreateScene();
      }

      public static final ComposeScene resolveComposeScenePrimary() {
         return HudOverlayRenderer.INSTANCE.getOrCreateScene();
      }


   }
}
