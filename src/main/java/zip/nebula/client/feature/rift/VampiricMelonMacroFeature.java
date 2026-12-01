package zip.nebula.client.feature.rift;

import zip.nebula.client.util.pathfinding.settings.WalkSettings;
import androidx.compose.runtime.Composer;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.api.MacroTravelTask;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.ClientWorldEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.combat.weapons.CombatTargetExtensions;
import zip.nebula.client.feature.combat.FireVeilController;
import zip.nebula.client.feature.combat.weapons.MeleeCombatStrategy;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.hud.core.HudComposeLocals;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.core.RotationSettings;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import zip.nebula.client.feature.rift.navigation.RiftDropSellerTask;
import zip.nebula.client.feature.rift.navigation.RiftReturnAction;
import zip.nebula.client.feature.rift.navigation.RiftWarpDestination;
import zip.nebula.client.feature.rift.vampire.VampiricMelonHudOverlay;
public final class VampiricMelonMacroFeature extends SkyblockMacroBase implements FeatureBase {
   public static final VampiricMelonMacroFeature INSTANCE = new VampiricMelonMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final Role role = Role.Alpha;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting toggleVampiricMelonMacroSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Vampiric Melon Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> VampiricMelonMacroFeature.handleMelonMacro(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final MacroStatsTracker.NamedEntry collectedStat = INSTANCE.getSessionStats().getText("Collected");
   public static final ToggleSetting showHudSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, true, "Show Stats HUD", null, null, null, 28, null);
   public static final List ITEMS = CollectionsKt.listOf(
      HudComposeLocals.createFeatureHudElementDefault(
         INSTANCE, "Vampiric Melon Stats", null, ((kotlin.jvm.functions.Function0) VampiricMelonMacroFeature::shouldMelonMacroSafe), null, VampiricMelonMacroFeature.VampiricMelonHudSingletons.INSTANCE.getComposableContent(), 10, null
      )
   );
   public static final RiftDropSellerTask.Settings livingEntityFilter = new RiftDropSellerTask.Settings(((kotlin.jvm.functions.Function1) str -> VampiricMelonMacroFeature.handleText((java.lang.String) str)));
   public static final AreaRequirement component = new AreaRequirement(
      "Stillgore Ch\u00e2teau mainland", ((kotlin.jvm.functions.Function0) () -> VampiricMelonMacroFeature.canVampiricMelonMacroFeature((VampiricMelonMacroFeature)(INSTANCE)))
   );
   public static final MeleeCombatStrategy combatHelper = new MeleeCombatStrategy(new MeleeCombatStrategy.MeleeWeaponSettings(2.0));
   public static final List ACTIVE_ITEMS;
   public static final Cache lookupCache = Caffeine.newBuilder().expireAfterWrite(Duration.ofSeconds(10L)).build();
   public static LivingEntity livingEntity;
   public static VampiricMelonMacroFeature.MacroState macroState = VampiricMelonMacroFeature.MacroState.Start;

   public final MacroStatsTracker.NamedEntry getCollectedStat() {
      return collectedStat;
   }

   public static final void updateMelonMacro() {
      livingEntity = null;
      FireVeilController.INSTANCE.stopTask();
   }

   @Override
   public void onFullPause() {
      this.clearRuntimeState();
   }

   @Override
   public boolean onFailsafeResume() {
      this.resetTransientState();
      return true;
   }

   @Override
   public void resetTransientState() {
      this.clearRuntimeState();
      lookupCache.invalidateAll();
      this.handleMacroState(VampiricMelonMacroFeature.MacroState.Start);
   }

   @Override
   public MacroTravelTask createReturnRoute() {
      return this.getRiftTravelHelper();
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return component;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa81e0} ({@code Java_zip_nebula_client_IllIlIlIlIIllIlIIIllllIIlIllIIIIlllllllIIlIIIlIlllIIlIIllIllIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIlIlIlIIllIlIIIllllIIlIllIIIIlllllllIIlIIIlIlllIIlIIllIllIlIl}
    * @jniSymbol {@code llllllllIllIIIIIIIlIIllIIIIIIllIlllIlllIlIllllIllIllIIlIIIIllIlI}
    */
   @Override
   public native boolean isBusy();


   private boolean hasLivingEntity(LivingEntity livingEntity2) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         List list = level.players();
         if (list != null) {
            Iterable iterable = list;
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               Iterator it = iterable.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)obj;
                  if (!Objects.equals(abstractClientPlayer, MinecraftAccessor.getPlayer())
                     && WorldUtils.horizontalDistance(abstractClientPlayer.position(), livingEntity2.position()) < 3.0) {
                     flag = true;
                     break;
                  }
               }
            }

            return flag;
         }
      }

      return false;
   }

   public final String getText() {
      String str;
      if (RiftDropSellerTask.INSTANCE.isRunning()) {
         str = RiftDropSellerTask.INSTANCE.getText();
      } else {
         switch (macroState) {
            case Start:
               str = "Starting";
               break;
            case Farming:
               str = "Killing Thralls";
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }

      return str;
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa81e0} ({@code Java_zip_nebula_client_IllIlIlIlIIllIlIIIllllIIlIllIIIIlllllllIIlIIIlIlllIIlIIllIllIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIlIlIlIIllIlIIIllllIIlIllIIIIlllllllIIlIIIlIlllIIlIIllIllIlIl}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();


   private List collectItems() {
      Sequence sequence = MobHeadTextureUtil.getSequence();
      return SequencesKt.toList(
         SequencesKt.filter(
            SequencesKt.filter(
               SequencesKt.filter(SequencesKt.filter(sequence, VampiricMelonMacroFeature.LivingEntityFilter.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> VampiricMelonMacroFeature.canLivingEntity((LivingEntity) livingEntity))),
               ((kotlin.jvm.functions.Function1) livingEntity -> VampiricMelonMacroFeature.hasLivingEntityNow((LivingEntity) livingEntity))
            ),
            ((kotlin.jvm.functions.Function1) livingEntity -> VampiricMelonMacroFeature.canLivingEntityNow((LivingEntity) livingEntity))
         )
      );
   }


   @Override
   public void clearRuntimeState() {
      RiftDropSellerTask.INSTANCE.stopIfRunning();
      livingEntity = null;
      FireVeilController.INSTANCE.stopTask();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      RotationController.INSTANCE.stopTask();
      InputController.INSTANCE.releaseAllInputs();
   }

   public static final Unit handleText(String str) {
      NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), str);
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      return Unit.INSTANCE;
   }

   public static final void updateMelonMacroNow() {
      if (livingEntity != null) {
         LivingEntity livingEntity2 = livingEntity;
         lookupCache.put(livingEntity2, Unit.INSTANCE);
      }

      livingEntity = null;
      FireVeilController.INSTANCE.stopTask();
   }

   private boolean shouldMelonMacro() {
      return this.isMelonMacro() && !this.computeMelonMacro();
   }

   public static final boolean canLivingEntity(LivingEntity livingEntity2) {
      return !(livingEntity2 instanceof ArmorStand)
         && !(livingEntity2 instanceof LocalPlayer)
         && !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity2)
         && !livingEntity2.isInvisible()
         && livingEntity2.tickCount >= 10
         && lookupCache.getIfPresent(livingEntity2) == null
         && livingEntity2.distanceTo(MinecraftAccessor.getPlayer()) <= 64.0F;
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleVampiricMelonMacroSetting;
   }

   private boolean shouldMelonMacroNow() {
      if (this.computeMelonMacro()) {
         NebulaChatLogger.processTextPrimary("Please move away from the warping platform to use this macro. (Go to main island)");
         return false;
      } else {
         this.handleMacroState(VampiricMelonMacroFeature.MacroState.Farming);
         return true;
      }
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa81e0} ({@code Java_zip_nebula_client_IllIlIlIlIIllIlIIIllllIIlIllIIIIlllllllIIlIIIlIlllIIlIIllIllIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIlIlIlIIllIlIIIllllIIlIllIIIIlllllllIIlIIIlIlllIIlIIllIllIlIl}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   private boolean computeMelonMacro() {
      return MinecraftAccessor.getPlayer().position().distanceTo(new Vec3(166.0, 75.0, 84.0)) < 5.0;
   }


   public static final boolean canLivingEntityNow(LivingEntity livingEntity2) {
      return !canVampiricMelonMacroFeature(INSTANCE, livingEntity2, 0, 2, null);
   }

   private boolean isMelonMacro() {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT) {
         String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
         String[] strs = new String[]{"Stillgore Ch\u00e2teau", "Stillgore Chteau"};
         if (NebulaRuntime.isPayloadAlt(deferred_text, strs)) {
            return true;
         }
      }

      return false;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfa81e0} ({@code Java_zip_nebula_client_IllIlIlIlIIllIlIIIllllIIlIllIIIIlllllllIIlIIIlIlllIIlIIllIllIlIl__00024obliqa})
    * Original Class: {@code zip/nebula/client/IllIlIlIlIIllIlIIIllllIIlIllIIIIlllllllIIlIIIlIlllIIlIIllIllIlIl}
    * @jniSymbol {@code lIIIlIIIIIIIIllIIlIlllIlIlIlIlIlIIIllIlIlIllIIlIIIllIIIllIllIlII}
    */
   @Override
   public native void onSchedulerBreakStart();

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }





   public static final void updateMelonMacroSafe() {
      collectedStat.applyDistance(1.0);
      if (livingEntity != null) {
         LivingEntity livingEntity2 = livingEntity;
         lookupCache.put(livingEntity2, Unit.INSTANCE);
      }

      livingEntity = null;
      FireVeilController.INSTANCE.stopTask();
   }

   @Override
   public Role getRequiredRole() {
      return role;
   }






   @Override
   public List getFeatureSettings() {
      return ITEMS;
   }

   public RiftReturnAction getRiftTravelHelper() {
      return new RiftReturnAction(RiftWarpDestination.THE_PRINCE, "Stillgore Ch\u00e2teau mainland", ((kotlin.jvm.functions.Function0) () -> VampiricMelonMacroFeature.canVampiricMelonMacroFeature((VampiricMelonMacroFeature)(this))));
   }

   private double resolveLivingEntity(LivingEntity livingEntity2, boolean flag) {
      Vec3 vec = MinecraftAccessor.getPlayer().position();
      double horizDist = WorldUtils.horizontalDistance(livingEntity2.position(), vec);
      double value = Math.abs(livingEntity2.getY() - vec.y);
      double value2 = horizDist + value * value * 0.5;
      if (flag) {
         float amount = Math.abs(
            Rotation.COMPANION
               .getRotationSecondary()
               .resolveRotationSecondary(Rotation.Companion.invokeWithDefaultsSecondary(Rotation.COMPANION, livingEntity2.getEyePosition(), null, 2, null))
               .getYaw()
         );
         value2 += (double)amount / 6.0;
      }

      if (Objects.equals(livingEntity2.getLastHurtByMob(), MinecraftAccessor.getPlayer())) {
         value2 -= 15.0;
      }

      if (this.hasLivingEntity(livingEntity2)) {
         value2 += 40.0;
      }

      return value2;
   }

   public VampiricMelonMacroFeature() {
      super("Vampiric Melon Macro", RiftModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(VampiricMelonMacroFeature.class, "showHud", "getShowHud()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
      String[] strs = new String[]{"Thrall", "Fledgling"};
      ACTIVE_ITEMS = CollectionsKt.listOf(strs);
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfa81e0}
    * JNI Export: {@code Java_zip_nebula_client_IllIlIlIlIIllIlIIIllllIIlIllIIIIlllllllIIlIIIlIlllIIlIIllIllIlIl__00024obliqa}
    * Original Class: {@code zip/nebula/client/IllIlIlIlIIllIlIIIllllIIlIllIIIIlllllllIIlIIIlIlllIIlIIllIllIlIl}
    */
   private static native void $obliqa();

   private void updateMelonMacroDirect() {
      if (!this.isMelonMacro()) {
         this.returnOrStop("Not in Stillgore Ch\u00e2teau.");
      } else {
         if (!this.shouldMelonMacroNow()) {
            MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.ERROR);
         }
      }
   }

   public final boolean getShowHud() {
      return (Boolean)showHudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean canVampiricMelonMacroFeature(VampiricMelonMacroFeature vampiricMelonMacroFeature) {
      return vampiricMelonMacroFeature.shouldMelonMacro();
   }

   @Subscribe
   private void onLeave(ClientWorldEvent.Leave leave) {
      if (MacroLifecycleManager.INSTANCE.getActiveMacro() == this) {
         leave.cancel();
      }
   }

   public static final boolean hasLivingEntityNow(LivingEntity livingEntity2) {
      String str;
      label65: {
         ArmorStand armorStand = MobHeadTextureUtil.resolveArmorStandForEntity(livingEntity2);
         if (armorStand != null) {
            Component customName = armorStand.getCustomName();
            if (customName != null) {
               str = customName.getString();
               if (str != null) {
                  str = NebulaRuntime.parseTextSecondary(str);
                  break label65;
               }
            }
         }

         str = null;
      }

      String text = str;
      String text2 = NebulaRuntime.parseTextSecondary(livingEntity2.getName().getString());
      Iterable iterable = ACTIVE_ITEMS;
      boolean flag;
      if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
         flag = false;
      } else {
         for (Object item : iterable) {
            String text3 = (String)item;
            if (((text != null) && (text.contains(text3)))
               || text2.contains(text3)) {
               return true;
            }
         }

         flag = false;
      }

      return flag;
   }

   public static final boolean shouldMelonMacroSafe() {
      return INSTANCE.getShowHud();
   }

   private boolean shouldMelonMacroDirect() {
      List list = this.collectItems();
      Iterable iterable = list;
      Collection list2 = new ArrayList();

      for (Object item : iterable) {
         LivingEntity livingEntity2 = (LivingEntity)item;
         if (!Objects.equals(livingEntity2, livingEntity)) {
            list2.add(item);
         }
      }

      iterable = (List)list2;
      Iterator it = iterable.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item2 = it.next();
         if (!it.hasNext()) {
            obj = item2;
         } else {
            LivingEntity livingEntity3 = (LivingEntity)item2;
            double value = resolveVampiricMelonMacroFeature(INSTANCE, livingEntity3, false, 2, null);

            do {
               Object item3 = it.next();
               LivingEntity livingEntity4 = (LivingEntity)item3;
               double value2 = resolveVampiricMelonMacroFeature(INSTANCE, livingEntity4, false, 2, null);
               if (Double.compare(value, value2) > 0) {
                  item2 = item3;
                  value = value2;
               }
            } while (it.hasNext());

            obj = item2;
         }
      }

      LivingEntity livingEntity5 = (LivingEntity)obj;
      if (livingEntity5 != null
         && livingEntity != null
         && !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity)
         && (double)MinecraftAccessor.getPlayer().distanceTo(livingEntity) > 4.0
         && this.resolveLivingEntity(livingEntity5, false) + (double)20 < this.resolveLivingEntity(livingEntity, false)) {
         livingEntity = livingEntity5;
         FireVeilController.INSTANCE.stopTask();
      }

      if (MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity)) {
         if (livingEntity != null) {
            LivingEntity livingEntity6 = livingEntity;
            lookupCache.put(livingEntity6, Unit.INSTANCE);
         }

         if (livingEntity5 == null) {
            FireVeilController.INSTANCE.stopIfRunning();
            return false;
         }

         livingEntity = livingEntity5;
      }

      return !MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity);
   }

   public static boolean canVampiricMelonMacroFeature(VampiricMelonMacroFeature vampiricMelonMacroFeature, LivingEntity livingEntity2, int idx, int index, Object obj) {
      if ((index & 2) != 0) {
         idx = 10;
      }

      return vampiricMelonMacroFeature.canLivingEntity(livingEntity2, idx);
   }

   public static final Unit handleMelonMacro(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   public static double resolveVampiricMelonMacroFeature(VampiricMelonMacroFeature vampiricMelonMacroFeature, LivingEntity livingEntity2, boolean flag, int idx, Object obj) {
      if ((idx & 2) != 0) {
         flag = true;
      }

      return vampiricMelonMacroFeature.resolveLivingEntity(livingEntity2, flag);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!RiftDropSellerTask.INSTANCE.isRunning()) {
         if (SkyBlockMenuHelper.INSTANCE.isMenuReadySecondary() && macroState == VampiricMelonMacroFeature.MacroState.Farming) {
            if (MobHeadTextureUtil.matchesEntityPrimaryAlt(livingEntity)) {
               this.clearRuntimeState();
               RiftDropSellerTask.INSTANCE.handleResult(Unit.INSTANCE, livingEntityFilter);
            }
         } else {
            switch (macroState) {
               case Start:
                  this.updateMelonMacroDirect();
                  break;
               case Farming:
                  this.updateMelonMacroFast();
                  break;
               default:
                  throw new NoWhenBranchMatchedException();
            }
         }
      }
   }


   private void updateMelonMacroFast() {
      if (this.shouldMelonMacroDirect()) {
         FireVeilController.INSTANCE
            .updateFB(
               CombatTargetExtensions.asCombatTarget(livingEntity),
               new FireVeilController.CombatSettings(combatHelper, new RotationSettings(0.0, true, false, null, null, null, null, 125, null), new PathfindingEngine.Settings(
                     null,
                     null,
                     null,
                     0.0,
                     null,
                     null,
                     0.0,
                     false,
                     0L,
                     new WalkSettings(null, false, null, false, true, false, null, null, false, 0.0, null, 2031, null),
                     null,
                     null,
                     null,
                     null,
                     null,
                     null,
                     false,
                     130559,
                     null
                  ), ((Runnable) VampiricMelonMacroFeature::updateMelonMacroSafe), ((Runnable) VampiricMelonMacroFeature::updateMelonMacro), ((Runnable) VampiricMelonMacroFeature::updateMelonMacroNow))
            );
      }
   }

   private boolean canLivingEntity(LivingEntity livingEntity2, int idx) {
      BlockPos pos = livingEntity2.blockPosition();
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
         return false;
      } else {
         ClientLevel level2 = level;
         Direction[] directions = new Direction[]{Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST};

         for (Direction direction : CollectionsKt.listOf(directions)) {
            int index = 1;
            for (; index <= idx; index++) {
                  BlockPos pos2 = pos.relative(direction, index);
                  boolean flag = false;

                  for (int i = 0; -6 < i; i--) {
                     if (!level2.getBlockState(pos2.offset(0, i, 0)).isAir()) {
                        flag = true;
                        break;
                     }
                  }

                  if (!flag) {
                     return true;
                  }

                              }
         }

         return false;
      }
   }

   private void handleMacroState(VampiricMelonMacroFeature.MacroState macroState2) {
      NebulaChatLogger.logText(this.getMacroName(), macroState + " -> " + macroState2);
      macroState = macroState2;
   }

   public static final class LivingEntityFilter implements Function1 {
      public static final VampiricMelonMacroFeature.LivingEntityFilter INSTANCE = new VampiricMelonMacroFeature.LivingEntityFilter();

      public final Boolean canEntityFilter(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canEntityFilter(obj);
      }
   }

   


   public static enum MacroState {
      Start,
      Farming;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }


   public final static class VampiricMelonHudSingletons {
      public static final VampiricMelonMacroFeature.VampiricMelonHudSingletons INSTANCE = new VampiricMelonMacroFeature.VampiricMelonHudSingletons();
      public static Function2 composableContent = ComposableLambdaKt.composableLambdaInstance(1273137265, false, ((kotlin.jvm.functions.Function2) (composer, number) -> VampiricMelonMacroFeature.VampiricMelonHudSingletons.renderMelonHud((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit renderMelonHud(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            VampiricMelonHudOverlay.renderVampiricMelon(composer, 0);
         } else {
            composer.skipToGroupEnd();
         }

         return Unit.INSTANCE;
      }

      public final Function2 getComposableContent() {
         return composableContent;
      }
   }
}
