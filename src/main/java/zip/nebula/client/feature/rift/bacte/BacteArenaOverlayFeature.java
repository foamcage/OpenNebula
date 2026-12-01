package zip.nebula.client.feature.rift.bacte;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.world.entity.monster.cubemob.Slime;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.text.NebulaChatLogger;

import zip.nebula.client.feature.rift.navigation.RiftZone;
public final class BacteArenaOverlayFeature implements FeatureBase {
   public static final BacteArenaOverlayFeature INSTANCE = new BacteArenaOverlayFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory bacteMacroCategory = ConfigManager.getOrCreateCategoryWithDefaults(RiftModule.INSTANCE.getConfigManager(), "Bacte Macro", null, 2, null);
   public static final Role role = Role.NoPermDev;
   public static final ToggleSetting showOverlaySetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      true,
      "Show Arena Overlay",
      "In the Colosseum, draws the kill-zone edge, the spike squares and the safe slice, and marks Bacte, its tentacles with their hits, the Globowls, the Blobbercysts and the Slimecopter's line.",
      null,
      null,
      24,
      null
   );
   public static final Vec3 TARGET_POSITION = new Vec3(-134.5, 68.0, -51.5);
   public static final Color CRIMSON_COLOR = new Color(240, 70, 70, 110);
   public static final Color VIOLET_COLOR = new Color(200, 90, 255);
   public static final Color AMBER_COLOR = new Color(255, 150, 50);
   public static final Color MINT_COLOR = new Color(80, 230, 120);
   public static final Color ACTIVE_AMBER_COLOR = new Color(255, 230, 80);
   public static final Color ACTIVE_CRIMSON_COLOR = new Color(240, 60, 60);
   public static final Color LIGHT_COLOR = new Color(255, 255, 255);
   public static final Color CURRENT_CRIMSON_COLOR = new Color(255, 70, 70);
   public static final Color ACTIVE_MINT_COLOR = new Color(80, 230, 120);
   public static final List ITEMS;
   public static final AABB REGION_BOUNDS = new AABB(
      TARGET_POSITION.x - 40.0, 56.0, TARGET_POSITION.z - 40.0, TARGET_POSITION.x + 40.0, 108.0, TARGET_POSITION.z + 40.0
   );
   public static long lastTimestamp;
   public static boolean active;

   public final boolean isShowOverlay() {
      return RiftModule.INSTANCE.getRiftZone() == RiftZone.Colosseum;
   }

   @Subscribe
   private void onPre(PacketProcessEvent.Pre pre) {
      Packet packet = pre.getPacket();
      if (packet instanceof ClientboundHurtAnimationPacket) {
         ClientboundHurtAnimationPacket clientboundHurtAnimationPacket = (packet instanceof ClientboundHurtAnimationPacket ? (ClientboundHurtAnimationPacket)packet : null);
         if (this.isShowOverlay()) {
            BacteFightTracker.INSTANCE.recordEntityHit(clientboundHurtAnimationPacket.id(), lastTimestamp);
         }
      }
   }

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (this.isShowOverlay()) {
         String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
         BacteFightTracker.INSTANCE.handleChatMessage(str, lastTimestamp);
         BacteSlimecopterTracker.INSTANCE.applyLabel(str, lastTimestamp);
         BacteBlasterTracker.INSTANCE.setTextNow(str);
      }
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getShowOverlay() && this.isShowOverlay()) {
         float tickDelta = render3DEvent.getTickDelta();
         WorldRender3D.handleWorldRenderAlt(
            WorldRender3D.INSTANCE, render3DEvent, new Vec3(TARGET_POSITION.x, 68.0, TARGET_POSITION.z), 23.3, 0.1, CRIMSON_COLOR, false, 96, 16, null
         );
         Object safeSliceSector = BacteTelegraphTracker.INSTANCE.getSafeSliceSector();
         if (safeSliceSector != null) {
            BacteTelegraphTracker.SafeSliceSector safeSliceSector2 = ((BacteTelegraphTracker.SafeSliceSector) safeSliceSector);
            AABB bounds = new AABB(safeSliceSector2.getThreshold(), 68.0, safeSliceSector2.getActiveThreshold(), safeSliceSector2.getCurrentThreshold(), 68.05, safeSliceSector2.getPrimaryThreshold()).intersect(REGION_BOUNDS);
            WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds, ColorUtil.withAlpha(ACTIVE_MINT_COLOR, 40), false, 4, null);
            WorldRender3D.handleWorldRenderAlt(WorldRender3D.INSTANCE, render3DEvent, bounds, ACTIVE_MINT_COLOR, 2.0, false, 8, null);
         }

         for (BacteTelegraphTracker.SpikeSquareGrid spikeSquareGrid : ((Iterable<BacteTelegraphTracker.SpikeSquareGrid>)(BacteTelegraphTracker.INSTANCE.getItems()))) {
            long val = lastTimestamp - spikeSquareGrid.getLastTimestamp();
            int idx = val < 16L ? 0 : (val < 31L ? 1 : (val < 41L ? 2 : 3));
            AABB bounds2 = new AABB(
               (double)spikeSquareGrid.getCounter(), 68.0, (double)spikeSquareGrid.getActiveCounter(), (double)spikeSquareGrid.getCurrentCounter() + 1.0, 68.05, (double)spikeSquareGrid.getPrimaryCounter() + 1.0
            );
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE, render3DEvent, bounds2, ColorUtil.withAlpha((Color)ITEMS.get(idx), 90), false, 4, null
            );
         }

         Slime bossEntity = BacteFightTracker.INSTANCE.getBossEntity();
         if (bossEntity != null) {
            Slime slime = bossEntity;
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               MobHeadTextureUtil.resolveBoundsForEntity(slime, tickDelta),
               ColorUtil.withAlpha(VIOLET_COLOR, 40),
               VIOLET_COLOR,
               2.0,
               false,
               false,
               48,
               null
            );
         }

         for (BacteFightTracker.Tentacle tentacle : ((Iterable<BacteFightTracker.Tentacle>)(BacteFightTracker.INSTANCE.getTentacles()))) {
            Iterable segments = tentacle.getSegments();

            for (Object item : segments) {
               Slime slime2 = (Slime)item;
               WorldRender3D.handleWorldRenderAlt(WorldRender3D.INSTANCE, render3DEvent, MobHeadTextureUtil.resolveBoundsForEntity(slime2, tickDelta), AMBER_COLOR, 1.5, false, 8, null);
            }

            BacteFightTracker.BossPhase bossPhase = BacteFightTracker.INSTANCE.getBossPhase();
            Integer intVal = bossPhase != null ? bossPhase.getTentacleCount() : null;
            String str = intVal == null ? tentacle.getHitCount() + " hits" : tentacle.getHitCount() + "/" + intVal;
            Slime baseSegment = tentacle.getBaseSegment();
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               MobHeadTextureUtil.resolveVecForEntity(baseSegment, tickDelta).add(0.0, (double)baseSegment.getBbHeight() + 0.5, 0.0),
               Component.literal(str),
               AMBER_COLOR,
               false,
               0.0,
               false,
               0.0F,
               null,
               240,
               null
            );
         }

         for (BacteFightTracker.MinionSlime minionSlime : ((Iterable<BacteFightTracker.MinionSlime>)(BacteFightTracker.INSTANCE.getMinionSlimes()))) {
            Color color = minionSlime.isLaunched() ? ACTIVE_AMBER_COLOR : MINT_COLOR;
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               MobHeadTextureUtil.resolveBoundsForEntity(minionSlime.getEntity(), tickDelta),
               ColorUtil.withAlpha(color, 40),
               color,
               1.5,
               false,
               false,
               48,
               null
            );
         }

         Iterable blobbercysts = BacteFightTracker.INSTANCE.getBlobbercysts();

         for (Object item2 : blobbercysts) {
            RemotePlayer remotePlayer = (RemotePlayer)item2;
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               MobHeadTextureUtil.resolveBoundsForEntity(remotePlayer, tickDelta),
               ColorUtil.withAlpha(ACTIVE_CRIMSON_COLOR, 40),
               ACTIVE_CRIMSON_COLOR,
               2.0,
               false,
               false,
               48,
               null
            );
         }

         List slimecopterEntities = BacteFightTracker.INSTANCE.getSlimecopterEntities();
         if (!slimecopterEntities.isEmpty()) {
            Slime slime3 = (Slime)CollectionsKt.first(slimecopterEntities);
            Slime slime4 = (Slime)CollectionsKt.last(slimecopterEntities);
            Vec3 vec = new Vec3(0.0, (double)slime3.getBbHeight(), 0.0);
            WorldRender3D.INSTANCE
               .handleRenderDEventExtra(
                  render3DEvent, MobHeadTextureUtil.resolveVecForEntity(slime3, tickDelta).add(vec), MobHeadTextureUtil.resolveVecForEntity(slime4, tickDelta).add(vec), LIGHT_COLOR, 3.0, false
               );
         }

         Double value = BacteSlimecopterTracker.INSTANCE.resolveScoreForDistance((double)((float)lastTimestamp + tickDelta) + BacteSlimecopterTracker.INSTANCE.getDistance());
         if (value != null) {
            double value2 = value.doubleValue();
            double value3 = Math.cos(Math.toRadians(value2));
            double value4 = Math.sin(Math.toRadians(value2));
            Vec3 vec2 = new Vec3(TARGET_POSITION.x + -24.5 * value3, 68.83, TARGET_POSITION.z + -24.5 * value4);
            Vec3 vec3 = new Vec3(TARGET_POSITION.x + 23.5 * value3, 68.83, TARGET_POSITION.z + 23.5 * value4);
            WorldRender3D.INSTANCE.handleRenderDEventExtra(render3DEvent, vec2, vec3, CURRENT_CRIMSON_COLOR, 3.0, false);
            safeSliceSector = ((BacteSlimecopterTracker.INSTANCE.getIndex()));
            if (safeSliceSector == null) {
               safeSliceSector = (("?"));
            }

            Double score = BacteSlimecopterTracker.INSTANCE.getScore();
            score = score != null ? NebulaRuntime.computeDistance(score, 2) : null;
            String text = BacteSlimecopterTracker.INSTANCE.isEnabled() ? " (unsure)" : "";
            double value5 = NebulaRuntime.computeDistance(BacteSlimecopterTracker.INSTANCE.getDistance(), 1);
            String text2 = text;
            Double value6 = score;
            Object obj = safeSliceSector;
            String text3 = "Stage " + obj + ", " + value6 + " deg/t" + text2 + ", lead " + value5 + "t";
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               new Vec3(TARGET_POSITION.x, 71.83, TARGET_POSITION.z),
               Component.literal(text3),
               CURRENT_CRIMSON_COLOR,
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

   public static boolean canShowOverlayFeature(BacteArenaOverlayFeature showOverlayFeature, Vec3 vec, double doubleVal, int idx, Object obj) {
      if ((idx & 2) != 0) {
         doubleVal = 0.0;
      }

      return showOverlayFeature.canPosition(vec, doubleVal);
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateShowOverlay();
      active = false;
   }





   public final Vec3 getTARGET_POSITION() {
      return TARGET_POSITION;
   }

   @Subscribe
   private void onChanged(BlockUpdateEvent.Changed changed) {
      if (this.isShowOverlay()) {
         BacteTelegraphTracker.INSTANCE.handleBlockPos(changed.getPos(), changed.getOldState(), changed.getNewState(), lastTimestamp);
      }
   }

   public final AABB getREGION_BOUNDS() {
      return REGION_BOUNDS;
   }

   @Subscribe
   private void onTitle(OverlayTitleEvent.Title title) {
      if (this.isShowOverlay()) {
         BacteBlasterTracker.INSTANCE.setEnabled(NebulaRuntime.parseTextSecondary(title.getText().getString()));
      }
   }


   public final double computeShowOverlay(double doubleVal, double doubleVal2) {
      return Math.hypot(doubleVal - TARGET_POSITION.x, doubleVal2 - TARGET_POSITION.z);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return bacteMacroCategory;
   }





   @Override
   public Role getRequiredRole() {
      return role;
   }






   private void updateShowOverlay() {
      BacteFightTracker.INSTANCE.reset();
      BacteSlimecopterTracker.INSTANCE.resetState();
      BacteTelegraphTracker.INSTANCE.updateBacteTelegraph();
      BacteBlasterTracker.INSTANCE.updateBacteBlasterNow();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{new PropertyReference1Impl(BacteArenaOverlayFeature.class, "showOverlay", "getShowOverlay()Z", 0)};
      DELEGATED_PROPERTIES = kPropertys;
      Color[] colors = new Color[]{new Color(245, 220, 60), new Color(245, 150, 40), new Color(235, 60, 50), new Color(150, 20, 20)};
      ITEMS = CollectionsKt.listOf(colors);
   }

   private boolean getShowOverlay() {
      return (Boolean)showOverlaySetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final long getLastTimestamp() {
      return lastTimestamp;
   }

   public final boolean canPosition(Vec3 vec, double doubleVal) {
      return this.computeShowOverlay(vec.x, vec.z) <= 23.3 - doubleVal;
   }

   @Subscribe
   private void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
      if (this.isShowOverlay()) {
         BacteTelegraphTracker.INSTANCE.handleText(NebulaRuntime.parseTextSecondary(subTitle.getText().getString()), lastTimestamp);
         BacteBlasterTracker.INSTANCE.setText(NebulaChatLogger.formatText(subTitle.getText()));
      }
   }


   @Subscribe(
      priority = 4500
   )
   private void onStart(ClientTickEvent.Start start) {
      long val = lastTimestamp;
      lastTimestamp = val + 1L;
      boolean isShowOverlay = this.isShowOverlay();
      if (active && !isShowOverlay) {
         this.updateShowOverlay();
      }

      active = isShowOverlay;
      if (isShowOverlay && MinecraftAccessor.getLevel() != null) {
         BacteFightTracker.INSTANCE.tickScan(lastTimestamp);
         BacteSlimecopterTracker.INSTANCE.applyTimestamp(lastTimestamp);
         BacteTelegraphTracker.INSTANCE.setBacteTelegraph(lastTimestamp);
      }
   }
}
