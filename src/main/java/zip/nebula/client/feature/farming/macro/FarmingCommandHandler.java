package zip.nebula.client.feature.farming.macro;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import kotlin.collections.CollectionsKt;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.util.kotlin.KotlinResultUtils;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.rotation.core.AimSettings;
import zip.nebula.client.util.rotation.core.ExactAim;
import zip.nebula.client.util.rotation.core.Rotation;
import zip.nebula.client.util.rotation.core.RotationController;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.farming.FarmingRouteStore;
import zip.nebula.client.feature.farming.route.FarmEditorFeature;
import zip.nebula.client.feature.farming.route.FarmRouteUtils;
import zip.nebula.client.feature.farming.route.FarmSetup;
@Command(name = "nebula farming")
public final class FarmingCommandHandler {

    public static final FarmingCommandHandler INSTANCE = new FarmingCommandHandler();

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "rotate")
    public final void executeRotate(@Arg("yaw") float floatVal, @Arg("pitch") float floatVal2) {
        NebulaChatLogger.processTextSecondary("Rotating to yaw: " + floatVal + ", pitch: " + floatVal2);
        RotationController.invokeWithDefaults(RotationController.INSTANCE, new ExactAim(new Rotation(floatVal, floatVal2)), new AimSettings(0.0, false, false, null, null, ((Runnable) () -> FarmingCommandHandler.processRatio(floatVal, floatVal2)), 27, null), false, 4, null);
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "rename")
    public final void executeRename(@Arg("old") String str, @Arg("new") String str2) {
        if (!this.isReady()) {
            Object obj = FarmingRouteStore.INSTANCE.resolvePayloadForLabel(FarmRouteUtils.slugifyName(str), str2);
            if (KotlinStdlib.resultIsSuccess(obj)) {
                FarmSetup farmSetup = (FarmSetup) obj;
                NebulaChatLogger.processTextInternal("Renamed farm to '" + farmSetup.getName() + "'.");
            }
            Throwable ex = KotlinResultUtils.exceptionOrNull(obj);
            if (ex != null) {
                Throwable ex2 = ex;
                String message = ex2.getMessage();
                if (message == null) {
                    message = "Failed to rename farm.";
                }
                NebulaChatLogger.processTextPrimary(message);
            }
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "edit")
    public final void executeEdit(@Arg("name") Optional optional) {
        if (FarmEditorFeature.INSTANCE.isUiState() && !optional.isPresent()) {
            FarmEditorFeature.INSTANCE.resetStatePrimary();
        } else {
            FarmEditorFeature.INSTANCE.handleFarmEditorAlt((String) optional.orElse(null));
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "delete")
    public final void executeDelete(@Arg("name") String str, @Arg("confirm") Optional optional) {
        if (!this.isReady()) {
            String text = FarmRouteUtils.slugifyName(str);
            if (!Objects.equals(optional.orElse(null), "confirm")) {
                NebulaChatLogger.processTextPrimary("Run /nebula farming delete " + text + " confirm to delete this farm.");
            } else {
                FarmEditorFeature.INSTANCE.applyLabelPrimary(text);
            }
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "status")
    public final void executeStatus() {
        if (!this.isReadyPrimary()) {
            FarmSetup farmSetupPrimary = FarmingRouteStore.INSTANCE.getFarmSetupPrimary();
            if (farmSetupPrimary == null) {
                FarmEditorFeature.INSTANCE.applyLabelSecondary("No farms yet.");
            } else {
                FarmSetup farmSetup = farmSetupPrimary;
                FarmEditorFeature.Guide guide = FarmEditorFeature.INSTANCE.resolveGuideForFarmSetup(farmSetup);
                NebulaChatLogger.processTextInternal("Farm '" + farmSetup.getName() + "': " + KotlinStringUtils.joinToString(guide.getSteps(), " > ", ((kotlin.jvm.functions.Function1) step -> FarmingCommandHandler.resolveDone((FarmEditorFeature.Step) step))));
                NebulaChatLogger.processTextSecondary(guide.getText());
            }
        }
    }

    private boolean isReady() {
        if (this.isReadyPrimary()) {
            return true;
        } else if (!Objects.equals(MacroLifecycleManager.INSTANCE.getActiveMacro(), FarmingMacroFeature.INSTANCE)) {
            return false;
        } else {
            NebulaChatLogger.processTextPrimary("Stop Farming Macro before editing farms.");
            return true;
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "list")
    public final void executeList() {
        Object obj = null;
        if (!this.isReadyPrimary()) {
            if (FarmingRouteStore.INSTANCE.getItems().isEmpty()) {
                FarmEditorFeature.INSTANCE.applyLabelSecondary("No farms yet.");
            } else {
                FarmSetup farmSetupPrimary = FarmingRouteStore.INSTANCE.getFarmSetupPrimary();
                String text = farmSetupPrimary != null ? farmSetupPrimary.getName() : null;
                farmSetupPrimary = FarmingRouteStore.INSTANCE.getFarmSetup();
                String text2 = farmSetupPrimary != null ? farmSetupPrimary.getName() : null;
                Iterable items = FarmingRouteStore.INSTANCE.getItems();
                for (Object item : items) {
                    FarmSetup farmSetup;
                    String text3;
                    String text4;
                    String text5;
                    label57: {
                        farmSetup = (FarmSetup) item;
                        String[] strs = new String[2];
                        String text6 = "selected";
                        byte sizeDp = 0;
                        boolean matched = Objects.equals(farmSetup.getName(), text);
                        strs[sizeDp] = matched ? text6 : null;
                        text6 = "garden spawn";
                        sizeDp = 1;
                        matched = Objects.equals(farmSetup.getName(), text2);
                        strs[sizeDp] = matched ? text6 : null;
                        List list = CollectionsKt.listOfNotNull(strs);
                        text3 = FarmingRouteStore.INSTANCE.computeFarmingRouteSnapshot(farmSetup).isState() ? "ready" : "unfinished";
                        obj = farmSetup.getName();
                        text5 = KotlinStringUtils.joinToString(list, "", ((kotlin.jvm.functions.Function1) str -> FarmingCommandHandler.resolveTextForLabel((java.lang.String) str)));
                        SkyblockCropType farmType = farmSetup.getFarmType();
                        if (farmType != null) {
                            text4 = farmType.getLabel();
                            if (text4 != null) {
                                break label57;
                            }
                        }
                        text4 = "no crop";
                    }
                    int count = farmSetup.getNodes().size();
                    String text7 = text4;
                    String text8 = text5;
                    NebulaChatLogger.processTextSecondary(obj + text8 + ": " + text7 + ", " + count + " nodes, " + text3);
                }
            }
        }
    }

    private boolean isReadyPrimary() {
        if (FarmingRouteStore.INSTANCE.isReady()) {
            return false;
        } else {
            NebulaChatLogger.processTextPrimary("Your farms aren't loaded. Go to your Garden and try again.");
            return true;
        }
    }

    @dev.rollczi.litecommands.annotations.execute.Execute(name = "switch")
    public final void executeSwitch(@Arg("name") String str) {
        if (!this.isReadyPrimary()) {
            Iterable items = FarmingRouteStore.INSTANCE.getItems();
            Iterator it = items.iterator();
            Object obj;
            obj = null;
            while (it.hasNext()) {
                    Object item = it.next();
                    FarmSetup farmSetup = (FarmSetup) item;
                    if (!Objects.equals(farmSetup.getName(), FarmRouteUtils.slugifyName(str))) {
                        continue;
                    }
                    obj = item;
                    break;
                }
            obj = (FarmSetup) obj;
            if ((FarmSetup) obj == null) {
                NebulaChatLogger.processTextPrimary("No farm named '" + str + "'.");
            } else {
                FarmSetup farmSetup2 = (FarmSetup) obj;
                FarmingMacroFeature.INSTANCE.applyFarmSetupPrimary(farmSetup2);
            }
        }
    }

    public static final CharSequence resolveTextForLabel(String str) {
        return " (" + str + ")";
    }

    public static final CharSequence resolveDone(FarmEditorFeature.Step step) {
        return step.getName() + " " + (step.isDone() ? "done" : "to do");
    }

    public static final void processRatio(float floatVal, float floatVal2) {
        NebulaChatLogger.processTextInternal("Finished rotating to yaw: " + floatVal + ", pitch: " + floatVal2);
    }
}
