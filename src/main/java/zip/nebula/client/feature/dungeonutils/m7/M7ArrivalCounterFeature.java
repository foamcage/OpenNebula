package zip.nebula.client.feature.dungeonutils.m7;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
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
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonBossPhaseTracker;
import zip.nebula.client.feature.dungeonutils.room.DungeonListener;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayer;
public final class M7ArrivalCounterFeature implements FeatureBase {
   public static final M7ArrivalCounterFeature INSTANCE = new M7ArrivalCounterFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory m7ArrivalCounterCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "M7 Arrival Counter", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Relic Leap Counter HUD", "Tracks teammate arrivals while standing at the relic leap spot.", null, null, 24, null
   );
   public static final ToggleSetting completeAlertSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Everyone Arrived Alert", null, ((kotlin.jvm.functions.Function0) M7ArrivalCounterFeature::shouldCounterReady), null, 20, null
   );
   public static final ToggleSetting positionMessageSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Healer P5 Position Message", "Sends one party message when you reach P5 as Healer.", null, null, 24, null
   );
   public static final TextSetting messageSetting = FeatureBase.textSettingWithDefaults(
      INSTANCE, "At P5", "Position Message", null, 0, ((kotlin.jvm.functions.Function0) M7ArrivalCounterFeature::shouldCounterReadySecondary), null, 44, null
   );
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf("");
   public static final Set trackedSet = new LinkedHashSet();
   public static final AABB bounds = new AABB(46.5, 3.0, 68.5, 62.5, 8.0, 84.5);
   public static boolean active;
   public static boolean secondaryActive;

   private boolean getPositionMessage() {
      return (Boolean)positionMessageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   public final boolean isCounterReady() {
      return DungeonListener.INSTANCE.isListenerReadySecondary()
         && DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()
         && !DungeonListener.INSTANCE.getHealth().isPrimaryEnabled()
         && !DungeonListener.INSTANCE.isListenerReady();
   }


   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.clearState();
   }




   public static final boolean shouldCounterReady() {
      return !INSTANCE.getEnabled();
   }


   @Override
   public SettingCategory getSettingCategory() {
      return m7ArrivalCounterCategory;
   }











   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (!this.isCounterReady()) {
         this.updateUiState("");
      } else {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if (this.getPositionMessage()
               && !secondaryActive
               && player2.position().distanceToSqr(new Vec3(54.5, 5.0, 76.5)) <= 64.0
               && DungeonListener.INSTANCE.getEntry() == DungeonPlayer.ArcherKind.Healer) {
               secondaryActive = true;
               NebulaChatLogger.valueWithDefaults("/pc " + StringsKt.take(this.getMessage(), 180), false, 2, null);
               NebulaChatLogger.logText("M7/Arrival", "Healer position message sent at " + player2.position());
            }

            if (this.getEnabled() && bounds.contains(player2.position())) {
               Iterable values = DungeonScannerFeature.INSTANCE.getEntriesMap().values();
               int idx = 0;
               Collection list = new ArrayList();
               int index = 0;

               for (Object item : values) {
                  DungeonPlayer dungeonPlayer = (DungeonPlayer)item;
                  if (!dungeonPlayer.isExtraEnabled()) {
                     list.add(item);
                  }
               }

               List list2 = (List)list;
               Iterable iterable = list2;
               Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));

               for (Object item2 : iterable) {
                  DungeonPlayer dungeonPlayer2 = (DungeonPlayer)item2;
                  list3.add(dungeonPlayer2.getText());
               }

               Set set = CollectionsKt.toSet((List)list3);
               ClientLevel level = MinecraftAccessor.getInstance().level;
               if (level != null) {
                  List list4 = level.players();
                  if (list4 != null) {
                     Iterable iterable2 = list4;
                     Collection list5 = new ArrayList();

                     for (Object item3 : iterable2) {
                        AbstractClientPlayer abstractClientPlayer = (AbstractClientPlayer)item3;
                        if (set.contains(abstractClientPlayer.getGameProfile().name()) && abstractClientPlayer.getY() <= 45.0) {
                           list5.add(item3);
                        }
                     }

                     Iterable iterable3 = (List)list5;

                     for (Object item4 : iterable3) {
                        AbstractClientPlayer abstractClientPlayer2 = (AbstractClientPlayer)item4;
                        if (trackedSet.add(abstractClientPlayer2.getGameProfile().name())) {
                           NebulaChatLogger.logText("M7/Arrival", "Arrived player=" + abstractClientPlayer2.getGameProfile().name() + " position=" + abstractClientPlayer2.position());
                        }
                     }
                  }
               }

               Iterable iterable4 = trackedSet;
               int index2;
               if (iterable4 instanceof Collection && ((Collection)iterable4).isEmpty()) {
                  index2 = 0;
               } else {
                  index = 0;

                  for (Object item5 : iterable4) {
                     String str = (String)item5;
                     if (set.contains(str)) {
                        if (++index < 0) {
                           CollectionsKt.throwCountOverflow();
                        }
                     }
                  }

                  index2 = index;
               }

               idx = index2;
               this.updateUiState(idx + "/" + set.size() + " players arrived");
               if (!active && !set.isEmpty() && idx == set.size()) {
                  active = true;
                  if (this.getCompleteAlert()) {
                     NebulaChatLogger.processTextSecondary("Everyone has arrived at P5.");
                     player2.playSound(SoundEvents.EXPERIENCE_ORB_PICKUP, 1.0F, 1.5F);
                  }

                  NebulaChatLogger.logText("M7/Arrival", "All " + set.size() + " teammates observed in P5");
               }
            } else {
               this.updateUiState("");
            }
         }
      }
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(M7ArrivalCounterFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(M7ArrivalCounterFeature.class, "completeAlert", "getCompleteAlert()Z", 0),
         new PropertyReference1Impl(M7ArrivalCounterFeature.class, "positionMessage", "getPositionMessage()Z", 0),
         new PropertyReference1Impl(M7ArrivalCounterFeature.class, "message", "getMessage()Ljava/lang/String;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
   }

   private boolean getCompleteAlert() {
      return (Boolean)completeAlertSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private void updateUiState(String str) {
      MutableState state = uiState;
      state.setValue(str);
   }

   private String getMessage() {
      return (String)messageSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   public final void clearState() {
      trackedSet.clear();
      this.updateUiState("");
      active = false;
      secondaryActive = false;
   }

   public final String getUiState() {
      State state = uiState;
      return (String)state.getValue();
   }

   public static final boolean shouldCounterReadySecondary() {
      return !INSTANCE.getPositionMessage();
   }


   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }
}
