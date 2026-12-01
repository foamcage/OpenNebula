package zip.nebula.client.feature.dungeonutils.m7;

import androidx.compose.runtime.MutableState;
import androidx.compose.runtime.State;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.io.BufferedReader;
import java.io.Closeable;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.Charset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.io.CloseableKt;
import kotlin.io.TextStreamsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.packs.resources.Resource;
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
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.dungeonsolvers.puzzle.M7DragonCoordinates;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dungeons.DungeonUtilsModule;
import zip.nebula.client.network.telemetry.ServerPingTracker;
import zip.nebula.client.util.kotlin.ComposeStateUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
import zip.nebula.client.feature.dungeonutils.room.DungeonListener;
import zip.nebula.client.feature.dungeonutils.room.DungeonPlayer;
public final class M7ArrowStackGuideFeature implements FeatureBase {
   public static final M7ArrowStackGuideFeature INSTANCE = new M7ArrowStackGuideFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory m7ArrowStackGuideCategory = ConfigManager.getOrCreateCategoryWithDefaults(DungeonUtilsModule.INSTANCE.getConfigManager(), "M7 Arrow Stack Guide", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(INSTANCE, false, "Enable Arrow Stack Guide", null, null, null, 28, null);
   public static final DropdownSetting predictionDelegate;
   public static final ToggleSetting pingCompensationSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Compensate Ping", null, ((kotlin.jvm.functions.Function0) M7ArrowStackGuideFeature::shouldGuideReadyAuxiliary), null, 20, null
   );
   public static final ToggleSetting restrictClassesSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Archer And Berserk Only", null, ((kotlin.jvm.functions.Function0) M7ArrowStackGuideFeature::shouldGuideReadyFallback), null, 20, null
   );
   public static final ToggleSetting hudSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Stack Start HUD", null, ((kotlin.jvm.functions.Function0) M7ArrowStackGuideFeature::shouldGuideReady), null, 20, null
   );
   public static final ToggleSetting tracerSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, true, "Aim Tracer", null, ((kotlin.jvm.functions.Function0) M7ArrowStackGuideFeature::shouldGuideReadySecondary), null, 20, null
   );
   public static final ColorSetting markerColorSetting = FeatureBase.colorSettingWithDefaults(
      INSTANCE, Color.CYAN, "Aim Color", null, ((kotlin.jvm.functions.Function0) M7ArrowStackGuideFeature::shouldGuideReadyExtended), null, 20, null
   );
   public static final SliderSetting markerSizeSetting = FeatureBase.numberSettingWithDefaults(
      INSTANCE, 1.0, "Marker Size", null, 0.1, 3, 1, null, ((kotlin.jvm.functions.Function0) M7ArrowStackGuideFeature::shouldGuideReadyExtra), null, 324, null
   );
   public static final MutableState uiState = ComposeStateUtils.mutableStateOf("");
   public static Vec3 position;
   public static final Lazy lazyValue = LazyKt.lazy(((kotlin.jvm.functions.Function0) M7ArrowStackGuideFeature::loadData));

   public static final boolean shouldGuideReady() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      position = null;
      this.updateUiState("");
      if (this.getEnabled() && DungeonListener.INSTANCE.isHealth()) {
         if (this.getRestrictClasses()) {
            DungeonPlayer.ArcherKind[] archerKinds = new DungeonPlayer.ArcherKind[]{DungeonPlayer.ArcherKind.Archer, DungeonPlayer.ArcherKind.Berserk, DungeonPlayer.ArcherKind.EMPTY};
            if (!SetsKt.setOf(archerKinds).contains(DungeonListener.INSTANCE.getEntry())) {
               return;
            }
         }

         M7DragonType red = DungeonListener.INSTANCE.getRed();
         if (red != null) {
            M7DragonType m7DragonType = red;
            M7DragonAttempt m7DragonAttempt = (M7DragonAttempt)DungeonListener.INSTANCE.getHealth().getOrderedMap().get(m7DragonType);
            if (m7DragonAttempt != null) {
               M7DragonAttempt m7DragonAttempt2 = m7DragonAttempt;
               M7DragonLifecycleState[] m7DragonLifecycleStates = new M7DragonLifecycleState[]{M7DragonLifecycleState.SPAWNING, M7DragonLifecycleState.ALIVE};
               if (SetsKt.setOf(m7DragonLifecycleStates).contains(m7DragonAttempt2.getState())) {
                  long val = m7DragonAttempt2.getWarningTick() + (long)100 - DungeonListener.INSTANCE.getTimestampSecondary();
                  if (val >= -30L) {
                     LocalPlayer player = MinecraftAccessor.getPlayer();
                     if (player != null) {
                        Vec3 eyePosition = player.getEyePosition();
                        if (eyePosition != null) {
                           Vec3 vec = eyePosition;
                           ArrowVector arrowVector = new ArrowVector(vec.x, vec.y, vec.z);
                           double value = this.getPingCompensation() ? RangesKt.coerceIn(ServerPingTracker.INSTANCE.getDistancePrimary(), 0.0, 1000.0) : 0.0;
                           double value2 = (double)val - value / 50.0;
                           ArrowSolution arrowSolution;
                           if (this.getPrediction() == 0) {
                              List list = (List)this.resolveLazyValue().get(m7DragonType);
                              if (list == null) {
                                 list = CollectionsKt.emptyList();
                              }

                              arrowSolution = ArrowTrajectorySolver.INSTANCE.resolveArrowSolution(arrowVector, list, value2, m7DragonAttempt2.isHighSpawn());
                           } else {
                              Vec3 vec2 = M7DragonCoordinates.resolvePosition(m7DragonType);
                              arrowSolution = ArrowTrajectorySolver.invokeWithDefaults(
                                 ArrowTrajectorySolver.INSTANCE,
                                 arrowVector,
                                 new ArrowVector(vec2.x, vec2.y + (m7DragonAttempt2.isHighSpawn() ? 8.0 : 0.0), vec2.z),
                                 0.0,
                                 4,
                                 null
                              );
                           }

                           ArrowSolution arrowSolution2 = arrowSolution;
                           if (arrowSolution2 == null) {
                              boolean isHighSpawn = m7DragonAttempt2.isHighSpawn();
                              DungeonListener.INSTANCE.recordEntriesMap("Stack/solution", "No reachable trajectory color=" + m7DragonType + " high=" + isHighSpawn + " origin=" + arrowVector);
                              return;
                           }

                           ArrowVector velocity = arrowSolution2.getVelocity();
                           position = new Vec3(velocity.getX(), velocity.getY(), velocity.getZ()).normalize().scale(50.0);
                           int idx = MathKt.roundToInt((value2 + (double)arrowSolution2.getPathTick() - arrowSolution2.getFlightTicks()) * (double)50);
                           if (val > 0L && idx >= -1000) {
                              this.updateUiState(idx <= 0 ? m7DragonType.getLabel() + ": NOW" : m7DragonType.getLabel() + ": stack in " + idx + "ms");
                           }

                           boolean isHighSpawn2 = m7DragonAttempt2.isHighSpawn();
                           int pathTick = arrowSolution2.getPathTick();
                           int index = MathKt.roundToInt(arrowSolution2.getFlightTicks());
                           int index2 = MathKt.roundToInt(value);
                           String str = idx <= 0 ? "NOW" : "WAIT";
                           int index3 = index2;
                           int index4 = index;
                           int index5 = pathTick;
                           boolean flag = isHighSpawn2;
                           DungeonListener.INSTANCE.recordEntriesMap(
                              "Stack/solution",
                              "color=" + m7DragonType + " high=" + flag + " sample=" + index5 + " flight=" + index4 + "t ping=" + index3 + " cue=" + str
                           );
                           return;
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static final boolean shouldGuideReadySecondary() {
      return !INSTANCE.getEnabled();
   }

   public static final boolean shouldGuideReadyAlt() {
      return !INSTANCE.getEnabled();
   }


   public static final boolean shouldGuideReadyFallback() {
      return !INSTANCE.getEnabled();
   }




   private void updateUiState(String str) {
      MutableState state = uiState;
      state.setValue(str);
   }

   public static final Map loadData() {
      try {
      InputStream inputStream = ((Resource)MinecraftAccessor.getInstance()
            .getResourceManager()
            .getResource(NebulaRuntime.resolveNebula("dungeons/m7-dragon-paths.txt"))
            .get())
         .open();
      Charset UTF_8 = Charsets.UTF_8;
      Reader inputStreamReader = new InputStreamReader(inputStream, UTF_8);
      short mask = 8192;
      BufferedReader bufferedReader = inputStreamReader instanceof BufferedReader ? (BufferedReader)inputStreamReader : new BufferedReader(inputStreamReader, mask);
      Reader reader = bufferedReader;
      mask = 8192;
      Closeable closeable = reader instanceof BufferedReader ? (BufferedReader)reader : new BufferedReader(reader, mask);
      Throwable ex = null;

      Map map;
      try {
         BufferedReader bufferedReader2 = (BufferedReader)closeable;
         Sequence sequence = TextStreamsKt.lineSequence(bufferedReader2);
         Map map2 = new LinkedHashMap();
         Sequence sequence2 = SequencesKt.filter(sequence, ((kotlin.jvm.functions.Function1) str -> M7ArrowStackGuideFeature.matchesText((java.lang.String) str)));

         for (Object item : KotlinResultUtils.iterable(sequence2)) {
            String text = (String)item;
            Object text2 = text;
            char[] chs = new char[]{' '};
            List list = KotlinReflectBridge.StringsKt_split$default_2(((CharSequence) text2), chs, false, 0, 6, null);
            M7DragonType m7DragonType = M7DragonType.valueOf((String)list.get(0));
            Object obj = map2.get(m7DragonType);
            if (obj == null) {
               Object list2 = new ArrayList();
               map2.put(m7DragonType, ((List) list2));
               text2 = ((list2));
            } else {
               text2 = obj;
            }

            ((List)text2)
               .add(
                  new ArrowVector(
                     Double.parseDouble((String)list.get(2)), Double.parseDouble((String)list.get(3)), Double.parseDouble((String)list.get(4))
                  )
               );
         }

         map = map2;
      } catch (Throwable throwable) {
         ex = throwable;
         throw throwable;
      } finally {
         CloseableKt.closeFinally(closeable, ex);
      }

      return map;
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   public static final boolean shouldGuideReadyExtra() {
      return !INSTANCE.getEnabled();
   }

   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEnabled() && DungeonListener.INSTANCE.isHealth()) {
         if (position != null) {
            Vec3 vec = position;
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
               Vec3 eyePosition = player.getEyePosition(render3DEvent.getTickDelta());
               if (eyePosition != null) {
                  Vec3 vec2 = eyePosition.add(vec);
                  if (vec2 != null) {
                     Vec3 vec3 = vec2;
                     WorldRender3D.INSTANCE
                        .handleRenderDEventEntry(render3DEvent, new AABB(vec3, vec3).inflate(this.getMarkerSize().doubleValue() / (double)2), this.getMarkerColor(), 2.0, false);
                     if (this.getTracer()) {
                        WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, vec3, this.getMarkerColor(), 2.0, false, 8, null);
                     }

                     return;
                  }
               }
            }
         }
      }
   }


   private Number getMarkerSize() {
      return (Number)markerSizeSetting.getValueDelegate(this, DELEGATED_PROPERTIES[7]);
   }

   @Override
   public SettingCategory getSettingCategory() {
      return m7ArrowStackGuideCategory;
   }









   private Map resolveLazyValue() {
      Lazy lazy = lazyValue;
      return (Map)lazy.getValue();
   }



   public static final boolean shouldGuideReadyAuxiliary() {
      return !INSTANCE.getEnabled();
   }

   public final boolean getHud() {
      return (Boolean)hudSetting.getValueDelegate(this, DELEGATED_PROPERTIES[4]);
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(M7ArrowStackGuideFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(M7ArrowStackGuideFeature.class, "prediction", "getPrediction()I", 0),
         new PropertyReference1Impl(M7ArrowStackGuideFeature.class, "pingCompensation", "getPingCompensation()Z", 0),
         new PropertyReference1Impl(M7ArrowStackGuideFeature.class, "restrictClasses", "getRestrictClasses()Z", 0),
         new PropertyReference1Impl(M7ArrowStackGuideFeature.class, "hud", "getHud()Z", 0),
         new PropertyReference1Impl(M7ArrowStackGuideFeature.class, "tracer", "getTracer()Z", 0),
         new PropertyReference1Impl(M7ArrowStackGuideFeature.class, "markerColor", "getMarkerColor()Ljava/awt/Color;", 0),
         new PropertyReference1Impl(M7ArrowStackGuideFeature.class, "markerSize", "getMarkerSize()Ljava/lang/Number;", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      FeatureBase featureBase = INSTANCE;
      String[] strs = new String[]{"Moving Dragon", "Fixed Stack Position"};
      predictionDelegate = FeatureBase.selectorSettingWithDefaults(featureBase, 0, "Aim Method", null, strs, ((kotlin.jvm.functions.Function0) M7ArrowStackGuideFeature::shouldGuideReadyAlt), null, 36, null);
   }

   private boolean getPingCompensation() {
      return (Boolean)pingCompensationSetting.getValueDelegate(this, DELEGATED_PROPERTIES[2]);
   }

   private int getPrediction() {
      return ((Number)predictionDelegate.getValueDelegate(this, DELEGATED_PROPERTIES[1])).intValue();
   }

   public static final boolean matchesText(String str) {
      if (!StringsKt.isBlank(str)) {
         char[] chs = new char[]{'\ufeff'};
         if (!KotlinReflectBridge.StringsKt_startsWith$default_2(StringsKt.trimStart(str, chs), '#', false, 2, null)) {
            return true;
         }
      }

      return false;
   }

   public final void updatePosition() {
      position = null;
      this.updateUiState("");
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      this.updatePosition();
   }

   public static final boolean shouldGuideReadyExtended() {
      return !INSTANCE.getEnabled();
   }

   private boolean getTracer() {
      return (Boolean)tracerSetting.getValueDelegate(this, DELEGATED_PROPERTIES[5]);
   }

   public final String getUiState() {
      State state = uiState;
      return (String)state.getValue();
   }


   private boolean getRestrictClasses() {
      return (Boolean)restrictClassesSetting.getValueDelegate(this, DELEGATED_PROPERTIES[3]);
   }

   private Color getMarkerColor() {
      return (Color)markerColorSetting.getValueDelegate(this, DELEGATED_PROPERTIES[6]);
   }
}
