package zip.nebula.client.feature.rift;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.runtime.internal.StabilityInferred;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.random.Random;
import kotlin.ranges.IntRange;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeMark;
import kotlin.time.TimeSource.Monotonic;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import zip.nebula.client.api.MacroTravelTask;
import zip.nebula.client.assets.IconSource;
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
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.core.SkyblockMacroBase;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.FailsafeEvents.WarpOutFailsafeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.core.CombatStrategy;
import zip.nebula.client.feature.combat.weapons.CombatTarget;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.inventoryqol.custom.AutoCrafter;
import zip.nebula.client.feature.inventoryqol.custom.AutoCrafterSettings;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.entity.SkullTextureResolver;
import zip.nebula.client.util.inventory.HotbarSlotStack;
import zip.nebula.client.util.inventory.InventoryTaskManager;
import zip.nebula.client.util.io.DesktopNotificationService;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.pathfinding.grid.PathGeometryHelper;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.RaycastUtil;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.HitResult;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.rift.crux.CruxAccessoryTier;
import zip.nebula.client.feature.rift.crux.CruxAreaTravelHandler;
import zip.nebula.client.feature.rift.crux.CruxBehaviorContext;
import zip.nebula.client.feature.rift.crux.CruxCombat;
import zip.nebula.client.feature.rift.crux.CruxMacroHudOverlay;
import zip.nebula.client.feature.rift.crux.CruxMilestoneGoal;
import zip.nebula.client.feature.rift.crux.CruxMobBehavior;
import zip.nebula.client.feature.rift.crux.CruxMobCandidate;
import zip.nebula.client.feature.rift.crux.CruxMobScanner;
import zip.nebula.client.feature.rift.crux.CruxPlanInput;
import zip.nebula.client.feature.rift.crux.CruxProgress;
import zip.nebula.client.feature.rift.crux.CruxStrafeController;
import zip.nebula.client.feature.rift.crux.CruxTalismanPlanner;
import zip.nebula.client.feature.rift.crux.CruxTalismanState;
import zip.nebula.client.feature.rift.crux.CruxTeleportValidator;
import zip.nebula.client.feature.rift.crux.RiftCruxMobType;
import zip.nebula.client.feature.rift.crux.ScribeCruxHandler;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.navigation.RiftZone;

public final class CruxTalismanParser {
      public static final CruxTalismanParser INSTANCE = new CruxTalismanParser();
      public static final Regex TALISMAN_PROGRESS_REGEX = new Regex("^\\s*([IV1-4]+|-)\\s+(\\w+):\\s*(?:(MAXED)|(\\d+)/(\\d+))");
      public static final Map ENTRIES_BY_KEY;

      public final CruxTalismanState getCruxTalismanState() {
         Iterable itemsFallback = SkyBlockMenuHelper.INSTANCE.getItemsFallback();
         Collection list = new ArrayList();
         int idx = 0;
         int index = 0;

         for (Object item : itemsFallback) {
            ItemStack stack = (ItemStack)item;
            CruxAccessoryTier cruxAccessoryTier = CruxAccessoryTier.Companion.computeCruxAccessoryTier(SkyBlockItemUtils.resolveText(stack));
            Pair pair;
            if (cruxAccessoryTier != null) {
               CruxAccessoryTier cruxAccessoryTier2 = cruxAccessoryTier;
               pair = TuplesKt.to(cruxAccessoryTier2, stack);
            } else {
               pair = null;
            }

            if (pair != null) {
               Pair pair2 = pair;
               list.add(pair2);
            }
         }

         itemsFallback = (List)list;
         Iterator it = itemsFallback.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item3 = it.next();
            if (!it.hasNext()) {
               obj = item3;
            } else {
               Pair pair3 = (Pair)item3;
               idx = ((CruxAccessoryTier)pair3.getFirst()).getCount();

               do {
                  Object item4 = it.next();
                  Pair pair4 = (Pair)item4;
                  index = ((CruxAccessoryTier)pair4.getFirst()).getCount();
                  if (idx < index) {
                     item3 = item4;
                     idx = index;
                  }
               } while (it.hasNext());

               obj = item3;
            }
         }

         obj = (Pair)obj;
         if ((Pair)obj == null) {
            return null;
         } else {
            Pair pair5 = (Pair)obj;
            CruxAccessoryTier cruxAccessoryTier3 = (CruxAccessoryTier)pair5.component1();
            ItemStack stack2 = (ItemStack)pair5.component2();
            Iterable iterable = SkyBlockItemUtils.resolveItems(stack2);
            Collection list2 = new ArrayList();

            for (Object item2 : iterable) {
               String str = (String)item2;
               obj = INSTANCE.parseCruxProgress(NebulaRuntime.parseTextSecondary(str));
               if (obj != null) {
                  CruxProgress cruxProgress = (CruxProgress)obj;
                  list2.add(cruxProgress);
               }
            }

            List list3 = (List)list2;
            return new CruxTalismanState(cruxAccessoryTier3, list3);
         }
      }

      public final CruxProgress parseCruxProgress(String str) {
         MatchResult match = KotlinStringUtils.regexFind(TALISMAN_PROGRESS_REGEX, str);
         if (match == null) {
            return null;
         } else {
            MatchResult match2 = match;
            RiftCruxMobType riftCruxMobType = RiftCruxMobType.Companion.computeRiftCruxMobType((String)match2.getGroupValues().get(2));
            if (riftCruxMobType == null) {
               return null;
            } else {
               RiftCruxMobType riftCruxMobType2 = riftCruxMobType;
               String text = (String)match2.getGroupValues().get(1);
               int idx;
               if (Objects.equals(text, "-")) {
                  idx = 0;
               } else {
                  Integer parsedInt = StringsKt.toIntOrNull(text);
                  if (parsedInt != null) {
                     idx = parsedInt;
                  } else {
                     Integer intVal = (Integer)ENTRIES_BY_KEY.get(text);
                     if (intVal == null) {
                        return null;
                     }

                     idx = intVal;
                  }
               }

               int index = idx;
               if (((CharSequence)match2.getGroupValues().get(3)).length() > 0) {
                  return new CruxProgress(riftCruxMobType2, index, 0, 0, true);
               } else {
                  Integer parsedInt2 = StringsKt.toIntOrNull((String)match2.getGroupValues().get(4));
                  if (parsedInt2 != null) {
                     int index2 = parsedInt2;
                     Integer parsedInt3 = StringsKt.toIntOrNull((String)match2.getGroupValues().get(5));
                     if (parsedInt3 != null) {
                        int index3 = parsedInt3;
                        return new CruxProgress(riftCruxMobType2, index, index2, index3, false);
                     } else {
                        return null;
                     }
                  } else {
                     return null;
                  }
               }
            }
         }
      }

      public final int resolveRiftCruxMobType(RiftCruxMobType riftCruxMobType) {
         return SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, riftCruxMobType.getLabelPrimary(), false, 2, null);
      }

      static {
         Pair[] pairs = new Pair[]{TuplesKt.to("I", 1), TuplesKt.to("II", 2), TuplesKt.to("III", 3), TuplesKt.to("IV", 4)};
         ENTRIES_BY_KEY = MapsKt.mapOf(pairs);
      }
   }
