package zip.nebula.client.feature.debug;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.io.BufferedOutputStream;
import java.io.BufferedWriter;
import java.io.Closeable;
import java.io.DataOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.Charset;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import java.util.zip.GZIPOutputStream;
import kotlin.Pair;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.coroutines.Continuation;
import kotlin.coroutines.intrinsics.IntrinsicsKt;
import kotlin.coroutines.jvm.internal.SuspendLambda;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.io.CloseableKt;
import kotlin.io.FilesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.ranges.IntRange;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.sequences.Sequence;
import kotlin.sequences.SequencesKt;
import kotlin.text.Charsets;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;
import net.minecraft.network.protocol.game.ClientboundEntityEventPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundLevelParticlesPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket.AttributeSnapshot;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundInteractPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Display.BlockDisplay;
import net.minecraft.world.entity.Display.ItemDisplay;
import net.minecraft.world.entity.Display.TextDisplay;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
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
import zip.nebula.client.core.ShutdownHookManager;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.ChatEvents.OverlayTitleEvent;
import zip.nebula.client.event.PacketEvents.PacketEvent;
import zip.nebula.client.event.PacketEvents.PacketProcessEvent;
import zip.nebula.client.event.ChatEvents.ScoreboardUpdateEvent;
import zip.nebula.client.event.WorldEvents.SoundPlayEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.dev.DebugModule;
import zip.nebula.client.skyblock.item.SkyBlockItemUtils;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.skyblock.tab.TabListStateTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinReflectBridge;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.world.entity.Display;
public final class RescueCaptureFeature implements FeatureBase {
   public static final RescueCaptureFeature INSTANCE = new RescueCaptureFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final SettingCategory rescueCaptureCategory = ConfigManager.getOrCreateCategoryWithDefaults(DebugModule.INSTANCE.getConfigManager(), "Rescue Capture", null, 2, null);
   public static final Role role = Role.NoPermDev;
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE,
      false,
      "Enable Rescue Capture",
      "Writes every Rescue Mission to its own file in rescue_captures, from the Rescue Recruiter to a minute after you leave The Bastion or the Cathedral: you and every mob tick by tick, name tags, chat, titles, sidebar, sounds, particles, block changes and a block snapshot of the place.",
      null,
      null,
      24,
      null
   );
   public static final KeybindSetting markMomentSetting = FeatureBase.keybindSettingWithDefaults(
      INSTANCE,
      InputConstants.UNKNOWN,
      "Mark Moment",
      "Writes a numbered mark into the capture, so a moment can be found later.",
      ((kotlin.jvm.functions.Function1) boolVal -> RescueCaptureFeature.resolveMark(((java.lang.Boolean) boolVal).booleanValue())),
      null,
      null,
      48,
      null
   );
   public static final DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");
   public static final DateTimeFormatter yyyyMMdd = DateTimeFormatter.ofPattern("yyyy-MM-dd_HH-mm-ss");
   public static final List items;
   public static final List itemsPrimary;
   public static BufferedWriter bufferedWriter;
   public static String label = "";
   public static long timestamp;
   public static long timestampPrimary = -1L;
   public static long timestampSecondary = -1L;
   public static boolean enabled;
   public static int tickCounter;
   public static final HashMap cacheMap = new HashMap();
   public static final HashMap cacheMapPrimary = new HashMap();
   public static final HashMap cacheMapSecondary = new HashMap();
   public static final LinkedHashMap orderedMap = new LinkedHashMap();
   public static final Function2 function = (str, str2) -> RescueCaptureFeature.resolveDebug((java.lang.String) str, (java.lang.String) str2);

   private String resolveLabelForEntity(Entity entity2) {
      StringBuilder sb = new StringBuilder();
      int id = entity2.getId();
      String str = INSTANCE.resolveLabelForEntityPrimary(entity2);
      String text = INSTANCE.resolveLabelForVecPrimary(entity2.position());
      String text2 = "%.1f";
      Object[] objs = new Object[]{entity2.getYRot()};
      String formatted = String.format(text2, objs);
      int tickCount = entity2.tickCount;
      String text3 = formatted;
      String text4 = text;
      String text5 = str;
      int idx = id;
      sb.append("#" + idx + " " + text5 + " pos=" + text4 + " yaw=" + text3 + " age=" + tickCount);
      if (entity2 instanceof LivingEntity && !(entity2 instanceof ArmorStand)) {
         text2 = "%.2f";
         objs = new Object[]{((LivingEntity)entity2).getBbWidth()};
         String formatted2 = String.format(text2, objs);
         text2 = "%.2f";
         objs = new Object[]{((LivingEntity)entity2).getBbHeight()};
         str = String.format(text2, objs);
         text2 = "%.2f";
         objs = new Object[]{((LivingEntity)entity2).getEyeHeight()};
         String formatted3 = String.format(text2, objs);
         String text6 = str;
         String text7 = formatted2;
         sb.append(" size=" + text7 + "x" + text6 + " eye=" + formatted3);
      }

      Entity vehicle = entity2.getVehicle();
      if (vehicle != null) {
         Entity entity3 = vehicle;
         sb.append(" vehicle=#" + entity3.getId());
      }

      if (!entity2.getPassengers().isEmpty()) {
         sb.append(
            " passengers="
               + KotlinStringUtils.joinToString(entity2.getPassengers(), ",", ((kotlin.jvm.functions.Function1) entity -> RescueCaptureFeature.resolveTextForEntity((Entity) entity)))
         );
      }

      switch ((Object) (entity2)) {
         case Display.TextDisplay _ -> {
      sb.append(" text='" + NebulaChatLogger.formatText(((TextDisplay)entity2).getText()) + "'");
         }
         case Display.ItemDisplay _ -> {
      sb.append(" display=" + INSTANCE.resolveEmpty(((ItemDisplay)entity2).getItemStack()));
         }
         case Display.BlockDisplay _ -> {
      sb.append(" display=" + ((BlockDisplay)entity2).getBlockState());
         }
         case null, default -> {}
      }

      return sb.toString();
   }

   private String resolveLabelForCount(int idx) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         Entity entity = level.getEntity(idx);
         if (entity != null) {
            Entity entity2 = entity;
            String path = EntityType.getKey(entity2.getType()).getPath();
            String str = NebulaRuntime.parseTextSecondary(this.resolveLabelForEntitySecondary(entity2));
            String text = path;
            return "#" + idx + " " + text + " '" + str + "'";
         }
      }

      return "#" + idx;
   }

   private String resolveLabelForEntityPrimary(Entity entity) {
      StringBuilder sb = new StringBuilder();
      StringBuilder stringBuilder = sb;
      sb.append(EntityType.getKey(entity.getType()).getPath());
      boolean isInvisible = entity.isInvisible();
      boolean isCurrentlyGlowing = entity.isCurrentlyGlowing();
      String str = INSTANCE.resolveLabelForEntitySecondary(entity);
      boolean flag = isCurrentlyGlowing;
      boolean matched = isInvisible;
      sb.append(" inv=" + matched + " glow=" + flag + " name='" + str + "'");
      if (entity instanceof LivingEntity) {
         Iterable entries = RescueCaptureFeature.EntriesHolder.entries;

         for (Object item : entries) {
            EquipmentSlot equipmentSlot = (EquipmentSlot)item;
            ItemStack itemBySlot = ((LivingEntity)entity).getItemBySlot(equipmentSlot);
            ItemStack stack = !itemBySlot.isEmpty() ? itemBySlot : null;
            if (stack != null) {
               ItemStack stack2 = stack;
               stringBuilder.append(" " + equipmentSlot.name().toLowerCase(Locale.ROOT) + "=" + INSTANCE.resolveEmpty(stack2));
            }
         }
      }

      if (entity instanceof Player) {
         stringBuilder.append(" real=" + MobHeadTextureUtil.matchesPlayerPrimary((Player)entity) + " player='" + ((Player)entity).getName().getString() + "'");
      }

      return sb.toString();
   }

   @Subscribe
   private void onTitle(OverlayTitleEvent.Title title) {
      if (bufferedWriter != null) {
         this.applyLabelPrimary("title", NebulaChatLogger.formatText(title.getText()));
      }
   }

   private void applyPlayer(Player player) {
      String str = this.resolveLabelForVec(player.position());
      String text = "%.1f";
      Object[] objs = new Object[]{player.getYRot()};
      String formatted = String.format(text, objs);
      text = "%.1f";
      objs = new Object[]{player.getXRot()};
      String formatted2 = String.format(text, objs);
      boolean flag = player.onGround();
      boolean isSprinting = player.isSprinting();
      boolean isShiftKeyDown = player.isShiftKeyDown();
      String text2 = this.resolveEmpty(player.getMainHandItem());
      String text3 = this.resolveLabelForVec(player.getDeltaMovement());
      boolean matched = isShiftKeyDown;
      boolean matched2 = isSprinting;
      boolean matched3 = flag;
      String text4 = formatted2;
      String text5 = formatted;
      String text6 = str;
      this.applyLabel(
         "self",
         "pos=" + text6 + " yaw=" + text5 + " pitch=" + text4 + " ground=" + matched3 + " sprint=" + matched2 + " sneak=" + matched + " v=" + text3 + " held=" + text2
      );
   }

   public static final boolean matchesPlayer(Player player, LivingEntity livingEntity) {
      return livingEntity != player && !(livingEntity instanceof ArmorStand) && (double)livingEntity.distanceTo(player) < 64.0;
   }

   private void applyPlayerPrimary(Player player) {
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level != null) {
         ClientLevel level2 = level;
         BlockPos pos = player.blockPosition();
         int idx = pos.getX() - 96;
         int index = pos.getX() + 96;
         int index2 = pos.getZ() - 96;
         int index3 = pos.getZ() + 96;
         Iterable intRange = new IntRange(idx >> 4, index >> 4);
         Collection list = new ArrayList();
         int index4 = 0;
         Iterator it = intRange.iterator();

         while (it.hasNext()) {
            int index5 = ((IntIterator)it).nextInt();
            int index6 = index5;
            Iterable intRange2 = new IntRange(index2 >> 4, index3 >> 4);
            Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(intRange2, 10));
            Iterator it2 = intRange2.iterator();

            while (it2.hasNext()) {
               int index7 = ((IntIterator)it2).nextInt();
               list2.add(TuplesKt.to(index6, index7));
            }

            Iterable iterable = (List)list2;
            CollectionsKt.addAll(list, iterable);
         }

         List list3 = (List)list;
         Iterable iterable2 = list3;
         int index8;
         if (iterable2 instanceof Collection && ((Collection)iterable2).isEmpty()) {
            index8 = 0;
         } else {
            int index9 = 0;

            for (Object item : iterable2) {
               Pair pair = (Pair)item;
               if (level2.hasChunk(((Number)pair.getFirst()).intValue(), ((Number)pair.getSecond()).intValue())) {
                  if (++index9 < 0) {
                     CollectionsKt.throwCountOverflow();
                  }
               }
            }

            index8 = index9;
         }

         int index10 = index8;
         if (index10 >= list3.size() || timestamp - timestampSecondary >= 400L) {
            enabled = true;
            LinkedHashMap map = new LinkedHashMap();
            short[] shortVals = new short[(index - idx + 1) * 86 * (index3 - index2 + 1)];
            MutableBlockPos mutableBlockPos = new MutableBlockPos();
            index4 = 0;
            for (int index11 = idx; index11 <= index; index11++) {
                  for (int i = 95; i < 181; i++) {
                     for (int index12 = index2; index12 <= index3; index12++) {
                           short[] shortVals2 = shortVals;
                           int index13 = index4++;
                           Map map2 = map;
                           BlockState blockState = level2.getBlockState(mutableBlockPos.set(index11, i, index12));
                           Object obj = map2.get(blockState);
                           Object item3;
                           if (obj == null) {
                              int index14 = index13;
                              Integer count = map.size();
                              shortVals2 = shortVals;
                              index13 = index14;
                              map2.put(blockState, count);
                              item3 = count;
                           } else {
                              item3 = obj;
                           }

                           shortVals2[index13] = (short)((Number)item3).intValue();
                     }
                  }

            }

            File file = FilesKt.resolve(this.resolveRescueCaptures(), label + ".blocks.gz");
            Iterable keys = map.keySet();
            Collection list4 = new ArrayList(CollectionsKt.collectionSizeOrDefault(keys, 10));

            for (Object item2 : keys) {
               BlockState blockState2 = (BlockState)item2;
               list4.add(blockState2.toString());
            }

            List list5 = (List)list4;
            String name = file.getName();
            String str = this.resolveLabelForBlockPos(pos);
            int count2 = list3.size();
            int count3 = list5.size();
            int index15 = count2;
            String text = str;
            String text2 = name;
            this.applyLabelPrimary(
               "snapshot",
               "file="
                  + text2
                  + " entry="
                  + text
                  + " box="
                  + idx
                  + ",95,"
                  + index2
                  + ".."
                  + index
                  + ",180,"
                  + index3
                  + " chunks="
                  + index10
                  + "/"
                  + index15
                  + " palette="
                  + count3
            );
            KotlinReflectBridge.ThreadsKt_thread$default(
               false, true, null, "RescueCapture", 0, ((kotlin.jvm.functions.Function0) () -> RescueCaptureFeature.onFile(file, idx, index2, index, index3, list5, shortVals)), 21, null
            );
         }
      }
   }

   private void applyPacket(Packet packet, Player player) {
      switch ((Object) (packet)) {
         case ClientboundSetEntityMotionPacket _ -> {
      if (((ClientboundSetEntityMotionPacket)packet).id() == player.getId()) {
               this.applyLabelPrimary("velocity", this.resolveLabelForVec(((ClientboundSetEntityMotionPacket)packet).movement()));
            }
         }
         case ClientboundPlayerPositionPacket _ -> {
      String str = this.resolveLabelForVecPrimary(player.position());
      String text = this.resolveLabelForVecPrimary(((ClientboundPlayerPositionPacket)packet).change().position());
      Set set = ((ClientboundPlayerPositionPacket)packet).relatives();
      String text2 = text;
      String text3 = str;
      this.applyLabelPrimary("teleport", "from=" + text3 + " to=" + text2 + " relatives=" + set);
         }
         case ClientboundHurtAnimationPacket _ -> {
      if (((ClientboundHurtAnimationPacket)packet).id() == player.getId()) {
               String text4 = "%.1f";
               Object[] objs = new Object[]{((ClientboundHurtAnimationPacket)packet).yaw()};
               String formatted = String.format(text4, objs);
               text4 = "%.1f";
               objs = new Object[]{player.getHealth()};
               this.applyLabelPrimary("hurt", "yaw=" + formatted + " health=" + String.format(text4, objs));
            }
         }
         case ClientboundEntityEventPacket _ -> {
      ClientboundEntityEventPacket clientboundEntityEventPacket = (ClientboundEntityEventPacket)packet;
      ClientLevel level = MinecraftAccessor.getLevel();
      if (level == null) {
               return;
            }
      Entity entity = clientboundEntityEventPacket.getEntity(level);
      LivingEntity livingEntity = entity instanceof LivingEntity ? (LivingEntity)entity : null;
      if (!(entity instanceof LivingEntity)) {
               return;
            }
      LivingEntity livingEntity2 = livingEntity;
      if (livingEntity2 instanceof ArmorStand || (double)livingEntity2.distanceTo(player) > 64.0) {
               return;
            }
      this.applyLabelPrimary("event", this.resolveLabelForCount(livingEntity2.getId()) + " id=" + ((ClientboundEntityEventPacket)packet).getEventId());
         }
         case ClientboundUpdateAttributesPacket _ -> {
      if (((ClientboundUpdateAttributesPacket)packet).getEntityId() == player.getId()) {
               Iterable values = ((ClientboundUpdateAttributesPacket)packet).getValues();
               Iterator it = values.iterator();

               Object obj;
               obj = null;
               while (it.hasNext()) {

                  Object item = it.next();
                  AttributeSnapshot attributeSnapshot = (AttributeSnapshot)item;
                  if (Objects.equals(attributeSnapshot.attribute(), Attributes.MOVEMENT_SPEED)) {
                     obj = (RescueCaptureFeature)item;
                     break;
                  }
               }

               obj = (AttributeSnapshot)obj;
               if ((AttributeSnapshot)obj != null) {
                  AttributeSnapshot attributeSnapshot2 = (AttributeSnapshot)obj;
                  obj = INSTANCE;
                  String formatted2 = KotlinStringUtils.joinToString(attributeSnapshot2.modifiers(), ",", ((kotlin.jvm.functions.Function1) attributeModifier -> RescueCaptureFeature.computeTextExtra((AttributeModifier) attributeModifier)));
                  double value = attributeSnapshot2.base();
                  ((RescueCaptureFeature)(obj)).applyLabel("speed", "base=" + value + " modifiers=" + formatted2);
               }
            }
         }
         case ClientboundLevelParticlesPacket _ -> {
      Vec3 vec = new Vec3(
               ((ClientboundLevelParticlesPacket)packet).getX(), ((ClientboundLevelParticlesPacket)packet).getY(), ((ClientboundLevelParticlesPacket)packet).getZ()
            );
      if (vec.distanceTo(player.position()) > 48.0) {
               return;
            }
      Map map = orderedMap;
      String text5 = BuiltInRegistries.PARTICLE_TYPE.getKey(((ClientboundLevelParticlesPacket)packet).getParticle().getType())
               + " n="
               + ((ClientboundLevelParticlesPacket)packet).getCount();
      boolean flag = false;
      Object item2 = map.get(text5);
      Object item3;
      if (item2 == null) {
               RescueCaptureFeature.OrderedSetHolder orderedSetHolder = new RescueCaptureFeature.OrderedSetHolder();
               map.put(text5, orderedSetHolder);
               item3 = orderedSetHolder;
            } else {
               item3 = item2;
            }
      ((RescueCaptureFeature.OrderedSetHolder)item3).applyVec(vec);
         }
         case null, default -> {}
      }
   }

   @Subscribe
   private void onChanged(BlockUpdateEvent.Changed changed) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         if (bufferedWriter != null && !(WorldUtils.centerOf(changed.getPos()).distanceTo(player2.position()) > 48.0)) {
            this.applyLabelPrimary(
               "block", this.resolveLabelForBlockPos(changed.getPos()) + " " + this.resolveLabelForBlockState(changed.getOldState()) + " -> " + this.resolveLabelForBlockState(changed.getNewState())
            );
         }
      }
   }

   public static final CharSequence computeText(MobEffectInstance mobEffectInstance) {
      return mobEffectInstance.getEffect().getRegisteredName() + ":" + mobEffectInstance.getAmplifier();
   }


   @Subscribe
   private void onEnd(ClientTickEvent.End end) {
      if (!this.getEnabled()) {
         this.updateStateFallback();
      } else {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            if (this.isReady()) {
               if (bufferedWriter == null) {
                  this.applyLabel("in " + SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT());
               }

               if (timestampSecondary < 0L) {
                  timestampSecondary = timestamp;
               }

               timestampPrimary = timestamp + (long)1200;
            } else {
               timestampSecondary = -1L;
            }

            if (bufferedWriter != null) {
               if (timestamp > timestampPrimary) {
                  this.updateStateFallback();
               } else {
                  this.applyPlayer(player2);
                  this.applyPlayerSecondary(player2);
                  this.applyLabel("area", SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT());
                  if (timestamp % (long)2 == 0L) {
                     this.applyPlayerFallback(player2);
                  }

                  if (timestamp % (long)20 == 0L) {
                     this.handleHotbar(player2);
                  }

                  if (timestamp % (long)20 == 0L) {
                     this.updateStatePrimary();
                  }

                  if (this.isReady() && !enabled && timestamp - timestampSecondary >= 60L) {
                     this.applyPlayerPrimary(player2);
                  }

                  this.updateStateSecondary();
               }
            }
         }
      }
   }

   @Subscribe
   private void onScoreboardUpdateEvent(ScoreboardUpdateEvent scoreboardUpdateEvent) {
      if (bufferedWriter != null) {
         this.updateState();
      }
   }




   @Subscribe(
      priority = 6000
   )
   private void onStart(ClientTickEvent.Start start) {
      int idx = ((int)(timestamp++));
   }

   private void handleHotbar(Player player) {
      this.applyLabel(
         "hotbar",
         KotlinStringUtils.joinToString(new IntRange(0, 8), " ", ((kotlin.jvm.functions.Function1) number -> RescueCaptureFeature.resolveTextForPlayer(player, ((java.lang.Number) number).intValue())))
      );
      this.applyLabel(
         "effects",
         KotlinStringUtils.joinToString(player.getActiveEffects(), " ", ((kotlin.jvm.functions.Function1) mobEffectInstance -> RescueCaptureFeature.computeText((MobEffectInstance) mobEffectInstance)))
      );
      String str = "%.4f";
      Object[] objs = new Object[]{player.getAttributeValue(Attributes.MOVEMENT_SPEED)};
      this.applyLabel("walkspeed", String.format(str, objs));
      this.updateState();
   }

   private String resolveLabelForEntitySecondary(Entity entity) {
      String str;
      if (entity instanceof TextDisplay) {
         str = NebulaChatLogger.formatText(((TextDisplay)entity).getText());
      } else {
         Component customName = entity.getCustomName();
         if (customName != null) {
            str = NebulaChatLogger.formatText(customName);
            if (str != null) {
               return str;
            }
         }

         str = "";
      }

      return str;
   }

   public static final CharSequence computeTextAlt(TabListStateTracker.SidebarLine sidebarLine) {
      return NebulaChatLogger.formatText(sidebarLine.getName());
   }

   public static final Unit resolveDebug(String str, String str2) {
      INSTANCE.applyLabelPrimary("debug", str + ": " + str2);
      return Unit.INSTANCE;
   }

   private boolean isReady() {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE) {
         Iterable iterable = items;
         boolean flag;
         if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
            flag = false;
         } else {
            Iterator it = iterable.iterator();

            flag = false;
            while (it.hasNext()) {

               Object obj = it.next();
               String str = (String)obj;
               if (SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT().contains(str)) {
                  flag = true;
                  break;
               }
            }
         }

         if (flag) {
            return true;
         }
      }

      return false;
   }

   private void updateState() {
      TabListStateTracker.Sidebar nestedState = TabListStateTracker.INSTANCE.getNestedState();
      if (nestedState != null) {
         TabListStateTracker.Sidebar sidebar = nestedState;
         this.applyLabel(
            "sidebar",
            NebulaChatLogger.formatText(sidebar.getTitle())
               + " || "
               + KotlinStringUtils.joinToString(sidebar.getLines(), " | ", ((kotlin.jvm.functions.Function1) sidebarLine -> RescueCaptureFeature.computeTextAlt((TabListStateTracker.SidebarLine) sidebarLine)))
         );
      }
   }

   private File resolveRescueCaptures() {
      File file = FilesKt.resolveSibling(DebugLogStore.INSTANCE.getDebugLogs(), "rescue_captures");
      file.mkdirs();
      return file;
   }

   private void applyLabel(String str, String str2) {
      if (bufferedWriter != null && !Objects.equals(cacheMapSecondary.get(str), str2)) {
         cacheMapSecondary.put(str, str2);
         this.applyLabelPrimary(str, str2);
      }
   }

   private String resolveLabelForVec(Vec3 vec) {
      String str = "%.4f,%.4f,%.4f";
      Object[] objs = new Object[]{vec.x, vec.y, vec.z};
      return String.format(str, objs);
   }

   private void updateStatePrimary() {
      Map map = orderedMap;

      for (Entry entry : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
         String key = (String)entry.getKey();
         RescueCaptureFeature.OrderedSetHolder value = (RescueCaptureFeature.OrderedSetHolder)entry.getValue();
         INSTANCE.applyLabelPrimary("particle", key + " " + value);
      }

      orderedMap.clear();
   }

   private synchronized void updateStateSecondary() {

      try {
         Object rescueCaptureFeature = this;
         Unit unit;
         if (bufferedWriter != null) {
            bufferedWriter.flush();
            unit = Unit.INSTANCE;
         } else {
            unit = null;
         }

         rescueCaptureFeature = KotlinResultUtils.of(unit);
      } catch (Throwable throwable) {
         Object obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }
   }

   private void applyPlayerSecondary(Player player) {
      Sequence sequence = MobHeadTextureUtil.getSequence();
      sequence = SequencesKt.filter(SequencesKt.filter(sequence, RescueCaptureFeature.ConsumerCallback.INSTANCE), ((kotlin.jvm.functions.Function1) livingEntity -> RescueCaptureFeature.matchesPlayer(player, (LivingEntity) livingEntity)));

      for (Object item : KotlinResultUtils.iterable(sequence)) {
         LivingEntity livingEntity2 = (LivingEntity)item;
         if ((!(livingEntity2 instanceof Player) || (!MobHeadTextureUtil.matchesPlayerPrimary(livingEntity2 instanceof Player ? (Player)livingEntity2 : null)))
            || timestamp % (long)10 == 0L) {
            String str = INSTANCE.resolveLabelForVecPrimary(livingEntity2.position());
            String text = "%.1f";
            Object[] objs = new Object[]{livingEntity2.getYRot()};
            String formatted = String.format(text, objs);
            text = "%.1f";
            objs = new Object[]{livingEntity2.yHeadRot};
            String formatted2 = String.format(text, objs);
            text = "%.1f";
            objs = new Object[]{livingEntity2.getXRot()};
            String formatted3 = String.format(text, objs);
            String text2 = formatted2;
            String text3 = formatted;
            String text4 = str;
            String text5 = "pos=" + text4 + " yaw=" + text3 + " head=" + text2 + " pitch=" + formatted3;
            if (!Objects.equals(cacheMapPrimary.put(livingEntity2.getId(), text5), text5)) {
               INSTANCE.applyLabelPrimary("move", "#" + livingEntity2.getId() + " " + text5);
            }
         }
      }
   }


   private synchronized void applyLabel(String str) {

      try {
         label = "rescue-" + LocalDateTime.now().format(yyyyMMdd);
         File file = FilesKt.resolve(this.resolveRescueCaptures(), label + ".log");
         Charset UTF_8 = Charsets.UTF_8;
         short mask = 8192;
         Writer outputStreamWriter = new OutputStreamWriter(new FileOutputStream(file), UTF_8);
         BufferedWriter bufferedWriter2 = outputStreamWriter instanceof BufferedWriter ? (BufferedWriter)outputStreamWriter : new BufferedWriter(outputStreamWriter, mask);
         bufferedWriter = bufferedWriter2;
         timestampPrimary = timestamp + (long)1200;
         enabled = false;
         tickCounter = 0;
         DebugLogStore.INSTANCE.setComposableContent(function);
         ShutdownHookManager.INSTANCE.registerShutdownHook(new RescueCaptureFeature.BufferedWriterTask(this, bufferedWriter2, null));
         SkyBlockProfileTracker.Stage entry = SkyBlockProfileTracker.INSTANCE.getEntry();
         String deferred_text = SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT();
         String fallback_text = SkyBlockProfileTracker.INSTANCE.getFALLBACK_TEXT();
         String text = SkyBlockProfileTracker.INSTANCE.getTEXT();
         String text2 = deferred_text;
         SkyBlockProfileTracker.Stage stage = entry;
         this.applyLabelPrimary("start", str + " location=" + stage + " area=" + text2 + " server=" + text + " mode=" + fallback_text);
         NebulaChatLogger.processText("Rescue Capture", "Capturing to " + file.getAbsolutePath());
         Object obj = KotlinResultUtils.of(Unit.INSTANCE);
      } catch (Throwable throwable) {
         Object item = KotlinResultUtils.of(ResultKt.createFailure(throwable));
      }
   }

   public static final Unit onFile(File file, int idx, int offset, int step, int cursor, List list, short[] shortVals) {

      Object obj;
      try {
         OutputStream gzipOutputStream = new GZIPOutputStream(new FileOutputStream(file));
         short mask = 8192;
         Closeable dataOutputStream = new DataOutputStream(gzipOutputStream instanceof BufferedOutputStream ? (BufferedOutputStream)gzipOutputStream : new BufferedOutputStream(gzipOutputStream, mask));
         Throwable ex = null;

         try {
            DataOutputStream dataOutputStream2 = (DataOutputStream)dataOutputStream;
            dataOutputStream2.writeUTF("NBRESCUE1");
            Integer[] intVals = new Integer[]{idx, 95, offset, step, 180, cursor};
            Iterable iterable = CollectionsKt.listOf(intVals);

            for (Object item : iterable) {
               int index = ((Number)item).intValue();
               dataOutputStream2.writeInt(index);
            }

            dataOutputStream2.writeInt(list.size());
            Iterable iterable2 = list;

            for (Object item2 : iterable2) {
               String str = (String)item2;
               dataOutputStream2.writeUTF(str);
            }

            short[] shortVals2 = shortVals;
            int index2 = 0;

            for (int i = shortVals.length; index2 < i; index2++) {
               short mask2 = shortVals2[index2];
               dataOutputStream2.writeShort(mask2);
            }

         } catch (Throwable throwable) {
            ex = throwable;
            throw throwable;
         } finally {
            CloseableKt.closeFinally(dataOutputStream, ex);
         }

         obj = KotlinResultUtils.of(Unit.INSTANCE);
      } catch (Throwable throwable2) {
         obj = KotlinResultUtils.of(ResultKt.createFailure(throwable2));
      }

      Throwable ex2 = KotlinResultUtils.exceptionOrNull(obj);
      if (ex2 != null) {
         obj = ex2;
         INSTANCE.applyLabelPrimary("snapshot", "write failed " + obj);
      }

      return Unit.INSTANCE;
   }

   public static final CharSequence computeTextExtra(AttributeModifier attributeModifier) {
      return attributeModifier.id().getPath() + ":" + attributeModifier.amount() + ":" + attributeModifier.operation();
   }

   public static final boolean matchesPlayerAlt(Player player, Entity entity) {
      return entity != player && (double)entity.distanceTo(player) < 64.0;
   }

   @Override
   public SettingCategory getSettingCategory() {
      return rescueCaptureCategory;
   }

   @Subscribe(
      priority = 6000
   )
   private void onReceive(ChatEvent.Receive receive) {
      if (this.getEnabled()) {
         String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
         if (bufferedWriter == null && SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.CRIMSON_ISLE) {
            Iterable iterable = itemsPrimary;
            boolean flag;
            if (iterable instanceof Collection && ((Collection)iterable).isEmpty()) {
               flag = false;
            } else {
               Iterator it = iterable.iterator();

               flag = false;
               while (it.hasNext()) {

                  Object obj = it.next();
                  String text = (String)obj;
                  if (str.startsWith(text)) {
                     flag = true;
                     break;
                  }
               }
            }

            if (flag) {
               this.applyLabel("chat");
            }
         }

         if (bufferedWriter != null) {
            this.applyLabelPrimary("chat", NebulaChatLogger.formatText(receive.getMessage()));
         }
      }
   }


   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (bufferedWriter != null) {
         this.applyLabelPrimary("world", worldChangeEvent.getWorld() == null ? "disconnected" : "changed");
         cacheMap.clear();
         cacheMapPrimary.clear();
      }
   }




   @Override
   public Role getRequiredRole() {
      return role;
   }






   @Subscribe
   private void onActionBarTitle(OverlayTitleEvent.ActionBarTitle actionBarTitle) {
      if (bufferedWriter != null) {
         this.applyLabel("actionbar", NebulaChatLogger.formatText(actionBarTitle.getText()));
      }
   }

   @Subscribe
   private void onSoundPlayEvent(SoundPlayEvent soundPlayEvent) {
      LocalPlayer player = MinecraftAccessor.getPlayer();
      if (player != null) {
         LocalPlayer player2 = player;
         if (bufferedWriter != null) {
            Vec3 vec = new Vec3(soundPlayEvent.getSound().getX(), soundPlayEvent.getSound().getY(), soundPlayEvent.getSound().getZ());
            if (!(vec.distanceTo(player2.position()) > 48.0)) {
               Identifier identifier = soundPlayEvent.getSound().getIdentifier();
               String str = "%.2f";
               Object[] objs = new Object[]{soundPlayEvent.getVolume()};
               String formatted = String.format(str, objs);
               str = "%.3f";
               objs = new Object[]{soundPlayEvent.getPitch()};
               String formatted2 = String.format(str, objs);
               String text = this.resolveLabelForVecPrimary(vec);
               String text2 = formatted2;
               String text3 = formatted;
               this.applyLabelPrimary("sound", identifier + " v=" + text3 + " p=" + text2 + " at " + text);
            }
         }
      }
   }

   @Subscribe
   private void onChatSend(ChatEvent.ChatSend chatSend) {
      if (bufferedWriter != null) {
         this.applyLabelPrimary("command", chatSend.getMessage());
      }
   }

   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(RescueCaptureFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(
            RescueCaptureFeature.class, "mark", "getMark()Lzip/nebula/client/config/setting/Keybind;", 0
         )
      };
      DELEGATED_PROPERTIES = kPropertys;
      String[] strs = new String[]{"Bastion", "Cathedral"};
      items = CollectionsKt.listOf(strs);
      String[] strs2 = new String[]{"[NPC] Rescue Recruiter:", "[NPC] Undercover Agent:"};
      itemsPrimary = CollectionsKt.listOf(strs2);
   }

   @Subscribe(
      priority = Integer.MIN_VALUE
   )
   private void onSend(PacketEvent.Send send) {
      if (bufferedWriter != null) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            Packet packet = send.getPacket();
            String str;
            switch ((Object) (packet)) {
               case ServerboundAttackPacket _ -> {
      str = "attack " + this.resolveLabelForCount(((ServerboundAttackPacket)packet).entityId()) + " held=" + this.resolveEmpty(player2.getMainHandItem());
               }
               case ServerboundInteractPacket _ -> {
      String text = this.resolveLabelForCount(((ServerboundInteractPacket)packet).entityId());
      InteractionHand interactionHand = ((ServerboundInteractPacket)packet).hand();
      String text2 = this.resolveEmpty(player2.getMainHandItem());
      InteractionHand interactionHand2 = interactionHand;
      String text3 = text;
      str = "interact " + text3 + " hand=" + interactionHand2 + " held=" + text2;
               }
               case ServerboundUseItemPacket _ -> {
      str = "use "
                     + ((ServerboundUseItemPacket)packet).getHand()
                     + " held="
                     + this.resolveEmpty(player2.getItemInHand(((ServerboundUseItemPacket)packet).getHand()));
               }
               case ServerboundUseItemOnPacket _ -> {
      String text4 = this.resolveLabelForBlockPos(((ServerboundUseItemOnPacket)packet).getHitResult().getBlockPos());
      Direction direction = ((ServerboundUseItemOnPacket)packet).getHitResult().getDirection();
      String text5 = this.resolveEmpty(player2.getItemInHand(((ServerboundUseItemOnPacket)packet).getHand()));
      Direction direction2 = direction;
      String text6 = text4;
      str = "useOn " + text6 + " face=" + direction2 + " held=" + text5;
               }
               case null, default -> {
      return;
               }
            }

            String text7 = str;
            this.applyLabelPrimary("send", text7 + (send.isCancelled() ? " CANCELLED" : ""));
         }
      }
   }

   public static final CharSequence resolveTextForPlayer(Player player, int idx) {
      return idx + "=" + INSTANCE.resolveEmpty(player.getInventory().getItem(idx));
   }

   public static final CharSequence resolveTextForEntity(Entity entity) {
      return "#" + entity.getId();
   }

   private String resolveLabelForBlockPos(BlockPos pos) {
      return pos.getX() + "," + pos.getY() + "," + pos.getZ();
   }

   private String resolveLabelForVecPrimary(Vec3 vec) {
      String str = "%.2f,%.2f,%.2f";
      Object[] objs = new Object[]{vec.x, vec.y, vec.z};
      return String.format(str, objs);
   }

   private String resolveLabelForBlockState(BlockState blockState) {
      return (StringsKt.removePrefix(blockState.toString(), "Block{minecraft:")).replace("}", "");
   }

   public static final Unit resolveMark(boolean flag) {
      if (flag && bufferedWriter != null) {
         int idx = tickCounter++;
         INSTANCE.applyLabelPrimary("mark", "#" + tickCounter);
         NebulaChatLogger.processText("Rescue Capture", "Mark #" + tickCounter);
      }

      return Unit.INSTANCE;
   }

   @Subscribe
   private void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (bufferedWriter != null) {
         this.applyLabelPrimary("menu", "'" + inventoryOpened.getInventory().getText() + "' slots=" + inventoryOpened.getInventory().getPrimaryCount());
      }
   }

   @Subscribe
   private void onPre(PacketProcessEvent.Pre pre) {
      if (bufferedWriter != null) {
         LocalPlayer player = MinecraftAccessor.getPlayer();
         if (player != null) {
            LocalPlayer player2 = player;
            Packet packet = pre.getPacket();
            if (packet instanceof ClientboundBundlePacket) {
               Iterable iterable = ((ClientboundBundlePacket)packet).subPackets();

               for (Object item : iterable) {
                  Packet packet2 = (Packet)item;
                  INSTANCE.applyPacket(packet2, player2);
               }
            } else {
               this.applyPacket(packet, player2);
            }
         }
      }
   }

   private void applyPlayerFallback(Player player) {
      HashSet set = new HashSet();
      Sequence sequence = SequencesKt.filter(MobHeadTextureUtil.getSequence(), ((kotlin.jvm.functions.Function1) entity -> RescueCaptureFeature.matchesPlayerAlt(player, (Entity) entity)));

      for (Object item : KotlinResultUtils.iterable(sequence)) {
         Entity entity2 = (Entity)item;
         set.add(entity2.getId());
         String str = INSTANCE.resolveLabelForEntityPrimary(entity2);
         String text = (String)cacheMap.get(entity2.getId());
         if (text == null) {
            INSTANCE.applyLabelPrimary("appear", INSTANCE.resolveLabelForEntity(entity2));
         } else if (!Objects.equals(text, str)) {
            INSTANCE.applyLabelPrimary("update", INSTANCE.resolveLabelForEntity(entity2));
         }

         cacheMap.put(entity2.getId(), str);
      }

      Iterable keys = cacheMap.keySet();
      Collection list = new ArrayList();

      for (Object item2 : keys) {
         Integer intVal = (Integer)item2;
         if (!set.contains(intVal)) {
            list.add(item2);
         }
      }

      Iterable iterable = (List)list;

      for (Object item3 : iterable) {
         Integer intVal2 = (Integer)item3;
         INSTANCE.applyLabelPrimary("gone", "#" + intVal2 + " " + cacheMap.get(intVal2));
         cacheMap.remove(intVal2);
         cacheMapPrimary.remove(intVal2);
      }
   }

   @Subscribe
   private void onSubTitle(OverlayTitleEvent.SubTitle subTitle) {
      if (bufferedWriter != null) {
         this.applyLabelPrimary("subtitle", NebulaChatLogger.formatText(subTitle.getText()));
      }
   }

   public final boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

   private synchronized void applyLabelPrimary(String str, String str2) {
      try {
      if (bufferedWriter != null) {
         BufferedWriter bufferedWriter2 = bufferedWriter;
         bufferedWriter2.write(
            LocalTime.now().format(dateTimeFormatter)
               + "\t"
               + timestamp
               + "\t"
               + str
               + "\t"
               + str2.replace("\n", "\\n")
         );
         bufferedWriter2.newLine();
      }
   
      } catch (Throwable _sneaky) { throw KotlinResultUtils.sneakyThrow(_sneaky); }
   }


   private synchronized void updateStateFallback() {
      if (bufferedWriter != null) {
         BufferedWriter bufferedWriter2 = bufferedWriter;
         this.updateStatePrimary();
         this.applyLabelPrimary("end", "marks=" + tickCounter);
         bufferedWriter = null;
         if (DebugLogStore.INSTANCE.getComposableContent() == function) {
            DebugLogStore.INSTANCE.setComposableContent(null);
         }


         try {
            Object rescueCaptureFeature = this;
            bufferedWriter2.close();
            rescueCaptureFeature = KotlinResultUtils.of(Unit.INSTANCE);
         } catch (Throwable throwable) {
            Object obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         cacheMap.clear();
         cacheMapPrimary.clear();
         cacheMapSecondary.clear();
         timestampPrimary = -1L;
         NebulaChatLogger.processText("Rescue Capture", "Capture saved.");
      }
   }

   private String resolveEmpty(ItemStack stack) {
      if (stack.isEmpty()) {
         return "empty";
      } else {
         CharSequence str = SkyBlockItemUtils.resolveText(stack);
         Object obj;
         if (str.length() == 0) {
            obj = BuiltInRegistries.ITEM.getKey(stack.getItem()).getPath();
         } else {
            obj = str;
         }

         String text = (String)obj;
         return stack.getCount() > 1 ? text + " x" + stack.getCount() : text;
      }
   }

   public static final class BufferedWriterTask extends SuspendLambda implements Function1<Object, Object> {
      public int label;
      public final RescueCaptureFeature owner;
      public final BufferedWriter bufferedWriter;

      public BufferedWriterTask(RescueCaptureFeature owner2, BufferedWriter bufferedWriter2, Continuation continuation) {
         super(1, continuation);
         this.owner = owner2;
         this.bufferedWriter = bufferedWriter2;
      }

      @Override
      public final Object invokeSuspend(Object obj) {
         switch (this.label) {
            case 0:
               ResultKt.throwOnFailure(obj);
               RescueCaptureFeature owner2 = this.owner;
               BufferedWriter bufferedWriter2 = this.bufferedWriter;

               try {
                  bufferedWriter2.close();
                  Object item = KotlinResultUtils.of(Unit.INSTANCE);
               } catch (Throwable throwable) {
                  Object item2 = KotlinResultUtils.of(ResultKt.createFailure(throwable));
               }

               return Unit.INSTANCE;
            default:
               throw new IllegalStateException("call to 'resume' before 'invoke' with coroutine");
         }
      }

      @Override
      public final Continuation create(Continuation continuation) {
         return new RescueCaptureFeature.BufferedWriterTask(this.owner, this.bufferedWriter, continuation);
      }

      public final Object executeAsync(Continuation continuation) {
         return ((RescueCaptureFeature.BufferedWriterTask)this.create(continuation)).invokeSuspend(Unit.INSTANCE);
      }

      @Override
      public Object invoke(Object obj) {
         return this.executeAsync((Continuation)obj);
      }
   }

   public static final class ConsumerCallback implements Function1 {
      public static final RescueCaptureFeature.ConsumerCallback INSTANCE = new RescueCaptureFeature.ConsumerCallback();

      public final Boolean resolveFlagForPayload(Object obj) {
         return obj instanceof LivingEntity;
      }

      @Override
      public Object invoke(Object obj) {
         return this.resolveFlagForPayload(obj);
      }
   }

   public static final class EntriesHolder {
      public static final EnumEntries entries = EnumEntriesKt.enumEntries(EquipmentSlot.values());
   }

   public static final class OrderedSetHolder {
      public int tickCounter;
      public final LinkedHashSet orderedSet = new LinkedHashSet();

      public final void applyVec(Vec3 vec) {
         int idx = this.tickCounter++;
         if (this.orderedSet.size() < 6) {
            Collection orderedSet2 = this.orderedSet;
            String str = "%.1f,%.1f,%.1f";
            Object[] objs = new Object[]{vec.x, vec.y, vec.z};
            str = String.format(str, objs);
            orderedSet2.add(str);
         }
      }

      @Override
      public String toString() {
         int tickCounter2 = this.tickCounter;
         String str = KotlinStringUtils.joinToString(this.orderedSet, " ");
         String text = this.tickCounter > this.orderedSet.size() ? " ..." : "";
         String text2 = str;
         int idx = tickCounter2;
         return "x" + idx + " at " + text2 + text;
      }
   }
}
