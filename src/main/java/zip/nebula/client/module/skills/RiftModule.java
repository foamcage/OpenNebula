package zip.nebula.client.module.skills;

import androidx.compose.ui.graphics.Color;
import androidx.compose.ui.graphics.ColorKt;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.feature.rift.AgaricusCapMacroFeature;
import zip.nebula.client.feature.rift.vampire.AutoTubaFeature;
import zip.nebula.client.feature.rift.bacte.BacteArenaOverlayFeature;
import zip.nebula.client.feature.rift.BacteMacroFeature;
import zip.nebula.client.feature.rift.CaducousStemMacroFeature;
import zip.nebula.client.feature.rift.navigation.CraftingRoomFeature;
import zip.nebula.client.feature.rift.crux.CruxEspFeature;
import zip.nebula.client.feature.rift.CruxMacroFeature;
import zip.nebula.client.feature.rift.navigation.HackingFeature;
import zip.nebula.client.feature.rift.navigation.LavaMazeFeature;
import zip.nebula.client.feature.rift.snake.LivingCaveSnakesFeature;
import zip.nebula.client.feature.rift.LivingMetalMacroFeature;
import zip.nebula.client.feature.rift.LivingMetalSnakeMacroFeature;
import zip.nebula.client.feature.rift.navigation.PhotonPathwayFeature;
import zip.nebula.client.feature.rift.navigation.RiftDropSellerTask;
import zip.nebula.client.feature.rift.RiftReturnFeature;
import zip.nebula.client.feature.rift.navigation.RiftStorageDepositTask;
import zip.nebula.client.feature.rift.navigation.RiftZone;
import zip.nebula.client.feature.rift.sungecko.SunGeckoHelperFeature;
import zip.nebula.client.feature.rift.SunGeckoMacroFeature;
import zip.nebula.client.feature.rift.snake.TimiteFeature;
import zip.nebula.client.feature.rift.TimiteMacroFeature;
import zip.nebula.client.feature.rift.TinyDancerFeature;
import zip.nebula.client.feature.rift.navigation.TurbulatorParkourFeature;
import zip.nebula.client.feature.rift.navigation.UpsideDownParkourFeature;
import zip.nebula.client.feature.rift.vampire.VampireSlayerAutoImpelFeature;
import zip.nebula.client.feature.rift.vampire.VampireSlayerFeature;
import zip.nebula.client.feature.rift.VampiricMelonMacroFeature;
import zip.nebula.client.feature.rift.WiltedBerberisMacroFeature;
import zip.nebula.client.model.Role;
import zip.nebula.client.module.FeatureModule;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.ui.compose.facade.ComposeGraphics;
public final class RiftModule extends FeatureModule {

    public static final RiftModule INSTANCE = new RiftModule();

    public static final String HOURGLASS = "hourglass";

    public static final long LAST_TIMESTAMP = ColorKt.Color(4289948671L);

    public static final Role role = Role.Premium;

    public static List ITEMS;

    public final RiftZone getRiftZone() {
        Object obj = null;
        RiftZone riftZone;
        if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.THE_RIFT) {
            riftZone = RiftZone.None;
        } else {
            Iterable entries = RiftZone.getEntries();
            Iterator it = entries.iterator();
            obj = null;
            while (it.hasNext()) {
                Object item = it.next();
                RiftZone riftZone2 = (RiftZone) item;
                if (Objects.equals(riftZone2.getLabel(), SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT())) {
                    obj = item;
                    break;
                }
            }
            riftZone = (RiftZone) obj;
            if ((RiftZone) obj == null) {
                riftZone = RiftZone.None;
            }
        }
        return riftZone;
    }

    @Override
    public Role getRequiredRole() {
        return role;
    }

    @Override
    public String getIconName() {
        return HOURGLASS;
    }

    @Override
    public List getEventListeners() {
        ensureListsInitialized();
        return ITEMS;
    }

    @Override
    public Color getAccentColor() {
        return ComposeGraphics.colorBox(this.getLAST_TIMESTAMP());
    }

    @Override
    public List getMacros() {
        MacroBase[] macroBases = new MacroBase[11];
        macroBases[0] = AgaricusCapMacroFeature.INSTANCE;
        macroBases[1] = BacteMacroFeature.INSTANCE;
        macroBases[2] = CaducousStemMacroFeature.INSTANCE;
        macroBases[3] = CruxMacroFeature.INSTANCE;
        macroBases[4] = LivingMetalMacroFeature.INSTANCE;
        macroBases[5] = LivingMetalSnakeMacroFeature.INSTANCE;
        macroBases[6] = SunGeckoMacroFeature.INSTANCE;
        macroBases[7] = TimiteMacroFeature.INSTANCE;
        macroBases[8] = TinyDancerFeature.INSTANCE;
        macroBases[9] = VampiricMelonMacroFeature.INSTANCE;
        macroBases[10] = WiltedBerberisMacroFeature.INSTANCE;
        return CollectionsKt.listOf(macroBases);
    }

    public RiftModule() {
        super("Skills", "Rift", "Rift farming macros, Vampire slayer helpers and Mirrorverse solvers.");
    }

    private static volatile boolean listsInitialized = false;

    private static synchronized void ensureListsInitialized() {
        if (listsInitialized) {
            return;
        }
        Object[] objs = new Object[] { AutoTubaFeature.INSTANCE, BacteArenaOverlayFeature.INSTANCE, CraftingRoomFeature.INSTANCE, CruxEspFeature.INSTANCE, HackingFeature.INSTANCE, PhotonPathwayFeature.INSTANCE, LavaMazeFeature.INSTANCE, LivingCaveSnakesFeature.INSTANCE, RiftStorageDepositTask.INSTANCE, RiftReturnFeature.INSTANCE, SunGeckoHelperFeature.INSTANCE, TimiteFeature.INSTANCE, TurbulatorParkourFeature.INSTANCE, UpsideDownParkourFeature.INSTANCE, VampireSlayerAutoImpelFeature.INSTANCE, VampireSlayerFeature.INSTANCE, RiftDropSellerTask.INSTANCE };
        ITEMS = CollectionsKt.listOf(objs);
        listsInitialized = true;
    }

    public long getLAST_TIMESTAMP() {
        return LAST_TIMESTAMP;
    }
}
