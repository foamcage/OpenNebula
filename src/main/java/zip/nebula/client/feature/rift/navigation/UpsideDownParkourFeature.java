package zip.nebula.client.feature.rift.navigation;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.Set;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.internal.ProgressionUtilKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.PropertyReference1Impl;
import kotlin.reflect.KClass;
import kotlin.reflect.KProperty;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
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
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.RenderEvents.Render3DEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.mining.commissions.ForgeSetup;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.skills.RiftModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.math.SpatialRegion;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.render.WorldRender3D;
public final class UpsideDownParkourFeature implements FeatureBase {
   public static final UpsideDownParkourFeature INSTANCE = new UpsideDownParkourFeature();
   public static final KProperty[] DELEGATED_PROPERTIES;
   public static final BlockPos ANCHOR_POS = new BlockPos(-223, 42, -104);
   public static final SettingCategory upsideDownParkourCategory = ConfigManager.getOrCreateCategoryWithDefaults(RiftModule.INSTANCE.getConfigManager(), "Upside Down Parkour", null, 2, null);
   public static final ToggleSetting enabledSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Upside Down Parkour Helper", "Renders platform positions for the Upside Down parkour", null, null, 24, null
   );
   public static final ToggleSetting autoParkourSetting = FeatureBase.booleanSettingWithDefaults(
      INSTANCE, false, "Auto Parkour", "Press Sneak on any route platform to start or stop automatic parkour.", null, null, 24, null
   );
   public static final List ITEMS;
   public static final List ACTIVE_ITEMS;
   public static final RiftParkourNavigator riftParkourNavigator;

   @Subscribe
   private void onReceive(ChatEvent.Receive receive) {
      if (Objects.equals(receive.getMessage().getString(), "OH NO! THE LAVA OOFED YOU BACK TO THE START!")) {
         riftParkourNavigator.updateParkourNavigatorSafe();
      }
   }

   private boolean matchesDownParkour() {
      return SkyBlockProfileTracker.INSTANCE.getEntry() == SkyBlockProfileTracker.Stage.THE_RIFT && StringsKt.contains(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), "Mirrorverse", true);
   }





   @Subscribe
   private void onRender3DEvent(Render3DEvent render3DEvent) {
      if (this.getEnabled() && this.matchesDownParkour()) {
         Color color = new Color(0, 255, 255, 60);
         Color color2 = new Color(0, 255, 255);

         for (BlockPos pos : ((Iterable<BlockPos>)(CollectionsKt.drop(ITEMS, 1)))) {
            for (BlockPos pos2 : ((Iterable<BlockPos>)(this.collectItems(pos)))) {
               WorldRender3D.handleWorldRender(WorldRender3D.INSTANCE, render3DEvent, new AABB(pos2), color, color2, 0.0, false, false, 56, null);
            }
         }
      }
   }

   @Subscribe
   private void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      riftParkourNavigator.updateParkourNavigatorSafe();
   }

   private boolean getAutoParkour() {
      return (Boolean)autoParkourSetting.getValueDelegate(this, DELEGATED_PROPERTIES[1]);
   }

   private List collectItems(BlockPos pos) {
      BlockPos[] posArr = new BlockPos[]{pos.offset(-1, 0, -1), pos.offset(0, 0, -1), pos.offset(-1, 0, 0), pos};
      return CollectionsKt.listOf(posArr);
   }


   @Override
   public SettingCategory getSettingCategory() {
      return upsideDownParkourCategory;
   }











   static {
      KProperty[] kPropertys = new KProperty[]{
         new PropertyReference1Impl(UpsideDownParkourFeature.class, "enabled", "getEnabled()Z", 0),
         new PropertyReference1Impl(UpsideDownParkourFeature.class, "autoParkour", "getAutoParkour()Z", 0)
      };
      DELEGATED_PROPERTIES = kPropertys;
      BlockPos[] posArr = new BlockPos[]{
         new BlockPos(-121, 38, -108),
         new BlockPos(-125, 38, -108),
         new BlockPos(-129, 38, -108),
         new BlockPos(-133, 39, -108),
         new BlockPos(-137, 38, -104),
         new BlockPos(-133, 39, -100),
         new BlockPos(-137, 40, -96),
         new BlockPos(-141, 41, -100),
         new BlockPos(-145, 39, -104),
         new BlockPos(-145, 39, -108),
         new BlockPos(-141, 38, -112),
         new BlockPos(-137, 39, -116),
         new BlockPos(-141, 40, -120),
         new BlockPos(-145, 41, -116),
         new BlockPos(-149, 42, -112),
         new BlockPos(-153, 41, -108),
         new BlockPos(-157, 40, -104),
         new BlockPos(-153, 39, -100),
         new BlockPos(-157, 39, -96),
         new BlockPos(-161, 38, -92),
         new BlockPos(-165, 39, -96),
         new BlockPos(-165, 40, -100),
         new BlockPos(-165, 41, -104),
         new BlockPos(-165, 42, -108),
         new BlockPos(-161, 41, -112),
         new BlockPos(-157, 38, -116),
         new BlockPos(-161, 39, -120),
         new BlockPos(-165, 40, -124),
         new BlockPos(-169, 40, -120),
         new BlockPos(-169, 41, -116),
         new BlockPos(-173, 42, -112),
         new BlockPos(-173, 42, -108),
         new BlockPos(-177, 39, -104),
         new BlockPos(-173, 40, -100),
         new BlockPos(-173, 40, -96),
         new BlockPos(-177, 38, -92),
         new BlockPos(-181, 39, -96),
         new BlockPos(-185, 40, -100),
         new BlockPos(-181, 41, -104),
         new BlockPos(-185, 40, -108),
         new BlockPos(-181, 39, -112),
         new BlockPos(-185, 40, -116),
         new BlockPos(-181, 39, -120),
         new BlockPos(-185, 40, -124),
         new BlockPos(-189, 41, -120),
         new BlockPos(-189, 42, -116),
         new BlockPos(-189, 42, -112),
         new BlockPos(-193, 40, -108),
         new BlockPos(-193, 41, -104),
         new BlockPos(-189, 42, -100),
         new BlockPos(-193, 41, -96),
         new BlockPos(-197, 38, -92),
         new BlockPos(-201, 39, -96),
         new BlockPos(-205, 40, -100),
         new BlockPos(-209, 41, -104),
         new BlockPos(-205, 42, -108),
         new BlockPos(-201, 42, -108),
         new BlockPos(-197, 42, -112),
         new BlockPos(-201, 39, -116),
         new BlockPos(-205, 40, -116),
         new BlockPos(-205, 41, -120),
         new BlockPos(-209, 42, -120),
         new BlockPos(-213, 40, -116),
         new BlockPos(-213, 40, -112),
         new BlockPos(-217, 41, -108),
         new BlockPos(-221, 42, -104)
      };
      ITEMS = CollectionsKt.listOf(posArr);
      List listBuilder = CollectionsKt.createListBuilder();
      List list = listBuilder;
      Iterable iterable = ITEMS;
      Collection list2 = new ArrayList(CollectionsKt.collectionSizeOrDefault(iterable, 10));
      int idx = 0;

      for (Object item : iterable) {
         BlockPos pos = (BlockPos)item;
         list2.add(TuplesKt.to(pos.getX(), pos.getZ()));
      }

      Set set = CollectionsKt.toSet((List)list2);
      Iterator it = ITEMS.iterator();
      if (!it.hasNext()) {
         throw new NoSuchElementException();
      } else {
         BlockPos pos2 = (BlockPos)it.next();
         int index = 0;
         idx = pos2.getY();

         while (it.hasNext()) {
            BlockPos pos3 = (BlockPos)it.next();
            index = pos3.getY();
            if (idx > index) {
               idx = index;
            }
         }

         double doubleVal = (double)idx;
         Iterator it2 = ITEMS.iterator();
         if (!it2.hasNext()) {
            throw new NoSuchElementException();
         } else {
            BlockPos pos4 = (BlockPos)it2.next();
            int offset = 0;
            int y = pos4.getY();

            while (it2.hasNext()) {
               BlockPos pos5 = (BlockPos)it2.next();
               offset = pos5.getY();
               if (y < offset) {
                  y = offset;
               }
            }

            double doubleVal2 = (double)y + 4.0;
            Iterator it3 = ITEMS.iterator();
            if (!it3.hasNext()) {
               throw new NoSuchElementException();
            } else {
               BlockPos pos6 = (BlockPos)it3.next();
               int step = 0;
               offset = pos6.getX();

               while (it3.hasNext()) {
                  BlockPos pos7 = (BlockPos)it3.next();
                  step = pos7.getX();
                  if (offset > step) {
                     offset = step;
                  }
               }

               Iterator it4 = ITEMS.iterator();
               if (!it4.hasNext()) {
                  throw new NoSuchElementException();
               } else {
                  BlockPos pos8 = (BlockPos)it4.next();
                  int cursor = 0;
                  step = pos8.getX();

                  while (it4.hasNext()) {
                     BlockPos pos9 = (BlockPos)it4.next();
                     cursor = pos9.getX();
                     if (step < cursor) {
                        step = cursor;
                     }
                  }

                  int count = offset;
                  offset = ProgressionUtilKt.getProgressionLastElement(offset, step, 4);
                  if (offset <= offset) {
                     while (true) {
                        Iterator it5 = ITEMS.iterator();
                        if (!it5.hasNext()) {
                           throw new NoSuchElementException();
                        }

                        BlockPos pos10 = (BlockPos)it5.next();
                        int limit = 0;
                        int z = pos10.getZ();

                        while (it5.hasNext()) {
                           BlockPos pos11 = (BlockPos)it5.next();
                           limit = pos11.getZ();
                           if (z > limit) {
                              z = limit;
                           }
                        }

                        Iterator it6 = ITEMS.iterator();
                        if (!it6.hasNext()) {
                           throw new NoSuchElementException();
                        }

                        BlockPos pos12 = (BlockPos)it6.next();
                        int bound = 0;
                        limit = pos12.getZ();

                        while (it6.hasNext()) {
                           BlockPos pos13 = (BlockPos)it6.next();
                           bound = pos13.getZ();
                           if (limit < bound) {
                              limit = bound;
                           }
                        }

                        int slot = z;
                        int progressionLastElement = ProgressionUtilKt.getProgressionLastElement(z, limit, 4);
                        if (z <= progressionLastElement) {
                           while (true) {
                              if (!set.contains(TuplesKt.to(count, slot))) {
                                 list.add(
                                    new SpatialRegion.Box(
                                       new AABB((double)count - 1.0, doubleVal, (double)slot - 1.0, (double)count + 1.0, doubleVal2, (double)slot + 1.0)
                                          .inflate(0.3, 0.0, 0.3)
                                    )
                                 );
                              }

                              if (slot == progressionLastElement) {
                                 break;
                              }

                              slot += 4;
                           }
                        }

                        if (count == offset) {
                           break;
                        }

                        count += 4;
                     }
                  }

                  ACTIVE_ITEMS = CollectionsKt.build(listBuilder);
                  Iterable iterable2 = ITEMS;
                  Collection list3 = new ArrayList();

                  for (Object item2 : iterable2) {
                     BlockPos pos14 = (BlockPos)item2;
                     Iterable iterable3 = INSTANCE.collectItems(pos14);
                     CollectionsKt.addAll(list3, iterable3);
                  }

                  Set set2 = CollectionsKt.toSet((List)list3);
                  List list4 = ACTIVE_ITEMS;
                  BlockPos pos15 = ANCHOR_POS;
                  Set set3 = set2;
                  riftParkourNavigator = new RiftParkourNavigator(set3, pos15, list4);
               }
            }
         }
      }
   }

   @Subscribe
   private void onStart(ClientTickEvent.Start start) {
      if (this.getAutoParkour()
         && this.matchesDownParkour()
         && MinecraftAccessor.getPlayer() != null
         && MinecraftAccessor.getLevel() != null
         && MinecraftAccessor.getInstance().gui.screen() == null) {
         riftParkourNavigator.updateParkourNavigator();
      } else {
         riftParkourNavigator.updateParkourNavigatorSafe();
      }
   }

   private boolean getEnabled() {
      return (Boolean)enabledSetting.getValueDelegate(this, DELEGATED_PROPERTIES[0]);
   }

}
