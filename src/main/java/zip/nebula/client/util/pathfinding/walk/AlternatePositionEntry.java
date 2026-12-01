package zip.nebula.client.util.pathfinding.walk;

import java.util.ArrayList;
import java.util.List;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.util.pathfinding.physics.MovementInputDriver;
import zip.nebula.client.util.pathfinding.physics.PathLookController;
import zip.nebula.client.util.pathfinding.physics.PlayerPhysicsSimulator;

public final class AlternatePositionEntry {
      public final WalkPathParkour nestedState;
      public final int count;
      public final int primaryCount;
      public final int secondaryCount;
      public PlayerPhysicsSimulator position;
      public MovementInputDriver movementDriver;
      public PathLookController clientClass;
      public final WalkPathModels.ExtendedStateData stateValue;
      public List items;
      public int alternateCount;
      public boolean enabled;
      public final Vec3 primaryPosition;
      public final Vec3 secondaryPosition;
      public final float factor;
      public final float primaryFactor;
      public final boolean primaryEnabled;
      public final Pose pose;
      public final boolean secondaryEnabled;
      public final boolean alternateEnabled;
      public final PlayerPhysicsSimulator.ClientState primaryNestedState;
      public final double distance;
      public int fallbackCount;
      public int extendedCount;
      public double primaryDistance;
      public boolean fallbackEnabled;
      public final boolean extendedEnabled;
      public Vec3 alternatePosition;
      public double secondaryDistance;
      public Vec3 fallbackPosition;
      public boolean internalEnabled;
      public boolean directEnabled;
      public WalkPathExecutor.Controls primaryStateValue;
      public Integer index;
      public boolean cachedEnabled;
      public Integer primaryIndex;
      public Double value;
      public Integer secondaryIndex;
      public Integer alternateIndex;
      public Integer fallbackIndex;
      public Integer extendedIndex;
      public Integer internalIndex;
      public boolean resolvedEnabled;
      public int internalCount;
      public Integer directIndex;
      public Double primaryValue;
      public Double secondaryValue;
      public boolean checkedEnabled;
      public int directCount;
      public int cachedCount;
      public Integer cachedIndex;
      public boolean filteredEnabled;
      public final ArrayList entries;
      public WalkPathCandidate secondaryStateValue;
      public String text;
      public final WalkPathExecutor this$0;

      public AlternatePositionEntry(WalkPathExecutor this0, WalkPathParkour nestedState2, int count2, int primaryCount2, int secondaryCount2) {
         this.this$0 = this0;
         this.nestedState = nestedState2;
         this.count = count2;
         this.primaryCount = primaryCount2;
         this.secondaryCount = secondaryCount2;
         this.position = WalkPathExecutor.accessWalkConfig(this.this$0).getSimPlayerState().getPositionPrimary();
         this.movementDriver = this.this$0.getMovementDriver().getMovementDriver();
         this.clientClass = PathLookController.copyWithDefaults(WalkPathExecutor.accessAlternateClientClass(this.this$0), null, null, null, null, 15, null);
         this.stateValue = WalkPathExecutor.resolveWalkPathExecutorSecondary(this.this$0, this.nestedState);
         this.items = this.stateValue != null ? this.stateValue.getItems() : null;
         this.primaryPosition = this.position.getPosition();
         this.secondaryPosition = this.position.getSecondaryPosition();
         this.factor = this.position.getFactorAlt();
         this.primaryFactor = this.position.getPrimaryFactor();
         this.primaryEnabled = this.position.isEnabled();
         this.pose = this.position.getPose();
         this.secondaryEnabled = this.position.isDirectEnabled();
         this.alternateEnabled = this.position.isInternalEnabled();
         this.primaryNestedState = this.position.createTarget();
         this.distance = WalkPathExecutor.accessSecondaryClientClass(this.this$0).remainingDistanceFrom(this.primaryPosition, this.count);
         this.fallbackCount = this.count;
         this.fallbackEnabled = !this.position.isEnabled() && !this.position.isStatePrimary() && !this.position.isStateAlternate();
         this.extendedEnabled = this.fallbackEnabled;
         this.primaryStateValue = this.this$0.getStateValue();
         Double value2;
         if (this.extendedEnabled) {
            value2 = WalkPathExecutor.accessValue(this.this$0);
            value2 = value2 != null ? value2 : this.primaryPosition.y + this.position.getDistanceAlt();
         } else {
            value2 = null;
         }

         this.primaryValue = value2;
         if (this.extendedEnabled) {
            value2 = WalkPathExecutor.accessPrimaryValue(this.this$0);
            double value3 = value2 != null ? value2 : this.primaryPosition.y;
            double y = this.primaryPosition.y;
            value2 = Math.max(value3, y);
         } else {
            value2 = null;
         }

         this.secondaryValue = value2;
         this.directCount = -1;
         this.cachedCount = this.count;
         this.filteredEnabled = WalkPathExecutor.accessDirectEnabled(this.this$0);
         this.entries = new ArrayList();
         WalkPathExecutor.accessEntries(this.this$0).add(this);
      }

      public AlternatePositionEntry(WalkPathExecutor walkPathExecutor, WalkPathParkour parkour, int idx, int index, int nextIndex, int defaultMask, DefaultConstructorMarker defaultMarker) {
         if ((defaultMask & 8) != 0) {
            nextIndex = index;
         }

         this(walkPathExecutor, parkour, idx, index, nextIndex);
      }

      public final WalkPathParkour getNestedState() {
         return this.nestedState;
      }

      public final int getCount() {
         return this.count;
      }

      public final int getPrimaryCount() {
         return this.primaryCount;
      }

      public final int getSecondaryCount() {
         return this.secondaryCount;
      }

      public final PlayerPhysicsSimulator getPosition() {
         return this.position;
      }

      public final void setPosition(PlayerPhysicsSimulator position2) {
         this.position = position2;
      }

      public final MovementInputDriver getMovementDriver() {
         return this.movementDriver;
      }

      public final void setMovementDriver(MovementInputDriver movementDriver2) {
         this.movementDriver = movementDriver2;
      }

      public final PathLookController getClientClass() {
         return this.clientClass;
      }

      public final void setClientClass(PathLookController clientClass2) {
         this.clientClass = clientClass2;
      }

      public final WalkPathModels.ExtendedStateData getStateValue() {
         return this.stateValue;
      }

      public final List getItems() {
         return this.items;
      }

      public final int getAlternateCount() {
         return this.alternateCount;
      }

      public final void setAlternateCount(int alternateCount2) {
         this.alternateCount = alternateCount2;
      }

      public final void setEnabled(boolean enabled2) {
         this.enabled = enabled2;
      }

      public final Vec3 getPrimaryPosition() {
         return this.primaryPosition;
      }

      public final float getPrimaryFactor() {
         return this.primaryFactor;
      }

      public final boolean isPrimaryEnabled() {
         return this.primaryEnabled;
      }

      public final double getDistance() {
         return this.distance;
      }

      public final int getFallbackCount() {
         return this.fallbackCount;
      }

      public final void setFallbackCount(int fallbackCount2) {
         this.fallbackCount = fallbackCount2;
      }

      public final int getExtendedCount() {
         return this.extendedCount;
      }

      public final void setExtendedCount(int extendedCount2) {
         this.extendedCount = extendedCount2;
      }

      public final double getPrimaryDistance() {
         return this.primaryDistance;
      }

      public final void setPrimaryDistance(double primaryDistance2) {
         this.primaryDistance = primaryDistance2;
      }

      public final boolean isFallbackEnabled() {
         return this.fallbackEnabled;
      }

      public final void setFallbackEnabled(boolean fallbackEnabled2) {
         this.fallbackEnabled = fallbackEnabled2;
      }

      public final boolean isExtendedEnabled() {
         return this.extendedEnabled;
      }

      public final Vec3 getAlternatePosition() {
         return this.alternatePosition;
      }

      public final void setAlternatePosition(Vec3 alternatePosition2) {
         this.alternatePosition = alternatePosition2;
      }

      public final double getSecondaryDistance() {
         return this.secondaryDistance;
      }

      public final void setSecondaryDistance(double secondaryDistance2) {
         this.secondaryDistance = secondaryDistance2;
      }

      public final Vec3 getFallbackPosition() {
         return this.fallbackPosition;
      }

      public final void setFallbackPosition(Vec3 fallbackPosition2) {
         this.fallbackPosition = fallbackPosition2;
      }

      public final boolean isInternalEnabled() {
         return this.internalEnabled;
      }

      public final void setInternalEnabled(boolean internalEnabled2) {
         this.internalEnabled = internalEnabled2;
      }

      public final boolean isDirectEnabled() {
         return this.directEnabled;
      }

      public final void setDirectEnabled(boolean directEnabled2) {
         this.directEnabled = directEnabled2;
      }

      public final WalkPathExecutor.Controls getPrimaryStateValue() {
         return this.primaryStateValue;
      }

      public final void setPrimaryStateValue(WalkPathExecutor.Controls primaryStateValue2) {
         this.primaryStateValue = primaryStateValue2;
      }

      public final Integer getIndex() {
         return this.index;
      }

      public final void setIndex(Integer index2) {
         this.index = index2;
      }

      public final boolean isCachedEnabled() {
         return this.cachedEnabled;
      }

      public final void setCachedEnabled(boolean cachedEnabled2) {
         this.cachedEnabled = cachedEnabled2;
      }

      public final Integer getPrimaryIndex() {
         return this.primaryIndex;
      }

      public final void setPrimaryIndex(Integer primaryIndex2) {
         this.primaryIndex = primaryIndex2;
      }

      public final Double getValue() {
         return this.value;
      }

      public final void setValue(Double value2) {
         this.value = value2;
      }

      public final Integer getSecondaryIndex() {
         return this.secondaryIndex;
      }

      public final void setSecondaryIndex(Integer secondaryIndex2) {
         this.secondaryIndex = secondaryIndex2;
      }

      public final Integer getAlternateIndex() {
         return this.alternateIndex;
      }

      public final void setAlternateIndex(Integer alternateIndex2) {
         this.alternateIndex = alternateIndex2;
      }

      public final Integer getFallbackIndex() {
         return this.fallbackIndex;
      }

      public final void setFallbackIndex(Integer fallbackIndex2) {
         this.fallbackIndex = fallbackIndex2;
      }

      public final Integer getExtendedIndex() {
         return this.extendedIndex;
      }

      public final void setExtendedIndex(Integer extendedIndex2) {
         this.extendedIndex = extendedIndex2;
      }

      public final Integer getInternalIndex() {
         return this.internalIndex;
      }

      public final void setInternalIndex(Integer internalIndex2) {
         this.internalIndex = internalIndex2;
      }

      public final boolean isResolvedEnabled() {
         return this.resolvedEnabled;
      }

      public final void setResolvedEnabled(boolean resolvedEnabled2) {
         this.resolvedEnabled = resolvedEnabled2;
      }

      public final int getInternalCount() {
         return this.internalCount;
      }

      public final void setInternalCount(int internalCount2) {
         this.internalCount = internalCount2;
      }

      public final Integer getDirectIndex() {
         return this.directIndex;
      }

      public final void setDirectIndex(Integer directIndex2) {
         this.directIndex = directIndex2;
      }

      public final Double getPrimaryValue() {
         return this.primaryValue;
      }

      public final void setPrimaryValue(Double primaryValue2) {
         this.primaryValue = primaryValue2;
      }

      public final Double getSecondaryValue() {
         return this.secondaryValue;
      }

      public final void setSecondaryValue(Double secondaryValue2) {
         this.secondaryValue = secondaryValue2;
      }

      public final boolean isCheckedEnabled() {
         return this.checkedEnabled;
      }

      public final void setCheckedEnabled(boolean checkedEnabled2) {
         this.checkedEnabled = checkedEnabled2;
      }

      public final int getDirectCount() {
         return this.directCount;
      }

      public final void setDirectCount(int directCount2) {
         this.directCount = directCount2;
      }

      public final int getCachedCount() {
         return this.cachedCount;
      }

      public final void setCachedCount(int cachedCount2) {
         this.cachedCount = cachedCount2;
      }

      public final Integer getCachedIndex() {
         return this.cachedIndex;
      }

      public final void setCachedIndex(Integer cachedIndex2) {
         this.cachedIndex = cachedIndex2;
      }

      public final boolean isFilteredEnabled() {
         return this.filteredEnabled;
      }

      public final void setFilteredEnabled(boolean filteredEnabled2) {
         this.filteredEnabled = filteredEnabled2;
      }

      public final ArrayList getEntries() {
         return this.entries;
      }

      public final WalkPathCandidate getSecondaryStateValue() {
         return this.secondaryStateValue;
      }

      public final void setSecondaryStateValue(WalkPathCandidate secondaryStateValue2) {
         this.secondaryStateValue = secondaryStateValue2;
      }

      public final String getText() {
         return this.text;
      }

      public final void setText(String text2) {
         this.text = text2;
      }

      public final void processTarget() {
         this.items = null;
         if (this.enabled) {
            this.position = this.position.getPositionPrimary();
            this.movementDriver = this.movementDriver.getMovementDriver();
            this.clientClass = PathLookController.copyWithDefaults(this.clientClass, null, null, null, null, 15, null);
            this.enabled = false;
         }
      }
   }
