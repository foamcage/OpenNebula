package zip.nebula.client.feature.dungeonsolvers.terminal;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import kotlin.Triple;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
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
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonSolversModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.world.WorldUtils;
public final class TerminalAuraFeature implements FeatureBase {
   public static final TerminalAuraFeature INSTANCE = new TerminalAuraFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory terminalsCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonSolversModule.INSTANCE.getConfigManager(), "Terminals", null, 2, null);
   public static final ToggleSetting auraEnabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Terminal Aura", null, null, null, 28, null);
   public static final SliderSetting auraDistanceSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 4.0, "Terminal Aura Distance", null, 0.0, 5.0, 1, null, ((kotlin.jvm.functions.Function0) TerminalAuraFeature::shouldComponentLocal), null, 324, null
   );
   public static final SliderSetting auraDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 500, "Terminal Aura Delay", null, 0, 2000, 0, null, ((kotlin.jvm.functions.Function0) TerminalAuraFeature::shouldComponentInternal), null, 356, null
   );
   public static final ToggleSetting auraGroundOnlySetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Terminal Aura Ground Only", null, ((kotlin.jvm.functions.Function0) TerminalAuraFeature::shouldComponentStep), null, 20, null
   );
   public static final ToggleSetting auraIgnoreOccupiedSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Terminal Aura Ignore Occupied",
      "Skips terminals with another player within 5 blocks.",
      ((kotlin.jvm.functions.Function0) TerminalAuraFeature::shouldComponentSafe),
      null,
      16,
      null
   );
   public static final SliderSetting auraFovSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 360, "Terminal Aura FOV", null, 10, 360, 0, null, ((kotlin.jvm.functions.Function0) TerminalAuraFeature::shouldComponent), null, 356, null
   );
   public static final SliderSetting postLeapDelaySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE,
      0,
      "Terminal Aura Post Leap Delay",
      "Delay after a Spirit Leap, in milliseconds.",
      0,
      5000,
      0,
      null,
      ((kotlin.jvm.functions.Function0) TerminalAuraFeature::shouldComponentActive),
      null,
      352,
      null
   );
   public static final ToggleSetting espEnabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Terminals ESP", null, null, null, 28, null);
   public static final ToggleSetting sectionOnlySetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Terminal ESP Current Section", null, ((kotlin.jvm.functions.Function0) TerminalAuraFeature::shouldComponentFallback), null, 20, null
   );
   public static final ToggleSetting espThroughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Terminal ESP Through Walls", null, ((kotlin.jvm.functions.Function0) TerminalAuraFeature::shouldComponentNext), null, 20, null
   );
   public static final ColorSetting activeColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(0, 255, 20), "Active Terminal Color", null, ((kotlin.jvm.functions.Function0) TerminalAuraFeature::shouldComponentCached), null, 20, null
   );
   public static final ColorSetting inactiveColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 20, 0), "Inactive Terminal Color", null, ((kotlin.jvm.functions.Function0) TerminalAuraFeature::shouldComponentFast), null, 20, null
   );
   public static final ColorSetting occupiedColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 220, 0), "Occupied Terminal Color", null, ((kotlin.jvm.functions.Function0) TerminalAuraFeature::shouldComponentHelper), null, 20, null
   );
   public static final CooldownTimer timeoutTimer = new CooldownTimer(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));
   public static final List ITEMS;
   public static final CooldownTimer activeTimeoutTimer = new CooldownTimer(DurationKt.toDuration(500, DurationUnit.MILLISECONDS));
   public static List items = CollectionsKt.emptyList();

   public static final boolean shouldComponent() {
      return !INSTANCE.getAuraEnabled();
   }

   private boolean getSectionOnly() {
      return (Boolean)sectionOnlySetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   private boolean getAuraGroundOnly() {
      return (Boolean)auraGroundOnlySetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private Number getAuraDelay() {
      return (Number)auraDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private boolean shouldComponentNow() {
      if ((this.getAuraEnabled() || this.getEspEnabled()) && DungeonBossPhaseTracker.INSTANCE.isActive()) {
         Integer secondaryUi = DungeonBossPhaseTracker.INSTANCE.getSecondaryUi();
         byte sizeDp = 7;
         if (secondaryUi != null && secondaryUi == sizeDp) {
            secondaryUi = DungeonBossPhaseTracker.INSTANCE.getAltUi();
            sizeDp = 3;
            if (secondaryUi != null && secondaryUi == sizeDp) {
               return true;
            }
         }
      }

      return false;
   }

   private void handleCollection(Collection collection, Collection collection2) {
      Vec3 eyePosition = MinecraftAccessor.getPlayer().getEyePosition();
      Sequence sequence = SequencesKt.mapNotNull(
         SequencesKt.filter(SequencesKt.filter(CollectionsKt.asSequence(collection), ((kotlin.jvm.functions.Function1) terminal -> TerminalAuraFeature.isTerminal((TerminalAuraFeature.Terminal) terminal))), ((kotlin.jvm.functions.Function1) terminal -> TerminalAuraFeature.canCollection(collection2, (TerminalAuraFeature.Terminal) terminal))),
         ((kotlin.jvm.functions.Function1) terminal -> TerminalAuraFeature.resolveTriple(eyePosition, (TerminalAuraFeature.Terminal) terminal))
      );
      Iterator it = sequence.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            Triple triple = (Triple)item;
            double value = ((Number)triple.getThird()).doubleValue();

            do {
               Object item2 = it.next();
               Triple triple2 = (Triple)item2;
               double value2 = ((Number)triple2.getThird()).doubleValue();
               if (Double.compare(value, value2) > 0) {
                  item = item2;
                  value = value2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      obj = (Triple)obj;
      if ((Triple)obj != null) {
         Triple triple3 = (Triple)obj;
         PlayerInteractionUtil.interactEntityDefault(new EntityHitResult((Entity)triple3.getFirst(), (Vec3)triple3.getSecond()), null, 2, null);
         activeTimeoutTimer.reset();
      }
   }

   private Color getOccupiedColor() {
      return (Color)occupiedColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   private boolean getAuraIgnoreOccupied() {
      return (Boolean)auraIgnoreOccupiedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }


   private TerminalAuraFeature.Terminal resolveTerminal(ArmorStand armorStand) {
      if (armorStand.isAlive() && !armorStand.isRemoved()) {
         String str = NebulaRuntime.parseTextSecondary(armorStand.getName().getString());
         Object auraState;
         if (Objects.equals(str, "Inactive Terminal")) {
            auraState = TerminalAuraFeature.AuraState.INACTIVE;
         } else {
            if (!Objects.equals(str, "Terminal Active")) {
               return null;
            }

            auraState = TerminalAuraFeature.AuraState.ACTIVE;
         }

         TerminalAuraFeature.AuraState auraState2 = ((TerminalAuraFeature.AuraState) auraState);
         Iterable iterable = ITEMS;
         Iterator it = iterable.iterator();
         if (!it.hasNext()) {
            auraState = null;
         } else {
            Object obj = it.next();
            if (!it.hasNext()) {
               auraState = obj;
            } else {
               BlockPos pos = (BlockPos)obj;
               double value = WorldUtils.distanceToBlockCorner(armorStand.position(), pos);

               do {
                  Object item = it.next();
                  BlockPos pos2 = (BlockPos)item;
                  double value2 = WorldUtils.distanceToBlockCorner(armorStand.position(), pos2);
                  if (Double.compare(value, value2) > 0) {
                     obj = item;
                     value = value2;
                  }
               } while (it.hasNext());

               auraState = obj;
            }
         }

         Object pos3 = (auraState);
         if (pos3 != null) {
            BlockPos pos4 = WorldUtils.distanceToBlockCorner(armorStand.position(), ((BlockPos) pos3)) <= 1.5 ? ((BlockPos) pos3) : null;
            if (pos4 != null) {
               return new TerminalAuraFeature.Terminal(armorStand, pos4, auraState2);
            }
         }

         return null;
      } else {
         return null;
      }
   }

   public static final boolean shouldComponentSafe() {
      return !INSTANCE.getAuraEnabled();
   }




   private boolean shouldComponentDirect() {
      return MinecraftAccessor.getPlayer().isAlive()
         && MinecraftAccessor.getInstance().gui.screen() == null
         && (!this.getAuraGroundOnly() || MinecraftAccessor.getPlayer().onGround())
         && CooldownTimer.hasElapsedWithDefaults(timeoutTimer, false, 1, null)
         && CooldownTimer.hasElapsedWithDefaults(activeTimeoutTimer, false, 1, null);
   }

   public static final boolean shouldComponentFast() {
      return !INSTANCE.getEspEnabled();
   }

   public static final boolean shouldComponentCached() {
      return !INSTANCE.getEspEnabled();
   }

   public static final boolean shouldComponentActive() {
      return !INSTANCE.getAuraEnabled();
   }

   private boolean getEspThroughWalls() {
      return (Boolean)espThroughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   public static final boolean shouldComponentNext() {
      return !INSTANCE.getEspEnabled();
   }

   private void updateComponent() {
      items = CollectionsKt.emptyList();
      activeTimeoutTimer.reset();
   }

   private boolean getEspEnabled() {
      return (Boolean)espEnabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   public static final Triple resolveTriple(Vec3 vec, TerminalAuraFeature.Terminal terminal) {
      ArmorStand entity = terminal.getEntity();
      if (entity.isAlive() && !entity.isRemoved()) {
         Vec3 vec2 = entity.position().add(0.0, (double)entity.getBbHeight() / 2.0, 0.0);
         double distance = vec.distanceTo(vec2);
         if (distance > INSTANCE.getAuraDistance().doubleValue()) {
            return null;
         } else if (INSTANCE.getAuraFov().doubleValue() < 360.0
            && MinecraftAccessor.getPlayer().getLookAngle().dot(vec2.subtract(vec).normalize())
               < Math.cos(Math.toRadians(INSTANCE.getAuraFov().doubleValue() / (double)2))) {
            return null;
         } else {
            Vec3 vec3 = (Vec3)entity.getBoundingBox().inflate(0.1).clip(vec, vec2).orElse(null);
            if (vec3 == null) {
               return null;
            } else {
               Vec3 vec4 = vec3;
               return new Triple(entity, vec4, distance);
            }
         }
      } else {
         return null;
      }
   }

   public static final boolean shouldComponentFallback() {
      return !INSTANCE.getEspEnabled();
   }

   private boolean getAuraEnabled() {
      return (Boolean)auraEnabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   public static final boolean shouldComponentInternal() {
      return !INSTANCE.getAuraEnabled();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return terminalsCategory;
   }


   private Number getPostLeapDelay() {
      return (Number)postLeapDelaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }










   public static final boolean isTerminal(TerminalAuraFeature.Terminal terminal) {
      return terminal.getState() == TerminalAuraFeature.AuraState.INACTIVE;
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!this.shouldComponentNow()) {
         if (!items.isEmpty()) {
            this.updateComponent();
         }
      } else {
         activeTimeoutTimer.setBaseDuration(DurationKt.toDuration(this.getAuraDelay().longValue(), DurationUnit.MILLISECONDS));
         boolean flag = this.getAuraEnabled() && this.shouldComponentDirect();
         boolean espEnabled = this.getEspEnabled();
         if (flag || espEnabled) {
            LinkedHashMap map = new LinkedHashMap();
            ArrayList list = !this.getEspEnabled() && !this.getAuraIgnoreOccupied() ? null : new ArrayList();
            Sequence sequence = MobHeadTextureUtil.getSequence();

            for (Object item : KotlinResultUtils.iterable(sequence)) {
               Entity entity = (Entity)item;
               if (entity instanceof ArmorStand) {
                  TerminalAuraFeature.Terminal terminal = INSTANCE.resolveTerminal((ArmorStand)entity);
                  if (terminal != null) {
                     TerminalAuraFeature.Terminal terminal2 = terminal;
                     TerminalAuraFeature.Terminal terminal3 = (TerminalAuraFeature.Terminal)map.get(terminal2.getPosition());
                     if (terminal3 == null || terminal2.getState() == TerminalAuraFeature.AuraState.ACTIVE) {
                        map.put(terminal2.getPosition(), terminal2);
                     }
                  }
               } else if (entity instanceof Player && ((Player)entity).isAlive() && list != null) {
                  list.add(entity);
               }
            }

            if (this.getEspEnabled()) {
               Iterable values = map.values();
               Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(values, 10));

               for (Object item2 : values) {
                  TerminalAuraFeature.Terminal terminal4;
                  boolean matched;
                  label143: {
                     TerminalAuraFeature.Terminal terminal5 = (TerminalAuraFeature.Terminal)item2;
                     terminal4 = terminal5;
                     if (terminal5.getState() == TerminalAuraFeature.AuraState.INACTIVE) {
                        List list3 = list;
                        if (list == null) {
                           list3 = CollectionsKt.emptyList();
                        }

                        Iterable iterable = list3;
                        boolean matched2;
                        if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
                           matched2 = false;
                        } else {
                           Iterator it = iterable.iterator();

                           matched2 = false;
                           while (it.hasNext()) {

                              Object obj = it.next();
                              Player player = (Player)obj;
                              if (player != MinecraftAccessor.getPlayer()
                                 && WorldUtils.distanceToBlockCorner(player.position(), terminal5.getPosition()) < 5.0) {
                                 matched2 = true;
                                 break;
                              }
                           }
                        }

                        boolean matched3 = matched2;
                        terminal4 = terminal5;
                        if (matched3) {
                           matched = true;
                           break label143;
                        }
                     }

                     matched = false;
                  }

                  boolean matched4 = matched;
                  TerminalAuraFeature.Terminal terminal6 = terminal4;
                  list2.add(new TerminalAuraFeature.Highlight(terminal6, matched4));
               }

               items = (List)list2;
            } else if (!items.isEmpty()) {
               items = CollectionsKt.emptyList();
            }

            if (flag) {
               Collection values2 = map.values();
               List list4 = list;
               if (list == null) {
                  list4 = CollectionsKt.emptyList();
               }

               this.handleCollection(values2, list4);
            }
         }
      }
   }

   private Number getAuraDistance() {
      return (Number)auraDistanceSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public static final boolean canCollection(Collection collection, TerminalAuraFeature.Terminal terminal) {
      if (INSTANCE.getAuraIgnoreOccupied()) {
         Iterable iterable = collection;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = true;
         } else {
            Iterator it = iterable.iterator();

            flag = true;
            while (it.hasNext()) {

               Object obj = it.next();
               Player player = (Player)obj;
               if (player != MinecraftAccessor.getPlayer() && WorldUtils.distanceToBlockCorner(player.position(), terminal.getPosition()) < 5.0) {
                  flag = false;
                  break;
               }
            }
         }

         if (!flag) {
            return false;
         }
      }

      return true;
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(TerminalAuraFeature.class, "auraEnabled", "getAuraEnabled()Z", 0),
         new PropertyReference1Impl(TerminalAuraFeature.class, "auraDistance", "getAuraDistance()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(TerminalAuraFeature.class, "auraDelay", "getAuraDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(TerminalAuraFeature.class, "auraGroundOnly", "getAuraGroundOnly()Z", 0),
         new PropertyReference1Impl(TerminalAuraFeature.class, "auraIgnoreOccupied", "getAuraIgnoreOccupied()Z", 0),
         new PropertyReference1Impl(TerminalAuraFeature.class, "auraFov", "getAuraFov()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(TerminalAuraFeature.class, "postLeapDelay", "getPostLeapDelay()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(TerminalAuraFeature.class, "espEnabled", "getEspEnabled()Z", 0),
         new PropertyReference1Impl(TerminalAuraFeature.class, "sectionOnly", "getSectionOnly()Z", 0),
         new PropertyReference1Impl(TerminalAuraFeature.class, "espThroughWalls", "getEspThroughWalls()Z", 0),
         new PropertyReference1Impl(TerminalAuraFeature.class, "activeColor", "getActiveColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(TerminalAuraFeature.class, "inactiveColor", "getInactiveColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(TerminalAuraFeature.class, "occupiedColor", "getOccupiedColor()Ljava/awt/Color;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      BlockPos[] posArr = new BlockPos[]{
         new BlockPos(110, 113, 73),
         new BlockPos(110, 119, 79),
         new BlockPos(90, 112, 92),
         new BlockPos(90, 122, 101),
         new BlockPos(68, 109, 122),
         new BlockPos(59, 119, 123),
         new BlockPos(47, 109, 122),
         new BlockPos(39, 108, 142),
         new BlockPos(40, 124, 123),
         new BlockPos(-2, 109, 112),
         new BlockPos(-2, 119, 93),
         new BlockPos(18, 123, 93),
         new BlockPos(-2, 109, 77),
         new BlockPos(41, 109, 30),
         new BlockPos(44, 121, 30),
         new BlockPos(67, 109, 30),
         new BlockPos(72, 114, 47)
      };
      ITEMS = CollectionsKt.listOf(posArr);
   }

   public static final boolean shouldComponentLocal() {
      return !INSTANCE.getAuraEnabled();
   }

   private Color getInactiveColor() {
      return (Color)inactiveColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.shouldComponentNow() && this.getEspEnabled()) {
         Iterable iterable = items;

         for (Object item : iterable) {
            TerminalAuraFeature.Highlight highlight = (TerminalAuraFeature.Highlight)item;
            if (INSTANCE.getSectionOnly()) {
               int idx = ITEMS.indexOf(highlight.getTerminal().getPosition());
               int index = ((0 <= idx) && (idx < 4)) ? 1 : (((4 <= idx) && (idx < 9)) ? 2 : (((9 <= idx) && (idx < 13)) ? 3 : 4));
               if (index != DungeonBossPhaseTracker.INSTANCE.getFallbackUi().getNumber()) {
                  continue;
               }
            }

            Color color = highlight.getTerminal().getState() == TerminalAuraFeature.AuraState.ACTIVE
               ? INSTANCE.getActiveColor()
               : (highlight.isOccupied() ? INSTANCE.getOccupiedColor() : INSTANCE.getInactiveColor());
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               MobHeadTextureUtil.resolveBoundsForEntity(highlight.getTerminal().getEntity(), render3DEvent.getTickDelta()),
               ColorUtil.withAlpha(color, 85),
               color,
               0.0,
               !INSTANCE.getEspThroughWalls(),
               !INSTANCE.getEspThroughWalls(),
               8,
               null
            );
         }
      }
   }

   public final void updateComponentNow() {
      this.updateComponent();
      timeoutTimer.setBaseDuration(DurationKt.toDuration(0, DurationUnit.MILLISECONDS));
      timeoutTimer.reset();
   }

   private Color getActiveColor() {
      return (Color)activeColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   private Number getAuraFov() {
      return (Number)auraFovSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public static final boolean shouldComponentHelper() {
      return !INSTANCE.getEspEnabled();
   }

   public static final boolean shouldComponentStep() {
      return !INSTANCE.getAuraEnabled();
   }

   @Subscribe
   private void onInventoryClosed(InventoryEvent.InventoryClosed inventoryClosed) {
      if (Objects.equals(inventoryClosed.getOldInventory().getText(), "Spirit Leap")) {
         timeoutTimer.setBaseDuration(DurationKt.toDuration(this.getPostLeapDelay().longValue(), DurationUnit.MILLISECONDS));
         timeoutTimer.reset();
      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateComponentNow();
   }


   public static final class Terminal {
      public final ArmorStand entity;
      public final BlockPos position;
      public final TerminalAuraFeature.AuraState state;

      public final TerminalAuraFeature.AuraState getState() {
         return this.state;
      }

      public Terminal(ArmorStand entity2, BlockPos position2, TerminalAuraFeature.AuraState state2) {
         this.entity = entity2;
         this.position = position2;
         this.state = state2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TerminalAuraFeature.Terminal)) {
            return false;
         } else {
            TerminalAuraFeature.Terminal terminal = (TerminalAuraFeature.Terminal)other;
            if (!Objects.equals(this.entity, terminal.entity)) {
               return false;
            } else {
               return (Objects.equals(this.position, terminal.position)) && (this.state == terminal.state);
            }
         }
      }

      @Override
      public String toString() {
         TerminalAuraFeature.AuraState state2 = this.state;
         BlockPos position2 = this.position;
         ArmorStand entity2 = this.entity;
         return "Terminal(entity=" + entity2 + ", position=" + position2 + ", state=" + state2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.entity.hashCode();
         idx = idx * 31 + this.position.hashCode();
         return idx * 31 + this.state.hashCode();
      }

      public final ArmorStand getEntity() {
         return this.entity;
      }

      public final BlockPos getPosition() {
         return this.position;
      }
   }

   public static enum AuraState {
      ACTIVE,
      INACTIVE;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class Highlight {
      public final TerminalAuraFeature.Terminal terminal;
      public final boolean occupied;

      public Highlight(TerminalAuraFeature.Terminal terminal2, boolean occupied2) {
         this.terminal = terminal2;
         this.occupied = occupied2;
      }

      public final TerminalAuraFeature.Terminal getTerminal() {
         return this.terminal;
      }

      public final boolean isOccupied() {
         return this.occupied;
      }

      @Override
      public String toString() {
         return "Highlight(terminal=" + this.terminal + ", occupied=" + this.occupied + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.terminal.hashCode();
         return idx * 31 + Boolean.hashCode(this.occupied);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof TerminalAuraFeature.Highlight)) {
            return false;
         } else {
            TerminalAuraFeature.Highlight highlight = (TerminalAuraFeature.Highlight)other;
            return (Objects.equals(this.terminal, highlight.terminal)) && (this.occupied == highlight.occupied);
         }
      }
   }
}
