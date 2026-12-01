package zip.nebula.client.feature.autonucleus.crystal;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import kotlin.Pair;
import kotlin.TuplesKt;
import kotlin.collections.CollectionsKt;
import kotlin.collections.MapsKt;
import kotlin.jvm.functions.Function1;
import kotlin.text.StringsKt;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Vec3i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.decoration.ArmorStand;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.miningqol.core.StructureScannerFeature;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.entity.MobHeadTextureUtil;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.autonucleus.setup.NucleusRouteValidator;
import zip.nebula.client.feature.autonucleus.setup.NucleusWaypointRole;
import zip.nebula.client.feature.autonucleus.setup.WaypointDiscoverySource;
import zip.nebula.client.feature.autonucleus.setup.ZoneSpot;
public final class CrystalPedestalScanner {

    public static final CrystalPedestalScanner INSTANCE = new CrystalPedestalScanner();

    public static final Map entries;

    public static final Map secondaryEntries;

    public static final Vec3i offset = new Vec3i(0, 11, 0);

    public static final Map altEntries;

    public final void processTheTrip(NucleusRouteValidator nucleusRouteValidator) {
        Object obj = null;
        Object item = null;
        for (Entity entity : ((Iterable<Entity>)(KotlinResultUtils.iterable(MobHeadTextureUtil.getSequence())))) {
            if (entity instanceof ArmorStand) {
                Component customName = ((ArmorStand) entity).getCustomName();
                if (customName != null) {
                    String text = customName.getString();
                    if (text != null) {
                        String str = NebulaRuntime.parseTextSecondary(text);
                        if (str != null) {
                            String text2 = StringsKt.trim(str).toString();
                            if (text2 != null) {
                                String text3 = text2;
                                if (!CrystalHollowsRegion.CompanionHandler.matchesContext(CrystalHollowsRegion.Companion, entity.position(), 0.0, 2, null)) {
                                    BlockPos pos = entity.blockPosition();
                                    ZoneSpot zoneSpot = new ZoneSpot(pos, WaypointDiscoverySource.SEEN);
                                    NucleusCrystalStage nucleusCrystalStage = (NucleusCrystalStage) entries.get(text3);
                                    if (nucleusCrystalStage != null) {
                                        NucleusCrystalStage nucleusCrystalStage2 = nucleusCrystalStage;
                                        CrystalZoneState crystalZoneState = nucleusRouteValidator.computeAutoNucleus(nucleusCrystalStage2);
                                        ZoneSpot zoneSpot2 = (ZoneSpot) crystalZoneState.getSpots().get(NucleusWaypointRole.NPC);
                                        if ((!(zoneSpot2 != null) || (!zoneSpot2.isVerified())) || nucleusCrystalStage2 == NucleusCrystalStage.JUNGLE_TEMPLE && zoneSpot2.getSource() == WaypointDiscoverySource.SEEN && pos.getX() > zoneSpot2.getPos().getX()) {
                                            crystalZoneState.recordSpot(NucleusWaypointRole.NPC, zoneSpot);
                                        }
                                    }
                                    Iterable entries2 = CrystalPedestalType.getEntries();
                                    Iterator it = entries2.iterator();
                                    obj = null;
                                    while (it.hasNext()) {
                                        Object item2 = it.next();
                                        CrystalPedestalType crystalPedestalType = (CrystalPedestalType) item2;
                                        if (Objects.equals(crystalPedestalType.getText(), text3)) {
                                            obj = item2;
                                            break;
                                        }
                                    }
                                    CrystalPedestalType crystalPedestalType2 = (CrystalPedestalType) obj;
                                    if ((CrystalPedestalType) obj != null) {
                                        CrystalPedestalType crystalPedestalType3 = crystalPedestalType2;
                                        CrystalZoneState crystalZoneState2 = nucleusRouteValidator.computeAutoNucleus(NucleusCrystalStage.MINES_OF_DIVAN);
                                        crystalZoneState2.recordSpot(crystalPedestalType3.getNpc(), zoneSpot);
                                        crystalZoneState2.recordSpot(NucleusWaypointRole.CENTER, new ZoneSpot(pos.offset(crystalPedestalType3.getOffset()), WaypointDiscoverySource.SEEN));
                                    }
                                    entries2 = secondaryEntries.entrySet();
                                    it = entries2.iterator();
                                    item = null;
                                    while (it.hasNext()) {
                                        Object item3 = it.next();
                                        Entry entry = (Entry) item3;
                                        if (text3.endsWith((String) entry.getKey())) {
                                            item = item3;
                                            break;
                                        }
                                    }
                                    Entry entry2 = (Entry) item;
                                    if ((Entry) item != null) {
                                        Entry entry3 = entry2;
                                        NucleusCrystalStage value = (NucleusCrystalStage) entry3.getValue();
                                        CrystalZoneState crystalZoneState3 = nucleusRouteValidator.computeAutoNucleus(value);
                                        if (!crystalZoneState3.isVisited()) {
                                            crystalZoneState3.recordSpot(NucleusWaypointRole.CRYSTAL, zoneSpot);
                                        }
                                    }
                                    if (CrystalHollowsConstants.getBAL_NAME_REGEX().containsMatchIn(text3)) {
                                        CrystalZoneState crystalZoneState4 = nucleusRouteValidator.computeAutoNucleus(NucleusCrystalStage.KHAZAD_DUM);
                                        if (!crystalZoneState4.isVisited()) {
                                            ZoneSpot zoneSpot3 = (ZoneSpot) crystalZoneState4.getSpots().get(NucleusWaypointRole.CRYSTAL);
                                            if (!(zoneSpot3 != null) || (!zoneSpot3.isVerified())) {
                                                crystalZoneState4.recordSpot(NucleusWaypointRole.CRYSTAL, zoneSpot);
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        this.updateTheTrip(nucleusRouteValidator);
        this.processTheTripSecondary(nucleusRouteValidator);
    }

    private void updateTheTrip(NucleusRouteValidator nucleusRouteValidator) {
        CrystalChamberDetector.ChamberBox chamberBox = null;
        LocalPlayer player = MinecraftAccessor.getPlayer();
        if (player != null) {
            BlockPos pos = player.blockPosition();
            if (pos != null) {
                BlockPos pos2 = pos;
                for (Entry entry : ((Iterable<java.util.Map.Entry>)(altEntries.entrySet()))) {
                    NucleusCrystalStage key = (NucleusCrystalStage) entry.getKey();
                    CrystalPedestalScanner.EntryAlt value = (CrystalPedestalScanner.EntryAlt) entry.getValue();
                    CrystalZoneState crystalZoneState = nucleusRouteValidator.computeAutoNucleus(key);
                    if (!crystalZoneState.isVisited()) {
                        BlockPos pos3 = StringsKt.equals(SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT(), key.getLabel(), true) ? pos2 : null;
                        BlockPos pos4 = (BlockPos) value.getHandler().invoke(crystalZoneState);
                        BlockPos pos5;
                        if (pos4 != null) {
                            BlockPos pos6 = pos4;
                            pos5 = pos2.closerThan(pos6, (double) (64 + value.getCount())) ? pos6 : null;
                        } else {
                            pos5 = null;
                        }
                        BlockPos pos7 = pos5;
                        BlockPos[] posArr = new BlockPos[] { pos3, pos7 };
                        Iterator it = CollectionsKt.listOfNotNull(posArr).iterator();
                        chamberBox = null;
                        while (it.hasNext()) {
                            BlockPos pos8 = (BlockPos) it.next();
                            CrystalChamberDetector.ChamberBox chamberBox2 = CrystalChamberDetector.INSTANCE.findNearestChamber(pos8, value.getCount());
                            if (chamberBox2 != null) {
                                chamberBox = chamberBox2;
                                break;
                            }
                        }
                        if (chamberBox != null) {
                            CrystalChamberDetector.ChamberBox chamberBox3 = chamberBox;
                            NebulaChatLogger.logText("Auto Nucleus", key.getLabel() + " pedestal found at " + chamberBox3.getCrystal().toShortString() + ", top y " + chamberBox3.getTop());
                            crystalZoneState.recordSpot(NucleusWaypointRole.CRYSTAL, new ZoneSpot(chamberBox3.getCrystal(), WaypointDiscoverySource.SEEN));
                            crystalZoneState.setIsVisited(true);
                            if (key == NucleusCrystalStage.MINES_OF_DIVAN) {
                                ZoneSpot zoneSpot = (ZoneSpot) crystalZoneState.getSpots().get(NucleusWaypointRole.CENTER);
                                if (!(zoneSpot != null) || (!zoneSpot.isVerified())) {
                                    crystalZoneState.recordSpot(NucleusWaypointRole.CENTER, new ZoneSpot(chamberBox3.getCrystal().subtract(offset), WaypointDiscoverySource.SEEN));
                                }
                            }
                            if (key == NucleusCrystalStage.JUNGLE_TEMPLE) {
                                ZoneSpot zoneSpot2 = (ZoneSpot) crystalZoneState.getSpots().get(NucleusWaypointRole.NPC);
                                if (!(zoneSpot2 != null) || (!zoneSpot2.isVerified())) {
                                    crystalZoneState.recordSpot(NucleusWaypointRole.NPC, new ZoneSpot(chamberBox3.getCrystal().subtract(CrystalHollowsConstants.getJUNGLE_TEMPLE_ENTITY_OFFSET()), WaypointDiscoverySource.SCANNER));
                                }
                            }
                        }
                    }
                }
                return;
            }
        }
    }

    private BlockPos resolveBlockPos(CrystalZoneState crystalZoneState) {
        return StructureScannerFeature.INSTANCE.resolveBlockPos(crystalZoneState.getZone().getLabel());
    }

    private BlockPos resolveBlockPos(CrystalZoneState crystalZoneState, NucleusWaypointRole nucleusWaypointRole) {
        ZoneSpot zoneSpot = (ZoneSpot) crystalZoneState.getSpots().get(nucleusWaypointRole);
        if (zoneSpot != null) {
            ZoneSpot zoneSpot2 = zoneSpot;
            zoneSpot = zoneSpot2.isVerified() ? zoneSpot2 : null;
            if (zoneSpot != null) {
                return zoneSpot.getPos();
            }
        }
        return null;
    }

    private void processTheTripSecondary(NucleusRouteValidator nucleusRouteValidator) {
        for (CrystalZoneState crystalZoneState : ((Iterable<CrystalZoneState>)(nucleusRouteValidator.getStateList()))) {
            if (crystalZoneState.getSpots().isEmpty()) {
                BlockPos pos = this.resolveBlockPos(crystalZoneState);
                if (pos != null) {
                    BlockPos pos2 = pos;
                    if (crystalZoneState.getZone() == NucleusCrystalStage.JUNGLE_TEMPLE) {
                        pos = StructureScannerFeature.INSTANCE.getBlockPos();
                        if (pos != null) {
                            BlockPos pos3 = pos;
                            crystalZoneState.recordSpot(NucleusWaypointRole.NPC, new ZoneSpot(pos3.subtract(CrystalHollowsConstants.getJUNGLE_TEMPLE_ENTITY_OFFSET()), WaypointDiscoverySource.SCANNER));
                        }
                    } else {
                        NucleusWaypointRole nucleusWaypointRole = crystalZoneState.getZone() == NucleusCrystalStage.MINES_OF_DIVAN ? NucleusWaypointRole.CENTER : (NucleusWaypointRole) CollectionsKt.first(crystalZoneState.getZone().getItems());
                        crystalZoneState.recordSpot(nucleusWaypointRole, new ZoneSpot(pos2, WaypointDiscoverySource.SCANNER));
                    }
                }
            }
        }
    }

    public static final BlockPos resolveBlockPosSecondary(CrystalZoneState crystalZoneState) {
        return INSTANCE.resolveBlockPos(crystalZoneState);
    }

    public static final BlockPos resolveBlockPosAlt(CrystalZoneState crystalZoneState) {
        BlockPos pos = INSTANCE.resolveBlockPos(crystalZoneState, NucleusWaypointRole.CENTER);
        if (pos == null) {
            pos = INSTANCE.resolveBlockPos(crystalZoneState);
        }
        return pos;
    }

    public static final BlockPos resolveBlockPosFallback(CrystalZoneState crystalZoneState) {
        BlockPos pos = INSTANCE.resolveBlockPos(crystalZoneState, NucleusWaypointRole.NPC);
        if (pos != null) {
            pos = pos.offset(CrystalHollowsConstants.getJUNGLE_TEMPLE_ENTITY_OFFSET());
            if (pos != null) {
                return pos;
            }
        }
        return INSTANCE.resolveBlockPos(crystalZoneState);
    }

    public static final BlockPos resolveBlockPosExtra(CrystalZoneState crystalZoneState) {
        return INSTANCE.resolveBlockPos(crystalZoneState, NucleusWaypointRole.NPC);
    }

    public static final BlockPos resolveBlockPosAuxiliary(CrystalZoneState crystalZoneState) {
        ZoneSpot zoneSpot = (ZoneSpot) crystalZoneState.getSpots().get(NucleusWaypointRole.CRYSTAL);
        if (zoneSpot != null) {
            BlockPos pos = zoneSpot.getPos();
            if (pos != null) {
                return pos;
            }
        }
        return INSTANCE.resolveBlockPos(crystalZoneState);
    }

    static {
        Pair[] pairs = new Pair[] { TuplesKt.to("King Yolkar", NucleusCrystalStage.KING_YOLKAR), TuplesKt.to("Kalhuiki Door Guardian", NucleusCrystalStage.JUNGLE_TEMPLE), TuplesKt.to("Professor Robot", NucleusCrystalStage.LOST_PRECURSOR_CITY) };
        entries = MapsKt.mapOf(pairs);
        pairs = new Pair[] { TuplesKt.to("Amber Crystal", NucleusCrystalStage.GOBLIN_QUEENS_DEN), TuplesKt.to("Topaz Crystal", NucleusCrystalStage.KHAZAD_DUM) };
        secondaryEntries = MapsKt.mapOf(pairs);
        pairs = new Pair[] { TuplesKt.to(NucleusCrystalStage.GOBLIN_QUEENS_DEN, new CrystalPedestalScanner.EntryAlt(10, ((kotlin.jvm.functions.Function1) crystalZoneState -> CrystalPedestalScanner.resolveBlockPosSecondary((CrystalZoneState) crystalZoneState)))), TuplesKt.to(NucleusCrystalStage.MINES_OF_DIVAN, new CrystalPedestalScanner.EntryAlt(48, ((kotlin.jvm.functions.Function1) crystalZoneState -> CrystalPedestalScanner.resolveBlockPosAlt((CrystalZoneState) crystalZoneState)))), TuplesKt.to(NucleusCrystalStage.JUNGLE_TEMPLE, new CrystalPedestalScanner.EntryAlt(64, ((kotlin.jvm.functions.Function1) crystalZoneState -> CrystalPedestalScanner.resolveBlockPosFallback((CrystalZoneState) crystalZoneState)))), TuplesKt.to(NucleusCrystalStage.LOST_PRECURSOR_CITY, new CrystalPedestalScanner.EntryAlt(24, ((kotlin.jvm.functions.Function1) crystalZoneState -> CrystalPedestalScanner.resolveBlockPosExtra((CrystalZoneState) crystalZoneState)))), TuplesKt.to(NucleusCrystalStage.KHAZAD_DUM, new CrystalPedestalScanner.EntryAlt(16, ((kotlin.jvm.functions.Function1) crystalZoneState -> CrystalPedestalScanner.resolveBlockPosAuxiliary((CrystalZoneState) crystalZoneState)))) };
        altEntries = MapsKt.mapOf(pairs);
    }

    public static final class EntryAlt {

        public final int count;

        public final Function1 handler;

        public EntryAlt(int count2, Function1 handler2) {
            this.count = count2;
            this.handler = handler2;
        }

        public final int getCount() {
            return this.count;
        }

        public final Function1 getHandler() {
            return this.handler;
        }
    }
}
