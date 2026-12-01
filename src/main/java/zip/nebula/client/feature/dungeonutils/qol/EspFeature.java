package zip.nebula.client.feature.dungeonutils.qol;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ambient.Bat;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team.Visibility;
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
import zip.nebula.client.event.RenderEvents.EntityRenderStateEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.ui.render.world.EntityOutlineEffect;
import zip.nebula.client.ui.render.world.EntityOutlineStyle;
import zip.nebula.client.ui.shader.EntityOutlineRenderer;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.world.entity.monster.skeleton.AbstractSkeleton;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.scores.Team;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoom;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomCatalog;
import zip.nebula.client.feature.dungeonutils.room.DungeonRoomNameUtil;
public final class EspFeature implements FeatureBase {
   public static final EspFeature INSTANCE = new EspFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final Set entries;
   public static final SettingCategory espCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "ESP", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Enable ESP", "Highlights dungeon entities through walls.", null, null, 24, null
   );
   public static final DropdownSetting renderTypeDelegate;
   public static final ToggleSetting throughWallsSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Render Through Walls", null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyBackup), null, 20, null
   );
   public static final SliderSetting edgesWidthSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Edges Width", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyLatest), null, 324, null
   );
   public static final SliderSetting outlineThicknessSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 2.0, "Outline Thickness", null, 0.5, 5.0, 1, null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyCompact), null, 324, null
   );
   public static final SliderSetting outlineInnerThicknessSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Outline Inner Thickness", null, 0.0, 5.0, 1, null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyExtra), null, 324, null
   );
   public static final SliderSetting glowRadiusSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 16, "Glow Radius", null, 1, 16, 0, null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyUpdated), null, 356, null
   );
   public static final SliderSetting glowIntensitySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Glow Intensity", null, 0.1, 4.0, 1, null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyActive), null, 324, null
   );
   public static final SliderSetting glowFalloffSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 2.0, "Glow Falloff", null, 0.1, 8.0, 1, null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyCached), null, 324, null
   );
   public static final ToggleSetting playerESPSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Player ESP", "Highlights dungeon players.", ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyPending), null, 16, null
   );
   public static final ColorSetting playerColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(180, 120, 255), "Player Color", null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyFiltered), null, 20, null
   );
   public static final ToggleSetting playerTracersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Player Tracers", null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyDetailed), null, 20, null
   );
   public static final ToggleSetting playerNamesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Player Names", null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyAlt), null, 20, null
   );
   public static final SliderSetting playerNameScaleSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Player Name Scale", null, 0.1, 2.0, 1, null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyNext), null, 324, null
   );
   public static final ToggleSetting starredMobESPSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Starred Mobs ESP", "Highlights starred dungeon mobs.", ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyInner), null, 16, null
   );
   public static final ToggleSetting starredMobCurrentRoomOnlySetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Starred Mobs Current Room Only",
      "Only highlights starred mobs in your current dungeon room.",
      ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyLocal),
      null,
      16,
      null
   );
   public static final ColorSetting starredMobColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 200, 0), "Starred Mobs Color", null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyOuter), null, 20, null
   );
   public static final ToggleSetting starredMobTracersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Starred Mobs Tracers", null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyCustom), null, 20, null
   );
   public static final ToggleSetting batESPSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Bat ESP", "Highlights secret bats.", ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyAuxiliary), null, 16, null
   );
   public static final ColorSetting batColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(0, 255, 0), "Bat Color", null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReady), null, 20, null
   );
   public static final ToggleSetting batTracersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Bat Tracers", null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyPrevious), null, 20, null
   );
   public static final ToggleSetting witherESPSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Wither ESP", "Highlights visible withers.", ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadySecondary), null, 16, null
   );
   public static final ColorSetting witherColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(200, 200, 200), "Wither Color", null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyFallback), null, 20, null
   );
   public static final ToggleSetting witherTracersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Wither Tracers", null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyPrimary), null, 20, null
   );
   public static final ToggleSetting keyESPSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Key ESP", "Draws a box around dungeon keys.", ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyDeferred), null, 16, null
   );
   public static final ColorSetting keyColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, new Color(255, 0, 0), "Key Color", null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyExtended), null, 20, null
   );
   public static final ToggleSetting keyTracersSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Key Tracers", null, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyRemote), null, 20, null
   );
   public static Map secondaryEntries = MapsKt.emptyMap();
   public static List entriesList = CollectionsKt.emptyList();

   public static final boolean shouldEspReady() {
      return !INSTANCE.getEnabled() || !INSTANCE.getBatESP();
   }

   public static final boolean shouldEspReadySecondary() {
      return !INSTANCE.getEnabled();
   }

   private boolean getKeyESP() {
      return (Boolean)keyESPSetting.getValueDelegate(this, DELEGATED_PROPERTIES[24]);
   }

   public static final boolean shouldEspReadyAlt() {
      return !INSTANCE.getEnabled() || !INSTANCE.getPlayerESP();
   }

   public static final boolean shouldEspReadyFallback() {
      return !INSTANCE.getEnabled() || !INSTANCE.getWitherESP();
   }

   public static final boolean shouldEspReadyExtra() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 1;
   }

   public static final boolean shouldEspReadyAuxiliary() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean canHandleArmorStand(ArmorStand armorStand, LivingEntity livingEntity) {
      return livingEntity != armorStand && livingEntity != MinecraftAccessor.getPlayer() && INSTANCE.canHandleLivingEntity(livingEntity);
   }

   private List resolveItems(List list) {
      return SequencesKt.toList(
         SequencesKt.distinctBy(
            SequencesKt.map(SequencesKt.filter(CollectionsKt.asSequence(list), ((kotlin.jvm.functions.Function1) armorStand -> EspFeature.shouldEntries((ArmorStand) armorStand))), ((kotlin.jvm.functions.Function1) armorStand -> EspFeature.resolveArmorStand(list, (ArmorStand) armorStand))),
            ((kotlin.jvm.functions.Function1) armorStand -> EspFeature.resolveCount((ArmorStand) armorStand))
         )
      );
   }

   public static final boolean shouldEspReadyExtended() {
      return !INSTANCE.getEnabled() || !INSTANCE.getKeyESP();
   }

   public static final boolean shouldEspReadyDeferred() {
      return !INSTANCE.getEnabled();
   }

   private Color getKeyColor() {
      return (Color)keyColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[25]);
   }

   private boolean canHandleEntry(EspFeature.ESPTarget espTarget) {
      if (!this.canHandleLivingEntitySecondary(espTarget.getEntity())) {
         return false;
      } else if (espTarget.getType() == EspFeature.ColorKind.STARRED_MOB && this.getStarredMobCurrentRoomOnly()) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            BlockPos pos = player.blockPosition();
            if (pos != null) {
               BlockPos pos2 = pos;
               DungeonRoom dungeonRoom = DungeonRoomCatalog.INSTANCE.resolveEntry(pos2);
               if (dungeonRoom != null) {
                  DungeonRoomNameUtil unknown = dungeonRoom.getUnknown();
                  if (unknown != null) {
                     DungeonRoomNameUtil dungeonRoomNameUtil = unknown;
                     DungeonRoom dungeonRoom2 = DungeonRoomCatalog.INSTANCE.resolveEntry(espTarget.getEntity().blockPosition());
                     if (dungeonRoom2 != null) {
                        DungeonRoomNameUtil unknown2 = dungeonRoom2.getUnknown();
                        if (unknown2 != null) {
                           DungeonRoomNameUtil dungeonRoomNameUtil2 = unknown2;
                           return dungeonRoomNameUtil2 == dungeonRoomNameUtil;
                        }
                     }

                     return false;
                  }
               }

               return false;
            }
         }

         return false;
      } else {
         return true;
      }
   }


   public static final boolean shouldEspReadyPending() {
      return !INSTANCE.getEnabled();
   }

   private boolean getStarredMobTracers() {
      return (Boolean)starredMobTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[17]);
   }

   private boolean getBatTracers() {
      return (Boolean)batTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[20]);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateSecondaryEntries();
   }

   private Color getBatColor() {
      return (Color)batColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[19]);
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.shouldEspReadyResolved()) {
         Iterable values = secondaryEntries.values();

         for (Object item : values) {
            EspFeature.ESPTarget espTarget = (EspFeature.ESPTarget)item;
            LivingEntity entity = espTarget.getEntity();
            if (INSTANCE.canHandleEntry(espTarget)) {
               AABB bounds = MobHeadTextureUtil.resolveBoundsForEntity(entity, render3DEvent.getTickDelta());
               if (INSTANCE.canHandleEntrySecondary(espTarget)) {
                  WorldRender3D.handleWorldRender(
                     WorldRender3D.INSTANCE, render3DEvent, bounds.getCenter(), INSTANCE.resolveColor(espTarget), 0.0, !INSTANCE.getThroughWalls(), 4, null
                  );
               }

               if (INSTANCE.getRenderType() == 0) {
                  INSTANCE.updateEntry(render3DEvent, bounds, INSTANCE.resolveColor(espTarget));
               }

               if (espTarget.getType() == EspFeature.ColorKind.PLAYER && INSTANCE.getPlayerNames()) {
                  WorldRender3D.handleWorldRender(
                     WorldRender3D.INSTANCE,
                     render3DEvent,
                     new Vec3(bounds.getCenter().x, bounds.maxY + 0.5, bounds.getCenter().z),
                     NebulaChatLogger.resolveLabelComponent(NebulaRuntime.parseTextSecondary(entity.getName().getString())),
                     INSTANCE.resolveColor(espTarget),
                     !INSTANCE.getThroughWalls(),
                     INSTANCE.getPlayerNameScale().doubleValue(),
                     false,
                     0.0F,
                     null,
                     224,
                     null
                  );
               }
            }
         }

         values = entriesList;

         for (Object item2 : values) {
            ArmorStand armorStand = (ArmorStand)item2;
            if (INSTANCE.canHandleLivingEntitySecondary(armorStand)) {
               AABB bounds2 = INSTANCE.resolveBounds(armorStand, render3DEvent.getTickDelta());
               INSTANCE.updateEntry(render3DEvent, bounds2, INSTANCE.getKeyColor());
               if (INSTANCE.getKeyESP() && INSTANCE.getKeyTracers()) {
                  WorldRender3D.handleWorldRender(
                     WorldRender3D.INSTANCE, render3DEvent, bounds2.getCenter(), INSTANCE.getKeyColor(), 0.0, !INSTANCE.getThroughWalls(), 4, null
                  );
               }
            }
         }
      }
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   private boolean getPlayerTracers() {
      return (Boolean)playerTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[11]);
   }



   private Number getOutlineThickness() {
      return (Number)outlineThicknessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   private boolean getThroughWalls() {
      return (Boolean)throughWallsSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean shouldEspReadyCached() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 2;
   }

   private void updateItems(List list, Map map) {
      Sequence sequence = SequencesKt.mapNotNull(
         SequencesKt.filter(CollectionsKt.asSequence(list), ((kotlin.jvm.functions.Function1) armorStand -> EspFeature.canHandleArmorStand((ArmorStand) armorStand))), ((kotlin.jvm.functions.Function1) (_a0) -> EspFeature.resolveLivingEntity((EspFeature)(this), ((ArmorStand) _a0)))
      );

      for (Object item : KotlinResultUtils.iterable(sequence)) {
         LivingEntity livingEntity = (LivingEntity)item;
         map.put(livingEntity.getId(), new EspFeature.ESPTarget(livingEntity, EspFeature.ColorKind.STARRED_MOB));
      }
   }

   public static final boolean shouldEspReadyLatest() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 0 && !INSTANCE.getKeyESP();
   }

   public static final boolean shouldEspReadyPrevious() {
      return !INSTANCE.getEnabled() || !INSTANCE.getBatESP();
   }

   public static final boolean canHandleArmorStand(ArmorStand armorStand) {
      return INSTANCE.canHandleLivingEntitySecondary(armorStand) && INSTANCE.canHandleArmorStandAlt(armorStand);
   }

   private boolean getWitherESP() {
      return (Boolean)witherESPSetting.getValueDelegate(this, DELEGATED_PROPERTIES[21]);
   }

   public static final int resolveCount(ArmorStand armorStand) {
      return armorStand.getId();
   }

   private double resolveAmount(Entity entity, Entity entity2) {
      double value = entity.getX() - entity2.getX();
      double value2 = entity.getZ() - entity2.getZ();
      return value * value + value2 * value2;
   }

   private Number getPlayerNameScale() {
      return (Number)playerNameScaleSetting.getValueDelegate(this, DELEGATED_PROPERTIES[13]);
   }

   private Color getWitherColor() {
      return (Color)witherColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[22]);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.shouldEspReadyResolved() && MinecraftAccessor.getPlayer() != null) {
         LinkedHashMap map = new LinkedHashMap();
         List list = !this.getStarredMobESP() && !this.getKeyESP() ? null : new ArrayList();
         Sequence sequence = MobHeadTextureUtil.getSequence();

         for (Object item : KotlinResultUtils.iterable(sequence)) {
            Entity entity = (Entity)item;
            if (entity instanceof EnderMan && INSTANCE.canHandleLivingEntitySecondary((LivingEntity)entity) && ((EnderMan)entity).isInvisible()) {
               ((EnderMan)entity).setInvisible(false);
            }

            _swBlock: {
               if (entity instanceof ArmorStand) {
      if (list != null) {
                     list.add(entity);
                  }
            } else if (entity instanceof RemotePlayer) {
      if (!INSTANCE.canHandleLivingEntitySecondary((LivingEntity)entity)) {
                     break _swBlock;
                  }
      boolean flag = Objects.equals(
                     StringsKt.trim(NebulaRuntime.parseTextSecondary(((RemotePlayer)entity).getName().getString())).toString(), "Shadow Assassin"
                  );
      if (INSTANCE.getStarredMobESP() && flag) {
                     ((RemotePlayer)entity).setInvisible(false);
                     map.put(((RemotePlayer)entity).getId(), new EspFeature.ESPTarget((LivingEntity)entity, EspFeature.ColorKind.STARRED_MOB));
                  } else if (INSTANCE.getPlayerESP()) {
                     PlayerTeam team = ((RemotePlayer)entity).getTeam();
                     if ((team != null ? team.getNameTagVisibility() : null) != Visibility.NEVER) {
                        map.put(((RemotePlayer)entity).getId(), new EspFeature.ESPTarget((LivingEntity)entity, EspFeature.ColorKind.PLAYER));
                     }
                  }
            } else if (entity instanceof Bat) {
      if (INSTANCE.getBatESP()
                     && INSTANCE.canHandleLivingEntitySecondary((LivingEntity)entity)
                     && (((Bat)entity).getMaxHealth() == 100.0F || ((Bat)entity).getMaxHealth() == 200.0F)) {
                     map.put(((Bat)entity).getId(), new EspFeature.ESPTarget((LivingEntity)entity, EspFeature.ColorKind.BAT));
                  }
            } else if (entity instanceof WitherBoss) {
      if (INSTANCE.getWitherESP() && INSTANCE.canHandleLivingEntitySecondary((LivingEntity)entity) && !((WitherBoss)entity).isInvisible()) {
                     map.put(((WitherBoss)entity).getId(), new EspFeature.ESPTarget((LivingEntity)entity, EspFeature.ColorKind.WITHER));
                  }
            }
            }
         }

         if (this.getStarredMobESP()) {
            List list2 = list;
            if (list == null) {
               list2 = CollectionsKt.emptyList();
            }

            this.updateItems(list2, map);
         }

         secondaryEntries = map;
         List list3;
         if (this.getKeyESP()) {
            List list4 = list;
            if (list == null) {
               list4 = CollectionsKt.emptyList();
            }

            list3 = this.resolveItems(list4);
         } else {
            list3 = CollectionsKt.emptyList();
         }

         entriesList = list3;
      } else {
         this.updateSecondaryEntries();
      }
   }


   public static final boolean canHandleArmorStandAlt(ArmorStand armorStand, ArmorStand armorStand2) {
      return armorStand2 != armorStand && INSTANCE.canHandleLivingEntitySecondary(armorStand2) && INSTANCE.canHandleArmorStandSecondary(armorStand2);
   }

   private int getRenderType() {
      return ((Number)renderTypeDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }

   private boolean canHandleEntrySecondary(EspFeature.ESPTarget espTarget) {
      return switch (espTarget.getType()) {
         case PLAYER -> this.getPlayerESP() && this.getPlayerTracers();
         case STARRED_MOB -> this.getStarredMobESP() && this.getStarredMobTracers();
         case BAT -> this.getBatESP() && this.getBatTracers();
         case WITHER -> this.getWitherESP() && this.getWitherTracers();
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   public static final boolean shouldEspReadyNext() {
      return !INSTANCE.getEnabled() || !INSTANCE.getPlayerESP() || !INSTANCE.getPlayerNames();
   }

   public static final boolean shouldEspReadyPrimary() {
      return !INSTANCE.getEnabled() || !INSTANCE.getWitherESP();
   }

   @Subscribe
   private void onEntityRenderStateEvent(EntityRenderStateEvent entityRenderStateEvent) {
      if (this.shouldEspReadyResolved() && this.getRenderType() != 0) {
         EspFeature.ESPTarget espTarget = (EspFeature.ESPTarget)secondaryEntries.get(entityRenderStateEvent.getEntity().getId());
         if (espTarget != null) {
            EspFeature.ESPTarget espTarget2 = espTarget;
            if (espTarget2.getEntity() == entityRenderStateEvent.getEntity() && this.canHandleEntry(espTarget2)) {
               EntityOutlineEffect entityOutlineEffect;
               switch (this.getRenderType()) {
                  case 1:
                     entityOutlineEffect = new EntityOutlineEffect.Stroke(this.getOutlineThickness().floatValue(), this.getOutlineInnerThickness().floatValue());
                     break;
                  case 2:
                     entityOutlineEffect = new EntityOutlineEffect.Glow(this.getGlowRadius().floatValue(), this.getGlowIntensity().floatValue(), this.getGlowFalloff().floatValue());
                     break;
                  default:
                     return;
               }

               EntityOutlineEffect entityOutlineEffect2 = entityOutlineEffect;
               EntityOutlineRenderer.processEntityRenderState(
                  entityRenderStateEvent.getRenderState(), new EntityOutlineStyle(this.resolveColor(espTarget2).getRGB(), entityOutlineEffect2, this.getThroughWalls())
               );
            }
         }
      }
   }

   public static final boolean shouldEspReadyBackup() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldEspReadyCustom() {
      return !INSTANCE.getEnabled() || !INSTANCE.getStarredMobESP();
   }

   private boolean canHandleArmorStandSecondary(ArmorStand armorStand) {
      return !armorStand.getItemBySlot(EquipmentSlot.HEAD).isEmpty();
   }

   public static final boolean shouldEspReadyLocal() {
      return !INSTANCE.getEnabled() || !INSTANCE.getStarredMobESP();
   }

   private Number getOutlineInnerThickness() {
      return (Number)outlineInnerThicknessSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public static final boolean shouldEspReadyRemote() {
      return !INSTANCE.getEnabled() || !INSTANCE.getKeyESP();
   }

   public static final ArmorStand resolveArmorStand(List list, ArmorStand armorStand) {
      return INSTANCE.resolveArmorStandAlt(armorStand, list);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return espCategory;
   }


   public static final LivingEntity resolveLivingEntity(EspFeature espFeature, ArmorStand armorStand) {
      return espFeature.resolveLivingEntity(armorStand);
   }










   public static final boolean shouldEspReadyInner() {
      return !INSTANCE.getEnabled();
   }

   private boolean getBatESP() {
      return (Boolean)batESPSetting.getValueDelegate(this, DELEGATED_PROPERTIES[18]);
   }

   private Color getPlayerColor() {
      return (Color)playerColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[10]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(EspFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(EspFeature.class, "renderType", "getRenderType()I", 0),
         new PropertyReference1Impl(EspFeature.class, "throughWalls", "getThroughWalls()Z", 0),
         new PropertyReference1Impl(EspFeature.class, "edgesWidth", "getEdgesWidth()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(EspFeature.class, "outlineThickness", "getOutlineThickness()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(EspFeature.class, "outlineInnerThickness", "getOutlineInnerThickness()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(EspFeature.class, "glowRadius", "getGlowRadius()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(EspFeature.class, "glowIntensity", "getGlowIntensity()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(EspFeature.class, "glowFalloff", "getGlowFalloff()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(EspFeature.class, "playerESP", "getPlayerESP()Z", 0),
         new PropertyReference1Impl(EspFeature.class, "playerColor", "getPlayerColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(EspFeature.class, "playerTracers", "getPlayerTracers()Z", 0),
         new PropertyReference1Impl(EspFeature.class, "playerNames", "getPlayerNames()Z", 0),
         new PropertyReference1Impl(EspFeature.class, "playerNameScale", "getPlayerNameScale()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(EspFeature.class, "starredMobESP", "getStarredMobESP()Z", 0),
         new PropertyReference1Impl(EspFeature.class, "starredMobCurrentRoomOnly", "getStarredMobCurrentRoomOnly()Z", 0),
         new PropertyReference1Impl(EspFeature.class, "starredMobColor", "getStarredMobColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(EspFeature.class, "starredMobTracers", "getStarredMobTracers()Z", 0),
         new PropertyReference1Impl(EspFeature.class, "batESP", "getBatESP()Z", 0),
         new PropertyReference1Impl(EspFeature.class, "batColor", "getBatColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(EspFeature.class, "batTracers", "getBatTracers()Z", 0),
         new PropertyReference1Impl(EspFeature.class, "witherESP", "getWitherESP()Z", 0),
         new PropertyReference1Impl(EspFeature.class, "witherColor", "getWitherColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(EspFeature.class, "witherTracers", "getWitherTracers()Z", 0),
         new PropertyReference1Impl(EspFeature.class, "keyESP", "getKeyESP()Z", 0),
         new PropertyReference1Impl(EspFeature.class, "keyColor", "getKeyColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(EspFeature.class, "keyTracers", "getKeyTracers()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      String[] strs = new String[]{"Wither Key", "Blood Key"};
      entries = SetsKt.setOf(strs);
      FeatureBase featureBase = INSTANCE;
      String[] strs2 = new String[]{"Bounding Box", "Outline", "Glow"};
      renderTypeDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 1, "Render Type", null, strs2, ((kotlin.jvm.functions.Function0) EspFeature::shouldEspReadyAdjusted), null, 36, null);
   }

   private void updateEntry(Render3DEvent render3DEvent, AABB bounds, Color color) {
      WorldRender3D.INSTANCE
         .handleRenderDEvent(
            render3DEvent,
            bounds,
            ColorUtil.withAlpha(color, color.getAlpha() / 4),
            color,
            this.getEdgesWidth().doubleValue(),
            !this.getThroughWalls(),
            !this.getThroughWalls()
         );
   }

   private void updateSecondaryEntries() {
      secondaryEntries = MapsKt.emptyMap();
      entriesList = CollectionsKt.emptyList();
   }

   public static final boolean shouldEspReadyOuter() {
      return !INSTANCE.getEnabled() || !INSTANCE.getStarredMobESP();
   }

   private boolean getKeyTracers() {
      return (Boolean)keyTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[26]);
   }

   public static final boolean shouldEspReadyDetailed() {
      return !INSTANCE.getEnabled() || !INSTANCE.getPlayerESP();
   }

   public static final boolean shouldEspReadyCompact() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 1;
   }

   private boolean canHandleArmorStandAlt(ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            String str = NebulaRuntime.parseTextSecondary(text);
            if (str != null) {
               return KotlinStdlib.containsChar(str, '\u272f', false, 2);
            }
         }
      }

      return false;
   }

   private Number getGlowFalloff() {
      return (Number)glowFalloffSetting.getValueDelegate(this, DELEGATED_PROPERTIES[8]);
   }

   public static final boolean shouldEspReadyFiltered() {
      return !INSTANCE.getEnabled() || !INSTANCE.getPlayerESP();
   }

   private boolean getPlayerESP() {
      return (Boolean)playerESPSetting.getValueDelegate(this, DELEGATED_PROPERTIES[9]);
   }

   private Number getEdgesWidth() {
      return (Number)edgesWidthSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private boolean shouldEspReadyResolved() {
      return this.getEnabled() && DungeonBossPhaseTracker.INSTANCE.isActive();
   }

   private Color getStarredMobColor() {
      return (Color)starredMobColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[16]);
   }

   private boolean canHandleLivingEntity(LivingEntity livingEntity) {
      if (!this.canHandleLivingEntitySecondary(livingEntity)) {
         return false;
      } else {
         return switch ((Object) (livingEntity)) {
         case RemotePlayer _ -> {
               String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(((RemotePlayer)livingEntity).getName().getString())).toString();
               yield !(!Objects.equals(str, "Lost Adventurer") && !Objects.equals(str, "Diamond Guy")) || (!((RemotePlayer)livingEntity).isInvisible() && !MobHeadTextureUtil.matchesPlayerPrimary((Player)livingEntity));
            }
         case AbstractSkeleton _ -> !((Monster)livingEntity).isInvisible();
         case Zombie _ -> !((Monster)livingEntity).isInvisible();
         case EnderMan _ -> true;
         case null, default -> false;
      };
      }
   }

   private boolean getPlayerNames() {
      return (Boolean)playerNamesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[12]);
   }

   private boolean canHandleLivingEntitySecondary(LivingEntity livingEntity) {
      return livingEntity.isAlive() && livingEntity.getHealth() > 0.0F && MobHeadTextureUtil.matchesEntityAlt(livingEntity);
   }

   public static final boolean shouldEntries(ArmorStand armorStand) {
      if (INSTANCE.canHandleLivingEntitySecondary(armorStand)) {
         String str;
         Iterable iterable;
         label29: {
            iterable = entries;
            Component customName = armorStand.getCustomName();
            if (customName != null) {
               str = customName.getString();
               if (str != null) {
                  str = NebulaRuntime.parseTextSecondary(str);
                  if (str != null) {
                     str = StringsKt.trim(str).toString();
                     break label29;
                  }
               }
            }

            str = null;
         }

         if (CollectionsKt.contains(iterable, str)) {
            return true;
         }
      }

      return false;
   }

   private boolean getWitherTracers() {
      return (Boolean)witherTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[23]);
   }

   private AABB resolveBounds(ArmorStand armorStand, float floatVal) {
      Vec3 vec = MobHeadTextureUtil.resolveVecForEntity(armorStand, floatVal);
      double value = armorStand.getEyePosition().y - armorStand.getY();
      Vec3 vec2 = vec.add(0.0, value, 0.0);
      double value2 = armorStand.isSmall() ? 0.2 : 0.3;
      return new AABB(vec2.x - value2, vec2.y - value2, vec2.z - value2, vec2.x + value2, vec2.y + value2, vec2.z + value2);
   }

   private Number getGlowRadius() {
      return (Number)glowRadiusSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   private Number getGlowIntensity() {
      return (Number)glowIntensitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   private boolean getStarredMobCurrentRoomOnly() {
      return (Boolean)starredMobCurrentRoomOnlySetting.getValueDelegate(this, DELEGATED_PROPERTIES[15]);
   }

   private ArmorStand resolveArmorStandAlt(ArmorStand armorStand2, List list) {
      if (this.canHandleArmorStandSecondary(armorStand2)) {
         return armorStand2;
      } else {
         Sequence sequence = SequencesKt.filter(
            SequencesKt.filter(CollectionsKt.asSequence(list), ((kotlin.jvm.functions.Function1) armorStand -> EspFeature.canHandleArmorStandAlt(armorStand2, (ArmorStand) armorStand))), ((kotlin.jvm.functions.Function1) armorStand -> EspFeature.canHandleArmorStandSecondary(armorStand2, (ArmorStand) armorStand))
         );
         Iterator it = sequence.iterator();
         Object obj;
         if (!it.hasNext()) {
            obj = null;
         } else {
            Object item = it.next();
            if (!it.hasNext()) {
               obj = (ArmorStand)item;
            } else {
               ArmorStand armorStand3 = (ArmorStand)item;
               double distSq = armorStand3.distanceToSqr(armorStand2);

               do {
                  Object item2 = it.next();
                  ArmorStand armorStand4 = (ArmorStand)item2;
                  double distSq2 = armorStand4.distanceToSqr(armorStand2);
                  if (Double.compare(distSq, distSq2) > 0) {
                     item = item2;
                     distSq = distSq2;
                  }
               } while (it.hasNext());

               obj = (ArmorStand)item;
            }
         }

         if (obj == null) {
            obj = armorStand2;
         }

         return ((ArmorStand)(obj));
      }
   }

   public static final boolean shouldEspReadyActive() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 2;
   }

   private boolean getStarredMobESP() {
      return (Boolean)starredMobESPSetting.getValueDelegate(this, DELEGATED_PROPERTIES[14]);
   }

   public static final boolean shouldEspReadyUpdated() {
      return !INSTANCE.getEnabled() || INSTANCE.getRenderType() != 2;
   }

   private Color resolveColor(EspFeature.ESPTarget espTarget) {
      return switch (espTarget.getType()) {
         case PLAYER -> this.getPlayerColor();
         case STARRED_MOB -> this.getStarredMobColor();
         case BAT -> this.getBatColor();
         case WITHER -> this.getWitherColor();
         default -> throw new NoWhenBranchMatchedException();
      };
   }

   private LivingEntity resolveLivingEntity(ArmorStand armorStand) {
      AABB bounds = armorStand.getBoundingBox().inflate(0.2, 2.0, 0.2);
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      Sequence sequence2 = SequencesKt.filter(SequencesKt.filter(sequence, EspFeature.ActionCallback.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> EspFeature.canHandleArmorStand(armorStand, (LivingEntity) livingEntity)));
      Iterator it = sequence2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            LivingEntity livingEntity2 = (LivingEntity)item;
            double value = INSTANCE.resolveAmount(livingEntity2, armorStand);

            do {
               Object item2 = it.next();
               LivingEntity livingEntity3 = (LivingEntity)item2;
               double value2 = INSTANCE.resolveAmount(livingEntity3, armorStand);
               if (Double.compare(value, value2) > 0) {
                  item = item2;
                  value = value2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      return (LivingEntity)obj;
   }


   public static final boolean canHandleArmorStandSecondary(ArmorStand armorStand, ArmorStand armorStand2) {
      return INSTANCE.resolveAmount(armorStand2, armorStand) <= 1.0 && Math.abs(armorStand2.getY() - armorStand.getY()) <= 2.5;
   }

   public static final boolean shouldEspReadyAdjusted() {
      return !INSTANCE.getEnabled();
   }

   public static enum ColorKind {
      PLAYER,
      STARRED_MOB,
      BAT,
      WITHER;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class ESPTarget {
      public final LivingEntity entity;
      public final EspFeature.ColorKind type;

      public final EspFeature.ColorKind getType() {
         return this.type;
      }

      public ESPTarget(LivingEntity entity2, EspFeature.ColorKind type2) {
         this.entity = entity2;
         this.type = type2;
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof EspFeature.ESPTarget)) {
            return false;
         } else {
            EspFeature.ESPTarget espTarget = (EspFeature.ESPTarget)other;
            return (Objects.equals(this.entity, espTarget.entity)) && (this.type == espTarget.type);
         }
      }

      @Override
      public String toString() {
         return "ESPTarget(entity=" + this.entity + ", type=" + this.type + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.entity.hashCode();
         return idx * 31 + this.type.hashCode();
      }

      public final LivingEntity getEntity() {
         return this.entity;
      }
   }


   

   public static final class ActionCallback implements Function1 {
      public static final EspFeature.ActionCallback INSTANCE = new EspFeature.ActionCallback();

      public final Boolean resolveFlag(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlag(obj);
      }
   }
}
