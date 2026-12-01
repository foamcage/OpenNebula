package zip.nebula.client.feature.failsafes.detector;
import java.util.Objects;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.event.WorldEvents.BlockUpdateEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.feature.fishing.tasks.FishingFlarePlacerTask;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.world.WorldUtils;
import net.minecraft.core.BlockPos;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
public final class LavaReplacedFailsafe implements FailsafeDetector {

    public static final LavaReplacedFailsafe INSTANCE = new LavaReplacedFailsafe();

    public static final String LAVA_REPLACED = "Lava Replaced";

    public static final boolean ENABLED = true;

    public static int counter;

    public static boolean active;

    public static BlockPos targetPos = BlockPos.ZERO;

    @Override
    public String getFailsafeName() {
        return LAVA_REPLACED;
    }


    @Override
    public void triggerFailsafe(Object obj) {
        FailsafeGeneralFeature.applyWithDefaults(FailsafeGeneralFeature.INSTANCE, this, 50, null, 4, null);
    }

    @Subscribe
    public final void onStart(ClientTickEvent.Start start) {
        if (active && FishingMacroFeature.INSTANCE.isInCriticalAction()) {
            if (!Objects.equals(targetPos, BlockPos.ZERO) && (counter <= 5 || !Objects.equals(WorldUtils.getLoadedBlockState(targetPos).getBlock(), Blocks.LAVA))) {
                int idx = counter++;
                if (counter > 11) {
                    FishingMacroFeature.INSTANCE.setText("Lava replaced failsafe triggered at " + targetPos + " after " + counter + " ticks");
                    this.triggerFailsafe(targetPos);
                    this.resetDetector();
                }
            } else {
                FishingMacroFeature.INSTANCE.setText("Lava replaced failsafe reset");
                this.resetDetector();
            }
        }
    }

    @Override
    public void resetDetector() {
        counter = 0;
        active = false;
        targetPos = BlockPos.ZERO;
    }

    @Override
    public boolean getEnabled() {
        return ENABLED;
    }

    public final boolean isActive() {
        return active;
    }

    @Subscribe
    public final void onChanged(BlockUpdateEvent.Changed changed) {
        double value = 0.0;
        if (!active) {
            LocalPlayer player = MinecraftAccessor.getPlayer();
            if (player != null) {
                LocalPlayer player2 = player;
                if (MinecraftAccessor.getLevel() != null) {
                    MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
                    if (activeMacro != null) {
                        MacroBase macroBase = activeMacro;
                        if (!macroBase.isPaused() && Objects.equals(macroBase.getMacroName(), FishingMacroFeature.INSTANCE.getMacroName()) && !Objects.equals(changed.getOldState().getBlock(), changed.getNewState().getBlock()) && Objects.equals(changed.getOldState().getBlock(), Blocks.LAVA) && !(WorldUtils.distanceFromCorner(changed.getPos(), player2.position()) > 16.0) && !SkyBlockProfileTracker.INSTANCE.getDEFERRED_TEXT().contains("Blazing Volcano") && !FishingFlarePlacerTask.INSTANCE.shouldFlarePlacer()) {
                            Vec3 vec;
                            label67: {
                                vec = WorldUtils.centerOf(changed.getPos());
                                player = MinecraftAccessor.getPlayer();
                                if (player != null && player.fishing != null) {
                                    Vec3 vec2 = player.fishing.position();
                                    if (vec2 != null) {
                                        value = vec2.distanceTo(vec);
                                        break label67;
                                    }
                                }
                                BlockPos activeTargetPos = FishingMacroFeature.INSTANCE.getActiveTargetPos();
                                value = activeTargetPos != null ? WorldUtils.distanceFromCorner(activeTargetPos, vec) : Double.MAX_VALUE;
                            }
                            double value2 = value;
                            BlockPos targetPos2 = FishingMacroFeature.INSTANCE.getTargetPos();
                            double value3 = targetPos2 != null ? WorldUtils.distanceFromCorner(targetPos2, vec) : Double.MAX_VALUE;
                            if (!(value2 > 2.0) || !(value3 > 2.0)) {
                                active = true;
                                targetPos = changed.getPos().immutable();
                            }
                        }
                    }
                }
            }
        }
    }

}
