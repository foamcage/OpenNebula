package zip.nebula.client.feature.visuals.hud;

import androidx.compose.runtime.Composer;
import androidx.compose.runtime.IntState;
import androidx.compose.runtime.MutableIntState;
import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.SnapshotIntStateKt;
import androidx.compose.runtime.State;
import androidx.compose.runtime.internal.ComposableLambdaKt;
import androidx.compose.ui.text.font.FontFamily;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.List;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3x2fStack;
import org.joml.Quaternionf;
import org.joml.Vector3f;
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
import zip.nebula.client.event.ClientLifecycleEvents.MinecraftTickEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.general.VisualsModule;
import zip.nebula.client.ui.font.NebulaTypography;
import zip.nebula.client.ui.hud.core.HudPanelEntry;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
public final class InventoryPreviewFeature implements FeatureBase, SettingsOwner {
   public static final InventoryPreviewFeature INSTANCE = new InventoryPreviewFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory inventoryPreviewCategory = ConfigManager.getOrCreateCategoryWithDefaults(VisualsModule.INSTANCE.getConfigManager(), "Inventory Preview", null, 2, null);
   public static final List inventoryPreview = CollectionsKt.listOf(
      new HudPanelEntry("Inventory Preview", ((kotlin.jvm.functions.Function0) InventoryPreviewFeature::isReady), ((kotlin.jvm.functions.Function0) InventoryPreviewFeature::isInactiveExtra), InventoryPreviewFeature.InventoryHudComposables.INSTANCE.getFunction())
   );
   public static final ToggleSetting showInventorySetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Show Inventory Preview", null, null, null, 28, null);
   public static final ToggleSetting showHotbarSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Show Hotbar Row", null, ((kotlin.jvm.functions.Function0) InventoryPreviewFeature::isInactiveFallback), null, 20, null
   );
   public static final ToggleSetting showCharacterSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Show Character Model", null, ((kotlin.jvm.functions.Function0) InventoryPreviewFeature::isInactiveAux), null, 20, null
   );
   public static final ToggleSetting followYawSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Follow Player Yaw", null, ((kotlin.jvm.functions.Function0) InventoryPreviewFeature::isInactiveNext), null, 20, null
   );
   public static final SliderSetting backgroundOpacitySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 55, "Background Opacity", null, 0, 100, 0, null, ((kotlin.jvm.functions.Function0) InventoryPreviewFeature::isInactivePrimary), null, 356, null
   );
   public static final SliderSetting itemsOpacitySetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 70, "Items Opacity", null, 0, 100, 0, null, ((kotlin.jvm.functions.Function0) InventoryPreviewFeature::isInactiveSecondary), null, 356, null
   );
   public static final SliderSetting borderPaddingSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 2, "Border Padding", null, 0, 10, 1, null, ((kotlin.jvm.functions.Function0) InventoryPreviewFeature::isInactive), null, 324, null
   );
   public static final SliderSetting itemPaddingSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1, "Item Padding", null, 0, 5, 1, null, ((kotlin.jvm.functions.Function0) InventoryPreviewFeature::isInactiveAlt), null, 324, null
   );
   public static final ItemStack[] itemStackArray;
   public static int count;
   public static final Quaternionf quaternionf;
   public static final MutableState uiState;
   public static final MutableIntState countState;
   public static final ItemStack[] itemStackArrayPrimary;
   public static final int[] countArray;
   public static int countPrimary;
   public static final FontFamily fontFamily;

   public static final boolean isInactive() {
      return !INSTANCE.getShowInventory();
   }


   public final void applyGuiGraphicsExtractor(GuiGraphicsExtractor graphics, float floatVal, float floatVal2) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         Matrix3x2fStack matrix3x2fStack = graphics.pose();
         int idx = MathKt.roundToInt(matrix3x2fStack.m20());
         int index = MathKt.roundToInt(matrix3x2fStack.m21());
         int index2 = MathKt.roundToInt(matrix3x2fStack.m20() + floatVal * matrix3x2fStack.m00());
         int index3 = MathKt.roundToInt(matrix3x2fStack.m21() + floatVal2 * matrix3x2fStack.m11());
         if (index2 > idx && index3 > index) {
            float gameTimeDeltaPartialTick = MinecraftAccessor.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
            EntityRenderState entityRenderState = MinecraftAccessor.getInstance().getEntityRenderDispatcher().extractEntity(player2, gameTimeDeltaPartialTick);
            entityRenderState.shadowPieces.clear();
            entityRenderState.outlineColor = 0;
            entityRenderState.displayFireAnimation = false;
            if (entityRenderState instanceof LivingEntityRenderState && this.getFollowYaw()) {
               float amount = Mth.rotLerp(gameTimeDeltaPartialTick, player2.yHeadRotO, player2.yHeadRot);
               ((LivingEntityRenderState)entityRenderState).yRot = Mth.wrapDegrees(amount - ((LivingEntityRenderState)entityRenderState).bodyRot);
               ((LivingEntityRenderState)entityRenderState).bodyRot = 180.0F;
            }

            float amount2 = Math.min((float)(index3 - index), (float)((index2 - idx) * 80) / 36.0F);
            float amount3 = 30.0F * amount2 / (float)80;
            Vector3f vector3f = new Vector3f(0.0F, player2.getBbHeight() / 2.0F + 0.0625F * player2.getScale(), 0.0F);
            graphics.entity(entityRenderState, amount3, vector3f, quaternionf, null, idx, index, index2, index3);
         }
      }
   }

   public final boolean isUiState() {
      State state = uiState;
      return (Boolean)state.getValue();
   }




   public final Number getBackgroundOpacity() {
      return (Number)backgroundOpacitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   public final int getCount() {
      return count;
   }

   public final Number getBorderPadding() {
      return (Number)borderPaddingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }

   public static final boolean isInactivePrimary() {
      return !INSTANCE.getShowInventory();
   }

   public final FontFamily getFontFamily() {
      return fontFamily;
   }

   public final void setCountState(int idx) {
      MutableIntState intState = countState;
      intState.setIntValue(idx);
   }

   public static final boolean isInactiveSecondary() {
      return !INSTANCE.getShowInventory();
   }

   public static final boolean isReady() {
      return INSTANCE.getShowInventory();
   }

   public static final boolean isInactiveFallback() {
      return !INSTANCE.getShowInventory();
   }

   public final ItemStack[] getItemStackArray() {
      return itemStackArray;
   }

   @Subscribe
   private void onPost(MinecraftTickEvent.Post post) {
      if (this.getShowInventory()) {
         this.setUiState(MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen);
         if (!this.isUiState()) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               Inventory inventory = player.getInventory();
               if (inventory != null) {
                  Inventory inventory2 = inventory;
                  int idx = 0;

                  for (int i = 9; i < 36; i++) {
                     itemStackArray[idx] = inventory2.getItem(i);
                     idx++;
                  }

                  if (this.getShowHotbar()) {
                     for (int j = 0; j < 9; j++) {
                        itemStackArray[idx] = inventory2.getItem(j);
                        idx++;
                     }
                  }

                  count = idx;
                  if (this.isReadyPrimary()) {
                     int countState2 = this.getCountState();
                     this.setCountState(countState2 + 1);
                  }

                  return;
               }
            }
         }
      }
   }

   public static final boolean isInactiveExtra() {
      return !INSTANCE.isUiState();
   }

   public static final boolean isInactiveAux() {
      return !INSTANCE.getShowInventory();
   }

   public static final boolean isInactiveNext() {
      return !INSTANCE.getShowInventory() || !INSTANCE.getShowCharacter();
   }

   public final boolean getShowCharacter() {
      return (Boolean)showCharacterSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private boolean getFollowYaw() {
      return (Boolean)followYawSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public final boolean getShowHotbar() {
      return (Boolean)showHotbarSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   public final void setUiState(boolean flag) {
      MutableState state = uiState;
      Boolean boolVal = flag;
      state.setValue(boolVal);
   }

   public final int getCountState() {
      IntState intState = countState;
      return intState.getIntValue();
   }


   public final Number getItemsOpacity() {
      return (Number)itemsOpacitySetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return inventoryPreviewCategory;
   }









   public final Number getItemPadding() {
      return (Number)itemPaddingSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }



   @Override
   public List getFeatureSettings() {
      return inventoryPreview;
   }

   private boolean isReadyPrimary() {
      boolean flag = countPrimary != count;
      countPrimary = count;
      int idx = 0;

      for (int i = count; idx < i; idx++) {
         ItemStack stack = itemStackArray[idx];
         if (itemStackArrayPrimary[idx] != stack || countArray[idx] != stack.getCount()) {
            itemStackArrayPrimary[idx] = stack;
            countArray[idx] = stack.getCount();
            flag = true;
         }
      }

      return flag;
   }

   public static final boolean isInactiveAlt() {
      return !INSTANCE.getShowInventory();
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(InventoryPreviewFeature.class, "showInventory", "getShowInventory()Z", 0),
         new PropertyReference1Impl(InventoryPreviewFeature.class, "showHotbar", "getShowHotbar()Z", 0),
         new PropertyReference1Impl(InventoryPreviewFeature.class, "showCharacter", "getShowCharacter()Z", 0),
         new PropertyReference1Impl(InventoryPreviewFeature.class, "followYaw", "getFollowYaw()Z", 0),
         new PropertyReference1Impl(InventoryPreviewFeature.class, "backgroundOpacity", "getBackgroundOpacity()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(InventoryPreviewFeature.class, "itemsOpacity", "getItemsOpacity()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(InventoryPreviewFeature.class, "borderPadding", "getBorderPadding()Ljava/lang/Number;", 0),
         new PropertyReference1Impl(InventoryPreviewFeature.class, "itemPadding", "getItemPadding()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      int idx = 0;

      ItemStack[] stacks;
      for (stacks = new ItemStack[36]; idx < 36; idx++) {
         stacks[idx] = ItemStack.EMPTY;
      }

      itemStackArray = stacks;
      quaternionf = new Quaternionf().rotateZ((float) Math.PI);
      uiState = ComposeStateUtils.mutableStateOf(false);
      countState = SnapshotIntStateKt.mutableIntStateOf(0);
      itemStackArrayPrimary = new ItemStack[36];
      countArray = new int[36];
      countPrimary = -1;
      fontFamily = NebulaTypography.INSTANCE.getJETBRAINS_MONO_FONT_FAMILY();
   }

   private boolean getShowInventory() {
      return (Boolean)showInventorySetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }


   public final static class InventoryHudComposables {
      public static final InventoryPreviewFeature.InventoryHudComposables INSTANCE = new InventoryPreviewFeature.InventoryHudComposables();
      public static Function2 function = ComposableLambdaKt.composableLambdaInstance(-1037406257, false, ((kotlin.jvm.functions.Function2) (composer, number) -> InventoryPreviewFeature.InventoryHudComposables.composeContent((androidx.compose.runtime.Composer) composer, ((java.lang.Number) number).intValue())));

      public static final Unit composeContent(Composer composer, int idx) {
         if (composer.shouldExecute((idx & 3) != 2, idx & 1)) {
            InventoryHudView.renderSection(composer, 0);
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
