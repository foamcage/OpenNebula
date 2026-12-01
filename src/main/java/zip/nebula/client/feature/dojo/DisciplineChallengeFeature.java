package zip.nebula.client.feature.dojo;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.DojoModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.pathfinding.walk.JumpTrajectorySimulator;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.MovementController;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
public final class DisciplineChallengeFeature implements FeatureBase {
   public static final DisciplineChallengeFeature INSTANCE = new DisciplineChallengeFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory disciplineChallengeCategory = ConfigManager.getOrCreateCategoryWithDefaults(DojoModule.INSTANCE.getConfigManager(), "Discipline Challenge", null, 2, null);
   public static final ToggleSetting autoSwordSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Auto Sword", "Automatically swaps to the matching sword based on the zombie's helmet.", null, null, 24, null
   );
   public static final ToggleSetting autoClickSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Auto Click",
      "Left-clicks a zombie under the crosshair once its sword is held, once per zombie. Disable to attack manually.",
      null,
      null,
      24,
      null
   );
   public static final ToggleSetting aimbotSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Aimbot",
      "Turns to the next zombie, picked by how quickly it can be reached and turned to and how close it is to the others.",
      null,
      null,
      24,
      null
   );
   public static final ToggleSetting walkSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Walk to Zombies",
      "Walks to the zombie aimed at. Without it, only zombies in reach are aimed at.",
      ((kotlin.jvm.functions.Function0) DisciplineChallengeFeature::isInactive),
      null,
      16,
      null
   );
   public static final SliderSetting rotSpeedSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 0.4, "Rotation Speed", "Lower = faster aim.", 0.05, 1.0, 2, null, ((kotlin.jvm.functions.Function0) DisciplineChallengeFeature::isInactivePrimary), null, 320, null
   );
   public static final Set itemSet = new LinkedHashSet();
   public static final Map lookupMap = new LinkedHashMap();
   public static final Function1 function = entity -> DisciplineChallengeFeature.matchesEntity((Entity) entity);
   public static boolean enabled;
   public static int tickCounter;
   public static Zombie zombie;
   public static int count;
   public static EntityAim entityAim;
   public static RotationHandle context;
   public static boolean enabledPrimary;
   public static int countPrimary = -2;
   public static int tickCounterPrimary;

   private boolean isReady() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (this.getAutoClick()
         && MinecraftAccessor.getInstance().gui.screen() == null
         && !HotbarSwapManager.INSTANCE.isState()
         && tickCounter - countPrimary >= 2) {
         ((zip.nebula.client.mixins.accessor.MinecraftAccessor)MinecraftAccessor.getInstance()).invokePick(1.0F);
         Zombie zombie2 = this.getZombie();
         if (zombie2 == null) {
            return false;
         } else {
            Zombie zombie3 = zombie2;
            Integer intVal = this.resolveIndexForZombie(zombie3);
            int selectedSlot = player.getInventory().getSelectedSlot();
            if (intVal != null && intVal == selectedSlot) {
               InputController.INSTANCE.leftClick();
               itemSet.add(zombie3.getUUID());
               countPrimary = tickCounter;
               selectedSlot = tickCounterPrimary++;
               String str = this.resolveLabelForZombie(zombie3);
               String text = zombie3 == zombie ? "" : ", passing in front";
               int idx = tickCounterPrimary;
               String text2 = text;
               String text3 = str;
               NebulaChatLogger.logText("Discipline", "Hit " + text3 + text2 + ", " + idx + " hits");
               if (zombie3 == zombie) {
                  this.resetStatePrimary();
               }

               return true;
            } else {
               return false;
            }
         }
      } else {
         return false;
      }
   }

   private Double resolveScoreForVecHolder(DisciplineChallengeFeature.VecHolder vecHolder, Zombie zombie2) {
      double value;
      if (this.getWalk()) {
         double value2 = 0.0;
         double value3 = WorldUtils.horizontalDistance(vecHolder.getVec(), zombie2.position()) - 2.0;
         value = Math.max(value2, value3) / 5.6;
      } else {
         if (zombie2.getBoundingBox().distanceToSqr(vecHolder.getVecPrimary())
            > Math.pow(MinecraftAccessor.getPlayer().entityInteractionRange() + 1.0, (double)2)) {
            return null;
         }

         value = 0.0;
      }

      double value4;
      double value5;
      label29: {
         label28: {
            value4 = value;
            Vec3 center = zombie2.getBoundingBox().getCenter();
            double value6 = (double)vecHolder.getRotation().computeDistance(Rotation.COMPANION.resolveRotationSecondary(center, vecHolder.getVecPrimary()));
            double value7 = Math.toDegrees(2.0 * Math.atan2((double)zombie2.getBbWidth() / 2.0, Math.max(vecHolder.getVecPrimary().distanceTo(center), 0.1)));
            value5 = RotationController.INSTANCE.resolveDistanceExtra(value6, this.getRotSpeed().doubleValue(), value7);
            if (this.getAutoSword()) {
               Integer intVal = this.resolveIndexForZombie(zombie2);
               int count2 = vecHolder.getCount();
               if (intVal == null) {
                  break label28;
               }

               if (intVal != count2) {
                  break label28;
               }
            }

            value = 0.0;
            break label29;
         }

         value = 0.1;
      }

      double value8 = value;
      return Math.max(value4, Math.max(value5, value8));
   }

   private void resetState() {
      this.updateStatePrimary();
      itemSet.clear();
      lookupMap.clear();
      tickCounterPrimary = 0;
      tickCounter = 0;
      countPrimary = -2;
      enabled = false;
   }

   private String resolveLabelForZombie(Zombie zombie2) {
      Integer intVal = this.resolveIndexForZombie(zombie2);
      byte sizeDp = 3;
      String str;
      if (intVal != null && intVal == sizeDp) {
         str = "diamond";
      } else {
         sizeDp = 2;
         if (intVal != null && intVal == sizeDp) {
            str = "gold";
         } else {
            sizeDp = 1;
            str = intVal != null && intVal == sizeDp ? "iron" : "leather";
         }
      }

      String text = str;
      String text2 = "%.1f";
      Object[] objs = new Object[]{MinecraftAccessor.getPlayer().distanceTo(zombie2)};
      return text + " zombie " + String.format(text2, objs) + " blocks away";
   }

   private Zombie resolveZombieForItems(List list) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      DisciplineChallengeFeature.VecHolder vecHolder = new DisciplineChallengeFeature.VecHolder(
         player.position(), player.getEyePosition(), Rotation.COMPANION.getRotationSecondary(), HotbarSwapManager.INSTANCE.getCount()
      );
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         Zombie zombie2 = (Zombie)item;
         Double value = INSTANCE.resolveScoreForZombie(zombie2, vecHolder, list);
         Pair pair;
         if (value != null) {
            double value2 = value.doubleValue();
            pair = TuplesKt.to(zombie2, value2);
         } else {
            pair = null;
         }

         if (pair != null) {
            Pair pair2 = pair;
            list2.add(pair2);
         }
      }

      List list3 = (List)list2;
      Iterable iterable2 = list3;
      Iterator it = iterable2.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item2 = it.next();
         if (!it.hasNext()) {
            obj = item2;
         } else {
            Pair pair3 = (Pair)item2;
            double value3 = ((Number)pair3.getSecond()).doubleValue();

            do {
               Object item3 = it.next();
               Pair pair4 = (Pair)item3;
               double value4 = ((Number)pair4.getSecond()).doubleValue();
               if (Double.compare(value3, value4) > 0) {
                  item2 = item3;
                  value3 = value4;
               }
            } while (it.hasNext());

            obj = item2;
         }
      }

      obj = (Pair)obj;
      if ((Pair)obj == null) {
         return null;
      } else {
         Pair pair5 = (Pair)obj;
         Iterable iterable3 = list3;
         Iterator it2 = iterable3.iterator();

         obj = null;
         while (it2.hasNext()) {
               Object item4 = it2.next();
               Pair pair6 = (Pair)item4;
               if (pair6.getFirst() != zombie) {
                  continue;
               }

               obj = item4;
               break;
            }

         obj = (Pair)obj;
         if ((Pair)obj == null) {
            return (Zombie)pair5.getFirst();
         } else {
            Pair pair7 = (Pair)obj;
            return ((Number)pair5.getSecond()).doubleValue() + 0.15 < ((Number)pair7.getSecond()).doubleValue()
               ? (Zombie)pair5.getFirst()
               : (Zombie)pair7.getFirst();
         }
      }
   }

   public static final void processZombie(Zombie zombie2) {
      if (zombie == zombie2) {
         INSTANCE.handleDiscipline(zombie2, "the view can't get on it");
      }
   }


   private void updateState() {
      if (enabledPrimary) {
         MovementController.OverrideClientInput.INSTANCE.clearAllOverrides();
         enabledPrimary = false;
      }
   }

   private void handleDiscipline(Zombie zombie2, String str) {
      NebulaChatLogger.logText("Discipline", "Leaving " + this.resolveLabelForZombie(zombie2) + " for 4 s: " + str);
      lookupMap.put(zombie2.getUUID(), tickCounter + 80);
      if (zombie2 == zombie) {
         this.updateStatePrimary();
      }
   }

   private Number getRotSpeed() {
      return (Number)rotSpeedSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }




   public static final boolean matchesEntity(Entity entity) {
      return false;
   }

   private void updateStatePrimary() {
      this.resetStatePrimary();
      if (context != null) {
         context.processTarget();
      }

      context = null;
      this.updateState();
   }

   private void resetStatePrimary() {
      zombie = null;
      entityAim = null;
   }

   private boolean getAutoClick() {
      return (Boolean)autoClickSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private boolean getWalk() {
      return (Boolean)walkSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }


   private void updateStateSecondary() {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (zombie != null) {
         Zombie zombie2 = zombie;
         if (tickCounter - count >= 120) {
            INSTANCE.handleDiscipline(zombie2, "no hit in 6 s");
         }
      }

      List items = this.getItems();
      Zombie zombie3 = this.resolveZombieForItems(items);
      if (zombie3 == null) {
         this.updateStatePrimary();
      } else {
         if (zombie3 != zombie) {
            NebulaChatLogger.logText("Discipline", "Going for " + this.resolveLabelForZombie(zombie3) + ", " + items.size() + " left");
            zombie = zombie3;
            count = tickCounter;
            entityAim = new EntityAim(zombie3, 32.0, function);
         }

         if (this.getWalk() && WorldUtils.horizontalDistance(player.position(), zombie3.position()) > 2.0) {
            float yaw = Rotation.COMPANION.resolveRotationSecondary(zombie3.position(), player.getEyePosition()).getYaw();
            if (!JumpTrajectorySimulator.invokeWithDefaults(JumpTrajectorySimulator.INSTANCE, yaw, 0.0, false, 0, 0.0, 0, null, 126, null)) {
               this.handleDiscipline(zombie3, "no walk towards it");
               return;
            }

            MovementController.moveAlongYawDefault(MovementController.INSTANCE, yaw, player.getYRot(), false, false, false, 28, null);
            enabledPrimary = true;
         } else {
            this.updateState();
         }

         context = RotationController.invokeWithDefaults(
            RotationController.INSTANCE,
            entityAim,
            new AimSettings(this.getRotSpeed().doubleValue(), ((Runnable) () -> DisciplineChallengeFeature.processZombie(zombie3))),
            false,
            4,
            null
         );
      }
   }

   @Override
   public SettingCategory getSettingCategory() {
      return disciplineChallengeCategory;
   }









   public static final boolean isInactive() {
      return !INSTANCE.getAimbot();
   }



   public static final boolean isInactivePrimary() {
      return !INSTANCE.getAimbot();
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.resetState();
   }

   private Integer resolveIndexForZombie(Zombie zombie2) {
      Item itemStack = zombie2.getItemBySlot(EquipmentSlot.HEAD).getItem();
      return Objects.equals(itemStack, Items.DIAMOND_HELMET)
         ? 3
         : (
            Objects.equals(itemStack, Items.GOLDEN_HELMET)
               ? 2
               : (Objects.equals(itemStack, Items.IRON_HELMET) ? 1 : (Objects.equals(itemStack, Items.LEATHER_HELMET) ? 0 : null))
         );
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(DisciplineChallengeFeature.class, "autoSword", "getAutoSword()Z", 0),
         new PropertyReference1Impl(DisciplineChallengeFeature.class, "autoClick", "getAutoClick()Z", 0),
         new PropertyReference1Impl(DisciplineChallengeFeature.class, "aimbot", "getAimbot()Z", 0),
         new PropertyReference1Impl(DisciplineChallengeFeature.class, "walk", "getWalk()Z", 0),
         new PropertyReference1Impl(DisciplineChallengeFeature.class, "rotSpeed", "getRotSpeed()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private Double resolveScoreForZombie(Zombie zombie2, DisciplineChallengeFeature.VecHolder vecHolder, List list) {
      Object value = this.resolveScoreForVecHolder(vecHolder, zombie2);
      if (value != null) {
         double value2 = ((Double) value);
         DisciplineChallengeFeature.VecHolder vecHolder2 = this.transformVecHolder(vecHolder, zombie2);
         Iterable iterable = list;
         Collection list2 = new ArrayList();

         for (Object item : iterable) {
            Zombie zombie3 = (Zombie)item;
            if (zombie3 != zombie2) {
               list2.add(item);
            }
         }

         iterable = (List)list2;
         list2 = new ArrayList();

         for (Object item2 : iterable) {
            Zombie zombie4 = (Zombie)item2;
            value = INSTANCE.resolveScoreForVecHolder(vecHolder2, zombie4);
            if (value != null) {
               Double value3 = ((Double) value);
               list2.add(value3);
            }
         }

         value = ((CollectionsKt.minOrNull(((Iterable<Comparable>)((List)list2)))));
         double value4 = value != null ? ((Double) value) : 0.0;
         return value2 + 0.5 * value4;
      } else {
         return null;
      }
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!DojoArenaState.INSTANCE.isEnabled()) {
         if (enabled) {
            this.resetState();
         }
      } else if (DojoArenaState.INSTANCE.getDojoChallengeType() != DojoChallengeType.Discipline) {
         this.updateStatePrimary();
      } else {
         enabled = true;
         int idx = tickCounter++;
         this.updateStateFallback();
         boolean isReady = this.isReady();
         if (this.getAimbot()) {
            this.updateStateSecondary();
         } else {
            this.updateStatePrimary();
         }

         if (!isReady) {
            Zombie zombie2 = zombie;
            if (zombie == null) {
               zombie2 = this.getZombie();
               if (zombie2 == null) {
                  return;
               }
            }

            Zombie zombie3 = zombie2;
            Integer intVal = this.resolveIndexForZombie(zombie3);
            if (intVal != null) {
               int index = intVal;
               if (this.getAutoSword() && HotbarSwapManager.INSTANCE.getCount() != index) {
                  HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, index, false, null, 6, null);
               }
            }
         }
      }
   }

   private boolean getAutoSword() {
      return (Boolean)autoSwordSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private Zombie getZombie() {
      HitResult hitResult = MinecraftAccessor.getInstance().hitResult;
      Entity entity = hitResult instanceof EntityHitResult
         ? (hitResult instanceof EntityHitResult ? (EntityHitResult)hitResult : null).getEntity()
         : null;
      if (!(entity instanceof Zombie)) {
         return null;
      } else {
         Zombie zombie2 = (entity instanceof Zombie ? (Zombie)entity : null);
         return zombie2.isAlive() && !itemSet.contains(zombie2.getUUID()) && INSTANCE.resolveIndexForZombie(zombie2) != null ? zombie2 : null;
      }
   }

   private boolean getAimbot() {
      return (Boolean)aimbotSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public static final boolean matchesIndex(Integer intVal) {
      return intVal <= tickCounter;
   }

   private List getItems() {
      final kotlin.jvm.functions.Function1 captured1 = intVal -> DisciplineChallengeFeature.matchesIndex((java.lang.Integer) intVal);
      lookupMap.values().removeIf(((java.util.function.Predicate) arg -> DisciplineChallengeFeature.matchesFunction(captured1, arg)));
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      double value = 24.0;
      AABB bounds = new AABB(
         vec.x - value - (double)1,
         vec.y - value - (double)1,
         vec.z - value - (double)1,
         vec.x + value + (double)1,
         vec.y + value + (double)1,
         vec.z + value + (double)1
      );
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);
      return SequencesKt.toList(
         SequencesKt.filter(
            SequencesKt.filter(SequencesKt.filter(sequence, DisciplineChallengeFeature.ConsumerCallback.INSTANCE), new DisciplineChallengeFeature.ConsumerCallbackSecondary(vec, value)),
            ((kotlin.jvm.functions.Function1) zombie -> DisciplineChallengeFeature.matchesZombie((Zombie) zombie))
         )
      );
   }

   public static final boolean matchesFunction(Function1 callback, Object obj) {
      return (Boolean)callback.invoke(obj);
   }

   public static final boolean matchesZombie(Zombie zombie2) {
      return zombie2.isAlive() && !itemSet.contains(zombie2.getUUID()) && !lookupMap.containsKey(zombie2.getUUID()) && INSTANCE.resolveIndexForZombie(zombie2) != null;
   }


   private void updateStateFallback() {
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      double value = 24.0;
      AABB bounds = new AABB(
         vec.x - value - (double)1,
         vec.y - value - (double)1,
         vec.z - value - (double)1,
         vec.x + value + (double)1,
         vec.y + value + (double)1,
         vec.z + value + (double)1
      );
      Sequence sequence = MobHeadTextureUtil.resolveSequenceForBounds(bounds);

      for (Zombie zombie2 : ((Iterable<Zombie>)(KotlinResultUtils.iterable(SequencesKt.filter(SequencesKt.filter(sequence, DisciplineChallengeFeature.ConsumerCallbackPrimary.INSTANCE), new DisciplineChallengeFeature.ConsumerCallbackFallback(vec, value)))))) {
         if (zombie2.hurtTime > 0) {
            itemSet.add(zombie2.getUUID());
         }
      }
   }

   private DisciplineChallengeFeature.VecHolder transformVecHolder(DisciplineChallengeFeature.VecHolder vecHolder, Zombie zombie2) {
      Vec3 vec = zombie2.position();
      double horizDist = WorldUtils.horizontalDistance(vecHolder.getVec(), vec);
      Vec3 vec2;
      if (this.getWalk() && horizDist > 2.0) {
         double value = 2.0 / horizDist;
         vec2 = new Vec3(vec.x + (vecHolder.getVec().x - vec.x) * value, vecHolder.getVec().y, vec.z + (vecHolder.getVec().z - vec.z) * value);
      } else {
         vec2 = vecHolder.getVec();
      }

      Vec3 vec3 = vec2;
      Vec3 vec4 = vec3.add(0.0, (double)MinecraftAccessor.getPlayer().getEyeHeight(), 0.0);
      Rotation rotation = Rotation.COMPANION.resolveRotationSecondary(zombie2.getBoundingBox().getCenter(), vec4);
      Integer intVal = this.resolveIndexForZombie(zombie2);
      return new DisciplineChallengeFeature.VecHolder(vec3, vec4, rotation, intVal != null ? intVal : vecHolder.getCount());
   }

   public static final class ConsumerCallback implements Function1 {
      public static final DisciplineChallengeFeature.ConsumerCallback INSTANCE = new DisciplineChallengeFeature.ConsumerCallback();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof Zombie;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   public static final class VecHolder {
      public final Vec3 vec;
      public final Vec3 vecPrimary;
      public final Rotation rotation;
      public final int count;

      public final Rotation getRotation() {
         return this.rotation;
      }

      public final Vec3 getVecPrimary() {
         return this.vecPrimary;
      }

      public final Vec3 getVec() {
         return this.vec;
      }

      public final int getCount() {
         return this.count;
      }

      public VecHolder(Vec3 vec2, Vec3 vecPrimary2, Rotation rotation2, int count2) {
         this.vec = vec2;
         this.vecPrimary = vecPrimary2;
         this.rotation = rotation2;
         this.count = count2;
      }
   }

   public static final class ConsumerCallbackPrimary implements Function1 {
      public static final DisciplineChallengeFeature.ConsumerCallbackPrimary INSTANCE = new DisciplineChallengeFeature.ConsumerCallbackPrimary();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof Zombie;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   public static final class ConsumerCallbackSecondary implements Function1 {
      public final Vec3 vec;
      public final double distance;

      public ConsumerCallbackSecondary(Vec3 vec2, double distance2) {
         this.vec = vec2;
         this.distance = distance2;
      }

      public final Boolean resolveFlagForEntity(Entity entity) {
         return entity.position().distanceTo(this.vec) < this.distance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForEntity((Entity)obj);
      }
   }

   public static final class ConsumerCallbackFallback implements Function1 {
      public final Vec3 vec;
      public final double distance;

      public ConsumerCallbackFallback(Vec3 vec2, double distance2) {
         this.vec = vec2;
         this.distance = distance2;
      }

      public final Boolean resolveFlagForEntity(Entity entity) {
         return entity.position().distanceTo(this.vec) < this.distance;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForEntity((Entity)obj);
      }
   }
}
