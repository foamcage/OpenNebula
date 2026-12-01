package zip.nebula.client.feature.mining.mineshaft.core;

import com.mojang.blaze3d.platform.InputConstants.Key;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Set;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.collections.SetsKt;
import kotlin.enums.EnumEntries;
import kotlin.enums.EnumEntriesKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.functions.Function2;
import kotlin.jvm.internal.FunctionReferenceImpl;
import kotlin.reflect.KClass;
import kotlin.text.StringsKt;
import kotlin.time.DurationUnit;
import me.kbrewster.eventbus.Subscribe;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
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
import zip.nebula.client.core.MacroBase;
import zip.nebula.client.core.MacroLifecycleManager;
import zip.nebula.client.core.NebulaRuntime;
import zip.nebula.client.event.ChatEvents.ChatEvent;
import zip.nebula.client.event.ClientLifecycleEvents.ClientTickEvent;
import zip.nebula.client.event.InputEvents.HandleKeybindsEvent;
import zip.nebula.client.event.InventoryEvents.InventoryEvent;
import zip.nebula.client.event.DungeonAndMacroEvents.MacroLifecycleEvent;
import zip.nebula.client.event.SkyBlockEvents.MineshaftEnteredEvent;
import zip.nebula.client.event.WorldEvents.WorldChangeEvent;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.economy.bazaar.BazaarAutomationManager;
import zip.nebula.client.feature.miningqol.core.FrozenCorpseTier;
import zip.nebula.client.feature.miningqol.core.MineshaftCorpseDetector;
import zip.nebula.client.model.MacroInterruptType;
import zip.nebula.client.model.Role;
import zip.nebula.client.skyblock.menu.BackpackStorageTask;
import zip.nebula.client.skyblock.menu.SkyBlockMenuHelper;
import zip.nebula.client.skyblock.scoreboard.SkyBlockProfileTracker;
import zip.nebula.client.util.player.MinecraftAccessor;
import zip.nebula.client.util.text.NebulaChatLogger;
import zip.nebula.client.ui.compose.facade.KotlinStdlib;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.mineshaft.combat.MineshaftWardrobeGuard;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftKeyInventorySnapshot;
import zip.nebula.client.feature.mining.mineshaft.corpse.MineshaftKeyRestockManager;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftCoordinatorFeature;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftPortalEnterStep;
import zip.nebula.client.feature.mining.mineshaft.step.MineshaftStepOutcome;
public final class MineshaftHostBridgeFeature implements FeatureBase {
   public static final MineshaftHostBridgeFeature INSTANCE = new MineshaftHostBridgeFeature();
   public static final Set entries;
   public static final SettingCategory settingGroup = EnterMineshaftsFeature.INSTANCE.getSettingCategory();
   public static final Role requiredRole = Role.Beta;
   public static MineshaftHostBridgeFeature.Phase entry = MineshaftHostBridgeFeature.Phase.IDLE;
   public static MineshaftWardrobeGuard mineshaftWardrobeGuard;
   public static int count;
   public static MacroBase secondaryEntry;
   public static long timestamp;
   public static MineshaftPortalEnterStep mineshaftPortalEnter;
   public static String text;
   public static Vec3 position;
   public static int secondaryCount;
   public static MacroBase altEntry;
   public static MineshaftKeyRestockManager mineshaftKeyRestock;
   public static final ArrayList entriesList = new ArrayList();

   public final boolean isEntry() {
      return entry != MineshaftHostBridgeFeature.Phase.IDLE;
   }

   private void updateMineshaftKey() {
      if (mineshaftKeyRestock == null) {
         this.updateMineshaftPortalSecondary();
      } else {
         MineshaftKeyRestockManager mineshaftKeyRestockManager = mineshaftKeyRestock;
         MacroBase macroBase = secondaryEntry;
         if (macroBase == null || MacroLifecycleManager.INSTANCE.getActiveMacro() != macroBase) {
            mineshaftKeyRestockManager.setEntrySecondary("the host isn't running");
            this.updateEntry();
         } else if (macroBase.isPaused()) {
            MacroInterruptType pauseReason = macroBase.getPauseReason();
            mineshaftKeyRestockManager.setEntrySecondary("the " + macroBase.getMacroName() + " paused (" + (pauseReason != null ? pauseReason.name() : null) + ")");
            this.updateMineshaftPortalSecondary();
         } else if (!mineshaftKeyRestockManager.isEntrySecondary()) {
            this.updateMineshaftPortalSecondary();
         }
      }
   }

   private void updateMineshaftPortal() {
      if (mineshaftPortalEnter != null) {
         MineshaftPortalEnterStep mineshaftPortalEnterStep = mineshaftPortalEnter;
         if (secondaryEntry != null) {
            MacroBase macroBase = secondaryEntry;
            MineshaftStepOutcome mineshaftStepOutcome = mineshaftPortalEnterStep.tickTask();
            if (mineshaftStepOutcome != MineshaftStepOutcome.RUNNING) {
               if (mineshaftStepOutcome == MineshaftStepOutcome.DONE) {
                  mineshaftPortalEnter = null;
                  this.updateEntry(macroBase);
               } else {
                  MineshaftEntryOutcome mineshaftEntryOutcome = mineshaftPortalEnterStep.getMineshaftEntryOutcome();
                  double value;
                  if (position != null) {
                     Vec3 vec = position;
                     value = MinecraftAccessor.getPlayer().position().distanceToSqr(vec);
                  } else {
                     value = 0.0;
                  }

                  double value2 = value;
                  boolean flag = value2 > 4.0 && macroBase.canReturnBack();

                  String str = switch (MineshaftHostBridgeFeature.EntryAlt.secondaryStateIndices[mineshaftEntryOutcome.ordinal()]) {
                     case 1 -> "back to work as after a shaft";
                     case 2 -> "the " + macroBase.getMacroName() + " is returning";
                     default -> flag
                     ? "returning by its Return Back Route, " + NebulaRuntime.computeDistance(Math.sqrt(value2), 1) + " blocks off"
                     : "mining again from here";
                  };
                  MineshaftHostBridgeFeature mineshaftHostBridgeFeature = this;
                  CharSequence statusReason = mineshaftPortalEnterStep.getStatusReason();
                  Object obj;
                  if (statusReason.length() == 0) {
                     obj = mineshaftEntryOutcome.name();
                     mineshaftHostBridgeFeature = this;
                  } else {
                     obj = statusReason;
                  }

                  mineshaftHostBridgeFeature.updateMineshaft("Mineshaft portal not entered: " + obj + ", " + str + ".");
                  if (mineshaftEntryOutcome == MineshaftEntryOutcome.LEFT_TUNNELS) {
                     this.updateMineshaftPortalSecondary();
                  } else {
                     this.updateEntry();
                     if (mineshaftEntryOutcome == MineshaftEntryOutcome.NOT_ENTERED || mineshaftEntryOutcome == MineshaftEntryOutcome.STAYED) {
                        if (flag) {
                           MacroBase.returnBackAndContinueWithDefaults(macroBase, null, null, null, 7, null);
                        } else {
                           MiningMacroFeature.INSTANCE.updateStateDerived();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public final void setSecondaryEntry(MiningMacroFeature miningMacroFeature) {
      if (MacroLifecycleManager.INSTANCE.getActiveMacro() == miningMacroFeature) {
         secondaryEntry = miningMacroFeature;
         miningMacroFeature.updateStateAlt();
         NebulaChatLogger.logText("Mineshaft", "The " + miningMacroFeature.getMacroName() + " started inside a shaft, it runs the shaft");
         this.updateEntry(miningMacroFeature);
      }
   }

   private void updateEntry(MineshaftExitReason mineshaftExitReason, String str) {
      if (entry == MineshaftHostBridgeFeature.Phase.INSIDE) {
         if (mineshaftExitReason != MineshaftExitReason.WARP && mineshaftExitReason != MineshaftExitReason.DEATH && mineshaftExitReason != MineshaftExitReason.KICKED) {
            NebulaChatLogger.processTextAlternate("Mineshaft", str);
         } else {
            NebulaChatLogger.processTextPrimary("Mineshaft", str);
         }

         MacroBase macroBase = secondaryEntry;
         MineshaftKeyInventorySnapshot mineshaftKeyInventory = MineshaftCoordinatorFeature.INSTANCE.getMineshaftKeyInventory();
         count = MineshaftCoordinatorFeature.INSTANCE.getAltCount();
         boolean flag = macroBase != null && MacroLifecycleManager.INSTANCE.getActiveMacro() == macroBase && !macroBase.isTravelling() && macroBase.getPauseReason() == null;
         MineshaftKeyRestockManager mineshaftKeyRestockManager = flag && mineshaftKeyInventory != null ? MineshaftKeyRestockManager.COMPANION.resolveMineshaftKey(mineshaftKeyInventory, ((kotlin.jvm.functions.Function2) (_a0, _a1) -> { MineshaftHostBridgeFeature.updateMineshaftHost((MineshaftHostBridgeFeature)(this), ((java.lang.String) _a0), ((kotlin.jvm.functions.Function1) _a1)); return kotlin.Unit.INSTANCE; })) : null;
         if (mineshaftKeyRestockManager != null) {
            String text2;
            label117: {
               mineshaftKeyRestock = mineshaftKeyRestockManager;
               entry = MineshaftHostBridgeFeature.Phase.RESTOCK;
               if (mineshaftKeyInventory != null) {
                  Map entries2 = mineshaftKeyInventory.getEntries();
                  if (entries2 != null) {
                     Map map = entries2;
                     LinkedHashMap map2 = new LinkedHashMap();

                     for (Entry entry2 : ((Iterable<java.util.Map.Entry>)(map.entrySet()))) {
                        int idx = ((Number)entry2.getValue()).intValue();
                        if (idx > 0) {
                           map2.put(entry2.getKey(), entry2.getValue());
                        }
                     }

                     Set entries3 = map2.entrySet();
                     if (entries3 != null) {
                        text2 = KotlinStdlib.joinToString(entries3, null, null, null, 0, null, ((kotlin.jvm.functions.Function1) entry -> MineshaftHostBridgeFeature.resolveText((java.util.Map.Entry) entry)), 31);
                        if (text2 != null) {
                           CharSequence text3 = text2;
                           CharSequence text4;
                           if (text3.length() == 0) {
                              text4 = null;
                           } else {
                              text4 = text3;
                           }

                           text2 = (String)text4;
                           break label117;
                        }
                     }
                  }
               }

               text2 = null;
            }

            String text5 = text2;
            String text6 = text5 == null ? "none" : (EnterMineshaftsFeature.INSTANCE.getRebuyKeysUpTo().doubleValue() <= 0.0 ? "off (" + text5 + " used)" : text5);
            NebulaChatLogger.logText("Mineshaft", "Restock: the " + (macroBase != null ? macroBase.getMacroName() : null) + " waits, rebuy " + text6);
         } else {
            if (!flag && mineshaftKeyInventory != null && !mineshaftKeyInventory.getFallbackEntries().isEmpty()) {
               String text7;
               String text8;
               label123: {
                  text7 = mineshaftKeyInventory.getText();
                  if (macroBase != null) {
                     text8 = macroBase.getMacroName();
                     if (text8 != null) {
                        break label123;
                     }
                  }

                  text8 = "host";
               }

               NebulaChatLogger.processTextPrimary(
                  "Mineshaft", "The keys taken from " + text7 + " stay in your inventory, the " + text8 + " was busy after the shaft."
               );
            }

            this.updateMineshaftPortalSecondary();
         }
      }
   }

   public static final void updateMineshaftHost(MineshaftHostBridgeFeature mineshaftHostBridgeFeature, String str, Function1 callback) {
      mineshaftHostBridgeFeature.recordEntriesList(str, callback);
   }

   public final boolean shouldEntry(MiningMacroFeature miningMacroFeature) {
      if (entry == MineshaftHostBridgeFeature.Phase.IDLE || miningMacroFeature != secondaryEntry) {
         return false;
      } else if (entry != MineshaftHostBridgeFeature.Phase.OFFERED) {
         return true;
      } else {
         String labelPrimary = miningMacroFeature.getLabelPrimary();
         if (labelPrimary != null) {
            if (!Objects.equals(labelPrimary, text)) {
               NebulaChatLogger.logText("Mineshaft", "The portal waits: the " + miningMacroFeature.getMacroName() + " is busy, " + labelPrimary);
            }

            text = labelPrimary;
            return true;
         } else {
            miningMacroFeature.updateStateAlt();
            position = MinecraftAccessor.getPlayer().position();
            MineshaftPortalEnterStep mineshaftPortalEnterStep = new MineshaftPortalEnterStep(timestamp);
            mineshaftPortalEnterStep.resetTask();
            mineshaftPortalEnter = mineshaftPortalEnterStep;
            entry = MineshaftHostBridgeFeature.Phase.ENTERING;
            NebulaChatLogger.logText("Mineshaft", "Parked the " + miningMacroFeature.getMacroName() + " for the portal");
            return true;
         }
      }
   }

   private void updateEntriesList() {
      if (!entriesList.isEmpty()) {
         long timestamp2 = MineshaftCorpseDetector.INSTANCE.getTimestamp();
         CollectionsKt.removeAll(entriesList, ((kotlin.jvm.functions.Function1) stateSnapshot -> MineshaftHostBridgeFeature.canHandleTimestamp(timestamp2, (MineshaftHostBridgeFeature.StateSnapshot) stateSnapshot)));
         Object textAlt = SkyBlockMenuHelper.INSTANCE.getTextAlt();
         if (textAlt != null) {
            String str = ((String) textAlt);
            if (MinecraftAccessor.getInstance().gui.screen() instanceof AbstractContainerScreen
               && !BazaarAutomationManager.INSTANCE.isRunning()
               && !BackpackStorageTask.INSTANCE.isRunning()) {
               Iterable iterable = entriesList;
               Iterator it = iterable.iterator();

               textAlt = null;
               while (it.hasNext()) {
                     Object obj = it.next();
                     MineshaftHostBridgeFeature.StateSnapshot stateSnapshot2 = (MineshaftHostBridgeFeature.StateSnapshot)obj;
                     if (!(Boolean)stateSnapshot2.getHandler().invoke(str)) {
                        continue;
                     }

                     textAlt = obj;
                     break;
                  }

               Object stateSnapshot3 = (textAlt);
               if (stateSnapshot3 == null) {
                  entriesList.clear();
               } else if (MinecraftAccessor.getPlayer().containerMenu.getCarried().isEmpty()) {
                  SkyBlockMenuHelper.INSTANCE.updateBlockMenu();
                  entriesList.remove(stateSnapshot3);
               }
            }
         }
      }
   }

   public static final CharSequence resolveText(Entry entry2) {
      return entry2.getValue() + " " + ((FrozenCorpseTier)entry2.getKey()).getLabel();
   }


   @Subscribe
   public final void onPre(HandleKeybindsEvent.Pre pre) {
      MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
      if (!(activeMacro != null) || (!activeMacro.isPaused())) {
         if (mineshaftPortalEnter != null) {
            mineshaftPortalEnter.clearPendingWait();
         }
      }
   }




   public static final boolean canHandleTimestamp(long longVal, MineshaftHostBridgeFeature.StateSnapshot stateSnapshot) {
      return stateSnapshot.getTimestamp() < longVal;
   }

   public static final void updateMineshaftHostAlt(MineshaftHostBridgeFeature mineshaftHostBridgeFeature, MineshaftExitReason mineshaftExitReason, String str) {
      mineshaftHostBridgeFeature.updateEntry(mineshaftExitReason, str);
   }

   @Subscribe
   public final void onReceive(ChatEvent.Receive receive) {
      String str = StringsKt.trim(NebulaRuntime.parseTextSecondary(receive.getMessage().getString())).toString();
      if (mineshaftPortalEnter != null) {
         mineshaftPortalEnter.onChatMessage(str);
      }

      if (mineshaftKeyRestock != null) {
         mineshaftKeyRestock.setEntry(str);
      }
   }

   private void updateEntry(MacroBase macroBase) {
      entry = MineshaftHostBridgeFeature.Phase.INSIDE;
      MineshaftCoordinatorFeature.INSTANCE.updateText(macroBase.getMacroName(), ((kotlin.jvm.functions.Function2) (_a0, _a1) -> { MineshaftHostBridgeFeature.updateMineshaftHostAlt((MineshaftHostBridgeFeature)(this), ((zip.nebula.client.feature.mining.mineshaft.core.MineshaftExitReason) _a0), ((java.lang.String) _a1)); return kotlin.Unit.INSTANCE; }));
      if (SkyBlockMenuHelper.invokeWithDefaults(SkyBlockMenuHelper.INSTANCE, "ASCENSION_ROPE", false, 2, null) == 0) {
         this.updateMineshaft("No Ascension Rope: this shaft ends with /warp camp, without the exit bonus.");
      }
   }

   private void updateSecondaryEntry() {
      MacroBase macroBase;
      String str;
      label25: {
         macroBase = secondaryEntry;
         if (macroBase != null) {
            MacroInterruptType pauseReason = macroBase.getPauseReason();
            if (pauseReason != null) {
               MacroInterruptType macroInterruptType = pauseReason;
               str = "paused (" + macroInterruptType.name() + ")";
               if (str != null) {
                  break label25;
               }
            }
         }

         str = text;
         if (text == null) {
            str = "no answer";
         }
      }

      String text2 = str;
      this.updateMineshaft("Mineshaft portal missed: the " + (macroBase != null ? macroBase.getMacroName() : null) + " was still busy 22 s after it spawned (" + text2 + ").");
      this.updateEntry();
   }

   private void updateMineshaftPortalSecondary() {
      mineshaftPortalEnter = null;
      mineshaftKeyRestock = null;
      entry = MineshaftHostBridgeFeature.Phase.RETURN;
      secondaryCount = 0;
      int idx = EnterMineshaftsFeature.INSTANCE.getSpawningLoadout().intValue();
      MineshaftWardrobeGuard mineshaftWardrobeGuard2 = new MineshaftWardrobeGuard();
      mineshaftWardrobeGuard = idx > 0 && count != 0 && count != idx ? mineshaftWardrobeGuard2 : null;
   }


   private void updateSecondaryEntrySecondary() {
      this.updateMineshaft(
         "Mineshaft portal missed: the world changed before the " + (secondaryEntry != null ? secondaryEntry.getMacroName() : null) + " could park."
      );
      this.updateEntry();
   }

   @Override
   public SettingCategory getSettingCategory() {
      return settingGroup;
   }





   @Override
   public Role getRequiredRole() {
      return requiredRole;
   }






   private void updateEntry() {
      entry = MineshaftHostBridgeFeature.Phase.IDLE;
      mineshaftPortalEnter = null;
      mineshaftKeyRestock = null;
      count = 0;
      secondaryEntry = null;
      position = null;
   }

   static {
      MacroInterruptType[] macroInterruptTypes = new MacroInterruptType[]{MacroInterruptType.TRAVEL, MacroInterruptType.RECONNECT, MacroInterruptType.BANWAVE, MacroInterruptType.LOBBY_SWAP};
      entries = SetsKt.setOf(macroInterruptTypes);
   }

   private void updateEntrySecondary(MacroBase macroBase) {
      SkyBlockProfileTracker.Stage entry2 = SkyBlockProfileTracker.INSTANCE.getEntry();
      String str = entry2 != SkyBlockProfileTracker.Stage.DWARVEN_MINES
         ? "the player is in " + entry2.getSecondaryText() + ", not the Dwarven Mines"
         : MiningMacroFeature.INSTANCE.getLabel();
      if (str == null) {
         NebulaChatLogger.logText("Mineshaft", "The " + macroBase.getMacroName() + " goes back to work from the Base Camp");
      } else if (macroBase.canReturnBack()) {
         NebulaChatLogger.logText(
            "Mineshaft", "The " + macroBase.getMacroName() + " can't go back to work from here (" + str + "), it takes its Return Back Route"
         );
         MacroBase.returnBackAndContinueWithDefaults(macroBase, null, null, null, 7, null);
      } else {
         this.updateMineshaft("The " + macroBase.getMacroName() + " stops after the shaft: " + str + ", and it has no Return Back Route.");
         MacroLifecycleManager.INSTANCE.scheduleMacroTransition(macroBase, MacroLifecycleManager.Mode.AUTOMATION);
      }
   }

   @Subscribe
   public final void onWorldChangeEvent(WorldChangeEvent worldChangeEvent) {
      if (entry == MineshaftHostBridgeFeature.Phase.OFFERED) {
         this.updateSecondaryEntrySecondary();
      } else if (entry == MineshaftHostBridgeFeature.Phase.RESTOCK && ((mineshaftKeyRestock != null) && (mineshaftKeyRestock.isEntry()))) {
         if (mineshaftKeyRestock != null) {
            mineshaftKeyRestock.setEntrySecondary("the world changed");
         }

         this.updateMineshaftPortalSecondary();
      } else {
         if (worldChangeEvent.getWorld() != null) {
            if (mineshaftPortalEnter != null) {
               mineshaftPortalEnter.setSecondaryTimestamp(MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick());
            }
         }
      }
   }

   private void updateSecondaryCount() {
      if (!SkyBlockProfileTracker.INSTANCE.isAltActive()) {
         secondaryCount++;
         if ((long)secondaryCount < 200L) {
            return;
         }
      }

      if ((!(secondaryEntry != null) || (secondaryEntry.isPaused()))
         || (!(mineshaftWardrobeGuard != null) || (mineshaftWardrobeGuard.shouldSecondaryEnabled(EnterMineshaftsFeature.INSTANCE.getSpawningLoadout().intValue())))) {
         mineshaftWardrobeGuard = null;
         this.updateSecondaryEntryAlt();
      }
   }

   private void updateSecondaryEntryAlt() {
      MacroBase macroBase = secondaryEntry;
      this.updateEntry();
      if (macroBase != null && MacroLifecycleManager.INSTANCE.getActiveMacro() == macroBase) {
         MacroInterruptType pauseReason = macroBase.getPauseReason();
         if (!macroBase.isTravelling() && !CollectionsKt.contains(entries, pauseReason)) {
            if (pauseReason != null) {
               altEntry = macroBase;
            } else {
               this.updateEntrySecondary(macroBase);
            }
         }
      }
   }

   private void recordEntriesList(String str, Function1 callback) {
      CollectionsKt.removeAll(entriesList, ((kotlin.jvm.functions.Function1) stateSnapshot -> MineshaftHostBridgeFeature.matchesText(str, (MineshaftHostBridgeFeature.StateSnapshot) stateSnapshot)));
      entriesList.add(new MineshaftHostBridgeFeature.StateSnapshot(str, MineshaftCorpseDetector.INSTANCE.getTimestamp() + 60L, callback));
   }

   @Subscribe
   public final void onInventoryOpened(InventoryEvent.InventoryOpened inventoryOpened) {
      if (mineshaftPortalEnter != null) {
         String str;
         String text2;
         label28: {
            text2 = inventoryOpened.getInventory().getText();
            ItemStack stack = (ItemStack)inventoryOpened.getInventory().getLookupMap().get(13);
            if (stack != null) {
               Component hoverName = stack.getHoverName();
               if (hoverName != null) {
                  str = hoverName.getString();
                  if (str != null) {
                     str = NebulaRuntime.parseTextSecondary(str);
                     if (str != null) {
                        str = StringsKt.trim(str).toString();
                        if (str != null) {
                           break label28;
                        }
                     }
                  }
               }
            }

            str = "";
         }

         mineshaftPortalEnter.updateGlaciteMineshaft(text2, str);
      }
   }

   private void updateMineshaft(String str) {
      NebulaChatLogger.logText("Mineshaft", str);
      NebulaChatLogger.processTextPrimary("Mineshaft", str);
   }

   @Subscribe(
      priority = -1
   )
   public final void onStart(ClientTickEvent.Start start) {
      this.updateEntriesList();
      if (altEntry != null) {
         MacroBase macroBase = altEntry;
         if (MacroLifecycleManager.INSTANCE.getActiveMacro() != macroBase) {
            altEntry = null;
         } else if (!macroBase.isPaused()) {
            altEntry = null;
            INSTANCE.updateEntrySecondary(macroBase);
         }
      }

      switch (MineshaftHostBridgeFeature.EntryAlt.stateIndices[entry.ordinal()]) {
         case 1:
            if (MineshaftCorpseDetector.INSTANCE.getShaftFactsAlt().getTick() - timestamp > 440L) {
               this.updateSecondaryEntry();
            }
            break;
         case 2:
            this.updateMineshaftPortal();
            break;
         case 3:
            this.updateMineshaftKey();
            break;
         case 4:
            this.updateSecondaryCount();
      }
   }

   @Subscribe
   public final void onEntry(MineshaftEnteredEvent.Entry entry2) {
      if (EnterMineshaftsFeature.INSTANCE.isMineshaftsReady()) {
         MacroBase activeMacro = MacroLifecycleManager.INSTANCE.getActiveMacro();
         String str;
         if (this.isEntry()) {
            str = "a visit is already running";
         } else if (activeMacro == null) {
            str = "no macro is running";
         } else if (activeMacro != MiningMacroFeature.INSTANCE) {
            str = "the " + activeMacro.getMacroName() + " can't enter shafts";
         } else if (SkyBlockProfileTracker.INSTANCE.getEntry() != SkyBlockProfileTracker.Stage.DWARVEN_MINES) {
            str = "not in the Dwarven Mines";
         } else {
            MacroInterruptType pauseReason = ((MiningMacroFeature)activeMacro).getPauseReason();
            if ((pauseReason != null) && (pauseReason.isEnabled())) {
               MacroInterruptType pauseReason2 = ((MiningMacroFeature)activeMacro).getPauseReason();
               str = "the " + ((MiningMacroFeature)activeMacro).getMacroName() + " is paused (" + (pauseReason2 != null ? pauseReason2.name() : null) + ")";
            } else {
               str = null;
            }
         }

         String text2 = str;
         if (activeMacro == null) {
            NebulaChatLogger.logText("Mineshaft", "Mineshaft portal ignored: " + text2 + ".");
         } else if (text2 != null) {
            this.updateMineshaft("Mineshaft portal ignored: " + text2 + ".");
         } else {
            secondaryEntry = activeMacro;
            Long elapsedMs = MineshaftCorpseDetector.INSTANCE.getElapsedMs();
            timestamp = elapsedMs != null ? elapsedMs : MineshaftCorpseDetector.INSTANCE.getTimestamp();
            text = null;
            entry = MineshaftHostBridgeFeature.Phase.OFFERED;
            MineshaftCorpseDetector.INSTANCE.updateStateFallback();
         }
      }
   }

   @Subscribe
   public final void onStopped(MacroLifecycleEvent.Stopped stopped) {
      if (this.isEntry() && stopped.getMacro() == secondaryEntry) {
         if (mineshaftKeyRestock != null) {
            mineshaftKeyRestock.setEntrySecondary("the " + stopped.getMacro().getMacroName() + " stopped");
         }

         if (mineshaftPortalEnter != null) {
            mineshaftPortalEnter.stopTask();
         }

         if (entry == MineshaftHostBridgeFeature.Phase.OFFERED || entry == MineshaftHostBridgeFeature.Phase.ENTERING) {
            NebulaChatLogger.logText("Mineshaft", "Entry ended: STOPPED, the " + stopped.getMacro().getMacroName() + " stopped");
         }

         this.updateEntry();
      }
   }


   public static final boolean matchesText(String str, MineshaftHostBridgeFeature.StateSnapshot stateSnapshot) {
      return Objects.equals(stateSnapshot.getText(), str);
   }

   public static enum Phase {
      IDLE,
      OFFERED,
      ENTERING,
      INSIDE,
      RESTOCK,
      RETURN;

      public static final EnumEntries ENTRIES = EnumEntriesKt.enumEntries(values());

   }

   public static final class EntryAlt {
      public static final int[] stateIndices;
      public static final int[] secondaryStateIndices;

      static {
         int[] idxs = new int[MineshaftHostBridgeFeature.Phase.values().length];

         try {
            idxs[MineshaftHostBridgeFeature.Phase.OFFERED.ordinal()] = 1;
         } catch (NoSuchFieldError ex) {
         }

         try {
            idxs[MineshaftHostBridgeFeature.Phase.ENTERING.ordinal()] = 2;
         } catch (NoSuchFieldError ex2) {
         }

         try {
            idxs[MineshaftHostBridgeFeature.Phase.RESTOCK.ordinal()] = 3;
         } catch (NoSuchFieldError ex3) {
         }

         try {
            idxs[MineshaftHostBridgeFeature.Phase.RETURN.ordinal()] = 4;
         } catch (NoSuchFieldError ex4) {
         }

         stateIndices = idxs;
         idxs = new int[MineshaftEntryOutcome.values().length];

         try {
            idxs[MineshaftEntryOutcome.LEFT_TUNNELS.ordinal()] = 1;
         } catch (NoSuchFieldError ex5) {
         }

         try {
            idxs[MineshaftEntryOutcome.HOST_RETURNING.ordinal()] = 2;
         } catch (NoSuchFieldError ex6) {
         }

         secondaryStateIndices = idxs;
      }
   }


   public static final class StateSnapshot {
      public final String text;
      public final long timestamp;
      public final Function1 handler;

      public StateSnapshot(String text2, long timestamp2, Function1 handler2) {
         this.text = text2;
         this.timestamp = timestamp2;
         this.handler = handler2;
      }

      public final String getText() {
         return this.text;
      }

      public final long getTimestamp() {
         return this.timestamp;
      }

      public final Function1 getHandler() {
         return this.handler;
      }
   }

}
