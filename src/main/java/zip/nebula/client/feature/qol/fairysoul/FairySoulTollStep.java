package zip.nebula.client.feature.qol.fairysoul;

import androidx.compose.runtime.internal.StabilityInferred;
import java.util.Iterator;
import java.util.Objects;
import kotlin.NoWhenBranchMatchedException;
import kotlin.jvm.JvmField;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.time.DurationKt;
import kotlin.time.DurationUnit;
import kotlin.time.TimeSource.Monotonic;
import kotlin.time.TimeSource.Monotonic.ValueTimeMark;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.ClickEvent.RunCommand;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.protocol.common.ServerboundCustomClickActionPacket;
import zip.nebula.client.api.TaskStepResult;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.feature.combat.crimson.CrimsonNpcClickTask;
import zip.nebula.client.feature.qol.FairySoulMacroFeature;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import net.minecraft.core.BlockPos;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.misc.FairySoulStep;
public final class FairySoulTollStep extends FairySoulStep {
   public final int tollCostCoins;
   public final CrimsonNpcClickTask npcClicker;
   public ValueTimeMark interactionStartMark;
   public ValueTimeMark confirmSentMark;
   public static final long INTERACTION_TIMEOUT = DurationKt.toDuration(8, DurationUnit.SECONDS);
   public static final long CONFIRM_DELAY = DurationKt.toDuration(2, DurationUnit.SECONDS);

   public FairySoulTollStep(String str, BlockPos pos, int tollCostCoins2) {
      super(FairySoulSkipReason.TOLL);
      this.tollCostCoins = tollCostCoins2;
      this.npcClicker = new CrimsonNpcClickTask(str, pos);
   }

   @Override
   public FairySoulStep.StepStatus tickStep() {
      if (this.interactionStartMark == null) {
         if (SkyBlockProfileTracker.INSTANCE.getAmount() < (double)this.tollCostCoins) {
            FairySoulStep.StepStatus SKIP = FairySoulStep.StepStatus.SKIP;
            NebulaChatLogger.processTextPrimary(
               FairySoulMacroFeature.INSTANCE.getMacroName(),
               "A fairy soul is behind a " + this.tollCostCoins + " coin toll, and the purse is short. Skipping this fairy soul..."
            );
            return SKIP;
         }

         TaskStepResult state = this.npcClicker.getState();
         if (Objects.equals(state, TaskStepResult.Running.INSTANCE)) {
            return FairySoulStep.StepStatus.RUNNING;
         }

         if (!Objects.equals(state, TaskStepResult.Done.INSTANCE)) {
            if (state instanceof TaskStepResult.Failed) {
               return FairySoulStep.StepStatus.RETRY;
            }

            throw new NoWhenBranchMatchedException();
         }

         this.interactionStartMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
      }

      ValueTimeMark confirmSentMark2 = this.confirmSentMark;
      if (confirmSentMark2 != null) {
         long val = KotlinStdlib.valueTimeMarkUnbox(confirmSentMark2);
         return KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(val), CONFIRM_DELAY)
               > 0
            ? FairySoulStep.StepStatus.DONE
            : FairySoulStep.StepStatus.RUNNING;
      } else {
         return KotlinStdlib.durationCompare(KotlinStdlib.valueTimeMarkElapsedNow(KotlinStdlib.valueTimeMarkUnbox(this.interactionStartMark)), INTERACTION_TIMEOUT)
               > 0
            ? FairySoulStep.StepStatus.DONE
            : FairySoulStep.StepStatus.RUNNING;
      }
   }

   @Override
   public void onChatComponent(Component component) {
      if (this.interactionStartMark != null
         && this.confirmSentMark == null
         && NebulaRuntime.parseTextSecondary(component.getString()).startsWith("Select an option:")) {
         Iterable siblings = component.getSiblings();
         Iterator it = siblings.iterator();

         Object obj;
         while (true) {
            if (it.hasNext()) {
               Object item = it.next();
               Component component2 = (Component)item;
               obj = component2.getStyle().getColor();
               obj = obj != null ? ((TextColor)obj).getValue() : null;
               TextColor textColor = TextColor.fromLegacyFormat(ChatFormatting.GREEN);
               if (!Objects.equals(obj, textColor != null ? textColor.getValue() : null)) {
                  continue;
               }

               obj = (Component)item;
               break;
            }

            obj = null;
            break;
         }

         if (obj != null) {
            Style style = ((Component)obj).getStyle();
            if (style != null) {
               ClickEvent clickEvent = style.getClickEvent();
               if (clickEvent != null) {
                  ClickEvent clickEvent2 = clickEvent;
                  switch ((Object) (clickEvent2)) {
                     case ClickEvent.RunCommand _ -> {
      NebulaChatLogger.processTextAlt(((RunCommand)clickEvent2).command(), true);
                     }
                     case ClickEvent.Custom _ -> {
      MinecraftAccessor.getPlayer()
                           .connection
                           .send(
                              new ServerboundCustomClickActionPacket(
                                 ((ClickEvent.Custom)clickEvent2).id(), ((ClickEvent.Custom)clickEvent2).payload()
                              )
                           );
                     }
                     case null, default -> {
      return;
                     }
                  }

                  this.confirmSentMark = KotlinStdlib.valueTimeMarkBox(KotlinStdlib.monotonicMarkNow());
                  return;
               }
            }
         }
      }
   }

   @Override
   public void cancelStep() {
      this.npcClicker.resetState();
   }

}
