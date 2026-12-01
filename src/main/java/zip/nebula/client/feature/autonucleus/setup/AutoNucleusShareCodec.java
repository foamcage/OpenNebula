package zip.nebula.client.feature.autonucleus.setup;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.Comparator;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Deprecated;
import kotlin.DeprecationLevel;
import kotlin.Lazy;
import kotlin.LazyKt;
import kotlin.LazyThreadSafetyMode;
import kotlin.ResultKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.IntIterator;
import kotlin.collections.MapsKt;
import kotlin.comparisons.ComparisonsKt;
import kotlin.jvm.JvmField;
import kotlin.jvm.JvmStatic;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.ranges.IntRange;
import kotlin.text.StringsKt;
import kotlinx.serialization.DeserializationStrategy;
import kotlinx.serialization.KSerializer;
import kotlinx.serialization.Serializable;
import kotlinx.serialization.SerializationStrategy;
import kotlinx.serialization.UnknownFieldException;
import kotlinx.serialization.builtins.BuiltinSerializersKt;
import kotlinx.serialization.descriptors.SerialDescriptor;
import kotlinx.serialization.encoding.CompositeDecoder;
import kotlinx.serialization.encoding.CompositeEncoder;
import kotlinx.serialization.encoding.Decoder;
import kotlinx.serialization.encoding.Encoder;
import kotlinx.serialization.internal.ArrayListSerializer;
import kotlinx.serialization.internal.BooleanSerializer;
import kotlinx.serialization.internal.EnumsKt;
import kotlinx.serialization.internal.GeneratedSerializer;
import kotlinx.serialization.internal.LinkedHashMapSerializer;
import kotlinx.serialization.internal.PluginExceptionsKt;
import kotlinx.serialization.internal.PluginGeneratedSerialDescriptor;
import kotlinx.serialization.internal.SerializationConstructorMarker;
import kotlinx.serialization.internal.StringSerializer;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.routes.engine.RouteBase;
import zip.nebula.client.feature.routes.engine.SimpleRoute;
import zip.nebula.client.feature.routes.engine.WarpRoute;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.screen.settings.ConfigShareDialog;
import zip.nebula.client.util.io.BlockPosSerializer;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.crystal.CrystalZoneState;
import zip.nebula.client.feature.autonucleus.crystal.NucleusCrystalStage;
import zip.nebula.client.feature.autonucleus.temple.TempleSkipController;
public final class AutoNucleusShareCodec {
   public static final AutoNucleusShareCodec INSTANCE = new AutoNucleusShareCodec();

   private AutoNucleusShareCodec.AltEntry resolveEntry(NucleusLeg nucleusLeg) {
      NucleusRouteSource travel = nucleusLeg.getTravel();
      return new AutoNucleusShareCodec.AltEntry(
         nucleusLeg.getStart(),
         travel instanceof NucleusRouteSource.Recorded
            ? (travel instanceof NucleusRouteSource.Recorded ? (NucleusRouteSource.Recorded)travel : null).getRoute()
            : null
      );
   }

   public final void updateShareCodec() {
      NucleusRouteValidator uiState = LobbySetupFeature.INSTANCE.getUiState();
      if (uiState == null) {
         NebulaChatLogger.processTextSecondary("Auto Nucleus", "There's no setup for this lobby to export. Open it with /nebula nucleus setup.");
      } else {
         NucleusRouteValidator nucleusRouteValidator = uiState;
         Iterable stateList = nucleusRouteValidator.getStateList();
         String label = nucleusRouteValidator.getLabel();
         int idx = 0;
         Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(stateList, 10));
         int index = 0;

         for (Object item : stateList) {
            CrystalZoneState crystalZoneState = (CrystalZoneState)item;
            Map spots = crystalZoneState.getSpots();
            NucleusCrystalStage zone = crystalZoneState.getZone();
            Map map = new LinkedHashMap(MapsKt.mapCapacity(spots.size()));
            Iterable entries = spots.entrySet();
            Map map2 = map;

            for (Object item2 : entries) {
               Entry entry = (Entry)item2;
               Object key = entry.getKey();
               Entry entry2 = (Entry)item2;
               Object obj = key;
               AutoNucleusShareCodec.EntryAlt entryAlt = new AutoNucleusShareCodec.EntryAlt(
                  ((ZoneSpot)entry2.getValue()).getPos(), ((ZoneSpot)entry2.getValue()).getSource()
               );
               map2.put(obj, entryAlt);
            }

            AutoNucleusShareCodec.AltEntry altEntry = INSTANCE.resolveEntry(crystalZoneState.getProgress());
            boolean isVisited = crystalZoneState.isVisited();
            list.add(new AutoNucleusShareCodec.SecondaryEntry(zone, map2, isVisited, altEntry));
         }

         List list2 = (List)list;
         AutoNucleusShareCodec.AltEntry altEntry2 = this.resolveEntry(nucleusRouteValidator.getUiState());
         Map uiStatePrimary = nucleusRouteValidator.getUiStatePrimary();
         AutoNucleusShareCodec.AltEntry altEntry3 = altEntry2;
         List list3 = list2;
         AutoNucleusShareCodec.ZipNebulaSpec zipNebulaSpec = new AutoNucleusShareCodec.ZipNebulaSpec(label, list3, altEntry3, uiStatePrimary);

         Object item3;
         try {
            item3 = this;
            item3 = KotlinResultUtils.of("nbnucleus:"
                  + Base64.getUrlEncoder()
                     .withoutPadding()
                     .encodeToString(
                        ConfigShareDialog.saveData(
                           NebulaRuntime.getCBOR().encodeToByteArray(AutoNucleusShareCodec.ZipNebulaSpec.COMPANION.createSerializer(), zipNebulaSpec)
                        )
                     ));
         } catch (Throwable throwable) {
            item3 = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Throwable ex = KotlinResultUtils.exceptionOrNull(item3);
         if (ex != null) {
            item3 = ex;
            NebulaChatLogger.processTextSecondary("Auto Nucleus", "Couldn't export the setup: " + ((Throwable)item3).getMessage());
         } else {
            String str = (String)item3;
            MinecraftAccessor.getInstance().keyboardHandler.setClipboard(str);
            item3 = new IntRange(0, nucleusRouteValidator.getStateList().size());
            int index2;
            if (item3 instanceof Collection && ((Collection)item3).isEmpty()) {
               index2 = 0;
            } else {
               index = 0;
               Iterator it = ((Iterable)(item3)).iterator();

               while (it.hasNext()) {
                  int index3 = ((IntIterator)it).nextInt();
                  if (nucleusRouteValidator.resolveLegForCount(index3).getTravel() instanceof NucleusRouteSource.Recorded) {
                     if (++index < 0) {
                        CollectionsKt.throwCountOverflow();
                     }
                  }
               }

               index2 = index;
            }

            idx = index2;
            NebulaChatLogger.processTextAlternate(
               "Auto Nucleus", "Copied the setup of " + nucleusRouteValidator.getLabel() + " with " + idx + " recorded route(s). It imports in this lobby only."
            );
         }
      }
   }

   public final void updateShareCodecSecondary() {
      if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.CRYSTAL_HOLLOWS) {
         NebulaChatLogger.processTextSecondary("Auto Nucleus", "Import the setup in the Crystal Hollows lobby it was made in.");
      } else if (Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), AutoNucleusFeature.INSTANCE)) {
         NebulaChatLogger.processTextSecondary("Auto Nucleus", "Stop Auto Nucleus before importing a setup.");
      } else {
         Object zipNebulaSpec = this.resolveEntryExtra(MinecraftAccessor.getInstance().keyboardHandler.getClipboard());
         if (zipNebulaSpec != null) {
            AutoNucleusShareCodec.ZipNebulaSpec zipNebulaSpec2 = ((AutoNucleusShareCodec.ZipNebulaSpec) zipNebulaSpec);
            NucleusRouteValidator theTrip = LobbySetupFeature.INSTANCE.getTheTrip();
            if (!Objects.equals(zipNebulaSpec2.getServer(), theTrip.getLabel())) {
               NebulaChatLogger.processTextSecondary(
                  "Auto Nucleus",
                  "This setup is from lobby "
                     + zipNebulaSpec2.getServer()
                     + " and you're in "
                     + theTrip.getLabel()
                     + ". Its routes and spots only fit the lobby they were made in."
               );
            } else {
               Iterable rows = zipNebulaSpec2.getRows();
               Collection list = new ArrayList(CollectionsKt.collectionSizeOrDefault(rows, 10));

               for (Object item : rows) {
                  AutoNucleusShareCodec.SecondaryEntry secondaryEntry = (AutoNucleusShareCodec.SecondaryEntry)item;
                  list.add(secondaryEntry.getLeg());
               }

               rows = CollectionsKt.plus((List)list, zipNebulaSpec2.getReturnLeg());
               list = new ArrayList();
               int idx = 0;

               for (Object item2 : rows) {
                  AutoNucleusShareCodec.AltEntry altEntry = (AutoNucleusShareCodec.AltEntry)item2;
                  RouteBase route = altEntry.getRoute();
                  if (route != null) {
                     RouteBase routeBase = route;
                     list.add(routeBase);
                  }
               }

               List list2 = (List)list;
               Iterable iterable = list2;
               Iterator it = iterable.iterator();

               zipNebulaSpec = null;
               while (it.hasNext()) {
                     Object obj = it.next();
                     RouteBase routeBase2 = (RouteBase)obj;
                     idx = 0;
                     if (INSTANCE.canHandleRouteBase(routeBase2)) {
                        continue;
                     }

                     zipNebulaSpec = obj;
                     break;
                  }

               Object routeBase3 = (zipNebulaSpec);
               if (routeBase3 != null) {
                  NebulaChatLogger.processTextSecondary(
                     "Auto Nucleus", "The setup has a route (" + ((RouteBase) routeBase3).getDisplayName() + ") that isn't a Nucleus leg route, so it wasn't imported."
                  );
               } else {
                  Iterable rows2 = zipNebulaSpec2.getRows();
                  Collection list3 = new ArrayList(CollectionsKt.collectionSizeOrDefault(rows2, 10));

                  for (Object item3 : rows2) {
                     AutoNucleusShareCodec.SecondaryEntry secondaryEntry2 = (AutoNucleusShareCodec.SecondaryEntry)item3;
                     list3.add(secondaryEntry2.getStructure());
                  }

                  List list4 = (List)list3;
                  List stateList = theTrip.getStateList();
                  if (stateList.size() > 1) {
                     CollectionsKt.sortWith(stateList, ((java.util.Comparator) (_cmpA1, _cmpB1) -> {
         CrystalZoneState cmpCrystalZoneState = (CrystalZoneState)_cmpA1;
         Integer cmpIntVal = (list4).indexOf(cmpCrystalZoneState.getZone());
         int cmpIdx = cmpIntVal.intValue();
         Comparable cmpComparable = (cmpIdx >= 0 ? cmpIntVal : null) != null ? cmpIdx >= 0 ? cmpIntVal : null : Integer.MAX_VALUE;
         cmpCrystalZoneState = (CrystalZoneState)_cmpB1;
         Comparable cmpComparable2 = cmpComparable;
         cmpIntVal = (list4).indexOf(cmpCrystalZoneState.getZone());
         cmpIdx = cmpIntVal.intValue();
         return ComparisonsKt.compareValues(cmpComparable2, (cmpIdx >= 0 ? cmpIntVal : null) != null ? cmpIdx >= 0 ? cmpIntVal : null : Integer.MAX_VALUE);
      }));
                  }

                  for (AutoNucleusShareCodec.SecondaryEntry secondaryEntry3 : ((Iterable<AutoNucleusShareCodec.SecondaryEntry>)(zipNebulaSpec2.getRows()))) {
                     CrystalZoneState crystalZoneState = theTrip.computeAutoNucleus(secondaryEntry3.getStructure());

                     for (Entry entry : ((Iterable<java.util.Map.Entry>)(secondaryEntry3.getPoints().entrySet()))) {
                        NucleusWaypointRole key = (NucleusWaypointRole)entry.getKey();
                        AutoNucleusShareCodec.EntryAlt value = (AutoNucleusShareCodec.EntryAlt)entry.getValue();
                        ZoneSpot zoneSpot = (ZoneSpot)crystalZoneState.getSpots().get(key);
                        if (!(zoneSpot != null) || (!zoneSpot.isVerified())) {
                           crystalZoneState.recordSpot(key, new ZoneSpot(value.getPos(), value.getSource()));
                           if (key == NucleusWaypointRole.CRYSTAL && secondaryEntry3.isPedestalFound()) {
                              crystalZoneState.setIsVisited(true);
                           }
                        }
                     }
                  }

                  Iterable stateList2 = theTrip.getStateList();
                  int index = 0;

                  for (Object item4 : stateList2) {
                     idx = index++;
                     if (idx < 0) {
                        CollectionsKt.throwIndexOverflow();
                     }

                     CrystalZoneState crystalZoneState2 = (CrystalZoneState)item4;
                     Iterable rows3 = zipNebulaSpec2.getRows();

                     label111: {
                        for (Object item5 : rows3) {
                           AutoNucleusShareCodec.SecondaryEntry secondaryEntry4 = (AutoNucleusShareCodec.SecondaryEntry)item5;
                           if (secondaryEntry4.getStructure() == crystalZoneState2.getZone()) {
                              zipNebulaSpec = item5;
                              break label111;
                           }
                        }

                        zipNebulaSpec = null;
                     }

                     Object secondaryEntry5 = (zipNebulaSpec);
                     if ((AutoNucleusShareCodec.SecondaryEntry)(zipNebulaSpec) != null) {
                        AutoNucleusShareCodec.AltEntry leg = ((AutoNucleusShareCodec.SecondaryEntry) secondaryEntry5).getLeg();
                        if (leg != null) {
                           AutoNucleusShareCodec.AltEntry altEntry2 = leg;
                           theTrip.applyCount(idx, INSTANCE.resolveEntryAlt(altEntry2));
                        }
                     }
                  }

                  theTrip.applyCount(theTrip.getStateList().size(), this.resolveEntryAlt(zipNebulaSpec2.getReturnLeg()));
                  theTrip.setUiStatePrimary(MapsKt.plus(theTrip.getUiStatePrimary(), zipNebulaSpec2.getSkipWaypoints()));
                  NebulaChatLogger.processTextAlternate("Auto Nucleus", "Imported the setup with " + list2.size() + " recorded route(s).");
               }
            }
         }
      }
   }

   private NucleusLeg resolveEntryAlt(AutoNucleusShareCodec.AltEntry altEntry) {
      NucleusTravelMode start = altEntry.getStart();
      RouteBase route = altEntry.getRoute();
      NucleusRouteSource nucleusRouteSource;
      if (route != null) {
         RouteBase routeBase = route;
         NucleusTravelMode nucleusTravelMode = start;
         NucleusRouteSource.Recorded recorded = new NucleusRouteSource.Recorded(routeBase);
         start = nucleusTravelMode;
         nucleusRouteSource = recorded;
      } else {
         nucleusRouteSource = NucleusRouteSource.Auto.INSTANCE;
      }

      NucleusRouteSource nucleusRouteSource2 = nucleusRouteSource;
      NucleusTravelMode nucleusTravelMode2 = start;
      return new NucleusLeg(nucleusTravelMode2, nucleusRouteSource2);
   }

   private boolean canHandleRouteBase(RouteBase routeBase) {
      return routeBase instanceof SimpleRoute || routeBase instanceof WarpRoute && Objects.equals(((WarpRoute)routeBase).getWarpCommand(), "nucleus");
   }

   private AutoNucleusShareCodec.ZipNebulaSpec resolveEntryExtra(String str) {
      String text = StringsKt.trim(str).toString();
      if (!text.startsWith("nbnucleus:")) {
         NebulaChatLogger.processTextSecondary("Auto Nucleus", "Copy a Nucleus setup first, its string starts with 'nbnucleus:'.");
         return null;
      } else {

         Object obj;
         try {
            obj = this;
            byte[] byteVals = ConfigShareDialog.resolveFailedRequirement(Base64.getUrlDecoder().decode(StringsKt.removePrefix(text, "nbnucleus:")), 4194304);
            obj = KotlinResultUtils.of((AutoNucleusShareCodec.ZipNebulaSpec)NebulaRuntime.getCBOR().decodeFromByteArray(AutoNucleusShareCodec.ZipNebulaSpec.COMPANION.createSerializer(), byteVals));
         } catch (Throwable throwable) {
            obj = KotlinResultUtils.of(ResultKt.createFailure(throwable));
         }

         Object ex = KotlinResultUtils.exceptionOrNull(obj);
         if (ex == null) {
            ex = obj;
         } else {
            obj = ex;
            NebulaChatLogger.processTextSecondary("Auto Nucleus", "The setup in the clipboard couldn't be read: " + ((Throwable)obj).getMessage());
            ex = null;
         }

         return (AutoNucleusShareCodec.ZipNebulaSpec)(ex);
      }
   }


   @Serializable
   public static final class EntryAlt {
      public final BlockPos pos;
      public final WaypointDiscoverySource source;
      @JvmField
      public static final Lazy[] childSerializers;

      public EntryAlt(BlockPos pos2, WaypointDiscoverySource source2) {
         this.pos = pos2;
         this.source = source2;
      }

      public final BlockPos getPos() {
         return this.pos;
      }

      public final WaypointDiscoverySource getSource() {
         return this.source;
      }

      @JvmStatic
      public static final void writeSelf(AutoNucleusShareCodec.EntryAlt entryAlt, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = childSerializers;
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, entryAlt.pos);
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), entryAlt.source);
      }

      public EntryAlt(int idx, BlockPos pos2, WaypointDiscoverySource source2, SerializationConstructorMarker serializationMarker) {
         if (3 != (3 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 3, AutoNucleusShareCodec.EntryAlt.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.pos = pos2;
         this.source = source2;
      }

      public static final KSerializer createSerializer() {
         return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.feature.autonucleus.WaypointDiscoverySource", WaypointDiscoverySource.values());
      }

      public static final Lazy[] getChildSerializers() {
         return childSerializers;
      }

      static {
         Lazy[] lazys = new Lazy[]{null, LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) AutoNucleusShareCodec.EntryAlt::createSerializer))};
         childSerializers = lazys;
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final AutoNucleusShareCodec.EntryAlt.Serializer INSTANCE = new AutoNucleusShareCodec.EntryAlt.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, AutoNucleusShareCodec.EntryAlt entryAlt) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            AutoNucleusShareCodec.EntryAlt.writeSelf(entryAlt, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final AutoNucleusShareCodec.EntryAlt deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            BlockPos pos2 = null;
            WaypointDiscoverySource waypointDiscoverySource = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] childSerializers2 = AutoNucleusShareCodec.EntryAlt.getChildSerializers();
            if (compositeDecoder.decodeSequentially()) {
               pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, pos2);
               idx |= 1;
               waypointDiscoverySource = (WaypointDiscoverySource)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), waypointDiscoverySource);
               idx |= 2;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        pos2 = (BlockPos)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, BlockPosSerializer.INSTANCE, pos2);
                        idx |= 1;
                        break;
                     case 1:
                        waypointDiscoverySource = (WaypointDiscoverySource)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), waypointDiscoverySource);
                        idx |= 2;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new AutoNucleusShareCodec.EntryAlt(idx, pos2, waypointDiscoverySource, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] childSerializers2 = AutoNucleusShareCodec.EntryAlt.getChildSerializers();
            return new KSerializer[]{BlockPosSerializer.INSTANCE, (KSerializer)childSerializers2[1].getValue()};
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (AutoNucleusShareCodec.EntryAlt)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.nucleus.NucleusSharing.SharedSpot", INSTANCE, 2
            );
            pluginGeneratedSerialDescriptor.addElement("pos", false);
            pluginGeneratedSerialDescriptor.addElement("source", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }

   }

   @Serializable
   public static final class ZipNebulaSpec {
      public static final AutoNucleusShareCodec.ZipNebulaSpec.Companion COMPANION = new AutoNucleusShareCodec.ZipNebulaSpec.Companion(null);
      public final String server;
      public final List rows;
      public final AutoNucleusShareCodec.AltEntry returnLeg;
      public final Map skipWaypoints;
      @JvmField
      public static final Lazy[] childSerializers;

      public ZipNebulaSpec(String server2, List rows2, AutoNucleusShareCodec.AltEntry returnLeg2, Map skipWaypoints2) {
         this.server = server2;
         this.rows = rows2;
         this.returnLeg = returnLeg2;
         this.skipWaypoints = skipWaypoints2;
      }

      public final String getServer() {
         return this.server;
      }

      public final List getRows() {
         return this.rows;
      }

      public final AutoNucleusShareCodec.AltEntry getReturnLeg() {
         return this.returnLeg;
      }

      public final Map getSkipWaypoints() {
         return this.skipWaypoints;
      }

      @JvmStatic
      public static final void writeSelf(AutoNucleusShareCodec.ZipNebulaSpec zipNebulaSpec, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = childSerializers;
         compositeEncoder.encodeStringElement(serialDescriptor, 0, zipNebulaSpec.server);
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), zipNebulaSpec.rows);
         compositeEncoder.encodeSerializableElement(serialDescriptor, 2, AutoNucleusShareCodec.AltEntry.Serializer.INSTANCE, zipNebulaSpec.returnLeg);
         compositeEncoder.encodeSerializableElement(serialDescriptor, 3, (SerializationStrategy)lazys[3].getValue(), zipNebulaSpec.skipWaypoints);
      }

      public ZipNebulaSpec(int idx, String server2, List rows2, AutoNucleusShareCodec.AltEntry returnLeg2, Map skipWaypoints2, SerializationConstructorMarker serializationMarker) {
         if (15 != (15 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 15, AutoNucleusShareCodec.ZipNebulaSpec.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.server = server2;
         this.rows = rows2;
         this.returnLeg = returnLeg2;
         this.skipWaypoints = skipWaypoints2;
      }

      public static final KSerializer createSerializer() {
         return new ArrayListSerializer(AutoNucleusShareCodec.SecondaryEntry.Serializer.INSTANCE);
      }

      public static final KSerializer createSerializerSecondary() {
         return new LinkedHashMapSerializer(
            EnumsKt.createSimpleEnumSerializer("zip.nebula.client.modules.impl.nucleus.TempleSkip.Waypoint", TempleSkipController.FirstKind.values()), BlockPosSerializer.INSTANCE
         );
      }

      public static final Lazy[] getChildSerializers() {
         return childSerializers;
      }

      static {
         Lazy[] lazys = new Lazy[]{
            null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) AutoNucleusShareCodec.ZipNebulaSpec::createSerializer)),
            null,
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) AutoNucleusShareCodec.ZipNebulaSpec::createSerializerSecondary))
         };
         childSerializers = lazys;
      }

      public static final class Companion {
         public Companion() {
         }

         public final KSerializer createSerializer() {
            return AutoNucleusShareCodec.ZipNebulaSpec.Serializer.INSTANCE;
         }

         public Companion(DefaultConstructorMarker defaultMarker) {
            this();
         }
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final AutoNucleusShareCodec.ZipNebulaSpec.Serializer INSTANCE = new AutoNucleusShareCodec.ZipNebulaSpec.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, AutoNucleusShareCodec.ZipNebulaSpec zipNebulaSpec) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            AutoNucleusShareCodec.ZipNebulaSpec.writeSelf(zipNebulaSpec, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final AutoNucleusShareCodec.ZipNebulaSpec deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            String str = null;
            List list = null;
            AutoNucleusShareCodec.AltEntry altEntry = null;
            Map map = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] childSerializers2 = AutoNucleusShareCodec.ZipNebulaSpec.getChildSerializers();
            if (compositeDecoder.decodeSequentially()) {
               str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
               idx |= 1;
               list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list);
               idx |= 2;
               altEntry = (AutoNucleusShareCodec.AltEntry)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, AutoNucleusShareCodec.AltEntry.Serializer.INSTANCE, altEntry);
               idx |= 4;
               map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), map);
               idx |= 8;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        str = compositeDecoder.decodeStringElement(serialDescriptor, 0);
                        idx |= 1;
                        break;
                     case 1:
                        list = (List)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), list);
                        idx |= 2;
                        break;
                     case 2:
                        altEntry = (AutoNucleusShareCodec.AltEntry)compositeDecoder.decodeSerializableElement(serialDescriptor, 2, AutoNucleusShareCodec.AltEntry.Serializer.INSTANCE, altEntry);
                        idx |= 4;
                        break;
                     case 3:
                        map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, (DeserializationStrategy)childSerializers2[3].getValue(), map);
                        idx |= 8;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new AutoNucleusShareCodec.ZipNebulaSpec(idx, str, list, altEntry, map, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] childSerializers2 = AutoNucleusShareCodec.ZipNebulaSpec.getChildSerializers();
            return new KSerializer[]{
               StringSerializer.INSTANCE, (KSerializer)childSerializers2[1].getValue(), AutoNucleusShareCodec.AltEntry.Serializer.INSTANCE, (KSerializer)childSerializers2[3].getValue()
            };
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (AutoNucleusShareCodec.ZipNebulaSpec)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.nucleus.NucleusSharing.SharedSetup", INSTANCE, 4
            );
            pluginGeneratedSerialDescriptor.addElement("server", false);
            pluginGeneratedSerialDescriptor.addElement("rows", false);
            pluginGeneratedSerialDescriptor.addElement("returnLeg", false);
            pluginGeneratedSerialDescriptor.addElement("skipWaypoints", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }
   }

   @Serializable
   public static final class SecondaryEntry {
      public final NucleusCrystalStage structure;
      public final Map points;
      public final boolean pedestalFound;
      public final AutoNucleusShareCodec.AltEntry leg;
      @JvmField
      public static final Lazy[] childSerializers;

      public SecondaryEntry(NucleusCrystalStage structure2, Map points2, boolean pedestalFound2, AutoNucleusShareCodec.AltEntry leg2) {
         this.structure = structure2;
         this.points = points2;
         this.pedestalFound = pedestalFound2;
         this.leg = leg2;
      }

      public final NucleusCrystalStage getStructure() {
         return this.structure;
      }

      public final Map getPoints() {
         return this.points;
      }

      public final boolean isPedestalFound() {
         return this.pedestalFound;
      }

      public final AutoNucleusShareCodec.AltEntry getLeg() {
         return this.leg;
      }

      @JvmStatic
      public static final void writeSelf(AutoNucleusShareCodec.SecondaryEntry secondaryEntry, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = childSerializers;
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), secondaryEntry.structure);
         compositeEncoder.encodeSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), secondaryEntry.points);
         compositeEncoder.encodeBooleanElement(serialDescriptor, 2, secondaryEntry.pedestalFound);
         compositeEncoder.encodeSerializableElement(serialDescriptor, 3, AutoNucleusShareCodec.AltEntry.Serializer.INSTANCE, secondaryEntry.leg);
      }

      public SecondaryEntry(int idx, NucleusCrystalStage structure2, Map points2, boolean pedestalFound2, AutoNucleusShareCodec.AltEntry leg2, SerializationConstructorMarker serializationMarker) {
         if (15 != (15 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 15, AutoNucleusShareCodec.SecondaryEntry.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.structure = structure2;
         this.points = points2;
         this.pedestalFound = pedestalFound2;
         this.leg = leg2;
      }

      public static final KSerializer createSerializer() {
         return EnumsKt.createSimpleEnumSerializer(
            "zip.nebula.client.feature.autonucleus.NucleusCrystalStage", NucleusCrystalStage.values()
         );
      }

      public static final KSerializer createSerializerSecondary() {
         return new LinkedHashMapSerializer(
            EnumsKt.createSimpleEnumSerializer("zip.nebula.client.feature.autonucleus.NucleusWaypointRole", NucleusWaypointRole.values()),
            AutoNucleusShareCodec.EntryAlt.Serializer.INSTANCE
         );
      }

      public static final Lazy[] getChildSerializers() {
         return childSerializers;
      }

      static {
         Lazy[] lazys = new Lazy[]{
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) AutoNucleusShareCodec.SecondaryEntry::createSerializer)),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) AutoNucleusShareCodec.SecondaryEntry::createSerializerSecondary)),
            null,
            null
         };
         childSerializers = lazys;
      }


      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final AutoNucleusShareCodec.SecondaryEntry.Serializer INSTANCE = new AutoNucleusShareCodec.SecondaryEntry.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, AutoNucleusShareCodec.SecondaryEntry secondaryEntry) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            AutoNucleusShareCodec.SecondaryEntry.writeSelf(secondaryEntry, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final AutoNucleusShareCodec.SecondaryEntry deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            NucleusCrystalStage nucleusCrystalStage = null;
            Map map = null;
            boolean matched = false;
            AutoNucleusShareCodec.AltEntry altEntry = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] childSerializers2 = AutoNucleusShareCodec.SecondaryEntry.getChildSerializers();
            if (compositeDecoder.decodeSequentially()) {
               nucleusCrystalStage = (NucleusCrystalStage)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), nucleusCrystalStage);
               idx |= 1;
               map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), map);
               idx |= 2;
               matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 2);
               idx |= 4;
               altEntry = (AutoNucleusShareCodec.AltEntry)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, AutoNucleusShareCodec.AltEntry.Serializer.INSTANCE, altEntry);
               idx |= 8;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        nucleusCrystalStage = (NucleusCrystalStage)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), nucleusCrystalStage);
                        idx |= 1;
                        break;
                     case 1:
                        map = (Map)compositeDecoder.decodeSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), map);
                        idx |= 2;
                        break;
                     case 2:
                        matched = compositeDecoder.decodeBooleanElement(serialDescriptor, 2);
                        idx |= 4;
                        break;
                     case 3:
                        altEntry = (AutoNucleusShareCodec.AltEntry)compositeDecoder.decodeSerializableElement(serialDescriptor, 3, AutoNucleusShareCodec.AltEntry.Serializer.INSTANCE, altEntry);
                        idx |= 8;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new AutoNucleusShareCodec.SecondaryEntry(idx, nucleusCrystalStage, map, matched, altEntry, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] childSerializers2 = AutoNucleusShareCodec.SecondaryEntry.getChildSerializers();
            return new KSerializer[]{
               (KSerializer)childSerializers2[0].getValue(), (KSerializer)childSerializers2[1].getValue(), BooleanSerializer.INSTANCE, AutoNucleusShareCodec.AltEntry.Serializer.INSTANCE
            };
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (AutoNucleusShareCodec.SecondaryEntry)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.nucleus.NucleusSharing.SharedRow", INSTANCE, 4
            );
            pluginGeneratedSerialDescriptor.addElement("structure", false);
            pluginGeneratedSerialDescriptor.addElement("points", false);
            pluginGeneratedSerialDescriptor.addElement("pedestalFound", false);
            pluginGeneratedSerialDescriptor.addElement("leg", false);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }
   }

   @Serializable
   public static final class AltEntry {
      public final NucleusTravelMode start;
      public final RouteBase route;
      @JvmField
      public static final Lazy[] childSerializers;

      public AltEntry(NucleusTravelMode start2, RouteBase route2) {
         this.start = start2;
         this.route = route2;
      }

      public final NucleusTravelMode getStart() {
         return this.start;
      }

      public final RouteBase getRoute() {
         return this.route;
      }

      @JvmStatic
      public static final void writeSelf(AutoNucleusShareCodec.AltEntry altEntry, CompositeEncoder compositeEncoder, SerialDescriptor serialDescriptor) {
         Lazy[] lazys = childSerializers;
         compositeEncoder.encodeSerializableElement(serialDescriptor, 0, (SerializationStrategy)lazys[0].getValue(), altEntry.start);
         if ((compositeEncoder.shouldEncodeElementDefault(serialDescriptor, 1)) || (altEntry.route != null)) {
            compositeEncoder.encodeNullableSerializableElement(serialDescriptor, 1, (SerializationStrategy)lazys[1].getValue(), altEntry.route);
         }
      }

      public AltEntry(int idx, NucleusTravelMode start2, RouteBase routeBase, SerializationConstructorMarker serializationMarker) {
         if (1 != (1 & idx)) {
            PluginExceptionsKt.throwMissingFieldException(idx, 1, AutoNucleusShareCodec.AltEntry.Serializer.INSTANCE.getDescriptor());
         }

         super();
         this.start = start2;
         if ((idx & 2) == 0) {
            this.route = null;
         } else {
            this.route = routeBase;
         }
      }

      public static final KSerializer createSerializer() {
         return EnumsKt.createSimpleEnumSerializer("zip.nebula.client.feature.autonucleus.NucleusTravelMode", NucleusTravelMode.values());
      }

      public static final KSerializer createSerializerSecondary() {
         return RouteBase.COMPANION.createSerializerSecondary();
      }

      public static final Lazy[] getChildSerializers() {
         return childSerializers;
      }

      static {
         Lazy[] lazys = new Lazy[]{
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) AutoNucleusShareCodec.AltEntry::createSerializer)),
            LazyKt.lazy(LazyThreadSafetyMode.PUBLICATION, ((kotlin.jvm.functions.Function0) AutoNucleusShareCodec.AltEntry::createSerializerSecondary))
         };
         childSerializers = lazys;
      }

      @Deprecated(
         message = "This synthesized declaration should not be used directly",
         level = DeprecationLevel.HIDDEN
      )
      public static final class Serializer implements GeneratedSerializer {
         public static final AutoNucleusShareCodec.AltEntry.Serializer INSTANCE = new AutoNucleusShareCodec.AltEntry.Serializer();
         public static final SerialDescriptor DESCRIPTOR;

         public final void serializeTyped(Encoder encoder, AutoNucleusShareCodec.AltEntry altEntry) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            CompositeEncoder compositeEncoder = encoder.beginStructure(serialDescriptor);
            AutoNucleusShareCodec.AltEntry.writeSelf(altEntry, compositeEncoder, serialDescriptor);
            compositeEncoder.endStructure(serialDescriptor);
         }

         public final AutoNucleusShareCodec.AltEntry deserializeTyped(Decoder decoder) {
            SerialDescriptor serialDescriptor = DESCRIPTOR;
            boolean flag = true;
            int idx = 0;
            NucleusTravelMode nucleusTravelMode = null;
            RouteBase routeBase = null;
            CompositeDecoder compositeDecoder = decoder.beginStructure(serialDescriptor);
            Lazy[] childSerializers2 = AutoNucleusShareCodec.AltEntry.getChildSerializers();
            if (compositeDecoder.decodeSequentially()) {
               nucleusTravelMode = (NucleusTravelMode)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), nucleusTravelMode);
               idx |= 1;
               routeBase = (RouteBase)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), routeBase);
               idx |= 2;
            } else {
               while (flag) {
                  int index = compositeDecoder.decodeElementIndex(serialDescriptor);
                  switch (index) {
                     case -1:
                        flag = false;
                        break;
                     case 0:
                        nucleusTravelMode = (NucleusTravelMode)compositeDecoder.decodeSerializableElement(serialDescriptor, 0, (DeserializationStrategy)childSerializers2[0].getValue(), nucleusTravelMode);
                        idx |= 1;
                        break;
                     case 1:
                        routeBase = (RouteBase)compositeDecoder.decodeNullableSerializableElement(serialDescriptor, 1, (DeserializationStrategy)childSerializers2[1].getValue(), routeBase);
                        idx |= 2;
                        break;
                     default:
                        throw new UnknownFieldException(index);
                  }
               }
            }

            compositeDecoder.endStructure(serialDescriptor);
            return new AutoNucleusShareCodec.AltEntry(idx, nucleusTravelMode, routeBase, null);
         }

         @Override
         public final SerialDescriptor getDescriptor() {
            return DESCRIPTOR;
         }

         @Override
         public final KSerializer[] childSerializers() {
            Lazy[] childSerializers2 = AutoNucleusShareCodec.AltEntry.getChildSerializers();
            return new KSerializer[]{(KSerializer)childSerializers2[0].getValue(), BuiltinSerializersKt.getNullable((KSerializer)childSerializers2[1].getValue())};
         }


         @Override
         public void serialize(Encoder encoder, Object obj) {
            this.serializeTyped(encoder, (AutoNucleusShareCodec.AltEntry)obj);
         }

         @Override
         public Object deserialize(Decoder decoder) {
            return this.deserializeTyped(decoder);
         }

         static {
            PluginGeneratedSerialDescriptor pluginGeneratedSerialDescriptor = new PluginGeneratedSerialDescriptor(
               "zip.nebula.client.modules.impl.nucleus.NucleusSharing.SharedLeg", INSTANCE, 2
            );
            pluginGeneratedSerialDescriptor.addElement("start", false);
            pluginGeneratedSerialDescriptor.addElement("route", true);
            DESCRIPTOR = pluginGeneratedSerialDescriptor;
         }
      }

   }
}
