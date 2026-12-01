package zip.nebula.client.util.entity;

import com.mojang.authlib.properties.Property;
import com.mojang.authlib.properties.PropertyMap;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Team.Visibility;
import zip.nebula.client.event.ClientEvent;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.scores.Team;
public final class SkullTextureResolver {
   public static final SkullTextureResolver INSTANCE = new SkullTextureResolver();
   public static final Set itemSet;


   private String resolveLabelForRemotePlayer(RemotePlayer remotePlayer) {
      PropertyMap propertyMap = remotePlayer.getGameProfile().properties();
      if (propertyMap != null) {
         Collection collection = propertyMap.get("textures");
         if (collection != null) {
            Property property = (Property)CollectionsKt.firstOrNull(collection);
            if (property != null) {
               return property.value();
            }
         }
      }

      return null;
   }


   public final boolean canHandleEntity(LivingEntity livingEntity) {
      return livingEntity instanceof ArmorStand
         && ((ArmorStand)livingEntity).isAlive()
         && MobHeadTextureUtil.matchesEntityAlt(livingEntity)
         && Objects.equals(
            MobHeadTextureUtil.resolveLabelForEntity(livingEntity, null, 1, null),
            "ewogICJ0aW1lc3RhbXAiIDogMTYxNTg4ODAwMDU1MywKICAicHJvZmlsZUlkIiA6ICI5ZDIyZGRhOTVmZGI0MjFmOGZhNjAzNTI1YThkZmE4ZCIsCiAgInByb2ZpbGVOYW1lIiA6ICJTYWZlRHJpZnQ0OCIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9jMDM0MDkyM2E2ZGU0ODI1YTE3NjgxM2QxMzM1MDNlZmYxODZkYjA4OTZlMzJiNjcwNDkyOGMyYTJiZjY4NDIyIgogICAgfQogIH0KfQ=="
         );
   }

   static {
      String[] strs = new String[]{
         "ewogICJ0aW1lc3RhbXAiIDogMTY4MDQ4Nzc0MTg2NSwKICAicHJvZmlsZUlkIiA6ICI4NDk1NTRmOWYzMGQ0NWQxYjUwNGY4ZDYzZmExZTM1OSIsCiAgInByb2ZpbGVOYW1lIiA6ICJSYWtoYVNoaSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9hZDBiOGNkODY1ZDViMDBmMGQ1ZDAwZmRjYzI4NDMxNjQxMjAyMWVmYzA5YzY3ODIyM2Y4M2I1YTNmOTRkNTBkIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0",
         "ewogICJ0aW1lc3RhbXAiIDogMTY4MDQ4Nzc0MTg2NSwKICAicHJvZmlsZUlkIiA6ICI4NDk1NTRmOWYzMGQ0NWQxYjUwNGY4ZDYzZmExZTM1OSIsCiAgInByb2ZpbGVOYW1lIiA6ICJSYWtoYVNoaSIsCiAgInNpZ25hdHVyZVJlcXVpcmVkIiA6IHRydWUsCiAgInRleHR1cmVzIiA6IHsKICAgICJTS0lOIiA6IHsKICAgICAgInVybCIgOiAiaHR0cDovL3RleHR1cmVzLm1pbmVjcmFmdC5uZXQvdGV4dHVyZS9hZDBiOGNkODY1ZDViMDBmMGQ1ZDAwZmRjYzI4NDMxNjQxMjAyMWVmYzA5YzY3ODIyM2Y4M2I1YTNmOTRkNTBkIiwKICAgICAgIm1ldGFkYXRhIiA6IHsKICAgICAgICAibW9kZWwiIDogInNsaW0iCiAgICAgIH0KICAgIH0KICB9Cn0="
      };
      itemSet = SetsKt.setOf(strs);
   }

   public final boolean canHandleEntityPrimary(LivingEntity livingEntity) {
      if (livingEntity.isAlive() && MobHeadTextureUtil.matchesEntityAlt(livingEntity)) {
         return switch ((Object) (livingEntity)) {
         case Zombie _ -> CollectionsKt.contains(itemSet, MobHeadTextureUtil.resolveLabelForEntity(livingEntity, null, 1, null));
         case RemotePlayer _ -> {
               PlayerTeam team = ((RemotePlayer)livingEntity).getTeam();
               if ((team != null ? team.getNameTagVisibility() : null) == Visibility.NEVER) {
                  String str = this.resolveLabelForRemotePlayer((RemotePlayer)livingEntity);
                  if (Objects.equals(
                        str,
                        "ewogICJ0aW1lc3RhbXAiIDogMTY4MDQ3ODUzNDE0MCwKICAicHJvZmlsZUlkIiA6ICIwOGQ4Nzg3ZDFiYzY0MWE2YWNlNzdjMzliNzVmODZiOCIsCiAgInByb2ZpbGVOYW1lIiA6ICJNYWdpa2xvb24iLAogICJzaWduYXR1cmVSZXF1aXJlZCIgOiB0cnVlLAogICJ0ZXh0dXJlcyIgOiB7CiAgICAiU0tJTiIgOiB7CiAgICAgICJ1cmwiIDogImh0dHA6Ly90ZXh0dXJlcy5taW5lY3JhZnQubmV0L3RleHR1cmUvNGNmODNiYmFhMTA5YWUyMGZiYTU5MWRjNjZlNThmMmQwYzNlZTI1YTkzNTQ3MGYzMWNlYzM4MzhlMmZhNDM0MSIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9"
                     )
                     || Objects.equals(
                        str,
                        "ewogICJ0aW1lc3RhbXAiIDogMTY2MTQwMDI0MTc2NiwKICAicHJvZmlsZUlkIiA6ICI4YTg3NGJhNmFiZDM0ZTc5OTljOWM1ODMwYWYyY2NmNSIsCiAgInByb2ZpbGVOYW1lIiA6ICJSZXphMTExIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzVhYTI5ZWE5NjE3NTdkYzNjOTBiZmFiZjMwMmM1YWJlOWQzMDhmYjRhN2QzODY0ZTU3ODhhZDJjYzkxNjBhYTIiCiAgICB9CiAgfQp9"
                     )) {
                     yield true;
                  }
               }

               yield false;
            }
         case null, default -> false;
      };
      } else {
         return false;
      }
   }

   public final boolean canHandleEntitySecondary(LivingEntity livingEntity) {
      return livingEntity instanceof ArmorStand
         && ((ArmorStand)livingEntity).isAlive()
         && MobHeadTextureUtil.matchesEntityAlt(livingEntity)
         && Objects.equals(
            MobHeadTextureUtil.resolveLabelForEntity(livingEntity, null, 1, null),
            "ewogICJ0aW1lc3RhbXAiIDogMTY3NzUwNDQ5NTIxOSwKICAicHJvZmlsZUlkIiA6ICJlMWFmMzI1NzM4MjU0MDE1YTYyZDZmZmFhY2U1YTIyNCIsCiAgInByb2ZpbGVOYW1lIiA6ICJfcHZwU21hc2hfIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzVlZTkzNWIxNWExODdjMjMzZTRkMTczZWU2MjFjMTYyYTI4OTFjNTc1ODI1MGIxNzFjZDM2Y2I3MmNhYjYzMiIsCiAgICAgICJtZXRhZGF0YSIgOiB7CiAgICAgICAgIm1vZGVsIiA6ICJzbGltIgogICAgICB9CiAgICB9CiAgfQp9"
         );
   }

   public final boolean canHandleEntityFallback(LivingEntity livingEntity) {
      if (livingEntity instanceof RemotePlayer && ((RemotePlayer)livingEntity).isAlive() && MobHeadTextureUtil.matchesEntityAlt(livingEntity)) {
         PlayerTeam team = ((RemotePlayer)livingEntity).getTeam();
         if ((team != null ? team.getNameTagVisibility() : null) == Visibility.NEVER
            && Objects.equals(
               this.resolveLabelForRemotePlayer((RemotePlayer)livingEntity),
               "ewogICJ0aW1lc3RhbXAiIDogMTY2MTQwMDI0MTc2NiwKICAicHJvZmlsZUlkIiA6ICI4YTg3NGJhNmFiZDM0ZTc5OTljOWM1ODMwYWYyY2NmNSIsCiAgInByb2ZpbGVOYW1lIiA6ICJSZXphMTExIiwKICAic2lnbmF0dXJlUmVxdWlyZWQiIDogdHJ1ZSwKICAidGV4dHVyZXMiIDogewogICAgIlNLSU4iIDogewogICAgICAidXJsIiA6ICJodHRwOi8vdGV4dHVyZXMubWluZWNyYWZ0Lm5ldC90ZXh0dXJlLzVhYTI5ZWE5NjE3NTdkYzNjOTBiZmFiZjMwMmM1YWJlOWQzMDhmYjRhN2QzODY0ZTU3ODhhZDJjYzkxNjBhYTIiCiAgICB9CiAgfQp9"
            )) {
            return true;
         }
      }

      return false;
   }
}
