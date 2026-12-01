package zip.nebula.client.feature.routes.editor;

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

/** Extracted helper routines for {@link RouteEditorFeature}. */
final class RouteEditorTasks {
    private RouteEditorTasks() {}

    static void onRender3DEvent(RouteEditorFeature self, Render3DEvent render3DEvent) {
      RouteDraft builderSession2 = self.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         RouteRenderingFeature.INSTANCE.processWorldRenderer(render3DEvent, routeDraft.toRoute(), true);

         for (Entry entry : ((Iterable<java.util.Map.Entry>)(self.getLookupMap().entrySet()))) {
            int idx = ((Number)entry.getKey()).intValue();
            int index = ((Number)entry.getValue()).intValue();
            RouteWaypoint orNull = (RouteWaypoint)CollectionsKt.getOrNull(routeDraft.getWaypoints(), idx);
            if (orNull != null) {
               RouteWaypoint routeWaypoint = orNull;
               WorldRender3D.INSTANCE
                  .handleRenderDEvent(render3DEvent, new AABB(routeWaypoint.getPos()).inflate(0.05), new Color(0, 0, 0, 0), RouteEditorFeature.accentColor, 2.0, false, false);
               RouteWaypoint orNull2 = (RouteWaypoint)CollectionsKt.getOrNull(routeDraft.getWaypoints(), index);
               if (orNull2 != null) {
                  RouteWaypoint routeWaypoint2 = orNull2;
                  WorldRender3D.INSTANCE
                     .handleRenderDEventExtra(
                        render3DEvent,
                        WorldUtils.topCenterOf(routeWaypoint2.getPos()),
                        WorldUtils.topCenterOf(routeWaypoint.getPos()),
                        RouteEditorFeature.accentColor,
                        2.0,
                        false
                     );
               }
            }
         }

         RouteWaypoint orNull3 = (RouteWaypoint)CollectionsKt.getOrNull(routeDraft.getWaypoints(), self.getCount());
         if (orNull3 != null) {
            WorldRender3D.INSTANCE
               .handleRenderDEvent(render3DEvent, new AABB(orNull3.getPos()).inflate(0.03), new Color(255, 255, 255, 30), Color.WHITE, 2.0, false, false);
         }

         RouteEditorFeature.nestedState = self.hasState() ? null : self.resolveTarget();
         if (RouteEditorFeature.nestedState != null) {
            RouteEditorFeature.Aim aim = RouteEditorFeature.nestedState;
            boolean flag = !MinecraftAccessor.getPlayer().isShiftKeyDown() && self.resolveIndexPrimary(aim.getPos()) != null;
            if (!flag && self.resolveIndexSecondary(aim.getPos()) == null && self.resolveIndex(aim.getPos()) == null) {
               Color color = Objects.equals(aim.canLand(), false) ? RouteEditorFeature.accentColor : self.resolveAccentColor(self.getState());
               WorldRender3D.INSTANCE
                  .handleRenderDEvent(render3DEvent, new AABB(aim.getPos()), ColorUtil.withAlpha(color, 45), color, 1.5, false, false);
               if (self.getState().getNestedState() == null) {
                  if (orNull3 != null) {
                     WorldRender3D.handleWorldRenderAlt(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        WorldUtils.topCenterOf(orNull3.getPos()),
                        WorldUtils.centerOf(aim.getPos()),
                        ColorUtil.withAlpha(color, 150),
                        0.0,
                        false,
                        8,
                        null
                     );
                  }
               } else {
                  RouteWaypoint[] routeWaypoints = new RouteWaypoint[]{
                     orNull3, (RouteWaypoint)CollectionsKt.getOrNull(routeDraft.getWaypoints(), self.getCount() + 1)
                  };
                  Iterable iterable = CollectionsKt.listOfNotNull(routeWaypoints);

                  for (Object item : iterable) {
                     RouteWaypoint routeWaypoint3 = (RouteWaypoint)item;
                     WorldRender3D.handleWorldRenderAlt(
                        WorldRender3D.INSTANCE,
                        render3DEvent,
                        WorldUtils.topCenterOf(routeWaypoint3.getPos()),
                        WorldUtils.topCenterOf(aim.getPos()),
                        ColorUtil.withAlpha(color, 150),
                        0.0,
                        false,
                        8,
                        null
                     );
                  }
               }
            } else {
               WorldRender3D.INSTANCE.handleRenderDEvent(render3DEvent, new AABB(aim.getPos()).inflate(0.06), new Color(0, 0, 0, 0), Color.WHITE, 1.0, false, false);
            }
         }
      }
   }

    static Pair resolvePair(RouteEditorFeature self) {
      RouteDraft builderSession2 = self.getBuilderSession();
      if (builderSession2 == null) {
         return null;
      } else {
         RouteDraft routeDraft = builderSession2;
         String str = RouteEditorFeature.statusOverlayText;
         if (str != null) {
            String text = System.currentTimeMillis() < RouteEditorFeature.timestamp ? str : null;
            if (text != null) {
               return TuplesKt.to(text, Color.WHITE);
            }
         }

         str = self.getCount() < 0 ? "at the start" : "after #" + (self.getCount() + 1);
         if (RouteEditorFeature.nestedState == null) {
            return TuplesKt.to(self.getState().getText() + " " + str, self.resolveAccentColor(self.getState()));
         } else {
            RouteEditorFeature.Aim aim = RouteEditorFeature.nestedState;
            Integer intVal = self.resolveIndexSecondary(aim.getPos());
            if (intVal != null) {
               int idx = intVal.intValue();
               return TuplesKt.to("Anchor of #" + (idx + 1), RouteRenderingFeature.INSTANCE.getAnchorColor());
            } else {
               intVal = self.resolveIndex(aim.getPos());
               if (intVal != null) {
                  int index = intVal.intValue();
                  return TuplesKt.to("Tree of #" + (index + 1), RouteRenderingFeature.INSTANCE.getTreeCenterColor());
               } else {
                  if (!MinecraftAccessor.getPlayer().isShiftKeyDown()) {
                     intVal = self.resolveIndexPrimary(aim.getPos());
                     if (intVal != null) {
                        int index2 = intVal.intValue();
                        Integer intVal2 = (Integer)RouteEditorFeature.INSTANCE.getLookupMap().get(index2);
                        return intVal2 != null
                           ? TuplesKt.to("#" + (index2 + 1) + " can't be warped to from #" + (intVal2 + 1), RouteEditorFeature.accentColor)
                           : TuplesKt.to(
                              "#" + (index2 + 1) + " " + RouteWaypointTemplates.resolveWalk(RouteWaypointTemplates.resolveWaypointNode((RouteWaypoint)routeDraft.getWaypoints().get(index2))),
                              Color.WHITE
                           );
                     }
                  }

                  if (Objects.equals(aim.canLand(), false)) {
                     return TuplesKt.to("Can't land here", RouteEditorFeature.accentColor);
                  } else if (self.getState().getNestedState() == null) {
                     return self.getCount() < 0
                        ? TuplesKt.to("Select a waypoint first", RouteEditorFeature.accentColor)
                        : TuplesKt.to(self.getState().getText() + " for #" + (self.getCount() + 1), self.resolveAccentColor(self.getState()));
                  } else {
                     return TuplesKt.to(self.getState().getText() + " " + str, self.resolveAccentColor(self.getState()));
                  }
               }
            }
         }
      }
   }

    static void processTargetAlternate(RouteEditorFeature self) {
      Object builderSession2 = self.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = ((RouteDraft) builderSession2);
         String str = routeDraft.validate();
         if (str != null) {
            NebulaChatLogger.processTextSecondary("Route Editor", str);
         } else {
            Function1 callback = RouteEditorFeature.transformCallback;
            if (callback != null) {
               callback.invoke(routeDraft.toRoute());
               NebulaChatLogger.processTextAlternate("Route Editor", "Saved \"" + routeDraft.getName() + "\".");
               RouteEditorFeature.INSTANCE.openTarget();
            } else if (self.isTextPrimary(routeDraft.getName())) {
               NebulaChatLogger.processTextSecondary("Route Editor", "A route named \"" + routeDraft.getName() + "\" already exists.");
            } else {
               if (RouteEditorFeature.activeRouteName != null) {
                  String text = RouteEditorFeature.activeRouteName;
                  String text2 = !Objects.equals(text, routeDraft.getName()) ? text : null;
                  if (text2 != null) {
                     String text3 = text2;
                     Iterable items2 = RouteRegistry.INSTANCE.getItems();
                     Iterator it = items2.iterator();

                     builderSession2 = null;
                     while (it.hasNext()) {

                        Object obj = it.next();
                        NamedSettingOption namedSettingOption = (NamedSettingOption)obj;
                        if (Objects.equals(namedSettingOption.getDisplayName(), text3)) {
                           builderSession2 = obj;
                           break;
                        }
                     }

                     Object namedSettingOption2 = (builderSession2);
                     if ((NamedSettingOption)(builderSession2) != null) {
                        NamedSettingOption namedSettingOption3 = ((NamedSettingOption) namedSettingOption2);
                        RouteRegistry.INSTANCE.deleteRouteDefinition(namedSettingOption3);
                     }
                  }
               }

               RouteRegistry.INSTANCE.saveRouteDefinition(routeDraft.toRoute());
               RouteRegistry.INSTANCE.initializeDefaultRoutes();
               RouteEditorFeature.activeRouteName = routeDraft.getName();
               self.updateBuilderSessionPrimary(routeDraft);
               RouteEditorFeature.invokeWithDefaults(self, "Saved", 0L, 2, null);
               NebulaChatLogger.processTextAlternate("Route Editor", "Saved \"" + routeDraft.getName() + "\".");
            }
         }
      }
   }

    static boolean hasBlockPos(RouteEditorFeature self, BlockPos pos) {
      Integer intVal = self.resolveIndexSecondary(pos);
      if (intVal != null) {
         int idx = intVal.intValue();
         RouteEditorFeature.INSTANCE.processCountAlt(idx, pos);
         RouteEditorFeature.invokeWithDefaults(RouteEditorFeature.INSTANCE, "Removed an anchor of #" + (idx + 1), 0L, 2, null);
         RouteEditorFeature.INSTANCE.clickFactor(0.8F);
         return true;
      } else {
         intVal = self.resolveIndex(pos);
         if (intVal != null) {
            int index = intVal.intValue();
            RouteEditorFeature.INSTANCE.processCountSecondary(index, null);
            RouteEditorFeature.invokeWithDefaults(RouteEditorFeature.INSTANCE, "Removed the tree of #" + (index + 1), 0L, 2, null);
            RouteEditorFeature.INSTANCE.clickFactor(0.8F);
            return true;
         } else {
            intVal = self.resolveIndexPrimary(pos);
            if (intVal == null) {
               return false;
            } else {
               int index2;
               String str;
               label34: {
                  index2 = intVal;
                  RouteDraft builderSession2 = self.getBuilderSession();
                  if (builderSession2 != null) {
                     List waypoints = builderSession2.getWaypoints();
                     if (waypoints != null) {
                        RouteWaypoint routeWaypoint = (RouteWaypoint)waypoints.get(index2);
                        if (routeWaypoint != null) {
                           RouteBuilderCommand.Mode mode = RouteWaypointTemplates.resolveWaypointNode(routeWaypoint);
                           if (mode != null) {
                              str = RouteWaypointTemplates.resolveWalk(mode);
                              break label34;
                           }
                        }
                     }
                  }

                  str = null;
               }

               RouteEditorFeature.invokeWithDefaults(self, "Removed " + str + " #" + (index2 + 1), 0L, 2, null);
               self.applyCountExtended(index2);
               self.clickFactor(0.8F);
               return true;
            }
         }
      }
   }

    static void processBlockPos(RouteEditorFeature self, BlockPos pos) {
      RouteDraft builderSession2 = self.getBuilderSession();
      if (builderSession2 != null) {
         RouteDraft routeDraft = builderSession2;
         Iterable indices = CollectionsKt.getIndices(routeDraft.getWaypoints());
         Collection list = new ArrayList();

         for (Object item : indices) {
            int idx = ((Number)item).intValue();
            if (Objects.equals(((RouteWaypoint)routeDraft.getWaypoints().get(idx)).getPos(), pos)) {
               list.add(item);
            }
         }

         List list2 = (List)list;
         if (!list2.isEmpty() && !MinecraftAccessor.getPlayer().isShiftKeyDown()) {
            int index = list2.indexOf(self.getCount());
            self.processCount(index > 0 ? ((Number)list2.get(index - 1)).intValue() : ((Number)CollectionsKt.last(list2)).intValue());
         } else {
            RouteBuilderCommand.Mode nestedState2 = self.getState().getNestedState();
            if (nestedState2 == null && self.getCount() < 0) {
               RouteEditorFeature.invokeWithDefaults(self, "Select a waypoint first", 0L, 2, null);
            } else {
               switch (RouteEditorFeature.StateData.PRIMARY_COUNT_ARRAY[self.getState().ordinal()]) {
                  case 1:
                     self.processCountPrimary(self.getCount(), pos);
                     break;
                  case 2:
                     self.processCountSecondary(self.getCount(), pos);
                     break;
                  default:
                     if (nestedState2 != null) {
                        RouteEditorFeature.INSTANCE.applyWaypointNode(RouteEditorFeature.INSTANCE.resolveWaypointNode(nestedState2, pos));
                     }
               }

               RouteEditorFeature.invokeWithDefaults(
                  self,
                  nestedState2 == null
                     ? self.getState().getText() + " for #" + (self.getCount() + 1)
                     : "Added " + self.getState().getText() + " #" + (self.getCount() + 1),
                  0L,
                  2,
                  null
               );
               self.clickFactor(1.5F);
            }
         }
      }
   }

    static Map resolveLookupMap(RouteEditorFeature self, RouteDraft routeDraft) {
      Map mapBuilder = MapsKt.createMapBuilder();
      Map map = mapBuilder;
      Iterator it = routeDraft.getWaypoints().iterator();
      int idx = 0;

      while (it.hasNext()) {
         int index = idx++;
         RouteWaypoint routeWaypoint = (RouteWaypoint)it.next();
         if (routeWaypoint instanceof EtherwarpWaypoint) {
            Iterable iterable = RangesKt.downTo(index - 1, 0);

            Object obj;
            label40: {
               for (Object item : iterable) {
                  int index2 = ((Number)item).intValue();
                  if (!(routeDraft.getWaypoints().get(index2) instanceof ItemPlaceWaypoint)) {
                     obj = (Integer)item;
                     break label40;
                  }
               }

               obj = null;
            }

            if (obj != null) {
               int index3 = ((Number)(obj)).intValue();
               if (Objects.equals(
                  RouteEditorFeature.INSTANCE.resolveActive(((RouteWaypoint)routeDraft.getWaypoints().get(index3)).getPos(), ((EtherwarpWaypoint)routeWaypoint).getPos()), false
               )) {
                  map.put(index, index3);
               }
            }
         }
      }

      return MapsKt.build(mapBuilder);
   }
}
