package zip.nebula.client.util.pathfinding.walk;

import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.math.MathKt;
import kotlin.ranges.RangesKt;

public final class WalkPathParkour {
      public final WalkPathModels.PrimaryMode stateValue;
      public final float factor;
      public final int count;
      public final int primaryCount;
      public final WalkPathModels.Mode primaryStateValue;
      public final boolean enabled;
      public final boolean primaryEnabled;
      public final boolean secondaryEnabled;
      public final int secondaryCount;
      public final WalkPathModels.PrimaryMode secondaryStateValue;
      public final boolean alternateEnabled;
      public final int alternateCount;
      public final boolean fallbackEnabled;
      public final boolean extendedEnabled;
      public final boolean internalEnabled;
      public final boolean directEnabled;
      public final boolean cachedEnabled;
      public final boolean resolvedEnabled;
      public final int fallbackCount;
      public final boolean checkedEnabled;
      public final int extendedCount;
      public final int internalCount;
      public final float primaryFactor;
      public final int directCount;
      public final boolean filteredEnabled;
      public final float secondaryFactor;

      public WalkPathParkour(
         WalkPathModels.PrimaryMode stateValue2,
         float factor2,
         int count2,
         int primaryCount2,
         WalkPathModels.Mode primaryStateValue2,
         boolean enabled2,
         boolean primaryEnabled2,
         boolean secondaryEnabled2,
         int secondaryCount2,
         WalkPathModels.PrimaryMode secondaryStateValue2,
         boolean alternateEnabled2,
         int alternateCount2,
         boolean fallbackEnabled2,
         boolean extendedEnabled2,
         boolean internalEnabled2,
         boolean directEnabled2,
         boolean cachedEnabled2,
         boolean resolvedEnabled2,
         int fallbackCount2,
         boolean checkedEnabled2,
         int extendedCount2,
         int internalCount2,
         float primaryFactor2,
         int directCount2,
         boolean filteredEnabled2,
         float secondaryFactor2
      ) {
         this.stateValue = stateValue2;
         this.factor = factor2;
         this.count = count2;
         this.primaryCount = primaryCount2;
         this.primaryStateValue = primaryStateValue2;
         this.enabled = enabled2;
         this.primaryEnabled = primaryEnabled2;
         this.secondaryEnabled = secondaryEnabled2;
         this.secondaryCount = secondaryCount2;
         this.secondaryStateValue = secondaryStateValue2;
         this.alternateEnabled = alternateEnabled2;
         this.alternateCount = alternateCount2;
         this.fallbackEnabled = fallbackEnabled2;
         this.extendedEnabled = extendedEnabled2;
         this.internalEnabled = internalEnabled2;
         this.directEnabled = directEnabled2;
         this.cachedEnabled = cachedEnabled2;
         this.resolvedEnabled = resolvedEnabled2;
         this.fallbackCount = fallbackCount2;
         this.checkedEnabled = checkedEnabled2;
         this.extendedCount = extendedCount2;
         this.internalCount = internalCount2;
         this.primaryFactor = primaryFactor2;
         this.directCount = directCount2;
         this.filteredEnabled = filteredEnabled2;
         this.secondaryFactor = secondaryFactor2;
      }

      public WalkPathParkour(
         WalkPathModels.PrimaryMode primaryMode,
         float floatVal,
         int idx,
         int primaryCount,
         WalkPathModels.Mode mode,
         boolean flag,
         boolean primaryEnabled,
         boolean secondaryEnabled,
         int secondaryCount,
         WalkPathModels.PrimaryMode primaryMode2,
         boolean alternateEnabled,
         int alternateCount,
         boolean fallbackEnabled,
         boolean extendedEnabled,
         boolean internalEnabled,
         boolean directEnabled,
         boolean cachedEnabled,
         boolean resolvedEnabled,
         int fallbackCount,
         boolean checkedEnabled,
         int extendedCount,
         int internalCount,
         float primaryFactor,
         int directCount,
         boolean filteredEnabled,
         float secondaryFactor,
         int defaultMask,
         DefaultConstructorMarker defaultMarker
      ) {
         if ((defaultMask & 1) != 0) {
            primaryMode = WalkPathModels.PrimaryMode.RUN;
         }

         if ((defaultMask & 2) != 0) {
            floatVal = 0.0F;
         }

         if ((defaultMask & 4) != 0) {
            idx = 2;
         }

         if ((defaultMask & 8) != 0) {
            primaryCount = -1;
         }

         if ((defaultMask & 16) != 0) {
            mode = WalkPathModels.Mode.TRACK;
         }

         if ((defaultMask & 32) != 0) {
            flag = false;
         }

         if ((defaultMask & 64) != 0) {
            primaryEnabled = false;
         }

         if ((defaultMask & 128) != 0) {
            secondaryEnabled = false;
         }

         if ((defaultMask & 256) != 0) {
            secondaryCount = -1;
         }

         if ((defaultMask & 512) != 0) {
            primaryMode2 = WalkPathModels.PrimaryMode.COAST;
         }

         if ((defaultMask & 1024) != 0) {
            alternateEnabled = false;
         }

         if ((defaultMask & 2048) != 0) {
            alternateCount = 0;
         }

         if ((defaultMask & 4096) != 0) {
            fallbackEnabled = false;
         }

         if ((defaultMask & 8192) != 0) {
            extendedEnabled = false;
         }

         if ((defaultMask & 16384) != 0) {
            internalEnabled = false;
         }

         if ((defaultMask & 32768) != 0) {
            directEnabled = false;
         }

         if ((defaultMask & 65536) != 0) {
            cachedEnabled = false;
         }

         if ((defaultMask & 131072) != 0) {
            resolvedEnabled = false;
         }

         if ((defaultMask & 262144) != 0) {
            fallbackCount = -1;
         }

         if ((defaultMask & 524288) != 0) {
            checkedEnabled = false;
         }

         if ((defaultMask & 1048576) != 0) {
            extendedCount = -1;
         }

         if ((defaultMask & 2097152) != 0) {
            internalCount = 0;
         }

         if ((defaultMask & 4194304) != 0) {
            primaryFactor = 0.0F;
         }

         if ((defaultMask & 8388608) != 0) {
            directCount = 0;
         }

         if ((defaultMask & 16777216) != 0) {
            filteredEnabled = false;
         }

         if ((defaultMask & 33554432) != 0) {
            secondaryFactor = 0.0F;
         }

         this(
            primaryMode,
            floatVal,
            idx,
            primaryCount,
            mode,
            flag,
            primaryEnabled,
            secondaryEnabled,
            secondaryCount,
            primaryMode2,
            alternateEnabled,
            alternateCount,
            fallbackEnabled,
            extendedEnabled,
            internalEnabled,
            directEnabled,
            cachedEnabled,
            resolvedEnabled,
            fallbackCount,
            checkedEnabled,
            extendedCount,
            internalCount,
            primaryFactor,
            directCount,
            filteredEnabled,
            secondaryFactor
         );
      }

      public final WalkPathModels.PrimaryMode getStateValue() {
         return this.stateValue;
      }

      public final float getFactor() {
         return this.factor;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }

      public final WalkPathModels.Mode getPrimaryStateValue() {
         return this.primaryStateValue;
      }

      public final boolean isEnabled() {
         return this.enabled;
      }

      public final boolean isPrimaryEnabled() {
         return this.primaryEnabled;
      }

      public final boolean isSecondaryEnabled() {
         return this.secondaryEnabled;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }

      public final boolean isAlternateEnabled() {
         return this.alternateEnabled;
      }

      public final boolean isFallbackEnabled() {
         return this.fallbackEnabled;
      }

      public final boolean isExtendedEnabled() {
         return this.extendedEnabled;
      }

      public final boolean isInternalEnabled() {
         return this.internalEnabled;
      }

      public final boolean isDirectEnabled() {
         return this.directEnabled;
      }

      public final boolean isCachedEnabled() {
         return this.cachedEnabled;
      }

      public final boolean isResolvedEnabled() {
         return this.resolvedEnabled;
      }

      public final int getFallbackCount() {
         return this.fallbackCount;
      }

      public final boolean isCheckedEnabled() {
         return this.checkedEnabled;
      }

      public final float getPrimaryFactor() {
         return this.primaryFactor;
      }

      public final int getDirectCount() {
         return this.directCount;
      }

      public final boolean isFilteredEnabled() {
         return this.filteredEnabled;
      }

      public final float getSecondaryFactor() {
         return this.secondaryFactor;
      }

      public final int getCountAlt() {
         return this.secondaryFactor != 0.0F ? 5 : 0;
      }

      public final String formatText() {
         StringBuilder sb = new StringBuilder();
         sb.append(this.stateValue);
         if (this.directEnabled) {
            sb.append(" hop");
         }

         if (this.resolvedEnabled) {
            sb.append(" parkour");
         }

         if (this.checkedEnabled) {
            sb.append(" flown");
         }

         if (this.directCount != 0) {
            sb.append(" turn ").append(this.directCount);
         }

         if (this.filteredEnabled) {
            sb.append(" hop run");
         }

         if (this.secondaryFactor != 0.0F) {
            sb.append(" view ").append(this.secondaryFactor);
         }

         if (this.extendedCount >= 0) {
            sb.append(" tap").append(this.internalCount).append('@').append(this.extendedCount);
         }

         if (this.fallbackCount >= 0) {
            sb.append(" climb lift ").append(this.fallbackCount);
         }

         if (this.primaryFactor != 0.0F) {
            sb.append(" air ").append(this.primaryFactor);
         }

         if (this.primaryCount >= 0) {
            sb.append(" jump@").append(this.primaryCount);
         }

         if (this.internalEnabled) {
            sb.append(" held");
         }

         if (this.secondaryCount >= 0) {
            sb.append(' ').append(this.secondaryStateValue).append('@').append(this.secondaryCount);
         }

         if (this.alternateCount > 0) {
            sb.append(" steer ").append(this.factor);
         }

         if (this.secondaryEnabled) {
            sb.append(" settle");
         }

         if (this.alternateEnabled) {
            sb.append(" crouch");
         }

         if (this.extendedEnabled) {
            sb.append(" carry");
         }

         if (this.fallbackEnabled) {
            sb.append(" touchdown");
         }

         if (this.cachedEnabled) {
            sb.append(" letGo");
         }

         return sb.toString();
      }

      public final boolean isState() {
         return this.primaryCount >= 0 || this.directEnabled || this.fallbackEnabled || this.fallbackCount >= 0;
      }

      public final WalkPathModels.PrimaryMode resolveCount(int idx) {
         int secondaryCount2 = this.secondaryCount;
         return (!(0 <= secondaryCount2) || (secondaryCount2 > idx)) || this.primaryCount >= 0 && idx >= this.primaryCount ? this.stateValue : this.secondaryStateValue;
      }

      public final int resolveCountPrimary(int idx) {
         return this.extendedCount < 0
            ? 0
            : (
               idx == this.extendedCount
                  ? MathKt.getSign(this.internalCount)
                  : (idx == this.extendedCount + 1 && Math.abs(this.internalCount) == 2 ? -MathKt.getSign(this.internalCount) : 0)
            );
      }

      public final float resolveFactor(int idx) {
         return idx < this.alternateCount ? this.factor : 0.0F;
      }

      public final boolean isCount(int idx) {
         return this.directEnabled && idx < 20;
      }

      public final WalkPathParkour getState() {
         WalkPathParkour parkour = copyWithDefaults(
            this,
            null,
            0.0F,
            0,
            RangesKt.coerceAtLeast(this.primaryCount - 1, -1),
            null,
            false,
            false,
            false,
            0,
            null,
            false,
            RangesKt.coerceAtLeast(this.alternateCount - 1, 0),
            false,
            false,
            false,
            false,
            false,
            false,
            this.fallbackCount > 0 ? this.fallbackCount - 1 : this.fallbackCount,
            false,
            this.extendedCount == 0 && Math.abs(this.internalCount) == 2 ? 0 : RangesKt.coerceAtLeast(this.extendedCount - 1, -1),
            this.extendedCount == 0 ? (Math.abs(this.internalCount) == 2 ? -MathKt.getSign(this.internalCount) : 0) : this.internalCount,
            0.0F,
            0,
            false,
            0.0F,
            63698935,
            null
         );
         WalkPathParkour parkour2 = parkour.alternateCount == 0
            ? copyWithDefaults(
               parkour,
               null,
               0.0F,
               0,
               0,
               null,
               false,
               false,
               false,
               0,
               null,
               false,
               0,
               false,
               false,
               false,
               false,
               false,
               false,
               0,
               false,
               0,
               0,
               0.0F,
               0,
               false,
               0.0F,
               67108861,
               null
            )
            : parkour;
         return this.secondaryCount < 0
            ? parkour2
            : (
               this.primaryCount >= 0 && this.secondaryCount <= this.primaryCount
                  ? (
                     this.primaryCount == 0
                        ? copyWithDefaults(
                           parkour2,
                           null,
                           0.0F,
                           0,
                           0,
                           null,
                           false,
                           false,
                           false,
                           -1,
                           WalkPathModels.PrimaryMode.COAST,
                           false,
                           0,
                           false,
                           false,
                           false,
                           false,
                           false,
                           false,
                           0,
                           false,
                           0,
                           0,
                           0.0F,
                           0,
                           false,
                           0.0F,
                           67108095,
                           null
                        )
                        : copyWithDefaults(
                           parkour2,
                           null,
                           0.0F,
                           0,
                           0,
                           null,
                           false,
                           false,
                           false,
                           RangesKt.coerceAtLeast(this.secondaryCount - 1, 0),
                           null,
                           false,
                           0,
                           false,
                           false,
                           false,
                           false,
                           false,
                           false,
                           0,
                           false,
                           0,
                           0,
                           0.0F,
                           0,
                           false,
                           0.0F,
                           67108607,
                           null
                        )
                  )
                  : (
                     this.secondaryCount <= 1
                        ? copyWithDefaults(
                           parkour2,
                           this.secondaryStateValue,
                           0.0F,
                           0,
                           0,
                           null,
                           false,
                           false,
                           false,
                           -1,
                           WalkPathModels.PrimaryMode.COAST,
                           false,
                           0,
                           false,
                           false,
                           false,
                           false,
                           false,
                           false,
                           0,
                           false,
                           0,
                           0,
                           0.0F,
                           0,
                           false,
                           0.0F,
                           67108094,
                           null
                        )
                        : copyWithDefaults(
                           parkour2,
                           null,
                           0.0F,
                           0,
                           0,
                           null,
                           false,
                           false,
                           false,
                           this.secondaryCount - 1,
                           null,
                           false,
                           0,
                           false,
                           false,
                           false,
                           false,
                           false,
                           false,
                           0,
                           false,
                           0,
                           0,
                           0.0F,
                           0,
                           false,
                           0.0F,
                           67108607,
                           null
                        )
                  )
            );
      }

      public final WalkPathParkour createTarget(
         WalkPathModels.PrimaryMode primaryMode,
         float floatVal,
         int idx,
         int index,
         WalkPathModels.Mode mode,
         boolean flag,
         boolean enabled,
         boolean nextEnabled,
         int nextIndex,
         WalkPathModels.PrimaryMode primaryMode2,
         boolean altEnabled,
         int altIndex,
         boolean prevEnabled,
         boolean targetEnabled,
         boolean currentEnabled,
         boolean fallbackEnabled,
         boolean extraEnabled,
         boolean outerEnabled,
         int prevIndex,
         boolean innerEnabled,
         int targetIndex,
         int currentIndex,
         float factor,
         int fallbackIndex,
         boolean firstEnabled,
         float nextFactor
      ) {
         return new WalkPathParkour(
            primaryMode,
            floatVal,
            idx,
            index,
            mode,
            flag,
            enabled,
            nextEnabled,
            nextIndex,
            primaryMode2,
            altEnabled,
            altIndex,
            prevEnabled,
            targetEnabled,
            currentEnabled,
            fallbackEnabled,
            extraEnabled,
            outerEnabled,
            prevIndex,
            innerEnabled,
            targetIndex,
            currentIndex,
            factor,
            fallbackIndex,
            firstEnabled,
            nextFactor
         );
      }

      public static WalkPathParkour copyWithDefaults(
         WalkPathParkour parkour,
         WalkPathModels.PrimaryMode primaryMode,
         float floatVal,
         int idx,
         int primaryCount,
         WalkPathModels.Mode mode,
         boolean flag,
         boolean primaryEnabled,
         boolean secondaryEnabled,
         int secondaryCount,
         WalkPathModels.PrimaryMode primaryMode2,
         boolean alternateEnabled,
         int alternateCount,
         boolean fallbackEnabled,
         boolean extendedEnabled,
         boolean internalEnabled,
         boolean directEnabled,
         boolean cachedEnabled,
         boolean resolvedEnabled,
         int fallbackCount,
         boolean checkedEnabled,
         int extendedCount,
         int internalCount,
         float primaryFactor,
         int directCount,
         boolean filteredEnabled,
         float secondaryFactor,
         int defaultMask,
         Object obj
      ) {
         if ((defaultMask & 1) != 0) {
            primaryMode = parkour.stateValue;
         }

         if ((defaultMask & 2) != 0) {
            floatVal = parkour.factor;
         }

         if ((defaultMask & 4) != 0) {
            idx = parkour.count;
         }

         if ((defaultMask & 8) != 0) {
            primaryCount = parkour.primaryCount;
         }

         if ((defaultMask & 16) != 0) {
            mode = parkour.primaryStateValue;
         }

         if ((defaultMask & 32) != 0) {
            flag = parkour.enabled;
         }

         if ((defaultMask & 64) != 0) {
            primaryEnabled = parkour.primaryEnabled;
         }

         if ((defaultMask & 128) != 0) {
            secondaryEnabled = parkour.secondaryEnabled;
         }

         if ((defaultMask & 256) != 0) {
            secondaryCount = parkour.secondaryCount;
         }

         if ((defaultMask & 512) != 0) {
            primaryMode2 = parkour.secondaryStateValue;
         }

         if ((defaultMask & 1024) != 0) {
            alternateEnabled = parkour.alternateEnabled;
         }

         if ((defaultMask & 2048) != 0) {
            alternateCount = parkour.alternateCount;
         }

         if ((defaultMask & 4096) != 0) {
            fallbackEnabled = parkour.fallbackEnabled;
         }

         if ((defaultMask & 8192) != 0) {
            extendedEnabled = parkour.extendedEnabled;
         }

         if ((defaultMask & 16384) != 0) {
            internalEnabled = parkour.internalEnabled;
         }

         if ((defaultMask & 32768) != 0) {
            directEnabled = parkour.directEnabled;
         }

         if ((defaultMask & 65536) != 0) {
            cachedEnabled = parkour.cachedEnabled;
         }

         if ((defaultMask & 131072) != 0) {
            resolvedEnabled = parkour.resolvedEnabled;
         }

         if ((defaultMask & 262144) != 0) {
            fallbackCount = parkour.fallbackCount;
         }

         if ((defaultMask & 524288) != 0) {
            checkedEnabled = parkour.checkedEnabled;
         }

         if ((defaultMask & 1048576) != 0) {
            extendedCount = parkour.extendedCount;
         }

         if ((defaultMask & 2097152) != 0) {
            internalCount = parkour.internalCount;
         }

         if ((defaultMask & 4194304) != 0) {
            primaryFactor = parkour.primaryFactor;
         }

         if ((defaultMask & 8388608) != 0) {
            directCount = parkour.directCount;
         }

         if ((defaultMask & 16777216) != 0) {
            filteredEnabled = parkour.filteredEnabled;
         }

         if ((defaultMask & 33554432) != 0) {
            secondaryFactor = parkour.secondaryFactor;
         }

         return parkour.createTarget(
            primaryMode,
            floatVal,
            idx,
            primaryCount,
            mode,
            flag,
            primaryEnabled,
            secondaryEnabled,
            secondaryCount,
            primaryMode2,
            alternateEnabled,
            alternateCount,
            fallbackEnabled,
            extendedEnabled,
            internalEnabled,
            directEnabled,
            cachedEnabled,
            resolvedEnabled,
            fallbackCount,
            checkedEnabled,
            extendedCount,
            internalCount,
            primaryFactor,
            directCount,
            filteredEnabled,
            secondaryFactor
         );
      }

      @Override
      public String toString() {
         float secondaryFactor2 = this.secondaryFactor;
         boolean filteredEnabled2 = this.filteredEnabled;
         int directCount2 = this.directCount;
         float primaryFactor2 = this.primaryFactor;
         int internalCount2 = this.internalCount;
         int extendedCount2 = this.extendedCount;
         boolean checkedEnabled2 = this.checkedEnabled;
         int fallbackCount2 = this.fallbackCount;
         boolean resolvedEnabled2 = this.resolvedEnabled;
         boolean cachedEnabled2 = this.cachedEnabled;
         boolean directEnabled2 = this.directEnabled;
         boolean internalEnabled2 = this.internalEnabled;
         boolean extendedEnabled2 = this.extendedEnabled;
         boolean fallbackEnabled2 = this.fallbackEnabled;
         int alternateCount2 = this.alternateCount;
         boolean alternateEnabled2 = this.alternateEnabled;
         WalkPathModels.PrimaryMode secondaryStateValue2 = this.secondaryStateValue;
         int secondaryCount2 = this.secondaryCount;
         boolean secondaryEnabled2 = this.secondaryEnabled;
         boolean primaryEnabled2 = this.primaryEnabled;
         boolean enabled2 = this.enabled;
         WalkPathModels.Mode primaryStateValue2 = this.primaryStateValue;
         int primaryCount2 = this.primaryCount;
         int count2 = this.count;
         float factor2 = this.factor;
         WalkPathModels.PrimaryMode stateValue2 = this.stateValue;
         return "Policy(pace="
            + stateValue2
            + ", steering="
            + factor2
            + ", vertical="
            + count2
            + ", jumpAt="
            + primaryCount2
            + ", swimDrive="
            + primaryStateValue2
            + ", holdSwimPitch="
            + enabled2
            + ", directSwimTarget="
            + primaryEnabled2
            + ", settle="
            + secondaryEnabled2
            + ", slowAt="
            + secondaryCount2
            + ", slowPace="
            + secondaryStateValue2
            + ", crouch="
            + alternateEnabled2
            + ", steerTicks="
            + alternateCount2
            + ", jumpOnTouchdown="
            + fallbackEnabled2
            + ", carry="
            + extendedEnabled2
            + ", holdTakeoff="
            + internalEnabled2
            + ", hop="
            + directEnabled2
            + ", letGo="
            + cachedEnabled2
            + ", parkour="
            + resolvedEnabled2
            + ", climbLift="
            + fallbackCount2
            + ", flown="
            + checkedEnabled2
            + ", tapAt="
            + extendedCount2
            + ", tap="
            + internalCount2
            + ", airSteer="
            + primaryFactor2
            + ", turnShift="
            + directCount2
            + ", hopRun="
            + filteredEnabled2
            + ", hopYaw="
            + secondaryFactor2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.stateValue.hashCode();
         idx = idx * 31 + Float.hashCode(this.factor);
         idx = idx * 31 + Integer.hashCode(this.count);
         idx = idx * 31 + Integer.hashCode(this.primaryCount);
         idx = idx * 31 + this.primaryStateValue.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.enabled);
         idx = idx * 31 + Boolean.hashCode(this.primaryEnabled);
         idx = idx * 31 + Boolean.hashCode(this.secondaryEnabled);
         idx = idx * 31 + Integer.hashCode(this.secondaryCount);
         idx = idx * 31 + this.secondaryStateValue.hashCode();
         idx = idx * 31 + Boolean.hashCode(this.alternateEnabled);
         idx = idx * 31 + Integer.hashCode(this.alternateCount);
         idx = idx * 31 + Boolean.hashCode(this.fallbackEnabled);
         idx = idx * 31 + Boolean.hashCode(this.extendedEnabled);
         idx = idx * 31 + Boolean.hashCode(this.internalEnabled);
         idx = idx * 31 + Boolean.hashCode(this.directEnabled);
         idx = idx * 31 + Boolean.hashCode(this.cachedEnabled);
         idx = idx * 31 + Boolean.hashCode(this.resolvedEnabled);
         idx = idx * 31 + Integer.hashCode(this.fallbackCount);
         idx = idx * 31 + Boolean.hashCode(this.checkedEnabled);
         idx = idx * 31 + Integer.hashCode(this.extendedCount);
         idx = idx * 31 + Integer.hashCode(this.internalCount);
         idx = idx * 31 + Float.hashCode(this.primaryFactor);
         idx = idx * 31 + Integer.hashCode(this.directCount);
         idx = idx * 31 + Boolean.hashCode(this.filteredEnabled);
         return idx * 31 + Float.hashCode(this.secondaryFactor);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WalkPathParkour)) {
            return false;
         } else {
            WalkPathParkour parkour = (WalkPathParkour)other;
            if (this.stateValue != parkour.stateValue) {
               return false;
            } else if (Float.compare(this.factor, parkour.factor) != 0) {
               return false;
            } else if (this.count != parkour.count) {
               return false;
            } else if (this.primaryCount != parkour.primaryCount) {
               return false;
            } else if (this.primaryStateValue != parkour.primaryStateValue) {
               return false;
            } else if (this.enabled != parkour.enabled) {
               return false;
            } else if (this.primaryEnabled != parkour.primaryEnabled) {
               return false;
            } else if (this.secondaryEnabled != parkour.secondaryEnabled) {
               return false;
            } else if (this.secondaryCount != parkour.secondaryCount) {
               return false;
            } else if (this.secondaryStateValue != parkour.secondaryStateValue) {
               return false;
            } else if (this.alternateEnabled != parkour.alternateEnabled) {
               return false;
            } else if (this.alternateCount != parkour.alternateCount) {
               return false;
            } else if (this.fallbackEnabled != parkour.fallbackEnabled) {
               return false;
            } else if (this.extendedEnabled != parkour.extendedEnabled) {
               return false;
            } else if (this.internalEnabled != parkour.internalEnabled) {
               return false;
            } else if (this.directEnabled != parkour.directEnabled) {
               return false;
            } else if (this.cachedEnabled != parkour.cachedEnabled) {
               return false;
            } else if (this.resolvedEnabled != parkour.resolvedEnabled) {
               return false;
            } else if (this.fallbackCount != parkour.fallbackCount) {
               return false;
            } else if (this.checkedEnabled != parkour.checkedEnabled) {
               return false;
            } else if (this.extendedCount != parkour.extendedCount) {
               return false;
            } else if (this.internalCount != parkour.internalCount) {
               return false;
            } else if (Float.compare(this.primaryFactor, parkour.primaryFactor) != 0) {
               return false;
            } else if (this.directCount != parkour.directCount) {
               return false;
            } else {
               return !(this.filteredEnabled != parkour.filteredEnabled) && (Float.compare(this.secondaryFactor, parkour.secondaryFactor) == 0);
            }
         }
      }

      public WalkPathParkour() {
         this(
            null,
            0.0F,
            0,
            0,
            null,
            false,
            false,
            false,
            0,
            null,
            false,
            0,
            false,
            false,
            false,
            false,
            false,
            false,
            0,
            false,
            0,
            0,
            0.0F,
            0,
            false,
            0.0F,
            67108863,
            null
         );
      }
   
      public WalkPathParkour(WalkPathModels.PrimaryMode primaryMode) {
         this(primaryMode, 0.0F, 0, 0, (WalkPathModels.Mode) null, false, false, false, 0, (WalkPathModels.PrimaryMode) null, false, 0, false, false, false, false, false, false, 0, false, 0, 0, 0.0F, 0, false, 0.0F, 67108862, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(WalkPathModels.PrimaryMode primaryMode, boolean flag) {
         this(primaryMode, 0.0F, 0, 0, (WalkPathModels.Mode) null, false, false, flag, 0, (WalkPathModels.PrimaryMode) null, false, 0, false, false, false, false, false, false, 0, false, 0, 0, 0.0F, 0, false, 0.0F, 67108734, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(WalkPathModels.PrimaryMode primaryMode, int idx) {
         this(primaryMode, 0.0F, 0, 0, (WalkPathModels.Mode) null, false, false, false, idx, (WalkPathModels.PrimaryMode) null, false, 0, false, false, false, false, false, false, 0, false, 0, 0, 0.0F, 0, false, 0.0F, 67108606, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(int idx, boolean flag, boolean enabled) {
         this((WalkPathModels.PrimaryMode) null, 0.0F, 0, idx, (WalkPathModels.Mode) null, false, false, false, 0, (WalkPathModels.PrimaryMode) null, false, 0, false, false, false, false, false, flag, 0, enabled, 0, 0, 0.0F, 0, false, 0.0F, 66453495, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(int idx, boolean flag, boolean enabled, int primaryCount) {
         this((WalkPathModels.PrimaryMode) null, 0.0F, 0, idx, (WalkPathModels.Mode) null, false, false, false, 0, (WalkPathModels.PrimaryMode) null, false, 0, false, false, false, false, false, flag, 0, enabled, 0, 0, 0.0F, primaryCount, false, 0.0F, 58064887, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(int idx) {
         this((WalkPathModels.PrimaryMode) null, 0.0F, 0, idx, (WalkPathModels.Mode) null, false, false, false, 0, (WalkPathModels.PrimaryMode) null, false, 0, false, false, false, false, false, false, 0, false, 0, 0, 0.0F, 0, false, 0.0F, 67108855, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(int idx, int index) {
         this((WalkPathModels.PrimaryMode) null, 0.0F, 0, idx, (WalkPathModels.Mode) null, false, false, false, index, (WalkPathModels.PrimaryMode) null, false, 0, false, false, false, false, false, false, 0, false, 0, 0, 0.0F, 0, false, 0.0F, 67108599, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(int idx, boolean flag) {
         this((WalkPathModels.PrimaryMode) null, 0.0F, 0, idx, (WalkPathModels.Mode) null, false, false, false, 0, (WalkPathModels.PrimaryMode) null, false, 0, false, false, flag, false, false, false, 0, false, 0, 0, 0.0F, 0, false, 0.0F, 67092471, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(float floatVal, int idx, int count) {
         this((WalkPathModels.PrimaryMode) null, floatVal, 0, idx, (WalkPathModels.Mode) null, false, false, false, 0, (WalkPathModels.PrimaryMode) null, false, count, false, false, false, false, false, false, 0, false, 0, 0, 0.0F, 0, false, 0.0F, 67106805, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(boolean flag) {
         this((WalkPathModels.PrimaryMode) null, 0.0F, 0, 0, (WalkPathModels.Mode) null, false, false, false, 0, (WalkPathModels.PrimaryMode) null, false, 0, flag, false, false, false, false, false, 0, false, 0, 0, 0.0F, 0, false, 0.0F, 67104767, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(float floatVal, boolean flag, int idx, float factor) {
         this((WalkPathModels.PrimaryMode) null, floatVal, 0, 0, (WalkPathModels.Mode) null, false, false, false, 0, (WalkPathModels.PrimaryMode) null, false, 0, false, false, false, false, false, flag, idx, false, 0, 0, factor, 0, false, 0.0F, 62521341, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(WalkPathModels.PrimaryMode primaryMode, WalkPathModels.Mode mode) {
         this(primaryMode, 0.0F, 0, 0, mode, false, false, false, 0, (WalkPathModels.PrimaryMode) null, false, 0, false, false, false, false, false, false, 0, false, 0, 0, 0.0F, 0, false, 0.0F, 67108846, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(WalkPathModels.PrimaryMode primaryMode, int idx, boolean flag) {
         this(primaryMode, 0.0F, idx, 0, (WalkPathModels.Mode) null, false, false, false, 0, (WalkPathModels.PrimaryMode) null, false, 0, flag, false, false, false, false, false, 0, false, 0, 0, 0.0F, 0, false, 0.0F, 67104762, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(float floatVal, int idx) {
         this((WalkPathModels.PrimaryMode) null, floatVal, 0, 0, (WalkPathModels.Mode) null, false, false, false, 0, (WalkPathModels.PrimaryMode) null, false, idx, false, false, false, false, false, false, 0, false, 0, 0, 0.0F, 0, false, 0.0F, 67106813, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(int idx, WalkPathModels.PrimaryMode primaryMode) {
         this((WalkPathModels.PrimaryMode) null, 0.0F, 0, 0, (WalkPathModels.Mode) null, false, false, false, idx, primaryMode, false, 0, false, false, false, false, false, false, 0, false, 0, 0, 0.0F, 0, false, 0.0F, 67108095, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(int idx, boolean flag, boolean enabled, int primaryCount, int index) {
         this((WalkPathModels.PrimaryMode) null, 0.0F, 0, idx, (WalkPathModels.Mode) null, false, false, false, 0, (WalkPathModels.PrimaryMode) null, false, 0, false, false, false, false, false, flag, 0, enabled, primaryCount, index, 0.0F, 0, false, 0.0F, 63307767, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }

      public WalkPathParkour(boolean flag, boolean enabled, int idx, boolean nextEnabled, float floatVal) {
         this((WalkPathModels.PrimaryMode) null, 0.0F, 0, 0, (WalkPathModels.Mode) null, false, false, false, 0, (WalkPathModels.PrimaryMode) null, false, 0, false, false, false, false, false, flag, 0, enabled, 0, 0, 0.0F, idx, nextEnabled, floatVal, 7733247, (kotlin.jvm.internal.DefaultConstructorMarker) null);
      }
}
