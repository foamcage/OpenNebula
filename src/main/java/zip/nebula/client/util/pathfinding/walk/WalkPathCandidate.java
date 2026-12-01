package zip.nebula.client.util.pathfinding.walk;

import java.util.List;
import java.util.Objects;
import zip.nebula.client.util.pathfinding.physics.PathLookController;

public final class WalkPathCandidate {
      public final WalkPathParkour policy;
      public final List steps;
      public final double score;
      public final double progress;
      public final boolean blocked;
      public final PathLookController.Flight flight;
      public final int endIndex;
      public final Integer releaseTick;
      public final boolean climbing;

      public WalkPathCandidate(WalkPathParkour policy2, List steps2, double score2, double progress2, boolean blocked2, PathLookController.Flight flight2, int endIndex2, Integer releaseTick2, boolean climbing2) {
         this.policy = policy2;
         this.steps = steps2;
         this.score = score2;
         this.progress = progress2;
         this.blocked = blocked2;
         this.flight = flight2;
         this.endIndex = endIndex2;
         this.releaseTick = releaseTick2;
         this.climbing = climbing2;
      }

      public final WalkPathParkour getPolicy() {
         return this.policy;
      }

      public final List getSteps() {
         return this.steps;
      }

      public final double getScore() {
         return this.score;
      }

      public final double getProgress() {
         return this.progress;
      }

      public final boolean isBlocked() {
         return this.blocked;
      }

      public final PathLookController.Flight getFlight() {
         return this.flight;
      }

      public final int getEndIndex() {
         return this.endIndex;
      }

      public final Integer getReleaseTick() {
         return this.releaseTick;
      }

      public final boolean isClimbing() {
         return this.climbing;
      }

      @Override
      public String toString() {
         boolean climbing2 = this.climbing;
         Integer releaseTick2 = this.releaseTick;
         int endIndex2 = this.endIndex;
         PathLookController.Flight flight2 = this.flight;
         boolean blocked2 = this.blocked;
         double progress2 = this.progress;
         double score2 = this.score;
         List steps2 = this.steps;
         WalkPathParkour policy2 = this.policy;
         return "Candidate(policy="
            + policy2
            + ", steps="
            + steps2
            + ", score="
            + score2
            + ", progress="
            + progress2
            + ", blocked="
            + blocked2
            + ", flight="
            + flight2
            + ", endIndex="
            + endIndex2
            + ", releaseTick="
            + releaseTick2
            + ", climbing="
            + climbing2
            + ")";
      }

      @Override
      public int hashCode() {
         int idx = this.policy.hashCode();
         idx = idx * 31 + this.steps.hashCode();
         idx = idx * 31 + Double.hashCode(this.score);
         idx = idx * 31 + Double.hashCode(this.progress);
         idx = idx * 31 + Boolean.hashCode(this.blocked);
         idx = idx * 31 + (this.flight == null ? 0 : this.flight.hashCode());
         idx = idx * 31 + Integer.hashCode(this.endIndex);
         idx = idx * 31 + (this.releaseTick == null ? 0 : this.releaseTick.hashCode());
         return idx * 31 + Boolean.hashCode(this.climbing);
      }

      @Override
      public boolean equals(Object other) {
         if (this == other) {
            return true;
         } else if (!(other instanceof WalkPathCandidate)) {
            return false;
         } else {
            WalkPathCandidate candidate = (WalkPathCandidate)other;
            if (!Objects.equals(this.policy, candidate.policy)) {
               return false;
            } else if (!Objects.equals(this.steps, candidate.steps)) {
               return false;
            } else if (Double.compare(this.score, candidate.score) != 0) {
               return false;
            } else if (Double.compare(this.progress, candidate.progress) != 0) {
               return false;
            } else if (this.blocked != candidate.blocked) {
               return false;
            } else if (!Objects.equals(this.flight, candidate.flight)) {
               return false;
            } else if (this.endIndex != candidate.endIndex) {
               return false;
            } else {
               return (Objects.equals(this.releaseTick, candidate.releaseTick)) && (this.climbing == candidate.climbing);
            }
         }
      }
   }
