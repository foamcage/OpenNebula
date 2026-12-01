package zip.nebula.client.feature.misc;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IndexedValue;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.Clock.System;
import kotlin.time.Duration;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.Instant;
import kotlinx.coroutines.CoroutineScope;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.ContainerScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BrewingStandBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.config.ConfigManager;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.ScreenOpenEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.bazaar.NpcSellSettings;
import zip.nebula.client.feature.economy.bazaar.NpcSellTarget;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.AlchemyModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.item.ItemRarity;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.menu.TradeFailureReason;
import zip.nebula.client.skyblock.menu.TradesMenuHelper;
import zip.nebula.client.skyblock.tab.TabListManager;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.kotlin.ClientCoroutineScope;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.MacroTravelSettings;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.BlockAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.rotation.core.RotationTarget;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.BlockQueryUtil;
import zip.nebula.client.util.world.CachedBlockAccessor;
import zip.nebula.client.util.world.MutableBlockEntry;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.misc.general.AlchemyMacroHudOverlay;
public final class AlchemyMacroFeature extends MacroBase implements FeatureBase {
   public static final AlchemyMacroFeature INSTANCE = new AlchemyMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static boolean active;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final MacroTravelSettings travelController = new MacroTravelSettings(INSTANCE);
   public static final MacroStatsTracker.NamedEntry brewsStartedStat = INSTANCE.getSessionStats().getText("Brews Started");
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
   public static final List ITEMS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Alchemy Stats", null, ((kotlin.jvm.functions.Function0) AlchemyMacroFeature::shouldAlchemyMacroSafe), null, AlchemyMacroFeature.AlchemyHudSingletons.INSTANCE.getComposeContent(), 10, null
      )
   );
   public static final String[] TEXT_ARRAY;
   public static final KeybindSetting toggleAlchemyMacroSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE,
      InputController.INSTANCE.getKeyFromCode(-1),
      "Toggle Alchemy Macro",
      "Assign a key to toggle the Alchemy Macro",
      ((kotlin.jvm.functions.Function1) boolVal -> AlchemyMacroFeature.handleAlchemyMacro(((java.lang.Boolean) boolVal).booleanValue())),
      null,
      null,
      48,
      null
   );
   public static final BannerSetting component = FeatureBase.decoratorSettingWithDefaults(
      INSTANCE,
      "How to setup",
      "1. Build the alchemy machine using our guide in the documentation\n2. Buy empty bottles at the Wizard NPC, stand in the water at the top of the machine and use Bottle Filler macro to fill the chests\n3. Buy a few stacks of nether warts, potion ingredients and optionally upgrade ingredients",
      null,
      null,
      null,
      null,
      60,
      null
   );
   public static final DropdownSetting upgradeIngredientDelegate;
   public static final ToggleSetting autoPickUpFinishedPotionsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Auto Pick Up Finished Potions", "Automatically collect finished potions from brewing stands", null, null, 24, null
   );
   public static final ToggleSetting autoPutWaterBottlesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Auto Put Water Bottles", "Automatically place water bottles into brewing stands", null, null, 24, null
   );
   public static final ToggleSetting autoPutIngredientsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Auto Put Ingredients", "Automatically place ingredients into brewing stands", null, null, 24, null
   );
   public static final Regex MOB_NAMETAG_REGEX = new Regex("\\[Lvl ([1-9]\\d?|100)] Witch\\b");
   public static final Map ENTRIES_BY_KEY;
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
   public static AlchemyMacroFeature.MacroState macroState = AlchemyMacroFeature.MacroState.Idle;
   public static final List ACTIVE_ITEMS = new ArrayList();
   public static AlchemyMacroFeature.BrewingStand brewingStand;
   public static boolean currentActive;
   public static RotationHandle rotationHandle;
   public static Vec3 targetPosition;
   public static final Set TRACKED_SET;

   private void updateAlchemyMacro() {
      if (rotationHandle != null) {
         rotationHandle.processTarget();
      }

      rotationHandle = null;
      targetPosition = null;
   }

   private void updatePotion() {
      List list;
      if (this.getUpgradeIngredient() == 0) {
         list = CollectionsKt.listOf("V Potion");
      } else {
         String[] strs = new String[]{"VI Potion", "VII Potion", "VIII Potion"};
         list = CollectionsKt.listOf(strs);
      }

      List list2 = list;
      TradesMenuHelper.INSTANCE
         .applyNPCSellTarget(
            new NpcSellTarget(list2),
            new NpcSellSettings(ItemRarity.LEGENDARY, ((Runnable) AlchemyMacroFeature::updateAlchemyMacroActive), ((kotlin.jvm.functions.Function1) tradeFailureReason -> AlchemyMacroFeature.handleTradeFailureReason((TradeFailureReason) tradeFailureReason)))
         );
   }

   public static final Unit handleText(String str) {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      return Unit.INSTANCE;
   }

   public void setActive(boolean flag) {
      active = flag;
   }

   public static final Unit handleAlchemyMacro(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   @Subscribe
   private void onScreenOpenEvent(ScreenOpenEvent screenOpenEvent) {
      if (macroState == AlchemyMacroFeature.MacroState.Working) {
         if (screenOpenEvent.getScreen() != null) {
            timeoutTimer.setBaseDuration(DurationKt.toDuration((long)300 + (long)(Math.random() * (double)250), DurationUnit.MILLISECONDS));
            timeoutTimer.reset();
         } else {
            brewingStand = null;
            timeoutTimer.setBaseDuration(DurationKt.toDuration((long)300 + (long)(Math.random() * (double)250), DurationUnit.MILLISECONDS));
            timeoutTimer.reset();
            currentActive = false;
         }
      }
   }

   private long resolveAlchemyMacro() {
      Iterator it = TabListManager.INSTANCE.getCurrentDisplayComponents().iterator();

      Integer intVal;
      while (true) {
         if (!it.hasNext()) {
            intVal = null;
            break;
         }

         label32: {
            Component component2 = (Component)it.next();
            MatchResult match = KotlinStringUtils.regexFind(MOB_NAMETAG_REGEX, NebulaRuntime.parseTextSecondary(component2.getString()));
            if (match != null) {
               List groups = match.getGroupValues();
               if (groups != null) {
                  String str = (String)groups.get(1);
                  if (str != null) {
                     intVal = StringsKt.toIntOrNull(str);
                     break label32;
                  }
               }
            }

            intVal = null;
         }

         Integer intVal2 = intVal;
         if (intVal2 != null) {
            intVal = intVal2;
            break;
         }
      }

      Integer intVal3 = intVal;
      if (intVal3 != null) {
         int idx = RangesKt.coerceIn((int)(intVal3), (int)(1), (int)(100));
         return DurationKt.toDuration((long)((double)20000 * (1.0 - (double)idx * 0.005)), DurationUnit.MILLISECONDS);
      } else {
         return DurationKt.toDuration(20, DurationUnit.SECONDS);
      }
   }

   private ItemStack resolveItemStack(int idx) {
      return SkyBlockMenuHelper.INSTANCE.resolveItemStack(idx);
   }

   private boolean computeBlockPos(BlockPos pos, Vec3 vec, Vec3 vec2) {
      if (vec2.distanceTo(vec) > 3.5) {
         return false;
      } else {
         BlockHitResult blockHitResult = RaycastUtil.raycastBlockByRotationDefault(
            RaycastUtil.INSTANCE, vec2, Rotation.COMPANION.resolveRotationSecondary(vec, vec2), 3.5, false, false, false, false, null, 248, null
         );
         return blockHitResult.getType() == Type.BLOCK && Objects.equals(blockHitResult.getBlockPos(), pos);
      }
   }

   private void handleMacroState(AlchemyMacroFeature.MacroState macroState2) {
      NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + macroState2);
      macroState = macroState2;
   }

   private Color resolveColor(AlchemyMacroFeature.BrewingStand brewingStand2) {
      float amount = RangesKt.coerceIn((float)KotlinStdlib.durationInWholeMillis(brewingStand2.getBrewingStand()) / 20000.0F, 0.0F, 1.0F);
      return Color.getHSBColor((1.0F - amount) * 0.33F, 1.0F, 1.0F);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!this.isPaused() && macroState == AlchemyMacroFeature.MacroState.Working && brewingStand != null && currentActive) {
         if (MinecraftAccessor.getInstance().gui.screen() instanceof ContainerScreen) {
            String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
            if ((textAlt != null) && (textAlt.contains("Brewing Stand"))) {
               if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary() && this.shouldAlchemyMacro()) {
                  this.handleMacroState(AlchemyMacroFeature.MacroState.Selling);
                  brewingStand = null;
                  currentActive = false;
                  SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                  this.updatePotion();
               } else {
                  this.updateAlchemyMacroDirect();
                  if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
                     if (this.shouldAlchemyMacroNow() || this.isAlchemyMacro() || this.hasAlchemyMacro()) {
                        ;
                     }
                  }
               }
            }
         }
      }
   }

   @Override
   public void onFullPause() {
      this.clearRuntimeState();
   }

   @Override
   public void resetTransientState() {
      this.clearRuntimeState();
      this.handleMacroState(AlchemyMacroFeature.MacroState.Idle);
      ACTIVE_ITEMS.clear();
   }

   private Integer resolveText(String str) {
      List itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
      int idx = 0;

      for (int i = itemsFallback.size(); idx < i; idx++) {
         if (!((ItemStack)itemsFallback.get(idx)).isEmpty()
            && StringsKt.equals(NebulaRuntime.parseTextSecondary(((ItemStack)itemsFallback.get(idx)).getHoverName().getString()), str, true)) {
            return idx;
         }
      }

      return null;
   }

   public final MacroStatsTracker.NamedEntry getBrewsStartedStat() {
      return brewsStartedStat;
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      Iterable iterable = ACTIVE_ITEMS;

      for (Object item : iterable) {
         AlchemyMacroFeature.BrewingStand brewingStand2 = (AlchemyMacroFeature.BrewingStand)item;
         BlockPos pos = brewingStand2.getPos();
         Vec3 vec = new Vec3((double)pos.getX() + 0.5, (double)pos.getY(), (double)pos.getZ() + 0.5);
         Pair pair;
         if (brewingStand2.shouldBrewingStand()) {
            String str = "(%.2f s)";
            Object[] objs = new Object[]{(float)KotlinStdlib.durationInWholeMillis(brewingStand2.getBrewingStand()) / 1000.0F};
            pair = TuplesKt.to(String.format(str, objs), INSTANCE.resolveColor(brewingStand2));
         } else {
            pair = TuplesKt.to("Ready", Color.GREEN);
         }

         Pair pair2 = pair;
         String text = (String)pair2.component1();
         Color color = (Color)pair2.component2();
         WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            render3DEvent,
            new Vec3(vec.x, vec.y + 1.8, vec.z),
            Component.literal(text),
            color,
            false,
            0.75,
            false,
            0.0F,
            null,
            224,
            null
         );
         if (brewingStand2.getPotionName().length() > 0) {
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               new Vec3(vec.x, vec.y + 1.5, vec.z),
               Component.literal(brewingStand2.getPotionName()),
               Color.CYAN,
               false,
               0.5,
               false,
               0.0F,
               null,
               224,
               null
            );
         }

         WorldRender3D.handleWorldRender(
            WorldRender3D.INSTANCE,
            render3DEvent,
            new AABB(pos),
            ColorUtil.withAlpha(Color.CYAN, 30),
            ColorUtil.withAlpha(Color.CYAN, 80),
            0.0,
            false,
            false,
            56,
            null
         );
      }
   }

   private boolean canText(String str) {
      String text = NebulaRuntime.parseTextSecondary(str);
      return this.getUpgradeIngredient() == 0
         ? text.endsWith("V Potion")
         : text.endsWith("VI Potion")
            || text.endsWith("VII Potion")
            || text.endsWith("VIII Potion");
   }


   private void updateAlchemyMacroNow() {
      this.setActive(false);
      if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
         if (MinecraftAccessor.getInstance().gui.screen() == null) {
            if (brewingStand != null && !currentActive) {
               this.handleBrewingStandNow(brewingStand);
            } else if (brewingStand == null) {
               if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary() && this.shouldAlchemyMacro()) {
                  this.handleMacroState(AlchemyMacroFeature.MacroState.Selling);
                  PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                  this.updateAlchemyMacro();
                  SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                  this.updatePotion();
               } else {
                  Vec3 vec = MinecraftAccessor.getPlayer().position();
                  double value = 14.0;
                  Object blocks = new Block[]{Blocks.BREWING_STAND};
                  Function2 isAnyBlock = BlockQueryUtil.isAnyBlock(((Block[]) blocks));
                  List list = new ArrayList();
                  Vec3 vec2 = vec;
                  int idx = (int)value + 1;
                  int x = (int)vec.x;
                  int y = (int)vec.y;
                  int z = (int)vec.z;
                  double value2 = value * value;
                  int index = x - idx;
                  int index2 = y - idx;
                  int index3 = z - idx;
                  int index4 = x + idx;
                  int index5 = y + idx;
                  int index6 = z + idx;
                  CachedBlockAccessor cachedBlockAccessor = new CachedBlockAccessor(MinecraftAccessor.getLevel());
                  BlockQueryUtil.forEachBlockInBox(cachedBlockAccessor, index, index2, index3, index4, index5, index6, mutableBlockEntry -> {
                      BlockState blockState = mutableBlockEntry.state;
                      BlockPos pos = mutableBlockEntry.pos;
                      double value3 = (double)pos.getX() + 0.5 - vec2.x;
                      double value4 = (double)pos.getY() + 0.5 - vec2.y;
                      double value5 = (double)pos.getZ() + 0.5 - vec2.z;
                      if (value3 * value3 + value4 * value4 + value5 * value5 <= value2 && (Boolean)isAnyBlock.invoke(pos, blockState)) {
                         list.add(mutableBlockEntry.toImmutablePos());
                      }
                  });

                  Iterable iterable = list;
                  Collection list2 = new ArrayList();

                  for (Object item : iterable) {
                     BlockPos pos2 = (BlockPos)item;
                     if (pos2.getY() == MinecraftAccessor.getPlayer().blockPosition().getY()) {
                        list2.add(item);
                     }
                  }

                  Iterable iterable2 = (List)list2;
                  Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable2, 10));

                  for (Object item2 : iterable2) {
                     BlockPos pos3 = (BlockPos)item2;
                     Iterable iterable3 = ACTIVE_ITEMS;
                     Iterator it = iterable3.iterator();

                     Object obj;
                     obj = null;
                     while (it.hasNext()) {

                        Object item5 = it.next();
                        AlchemyMacroFeature.BrewingStand brewingStand2 = (AlchemyMacroFeature.BrewingStand)item5;
                        if (Objects.equals(brewingStand2.getPos(), pos3)) {
                           obj = item5;
                           break;
                        }
                     }

                     obj = (AlchemyMacroFeature.BrewingStand)obj;
                     if ((AlchemyMacroFeature.BrewingStand)obj == null) {
                        AlchemyMacroFeature.BrewingStand brewingStand3 = new AlchemyMacroFeature.BrewingStand(pos3);
                        ACTIVE_ITEMS.add(brewingStand3);
                        obj = brewingStand3;
                     }

                     list3.add(obj);
                  }

                  Iterable iterable4 = (List)list3;
                  Collection list4 = new ArrayList();

                  for (Object item3 : iterable4) {
                     AlchemyMacroFeature.BrewingStand brewingStand4 = (AlchemyMacroFeature.BrewingStand)item3;
                     if (!brewingStand4.shouldBrewingStand()
                        && !Objects.equals(brewingStand4.getPotionName(), "\u00a7cMixed")
                        && !Objects.equals(brewingStand4.getPotionName(), "\u00a7cNo Ingredient")
                        && (!Objects.equals(brewingStand4.getPotionName(), "\u00a77Empty") || INSTANCE.shouldAlchemyMacroDirect())) {
                        list4.add(item3);
                     }
                  }

                  Iterable iterable5 = (List)list4;
                  Iterator it2 = iterable5.iterator();
                  Object item6;
                  if (!it2.hasNext()) {
                     item6 = null;
                  } else {
                     blocks = it2.next();
                     if (!it2.hasNext()) {
                        item6 = blocks;
                     } else {
                        Object brewingStand5 = (blocks);
                        double horizDist = WorldUtils.horizontalDistance(
                           WorldUtils.centerOf(((AlchemyMacroFeature.BrewingStand) brewingStand5).getPos()), MinecraftAccessor.getPlayer().position()
                        );

                        do {
                           Object item7 = it2.next();
                           AlchemyMacroFeature.BrewingStand brewingStand6 = (AlchemyMacroFeature.BrewingStand)item7;
                           double horizDist2 = WorldUtils.horizontalDistance(
                              WorldUtils.centerOf(brewingStand6.getPos()), MinecraftAccessor.getPlayer().position()
                           );
                           if (Double.compare(horizDist, horizDist2) > 0) {
                              blocks = item7;
                              horizDist = horizDist2;
                           }
                        } while (it2.hasNext());

                        item6 = blocks;
                     }
                  }

                  AlchemyMacroFeature.BrewingStand brewingStand7 = (AlchemyMacroFeature.BrewingStand)item6;
                  if (brewingStand7 == null) {
                     Iterable iterable6 = ACTIVE_ITEMS;
                     boolean matched;
                     if (iterable6 instanceof Collection && ((Collection)iterable6).isEmpty()) {
                        matched = true;
                     } else {
                        Iterator it3 = iterable6.iterator();

                        matched = true;
                        while (it3.hasNext()) {

                           Object item8 = it3.next();
                           AlchemyMacroFeature.BrewingStand brewingStand8 = (AlchemyMacroFeature.BrewingStand)item8;
                           if (!Objects.equals(brewingStand8.getPotionName(), "\u00a77Empty")
                                 && !Objects.equals(brewingStand8.getPotionName(), "\u00a7cMixed")
                                 && !Objects.equals(brewingStand8.getPotionName(), "\u00a7cNo Ingredient")
                              || brewingStand8.shouldBrewingStand()) {
                              matched = false;
                              break;
                           }
                        }
                     }

                     boolean matched2 = matched;
                     Iterable iterable7 = ACTIVE_ITEMS;
                     boolean matched3;
                     if (iterable7 instanceof Collection && ((Collection)iterable7).isEmpty()) {
                        matched3 = false;
                     } else {
                        Iterator it4 = iterable7.iterator();

                        matched3 = false;
                        while (it4.hasNext()) {

                           Object item9 = it4.next();
                           AlchemyMacroFeature.BrewingStand brewingStand9 = (AlchemyMacroFeature.BrewingStand)item9;
                           if (brewingStand9.shouldBrewingStand()) {
                              matched3 = true;
                              break;
                           }
                        }
                     }

                     boolean matched4 = matched3;
                     if (matched2 && !matched4) {
                        NebulaChatLogger.processTextSecondary(this.getMacroName(), "All brewing stands are empty or mixed. Disabling macro.");
                        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
                     }

                     PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                     this.updateAlchemyMacro();
                     this.setActive(true);
                  } else {
                     BlockPos pos4 = brewingStand7.getPos();
                     BlockPos[] posArr = new BlockPos[]{pos4.north(), pos4.south(), pos4.east(), pos4.west()};
                     Iterable iterable8 = CollectionsKt.listOf(posArr);
                     Collection list5 = new ArrayList();

                     for (Object item4 : iterable8) {
                        BlockPos pos5 = (BlockPos)item4;
                        if (WorldUtils.getBlockStateOrCached(pos5).isAir()
                           && WorldUtils.getBlockStateOrCached(pos5.above()).isAir()
                           && !WorldUtils.getBlockStateOrCached(pos5.below())
                              .getCollisionShape(MinecraftAccessor.getLevel(), pos5.below())
                              .isEmpty()) {
                           list5.add(item4);
                        }
                     }

                     Iterable iterable9 = (List)list5;
                     Iterator it5 = iterable9.iterator();
                     if (!it5.hasNext()) {
                        item6 = null;
                     } else {
                        Object item10 = it5.next();
                        if (!it5.hasNext()) {
                           item6 = item10;
                        } else {
                           BlockPos pos6 = (BlockPos)item10;
                           double value6 = WorldUtils.distanceFromCorner(pos6, MinecraftAccessor.getPlayer().position());

                           do {
                              Object item11 = it5.next();
                              BlockPos pos7 = (BlockPos)item11;
                              double value7 = WorldUtils.distanceFromCorner(pos7, MinecraftAccessor.getPlayer().position());
                              if (Double.compare(value6, value7) > 0) {
                                 item10 = item11;
                                 value6 = value7;
                              }
                           } while (it5.hasNext());

                           item6 = item10;
                        }
                     }

                     BlockPos pos8 = (BlockPos)item6;
                     BlockPos pos9 = pos8 != null ? pos8.below() : null;
                     if (pos9 == null) {
                        PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                     } else {
                        HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
                        BlockPos pos10 = hitResult instanceof BlockHitResult
                           ? (hitResult instanceof BlockHitResult ? (BlockHitResult)hitResult : null).getBlockPos()
                           : null;
                        if (Objects.equals(pos10, brewingStand7.getPos())) {
                           HitResult hitResult2 = MinecraftAccessor.getInstance().hitResult;
                           if ((
                                    hitResult2 instanceof BlockHitResult
                                       ? (hitResult2 instanceof BlockHitResult ? (BlockHitResult)hitResult2 : null).getDirection()
                                       : null
                                 )
                                 == Direction.UP
                              && WorldUtils.getBlockStateOrCached(pos10).getBlock() instanceof BrewingStandBlock) {
                              timeoutTimer.setBaseDuration(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
                              timeoutTimer.reset();
                              if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                                 PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
                              }

                              InputController.INSTANCE.rightClick();
                              this.updateAlchemyMacro();
                              brewingStand = brewingStand7;
                              return;
                           }
                        }

                        NebulaChatLogger.logText(this.getMacroName(), pos9.toString());
                        item6 = PathfindingEngine.INSTANCE;
                        SpatialTarget spatialTarget = SpatialTargetFactory.fromBlockPos(pos9);
                        MacroTravelSettings travelConfig2 = this.getTravelConfig();
                        WalkSettings walkSettings = new WalkSettings(true);
                        Runnable task = AlchemyMacroFeature::updateAlchemyMacroFast;
                        PathfindingEngine.handlePathfindingEngineExtra(
                           (PathfindingEngine)item6,
                           spatialTarget,
                           travelConfig2,
                           new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> AlchemyMacroFeature.handleText((java.lang.String) str)), 0.3, walkSettings),
                           null,
                           8,
                           null
                        );
                        if (targetPosition != null) {
                           Vec3 vec3 = targetPosition;
                           RotationTarget rotationTarget = rotationHandle != null ? rotationHandle.getClientInterface() : null;
                           item6 = Objects.equals(
                                    rotationTarget instanceof BlockAim
                                       ? (rotationTarget instanceof BlockAim ? (BlockAim)rotationTarget : null).getPos()
                                       : null,
                                    brewingStand7.getPos()
                                 )
                                 && canAlchemyMacroFeature(INSTANCE, brewingStand7.getPos(), vec3, null, 4, null)
                              ? vec3
                              : null;
                        } else {
                           item6 = null;
                        }

                        Vec3 vec4 = (Vec3)item6;
                        item6 = vec4;
                        if (vec4 == null) {
                           item6 = this.resolvePosition(brewingStand7.getPos());
                           if (item6 == null) {
                              if (PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
                                 return;
                              }

                              timeoutTimer.setBaseDuration(DurationKt.toDuration(200, DurationUnit.MILLISECONDS));
                              timeoutTimer.reset();
                              return;
                           }
                        }

                        Vec3 vec5 = (Vec3)item6;
                        targetPosition = vec5;
                        rotationHandle = RotationController.invokeWithDefaults(
                           RotationController.INSTANCE,
                           new BlockAim(brewingStand7.getPos(), vec5),
                           new AimSettings(0.8),
                           false,
                           4,
                           null
                        );
                     }
                  }
               }
            }
         }
      }
   }

   public static final void updateAlchemyMacroSafe() {
      timeoutTimer.setBaseDuration(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
      timeoutTimer.reset();
      InputController.INSTANCE.rightClick();
   }

   public final boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private boolean isAlchemyMacro() {
      if (brewingStand == null) {
         return false;
      } else {
         Object stack = this.resolveItemStack(13);
         if (stack == null) {
            return false;
         } else {
            ItemStack stack2 = ((ItemStack) stack);
            if (!stack2.isEmpty()) {
               brewingStand.setIngredientName(stack2.getHoverName().getString());
               return false;
            } else {
               brewingStand.setIngredientName("");
               if (!brewingStand.shouldBrewingStand() && this.getAutoPutIngredients()) {
                  String str = NebulaRuntime.parseTextSecondary(brewingStand.getPotionName());
                  if (!this.canText(str)
                     && !str.contains("Water Bottle")
                     && !str.contains("Awkward Potion")
                     && !Objects.equals(brewingStand.getPotionName(), "\u00a77Empty")
                     && !Objects.equals(brewingStand.getPotionName(), "\u00a7cMixed")
                     && !Objects.equals(brewingStand.getPotionName(), "\u00a7cNo Ingredient")
                     && this.getUpgradeIngredient() != 0) {
                     String text = TEXT_ARRAY[this.getUpgradeIngredient()];
                     if (this.resolveText(text) != null) {
                        this.handleText(13, text, 250L);
                        return true;
                     } else {
                        NebulaChatLogger.processTextSecondary(this.getMacroName(), "Cannot find " + text + "! Disabling...");
                        MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
                        return false;
                     }
                  } else {
                     Map map = (Map)ENTRIES_BY_KEY.get(str);
                     if (map != null) {
                        Iterable keys = map.keySet();
                        Iterator it = keys.iterator();

                        stack = null;
                        while (it.hasNext()) {
                              Object obj = it.next();
                              String text2 = (String)obj;
                              if (INSTANCE.resolveText(text2) == null) {
                                 continue;
                              }

                              stack = obj;
                              break;
                           }

                        Object text3 = (stack);
                        if (text3 == null) {
                           brewingStand.setPotionName("\u00a7cNo Ingredient");
                           NebulaChatLogger.processText(this.getMacroName(), "No ingredients for " + str + ", ignoring this stand.");
                           SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                           timeoutTimer.setBaseDuration(DurationKt.toDuration((long)300 + (long)(Math.random() * (double)250), DurationUnit.MILLISECONDS));
                           timeoutTimer.reset();
                           return true;
                        } else {
                           this.handleText(13, ((String) text3), 250L);
                           return true;
                        }
                     } else if (Objects.equals(str, NebulaRuntime.parseTextSecondary("\u00a77Empty"))) {
                        return false;
                     } else {
                        brewingStand.setPotionName("\u00a7cNo Ingredient");
                        NebulaChatLogger.processText(this.getMacroName(), "No recipe for " + str + ", ignoring this stand.");
                        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                        timeoutTimer.setBaseDuration(DurationKt.toDuration((long)300 + (long)(Math.random() * (double)250), DurationUnit.MILLISECONDS));
                        timeoutTimer.reset();
                        return true;
                     }
                  }
               } else {
                  return false;
               }
            }
         }
      }
   }

   @Subscribe
   private void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (brewingStand != null) {
         if (!inventoryOpened.getInventory().getText().contains("Brewing Stand")) {
            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            brewingStand = null;
            currentActive = false;
            timeoutTimer.setBaseDuration(DurationKt.toDuration((long)300 + (long)(Math.random() * (double)250), DurationUnit.MILLISECONDS));
            timeoutTimer.reset();
         } else {
            currentActive = true;
            timeoutTimer.setBaseDuration(DurationKt.toDuration((long)300 + (long)(Math.random() * (double)250), DurationUnit.MILLISECONDS));
            timeoutTimer.reset();
         }
      }
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd1030} ({@code Java_zip_nebula_client_lllIIIIlllllllIlllIIIIIIlIlllllIlIIIIlllIIIIIIIlIlIlIllIlIIllIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIIIIlllllllIlllIIIIIIlIlllllIlIIIIlllIIIIIIIlIlIlIllIlIIllIll}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();

   private boolean shouldAlchemyMacro() {
      Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
      boolean flag;
      if (itemsFallback instanceof Collection && ((Collection)itemsFallback).isEmpty()) {
         flag = false;
      } else {
         Iterator it = itemsFallback.iterator();

         flag = false;
         while (it.hasNext()) {

            Object obj = it.next();
            ItemStack stack = (ItemStack)obj;
            if (!stack.isEmpty() && stack.getHoverName().getString().contains("Potion")) {
               flag = true;
               break;
            }
         }
      }

      return flag;
   }



   @Override
   public void clearRuntimeState() {
      brewingStand = null;
      currentActive = false;
      this.updateAlchemyMacro();
      RotationController.INSTANCE.stopTask();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
   }

   @Subscribe
   private void onStartAlt(ClientTickEvent.Start start) {
      if (!this.isPaused()) {
         switch (macroState) {
            case Idle:
               this.handleMacroState(AlchemyMacroFeature.MacroState.Working);
               break;
            case Working:
               this.updateAlchemyMacroNow();
            case Selling:
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   public static final void handleBrewingStand(AlchemyMacroFeature.BrewingStand brewingStand2) {
      if (brewingStand == brewingStand2) {
         INSTANCE.updateAlchemyMacroCached();
      }
   }

   private void updateAlchemyMacroDirect() {
      ItemStack[] stacks = new ItemStack[]{this.resolveItemStack(38), this.resolveItemStack(40), this.resolveItemStack(42)};
      List list = CollectionsKt.listOf(stacks);
      Iterable iterable = CollectionsKt.filterNotNull(list);
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         ItemStack stack = (ItemStack)item;
         if (!stack.isEmpty()) {
            list2.add(item);
         }
      }

      List list3 = (List)list2;
      Iterable iterable2 = list;
      boolean matched = false;
      boolean matched2;
      if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
         matched2 = true;
      } else {
         Iterator it = iterable2.iterator();

         matched2 = true;
         while (it.hasNext()) {

            Object obj = it.next();
            ItemStack stack2 = (ItemStack)obj;
            if (stack2 != null && !stack2.isEmpty()) {
               matched2 = false;
               break;
            }
         }
      }

      boolean matched3 = matched2;
      List list4;
      if (this.getUpgradeIngredient() == 0) {
         list4 = CollectionsKt.listOf("V Potion");
      } else {
         String[] strs = new String[]{"VI Potion", "VII Potion", "VIII Potion"};
         list4 = CollectionsKt.listOf(strs);
      }

      List list5 = list4;
      Iterable iterable3 = list;
      if (iterable3 instanceof Collection && ((Collection)iterable3).isEmpty()) {
         matched2 = false;
      } else {
         Iterator it2 = iterable3.iterator();

         while (true) {
            if (!it2.hasNext()) {
               matched2 = false;
               break;
            }

            label135: {
               Object item2 = it2.next();
               ItemStack stack3 = (ItemStack)item2;
               if (stack3 != null) {
                  Component hoverName = stack3.getHoverName();
                  if (hoverName != null) {
                     String text = hoverName.getString();
                     if (text != null) {
                        matched2 = NebulaRuntime.valueWithDefaultsAlt(text, list5, false, 2, null);
                        break label135;
                     }
                  }
               }

               matched2 = false;
            }

            if (matched2) {
               matched2 = true;
               break;
            }
         }
      }

      label125: {
         matched = matched2;
         if (list3.size() > 1) {
            Iterable iterable4 = list3;
            if (iterable4 instanceof Collection && ((Collection)iterable4).isEmpty()) {
               matched2 = true;
            } else {
               Iterator it3 = iterable4.iterator();

               matched2 = true;
               while (it3.hasNext()) {

                  Object item3 = it3.next();
                  ItemStack stack4 = (ItemStack)item3;
                  if (!Objects.equals(stack4.getHoverName().getString(), ((ItemStack)CollectionsKt.first(list3)).getHoverName().getString())) {
                     matched2 = false;
                     break;
                  }
               }
            }

            if (!matched2) {
               matched2 = false;
               break label125;
            }
         }

         matched2 = true;
      }

      boolean matched4 = matched2;
      if (brewingStand != null) {
         String str;
         if (!matched4 && list3.size() > 1 && !matched) {
            str = "\u00a7cMixed";
         } else if (matched3) {
            str = "\u00a77Empty";
         } else {
            label179: {
               ItemStack stack5 = (ItemStack)CollectionsKt.firstOrNull(list3);
               if (stack5 != null) {
                  Component hoverName2 = stack5.getHoverName();
                  if (hoverName2 != null) {
                     str = hoverName2.getString();
                     if (str != null) {
                        break label179;
                     }
                  }
               }

               str = "\u00a77Empty";
            }
         }

         brewingStand.setPotionName(str);
      }
   }

   private boolean hasAlchemyMacro() {
      Object obj = null;
      if (brewingStand != null) {
         String potionName = brewingStand.getPotionName();
         if (potionName != null) {
            label99: {
               String str = potionName;
               switch (str.hashCode()) {
                  case -469055811:
                     if (str.equals("\u00a77Empty")) {
                        break label99;
                     }
                     break;
                  case -745868:
                     if (str.equals("\u00a7cNo Ingredient")) {
                        break label99;
                     }
                     break;
                  case 797903039:
                     if (str.equals("\u00a7cMixed")) {
                        break label99;
                     }
               }

               Integer[] intVals = new Integer[]{38, 40, 42, 13};
               List list = CollectionsKt.listOf(intVals);
               Iterable iterable = list;
               boolean flag;
               if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                  flag = true;
               } else {
                  label97: {
                     for (Object item : iterable) {
                        int idx = ((Number)item).intValue();
                        ItemStack stack = INSTANCE.resolveItemStack(idx);
                        if (!(stack != null) || (stack.isEmpty())) {
                           flag = false;
                           break label97;
                        }
                     }

                     flag = true;
                  }
               }

               if (!flag) {
                  return false;
               }

               if (brewingStand != null) {
                  String text;
                  label62: {
                     obj = brewingStand;
                     ItemStack stack2 = INSTANCE.resolveItemStack(13);
                     if (stack2 != null) {
                        Component hoverName = stack2.getHoverName();
                        if (hoverName != null) {
                           text = hoverName.getString();
                           if (text != null) {
                              break label62;
                           }
                        }
                     }

                     text = "";
                  }

                  ((AlchemyMacroFeature.BrewingStand)(obj)).setIngredientName(text);
                  ((AlchemyMacroFeature.BrewingStand)(obj)).setBrewingStand(INSTANCE.resolveAlchemyMacro());
               }

               brewsStartedStat.applyDistance(1.0);
               NebulaChatLogger.logText(this.getMacroName(), "All slots filled, brew started!");
               SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
               brewingStand = null;
               timeoutTimer.setBaseDuration(DurationKt.toDuration((long)300 + (long)(Math.random() * (double)250), DurationUnit.MILLISECONDS));
               timeoutTimer.reset();
               return true;
            }

            SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
            brewingStand = null;
            timeoutTimer.setBaseDuration(DurationKt.toDuration((long)300 + (long)(Math.random() * (double)250), DurationUnit.MILLISECONDS));
            timeoutTimer.reset();
            return true;
         }
      }

      return false;
   }

   private boolean getAutoPickUpFinishedPotions() {
      return (Boolean)autoPickUpFinishedPotionsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
      if (str.startsWith("SKILL LEVEL UP Alchemy 49")) {
         NebulaChatLogger.processTextAlternate(this.getMacroName(), "Maxed out Alchemy skill! Disabling the macro.");
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
      }
   }

   @Override
   public boolean shouldReturnBack() {
      return active;
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleAlchemyMacroSetting;
   }

   private boolean getAutoPutWaterBottles() {
      return (Boolean)autoPutWaterBottlesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfd1030} ({@code Java_zip_nebula_client_lllIIIIlllllllIlllIIIIIIlIlllllIlIIIIlllIIIIIIIlIlIlIllIlIIllIll__00024obliqa})
    * Original Class: {@code zip/nebula/client/lllIIIIlllllllIlllIIIIIIlIlllllIlIIIIlllIIIIIIIlIlIlIllIlIIllIll}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   private boolean getAutoPutIngredients() {
      return (Boolean)autoPutIngredientsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }


   private void handleBrewingStandNow(AlchemyMacroFeature.BrewingStand brewingStand2) {
      if (!RotationController.INSTANCE.isRunning()) {
         Vec3 vec = this.resolvePosition(brewingStand2.getPos());
         if (vec == null) {
            this.updateAlchemyMacroCached();
         } else {
            Vec3 vec2 = vec;
            RotationController.invokeWithDefaults(
               RotationController.INSTANCE,
               new BlockAim(brewingStand2.getPos(), vec2),
               new AimSettings(false, ((Runnable) () -> AlchemyMacroFeature.handleBrewingStand(brewingStand2)), ((Runnable) AlchemyMacroFeature::updateAlchemyMacroSafe)),
               false,
               4,
               null
            );
         }
      }
   }

   private Integer resolveTextNow(String str) {

      for (IndexedValue indexed : ((Iterable<kotlin.collections.IndexedValue>)(SkyBlockMenuHelper.INSTANCE.getItemsAlt()))) {
         int idx = indexed.component1();
         ItemStack stack = (ItemStack)indexed.component2();
         if (!stack.isEmpty() && StringsKt.equals(NebulaRuntime.parseTextSecondary(stack.getHoverName().getString()), str, true)) {
            return idx;
         }
      }

      return null;
   }

   private boolean shouldAlchemyMacroNow() {
      Pair[] pairs = new Pair[]{TuplesKt.to(38, 0L), null, null};
      pairs[1] = TuplesKt.to(40, 0L);
      pairs[2] = TuplesKt.to(42, 500L);

      for (Pair pair : CollectionsKt.listOf(pairs)) {
         int idx = ((Number)pair.component1()).intValue();
         long val = ((Number)pair.component2()).longValue();
         ItemStack stack = this.resolveItemStack(idx);
         if (stack == null) {
            return false;
         }

         ItemStack stack2 = stack;
         stack = this.resolveItemStack(13);
         if (stack == null) {
            return false;
         }

         ItemStack stack3 = stack;
         if (this.getAutoPickUpFinishedPotions() && !stack2.isEmpty() && this.canText(stack2.getHoverName().getString())) {
            SkyBlockMenuHelper.INSTANCE.updateCountAlt(idx, ClickAction.PRIMARY, ContainerInput.QUICK_MOVE);
            timeoutTimer.setBaseDuration(DurationKt.toDuration(250L + val, DurationUnit.MILLISECONDS));
            timeoutTimer.reset();
            return true;
         }

         if (stack2.isEmpty()
            && (stack3.isEmpty() || !Objects.equals(stack3.getHoverName().getString(), "Water Bottle"))
            && this.getAutoPutWaterBottles()
            && this.resolveText("Water Bottle") != null) {
            this.handleText(idx, "Water Bottle", 250L + val);
            return true;
         }
      }

      return false;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }











   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   private Vec3 resolvePosition(BlockPos pos) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      Vec3 vec = null;
      double MAX_VALUE = Double.MAX_VALUE;

      for (Vec3 vec2 : ((Iterable<Vec3>)(TRACKED_SET))) {
         Vec3 vec3 = new Vec3((double)pos.getX() + vec2.x, (double)pos.getY() + vec2.y, (double)pos.getZ() + vec2.z);
         double distance = eyePosition.distanceTo(vec3);
         if (!(distance > 3.5) && !(distance > MAX_VALUE) && this.computeBlockPos(pos, vec3, eyePosition)) {
            MAX_VALUE = distance;
            vec = vec3;
         }
      }

      return vec;
   }

   public static final boolean shouldAlchemyMacroSafe() {
      return INSTANCE.getShowHud();
   }

   public AlchemyMacroFeature() {
      super("Alchemy Macro", AlchemyModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(AlchemyMacroFeature.class, "showHud", "getShowHud()Z", 0),
         new PropertyReference1Impl(AlchemyMacroFeature.class, "setupInfo", "getSetupInfo()Lkotlin/Unit;", 0),
         new PropertyReference1Impl(AlchemyMacroFeature.class, "upgradeIngredient", "getUpgradeIngredient()I", 0),
         new PropertyReference1Impl(AlchemyMacroFeature.class, "autoPickUpFinishedPotions", "getAutoPickUpFinishedPotions()Z", 0),
         new PropertyReference1Impl(AlchemyMacroFeature.class, "autoPutWaterBottles", "getAutoPutWaterBottles()Z", 0),
         new PropertyReference1Impl(AlchemyMacroFeature.class, "autoPutIngredients", "getAutoPutIngredients()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      String[] strs = new String[]{"None", "Enchanted Redstone Lamp", "Enchanted Glowstone", "Enchanted Glowstone Dust"};
      TEXT_ARRAY = strs;
      upgradeIngredientDelegate = FeatureBase.selectorSettingWithDefaults(
         INSTANCE, 0, "Upgrade Ingredient", "Ingredient used to upgrade potions beyond base level", TEXT_ARRAY, null, null, 48, null
      );
      Pair[] pairs = new Pair[2];
      Pair[] pairs2 = new Pair[]{TuplesKt.to("Nether Wart", 5), TuplesKt.to("Enchanted Fermented Spider Eye", 15000)};
      pairs[0] = TuplesKt.to("Water Bottle", MapsKt.mapOf(pairs2));
      pairs2 = new Pair[]{
         TuplesKt.to("Enchanted Blaze Rod", 23000),
         TuplesKt.to("Enchanted Cooked Mutton", 15000),
         TuplesKt.to("Enchanted Sugar Cane", 15000),
         TuplesKt.to("Enchanted Gold Block", 15000),
         TuplesKt.to("Enchanted Cookie", 12000)
      };
      pairs[1] = TuplesKt.to("Awkward Potion", MapsKt.mapOf(pairs2));
      ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
      Vec3[] vecs = new Vec3[]{
         new Vec3(0.25, 0.125, 0.25),
         new Vec3(0.25, 0.125, 0.5),
         new Vec3(0.25, 0.125, 0.75),
         new Vec3(0.5, 0.125, 0.25),
         new Vec3(0.5, 0.125, 0.5),
         new Vec3(0.5, 0.125, 0.75),
         new Vec3(0.75, 0.125, 0.25),
         new Vec3(0.75, 0.125, 0.5),
         new Vec3(0.75, 0.125, 0.75)
      };
      TRACKED_SET = SetsKt.setOf(vecs);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfd1030}
    * JNI Export: {@code Java_zip_nebula_client_lllIIIIlllllllIlllIIIIIIlIlllllIlIIIIlllIIIIIIIlIlIlIllIlIIllIll__00024obliqa}
    * Original Class: {@code zip/nebula/client/lllIIIIlllllllIlllIIIIIIlIlllllIlIIIIlllIIIIIIIlIlIlIllIlIIllIll}
    */
   private static native void $obliqa();

   @Override
   public MacroTravelSettings getTravelConfig() {
      return travelController;
   }

   public static final void updateAlchemyMacroFast() {
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
   }

   private boolean shouldAlchemyMacroDirect() {
      List itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
      Iterable iterable = itemsFallback;
      int idx = 0;
      Collection list = new ArrayList();

      for (Object item : iterable) {
         ItemStack stack = (ItemStack)item;
         if (Objects.equals(SkyBlockItemUtils.resolveText(stack), "WATER_BOTTLE")) {
            list.add(item);
         }
      }

      iterable = (List)list;
      idx = 0;

      for (Object item2 : iterable) {
         ItemStack stack2 = (ItemStack)item2;
         int count = stack2.getCount();
         idx += count;
      }

      Iterable iterable2 = itemsFallback;
      int index = 0;
      Collection list2 = new ArrayList();

      for (Object item3 : iterable2) {
         ItemStack stack3 = (ItemStack)item3;
         if (Objects.equals(SkyBlockItemUtils.resolveText(stack3), "POTION_AWKWARD")) {
            list2.add(item3);
         }
      }

      Iterable iterable3 = (List)list2;
      index = 0;

      for (Object item4 : iterable3) {
         ItemStack stack4 = (ItemStack)item4;
         int count2 = stack4.getCount();
         index += count2;
      }

      return idx >= 3 || index >= 3;
   }

   private void updateAlchemyMacroCached() {
      brewingStand = null;
      currentActive = false;
      timeoutTimer.setBaseDuration(DurationKt.toDuration(200, DurationUnit.MILLISECONDS));
      timeoutTimer.reset();
   }

   public static boolean canAlchemyMacroFeature(AlchemyMacroFeature alchemyMacroFeature, BlockPos pos, Vec3 vec, Vec3 vec2, int idx, Object obj) {
      if ((idx & 4) != 0) {
         vec2 = MinecraftAccessor.getPlayer().getEyePosition();
      }

      return alchemyMacroFeature.computeBlockPos(pos, vec, vec2);
   }

   private void handleText(int idx, String str, long longVal) {
      if (CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)) {
         Integer intVal = this.resolveTextNow(str);
         if (intVal != null) {
            int index = intVal;
            ItemStack itemStack = MinecraftAccessor.getPlayer().containerMenu.getSlot(index).getItem();
            int count = itemStack.getCount();
            NebulaChatLogger.logText(this.getMacroName(), "Putting " + str + " in slot " + idx + " from slot " + index);
            if (count == 1) {
               SkyBlockMenuHelper.INSTANCE.updateCountAlt(index, ClickAction.PRIMARY, ContainerInput.QUICK_MOVE);
               timeoutTimer.setBaseDuration(DurationKt.toDuration(longVal, DurationUnit.MILLISECONDS));
               timeoutTimer.reset();
            } else {
               SkyBlockMenuHelper.INSTANCE.updateCountAlt(index, ClickAction.PRIMARY, ContainerInput.PICKUP);
               timeoutTimer.setBaseDuration(DurationKt.toDuration(longVal, DurationUnit.MILLISECONDS));
               timeoutTimer.reset();
               CoroutineUtils.launch(ClientCoroutineScope.getCLIENT_SCOPE(), new AlchemyMacroFeature.DelayedTaskCoroutine(longVal, idx, null));
            }
         }
      }
   }

   public static final AlchemyMacroFeature.BrewingStand getBrewingStand() {
      return brewingStand;
   }

   private int getUpgradeIngredient() {
      return ((Number)upgradeIngredientDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2])).intValue();
   }

   public final String getText() {
      return switch (macroState) {
         case Idle -> "Idle";
         case Working -> brewingStand != null ? "Brewing" : "Searching";
         case Selling -> "Selling";
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   @Subscribe
   private void onInventoryUpdated(InventoryEvent.InventoryUpdated inventoryUpdated) {
      if (brewingStand != null && MinecraftAccessor.getInstance().gui.screen() != null) {
         String textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
         if ((textAlt != null) && (textAlt.contains("Brewing Stand"))) {
            ItemStack stack = this.resolveItemStack(22);
            if (stack != null) {
               ItemStack stack2 = stack;
               if (stack2.isEmpty()) {
                  if (brewingStand != null) {
                     brewingStand.updateBrewingStand();
                  }
               } else {
                  try {
                     float amount = Float.parseFloat(
                        NebulaRuntime.parseTextSecondary(stack2.getHoverName().getString()).replace("s", "")
                     );
                     long val = DurationKt.toDuration((long)(amount * (float)1000), DurationUnit.MILLISECONDS);
                     if (brewingStand.getBrewEndTime().compareTo(Instant.Companion.getDISTANT_PAST()) <= 0 || !brewingStand.shouldBrewingStand()) {
                        brewingStand.setBrewingStand(val);
                     }

                     if (brewingStand.shouldBrewingStand()) {
                        SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                        brewingStand = null;
                        timeoutTimer.setBaseDuration(DurationKt.toDuration((long)300 + (long)(Math.random() * (double)250), DurationUnit.MILLISECONDS));
                        timeoutTimer.reset();
                     }
                  } catch (NumberFormatException ex) {
                     if (brewingStand != null) {
                        brewingStand.updateBrewingStand();
                     }
                  }
               }
            }
         }
      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (worldChangeEvent.getWorld() == null) {
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
      }
   }


   public static final void updateAlchemyMacroActive() {
      NebulaChatLogger.logText(INSTANCE.getMacroName(), "Sold all potions!");
      INSTANCE.handleMacroState(AlchemyMacroFeature.MacroState.Idle);
   }

   public static final Unit handleTradeFailureReason(TradeFailureReason tradeFailureReason) {
      NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Failed to sell potions!");
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      return Unit.INSTANCE;
   }

   public static enum MacroState {
      Idle,
      Working,
      Selling;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class BrewingStand {
      public final BlockPos pos;
      public String potionName;
      public String ingredientName;
      public Instant brewEndTime;

      public BrewingStand(BlockPos pos2, String potionName2, String ingredientName2, Instant brewEndTime2) {
         this.pos = pos2;
         this.potionName = potionName2;
         this.ingredientName = ingredientName2;
         this.brewEndTime = brewEndTime2;
      }

      public BrewingStand(BlockPos pos2, String str, String str2, Instant instant, int idx, DefaultConstructorMarker defaultMarker) {
         if ((idx & 2) != 0) {
            str = "";
         }

         if ((idx & 4) != 0) {
            str2 = "";
         }

         if ((idx & 8) != 0) {
            instant = Instant.Companion.getDISTANT_PAST();
         }

         this(pos2, str, str2, instant);
      }

      public final BlockPos getPos() {
         return this.pos;
      }

      public final String getPotionName() {
         return this.potionName;
      }

      public final void setPotionName(String potionName2) {
         this.potionName = potionName2;
      }

      public final void setIngredientName(String ingredientName2) {
         this.ingredientName = ingredientName2;
      }

      public final Instant getBrewEndTime() {
         return this.brewEndTime;
      }

      public final boolean shouldBrewingStand() {
         return System.INSTANCE.now().compareTo(this.brewEndTime) < 0;
      }

      public final long getBrewingStand() {
         return KotlinStdlib.durationUnbox((Duration)RangesKt.coerceAtLeast(
               KotlinStdlib.durationBox(KotlinStdlib.instantMinus(this.brewEndTime, System.INSTANCE.now())),
               KotlinStdlib.durationBox(KotlinStdlib.durationZero())
            ));
      }

      public final void setBrewingStand(long longVal) {
         this.brewEndTime = KotlinStdlib.instantPlus(System.INSTANCE.now(), longVal);
      }

      public final void updateBrewingStand() {
         this.brewEndTime = Instant.Companion.getDISTANT_PAST();
      }

      @Override
      public String toString() {
         Instant brewEndTime2 = this.brewEndTime;
         String ingredientName2 = this.ingredientName;
         String potionName2 = this.potionName;
         BlockPos pos2 = this.pos;
         return "BrewingStand(pos=" + pos2 + ", potionName=" + potionName2 + ", ingredientName=" + ingredientName2 + ", brewEndTime=" + brewEndTime2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.pos.hashCode();
         idx = idx * 31 + this.potionName.hashCode();
         idx = idx * 31 + this.ingredientName.hashCode();
         return idx * 31 + this.brewEndTime.hashCode();
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof AlchemyMacroFeature.BrewingStand)) {
            return false;
         } else {
            AlchemyMacroFeature.BrewingStand brewingStand2 = (AlchemyMacroFeature.BrewingStand)other;
            if (!Objects.equals(this.pos, brewingStand2.pos)) {
               return false;
            } else if (!Objects.equals(this.potionName, brewingStand2.potionName)) {
               return false;
            } else {
               return (Objects.equals(this.ingredientName, brewingStand2.ingredientName)) && (Objects.equals(this.brewEndTime, brewingStand2.brewEndTime));
            }
         }
      }
   
      public BrewingStand(BlockPos pos2) {
         this(pos2, (String) null, (String) null, (kotlin.time.Instant) null, 14, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}

   

   public static final class DelayedTaskCoroutine extends SuspendLambda implements Function2<Object, Object, Object> {
      public int label;
      public final long lastTimestamp;
      public final int counter;

      public DelayedTaskCoroutine(long lastTimestamp2, int counter2, Continuation continuation) {
         super(2, continuation);
         this.lastTimestamp = lastTimestamp2;
         this.counter = counter2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               long val = DurationKt.toDuration(this.lastTimestamp / (long)2, DurationUnit.MILLISECONDS);
               Continuation continuation = this;
               this.label = 1;
               if (KotlinStdlib.delayDuration(val, continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         if (AlchemyMacroFeature.getBrewingStand() == null) {
            return Unit.INSTANCE;
         } else {
            SkyBlockMenuHelper.INSTANCE.updateCountAlt(this.counter, ClickAction.SECONDARY, ContainerInput.PICKUP);
            return Unit.INSTANCE;
         }
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new AlchemyMacroFeature.DelayedTaskCoroutine(this.lastTimestamp, this.counter, continuation);
      }

      public final Object resolveCoroutineScope(CoroutineScope scope, Continuation continuation) {
         return ((AlchemyMacroFeature.DelayedTaskCoroutine)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.resolveCoroutineScope((CoroutineScope)obj, (Continuation)obj2);
      }
   }

   public final static class AlchemyHudSingletons {
      public static final AlchemyMacroFeature.AlchemyHudSingletons INSTANCE;
      public static Function2 composeContent;


      public static boolean shouldHudSingletons() {
         return false;
      }

      public static final Unit renderAlchemyHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            AlchemyMacroHudOverlay.renderAlchemyMacro(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      static {
         if (shouldHudSingletons()) {
         }

         INSTANCE = new AlchemyMacroFeature.AlchemyHudSingletons();
         composeContent = ComposableLambdaKt.composableLambdaInstance(1423272894, false, ((kotlin.jvm.functions.Function2) (composer, number) -> AlchemyMacroFeature.AlchemyHudSingletons.renderAlchemyHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));
      }


      public final Function2 getComposeContent() {
         return composeContent;
      }
   }
}
