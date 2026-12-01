package zip.nebula.client.feature.slayer.core;

import dev.rollczi.litecommands.annotations.argument.Arg;
import dev.rollczi.litecommands.annotations.command.Command;
import dev.rollczi.litecommands.annotations.permission.Permission;
import java.util.Iterator;
import kotlin.Unit;
import kotlin.text.StringsKt;
import zip.nebula.client.skyblock.area.SkyblockRealm;
import zip.nebula.client.util.kotlin.KotlinStringUtils;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.feature.slayer.SlayerMaddoxNavigator;
import zip.nebula.client.feature.slayer.SlayerQuestTracker;
@Command(
   name = "nebula slayer"
)
public final class SlayerCommand {
   public static final SlayerCommand INSTANCE = new SlayerCommand();


   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "maddox stop"
   )
   @Permission({"nebula.dev"})
   public final void executeMaddoxStop() {
      if (!SlayerMaddoxNavigator.INSTANCE.isRunning()) {
         NebulaChatLogger.processTextSecondary("Slayer", "MaddoxService is not running.");
      } else {
         SlayerMaddoxNavigator.INSTANCE.stopTask();
         NebulaChatLogger.processTextAlternate("Slayer", "MaddoxService stopped.");
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "maddox startManual"
   )
   @Permission({"nebula.dev"})
   public final void executeMaddoxStartmanual(@Arg("boss") String str, @Arg("tier") int idx) {
      this.updateText(str, idx, true);
   }


   public static final CharSequence resolveText(SkyblockRealm skyblockRealm) {
      SlayerBossType slayerBossType = SlayerQuestTracker.INSTANCE.resolveSnapshotStateSecondary(skyblockRealm);
      if (slayerBossType != null) {
         String label = slayerBossType.getLabel();
         if (label != null) {
            return skyblockRealm + ": " + label + " " + SlayerQuestTracker.INSTANCE.resolveSnapshotState(skyblockRealm);
         }
      }

      return skyblockRealm + ": " + "None" + " " + SlayerQuestTracker.INSTANCE.resolveSnapshotState(skyblockRealm);
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "quest status"
   )
   @Permission({"nebula.dev"})
   public final void executeQuestStatus() {
      String str;
      SlayerQuestStage slayerQuestStage;
      label14: {
         slayerQuestStage = SlayerQuestTracker.INSTANCE.getUiState();
         SlayerBossType revenantHorror = SlayerQuestTracker.INSTANCE.getRevenantHorror();
         if (revenantHorror != null) {
            str = revenantHorror.getLabel();
            if (str != null) {
               break label14;
            }
         }

         str = "None";
      }

      int count = SlayerQuestTracker.INSTANCE.getCount();
      long secondaryUi = SlayerQuestTracker.INSTANCE.getSecondaryUi();
      long altUi = SlayerQuestTracker.INSTANCE.getAltUi();
      boolean isSecondaryActive = SlayerQuestTracker.INSTANCE.isSecondaryActive();
      int countSecondary = SlayerQuestTracker.INSTANCE.getCountSecondary();
      long val = altUi;
      long val2 = secondaryUi;
      int idx = count;
      String text = str;
      SlayerQuestStage slayerQuestStage2 = slayerQuestStage;
      NebulaChatLogger.processText(
         "Slayer", "Quest: " + slayerQuestStage2 + " | Boss: " + text + " " + idx + " | Kills: " + val2 + "/" + val + " (" + countSecondary + "%) | Auto: " + isSecondaryActive
      );
      String formatted = KotlinStringUtils.joinToString(SkyblockRealm.getEntries(), " | ", ((kotlin.jvm.functions.Function1) skyblockRealm -> SlayerCommand.resolveText((SkyblockRealm) skyblockRealm)));
      SkyblockRealm overworld = SlayerQuestTracker.INSTANCE.getOverworld();
      SkyblockRealm overworldSecondary = SlayerQuestTracker.INSTANCE.getOverworldSecondary();
      NebulaChatLogger.processText("Slayer", "Tracking: " + overworldSecondary + " (in " + overworld + ") | " + formatted);
   }

   public static final Unit resolveSlayer(String str) {
      NebulaChatLogger.processTextSecondary("Slayer", "MaddoxService failed: " + str);
      return Unit.INSTANCE;
   }

   static {
   }

   public static final CharSequence resolveTextAlt(SlayerBossType slayerBossType) {
      return slayerBossType.name();
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "quest reset"
   )
   @Permission({"nebula.dev"})
   public final void executeQuestReset() {
      SlayerQuestTracker.INSTANCE.clearState();
      NebulaChatLogger.processTextAlternate("Slayer", "Quest tracker reset.");
   }

   public static final void updateSlayer() {
      NebulaChatLogger.processTextAlternate("Slayer", "MaddoxService completed successfully.");
   }

   private void updateText(String str2, int idx, boolean flag) {
      Iterable entries = SlayerBossType.getEntries();
      Iterator it = entries.iterator();

      Object obj;
      obj = null;
      while (it.hasNext()) {

         Object item = it.next();
         SlayerBossType slayerBossType2 = (SlayerBossType)item;
         if (StringsKt.equals(slayerBossType2.name(), str2, true) || StringsKt.equals(slayerBossType2.getLabel(), str2, true)) {
            obj = item;
            break;
         }
      }

      obj = (SlayerBossType)obj;
      if ((SlayerBossType)obj == null) {
         NebulaChatLogger.processTextSecondary(
            "Slayer",
            "Unknown boss \""
               + str2
               + "\". Valid: "
               + KotlinStringUtils.joinToString(SlayerBossType.getEntries(), ", ", ((kotlin.jvm.functions.Function1) slayerBossType -> SlayerCommand.resolveTextAlt((SlayerBossType) slayerBossType)))
         );
      } else {
         SlayerBossType slayerBossType3 = (SlayerBossType)obj;
         if (!(1 <= idx) || (idx >= 6)) {
            NebulaChatLogger.processTextSecondary("Slayer", "Tier must be between 1 and 5.");
         } else if (SlayerMaddoxNavigator.INSTANCE.isRunning()) {
            NebulaChatLogger.processTextSecondary("Slayer", "MaddoxService is already running.");
         } else {
            SlayerMaddoxNavigator.INSTANCE
               .startMaddoxNavigation(
                  new MaddoxTarget(slayerBossType3, idx), new MaddoxSettings(((Runnable) SlayerCommand::updateSlayer), ((kotlin.jvm.functions.Function1) str -> SlayerCommand.resolveSlayer((java.lang.String) str)), flag)
               );
            String text = flag ? " (manual)" : "";
            String label = slayerBossType3.getLabel();
            NebulaChatLogger.processText("Slayer", "Started MaddoxService for " + label + " tier " + idx + text + ".");
         }
      }
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "maddox start"
   )
   @Permission({"nebula.dev"})
   public final void executeMaddoxStart(@Arg("boss") String str, @Arg("tier") int idx) {
      this.updateText(str, idx, false);
   }

   @dev.rollczi.litecommands.annotations.execute.Execute(
      name = "maddox status"
   )
   @Permission({"nebula.dev"})
   public final void executeMaddoxStatus() {
      if (!SlayerMaddoxNavigator.INSTANCE.isRunning()) {
         NebulaChatLogger.processText("Slayer", "MaddoxService is not running.");
      } else {
         MaddoxTarget maddoxTarget;
         String str;
         label24: {
            maddoxTarget = SlayerMaddoxNavigator.INSTANCE.getMaddoxTarget();
            if (maddoxTarget != null) {
               SlayerBossType slayerType = maddoxTarget.getSlayerType();
               if (slayerType != null) {
                  str = slayerType.getLabel();
                  break label24;
               }
            }

            str = null;
         }

         NebulaChatLogger.processText("Slayer", "MaddoxService running \u2014 " + str + " tier " + (maddoxTarget != null ? maddoxTarget.getTier() : null));
      }
   }
}
