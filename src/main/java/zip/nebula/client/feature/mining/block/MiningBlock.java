package zip.nebula.client.feature.mining.block;

import java.util.Objects;
import java.util.Set;
import kotlin.jvm.functions.Function1;
import zip.nebula.client.util.world.BlockStateRule;
import net.minecraft.world.level.block.state.BlockState;
public final class MiningBlock implements BlockStateRule {
   public final String name;
   public final int strength;
   public final Set blocks;
   public final Function1 statePredicate;
   public static final int COMPOSE_STABILITY;



   public final String getName() {
      return this.name;
   }

   @Override
   public boolean matchesState(BlockState blockState) {
      return this.blocks.contains(blockState.getBlock()) && (Boolean)this.statePredicate.invoke(blockState);
   }

   public MiningBlock(String name2, int strength2, Set blocks2, Function1 statePredicate2) {
      this.name = name2;
      this.strength = strength2;
      this.blocks = blocks2;
      this.statePredicate = statePredicate2;
   }

   static {
      if (isGuardEnabled()) {
      }

      COMPOSE_STABILITY = 8;
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!Objects.equals(this.getClass(), other != null ? other.getClass() : null)) {
         return false;
      } else {
         return !(this.strength != ((MiningBlock)other).strength) && (Objects.equals(this.name, ((MiningBlock)other).name));
      }
   }

   @Override
   public String toString() {
      Set blocks2 = this.blocks;
      int strength2 = this.strength;
      String name2 = this.name;
      return "MiningBlock(name='" + name2 + "', strength=" + strength2 + ", blocks=" + blocks2 + ")";
   }

   @Override
   public int hashCode() {
      int strength2 = this.strength;
      return 31 * strength2 + this.name.hashCode();
   }

   public final int getStrength() {
      return this.strength;
   }

   public static boolean isGuardEnabled() {
      return false;
   }

   public final Set getBlocks() {
      return this.blocks;
   }
}
