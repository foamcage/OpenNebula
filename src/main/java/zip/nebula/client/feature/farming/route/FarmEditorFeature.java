package zip.nebula.client.feature.farming.route;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.ListIterator;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Result;
import kotlin.Unit;
import kotlin.collections.ArrayDeque;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.Regex;
import kotlin.text.Regex.Companion;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent.ShowText;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
import zip.nebula.client.config.SettingsOwner;
import zip.nebula.client.config.setting.ActionSetting;
import zip.nebula.client.config.setting.BannerSetting;
import zip.nebula.client.config.setting.ColorSetting;
import zip.nebula.client.config.setting.DropdownSetting;
import zip.nebula.client.config.setting.ItemFilterSetting;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.farming.FarmingModule;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.ChatComponentBuilder;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.HoverEvent;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.farming.FarmingRouteStore;
import zip.nebula.client.feature.farming.GardenRouteAutoMapper;
import zip.nebula.client.feature.farming.macro.FarmingInput;
import zip.nebula.client.feature.farming.macro.FarmingToolCatalog;
import zip.nebula.client.feature.farming.macro.SkyblockCropType;
public final class FarmEditorFeature implements FeatureBase, SettingsOwner {
   public static final FarmEditorFeature INSTANCE = new FarmEditorFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final List items;
   public static final List itemsPrimary;
   public static final SettingCategory farmEditor;
   public static final ActionSetting context;
   public static final List itemsSecondary;
   public static final MutableState uiState;
   public static final MutableState uiStatePrimary;
   public static final MutableState uiStateSecondary;
   public static final MutableState uiStateFallback;
   public static final MutableState uiStateExtra;
   public static final MutableState uiStateAux;
   public static final ArrayDeque queue;
   public static Rotation rotation;
   public static final MutableState uiStateNext;
   public static final MutableState uiStateAlt;
   public static final MutableState uiStateActive;

   private void setUiStateSecondary(FarmingInput farmingInput) {
      MutableState state = uiStateSecondary;
      state.setValue(farmingInput);
   }

   public final FarmEditorFeature.Guide resolveGuideForFarmSetup(FarmSetup farmSetup) {
      if (farmSetup == null) {
         return new FarmEditorFeature.Guide(CollectionsKt.emptyList(), "No farm selected.", false);
      } else {
         boolean flag = farmSetup.getRewarp() != null || farmSetup.isSetupReady();
         FarmEditorFeature.Step[] steps = new FarmEditorFeature.Step[]{
            new FarmEditorFeature.Step("Crop", farmSetup.getFarmType() != null),
            new FarmEditorFeature.Step("Start", !farmSetup.getNodes().isEmpty()),
            new FarmEditorFeature.Step("Lanes", farmSetup.getNodes().size() >= 2),
            new FarmEditorFeature.Step("Finish", flag)
         };
         List list = CollectionsKt.listOf(steps);
         FarmingRouteSnapshot farmingRouteSnapshot = FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(farmSetup);
         String str = !this.isReadyAux()
            ? "Go to the Garden to edit this farm."
            : (
               farmSetup.getFarmType() == null
                  ? "Hold your farming tool or pick the crop below."
                  : (
                     farmSetup.getNodes().isEmpty()
                        ? "Stand at the farm's start, facing the crops. Pick the first lane's keys and press Set start here."
                        : (
                           !flag
                              ? "Press Auto-detect the rest, or add each turn yourself: pick the new keys and press Add lane change. At the end, set a warp point or close the loop on the start."
                              : (
                                 !farmingRouteSnapshot.isState()
                                    ? (String)CollectionsKt.first(farmingRouteSnapshot.getErrors())
                                    : "Ready! Start the macro from any node of this farm."
                              )
                        )
                  )
            );
         return new FarmEditorFeature.Guide(list, str, farmingRouteSnapshot.isState());
      }
   }

   public final void applyEnabled(boolean flag) {
      this.applyRatio(this.resolveRatioForItems(itemsPrimary, this.getRotation().getPitch(), flag));
   }

   public final void handleFarmEditor(FarmSetup farmSetup) {
      if (farmSetup.getNodes().isEmpty()) {
         NebulaChatLogger.processTextSecondary("Farm Editor", "'" + farmSetup.getName() + "' has no nodes to copy.");
      } else {
         this.setUiStateNext(new FarmEditorFeature.FarmCopy(farmSetup));
      }
   }

   public static final Result getResult() {
      return KotlinStdlib.resultBox(FarmingRouteStore.INSTANCE.computePayload(null));
   }

   public final void updateState() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntity(player);
         if (pos != null) {
            FarmingPosition farmingPosition = FarmRouteUtils.toRoutePos(pos);
            if (farmingPosition != null) {
               FarmingPosition farmingPosition2 = farmingPosition;
               FarmSetup farmSetup = this.getFarmSetup();
               if (Objects.equals(farmSetup != null ? farmSetup.getRewarp() : null, farmingPosition2)) {
                  this.resolveFarmSetupForLabelAlt("Warp point removed.", ((kotlin.jvm.functions.Function0) FarmEditorFeature::getResult));
               } else {
                  this.resolveFarmSetupForLabelAlt("Warp point set.", ((kotlin.jvm.functions.Function0) () -> FarmEditorFeature.computeResult(farmingPosition2)));
               }

               return;
            }
         }
      }
   }

   private void applyFarmSetup(FarmSetup farmSetup2) {
      SkyblockCropType farmType = farmSetup2.getFarmType();
      if (farmType != null) {
         String label = farmType.getLabel();
         if (label != null) {
            String str = FarmRouteUtils.slugifyName(label);
            Iterable entries = SkyblockCropType.getEntries();
            Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

            for (Object item : entries) {
               SkyblockCropType skyblockCropType = (SkyblockCropType)item;
               list.add(FarmRouteUtils.slugifyName(skyblockCropType.getLabel()));
            }

            List list2 = CollectionsKt.plus((List)list, "farm");
            if (!new Regex(
                  "("
                     + KotlinStringUtils.joinToString(list2, "|", ((kotlin.jvm.functions.Function1) (_a0) -> ((Companion)(Regex.Companion)).escape(((java.lang.String) _a0))))
                     + ")(-\\d+)?"
               )
               .matches(farmSetup2.getName())) {
               return;
            }

            if (new Regex(Regex.Companion.escape(str) + "(-\\d+)?").matches(farmSetup2.getName())) {
               return;
            }

            String text2 = FarmingRouteStore.INSTANCE.transformLabel(str);
            Object obj = FarmingRouteStore.INSTANCE.resolvePayloadForLabel(farmSetup2.getName(), text2);
            if (KotlinStdlib.resultIsSuccess(obj)) {
               FarmSetup farmSetup3 = (FarmSetup)obj;
               queue.replaceAll(((java.util.function.UnaryOperator) farmSetup -> FarmEditorFeature.resolveFarmSetupForLabel(text2, (FarmSetup) farmSetup)));
            }

            return;
         }
      }
   }

   public final FarmEditorFeature.FarmCopy getUiStateNext() {
      State state = uiStateNext;
      return (FarmEditorFeature.FarmCopy)state.getValue();
   }

   public final void updateStatePrimary() {
      FarmSetup farmSetup = this.getFarmSetup();
      if (farmSetup != null) {
         FarmSetup farmSetup2 = farmSetup;
         FarmingNode farmingNode = (FarmingNode)CollectionsKt.firstOrNull(farmSetup2.getNodes());
         if (farmingNode != null) {
            FarmingNode farmingNode2 = farmingNode;
            this.resolveFarmSetupForLabelAlt("Rotation updated", ((kotlin.jvm.functions.Function0) () -> FarmEditorFeature.resolveResultForFarmingNode(farmingNode2)));
         }
      }
   }

   private FarmingNode resolveFarmingNodeForLabel(String str, Function1 callback) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntity(player);
         if (pos != null) {
            BlockPos pos2 = pos;
            if (!GardenBoundsUtil.matchesBlockPos(pos2)) {
               NebulaChatLogger.processTextSecondary("Farm Editor", "Stand on solid ground to place a node.");
               return null;
            }

            FarmingNode farmingNode = new FarmingNode(
               FarmRouteUtils.toRoutePos(pos2), FarmRouteUtils.toRoundedRouteRotation(Rotation.COMPANION.getRotationSecondary()), this.getFarmingInput()
            );
            FarmSetup farmSetup = this.resolveFarmSetupForLabelAlt(str + ": " + farmingNode.getInput().getText(), ((kotlin.jvm.functions.Function0) () -> FarmEditorFeature.resolveResultForFunction(callback, farmingNode)));
            FarmingNode farmingNode2;
            if (farmSetup != null) {
               FarmSetup farmSetup2 = farmSetup;
               if (farmSetup2.getFarmType() == null) {
                  SkyblockCropType skyblockCropType = INSTANCE.getSkyblockCropType();
                  if (skyblockCropType != null) {
                     SkyblockCropType skyblockCropType2 = skyblockCropType;
                     INSTANCE.applyFarmSetup(FarmingRouteStore.INSTANCE.transformFarmSetup(FarmSetup.copyWithDefaults(farmSetup2, null, skyblockCropType2, null, null, false, 29, null)));
                     INSTANCE.setUiStateExtra(true);
                  }
               }

               farmingNode2 = farmingNode;
            } else {
               farmingNode2 = null;
            }

            return farmingNode2;
         }
      }

      return null;
   }

   public final FarmSetup resolveNode(int idx) {
      return this.resolveFarmSetupForLabelAlt("Node " + (idx + 1) + " removed", ((kotlin.jvm.functions.Function0) () -> FarmEditorFeature.resolveResultForCount(idx)));
   }

   private void applyRotation(Rotation rotation2) {
      rotation = rotation2;
      RotationController.invokeWithDefaults(
         RotationController.INSTANCE,
         new ExactAim(rotation2),
         new AimSettings(0.5, false, false, null, null, ((Runnable) FarmEditorFeature::updateStateInitial), 26, null),
         false,
         4,
         null
      );
   }

   private void resetState() {
      queue.clear();
      this.setUiStateAux(false);
      this.setUiStatePrimary(new FarmingInput(false, false, false, false, false, false, false, 127, null));
      this.updateStateExtra();
   }

   public final void handleFarmEditorAlt(String str) {
      if (!this.isReadyAux()) {
         NebulaChatLogger.processTextSecondary("Farm Editor", "Go to the Garden to edit farms.");
      } else {
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         if (activeMacro != null) {
            NebulaChatLogger.processTextSecondary("Farm Editor", "Stop the " + activeMacro.getMacroName() + " before editing farms.");
         } else {
            FarmSetup farmSetup;
            label87: {
               if (str != null) {
                  String text2 = str;
                  Iterable items2 = FarmingRouteStore.INSTANCE.getItems();
                  Iterator it = items2.iterator();

                  farmSetup = null;
                  while (it.hasNext()) {

                     Object obj = it.next();
                     FarmSetup farmSetup2 = (FarmSetup)obj;
                     if (Objects.equals(farmSetup2.getName(), FarmRouteUtils.slugifyName(text2))) {
                        farmSetup = (FarmSetup)obj;
                        break;
                     }
                  }

                  if (farmSetup == null) {
                     NebulaChatLogger.processTextSecondary("Farm Editor", "Farm '" + text2 + "' does not exist.");
                     return;
                  }

                  if (farmSetup != null) {
                     break label87;
                  }
               }

               label68: {
                  LocalPlayer player = MinecraftAccessor.getPlayer();
                  if (player != null) {
                     Vec3 vec = player.position();
                     if (vec != null) {
                        Vec3 vec2 = vec;
                        Vec3 vec3 = INSTANCE.isReadyAux() ? vec2 : null;
                        if (vec3 != null) {
                           vec2 = vec3;
                           farmSetup = FarmingRouteStore.INSTANCE.resolveFarmSetupForVec(vec2);
                           break label68;
                        }
                     }
                  }

                  farmSetup = null;
               }

               if (farmSetup == null) {
                  farmSetup = FarmingRouteStore.INSTANCE.getFarmSetupPrimary();
               }
            }

            FarmSetup farmSetup3 = farmSetup;
            if (farmSetup3 == null) {
               this.updateStateAlt();
            } else {
               this.applyLabel(farmSetup3.getName());
            }

            if (MinecraftAccessor.getInstance().gui.screen() != null && !(MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen)) {
               MinecraftAccessor.getInstance().gui.setScreen(null);
            }

            this.setUiState(true);
            this.updateStateExtra();
            FarmSetup farmSetup4 = this.getFarmSetup();
            NebulaChatLogger.processText(
               "Farm Editor", "Editing '" + (farmSetup4 != null ? farmSetup4.getName() : null) + "'. Press " + this.getLabel() + " to use the panel."
            );
         }
      }
   }

   public final void applyEnabledPrimary(boolean flag) {
      Rotation rotation2 = this.getRotation();
      this.applyRotation(
         new Rotation(this.resolveRatioForItems(items, Rotation.COMPANION.resolveFactorAlt(rotation2.getYaw()), flag), rotation2.getPitch())
      );
   }


   public static final boolean isReady() {
      return true;
   }

   private FarmingInput getUiStatePrimary() {
      State state = uiStatePrimary;
      return (FarmingInput)state.getValue();
   }

   public final FarmSetup getFarmSetup() {
      return FarmingRouteStore.INSTANCE.getFarmSetupPrimary();
   }

   public final boolean isReadyPrimary() {
      return MinecraftAccessor.getInstance().gui.screen() instanceof ChatScreen;
   }

   public final FarmingInput getFarmingInput() {
      return this.getUiStateFallback() instanceof FarmEditorFeature.Node.NodePrimary ? this.getUiStateSecondary() : this.getUiStatePrimary();
   }


   private float resolveRatioForItems(List list, float floatVal, boolean flag) {
      Object obj = null;
      Object item2 = null;
      float amount;
      if (flag) {
         Iterable iterable = list;

         label41: {
            for (Object item : iterable) {
               float amount2 = ((Number)item).floatValue();
               if (amount2 > floatVal + 0.05F) {
                  obj = item;
                  break label41;
               }
            }

            obj = null;
         }

         amount = (Float)obj != null ? (Float)obj : ((Number)CollectionsKt.first(list)).floatValue();
      } else {
         ListIterator listIterator = list.listIterator(list.size());

         label51: {
            while (listIterator.hasPrevious()) {
               Object item3 = listIterator.previous();
               float amount3 = ((Number)item3).floatValue();
               if (amount3 < floatVal - 0.05F) {
                  item2 = item3;
                  break label51;
               }
            }

            item2 = null;
         }

         amount = (Float)item2 != null ? (Float)item2 : ((Number)CollectionsKt.last(list)).floatValue();
      }

      return amount;
   }


   public static final boolean isReadySecondary() {
      return INSTANCE.isUiState();
   }


   public static final Result resolveResultForFarmSetup(FarmSetup farmSetup, SkyblockCropType skyblockCropType) {
      return KotlinStdlib.resultBox(KotlinResultUtils.of(FarmingRouteStore.INSTANCE.transformFarmSetup(FarmSetup.copyWithDefaults(farmSetup, null, skyblockCropType, null, null, false, 29, null))));
   }

   public final void applyLabel(String str) {
      Object obj = FarmingRouteStore.INSTANCE.resolvePayloadForLabel(str);
      if (KotlinStdlib.resultIsSuccess(obj)) {
         FarmSetup farmSetup = (FarmSetup)obj;
         INSTANCE.resetState();
      }
   }

   public final void updateStateSecondary() {
      FarmSetup farmSetup = this.getFarmSetup();
      if (farmSetup != null) {
         FarmSetup farmSetup2 = farmSetup;
         FarmEditorFeature.Node uiStateFallback2 = this.getUiStateFallback();
         if (!Objects.equals(uiStateFallback2, FarmEditorFeature.Node.OutsideEntry.INSTANCE)) {
            if (Objects.equals(uiStateFallback2, FarmEditorFeature.Node.StartEntry.INSTANCE)) {
               if (this.resolveFarmingNodeForLabel("Start set", ((kotlin.jvm.functions.Function1) farmingNode -> FarmEditorFeature.resolveResultForFarmingNodePrimary((FarmingNode) farmingNode))) != null) {
                  NebulaChatLogger.valueWithDefaults("/setspawn", false, 2, null);
                  INSTANCE.setUiStatePrimary(new FarmingInput(false, false, false, false, false, false, false, 127, null));
               }
            } else if (Objects.equals(uiStateFallback2, FarmEditorFeature.Node.AppendEntry.INSTANCE)) {
               if (this.resolveFarmingNodeForLabel("Lane change " + (farmSetup2.getNodes().size() + 1) + " added", ((kotlin.jvm.functions.Function1) farmingNode -> FarmEditorFeature.resolveResultForFarmingNodeSecondary((FarmingNode) farmingNode))) != null) {
                  INSTANCE.setUiStatePrimary(new FarmingInput(false, false, false, false, false, false, false, 127, null));
               }
            } else if (uiStateFallback2 instanceof FarmEditorFeature.Node.Lane) {
               this.resolveFarmingNodeForLabel(
                  "Corner added as node " + (((FarmEditorFeature.Node.Lane)uiStateFallback2).getAfter() + 2), ((kotlin.jvm.functions.Function1) farmingNode -> FarmEditorFeature.resolveResultForNodePrimary(uiStateFallback2, (FarmingNode) farmingNode))
               );
            } else if (uiStateFallback2 instanceof FarmEditorFeature.Node.NodePrimary) {
               this.resolveFarmingNodeForLabel(
                  "Node " + (((FarmEditorFeature.Node.NodePrimary)uiStateFallback2).getIndex() + 1) + " updated", ((kotlin.jvm.functions.Function1) farmingNode -> FarmEditorFeature.resolveResultForNode(uiStateFallback2, (FarmingNode) farmingNode))
               );
            } else {
               if (!Objects.equals(uiStateFallback2, FarmEditorFeature.Node.CloseLoopEntry.INSTANCE)) {
                  throw new NoWhenBranchMatchedException();
               }

               this.resolveFarmSetupForLabelAlt("Loop closed.", ((kotlin.jvm.functions.Function0) () -> FarmEditorFeature.resolveResultForFarmSetup(farmSetup2)));
            }
         }
      }
   }

   public static final Result resolveResultForFarmSetupAlt(FarmSetup farmSetup, boolean flag) {
      return KotlinStdlib.resultBox(KotlinResultUtils.of(FarmingRouteStore.INSTANCE.transformFarmSetup(FarmSetup.copyWithDefaults(farmSetup, null, null, null, null, flag, 15, null))));
   }

   public static final Result resolveResultForCount(int idx) {
      return KotlinStdlib.resultBox(FarmingRouteStore.INSTANCE.resolvePayloadForCount(idx));
   }

   private FarmEditorFeature.Node getNode() {
      int idx = 0;
      int index2 = 0;
      FarmSetup farmSetup;
      FarmingPosition farmingPosition;
      label89: {
         farmSetup = this.getFarmSetup();
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntity(player);
            if (pos != null) {
               farmingPosition = FarmRouteUtils.toRoutePos(pos);
               break label89;
            }
         }

         farmingPosition = null;
      }

      FarmingPosition farmingPosition2 = farmingPosition;
      if (farmSetup == null || farmingPosition2 == null || !this.isReadyAux()) {
         return FarmEditorFeature.Node.OutsideEntry.INSTANCE;
      } else if (farmSetup.getNodes().isEmpty()) {
         return FarmEditorFeature.Node.StartEntry.INSTANCE;
      } else {
         List nodes = farmSetup.getNodes();
         int index3 = 0;
         Iterator it = nodes.iterator();

         idx = -1;
         while (it.hasNext()) {

            Object obj = it.next();
            FarmingNode farmingNode = (FarmingNode)obj;
            if (Objects.equals(farmingNode.getPos(), farmingPosition2)) {
               idx = index3;
               break;
            }

            index3++;
         }

         int index4 = idx;
         if (index4 == 0 && farmSetup.getNodes().size() >= 2 && farmSetup.getRewarp() == null && !farmSetup.isSetupReady()) {
            return FarmEditorFeature.Node.CloseLoopEntry.INSTANCE;
         } else if (index4 >= 0) {
            return new FarmEditorFeature.Node.NodePrimary(index4);
         } else {
            List list = CollectionsKt.zipWithNext(farmSetup.getNodes());
            int index5 = 0;
            Iterator it2 = list.iterator();

            index2 = -1;
            while (it2.hasNext()) {

               Object item = it2.next();
               Pair pair = (Pair)item;
               FarmingNode farmingNode2 = (FarmingNode)pair.component1();
               FarmingNode farmingNode3 = (FarmingNode)pair.component2();
               if (INSTANCE.canHandleFarmingPosition(farmingPosition2, farmingNode2.getPos(), farmingNode3.getPos())) {
                  index2 = index5;
                  break;
               }

               index5++;
            }

            int index6 = index2;
            return index6 >= 0 ? new FarmEditorFeature.Node.Lane(index6) : FarmEditorFeature.Node.AppendEntry.INSTANCE;
         }
      }
   }

   private boolean isReadyFallback() {
      if (FarmingRouteStore.INSTANCE.getItems().size() < 20) {
         return false;
      } else {
         NebulaChatLogger.processTextSecondary("Farm Editor", "You can only have 20 farms. Delete one first.");
         return true;
      }
   }

   private void setUiState(boolean flag) {
      MutableState state = uiState;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (this.isUiState()) {
         this.resetStatePrimary();
      }
   }

   public final void applyLabelPrimary(String str) {
      Object obj = FarmingRouteStore.INSTANCE.resolvePayloadForLabelPrimary(str);
      if (KotlinStdlib.resultIsSuccess(obj)) {
         Unit unit = (Unit)obj;
         NebulaChatLogger.processTextAlternate("Farm Editor", "Deleted farm '" + str + "'.");
         if (FarmingRouteStore.INSTANCE.getItems().isEmpty()) {
            INSTANCE.updateStateAlt();
         } else {
            INSTANCE.resetState();
         }
      }
   }

   public final void applyRatio(float floatVal) {
      this.applyRotation(new Rotation(this.getRotation().getYaw(), floatVal));
   }

   public final String getLabel() {
      return MinecraftAccessor.getInstance().options.keyChat.getTranslatedKeyMessage().getString();
   }

   public final void updateStateFallback() {
      Object obj = null;
      if (!this.isReadyFallback()) {
         FarmSetup uiStateAlt2 = this.getUiStateAlt();
         if (uiStateAlt2 != null) {
            FarmSetup farmSetup = uiStateAlt2;
            FarmEditorFeature.FarmCopy uiStateNext2 = this.getUiStateNext();
            if (uiStateNext2 != null) {
               uiStateAlt2 = uiStateNext2.getSource();
               if (uiStateAlt2 != null) {
                  FarmSetup farmSetup2 = uiStateAlt2;
                  SkyblockCropType skyblockCropType = this.getSkyblockCropType();
                  SkyblockCropType skyblockCropType2 = skyblockCropType;
                  if (skyblockCropType == null) {
                     skyblockCropType2 = farmSetup2.getFarmType();
                  }

                  SkyblockCropType skyblockCropType3;
                  String str;
                  label36: {
                     skyblockCropType3 = skyblockCropType2;
                     obj = FarmingRouteStore.INSTANCE;
                     if (skyblockCropType3 != null) {
                        str = skyblockCropType3.getLabel();
                        if (str != null) {
                           break label36;
                        }
                     }

                     str = farmSetup2.getName();
                  }

                  FarmSetup farmSetup3 = ((FarmingRouteStore)(obj)).resolveFarmSetupForLabel(str, skyblockCropType3);
                  FarmingRouteStore.INSTANCE.transformFarmSetup(FarmSetup.copyWithDefaults(farmSetup, farmSetup3.getName(), skyblockCropType3, null, null, false, 28, null));
                  this.setUiStateExtra(skyblockCropType != null);
                  this.updateStateNext();
                  this.resetState();
                  NebulaChatLogger.processTextAlternate("Farm Editor", "Copied '" + farmSetup2.getName() + "' to '" + farmSetup3.getName() + "'.");
                  return;
               }
            }
         }
      }
   }

   private void updateStateExtra() {
      FarmEditorFeature.Node node = this.getNode();
      if (node instanceof FarmEditorFeature.Node.NodePrimary && !Objects.equals(node, this.getUiStateFallback())) {
         FarmSetup farmSetup = this.getFarmSetup();
         if (farmSetup != null) {
            List nodes = farmSetup.getNodes();
            if (nodes != null) {
               FarmingNode orNull = (FarmingNode)CollectionsKt.getOrNull(nodes, ((FarmEditorFeature.Node.NodePrimary)node).getIndex());
               if (orNull != null) {
                  FarmingNode farmingNode = orNull;
                  INSTANCE.setUiStateSecondary(farmingNode.getInput());
               }
            }
         }
      }

      this.setUiStateFallback(node);
   }

   public final void resetStatePrimary() {
      this.setUiState(false);
      this.updateStateNext();
      queue.clear();
      this.setUiStateAux(false);
   }

   public static final String resolveClose() {
      return INSTANCE.isUiState() ? "Close" : "Open";
   }

   public static final Result resolveResultForFarmSetupExtra(FarmSetup farmSetup, GardenRouteAutoMapper.ItemsHolder itemsHolder) {
      return KotlinStdlib.resultBox(KotlinResultUtils.of(FarmingRouteStore.INSTANCE
               .transformFarmSetup(
                  FarmSetup.copyWithDefaults(
                     farmSetup, null, null, CollectionsKt.plus(farmSetup.getNodes(), itemsHolder.getItems()), itemsHolder.getFarmingPosition(), false, 19, null
                  )
               )));
   }

   public static final Result resolveResultForNode(FarmEditorFeature.Node node, FarmingNode farmingNode) {
      return KotlinStdlib.resultBox(FarmingRouteStore.INSTANCE.resolvePayloadForCount(((FarmEditorFeature.Node.NodePrimary)node).getIndex(), farmingNode));
   }

   public static void processOpenButtonFeature(FarmEditorFeature openButtonFeature, String str, int idx, Object obj) {
      if ((idx & 1) != 0) {
         str = null;
      }

      openButtonFeature.handleFarmEditorAlt(str);
   }

   public final void updateStateAux() {
      String str = null;
      FarmSetup farmSetup = this.getFarmSetup();
      if (farmSetup != null) {
         FarmSetup farmSetup2 = farmSetup;
         if (farmSetup2.getRewarp() == null && !farmSetup2.isSetupReady()) {
            GardenRouteAutoMapper.ItemsHolder itemsHolder = GardenRouteAutoMapper.INSTANCE.computeNativeFarmSetup(farmSetup2);
            if (itemsHolder == null) {
               NebulaChatLogger.processTextSecondary("Farm Editor", "Set the start first.");
            } else {
               GardenRouteAutoMapper.ItemsHolder itemsHolder2 = itemsHolder;
               if (itemsHolder2.getItems().isEmpty() && itemsHolder2.getFarmingPosition() == null) {
                  NebulaChatLogger.processTextSecondary(
                     "Farm Editor", "Node " + farmSetup2.getNodes().size() + "'s keys walk into a wall. Check the keys and try again."
                  );
               } else {
                  label34: {
                     BlockPos blockPos = itemsHolder2.getBlockPos();
                     if (blockPos != null) {
                        BlockPos pos = blockPos;
                        int count = itemsHolder2.getItems().size();
                        int x = pos.getX();
                        int z = pos.getZ();
                        int y = pos.getY();
                        int idx = x;
                        int index2 = count;
                        str = "Found "
                           + index2
                           + " nodes. Not sure where to go at "
                           + idx
                           + ", "
                           + y
                           + ", "
                           + z
                           + ". Add the next node there and try again.";
                        if ("Found "
                              + index2
                              + " nodes. Not sure where to go at "
                              + idx
                              + ", "
                              + y
                              + ", "
                              + z
                              + ". Add the next node there and try again."
                           != null) {
                           break label34;
                        }
                     }

                     str = "Found " + itemsHolder2.getItems().size() + " nodes and the warp point. Check the route before farming.";
                  }

                  String text2 = str;
                  this.resolveFarmSetupForLabelAlt(text2, ((kotlin.jvm.functions.Function0) () -> FarmEditorFeature.resolveResultForFarmSetupExtra(farmSetup2, itemsHolder2)));
               }
            }
         } else {
            NebulaChatLogger.processTextSecondary("Farm Editor", "The route is already finished.");
         }
      }
   }

   @Subscribe
   private void onResumed(MacroLifecycleEvent.Resumed resumed) {
      if (this.isUiState()) {
         this.resetStatePrimary();
      }
   }

   public final boolean canHandleEnabled(boolean flag) {
      FarmEditorFeature.FarmCopy uiStateNext2 = this.getUiStateNext();
      boolean matched;
      if (uiStateNext2 != null) {
         FarmEditorFeature.FarmCopy farmCopy = uiStateNext2;
         matched = flag == INSTANCE.isReadyExtra() ? farmCopy.isMirrorX() : farmCopy.isMirrorZ();
      } else {
         matched = false;
      }

      return matched;
   }

   public final void updateStateNext() {
      this.setUiStateNext(null);
      this.setUiStateAlt(null);
      this.setUiStateActive(SetsKt.emptySet());
   }

   public static final Unit runCallback() {
      INSTANCE.updateStateCurrent();
      return Unit.INSTANCE;
   }

   public static final FarmSetup resolveFarmSetupForLabel(String str, FarmSetup farmSetup) {
      return FarmSetup.copyWithDefaults(farmSetup, str, null, null, null, false, 30, null);
   }

   public final void applyLabelSecondary(String str) {
      NebulaChatLogger.processTextSecondary(FarmingMacroFeature.INSTANCE.getMacroName(), str);
      ChatComponentBuilder chatComponentBuilder = new ChatComponentBuilder(null, null, null, null, null, null, null, null, 255, null);
      ChatComponentBuilder chatComponentBuilder2 = new ChatComponentBuilder(chatComponentBuilder.getColor(), chatComponentBuilder.isBold(), chatComponentBuilder.isItalic(), chatComponentBuilder.getClickEvent(), chatComponentBuilder.getHoverEvent(), chatComponentBuilder.getInsertion(), chatComponentBuilder.getCustomFont());
      chatComponentBuilder2.setText("[Open Farm Editor]");
      chatComponentBuilder2.setColor(new Color(7327578));
      chatComponentBuilder2.setBold(true);
      chatComponentBuilder2.setClickEvent(new RunCommand("/nebula farming edit"));
      chatComponentBuilder2.setHoverEvent(new ShowText(Component.literal("Create or fix a farm with the guided panel")));
      chatComponentBuilder.append(chatComponentBuilder2);
      NebulaChatLogger.processDisplayComponent(ChatComponentBuilder.buildDefault(chatComponentBuilder, null, 1, null));
   }


   public static final Result resolveResultForNodePrimary(FarmEditorFeature.Node node, FarmingNode farmingNode) {
      return KotlinStdlib.resultBox(FarmingRouteStore.INSTANCE.resolvePayloadForFarmingNode(farmingNode, ((FarmEditorFeature.Node.Lane)node).getAfter() + 2));
   }

   public final void applySkyblockCropType(SkyblockCropType skyblockCropType) {
      FarmSetup farmSetup = this.getFarmSetup();
      if (farmSetup != null) {
         FarmSetup farmSetup2 = farmSetup;
         this.setUiStateExtra(false);
         farmSetup = this.resolveFarmSetupForLabelAlt(null, ((kotlin.jvm.functions.Function0) () -> FarmEditorFeature.resolveResultForFarmSetup(farmSetup2, skyblockCropType)));
         if (farmSetup != null) {
            FarmSetup farmSetup3 = farmSetup;
            this.applyFarmSetup(farmSetup3);
         }
      }
   }

   public static final Result resolveResultForFarmingNode(FarmingNode farmingNode) {
      return KotlinStdlib.resultBox(FarmingRouteStore.INSTANCE
            .resolvePayloadForCount(
               0,
               FarmingNode.copyWithDefaults(farmingNode, null, FarmRouteUtils.toRoundedRouteRotation(Rotation.COMPANION.getRotationSecondary()), null, 5, null)
            ));
   }

   public final boolean isUiStateExtra() {
      State state = uiStateExtra;
      return (Boolean)state.getValue();
   }

   private void setUiStateActive(Set set) {
      MutableState state = uiStateActive;
      state.setValue(set);
   }

   public final void updateStateAlt() {
      if (!this.isReadyFallback()) {
         SkyblockCropType skyblockCropType;
         String str;
         label23: {
            skyblockCropType = this.getSkyblockCropType();
            if (skyblockCropType != null) {
               str = skyblockCropType.getLabel();
               if (str != null) {
                  break label23;
               }
            }

            str = "farm";
         }

         FarmSetup farmSetup = FarmingRouteStore.INSTANCE.resolveFarmSetupForLabel(str, skyblockCropType);
         this.setUiStateExtra(skyblockCropType != null);
         this.resetState();
         NebulaChatLogger.processTextAlternate("Farm Editor", "Created farm '" + farmSetup.getName() + "'.");
      }
   }

   public final boolean isUiState() {
      State state = uiState;
      return (Boolean)state.getValue();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return farmEditor;
   }


   public static final Result resolveResultForFarmingNodePrimary(FarmingNode farmingNode) {
      return KotlinStdlib.resultBox(FarmingRouteStore.computePayload(FarmingRouteStore.INSTANCE, farmingNode, null, 2, null));
   }

   public static final Result resolveResultForFunction(Function1 callback, FarmingNode farmingNode) {
      return (Result)callback.invoke(farmingNode);
   }

   public final Set getUiStateActive() {
      State state = uiStateActive;
      return (Set)state.getValue();
   }








   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.isUiState()) {
         this.updateStateExtra();
         this.updateStateCached();
      }
   }



   @Override
   public List getFeatureSettings() {
      return itemsSecondary;
   }

   private SkyblockCropType getSkyblockCropType() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         ItemStack mainHandItem = player.getMainHandItem();
         if (mainHandItem != null) {
            ItemStack stack = mainHandItem;
            return FarmingToolCatalog.INSTANCE.resolveWheat(stack);
         }
      }

      return null;
   }

   public final FarmSetup getUiStateAlt() {
      State state = uiStateAlt;
      return (FarmSetup)state.getValue();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(FarmEditorFeature.class, "openButton", "getOpenButton()Lkotlin/jvm/functions/Function0;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      Float[] floatVals = new Float[]{-135.0F, -90.0F, -45.0F, 0.0F, 45.0F, 90.0F, 135.0F, 180.0F};
      items = CollectionsKt.listOf(floatVals);
      Iterable entries = SkyblockCropType.getEntries();
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(entries, 10));

      for (Object item : entries) {
         SkyblockCropType skyblockCropType = (SkyblockCropType)item;
         list.add(skyblockCropType.getRatio());
      }

      itemsPrimary = CollectionsKt.sorted(CollectionsKt.distinct((List)list));
      farmEditor = ConfigManager.getOrCreateCategoryWithDefaults(FarmingModule.INSTANCE.getConfigManager(), "Farm Editor", null, 2, null);
      context = FeatureBase.buttonSettingWithDefaults(
         INSTANCE,
         ((kotlin.jvm.functions.Function0) FarmEditorFeature::runCallback),
         "Farm Editor",
         "Create and edit farms with a guided panel",
         ((kotlin.jvm.functions.Function0) FarmEditorFeature::resolveClose),
         null,
         null,
         48,
         null
      );
      itemsSecondary = CollectionsKt.listOf(
         new HudPanelEntry("Farm Editor", ((kotlin.jvm.functions.Function0) FarmEditorFeature::isReady), ((kotlin.jvm.functions.Function0) FarmEditorFeature::isReadySecondary), true, FarmEditorFeature.FarmEditorComposables.INSTANCE.getFunction())
      );
      uiState = ComposeStateUtils.mutableStateOf(false);
      uiStatePrimary = ComposeStateUtils.mutableStateOf(new FarmingInput(false, false, false, false, false, false, false, 127, null));
      uiStateSecondary = ComposeStateUtils.mutableStateOf(new FarmingInput(false, false, false, false, false, false, false, 127, null));
      uiStateFallback = ComposeStateUtils.mutableStateOf(FarmEditorFeature.Node.OutsideEntry.INSTANCE);
      uiStateExtra = ComposeStateUtils.mutableStateOf(false);
      uiStateAux = ComposeStateUtils.mutableStateOf(false);
      queue = new ArrayDeque();
      uiStateNext = ComposeStateUtils.mutableStateOf(null);
      uiStateAlt = ComposeStateUtils.mutableStateOf(null);
      uiStateActive = ComposeStateUtils.mutableStateOf(SetsKt.emptySet());
   }

   private boolean isReadyExtra() {
      float amount = Math.abs(Rotation.COMPANION.resolveFactorAlt(Rotation.COMPANION.getRotationSecondary().getYaw()));
      return amount < 45.0F || amount > 135.0F;
   }

   private FarmingInput getUiStateSecondary() {
      State state = uiStateSecondary;
      return (FarmingInput)state.getValue();
   }

   public final boolean isReadyAux() {
      return FarmingRouteStore.INSTANCE.isReadySecondary();
   }

   public final boolean isReadyNext() {
      FarmSetup farmSetup = this.getFarmSetup();
      if (farmSetup != null) {
         FarmingPosition rewarp = farmSetup.getRewarp();
         if (rewarp != null) {
            FarmingPosition farmingPosition = rewarp;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntity(player);
               if (pos != null) {
                  return Objects.equals(FarmRouteUtils.toRoutePos(pos), farmingPosition);
               }
            }

            return Objects.equals(null, farmingPosition);
         }
      }

      return false;
   }

   public static final Result resolveResultForFarmSetup(FarmSetup farmSetup) {
      return KotlinStdlib.resultBox(FarmingRouteStore.computePayload(FarmingRouteStore.INSTANCE, (FarmingNode)CollectionsKt.first(farmSetup.getNodes()), null, 2, null));
   }

   public final void updateStateActive() {
      MinecraftAccessor.getInstance().gui.setScreen(null);
      MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, FarmingMacroFeature.INSTANCE, null, 2, null);
   }

   private FarmSetup resolveFarmSetupForLabelAlt(String str, Function0 action) {
      FarmSetup farmSetup = this.getFarmSetup();
      if (farmSetup == null) {
         return null;
      } else {
         FarmSetup farmSetup2 = farmSetup;
         Object obj = KotlinReflectBridge.Result_unbox_impl((Result)action.invoke());
         this.updateStateExtra();
         Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
         if (ex == null) {
            FarmSetup farmSetup3 = (FarmSetup)obj;
            queue.addLast(farmSetup2);
            if (queue.size() > 10) {
               queue.removeFirst();
            }

            INSTANCE.setUiStateAux(true);
            if (str != null) {
               NebulaChatLogger.processTextAlternate("Farm Editor", str);
            }

            farmSetup = farmSetup3;
         } else {
            Throwable ex2 = ex;
            String message = ex2.getMessage();
            if (message == null) {
               message = "That doesn't fit the route.";
            }

            NebulaChatLogger.processTextSecondary("Farm Editor", message);
            farmSetup = null;
         }

         return farmSetup;
      }
   }

   public static final Result resolveResultForFarmingNodeSecondary(FarmingNode farmingNode) {
      return KotlinStdlib.resultBox(FarmingRouteStore.computePayload(FarmingRouteStore.INSTANCE, farmingNode, null, 2, null));
   }

   private Rotation getRotation() {
      if (rotation != null) {
         Rotation rotation2 = rotation;
         Rotation rotation3 = RotationController.INSTANCE.isRunning() ? rotation2 : null;
         if (rotation3 != null) {
            return rotation3;
         }
      }

      return Rotation.COMPANION.getRotationSecondary();
   }

   private void updateStateCached() {
      FarmEditorFeature.FarmCopy uiStateNext2 = this.getUiStateNext();
      if (uiStateNext2 != null) {
         FarmEditorFeature.FarmCopy farmCopy = uiStateNext2;
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            BlockPos pos = MobHeadTextureUtil.resolveBlockPosForEntity(player);
            if (pos != null) {
               FarmingPosition farmingPosition = FarmRouteUtils.toRoutePos(pos);
               if (farmingPosition != null) {
                  FarmingPosition farmingPosition2 = farmingPosition;
                  FarmSetup farmSetup = FarmRouteUtils.transformRoute(farmCopy.getSource(), farmingPosition2, farmCopy.isMirrorX(), farmCopy.isMirrorZ());
                  this.setUiStateAlt(farmSetup);
                  Iterable indices = CollectionsKt.getIndices(farmSetup.getNodes());
                  Collection set = new LinkedHashSet();

                  for (Object item : indices) {
                     int idx = ((Number)item).intValue();
                     if (!GardenBoundsUtil.matchesBlockPos(((FarmingNode)farmSetup.getNodes().get(idx)).getPos().getBlockPos())) {
                        set.add(item);
                     }
                  }

                  this.setUiStateActive((Set)set);
                  return;
               }
            }
         }
      }
   }

   private void setUiStateNext(FarmEditorFeature.FarmCopy farmCopy) {
      MutableState state = uiStateNext;
      state.setValue(farmCopy);
   }

   public final boolean isUiStateAux() {
      State state = uiStateAux;
      return (Boolean)state.getValue();
   }

   public final void applyEnabledSecondary(boolean flag) {
      FarmSetup farmSetup = this.getFarmSetup();
      if (farmSetup != null) {
         FarmSetup farmSetup2 = farmSetup;
         this.resolveFarmSetupForLabelAlt(null, ((kotlin.jvm.functions.Function0) () -> FarmEditorFeature.resolveResultForFarmSetupAlt(farmSetup2, flag)));
      }
   }

   public final FarmEditorFeature.Node getUiStateFallback() {
      State state = uiStateFallback;
      return (FarmEditorFeature.Node)state.getValue();
   }

   public final void applyFarmingInput(FarmingInput farmingInput) {
      if (this.getUiStateFallback() instanceof FarmEditorFeature.Node.NodePrimary) {
         this.setUiStateSecondary(farmingInput);
      } else {
         this.setUiStatePrimary(farmingInput);
      }
   }

   public final void updateStatePending() {
      FarmSetup farmSetup = (FarmSetup)queue.removeLastOrNull();
      if (farmSetup != null) {
         FarmSetup farmSetup2 = farmSetup;
         FarmingRouteStore.INSTANCE.transformFarmSetup(farmSetup2);
         this.setUiStateAux(!queue.isEmpty());
         this.updateStateExtra();
         NebulaChatLogger.processText("Farm Editor", "Undone.");
      }
   }

   public final void updateStateCurrent() {
      if (this.isUiState()) {
         this.resetStatePrimary();
      } else {
         processOpenButtonFeature(this, null, 1, null);
      }
   }

   private void setUiStatePrimary(FarmingInput farmingInput) {
      MutableState state = uiStatePrimary;
      state.setValue(farmingInput);
   }

   public static final Result computeResult(FarmingPosition farmingPosition) {
      return KotlinStdlib.resultBox(FarmingRouteStore.INSTANCE.computePayload(farmingPosition));
   }

   private void setUiStateExtra(boolean flag) {
      MutableState state = uiStateExtra;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public final void applyEnabledFallback(boolean flag) {
      FarmEditorFeature.FarmCopy uiStateNext2 = this.getUiStateNext();
      if (uiStateNext2 != null) {
         FarmEditorFeature.FarmCopy farmCopy = uiStateNext2;
         this.setUiStateNext(
            flag == this.isReadyExtra()
               ? FarmEditorFeature.FarmCopy.copyWithDefaults(farmCopy, null, !farmCopy.isMirrorX(), false, 5, null)
               : FarmEditorFeature.FarmCopy.copyWithDefaults(farmCopy, null, false, !farmCopy.isMirrorZ(), 3, null)
         );
      }
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.isUiState() && this.isReadyAux()) {
         FarmSetup farmSetup = this.getFarmSetup();
         if (farmSetup != null) {
            FarmSetup farmSetup2 = farmSetup;
            Iterable nodes = farmSetup2.getNodes();
            int idx = 0;

            for (Object item : nodes) {
               int index2 = idx++;
               if (index2 < 0) {
                  CollectionsKt.throwIndexOverflow();
               }

               FarmingNode farmingNode = (FarmingNode)item;
               if (index2 <= 0 || index2 != CollectionsKt.getLastIndex(farmSetup2.getNodes()) || !farmSetup2.isSetupReady()) {
                  String str = index2 == 0
                     ? farmSetup2.getName() + " \u00b7 Start \u00b7 " + farmingNode.getInput().getText()
                     : "#" + (index2 + 1) + " \u00b7 " + farmingNode.getInput().getText();
                  WorldRender3D.handleWorldRender(
                     WorldRender3D.INSTANCE,
                     render3DEvent,
                     WorldUtils.topCenterOf(farmingNode.getPos().getBlockPos()).add(0.0, 0.6, 0.0),
                     Component.literal(str),
                     null,
                     false,
                     0.0,
                     false,
                     0.0F,
                     null,
                     244,
                     null
                  );
               }
            }

            FarmingPosition rewarp = farmSetup2.getRewarp();
            if (rewarp != null) {
               FarmingPosition farmingPosition = rewarp;
               WorldRender3D.handleWorldRender(
                  WorldRender3D.INSTANCE,
                  render3DEvent,
                  WorldUtils.topCenterOf(farmingPosition.getBlockPos()).add(0.0, 0.6, 0.0),
                  Component.literal("Warp"),
                  FarmingRouteStore.INSTANCE.getTINT_COLOR_EXTRA(),
                  false,
                  0.0,
                  false,
                  0.0F,
                  null,
                  240,
                  null
               );
            }

            FarmEditorFeature.Node uiStateFallback2 = this.getUiStateFallback();
            FarmEditorFeature.Node.NodePrimary nodePrimary = uiStateFallback2 instanceof FarmEditorFeature.Node.NodePrimary ? (FarmEditorFeature.Node.NodePrimary)uiStateFallback2 : null;
            if (uiStateFallback2 instanceof FarmEditorFeature.Node.NodePrimary) {
               FarmEditorFeature.Node.NodePrimary nodePrimary2 = nodePrimary;
               FarmingNode orNull = (FarmingNode)CollectionsKt.getOrNull(farmSetup2.getNodes(), nodePrimary2.getIndex());
               if (orNull != null) {
                  FarmingPosition pos = orNull.getPos();
                  if (pos != null) {
                     BlockPos blockPos = pos.getBlockPos();
                     if (blockPos != null) {
                        BlockPos pos2 = blockPos;
                        WorldRender3D.handleWorldRender(
                           WorldRender3D.INSTANCE,
                           render3DEvent,
                           new AABB(pos2),
                           ColorUtil.withAlpha(FarmingRouteStore.INSTANCE.getTINT_COLOR_SECONDARY(), 90),
                           Color.WHITE,
                           0.0,
                           false,
                           false,
                           8,
                           null
                        );
                     }
                  }
               }
            }

            farmSetup = this.getUiStateAlt();
            if (farmSetup != null) {
               FarmSetup farmSetup3 = farmSetup;
               FarmingRouteStore.INSTANCE.applyRenderDEvent(render3DEvent, farmSetup3, true, INSTANCE.getUiStateActive());
               Iterable nodes2 = farmSetup3.getNodes();
               int index3 = 0;

               for (Object item2 : nodes2) {
                  int index4 = index3++;
                  if (index4 < 0) {
                     CollectionsKt.throwIndexOverflow();
                  }

                  FarmingNode farmingNode2 = (FarmingNode)item2;
                  WorldRender3D.handleWorldRender(
                     WorldRender3D.INSTANCE,
                     render3DEvent,
                     WorldUtils.topCenterOf(farmingNode2.getPos().getBlockPos()).add(0.0, 0.6, 0.0),
                     Component.literal("#" + (index4 + 1) + " \u00b7 " + farmingNode2.getInput().getText()),
                     Color.LIGHT_GRAY,
                     false,
                     0.0,
                     false,
                     0.0F,
                     null,
                     240,
                     null
                  );
               }
            }
         }
      }
   }

   private void setUiStateFallback(FarmEditorFeature.Node node) {
      MutableState state = uiStateFallback;
      state.setValue(node);
   }

   private boolean canHandleFarmingPosition(FarmingPosition farmingPosition, FarmingPosition farmingPosition2, FarmingPosition farmingPosition3) {
      if (farmingPosition.getY() != farmingPosition2.getY() || farmingPosition2.getY() != farmingPosition3.getY()) {
         return false;
      } else if (farmingPosition.getX() == farmingPosition2.getX() && farmingPosition.getX() == farmingPosition3.getX()) {
         int idx = Math.min(farmingPosition2.getZ(), farmingPosition3.getZ()) + 1;
         int index2 = Math.max(farmingPosition2.getZ(), farmingPosition3.getZ());
         int z = farmingPosition.getZ();
         return (idx <= z) && (z < index2);
      } else if (farmingPosition.getZ() == farmingPosition2.getZ() && farmingPosition.getZ() == farmingPosition3.getZ()) {
         int index3 = Math.min(farmingPosition2.getX(), farmingPosition3.getX()) + 1;
         int index4 = Math.max(farmingPosition2.getX(), farmingPosition3.getX());
         int x = farmingPosition.getX();
         return (index3 <= x) && (x < index4);
      } else {
         return false;
      }
   }

   public static final void updateStateInitial() {
      rotation = null;
   }

   private void setUiStateAux(boolean flag) {
      MutableState state = uiStateAux;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   private void setUiStateAlt(FarmSetup farmSetup) {
      MutableState state = uiStateAlt;
      state.setValue(farmSetup);
   }


   public static final class Step {
      public final String name;
      public final boolean done;

      public Step(String name2, boolean done2) {
         this.name = name2;
         this.done = done2;
      }

      public final String getName() {
         return this.name;
      }

      public final boolean isDone() {
         return this.done;
      }

      @Override
      public String toString() {
         return "Step(name=" + this.name + ", done=" + this.done + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.name.hashCode();
         return idx * 31 + Boolean.hashCode(this.done);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FarmEditorFeature.Step)) {
            return false;
         } else {
            FarmEditorFeature.Step step = (FarmEditorFeature.Step)other;
            return (Objects.equals(this.name, step.name)) && (this.done == step.done);
         }
      }

      static {
      }


   }

   public static final class Guide {
      public final List steps;
      public final String text;
      public final boolean ready;

      public Guide(List steps2, String text2, boolean ready2) {
         this.steps = steps2;
         this.text = text2;
         this.ready = ready2;
      }

      public final List getSteps() {
         return this.steps;
      }

      public final String getText() {
         return this.text;
      }

      public final boolean isReady() {
         return this.ready;
      }

      @Override
      public String toString() {
         boolean ready2 = this.ready;
         String text2 = this.text;
         List steps2 = this.steps;
         return "Guide(steps=" + steps2 + ", text=" + text2 + ", ready=" + ready2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.steps.hashCode();
         idx = idx * 31 + this.text.hashCode();
         return idx * 31 + Boolean.hashCode(this.ready);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FarmEditorFeature.Guide)) {
            return false;
         } else {
            FarmEditorFeature.Guide guide = (FarmEditorFeature.Guide)other;
            if (!Objects.equals(this.steps, guide.steps)) {
               return false;
            } else {
               return (Objects.equals(this.text, guide.text)) && (this.ready == guide.ready);
            }
         }
      }
   }

   public static final class FarmCopy {
      public final FarmSetup source;
      public final boolean mirrorX;
      public final boolean mirrorZ;
      @JvmField
      public static final int COUNT = FarmSetup.COMPOSE_STABILITY;

      public FarmCopy(FarmSetup source2, boolean mirrorX2, boolean mirrorZ2) {
         this.source = source2;
         this.mirrorX = mirrorX2;
         this.mirrorZ = mirrorZ2;
      }

      public FarmCopy(FarmSetup farmSetup, boolean flag, boolean flag2, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            flag = false;
         }

         if ((idx & 4) != 0) {
            flag2 = false;
         }

         this(farmSetup, flag, flag2);
      }

      public final FarmSetup getSource() {
         return this.source;
      }

      public final boolean isMirrorX() {
         return this.mirrorX;
      }

      public final boolean isMirrorZ() {
         return this.mirrorZ;
      }

      public final FarmEditorFeature.FarmCopy resolveFarmCopyForFarmSetup(FarmSetup farmSetup, boolean flag, boolean flag2) {
         return new FarmEditorFeature.FarmCopy(farmSetup, flag, flag2);
      }

      public static FarmEditorFeature.FarmCopy copyWithDefaults(
         FarmEditorFeature.FarmCopy farmCopy, FarmSetup farmSetup, boolean flag, boolean flag2, int idx, Object obj
      ) {
         if ((idx & 1) != 0) {
            farmSetup = farmCopy.source;
         }

         if ((idx & 2) != 0) {
            flag = farmCopy.mirrorX;
         }

         if ((idx & 4) != 0) {
            flag2 = farmCopy.mirrorZ;
         }

         return farmCopy.resolveFarmCopyForFarmSetup(farmSetup, flag, flag2);
      }

      @Override
      public String toString() {
         boolean mirrorZ2 = this.mirrorZ;
         boolean mirrorX2 = this.mirrorX;
         FarmSetup source2 = this.source;
         return "FarmCopy(source=" + source2 + ", mirrorX=" + mirrorX2 + ", mirrorZ=" + mirrorZ2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.source.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.mirrorX);
         return idx * 31 + Boolean.hashCode(this.mirrorZ);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof FarmEditorFeature.FarmCopy)) {
            return false;
         } else {
            FarmEditorFeature.FarmCopy farmCopy = (FarmEditorFeature.FarmCopy)other;
            if (!Objects.equals(this.source, farmCopy.source)) {
               return false;
            } else {
               return !(this.mirrorX != farmCopy.mirrorX) && (this.mirrorZ == farmCopy.mirrorZ);
            }
         }
      }
   
      public FarmCopy(FarmSetup farmSetup) {
         this(farmSetup, false, false, 6, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}


   public interface Node {
      public static final class NodePrimary implements FarmEditorFeature.Node {
         public final int index;

         public NodePrimary(int index2) {
            this.index = index2;
         }

         public final int getIndex() {
            return this.index;
         }

         @Override
         public String toString() {
            return "Node(index=" + this.index + ")";
         }

         @Override
         public int hashCode() {
            return Integer.hashCode(this.index);
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof FarmEditorFeature.Node.NodePrimary)) {
               return false;
            } else {
               FarmEditorFeature.Node.NodePrimary nodePrimary = (FarmEditorFeature.Node.NodePrimary)other;
               return this.index == nodePrimary.index;
            }
         }
      }

      public static final class Lane implements FarmEditorFeature.Node {
         public final int after;

         public Lane(int after2) {
            this.after = after2;
         }

         public final int getAfter() {
            return this.after;
         }

         @Override
         public String toString() {
            return "Lane(after=" + this.after + ")";
         }

         @Override
         public int hashCode() {
            return Integer.hashCode(this.after);
         }

         @Override
         public boolean equals(Object other) {
            if (this == other) {
               return true;
            } else if (!(other instanceof FarmEditorFeature.Node.Lane)) {
               return false;
            } else {
               FarmEditorFeature.Node.Lane lane = (FarmEditorFeature.Node.Lane)other;
               return this.after == lane.after;
            }
         }
      }

      public static final class OutsideEntry implements FarmEditorFeature.Node {
         public static final FarmEditorFeature.Node.OutsideEntry INSTANCE = new FarmEditorFeature.Node.OutsideEntry();

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof FarmEditorFeature.Node.OutsideEntry);
         }

         @Override
         public String toString() {
            return "Outside";
         }

         @Override
         public int hashCode() {
            return 874816123;
         }
      }

      public static final class CloseLoopEntry implements FarmEditorFeature.Node {
         public static final FarmEditorFeature.Node.CloseLoopEntry INSTANCE = new FarmEditorFeature.Node.CloseLoopEntry();

         @Override
         public String toString() {
            return "CloseLoop";
         }

         @Override
         public int hashCode() {
            return 446950418;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof FarmEditorFeature.Node.CloseLoopEntry);
         }
      }

      public static final class AppendEntry implements FarmEditorFeature.Node {
         public static final FarmEditorFeature.Node.AppendEntry INSTANCE = new FarmEditorFeature.Node.AppendEntry();

         @Override
         public String toString() {
            return "Append";
         }

         @Override
         public int hashCode() {
            return 2116513668;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof FarmEditorFeature.Node.AppendEntry);
         }
      }

      public static final class StartEntry implements FarmEditorFeature.Node {
         public static final FarmEditorFeature.Node.StartEntry INSTANCE = new FarmEditorFeature.Node.StartEntry();

         @Override
         public String toString() {
            return "Start";
         }

         @Override
         public int hashCode() {
            return 916287160;
         }

         @Override
         public boolean equals(Object other) {
            return (this == other) || (other instanceof FarmEditorFeature.Node.StartEntry);
         }
      }
   }

   public final static class FarmEditorComposables {
      public static final FarmEditorFeature.FarmEditorComposables INSTANCE = new FarmEditorFeature.FarmEditorComposables();
      public static Function2 function = ComposableLambdaKt.composableLambdaInstance(-644858406, false, ((kotlin.jvm.functions.Function2) (composer, number) -> FarmEditorFeature.FarmEditorComposables.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit composeContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            FarmRouteEditorView.renderSection(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getFunction() {
         return function;
      }
   }
}
