package zip.nebula.client.model;

import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.ArraysKt;
import kotlin.collections.MapsKt;
import kotlin.collections.SetsKt;
import kotlin.jvm.internal.DefaultConstructorMarker;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.chicken.Chicken;
import net.minecraft.world.entity.animal.cow.MushroomCow;
import net.minecraft.world.entity.animal.equine.Horse;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;
import net.minecraft.world.entity.animal.golem.IronGolem;
import net.minecraft.world.entity.animal.wolf.Wolf;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.EnderMan;
import net.minecraft.world.entity.monster.Endermite;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.monster.cubemob.MagmaCube;
import net.minecraft.world.entity.monster.piglin.Piglin;
import net.minecraft.world.entity.monster.skeleton.Skeleton;
import net.minecraft.world.entity.monster.skeleton.Stray;
import net.minecraft.world.entity.monster.skeleton.WitherSkeleton;
import net.minecraft.world.entity.monster.spider.Spider;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.entity.monster.zombie.ZombifiedPiglin;
import net.minecraft.world.entity.player.Player;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
public final class HypixelEntityData {
   public static final HypixelEntityData.Companion COMPANION = new HypixelEntityData.Companion(null);
   public final Class entity;
   public final Integer maxHealth;
   public final String helmet;
   public final String chestplate;
   public final String leggings;
   public final String feet;
   public final Set hand;
   public final String offhand;
   public final boolean baby;
   public final boolean charged;
   public final Class horseType;
   public final Boolean horseSaddled;
   public final boolean invisible;
   public final String name;
   public final String skin;
   public final String cape;
   public final boolean slim;
   public final Map skinParts;
   public final boolean witherTiny;
   public final boolean witherArmored;
   public final HypixelEntityData riding;
   public static final Map PRESETS_BY_ID;

   public final String getFeet() {
      return this.feet;
   }

   public final String getHelmet() {
      return this.helmet;
   }

   public final boolean isBaby() {
      return this.baby;
   }

   public final String getChestplate() {
      return this.chestplate;
   }

   public static final Map getPRESETS_BY_ID() {
      return PRESETS_BY_ID;
   }

   public final HypixelEntityData copy(
      Class classVal,
      Integer intVal,
      String str,
      String str2,
      String str3,
      String str4,
      Set set,
      String str5,
      boolean flag,
      boolean flag2,
      Class classVal2,
      Boolean boolVal,
      boolean flag3,
      String str6,
      String str7,
      String str8,
      boolean flag4,
      Map map,
      boolean flag5,
      boolean flag6,
      HypixelEntityData hypixelEntityData
   ) {
      return new HypixelEntityData(
         classVal, intVal, str, str2, str3, str4, set, str5, flag, flag2, classVal2, boolVal, flag3, str6, str7, str8, flag4, map, flag5, flag6, hypixelEntityData
      );
   }

   public final boolean isInvisible() {
      return this.invisible;
   }

   public final Set getHand() {
      return this.hand;
   }

   public static HypixelEntityData copyWithDefaults(
      HypixelEntityData hypixelEntityData,
      Class classVal,
      Integer intVal,
      String str,
      String str2,
      String str3,
      String str4,
      Set set,
      String str5,
      boolean flag,
      boolean flag2,
      Class classVal2,
      Boolean boolVal,
      boolean flag3,
      String str6,
      String str7,
      String str8,
      boolean flag4,
      Map map,
      boolean flag5,
      boolean flag6,
      HypixelEntityData hypixelEntityData2,
      int idx,
      Object obj
   ) {
      if ((idx & 1) != 0) {
         classVal = hypixelEntityData.entity;
      }

      if ((idx & 2) != 0) {
         intVal = hypixelEntityData.maxHealth;
      }

      if ((idx & 4) != 0) {
         str = hypixelEntityData.helmet;
      }

      if ((idx & 8) != 0) {
         str2 = hypixelEntityData.chestplate;
      }

      if ((idx & 16) != 0) {
         str3 = hypixelEntityData.leggings;
      }

      if ((idx & 32) != 0) {
         str4 = hypixelEntityData.feet;
      }

      if ((idx & 64) != 0) {
         set = hypixelEntityData.hand;
      }

      if ((idx & 128) != 0) {
         str5 = hypixelEntityData.offhand;
      }

      if ((idx & 256) != 0) {
         flag = hypixelEntityData.baby;
      }

      if ((idx & 512) != 0) {
         flag2 = hypixelEntityData.charged;
      }

      if ((idx & 1024) != 0) {
         classVal2 = hypixelEntityData.horseType;
      }

      if ((idx & 2048) != 0) {
         boolVal = hypixelEntityData.horseSaddled;
      }

      if ((idx & 4096) != 0) {
         flag3 = hypixelEntityData.invisible;
      }

      if ((idx & 8192) != 0) {
         str6 = hypixelEntityData.name;
      }

      if ((idx & 16384) != 0) {
         str7 = hypixelEntityData.skin;
      }

      if ((idx & 32768) != 0) {
         str8 = hypixelEntityData.cape;
      }

      if ((idx & 65536) != 0) {
         flag4 = hypixelEntityData.slim;
      }

      if ((idx & 131072) != 0) {
         map = hypixelEntityData.skinParts;
      }

      if ((idx & 262144) != 0) {
         flag5 = hypixelEntityData.witherTiny;
      }

      if ((idx & 524288) != 0) {
         flag6 = hypixelEntityData.witherArmored;
      }

      if ((idx & 1048576) != 0) {
         hypixelEntityData2 = hypixelEntityData.riding;
      }

      return hypixelEntityData.copy(
         classVal, intVal, str, str2, str3, str4, set, str5, flag, flag2, classVal2, boolVal, flag3, str6, str7, str8, flag4, map, flag5, flag6, hypixelEntityData2
      );
   }

   public final String getName() {
      return this.name;
   }

   public final String getOffhand() {
      return this.offhand;
   }

   public final String getLeggings() {
      return this.leggings;
   }

   public final Class getHorseType() {
      return this.horseType;
   }

   public final Boolean isHorseSaddled() {
      return this.horseSaddled;
   }

   public final Class getEntity() {
      return this.entity;
   }

   public HypixelEntityData(
      Class classVal,
      Integer intVal,
      String str,
      String str2,
      String str3,
      String str4,
      Set set,
      String str5,
      boolean flag,
      boolean flag2,
      Class classVal2,
      Boolean boolVal,
      boolean flag3,
      String str6,
      String str7,
      String str8,
      boolean flag4,
      Map map,
      boolean flag5,
      boolean flag6,
      HypixelEntityData hypixelEntityData,
      int idx,
      DefaultConstructorMarker defaultMarker
   ) {
      if ((idx & 2) != 0) {
         intVal = null;
      }

      if ((idx & 4) != 0) {
         str = null;
      }

      if ((idx & 8) != 0) {
         str2 = null;
      }

      if ((idx & 16) != 0) {
         str3 = null;
      }

      if ((idx & 32) != 0) {
         str4 = null;
      }

      if ((idx & 64) != 0) {
         set = null;
      }

      if ((idx & 128) != 0) {
         str5 = null;
      }

      if ((idx & 256) != 0) {
         flag = false;
      }

      if ((idx & 512) != 0) {
         flag2 = false;
      }

      if ((idx & 1024) != 0) {
         classVal2 = null;
      }

      if ((idx & 2048) != 0) {
         boolVal = null;
      }

      if ((idx & 4096) != 0) {
         flag3 = false;
      }

      if ((idx & 8192) != 0) {
         str6 = null;
      }

      if ((idx & 16384) != 0) {
         str7 = null;
      }

      if ((idx & 32768) != 0) {
         str8 = null;
      }

      if ((idx & 65536) != 0) {
         flag4 = false;
      }

      if ((idx & 131072) != 0) {
         map = null;
      }

      if ((idx & 262144) != 0) {
         flag5 = false;
      }

      if ((idx & 524288) != 0) {
         flag6 = false;
      }

      if ((idx & 1048576) != 0) {
         hypixelEntityData = null;
      }

      this(classVal, intVal, str, str2, str3, str4, set, str5, flag, flag2, classVal2, boolVal, flag3, str6, str7, str8, flag4, map, flag5, flag6, hypixelEntityData);
   }

   public HypixelEntityData(
      Class entity2,
      Integer maxHealth2,
      String helmet2,
      String chestplate2,
      String leggings2,
      String feet2,
      Set hand2,
      String offhand2,
      boolean baby2,
      boolean charged2,
      Class horseType2,
      Boolean horseSaddled2,
      boolean invisible2,
      String name2,
      String skin2,
      String cape2,
      boolean slim2,
      Map skinParts2,
      boolean witherTiny2,
      boolean witherArmored2,
      HypixelEntityData riding2
   ) {
      super();
      this.entity = entity2;
      this.maxHealth = maxHealth2;
      this.helmet = helmet2;
      this.chestplate = chestplate2;
      this.leggings = leggings2;
      this.feet = feet2;
      this.hand = hand2;
      this.offhand = offhand2;
      this.baby = baby2;
      this.charged = charged2;
      this.horseType = horseType2;
      this.horseSaddled = horseSaddled2;
      this.invisible = invisible2;
      this.name = name2;
      this.skin = skin2;
      this.cape = cape2;
      this.slim = slim2;
      this.skinParts = skinParts2;
      this.witherTiny = witherTiny2;
      this.witherArmored = witherArmored2;
      this.riding = riding2;
   }

   static {
      try {
      Map mapBuilder = MapsKt.createMapBuilder();
      Map map = mapBuilder;
      Pair[] pairs = new Pair[74];
      pairs[0] = TuplesKt.to(
         "atoned_champion",
         new HypixelEntityData(Zombie.class, 600000, "IRON_CHESTPLATE", "LEATHER_BOOTS", "LEATHER_BOOTS", SetsKt.setOf("STONE_SWORD"))
      );
      pairs[1] = TuplesKt.to(
         "atoned_revenant",
         new HypixelEntityData(Zombie.class, 2400000, "DIAMOND_CHESTPLATE", "LEATHER_BOOTS", "LEATHER_BOOTS", SetsKt.setOf("IRON_SWORD"))
      );
      pairs[2] = TuplesKt.to(
         "automaton",
         new HypixelEntityData(IronGolem.class, 15000)
      );
      pairs[3] = TuplesKt.to(
         "autonull",
         new HypixelEntityData(Player.class, 155, "CHAINMAIL_HELMET", "CHAINMAIL_CHESTPLATE", "CHAINMAIL_LEGGINGS", "CHAINMAIL_BOOTS", SetsKt.setOf("DIAMOND_SWORD"))
      );
      pairs[4] = TuplesKt.to(
         "bladesoul",
         new HypixelEntityData(WitherSkeleton.class, "BLADESOUL_MINIBOSS", SetsKt.setOf("RAGNAROCK_AXE"))
      );
      pairs[5] = TuplesKt.to(
         "broodmother",
         new HypixelEntityData(Spider.class, 6000)
      );
      Class<?> classVal = ArmorStand.class;
      pairs[6] = TuplesKt.to(
         "butterfly",
         new HypixelEntityData(classVal, "BUTTERFLY_MONSTER", true)
      );
      classVal = ((Creeper.class));
      pairs[7] = TuplesKt.to(
         "charged_creeper",
         new HypixelEntityData(classVal, 17500, true)
      );
      pairs[8] = TuplesKt.to(
         "chillblade",
         new HypixelEntityData(Stray.class, SetsKt.setOf("STONE_SWORD"))
      );
      pairs[9] = TuplesKt.to(
         "chillshot",
         new HypixelEntityData(Stray.class, SetsKt.setOf("BOW"))
      );
      pairs[10] = TuplesKt.to(
         "crypt_ghoul",
         new HypixelEntityData(Zombie.class, "CHAINMAIL_CHESTPLATE", "CHAINMAIL_LEGGINGS", "CHAINMAIL_BOOTS", SetsKt.setOf("IRON_SWORD"))
      );
      classVal = ((Player.class));
      pairs[11] = TuplesKt.to(
         "deadgehog",
         new HypixelEntityData(classVal, 150, "Deadgehog")
      );
      classVal = ((Player.class));
      pairs[12] = TuplesKt.to(
         "diamond_goblin",
         new HypixelEntityData(classVal, "DIAMOND_HELMET", "DIAMOND_CHESTPLATE", "DIAMOND_LEGGINGS", "DIAMOND_BOOTS", "Goblin ")
      );
      pairs[13] = TuplesKt.to(
         "endstone_protector",
         new HypixelEntityData(IronGolem.class, 5000000)
      );
      classVal = ((Player.class));
      Set set = SetsKt.setOf("IRON_PICKAXE");
      pairs[14] = TuplesKt.to(
         "grunt_and_executives",
         new HypixelEntityData(classVal, set, "Team Treasurite")
      );
      pairs[15] = TuplesKt.to(
         "fire_mage",
         new HypixelEntityData(Player.class, "firemage")
      );
      classVal = ((Player.class));
      set = SetsKt.setOf("BLAZE_ROD");
      pairs[16] = TuplesKt.to(
         "fireslinger",
         new HypixelEntityData(classVal, 800, "CHAINMAIL_HELMET", set, "Weakling")
      );
      pairs[17] = TuplesKt.to(
         "fledgling",
         new HypixelEntityData(Player.class, "Fledgling")
      );
      pairs[18] = TuplesKt.to(
         "frozille",
         new HypixelEntityData(ArmorStand.class, "FROZILLE_MONSTER", true)
      );
      pairs[19] = TuplesKt.to(
         "gaia_construct",
         new HypixelEntityData(IronGolem.class, 300000)
      );
      classVal = ((Creeper.class));
      pairs[20] = TuplesKt.to(
         "ghost",
         new HypixelEntityData(classVal, 1000000, true, true)
      );
      pairs[21] = TuplesKt.to(
         "goblin",
         new HypixelEntityData(Player.class, "Goblin")
      );
      pairs[22] = TuplesKt.to(
         "golden_ghoul",
         new HypixelEntityData(Zombie.class, "GOLD_CHESTPLATE", "GOLD_LEGGINGS", "GOLD_BOOTS", SetsKt.setOf("GOLD_SWORD"))
      );
      classVal = ((Player.class));
      pairs[23] = TuplesKt.to(
         "golden_goblin",
         new HypixelEntityData(classVal, "GOLD_HELMET", "GOLD_CHESTPLATE", "GOLD_LEGGINGS", "GOLD_BOOTS", "Goblin ")
      );
      classVal = ((Skeleton.class));
      set = SetsKt.setOf("BOW");
      pairs[24] = TuplesKt.to(
         "gravel_skeleton",
         new HypixelEntityData(classVal, 100, set)
      );
      pairs[25] = TuplesKt.to(
         "headless_horseman",
         new HypixelEntityData(Horse.class, SkeletonHorse.class, new HypixelEntityData(
               Skeleton.class,
               null,
               "HEADLESS_HORSEMAN_BOSS",
               "SPOOKY_CHESTPLATE",
               "SPOOKY_LEGGINGS",
               "SPOOKY_BOOTS",
               SetsKt.setOf("DIAMOND_HOE"),
               null,
               false,
               false,
               null,
               null,
               false,
               null,
               null,
               null,
               false,
               null,
               false,
               false,
               null,
               2097026,
               null
            ))
      );
      pairs[26] = TuplesKt.to(
         "howling_spirit",
         new HypixelEntityData(Wolf.class, 7000)
      );
      classVal = ((Player.class));
      set = SetsKt.setOf("IRON_SWORD");
      pairs[27] = TuplesKt.to(
         "glacite_walker",
         new HypixelEntityData(classVal, "GLACITE_HELMET", "GLACITE_CHESTPLATE", "GLACITE_LEGGINGS", "GLACITE_BOOTS", set, "Ice Walker")
      );
      pairs[28] = TuplesKt.to(
         "kada_knight",
         new HypixelEntityData(ZombifiedPiglin.class, true, new HypixelEntityData(
               Chicken.class,
               null,
               null,
               null,
               null,
               null,
               null,
               null,
               false,
               false,
               null,
               null,
               false,
               null,
               null,
               null,
               false,
               null,
               false,
               false,
               null,
               2097150,
               null
            ))
      );
      pairs[29] = TuplesKt.to(
         "key_guardian",
         new HypixelEntityData(Zombie.class, 250000)
      );
      classVal = ((Player.class));
      set = SetsKt.setOf("stone_sword");
      pairs[30] = TuplesKt.to(
         "knifethrower",
         new HypixelEntityData(classVal, "leather_boots", set, "Goblin")
      );
      pairs[31] = TuplesKt.to(
         "lapis_zombie",
         new HypixelEntityData(Zombie.class, "STAINED_GLASS:11", "LAPIS_ARMOR_CHESTPLATE", "LAPIS_ARMOR_LEGGINGS", "LAPIS_ARMOR_BOOTS")
      );
      pairs[32] = TuplesKt.to(
         "magma_cube_rider",
         new HypixelEntityData(MagmaCube.class, new HypixelEntityData(
               Piglin.class,
               null,
               null,
               null,
               null,
               null,
               null,
               null,
               false,
               false,
               null,
               null,
               false,
               null,
               null,
               null,
               false,
               null,
               false,
               false,
               null,
               2097150,
               null
            ))
      );
      pairs[33] = TuplesKt.to(
         "matcho",
         new HypixelEntityData(Player.class, SetsKt.setOf("MATCH_STICKS"))
      );
      classVal = ((Zombie.class));
      pairs[34] = TuplesKt.to(
         "mimic",
         new HypixelEntityData(classVal, "MIMIC_MONSTER", "LEATHER_CHESTPLATE", "LEATHER_LEGGINGS", "LEATHER_BOOTS", true)
      );
      pairs[35] = TuplesKt.to(
         "miner_skeleton",
         new HypixelEntityData(Skeleton.class, "ENCHANTED_DIAMOND_BLOCK", "TANK_MINER_CHESTPLATE", "TANK_MINER_LEGGINGS", "TANK_MINER_BOOTS", SetsKt.setOf("BOW"))
      );
      pairs[36] = TuplesKt.to(
         "miner_zombie",
         new HypixelEntityData(Zombie.class, "ENCHANTED_DIAMOND_BLOCK", "TANK_MINER_CHESTPLATE", "TANK_MINER_LEGGINGS", "TANK_MINER_BOOTS", SetsKt.setOf("DIAMOND_SWORD"))
      );
      pairs[37] = TuplesKt.to(
         "minos_hunter",
         new HypixelEntityData(Zombie.class, "MINOS_HUNTER_MONSTER", "LEATHER_CHESTPLATE", "LEATHER_LEGGINGS", "LEATHER_BOOTS", SetsKt.setOf("WOOD_SWORD"))
      );
      classVal = ((Player.class));
      pairs[38] = TuplesKt.to(
         "minotaur",
         new HypixelEntityData(classVal, 30000, "Minotaur")
      );
      pairs[39] = TuplesKt.to(
         "mushroom_bull",
         new HypixelEntityData(MushroomCow.class, 1000000)
      );
      pairs[40] = TuplesKt.to(
         "nutcracker",
         new HypixelEntityData(Zombie.class, "NUTCRACKER_HELMET", "NUTCRACKER_CHESTPLATE", "NUTCRACKER_LEGGINGS", "NUTCRACKER_BOOTS")
      );
      classVal = ((WitherSkeleton.class));
      pairs[41] = TuplesKt.to(
         "obsidian_defender",
         new HypixelEntityData(classVal, 10000, "OBSIDIAN", "OBSIDIAN_CHESTPLATE")
      );
      pairs[42] = TuplesKt.to(
         "old_wolf",
         new HypixelEntityData(Wolf.class, 15000)
      );
      pairs[43] = TuplesKt.to(
         "powder_ghast",
         new HypixelEntityData(Ghast.class, 50)
      );
      pairs[44] = TuplesKt.to(
         "puff",
         new HypixelEntityData(ArmorStand.class, "PUFF_MONSTER", true)
      );
      classVal = ((ZombifiedPiglin.class));
      set = SetsKt.setOf("PIGMAN_SWORD");
      pairs[45] = TuplesKt.to(
         "redstone_pigman",
         new HypixelEntityData(classVal, 250, set)
      );
      classVal = ArmorStand.class;
      pairs[46] = TuplesKt.to(
         "scatha",
         new HypixelEntityData(classVal, "SCATHA_MONSTER", true)
      );
      pairs[47] = TuplesKt.to(
         "scribe",
         new HypixelEntityData(ArmorStand.class, "SCRIBE_MONSTER", true)
      );
      pairs[48] = TuplesKt.to(
         "shadow",
         new HypixelEntityData(ArmorStand.class, "SHADOW_MONSTER", true)
      );
      pairs[49] = TuplesKt.to(
         "shy",
         new HypixelEntityData(ArmorStand.class, "SHY_MONSTER", true)
      );
      pairs[50] = TuplesKt.to(
         "soul_of_the_alpha",
         new HypixelEntityData(Wolf.class, 31150)
      );
      pairs[51] = TuplesKt.to(
         "splatter",
         new HypixelEntityData(ArmorStand.class, "SPLATTER_MONSTER", true)
      );
      classVal = ((Player.class));
      set = SetsKt.setOf("DIAMOND_SWORD");
      pairs[52] = TuplesKt.to(
         "star_sentry",
         new HypixelEntityData(classVal, set, "Star Sentry")
      );
      String[] strs = new String[]{null, "STONE_AXE"};
      pairs[53] = TuplesKt.to(
         "thrall",
         new HypixelEntityData(Zombie.class, "PLAYER_HEAD", "LEATHER_CHESTPLATE", "LEATHER_LEGGINGS", "LEATHER_BOOTS", SetsKt.setOf(strs))
      );
      pairs[54] = TuplesKt.to(
         "thyst",
         new HypixelEntityData(Endermite.class, 5000)
      );
      classVal = ((Player.class));
      set = SetsKt.setOf("IRON_PICKAXE");
      pairs[55] = TuplesKt.to(
         "treasure_hoarder",
         new HypixelEntityData(classVal, set, "Treasure Hunter")
      );
      classVal = ((Zombie.class));
      pairs[56] = TuplesKt.to(
         "trick_or_treater",
         new HypixelEntityData(classVal, "TRICK_OR_TREATER_MONSTER", "LEATHER_CHESTPLATE", "LEATHER_LEGGINGS", "LEATHER_BOOTS", true)
      );
      pairs[57] = TuplesKt.to(
         "undead_skeleton",
         new HypixelEntityData(Skeleton.class, 25000, SetsKt.setOf("BOW"))
      );
      pairs[58] = TuplesKt.to(
         "voidgloom_seraph",
         new HypixelEntityData(EnderMan.class, SetsKt.setOf("BEACON"))
      );
      pairs[59] = TuplesKt.to(
         "volt",
         new HypixelEntityData(ArmorStand.class, "VOLT_MONSTER", true)
      );
      classVal = ((Skeleton.class));
      set = SetsKt.setOf("BOW");
      pairs[60] = TuplesKt.to(
         "seer",
         new HypixelEntityData(classVal, 9500, "WATCHER_EYE", "WATCHER_CHESTPLATE", "WATCHER_LEGS", "WATCHER_BOOTS", set)
      );
      pairs[61] = TuplesKt.to(
         "withermancer",
         new HypixelEntityData(WitherSkeleton.class, SetsKt.setOf("CONJURING_SWORD"))
      );
      pairs[62] = TuplesKt.to(
         "wither_skeleton",
         new HypixelEntityData(WitherSkeleton.class, SetsKt.setOf("STONE_SWORD"))
      );
      pairs[63] = TuplesKt.to(
         "wither_gourd",
         new HypixelEntityData(
            WitherSkeleton.class,
            null,
            "WITHER_GOURD_MONSTER",
            null,
            null,
            null,
            null,
            null,
            false,
            false,
            null,
            null,
            false,
            null,
            null,
            null,
            false,
            null,
            false,
            false,
            null,
            2097146,
            null
         )
      );
      classVal = ((WitherSkeleton.class));
      set = SetsKt.setOf("IRON_SWORD");
      pairs[64] = TuplesKt.to(
         "wither_spectre",
         new HypixelEntityData(classVal, "PLAYER_HEAD", "LEATHER_CHESTPLATE", set, true)
      );
      classVal = ArmorStand.class;
      pairs[65] = TuplesKt.to(
         "wraith",
         new HypixelEntityData(classVal, "WRAITH_MONSTER", true)
      );
      pairs[66] = TuplesKt.to(
         "zealot",
         new HypixelEntityData(EnderMan.class, 13000)
      );
      pairs[67] = TuplesKt.to(
         "zealot_bruiser",
         new HypixelEntityData(EnderMan.class, 65000)
      );
      pairs[68] = TuplesKt.to(
         "zealot_bruiser_special",
         new HypixelEntityData(EnderMan.class, 2000, SetsKt.setOf("END_PORTAL_FRAME"))
      );
      pairs[69] = TuplesKt.to(
         "zombie_commander",
         new HypixelEntityData(Zombie.class, "ZOMBIE_COMMANDER_HELMET", "ZOMBIE_COMMANDER_CHESTPLATE", "ZOMBIE_COMMANDER_LEGGINGS", "ZOMBIE_COMMANDER_BOOTS", SetsKt.setOf("FISHING_ROD"))
      );
      pairs[70] = TuplesKt.to(
         "zombie_grunt",
         new HypixelEntityData(Zombie.class, "LEATHER_HELMET", "LEATHER_CHESTPLATE", "LEATHER_LEGGINGS", "LEATHER_BOOTS")
      );
      pairs[71] = TuplesKt.to(
         "zombie_knight",
         new HypixelEntityData(Zombie.class, "ZOMBIE_KNIGHT_HELMET", "ZOMBIE_KNIGHT_CHESTPLATE", "ZOMBIE_KNIGHT_LEGGINGS", "ZOMBIE_KNIGHT_BOOTS")
      );
      pairs[72] = TuplesKt.to(
         "zombie_solider",
         new HypixelEntityData(Zombie.class, "ZOMBIE_SOLDIER_HELMET", "ZOMBIE_SOLDIER_CHESTPLATE", "ZOMBIE_SOLDIER_LEGGINGS", "ZOMBIE_SOLDIER_BOOTS", SetsKt.setOf("ZOMBIE_SOLDIER_CUTLASS"))
      );
      pairs[73] = TuplesKt.to(
         "zombie_villager",
         new HypixelEntityData(Zombie.class, "LEATHER_HELMET", "LEATHER_CHESTPLATE", "LEATHER_LEGGINGS", "LEATHER_BOOTS")
      );
      mapBuilder.putAll(MapsKt.mapOf(pairs));
      Object[] fields = EntityTypes.class.getFields();
      int idx = 0;

      for (int i = fields.length; idx < i; idx++) {
         Field field;
         java.lang.reflect.Type type;
         label45: {
            Object obj = fields[idx];
            field = (Field)obj;
            java.lang.reflect.Type genericType = field.getGenericType();
            if (genericType instanceof ParameterizedType) {
               java.lang.reflect.Type[] actualTypeArguments = (genericType instanceof ParameterizedType ? (ParameterizedType)genericType : null).getActualTypeArguments();
               if (actualTypeArguments != null) {
                  type = (java.lang.reflect.Type)ArraysKt.singleOrNull(actualTypeArguments);
                  break label45;
               }
            }

            type = null;
         }

         java.lang.reflect.Type type2 = type;
         Class classVal2 = type2 instanceof Class ? (Class)type2 : null;
         if (classVal2 != null) {
            Class<LivingEntity> classVal3 = LivingEntity.class;
            Class classVal4 = classVal3.isAssignableFrom(classVal2) ? classVal2 : null;
            if (classVal4 != null) {
               Class classVal5 = classVal4.asSubclass(Entity.class);
               if (classVal5 != null) {
                  map.putIfAbsent(
                     EntityType.getKey((EntityType)field.get(null)).getPath(),
                     new HypixelEntityData(classVal5)
                  );
               }
            }
         }
      }

      PRESETS_BY_ID = MapsKt.build(mapBuilder);
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }

   @Override
   public boolean equals(Object other) {
      if (this == other) {
         return true;
      } else if (!(other instanceof HypixelEntityData)) {
         return false;
      } else {
         HypixelEntityData hypixelEntityData = (HypixelEntityData)other;
         if (!Objects.equals(this.entity, hypixelEntityData.entity)) {
            return false;
         } else if (!Objects.equals(this.maxHealth, hypixelEntityData.maxHealth)) {
            return false;
         } else if (!Objects.equals(this.helmet, hypixelEntityData.helmet)) {
            return false;
         } else if (!Objects.equals(this.chestplate, hypixelEntityData.chestplate)) {
            return false;
         } else if (!Objects.equals(this.leggings, hypixelEntityData.leggings)) {
            return false;
         } else if (!Objects.equals(this.feet, hypixelEntityData.feet)) {
            return false;
         } else if (!Objects.equals(this.hand, hypixelEntityData.hand)) {
            return false;
         } else if (!Objects.equals(this.offhand, hypixelEntityData.offhand)) {
            return false;
         } else if (this.baby != hypixelEntityData.baby) {
            return false;
         } else if (this.charged != hypixelEntityData.charged) {
            return false;
         } else if (!Objects.equals(this.horseType, hypixelEntityData.horseType)) {
            return false;
         } else if (!Objects.equals(this.horseSaddled, hypixelEntityData.horseSaddled)) {
            return false;
         } else if (this.invisible != hypixelEntityData.invisible) {
            return false;
         } else if (!Objects.equals(this.name, hypixelEntityData.name)) {
            return false;
         } else if (!Objects.equals(this.skin, hypixelEntityData.skin)) {
            return false;
         } else if (!Objects.equals(this.cape, hypixelEntityData.cape)) {
            return false;
         } else if (this.slim != hypixelEntityData.slim) {
            return false;
         } else if (!Objects.equals(this.skinParts, hypixelEntityData.skinParts)) {
            return false;
         } else if (this.witherTiny != hypixelEntityData.witherTiny) {
            return false;
         } else {
            return !(this.witherArmored != hypixelEntityData.witherArmored) && (Objects.equals(this.riding, hypixelEntityData.riding));
         }
      }
   }

   @Override
   public String toString() {
      HypixelEntityData riding2 = this.riding;
      boolean witherArmored2 = this.witherArmored;
      boolean witherTiny2 = this.witherTiny;
      Map skinParts2 = this.skinParts;
      boolean slim2 = this.slim;
      String cape2 = this.cape;
      String skin2 = this.skin;
      String name2 = this.name;
      boolean invisible2 = this.invisible;
      Boolean horseSaddled2 = this.horseSaddled;
      Class horseType2 = this.horseType;
      boolean charged2 = this.charged;
      boolean baby2 = this.baby;
      String offhand2 = this.offhand;
      Set hand2 = this.hand;
      String feet2 = this.feet;
      String leggings2 = this.leggings;
      String chestplate2 = this.chestplate;
      String helmet2 = this.helmet;
      Integer maxHealth2 = this.maxHealth;
      Class entity2 = this.entity;
      return "HypixelEntityData(entity="
         + entity2
         + ", maxHealth="
         + maxHealth2
         + ", helmet="
         + helmet2
         + ", chestplate="
         + chestplate2
         + ", leggings="
         + leggings2
         + ", feet="
         + feet2
         + ", hand="
         + hand2
         + ", offhand="
         + offhand2
         + ", baby="
         + baby2
         + ", charged="
         + charged2
         + ", horseType="
         + horseType2
         + ", horseSaddled="
         + horseSaddled2
         + ", invisible="
         + invisible2
         + ", name="
         + name2
         + ", skin="
         + skin2
         + ", cape="
         + cape2
         + ", slim="
         + slim2
         + ", skinParts="
         + skinParts2
         + ", witherTiny="
         + witherTiny2
         + ", witherArmored="
         + witherArmored2
         + ", riding="
         + riding2
         + ")";
   }

   @Override
   public int hashCode() {
      int idx = this.entity.hashCode();
      idx = idx * 31 + (this.maxHealth == null ? 0 : this.maxHealth.hashCode());
      idx = idx * 31 + (this.helmet == null ? 0 : this.helmet.hashCode());
      idx = idx * 31 + (this.chestplate == null ? 0 : this.chestplate.hashCode());
      idx = idx * 31 + (this.leggings == null ? 0 : this.leggings.hashCode());
      idx = idx * 31 + (this.feet == null ? 0 : this.feet.hashCode());
      idx = idx * 31 + (this.hand == null ? 0 : this.hand.hashCode());
      idx = idx * 31 + (this.offhand == null ? 0 : this.offhand.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.baby);
      idx = idx * 31 + Boolean.hashCode(this.charged);
      idx = idx * 31 + (this.horseType == null ? 0 : this.horseType.hashCode());
      idx = idx * 31 + (this.horseSaddled == null ? 0 : this.horseSaddled.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.invisible);
      idx = idx * 31 + (this.name == null ? 0 : this.name.hashCode());
      idx = idx * 31 + (this.skin == null ? 0 : this.skin.hashCode());
      idx = idx * 31 + (this.cape == null ? 0 : this.cape.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.slim);
      idx = idx * 31 + (this.skinParts == null ? 0 : this.skinParts.hashCode());
      idx = idx * 31 + Boolean.hashCode(this.witherTiny);
      idx = idx * 31 + Boolean.hashCode(this.witherArmored);
      return idx * 31 + (this.riding == null ? 0 : this.riding.hashCode());
   }

   public final Integer getMaxHealth() {
      return this.maxHealth;
   }

   public final boolean isCharged() {
      return this.charged;
   }

   public final HypixelEntityData getRiding() {
      return this.riding;
   }

   public static final class Companion {
      public final Map getPresetsById() {
         return HypixelEntityData.getPRESETS_BY_ID();
      }

      public Companion() {
      }

      public Companion(DefaultConstructorMarker defaultMarker) {
         this();
      }
   }

   public HypixelEntityData(Class classVal, Integer intVal, String str, String str2, String str3, java.util.Set set) {
      this(classVal, intVal, (String) null, str, str2, str3, set, (String) null, false, false, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2097028, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, Integer intVal) {
      this(classVal, intVal, (String) null, (String) null, (String) null, (String) null, (java.util.Set) null, (String) null, false, false, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2097148, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, Integer intVal, String str, String str2, String str3, String str4, java.util.Set set) {
      this(classVal, intVal, str, str2, str3, str4, set, (String) null, false, false, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2097024, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, String str, java.util.Set set) {
      this(classVal, (Integer) null, str, (String) null, (String) null, (String) null, set, (String) null, false, false, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2097082, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, String str, boolean flag) {
      this(classVal, (Integer) null, str, (String) null, (String) null, (String) null, (java.util.Set) null, (String) null, false, false, (Class) null, (Boolean) null, flag, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2093050, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, Integer intVal, boolean flag) {
      this(classVal, intVal, (String) null, (String) null, (String) null, (String) null, (java.util.Set) null, (String) null, false, flag, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2096636, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, java.util.Set set) {
      this(classVal, (Integer) null, (String) null, (String) null, (String) null, (String) null, set, (String) null, false, false, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2097086, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, String str, String str2, String str3, java.util.Set set) {
      this(classVal, (Integer) null, (String) null, str, str2, str3, set, (String) null, false, false, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2097030, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, Integer intVal, String str) {
      this(classVal, intVal, (String) null, (String) null, (String) null, (String) null, (java.util.Set) null, (String) null, false, false, (Class) null, (Boolean) null, false, str, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2088956, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, String str, String str2, String str3, String str4, String str5) {
      this(classVal, (Integer) null, str, str2, str3, str4, (java.util.Set) null, (String) null, false, false, (Class) null, (Boolean) null, false, str5, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2088898, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, java.util.Set set, String str) {
      this(classVal, (Integer) null, (String) null, (String) null, (String) null, (String) null, set, (String) null, false, false, (Class) null, (Boolean) null, false, str, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2088894, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, String str) {
      this(classVal, (Integer) null, (String) null, (String) null, (String) null, (String) null, (java.util.Set) null, (String) null, false, false, (Class) null, (Boolean) null, false, str, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2088958, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, Integer intVal, String str, java.util.Set set, String str2) {
      this(classVal, intVal, str, (String) null, (String) null, (String) null, set, (String) null, false, false, (Class) null, (Boolean) null, false, str2, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2088888, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, Integer intVal, boolean flag, boolean flag2) {
      this(classVal, intVal, (String) null, (String) null, (String) null, (String) null, (java.util.Set) null, (String) null, false, flag, (Class) null, (Boolean) null, flag2, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2092540, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, Integer intVal, java.util.Set set) {
      this(classVal, intVal, (String) null, (String) null, (String) null, (String) null, set, (String) null, false, false, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2097084, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, String str, String str2, String str3, String str4, java.util.Set set) {
      this(classVal, (Integer) null, str, str2, str3, str4, set, (String) null, false, false, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2097026, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, Class classVal2, HypixelEntityData hypixelEntityData) {
      this(classVal, (Integer) null, (String) null, (String) null, (String) null, (String) null, (java.util.Set) null, (String) null, false, false, classVal2, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, hypixelEntityData, 1047550, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, String str, String str2, String str3, String str4, java.util.Set set, String str5) {
      this(classVal, (Integer) null, str, str2, str3, str4, set, (String) null, false, false, (Class) null, (Boolean) null, false, str5, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2088834, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal) {
      this(classVal, (Integer) null, (String) null, (String) null, (String) null, (String) null, (java.util.Set) null, (String) null, false, false, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2097150, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, boolean flag, HypixelEntityData hypixelEntityData) {
      this(classVal, (Integer) null, (String) null, (String) null, (String) null, (String) null, (java.util.Set) null, (String) null, flag, false, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, hypixelEntityData, 1048318, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, String str, java.util.Set set, String str2) {
      this(classVal, (Integer) null, (String) null, (String) null, (String) null, str, set, (String) null, false, false, (Class) null, (Boolean) null, false, str2, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2088862, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, String str, String str2, String str3, String str4) {
      this(classVal, (Integer) null, str, str2, str3, str4, (java.util.Set) null, (String) null, false, false, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2097090, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, HypixelEntityData hypixelEntityData) {
      this(classVal, (Integer) null, (String) null, (String) null, (String) null, (String) null, (java.util.Set) null, (String) null, false, false, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, hypixelEntityData, 1048574, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, String str, String str2, String str3, String str4, boolean flag) {
      this(classVal, (Integer) null, str, str2, str3, str4, (java.util.Set) null, (String) null, flag, false, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2096834, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, Integer intVal, String str, String str2) {
      this(classVal, intVal, str, str2, (String) null, (String) null, (java.util.Set) null, (String) null, false, false, (Class) null, (Boolean) null, false, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2097136, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }

   public HypixelEntityData(Class classVal, String str, String str2, java.util.Set set, boolean flag) {
      this(classVal, (Integer) null, str, str2, (String) null, (String) null, set, (String) null, false, false, (Class) null, (Boolean) null, flag, (String) null, (String) null, (String) null, false, (java.util.Map) null, false, false, (HypixelEntityData) null, 2092978, (kotlin.jvm.internal.DefaultConstructorMarker) null);
   }
}
