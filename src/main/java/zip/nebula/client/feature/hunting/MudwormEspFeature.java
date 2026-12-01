package zip.nebula.client.feature.hunting;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.SetsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Display.ItemDisplay;
import net.minecraft.world.entity.Display.ItemDisplay.ItemRenderState;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.mixins.world.MixinBlockBehaviour;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.HuntingModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.render.ColorUtil;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.entity.Display;
public final class MudwormEspFeature implements FeatureBase {
   public static final MudwormEspFeature INSTANCE = new MudwormEspFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory helpersCategory = ConfigManager.getOrCreateCategoryWithDefaults(HuntingModule.INSTANCE.getConfigManager(), "Helpers", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Mudworm ESP", null, null, null, 28, null);
   public static final ToggleSetting showTracersSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Mudworm Tracers", null, null, null, 28, null);
   public static Set trackedSet = SetsKt.emptySet();

   public static final boolean canTrackedSet(Set set, BlockPos pos) {
      return ((MixinBlockBehaviour)WorldUtils.getBlockStateOrCached(pos).getBlock()).nebulaClient$hasCollision()
         && WorldUtils.getBlockStateOrCached(pos.above()).isAir()
         && WorldUtils.getBlockStateOrCached(pos.above(2)).isAir()
         && !set.contains(pos);
   }

   private boolean shouldMudwormEsp() {
      return this.getEnabled() || Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), MudwormShardFeature.INSTANCE);
   }

   public static Set collectTrackedSet(MudwormEspFeature mudwormEspFeature, Set set, int idx, Object obj) {
      if ((idx & 1) != 0) {
         set = SetsKt.emptySet();
      }

      return mudwormEspFeature.collectTrackedSet(set);
   }

   public static final boolean hasItemDisplay(ItemDisplay itemDisplay) {
      Item item;
      label30: {
         ItemRenderState itemRenderState = itemDisplay.itemRenderState();
         if (itemRenderState != null) {
            ItemStack stack = itemRenderState.itemStack();
            if (stack != null) {
               item = stack.getItem();
               break label30;
            }
         }

         item = null;
      }

      if (Objects.equals(item, Items.STRING)) {
         ItemRenderState itemRenderState2 = itemDisplay.itemRenderState();
         if ((itemRenderState2 != null ? itemRenderState2.itemTransform() : null) == ItemDisplayContext.GROUND) {
            return true;
         }
      }

      return false;
   }


   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public final void updateMudwormEsp() {
      if (!trackedSet.isEmpty()) {
         trackedSet = SetsKt.emptySet();
      }
   }




   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updateMudwormEsp();
   }

   public final Set collectTrackedSet(Set set) {
      Sequence sequence = MobHeadTextureUtil.getSequence();
      trackedSet = SequencesKt.toSet(
         SequencesKt.filter(
            SequencesKt.map(
               SequencesKt.filter(SequencesKt.filter(sequence, MudwormEspFeature.ItemDisplayFilter.INSTANCE), ((kotlin.jvm.functions.Function1) itemDisplay -> MudwormEspFeature.hasItemDisplay((Display.ItemDisplay) itemDisplay))),
               ((kotlin.jvm.functions.Function1) itemDisplay -> MudwormEspFeature.resolveBlockPos((Display.ItemDisplay) itemDisplay))
            ),
            ((kotlin.jvm.functions.Function1) pos -> MudwormEspFeature.canTrackedSet(set, (BlockPos) pos))
         )
      );
      return trackedSet;
   }


   @Override
   public SettingCategory getSettingCategory() {
      return helpersCategory;
   }











   public static final BlockPos resolveBlockPos(ItemDisplay itemDisplay) {
      return WorldUtils.toBlockPos(itemDisplay.position());
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(MudwormEspFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(MudwormEspFeature.class, "showTracers", "getShowTracers()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.shouldMudwormEsp()) {
         Iterable iterable = trackedSet;

         for (Object item : iterable) {
            BlockPos pos = (BlockPos)item;
            AABB bounds = new AABB(pos);
            WorldRender3D.handleWorldRender(
               WorldRender3D.INSTANCE,
               render3DEvent,
               bounds,
               ColorUtil.withAlpha(Color.ORANGE, 50),
               ColorUtil.withAlpha(Color.ORANGE, 120),
               0.0,
               false,
               false,
               8,
               null
            );
            if (INSTANCE.getShowTracers()) {
               WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, bounds.getCenter(), Color.ORANGE, 0.0, false, 12, null);
            }
         }
      }
   }

   private boolean getShowTracers() {
      return (Boolean)showTracersSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.shouldMudwormEsp()
         && (
            SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.GALATEA
               || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.TORRHUS_CANYON
               || SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.SAFARI
         )) {
         if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), MudwormShardFeature.INSTANCE) || MudwormShardFeature.INSTANCE.isPaused()) {
            collectTrackedSet(this, null, 1, null);
         }
      } else {
         this.updateMudwormEsp();
      }
   }


   public static final class ItemDisplayFilter implements Function1 {
      public static final MudwormEspFeature.ItemDisplayFilter INSTANCE = new MudwormEspFeature.ItemDisplayFilter();

      public final Boolean canDisplayFilter(Object obj) {
         return obj instanceof ItemDisplay;
      }

      @Override
      public Object invoke(Object obj) {
         return this.canDisplayFilter(obj);
      }
   }
}
