package zip.nebula.client.feature.carnival;

import com.mojang.blaze3d.platform.InputConstants.Key;
import dev.obliqa.ObliqaBootstrapGuard;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.MatchResult;
import kotlin.text.Regex;
import kotlin.text.StringsKt;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ClickEvent.Custom;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.EntityHitResult;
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
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.EntityTrackEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.feature.misc.general.ShinyOrbBuyer;
import zip.nebula.client.feature.routes.engine.RunRouteAction;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.CarnivalModule;
import zip.nebula.client.network.telemetry.MacroStatsTracker;
import zip.nebula.client.skyblock.area.AreaRequirement;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.inventory.HotbarSwapManager;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.math.CooldownTimer;
import zip.nebula.client.util.pathfinding.engine.PathfindingEngine;
import zip.nebula.client.util.pathfinding.engine.SpatialTarget;
import zip.nebula.client.util.pathfinding.engine.SpatialTargetFactory;
import zip.nebula.client.util.player.InputController;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.player.PlayerInteractionUtil;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.EntityAim;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.rotation.human.RotationHandle;
import zip.nebula.client.util.text.NebulaChatLogger;
public final class CarnivalMacroFeature extends SkyblockMacroBase implements FeatureBase {
   public static final CarnivalMacroFeature INSTANCE = new CarnivalMacroFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory mainCategory = ConfigManager.getOrCreateCategoryWithDefaults(INSTANCE.getParentModule().getConfigManager(), INSTANCE.getMacroName(), null, 2, null);
   public static final KeybindSetting toggleCarnivalMacroSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE, InputController.INSTANCE.getKeyFromCode(-1), "Toggle Carnival Macro", null, ((kotlin.jvm.functions.Function1) boolVal -> CarnivalMacroFeature.onToggleKeyPressed(((java.lang.Boolean) boolVal).booleanValue())), null, null, 52, null
   );
   public static final List MINIGAMES;
   public static final DropdownSetting minigameDelegate;
   public static final SliderSetting rotationSpeedDelegate;
   public static final ToggleSetting preFireDelegate;
   public static final ToggleSetting preAimDelegate;
   public static final MacroStatsTracker.NamedEntry GAMES_STAT_COUNTER;
   public static final MacroStatsTracker.NamedEntry POINTS_STAT_COUNTER;
   public static int lastRoundScore;
   public static final AreaRequirement OVERLAY_HUD;
   public static final Regex SCORE_REGEX;
   public static CarnivalMinigame activeMinigame;
   public static CarnivalMacroFeature.MacroPhase currentPhase;
   public static Player targetNpcPlayer;
   public static RotationHandle activeRotation;
   public static boolean hasClickedNpc;
   public static ClickEvent pendingOptionClick;
   public static boolean awaitingScoreLine;
   public static final CooldownTimer NPC_TALK_COOLDOWN;
   public static final CooldownTimer WALK_RETRY_COOLDOWN;
   public static final CooldownTimer OPTION_CLICK_COOLDOWN;
   public static final CooldownTimer GAME_START_TIMEOUT;

   private int getMinigame() {
      return ((Number)minigameDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[0])).intValue();
   }

   @Subscribe
   private void onChanged(BlockUpdateEvent.Changed changed) {
      if (this.isStartingOrPlaying()) {
         activeMinigame.onBlockUpdate(changed);
      }
   }

   @Subscribe
   private void onPre(PacketProcessEvent.Pre pre) {
      if (this.isStartingOrPlaying()) {
         activeMinigame.onPacketReceive(pre);
      }
   }

   @Override
   public void onFullPause() {
      this.resetTransientState();
   }

   @Override
   public void resetTransientState() {
      activeMinigame.onGameStop();
      PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      if (activeRotation != null) {
         activeRotation.processTarget();
      }

      activeRotation = null;
      targetNpcPlayer = null;
      hasClickedNpc = false;
      pendingOptionClick = null;
      awaitingScoreLine = false;
      currentPhase = CarnivalMacroFeature.MacroPhase.WALKING;
   }

   @Override
   public MacroTravelTask createReturnRoute() {
      return new CarnivalMacroFeature.CarnivalTravelTask(((CarnivalMinigame)MINIGAMES.get(this.getMinigame())).getStartPosition());
   }

   @Override
   public AreaRequirement getOverlayHud() {
      return OVERLAY_HUD;
   }


   public static final boolean isNotZombieShootout() {
      return !Objects.equals(MINIGAMES.get(INSTANCE.getMinigame()), ZombieShootoutGame.INSTANCE);
   }


   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfc4550} ({@code Java_zip_nebula_client_lIllIlllIIIllIIlIlIlIIllIlIllIlIlIlIIlIlllIlIIllIlIllIlIIIIIlIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIllIlllIIIllIIlIlIlIIllIlIllIlIlIlIIlIlllIlIIllIlIllIlIIIIIlIlI}
    * @jniSymbol {@code lIlIIllllllIIIlIlllIllIllIIIIlIlllllIIIlIllllIlIlIIIlIlIlIllllII}
    */
   @Override
   public native void onDisable();



   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (currentPhase == CarnivalMacroFeature.MacroPhase.PLAYING) {
         activeMinigame.onRenderWorld(render3DEvent);
      }
   }

   private boolean isStartingOrPlaying() {
      return currentPhase == CarnivalMacroFeature.MacroPhase.STARTING || currentPhase == CarnivalMacroFeature.MacroPhase.PLAYING;
   }

   public final Number getRotationSpeed() {
      return (Number)rotationSpeedDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private boolean hasMinigameToolInHotbar() {
      Iterable intRange = new IntRange(0, 8);
      boolean flag;
      if (intRange instanceof Collection && ((Collection)intRange).isEmpty()) {
         flag = true;
      } else {
         Iterator it = intRange.iterator();

         flag = true;
         while (it.hasNext()) {

            int idx = ((IntIterator)it).nextInt();
            if (MinecraftAccessor.getPlayer().getInventory().getItem(idx).isEmpty()) {
               flag = false;
               break;
            }
         }
      }

      return flag;
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.isStartingOrPlaying()) {
         activeMinigame.onChatMessage(receive);
      }

      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
      if (currentPhase == CarnivalMacroFeature.MacroPhase.TALKING && str.startsWith("Select an option:")
         )
       {
         Iterable siblings = receive.getMessage().getSiblings();
         Iterator it = siblings.iterator();

         Object obj;
         obj = null;
         while (it.hasNext()) {
               Object item = it.next();
               Component component = (Component)item;
               if (!component.getString().contains(activeMinigame.getEndChatTrigger())) {
                  continue;
               }

               obj = (Component)item;
               break;
            }

         label46: {
            if (obj != null) {
               Style style = ((Component)obj).getStyle();
               if (style != null) {
                  obj = style.getClickEvent();
                  break label46;
               }
            }

            obj = null;
         }

         pendingOptionClick = (ClickEvent)obj;
         OPTION_CLICK_COOLDOWN.reset();
      } else {
         if (awaitingScoreLine) {
            awaitingScoreLine = false;
            Integer parsedInt = StringsKt.toIntOrNull(str.replace(",", ""));
            if (parsedInt != null) {
               int idx = parsedInt.intValue();
               lastRoundScore = idx;
            }
         }

         if (Objects.equals(str, "Your Score")) {
            awaitingScoreLine = true;
         }

         MatchResult match = KotlinStringUtils.regexFind(SCORE_REGEX, str);
         if (match != null) {
            MatchResult match2 = match;
            GAMES_STAT_COUNTER.applyDistance(1.0);
            POINTS_STAT_COUNTER.applyDistance(Double.parseDouble((String)match2.getGroupValues().get(1)));
            NebulaChatLogger.logText(
               INSTANCE.getMacroName(), activeMinigame.getGameName() + " over: score " + lastRoundScore + ", " + match2.getGroupValues().get(1) + " tokens"
            );
         }
      }
   }

   @Override
   public KeybindSetting getToggleKeybind() {
      return toggleCarnivalMacroSetting;
   }

   /**
    * Obliqa-compiled native method (bound by {@link #$obliqa()} via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * Bootstrap RVA: {@code 0xfc4550} ({@code Java_zip_nebula_client_lIllIlllIIIllIIlIlIlIIllIlIllIlIlIlIIlIlllIlIIllIlIllIlIIIIIlIlI__00024obliqa})
    * Original Class: {@code zip/nebula/client/lIllIlllIIIllIIlIlIlIIllIlIllIlIlIlIIlIlllIlIIllIlIllIlIIIIIlIlI}
    * @jniSymbol {@code lIIllIIlllIlIlIIlIllIIIllIlIllllllIllIIIlIllIIlIlIIlIIlIlllIlIlI}
    */
   @Override
   public native boolean onEnable();

   public final boolean getPreFire() {
      return (Boolean)preFireDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }


   private void interactWithGameNpc() {
      Object player;
      if (targetNpcPlayer != null) {
         Player player2 = targetNpcPlayer;
         player = player2.isAlive() ? player2 : null;
      } else {
         player = null;
      }

      Player player3 = ((Player) player);
      if (player3 != null && !CooldownTimer.hasElapsedWithDefaults(WALK_RETRY_COOLDOWN, false, 1, null)) {
         ClickEvent clickEvent = pendingOptionClick;
         if (clickEvent != null) {
            if (CooldownTimer.hasElapsedWithDefaults(OPTION_CLICK_COOLDOWN, false, 1, null)) {
               this.executeOptionClickEvent(clickEvent);
               pendingOptionClick = null;
               GAME_START_TIMEOUT.reset();
               currentPhase = CarnivalMacroFeature.MacroPhase.STARTING;
            }
         } else if (!hasClickedNpc) {
            activeRotation = RotationController.invokeWithDefaults(
               RotationController.INSTANCE,
               new EntityAim(player3, MinecraftAccessor.getPlayer().entityInteractionRange()),
               new AimSettings(this.getRotationSpeed().doubleValue()),
               false,
               4,
               null
            );
            if (activeRotation.isStatePrimary()) {
               Optional optional = player3.getBoundingBox().clip(MinecraftAccessor.getPlayer().getEyePosition(), player3.getBoundingBox().getCenter());
               if (optional.isPresent()) {
                  player = optional.get();
               } else {
                  player = ((player3.getBoundingBox().getCenter()));
               }

               Object vec = (player);
               PlayerInteractionUtil.interactEntityDefault(new EntityHitResult(player3, ((Vec3) vec)), null, 2, null);
               activeRotation.processTarget();
               activeRotation = null;
               hasClickedNpc = true;
            }
         }
      } else {
         NebulaChatLogger.logText(this.getMacroName(), "The " + activeMinigame.getNpcName() + " didn't answer, trying again");
         if (activeRotation != null) {
            activeRotation.processTarget();
         }

         activeRotation = null;
         currentPhase = CarnivalMacroFeature.MacroPhase.WALKING;
      }
   }

   @Override
   public void onSchedulerBreakStart() {
      this.resetTransientState();
   }

   public static final Unit onToggleKeyPressed(boolean flag) {
      if (flag) {
         MacroLifecycleManager.invokeWithDefaults(MacroLifecycleManager.INSTANCE, INSTANCE, null, 2, null);
      }

      return Unit.INSTANCE;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return mainCategory;
   }











   public final boolean getPreAim() {
      return (Boolean)preAimDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private void executeOptionClickEvent(ClickEvent clickEvent) {
      switch ((Object) (clickEvent)) {
         case ClickEvent.RunCommand _ -> {
      NebulaChatLogger.processTextAlt(((RunCommand)clickEvent).command(), true);
         }
         case ClickEvent.Custom _ -> {
      MinecraftAccessor.getPlayer().connection.send(new ServerboundCustomClickActionPacket(((Custom)clickEvent).id(), ((Custom)clickEvent).payload()));
         }
         case null, default -> {}
      }
   }

   public CarnivalMacroFeature() {
      super("Carnival Macro", CarnivalModule.INSTANCE, null, 0L, 12, null);
   }

   static {
      ObliqaBootstrapGuard.ensureBootstrapped();
      $obliqa();
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(CarnivalMacroFeature.class, "minigame", "getMinigame()I", 0),
         new PropertyReference1Impl(CarnivalMacroFeature.class, "rotationSpeed", "getRotationSpeed()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(CarnivalMacroFeature.class, "preFire", "getPreFire()Z", 0),
         new PropertyReference1Impl(CarnivalMacroFeature.class, "preAim", "getPreAim()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      CarnivalMinigame[] carnivalMinigames = new CarnivalMinigame[]{ZombieShootoutGame.INSTANCE, CatchAFishGame.INSTANCE, FruitDiggingGame.INSTANCE};
      MINIGAMES = CollectionsKt.listOf(carnivalMinigames);
      FeatureBase featureBase = INSTANCE;
      Iterable iterable = MINIGAMES;
      Object obj = null;
      String str = "Minigame";
      byte byteVal = 0;
      FeatureBase featureBase2 = featureBase;
      Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

      for (Object item : iterable) {
         CarnivalMinigame carnivalMinigame = (CarnivalMinigame)item;
         list.add(carnivalMinigame.getGameName());
      }

      List list2 = (List)list;
      Collection collection = list2;
      minigameDelegate = FeatureBase.selectorSettingWithDefaults(featureBase2, byteVal, str, (String)obj, (String[])collection.toArray(new String[0]), null, null, 52, null);
      rotationSpeedDelegate = FeatureBase.numberSettingWithDefaults(INSTANCE, 0.5, "Rotation Speed", null, 0.0, 2.0, 1, null, null, null, 452, null);
      preFireDelegate = FeatureBase.booleanSettingWithDefaults(
         INSTANCE,
         false,
         "Pre Fire",
         "Moves on to the next zombie right after a shot instead of waiting for it to die. A zombie that survives its shot is shot again.",
         ((kotlin.jvm.functions.Function0) CarnivalMacroFeature::isNotZombieShootout),
         null,
         16,
         null
      );
      preAimDelegate = FeatureBase.booleanSettingWithDefaults(
         INSTANCE,
         true,
         "Pre Aim",
         "Turns to the next fish while the hooked one is still being reeled in, so the next cast goes out the moment it is caught.",
         ((kotlin.jvm.functions.Function0) CarnivalMacroFeature::isNotCatchAFish),
         null,
         16,
         null
      );
      GAMES_STAT_COUNTER = INSTANCE.getSessionStats().getText("Games");
      POINTS_STAT_COUNTER = INSTANCE.getSessionStats().getText("Carnival Tokens");
      OVERLAY_HUD = new AreaRequirement("the Carnival", ((kotlin.jvm.functions.Function0) CarnivalMacroFeature::isInCarnivalZone));
      SCORE_REGEX = new Regex("^You earned (\\d+) Carnival Tokens!$");
      activeMinigame = ZombieShootoutGame.INSTANCE;
      currentPhase = CarnivalMacroFeature.MacroPhase.WALKING;
      NPC_TALK_COOLDOWN = new CooldownTimer(
         DurationKt.toDuration(1, DurationUnit.SECONDS),
         DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(1, DurationUnit.SECONDS),
         null
      );
      WALK_RETRY_COOLDOWN = new CooldownTimer(DurationKt.toDuration(6, DurationUnit.SECONDS));
      OPTION_CLICK_COOLDOWN = new CooldownTimer(
         DurationKt.toDuration(400, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(0, DurationUnit.MILLISECONDS),
         DurationKt.toDuration(600, DurationUnit.MILLISECONDS),
         null
      );
      GAME_START_TIMEOUT = new CooldownTimer(DurationKt.toDuration(10, DurationUnit.SECONDS));
   }

   /**
    * Obliqa native class bootstrapper (registers native methods via JNI {@code RegisterNatives}).
    * DLL: {@code candidate.native.dll}
    * RVA: {@code 0xfc4550}
    * JNI Export: {@code Java_zip_nebula_client_lIllIlllIIIllIIlIlIlIIllIlIllIlIlIlIIlIlllIlIIllIlIllIlIIIIIlIlI__00024obliqa}
    * Original Class: {@code zip/nebula/client/lIllIlllIIIllIIlIlIlIIllIlIllIlIlIlIIlIlllIlIIllIlIllIlIIIIIlIlI}
    */
   private static native void $obliqa();

   private void resetToWalkingPhase() {
      activeMinigame.onGameStop();
      NPC_TALK_COOLDOWN.reset();
      currentPhase = CarnivalMacroFeature.MacroPhase.WALKING;
   }

   private void tickTalkingPhase() {
      if (CooldownTimer.hasElapsedWithDefaults(NPC_TALK_COOLDOWN, false, 1, null)) {
         if (this.getCarnivalTicketCount() < 5) {
            this.stopWithError("Out of Carnival Tickets.");
         } else if (this.hasMinigameToolInHotbar()) {
            this.stopWithError("Free a hotbar slot for the " + activeMinigame.getGameName() + " item.");
         } else {
            Player player = this.findGameNpcEntity();
            if (player != null && MinecraftAccessor.getPlayer().isWithinEntityInteractionRange(player, -0.5)) {
               PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
               targetNpcPlayer = player;
               hasClickedNpc = false;
               pendingOptionClick = null;
               WALK_RETRY_COOLDOWN.reset();
               currentPhase = CarnivalMacroFeature.MacroPhase.TALKING;
            } else if (!PathfindingEngine.INSTANCE.hasPathfindingEngine()) {
               PathfindingEngine.handlePathfindingEngineAlt(
                  PathfindingEngine.INSTANCE,
                  SpatialTargetFactory.fromVec3(activeMinigame.getStartPosition()),
                  null,
                  new PathfindingEngine.Settings(((kotlin.jvm.functions.Function1) str -> CarnivalMacroFeature.onWalkToNpcFailed((java.lang.String) str)), 2.0),
                  null,
                  10,
                  null
               );
            }
         }
      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.resetTransientState();
   }

   public static final boolean isInCarnivalZone() {
      return Objects.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Carnival");
   }

   private void enterPlayingPhase(int idx) {
      if (currentPhase != CarnivalMacroFeature.MacroPhase.PLAYING) {
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
         currentPhase = CarnivalMacroFeature.MacroPhase.PLAYING;
      }

      if (MinecraftAccessor.getPlayer().getInventory().getSelectedSlot() != idx) {
         HotbarSwapManager.invokeWithDefaults(HotbarSwapManager.INSTANCE, idx, false, null, 6, null);
      } else {
         activeMinigame.onGameStart();
      }
   }

   private Player findGameNpcEntity() {
      Sequence sequence = MobHeadTextureUtil.getSequence();
      sequence = SequencesKt.filter(SequencesKt.filter(sequence, CarnivalMacroFeature.NpcEntityPredicate.INSTANCE), ((kotlin.jvm.functions.Function1) armorStand -> CarnivalMacroFeature.matchesNpcNametag((ArmorStand) armorStand)));
      Iterator it = sequence.iterator();
      Object obj;
      if (!it.hasNext()) {
         obj = null;
      } else {
         Object item = it.next();
         if (!it.hasNext()) {
            obj = item;
         } else {
            ArmorStand armorStand2 = (ArmorStand)item;
            double distance = armorStand2.position().distanceTo(activeMinigame.getStartPosition());

            do {
               Object item2 = it.next();
               ArmorStand armorStand3 = (ArmorStand)item2;
               double distance2 = armorStand3.position().distanceTo(activeMinigame.getStartPosition());
               if (Double.compare(distance, distance2) > 0) {
                  item = item2;
                  distance = distance2;
               }
            } while (it.hasNext());

            obj = item;
         }
      }

      obj = (ArmorStand)obj;
      if ((ArmorStand)obj == null) {
         return null;
      } else {
         ArmorStand armorStand4 = (ArmorStand)obj;
         Sequence sequence2 = MobHeadTextureUtil.getSequence();
         sequence2 = SequencesKt.filter(sequence2, CarnivalMacroFeature.MinigameEntityPredicate.INSTANCE);
         Iterator it2 = sequence2.iterator();

         obj = null;
         while (it2.hasNext()) {

            Object item3 = it2.next();
            Player player = (Player)item3;
            if (player != MinecraftAccessor.getPlayer() && player.position().distanceTo(armorStand4.position()) < 0.5) {
               obj = item3;
               break;
            }
         }

         return (Player)obj;
      }
   }

   private void stopWithError(String str) {
      NebulaChatLogger.processTextSecondary(this.getMacroName(), str);
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(this, MacroLifecycleManager.Mode.AUTOMATION);
   }

   @Subscribe
   private void onSend(PacketEvent.Send send) {
      if (this.isStartingOrPlaying()) {
         activeMinigame.onClientTick(send);
      }
   }

   @Subscribe
   private void onEntityTrackEvent(EntityTrackEvent entityTrackEvent) {
      if (this.isStartingOrPlaying()) {
         activeMinigame.onContainerClick(entityTrackEvent);
      }
   }

   private int getCarnivalTicketCount() {
      return SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "CARNIVAL_TICKET", false, 2, null);
   }

   public static final Unit onWalkToNpcFailed(String str) {
      NebulaChatLogger.processTextSecondary(INSTANCE.getMacroName(), "Can't find a way to the " + activeMinigame.getNpcName() + ".");
      MacroLifecycleManager.INSTANCE.scheduleMacroTransition(INSTANCE, MacroLifecycleManager.Mode.ERROR);
      return Unit.INSTANCE;
   }

   public static final boolean matchesNpcNametag(ArmorStand armorStand) {
      Component customName = armorStand.getCustomName();
      if (customName != null) {
         String text = customName.getString();
         if (text != null) {
            return Objects.equals(NebulaRuntime.parseTextSecondary(text), activeMinigame.getNpcName());
         }
      }

      return Objects.equals(null, activeMinigame.getNpcName());
   }


   public static final boolean isNotCatchAFish() {
      return !Objects.equals(MINIGAMES.get(INSTANCE.getMinigame()), CatchAFishGame.INSTANCE);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      String[] strs = new String[]{activeMinigame.getStartChatTrigger()};
      Integer intVal = SkyBlockMenuHelper.INSTANCE.resolveCount(strs);
      if (intVal != null) {
         this.enterPlayingPhase(intVal);
      } else if (currentPhase == CarnivalMacroFeature.MacroPhase.PLAYING) {
         this.resetToWalkingPhase();
      } else {
         switch (currentPhase) {
            case WALKING:
               this.tickTalkingPhase();
               break;
            case TALKING:
               this.interactWithGameNpc();
               break;
            case STARTING:
               if (CooldownTimer.hasElapsedWithDefaults(GAME_START_TIMEOUT, false, 1, null)) {
                  NebulaChatLogger.logText(this.getMacroName(), "The game didn't start, talking to the " + activeMinigame.getNpcName() + " again");
                  currentPhase = CarnivalMacroFeature.MacroPhase.WALKING;
               }
            case PLAYING:
               break;
            default:
               throw new NoWhenBranchMatchedException();
         }
      }
   }

   public static enum MacroPhase {
      WALKING,
      TALKING,
      STARTING,
      PLAYING;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   

   public static final class NpcEntityPredicate implements Function1 {
      public static final CarnivalMacroFeature.NpcEntityPredicate INSTANCE = new CarnivalMacroFeature.NpcEntityPredicate();

      public final Boolean isArmorStand(Object obj) {
         return obj instanceof ArmorStand;
      }

      @Override
      public Object invoke(Object obj) {
         return this.isArmorStand(obj);
      }
   }

   public static final class CarnivalTravelTask implements MacroTravelTask {
      public final Vec3 destinationPos;
      public final RunRouteAction routeTask;
      public boolean cancelled;

      public CarnivalTravelTask(Vec3 destinationPos2) {
         this.destinationPos = destinationPos2;
         this.routeTask = new RunRouteAction(new WarpRoute("Carnival", "carnival", SkyBlockProfileTracker.Stage.HUB, CollectionsKt.emptyList()));
      }

      @Override
      public void start(Function0 action, Function1 callback) {
         this.routeTask.start(((kotlin.jvm.functions.Function0) () -> CarnivalMacroFeature.CarnivalTravelTask.onRouteSucceeded(this, action, callback)), callback);
      }

      @Override
      public void cancel() {
         this.cancelled = true;
         this.routeTask.cancel();
         PathfindingEngine.INSTANCE.updatePathfindingEngineNow();
      }

      public static final void onDestinationReached(CarnivalMacroFeature.CarnivalTravelTask carnivalTravelTask, Function0 action) {
         if (!carnivalTravelTask.cancelled) {
            action.invoke();
         }
      }

      public static final Unit onRouteFailed(CarnivalMacroFeature.CarnivalTravelTask carnivalTravelTask, Function1 callback, String str) {
         if (!carnivalTravelTask.cancelled) {
            callback.invoke("No way into the Carnival");
         }

         return Unit.INSTANCE;
      }

      public static final Unit onRouteSucceeded(CarnivalMacroFeature.CarnivalTravelTask carnivalTravelTask, Function0 action, Function1 callback) {
         if (carnivalTravelTask.cancelled) {
            return Unit.INSTANCE;
         } else {
            SpatialTarget spatialTarget = SpatialTargetFactory.fromVec3(carnivalTravelTask.destinationPos);
            Runnable task = () -> CarnivalMacroFeature.CarnivalTravelTask.onDestinationReached(carnivalTravelTask, action);
            PathfindingEngine.handlePathfindingEngineAlt(
               PathfindingEngine.INSTANCE,
               spatialTarget,
               null,
               new PathfindingEngine.Settings(task, ((kotlin.jvm.functions.Function1) str -> CarnivalMacroFeature.CarnivalTravelTask.onRouteFailed(carnivalTravelTask, callback, (java.lang.String) str)), 2.0),
               null,
               10,
               null
            );
            return Unit.INSTANCE;
         }
      }
   }

   public static final class MinigameEntityPredicate implements Function1 {
      public static final CarnivalMacroFeature.MinigameEntityPredicate INSTANCE = new CarnivalMacroFeature.MinigameEntityPredicate();

      public final Boolean isPlayerEntity(Object obj) {
         return obj instanceof Player;
      }

      @Override
      public Object invoke(Object obj) {
         return this.isPlayerEntity(obj);
      }
   }
}
