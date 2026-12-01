package zip.nebula.client.feature.dungeonutils.room;

import androidx.compose.runtime.internal.StabilityInferred;
import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import kotlin.ResultKt;
import kotlin.Unit;
import kotlin.collections.ArraysKt;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SpillingKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function2;
import kotlin.ranges.RangesKt;
import kotlin.time.Clock.System;
import kotlin.time.Instant;
import kotlinx.coroutines.CompletableDeferred;
import kotlinx.coroutines.CoroutineScope;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.entity.player.PlayerSkin;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.util.kotlin.CoroutineUtils;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.dungeonutils.map.DungeonMapCoordinateMapper;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonTeamSummaryFormatter;
public final class DungeonPlayer {
   public PlayerSkin skin;
   public String text;
   public char symbol;
   public float factor;
   public float secondaryFactor;
   public float altFactor;
   public float fallbackFactor;
   public float extraFactor;
   public float auxFactor;
   public boolean enabled;
   public Instant instant;
   public boolean secondaryEnabled;
   public String secondaryText;
   public boolean altEnabled;
   public boolean fallbackEnabled;
   public int count;
   public String altText;
   public boolean extraEnabled;
   public DungeonPlayer.ArcherKind entry;
   public Integer secondaryCount;
   public String fallbackText;
   public long timestamp;
   public List items;

   public final void setSecondaryCount(Integer secondaryCount2) {
      this.secondaryCount = secondaryCount2;
   }

   public final void setEntry(DungeonPlayer.ArcherKind entry2) {
      this.entry = entry2;
   }

   public final void setTimestamp(long timestamp2) {
      this.timestamp = timestamp2;
   }

   public final void setFallbackEnabled(boolean fallbackEnabled2) {
      this.fallbackEnabled = fallbackEnabled2;
   }

   public final boolean isExtraEnabled() {
      return this.extraEnabled;
   }

   public final void setSecondaryText(String secondaryText2) {
      this.secondaryText = secondaryText2;
   }

   public final String getSymbol() {
      return "\u00a7" + this.symbol + this.text;
   }

   public final void updateEnabled(float floatVal, float floatVal2, float floatVal3, int idx, boolean flag) {
      if (this.enabled && flag && idx > 0) {
         float amount = this.resolveFactor(floatVal3);
         if (this.factor != floatVal || this.secondaryFactor != floatVal2 || this.altFactor != amount) {
            DungeonPlayer.MapPosition mapPosition = this.resolveEnabled(idx);
            this.fallbackFactor = mapPosition.getX();
            this.extraFactor = mapPosition.getZ();
            this.auxFactor = mapPosition.getYaw();
            this.factor = floatVal;
            this.secondaryFactor = floatVal2;
            this.altFactor = amount;
            this.instant = System.INSTANCE.now();
         }
      } else {
         this.factor = floatVal;
         this.secondaryFactor = floatVal2;
         this.altFactor = this.resolveFactor(floatVal3);
         this.fallbackFactor = floatVal;
         this.extraFactor = floatVal2;
         this.auxFactor = this.altFactor;
         this.enabled = true;
         this.instant = System.INSTANCE.now();
      }
   }

   public final String getDead() {
      if (this.fallbackEnabled) {
         return "Dead";
      } else if (DungeonBossPhaseTracker.INSTANCE.isSecondaryActive()) {
         return "Boss";
      } else {
         int idx = (int)(
            (this.factor - ((Number)DungeonMapCoordinateMapper.INSTANCE.getPair().getFirst()).floatValue()) / (float)(DungeonMapCoordinateMapper.INSTANCE.getCount() + 4)
         );
         int index = (int)(
            (this.secondaryFactor - ((Number)DungeonMapCoordinateMapper.INSTANCE.getPair().getSecond()).floatValue()) / (float)(DungeonMapCoordinateMapper.INSTANCE.getCount() + 4)
         );
         Object orNull = ArraysKt.getOrNull(DungeonScannerFeature.CannotRenameState.INSTANCE.getClientInterfaceArray(), idx * 2 + index * 22);
         if (orNull instanceof DungeonRoom) {
            RoomData data = (orNull instanceof DungeonRoom ? (DungeonRoom)orNull : null).getData();
            if (data != null) {
               String name = data.getName();
               if (name != null) {
                  return name;
               }
            }
         }

         return "Error";
      }
   }

   public final boolean isSecondaryEnabled() {
      return this.secondaryEnabled;
   }

   public final void setAltEnabled(Player player) {
      this.altEnabled = player.isModelPartShown(PlayerModelPart.HAT);
      this.altText = player.getStringUUID();
      this.secondaryEnabled = true;
      CoroutineUtils.launch(NebulaRuntime.getCLIENT_SCOPE(), new DungeonPlayer.AsyncTask(this, null));
   }

   public final PlayerSkin getSkin() {
      return this.skin;
   }

   public final boolean isEnabled() {
      return this.enabled;
   }

   public final DungeonPlayer.ArcherKind getEntry() {
      return this.entry;
   }

   public final void setFallbackText(String fallbackText2) {
      this.fallbackText = fallbackText2;
   }

   public final Integer getSecondaryCount() {
      return this.secondaryCount;
   }

   public final String getText() {
      return this.text;
   }

   public final DungeonPlayer.MapPosition resolveEnabled(int idx) {
      if (!this.enabled) {
         return new DungeonPlayer.MapPosition(this.factor, this.secondaryFactor, this.altFactor);
      } else if (idx <= 0) {
         return new DungeonPlayer.MapPosition(this.factor, this.secondaryFactor, this.altFactor);
      } else {
         float amount = (float)KotlinStdlib.durationInWholeMillis(KotlinStdlib.instantMinus(System.INSTANCE.now(), this.instant));
         float amount2 = RangesKt.coerceIn(amount / (float)idx, 0.0F, 1.0F);
         float amount3 = 1.0F - (1.0F - amount2) * (1.0F - amount2);
         return new DungeonPlayer.MapPosition(
            this.fallbackFactor + (this.factor - this.fallbackFactor) * amount3,
            this.extraFactor + (this.secondaryFactor - this.extraFactor) * amount3,
            this.resolveFactor(this.auxFactor + this.resolveFactor(this.auxFactor, this.altFactor) * amount3)
         );
      }
   }

   public final String getAltText() {
      return this.altText;
   }

   public DungeonPlayer(PlayerSkin skin2) {
      this.skin = skin2;
      this.text = "";
      this.symbol = 'f';
      this.instant = Instant.Companion.getDISTANT_PAST();
      this.secondaryText = "";
      this.altText = "";
      this.entry = DungeonPlayer.ArcherKind.EMPTY;
      this.fallbackText = "";
      this.items = new ArrayList();
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof DungeonPlayer)) {
         return false;
      } else {
         DungeonPlayer dungeonPlayer = (DungeonPlayer)other;
         return Objects.equals(this.skin, dungeonPlayer.skin);
      }
   }

   @Override
   public String toString() {
      return "DungeonPlayer(skin=" + this.skin + ")";
   }

   @Override
   public int hashCode() {
      return this.skin.hashCode();
   }

   public final boolean isFallbackEnabled() {
      return this.fallbackEnabled;
   }

   public final String getSecondaryText() {
      return this.secondaryText;
   }

   public final long getTimestamp() {
      return this.timestamp;
   }

   public final void setSymbol(char symbol2) {
      this.symbol = symbol2;
   }

   public final List getItems() {
      return this.items;
   }

   public final void setSkin(PlayerSkin skin2) {
      this.skin = skin2;
   }

   public final void setExtraEnabled(boolean extraEnabled2) {
      this.extraEnabled = extraEnabled2;
   }

   public final void setText(String text2) {
      this.text = text2;
   }

   private float resolveFactor(float floatVal) {
      return (floatVal % 360.0F + 360.0F) % 360.0F;
   }

   public final int getCount() {
      return this.count;
   }

   public final String getFallbackText() {
      return this.fallbackText;
   }

   public final void setCount(int count2) {
      this.count = count2;
   }

   private float resolveFactor(float floatVal, float floatVal2) {
      return (floatVal2 - floatVal + 540.0F) % 360.0F - 180.0F;
   }

   public static final class AsyncTask extends SuspendLambda implements Function2<Object, Object, Object> {
      public Object state;
      public Object secondaryState;
      public int label;
      public final DungeonPlayer this$0;

      public AsyncTask(DungeonPlayer this0, Continuation continuation) {
         super(2, continuation);
         this.this$0 = this0;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         Object coroutineSuspended = IntrinsicsKt.getCOROUTINE_SUSPENDED();
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               Integer intVal = DungeonTeamSummaryFormatter.INSTANCE.resolveEntryCache(this.this$0.getAltText());
               DungeonPlayer this0 = this.this$0;
               boolean flag = false;
               CompletableDeferred completableDeferred = KotlinReflectBridge.CompletableDeferredKt_CompletableDeferred$default(null, 1, null);
               NebulaRuntime.processCompletionCallbackPrimary(new DungeonPlayer.AsyncTask.Entry(completableDeferred, this0, intVal));
               Continuation continuation = this;
               this.state = SpillingKt.nullOutSpilledVariable(intVal);
               this.secondaryState = SpillingKt.nullOutSpilledVariable(completableDeferred);
               this.label = 1;
               if (completableDeferred.await(continuation) == coroutineSuspended) {
                  return coroutineSuspended;
               }
               break;
            case 1:
               boolean matched = false;
               CompletableDeferred secondaryState2 = (CompletableDeferred)this.secondaryState;
               Integer state2 = (Integer)this.state;
               ResultKt.throwOnFailure(obj);
               break;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }

         return Unit.INSTANCE;
      }

      @Override
      public final Continuation create(Object obj, Continuation continuation) {
         return new DungeonPlayer.AsyncTask(this.this$0, continuation);
      }

      public final Object invokeCoroutine(CoroutineScope scope, Continuation continuation) {
         return ((DungeonPlayer.AsyncTask)this.create(scope, continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj, Object obj2) {
         return this.invokeCoroutine((CoroutineScope)obj, (Continuation)obj2);
      }

      public static final class Entry implements Runnable {
         public final CompletableDeferred deferredResult;
         public final DungeonPlayer this$0;
         public final Integer count;

         public Entry(CompletableDeferred deferredResult2, DungeonPlayer this0, Integer count2) {
            this.deferredResult = deferredResult2;
            this.this$0 = this0;
            this.count = count2;
         }

         @Override
         public final void run() {
            CompletableDeferred deferredResult2 = this.deferredResult;
            this.this$0.setSecondaryCount(this.count);
            deferredResult2.complete(Unit.INSTANCE);
         }
      }
   }

   public static final class MapPosition {
      public final float x;
      public final float z;
      public final float yaw;

      public MapPosition(float x2, float z2, float yaw2) {
         this.x = x2;
         this.z = z2;
         this.yaw = yaw2;
      }

      public final float getX() {
         return this.x;
      }

      public final float getZ() {
         return this.z;
      }

      public final float getYaw() {
         return this.yaw;
      }

      @Override
      public String toString() {
         float yaw2 = this.yaw;
         float z2 = this.z;
         float x2 = this.x;
         return "MapPosition(x=" + x2 + ", z=" + z2 + ", yaw=" + yaw2 + ")";
      }

      @Override
      public int hashCode() {
         int idx = Float.hashCode(this.x);
         idx = idx * 31 + Float.hashCode(this.z);
         return idx * 31 + Float.hashCode(this.yaw);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof DungeonPlayer.MapPosition)) {
            return false;
         } else {
            DungeonPlayer.MapPosition mapPosition = (DungeonPlayer.MapPosition)other;
            if (Float.compare(this.x, mapPosition.x) != 0) {
               return false;
            } else {
               return !(Float.compare(this.z, mapPosition.z) != 0) && (Float.compare(this.yaw, mapPosition.yaw) == 0);
            }
         }
      }
   }

   public static enum ArcherKind {
      Archer(new Color(255, 170, 0), 2, 0),
      Berserk(new Color(170, 0, 0), 0, 1),
      Healer(new Color(255, 85, 255), 2, 2),
      Mage(new Color(85, 255, 255), 2, 3),
      Tank(new Color(0, 170, 0), 1, 3),
      EMPTY(Color.WHITE, 0, 0);

      public final Color color;
      public final int count;
      public final int secondaryCount;
      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

      public final Color getColor() {
         return this.color;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }

      private ArcherKind(Color color2, int count2, int secondaryCount2) {
         this.color = color2;
         this.count = count2;
         this.secondaryCount = secondaryCount2;
      }

      public final int getCount() {
         return this.count;
      }


      public static EnumEntries getEntries() {
         return ENTRIES;
      }
   }
}
