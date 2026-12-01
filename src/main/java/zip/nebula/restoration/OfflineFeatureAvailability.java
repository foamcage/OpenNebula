package zip.nebula.restoration;

import java.util.Set;
import zip.nebula.client.feature.FeatureBase;
import zip.nebula.client.feature.autonucleus.AutoNucleusFeature;
import zip.nebula.client.feature.autonucleus.setup.LobbySetupFeature;
import zip.nebula.client.feature.carnival.BeachBallMacroFeature;
import zip.nebula.client.feature.carnival.CarnivalMacroFeature;
import zip.nebula.client.feature.carnival.FruitDiggingSolverFeature;
import zip.nebula.client.feature.carnival.ShinyPigMacroFeature;
import zip.nebula.client.feature.combat.healing.AutoHealFeature;
import zip.nebula.client.feature.combat.core.AutoSaltFeature;
import zip.nebula.client.feature.combat.BalMacroFeature;
import zip.nebula.client.feature.combat.CombatMacroFeature;
import zip.nebula.client.feature.combat.crimson.CrimsonReputationMacroFeature;
import zip.nebula.client.feature.combat.DianaMacroFeature;
import zip.nebula.client.feature.debug.ChatClickDumperFeature;
import zip.nebula.client.feature.debug.ExampleMacroFeature;
import zip.nebula.client.feature.debug.InventoryDumperFeature;
import zip.nebula.client.feature.debug.ItemMetadataCopierFeature;
import zip.nebula.client.feature.debug.MineshaftCaptureFeature;
import zip.nebula.client.feature.debug.MiningStopsFeature;
import zip.nebula.client.feature.debug.PacketLoggerFeature;
import zip.nebula.client.feature.debug.PlaytimeFarmerFeature;
import zip.nebula.client.feature.debug.RescueCaptureFeature;
import zip.nebula.client.feature.debug.TickLoggerFeature;
import zip.nebula.client.feature.dojo.ControlChallengeFeature;
import zip.nebula.client.feature.dojo.DisciplineChallengeFeature;
import zip.nebula.client.feature.dojo.ForceChallengeFeature;
import zip.nebula.client.feature.dojo.MasteryChallengeFeature;
import zip.nebula.client.feature.dojo.StaminaChallengeFeature;
import zip.nebula.client.feature.dojo.SwiftnessChallengeFeature;
import zip.nebula.client.feature.dojo.TenacityChallengeFeature;
import zip.nebula.client.feature.dungeonsolvers.terminal.ArrowAlignDeviceFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.BlazeSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.BoulderSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.CreeperBeamSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.IceFillSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.IcePathSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.terminal.LeversDeviceFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.LividSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.QuizSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.terminal.ShootTargetsDeviceFeature;
import zip.nebula.client.feature.dungeonsolvers.terminal.SimonSaysDeviceFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.TeleportMazeSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalAuraFeature;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalHudFeature;
import zip.nebula.client.feature.dungeonsolvers.terminal.TerminalSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.ThreeWeirdosSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.TicTacToeSolverFeature;
import zip.nebula.client.feature.dungeonsolvers.puzzle.WaterBoardSolverFeature;
import zip.nebula.client.feature.dungeonutils.qol.AutoCloseChestFeature;
import zip.nebula.client.feature.dungeonutils.leap.AutoLeapFeature;
import zip.nebula.client.feature.dungeonutils.qol.AutoMageGyroFeature;
import zip.nebula.client.feature.dungeonutils.qol.AutoRequeueFeature;
import zip.nebula.client.feature.dungeonutils.m7.BloodCampHelperFeature;
import zip.nebula.client.feature.dungeonutils.qol.BonzoHelperFeature;
import zip.nebula.client.feature.dungeonutils.brush.BrushFeature;
import zip.nebula.client.feature.dungeonutils.m7.CrystalAuraFeature;
import zip.nebula.client.feature.dungeonutils.secret.DungeonBreakerFeature;
import zip.nebula.client.feature.dungeonutils.qol.DungeonCooldownFeature;
import zip.nebula.client.feature.dungeonutils.map.DungeonMapHudFeature;
import zip.nebula.client.feature.dungeonutils.map.DungeonScannerFeature;
import zip.nebula.client.feature.dungeonutils.room.DungeonSplitsFeature;
import zip.nebula.client.feature.dungeonutils.qol.EspFeature;
import zip.nebula.client.feature.dungeonutils.m7.F7TitlesFeature;
import zip.nebula.client.feature.dungeonutils.m7.FireFreezeTimerFeature;
import zip.nebula.client.feature.dungeonutils.qol.GyroRadiusFeature;
import zip.nebula.client.feature.dungeonutils.qol.ItemTimersFeature;
import zip.nebula.client.feature.dungeonutils.m7.LastBreathHelperFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7ArrivalCounterFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7ArrowStackGuideFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonReportsFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonSplitsFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7DragonVisualsFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7P5TimingFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7RelicHelperFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7SpawnTimersFeature;
import zip.nebula.client.feature.dungeonutils.m7.M7VisualCleanupFeature;
import zip.nebula.client.feature.dungeonutils.room.MimicDetectorFeature;
import zip.nebula.client.feature.dungeonutils.m7.RagnarockFeature;
import zip.nebula.client.feature.dungeonutils.brush.ReplaceDioriteFeature;
import zip.nebula.client.feature.dungeonutils.secret.RoomEtherwarpFeature;
import zip.nebula.client.feature.dungeonutils.route.RoutesFeature;
import zip.nebula.client.feature.dungeonutils.room.ScoreCalculationFeature;
import zip.nebula.client.feature.dungeonutils.secret.SecretAuraFeature;
import zip.nebula.client.feature.dungeonutils.secret.SecretWaypointsFeature;
import zip.nebula.client.feature.dungeonutils.leap.SpiritLeapFeature;
import zip.nebula.client.feature.dungeonutils.leap.SpiritLeapMenuFeature;
import zip.nebula.client.feature.dungeonutils.secret.SuperboomSwapFeature;
import zip.nebula.client.feature.dungeonutils.qol.TerminatorClickerFeature;
import zip.nebula.client.feature.dungeonutils.qol.TickTimersFeature;
import zip.nebula.client.feature.dungeonutils.qol.UltimateNotificationsFeature;
import zip.nebula.client.feature.dungeonutils.m7.WitherDoorEspFeature;
import zip.nebula.client.feature.economy.auction.AuctionListingFeature;
import zip.nebula.client.feature.economy.auction.AuctionMacroFeature;
import zip.nebula.client.feature.economy.tracker.ChocolateEggsEspFeature;
import zip.nebula.client.feature.economy.MuseumMacroFeature;
import zip.nebula.client.feature.economy.tracker.ProfitTrackerFeature;
import zip.nebula.client.feature.failsafes.reaction.BanwaveHandlerFeature;
import zip.nebula.client.feature.failsafes.reaction.BlocksNotBreakingFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.ChatMentionFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.DisconnectFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.DuplicatePlayerFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.EnvironmentChangeFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.FailedEtherwarpFailsafeFeature;
import zip.nebula.client.feature.failsafes.reaction.FailsafeAlertsFeature;
import zip.nebula.client.feature.failsafes.FailsafeGeneralFeature;
import zip.nebula.client.feature.failsafes.FakeVoidFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.GuiOpenFailsafeFeature;
import zip.nebula.client.feature.failsafes.ItemChangeFailsafeFeature;
import zip.nebula.client.feature.failsafes.reaction.MacroBreaksFeature;
import zip.nebula.client.feature.failsafes.MassTeleportFailsafeFeature;
import zip.nebula.client.feature.failsafes.reaction.PlayerAlertFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.PlayerGriefingFailsafeFeature;
import zip.nebula.client.feature.failsafes.RecordingFeature;
import zip.nebula.client.feature.failsafes.RotationFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.SkyBlockMenuFailsafeFeature;
import zip.nebula.client.feature.failsafes.TeleportFailsafeFeature;
import zip.nebula.client.feature.failsafes.UpcomingStaffCheckFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.VelocityFailsafeFeature;
import zip.nebula.client.feature.failsafes.detector.WarpFailsafeFeature;
import zip.nebula.client.feature.farming.pest.AutoPestRepellentFeature;
import zip.nebula.client.feature.farming.pest.AutoPestTrapsFeature;
import zip.nebula.client.feature.farming.pest.AutoSprayonatorFeature;
import zip.nebula.client.feature.farming.route.FarmEditorFeature;
import zip.nebula.client.feature.farming.FarmingMacroFeature;
import zip.nebula.client.feature.farming.visitor.GuestVisitFailsafeFeature;
import zip.nebula.client.feature.farming.macro.JacobSContestFeature;
import zip.nebula.client.feature.farming.pest.LassoPestsFeature;
import zip.nebula.client.feature.farming.PestMacroFeature;
import zip.nebula.client.feature.farming.VisitorsMacroFeature;
import zip.nebula.client.feature.fishing.FishingMacroFeature;
import zip.nebula.client.feature.foraging.BeaconSolverFeature;
import zip.nebula.client.feature.foraging.ForagingMacroFeature;
import zip.nebula.client.feature.foraging.LushlilacFeature;
import zip.nebula.client.feature.foraging.SignalEnhancerSolverFeature;
import zip.nebula.client.feature.hunting.AntMacroFeature;
import zip.nebula.client.feature.hunting.AttributeMaxerFeature;
import zip.nebula.client.feature.hunting.AutoLassoFeature;
import zip.nebula.client.feature.hunting.FishingHuntingFeature;
import zip.nebula.client.feature.hunting.FloorDropFeature;
import zip.nebula.client.feature.hunting.HelpersFeature;
import zip.nebula.client.feature.hunting.HideonShardFeature;
import zip.nebula.client.feature.hunting.InvisibugShardFeature;
import zip.nebula.client.feature.hunting.LotusAtollTracersFeature;
import zip.nebula.client.feature.hunting.MoongladeMarshTracersFeature;
import zip.nebula.client.feature.hunting.MudwormEspFeature;
import zip.nebula.client.feature.hunting.MudwormShardFeature;
import zip.nebula.client.feature.hunting.SafariTracersFeature;
import zip.nebula.client.feature.hunting.TorrhusCanyonTracersFeature;
import zip.nebula.client.feature.inventoryqol.custom.CustomInventoryFeature;
import zip.nebula.client.feature.inventoryqol.wardrobe.EquipmentSetsFeature;
import zip.nebula.client.feature.inventoryqol.search.InventorySearchFeature;
import zip.nebula.client.feature.inventoryqol.search.ItemPricesFeature;
import zip.nebula.client.feature.inventoryqol.pets.PetsFeature;
import zip.nebula.client.feature.inventoryqol.presets.StoragePresetsFeature;
import zip.nebula.client.feature.inventoryqol.wardrobe.WardrobeFeature;
import zip.nebula.client.feature.kuudrautils.AutoDirectionFeature;
import zip.nebula.client.feature.kuudrautils.AutoRendFeature;
import zip.nebula.client.feature.kuudrautils.KuudraLegoSoundFeature;
import zip.nebula.client.feature.kuudrautils.PearlSwapFeature;
import zip.nebula.client.feature.mining.DwarvenCommissionsMacroFeature;
import zip.nebula.client.feature.mining.mineshaft.core.EnterMineshaftsFeature;
import zip.nebula.client.feature.mining.GlaciteCommissionsMacroFeature;
import zip.nebula.client.feature.mining.mineshaft.nav.MineshaftCoordinatorFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftHostBridgeFeature;
import zip.nebula.client.feature.mining.mineshaft.core.MineshaftMacroFeature;
import zip.nebula.client.feature.mining.MiningMacroFeature;
import zip.nebula.client.feature.mining.PowderMacroFeature;
import zip.nebula.client.feature.miningqol.forge.AutoForgeFeature;
import zip.nebula.client.feature.miningqol.core.CorpseEspFeature;
import zip.nebula.client.feature.miningqol.FossilExcavatorFeature;
import zip.nebula.client.feature.miningqol.core.JasperDrillExploitFeature;
import zip.nebula.client.feature.miningqol.LobbySwapperFeature;
import zip.nebula.client.feature.miningqol.MetalDetectorMacroFeature;
import zip.nebula.client.feature.miningqol.core.MineshaftPortalHiderFeature;
import zip.nebula.client.feature.miningqol.core.MiningConsumablesFeature;
import zip.nebula.client.feature.miningqol.RouteObstacleMinerFeature;
import zip.nebula.client.feature.miningqol.core.StructureScannerFeature;
import zip.nebula.client.feature.miningqol.core.ThystHiderFeature;
import zip.nebula.client.feature.misc.AlchemyMacroFeature;
import zip.nebula.client.feature.misc.BottleFillerFeature;
import zip.nebula.client.feature.misc.general.HardRestartFeature;
import zip.nebula.client.feature.misc.general.JerryHandlerFeature;
import zip.nebula.client.feature.misc.general.MouseHandFeature;
import zip.nebula.client.feature.misc.general.PerformanceOptimizationFeature;
import zip.nebula.client.feature.misc.general.PrimalFearHandlerFeature;
import zip.nebula.client.feature.misc.general.SchedulerFeature;
import zip.nebula.client.feature.pelthunter.PeltEspFeature;
import zip.nebula.client.feature.pelthunter.PeltHunterFeature;
import zip.nebula.client.feature.qol.automation.AutoAuctionHouseOpenerFeature;
import zip.nebula.client.feature.qol.misc.AutoChatSwapFeature;
import zip.nebula.client.feature.qol.action.AutoClickerFeature;
import zip.nebula.client.feature.qol.automation.AutoConversationFeature;
import zip.nebula.client.feature.qol.AutoExperimentFeature;
import zip.nebula.client.feature.qol.misc.AutoGfsFeature;
import zip.nebula.client.feature.qol.automation.AutoHarpFeature;
import zip.nebula.client.feature.qol.automation.AutoJaxFeature;
import zip.nebula.client.feature.qol.misc.AutoJoinFeature;
import zip.nebula.client.feature.qol.action.ClickBlockerFeature;
import zip.nebula.client.feature.qol.action.DaggerSwapperFeature;
import zip.nebula.client.feature.qol.fairysoul.FairySoulAuraFeature;
import zip.nebula.client.feature.qol.FairySoulMacroFeature;
import zip.nebula.client.feature.qol.GalateaUnlockerFeature;
import zip.nebula.client.feature.qol.automation.GiftHelperFeature;
import zip.nebula.client.feature.qol.action.HyperionNoTpFeature;
import zip.nebula.client.feature.qol.automation.MinionsFeature;
import zip.nebula.client.feature.qol.action.MovementFeature;
import zip.nebula.client.feature.qol.action.MovementQolFeature;
import zip.nebula.client.feature.qol.misc.NickDetectorFeature;
import zip.nebula.client.feature.qol.misc.NoCookieWarningFeature;
import zip.nebula.client.feature.qol.misc.NoCursorResetFeature;
import zip.nebula.client.feature.qol.action.NoPearlInteractFeature;
import zip.nebula.client.feature.qol.automation.NpcFinderFeature;
import zip.nebula.client.feature.qol.misc.ResourcePackSpooferFeature;
import zip.nebula.client.feature.qol.action.SlotClickerFeature;
import zip.nebula.client.feature.qol.misc.SoundSilencerFeature;
import zip.nebula.client.feature.qol.automation.StashPickerFeature;
import zip.nebula.client.feature.qol.action.ZeroPingEtherwarpFeature;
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
import zip.nebula.client.feature.rift.RiftReturnFeature;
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
import zip.nebula.client.feature.routes.engine.ObstacleRenderingFeature;
import zip.nebula.client.feature.routes.engine.PathfindingSettingsFeature;
import zip.nebula.client.feature.routes.editor.RouteEditorFeature;
import zip.nebula.client.feature.routes.engine.RouteRenderingFeature;
import zip.nebula.client.feature.routes.engine.TravelWeightsFeature;
import zip.nebula.client.feature.routes.engine.WorldCachingHudFeature;
import zip.nebula.client.feature.slayer.BloodfiendSlayerFeature;
import zip.nebula.client.feature.slayer.InfernoSlayerFeature;
import zip.nebula.client.feature.slayer.RevenantSlayerSettingsFeature;
import zip.nebula.client.feature.slayer.core.SlayerMainFeature;
import zip.nebula.client.feature.slayer.SvenSlayerSettingsFeature;
import zip.nebula.client.feature.slayer.TarantulaSlayerFeature;
import zip.nebula.client.feature.slayer.VoidgloomSlayerMacroFeature;
import zip.nebula.client.feature.visuals.overlay.AntiDebuffFeature;
import zip.nebula.client.feature.visuals.camera.CameraPerspectiveFeature;
import zip.nebula.client.feature.visuals.hud.CrosshairIndicatorFeature;
import zip.nebula.client.feature.visuals.overlay.CustomBlockHighlightFeature;
import zip.nebula.client.feature.visuals.hud.CustomChatFeature;
import zip.nebula.client.feature.visuals.overlay.CustomEspFeature;
import zip.nebula.client.feature.visuals.hud.CustomGifHudFeature;
import zip.nebula.client.feature.visuals.environment.CustomRainWeatherFeature;
import zip.nebula.client.feature.visuals.hud.CustomScoreboardFeature;
import zip.nebula.client.feature.visuals.environment.CustomSkyFeature;
import zip.nebula.client.feature.visuals.environment.CustomSkyPresetFeature;
import zip.nebula.client.feature.visuals.environment.CustomSnowWeatherFeature;
import zip.nebula.client.feature.visuals.environment.CustomWeatherFeature;
import zip.nebula.client.feature.visuals.environment.DisableWeatherFeature;
import zip.nebula.client.feature.visuals.overlay.EtherwarpOverlayFeature;
import zip.nebula.client.feature.visuals.camera.FreeCamFeature;
import zip.nebula.client.feature.visuals.camera.FreeLookFeature;
import zip.nebula.client.feature.visuals.environment.FullBrightFeature;
import zip.nebula.client.feature.visuals.camera.HandChamsFeature;
import zip.nebula.client.feature.visuals.camera.HandChamsPresetFeature;
import zip.nebula.client.feature.visuals.overlay.HideDamageTextFeature;
import zip.nebula.client.feature.visuals.overlay.HideEntityFireFeature;
import zip.nebula.client.feature.visuals.overlay.HideParticlesFeature;
import zip.nebula.client.feature.visuals.hud.HideStatusEffectsFeature;
import zip.nebula.client.feature.visuals.hud.InventoryPreviewFeature;
import zip.nebula.client.feature.visuals.camera.ItemAnimationsFeature;
import zip.nebula.client.feature.visuals.hud.LagDetectorFeature;
import zip.nebula.client.feature.visuals.camera.MotionBlurFeature;
import zip.nebula.client.feature.visuals.MusicHudFeature;
import zip.nebula.client.feature.visuals.overlay.NickProtectFeature;
import zip.nebula.client.feature.visuals.camera.PlayerModelScalingFeature;
import zip.nebula.client.feature.visuals.overlay.ProfileIdProtectFeature;
import zip.nebula.client.feature.visuals.hud.StatusHudFeature;

public final class OfflineFeatureAvailability {
   public static final Set<Class<?>> INSTALLED_TYPES = Set.of(
      BloodCampHelperFeature.class,
      TerminatorClickerFeature.class,
      AutoRequeueFeature.class,
      UpsideDownParkourFeature.class,
      LivingMetalMacroFeature.class,
      PrimalFearHandlerFeature.class,
      MiningStopsFeature.class,
      AutoHealFeature.class,
      ArrowAlignDeviceFeature.class,
      AutoDirectionFeature.class,
      HideDamageTextFeature.class,
      DungeonBreakerFeature.class,
      PathfindingSettingsFeature.class,
      CustomInventoryFeature.class,
      VisitorsMacroFeature.class,
      M7RelicHelperFeature.class,
      MacroBreaksFeature.class,
      DaggerSwapperFeature.class,
      AutoClickerFeature.class,
      ChatMentionFailsafeFeature.class,
      BalMacroFeature.class,
      AutoLeapFeature.class,
      WarpFailsafeFeature.class,
      EnterMineshaftsFeature.class,
      HideParticlesFeature.class,
      CustomWeatherFeature.class,
      LagDetectorFeature.class,
      PlaytimeFarmerFeature.class,
      F7TitlesFeature.class,
      ThystHiderFeature.class,
      InventoryPreviewFeature.class,
      RouteObstacleMinerFeature.class,
      TarantulaSlayerFeature.class,
      SvenSlayerSettingsFeature.class,
      VampireSlayerFeature.class,
      BonzoHelperFeature.class,
      JasperDrillExploitFeature.class,
      SecretWaypointsFeature.class,
      WitherDoorEspFeature.class,
      PacketLoggerFeature.class,
      DuplicatePlayerFailsafeFeature.class,
      M7ArrivalCounterFeature.class,
      FruitDiggingSolverFeature.class,
      EnvironmentChangeFailsafeFeature.class,
      ForagingMacroFeature.class,
      EtherwarpOverlayFeature.class,
      GiftHelperFeature.class,
      StaminaChallengeFeature.class,
      TickTimersFeature.class,
      StructureScannerFeature.class,
      StatusHudFeature.class,
      MudwormEspFeature.class,
      NpcFinderFeature.class,
      zip.nebula.client.feature.dungeonutils.qol.AutoSellFeature.class,
      InventoryDumperFeature.class,
      GuiOpenFailsafeFeature.class,
      DungeonScannerFeature.class,
      AutoExperimentFeature.class,
      BacteArenaOverlayFeature.class,
      DungeonCooldownFeature.class,
      BottleFillerFeature.class,
      ProfileIdProtectFeature.class,
      M7DragonSplitsFeature.class,
      CreeperBeamSolverFeature.class,
      NickDetectorFeature.class,
      AttributeMaxerFeature.class,
      TenacityChallengeFeature.class,
      TerminalHudFeature.class,
      LushlilacFeature.class,
      RescueCaptureFeature.class,
      LeversDeviceFeature.class,
      M7P5TimingFeature.class,
      GlaciteCommissionsMacroFeature.class,
      WaterBoardSolverFeature.class,
      MouseHandFeature.class,
      MineshaftHostBridgeFeature.class,
      FloorDropFeature.class,
      FakeVoidFailsafeFeature.class,
      CustomSkyPresetFeature.class,
      PowderMacroFeature.class,
      FossilExcavatorFeature.class,
      FullBrightFeature.class,
      FailsafeAlertsFeature.class,
      PeltHunterFeature.class,
      AutoForgeFeature.class,
      M7SpawnTimersFeature.class,
      ItemMetadataCopierFeature.class,
      RagnarockFeature.class,
      AutoNucleusFeature.class,
      ExampleMacroFeature.class,
      TeleportMazeSolverFeature.class,
      MiningConsumablesFeature.class,
      ShootTargetsDeviceFeature.class,
      HideEntityFireFeature.class,
      HackingFeature.class,
      FailsafeGeneralFeature.class,
      BlazeSolverFeature.class,
      VelocityFailsafeFeature.class,
      AutoSaltFeature.class,
      EspFeature.class,
      SpiritLeapMenuFeature.class,
      TerminalSolverFeature.class,
      ObstacleRenderingFeature.class,
      MassTeleportFailsafeFeature.class,
      ReplaceDioriteFeature.class,
      DungeonSplitsFeature.class,
      RecordingFeature.class,
      TimiteMacroFeature.class,
      SecretAuraFeature.class,
      HardRestartFeature.class,
      ClickBlockerFeature.class,
      GyroRadiusFeature.class,
      PlayerModelScalingFeature.class,
      RouteEditorFeature.class,
      PlayerAlertFailsafeFeature.class,
      VoidgloomSlayerMacroFeature.class,
      FairySoulMacroFeature.class,
      BloodfiendSlayerFeature.class,
      DisconnectFailsafeFeature.class,
      FarmingMacroFeature.class,
      VampiricMelonMacroFeature.class,
      AutoSprayonatorFeature.class,
      AgaricusCapMacroFeature.class,
      HandChamsFeature.class,
      MudwormShardFeature.class,
      SimonSaysDeviceFeature.class,
      M7VisualCleanupFeature.class,
      MimicDetectorFeature.class,
      EquipmentSetsFeature.class,
      VampireSlayerAutoImpelFeature.class,
      AutoLassoFeature.class,
      TickLoggerFeature.class,
      MusicHudFeature.class,
      PerformanceOptimizationFeature.class,
      PearlSwapFeature.class,
      TimiteFeature.class,
      M7DragonReportsFeature.class,
      AuctionListingFeature.class,
      MotionBlurFeature.class,
      MovementFeature.class,
      InfernoSlayerFeature.class,
      ControlChallengeFeature.class,
      KuudraLegoSoundFeature.class,
      SunGeckoMacroFeature.class,
      AuctionMacroFeature.class,
      CustomChatFeature.class,
      AutoAuctionHouseOpenerFeature.class,
      WardrobeFeature.class,
      GuestVisitFailsafeFeature.class,
      AutoTubaFeature.class,
      BoulderSolverFeature.class,
      LivingMetalSnakeMacroFeature.class,
      StoragePresetsFeature.class,
      InventorySearchFeature.class,
      RotationFailsafeFeature.class,
      DungeonMapHudFeature.class,
      UltimateNotificationsFeature.class,
      MoongladeMarshTracersFeature.class,
      RevenantSlayerSettingsFeature.class,
      SuperboomSwapFeature.class,
      LividSolverFeature.class,
      FishingMacroFeature.class,
      IcePathSolverFeature.class,
      HideStatusEffectsFeature.class,
      JerryHandlerFeature.class,
      CrosshairIndicatorFeature.class,
      CaducousStemMacroFeature.class,
      MovementQolFeature.class,
      ThreeWeirdosSolverFeature.class,
      IceFillSolverFeature.class,
      AutoHarpFeature.class,
      PeltEspFeature.class,
      CustomRainWeatherFeature.class,
      PetsFeature.class,
      AutoRendFeature.class,
      WorldCachingHudFeature.class,
      AutoPestTrapsFeature.class,
      AutoCloseChestFeature.class,
      DwarvenCommissionsMacroFeature.class,
      InvisibugShardFeature.class,
      NoPearlInteractFeature.class,
      JacobSContestFeature.class,
      MineshaftMacroFeature.class,
      RoomEtherwarpFeature.class,
      ItemChangeFailsafeFeature.class,
      BanwaveHandlerFeature.class,
      RoutesFeature.class,
      LavaMazeFeature.class,
      TinyDancerFeature.class,
      PhotonPathwayFeature.class,
      AutoMageGyroFeature.class,
      CrystalAuraFeature.class,
      UpcomingStaffCheckFailsafeFeature.class,
      LastBreathHelperFeature.class,
      HyperionNoTpFeature.class,
      NickProtectFeature.class,
      NoCursorResetFeature.class,
      DianaMacroFeature.class,
      CarnivalMacroFeature.class,
      MineshaftCoordinatorFeature.class,
      TorrhusCanyonTracersFeature.class,
      RiftReturnFeature.class,
      MinionsFeature.class,
      M7DragonVisualsFeature.class,
      TravelWeightsFeature.class,
      CrimsonReputationMacroFeature.class,
      ChatClickDumperFeature.class,
      SafariTracersFeature.class,
      AutoGfsFeature.class,
      PestMacroFeature.class,
      ItemAnimationsFeature.class,
      CraftingRoomFeature.class,
      ChocolateEggsEspFeature.class,
      ItemPricesFeature.class,
      AutoPestRepellentFeature.class,
      LotusAtollTracersFeature.class,
      MineshaftCaptureFeature.class,
      ForceChallengeFeature.class,
      LobbySwapperFeature.class,
      FreeCamFeature.class,
      AutoChatSwapFeature.class,
      SpiritLeapFeature.class,
      ResourcePackSpooferFeature.class,
      AntiDebuffFeature.class,
      MetalDetectorMacroFeature.class,
      LassoPestsFeature.class,
      SchedulerFeature.class,
      PlayerGriefingFailsafeFeature.class,
      MuseumMacroFeature.class,
      ShinyPigMacroFeature.class,
      AutoJaxFeature.class,
      MineshaftPortalHiderFeature.class,
      CruxEspFeature.class,
      SlotClickerFeature.class,
      CustomEspFeature.class,
      SkyBlockMenuFailsafeFeature.class,
      CameraPerspectiveFeature.class,
      FishingHuntingFeature.class,
      GalateaUnlockerFeature.class,
      SunGeckoHelperFeature.class,
      CustomBlockHighlightFeature.class,
      HideonShardFeature.class,
      AlchemyMacroFeature.class,
      SoundSilencerFeature.class,
      HelpersFeature.class,
      SlayerMainFeature.class,
      FairySoulAuraFeature.class,
      MiningMacroFeature.class,
      NoCookieWarningFeature.class,
      ZeroPingEtherwarpFeature.class,
      SwiftnessChallengeFeature.class,
      CorpseEspFeature.class,
      M7ArrowStackGuideFeature.class,
      CruxMacroFeature.class,
      zip.nebula.client.feature.misc.general.AutoSellFeature.class,
      CustomScoreboardFeature.class,
      FailedEtherwarpFailsafeFeature.class,
      BeachBallMacroFeature.class,
      ItemTimersFeature.class,
      CustomGifHudFeature.class,
      DisciplineChallengeFeature.class,
      TurbulatorParkourFeature.class,
      CustomSkyFeature.class,
      TerminalAuraFeature.class,
      QuizSolverFeature.class,
      FarmEditorFeature.class,
      CombatMacroFeature.class,
      AntMacroFeature.class,
      BrushFeature.class,
      WiltedBerberisMacroFeature.class,
      FireFreezeTimerFeature.class,
      RouteRenderingFeature.class,
      TicTacToeSolverFeature.class,
      AutoJoinFeature.class,
      ProfitTrackerFeature.class,
      StashPickerFeature.class,
      ScoreCalculationFeature.class,
      AutoConversationFeature.class,
      HandChamsPresetFeature.class,
      DisableWeatherFeature.class,
      SignalEnhancerSolverFeature.class,
      CustomSnowWeatherFeature.class,
      TeleportFailsafeFeature.class,
      FreeLookFeature.class,
      MasteryChallengeFeature.class,
      BlocksNotBreakingFailsafeFeature.class,
      BacteMacroFeature.class,
      BeaconSolverFeature.class,
      LobbySetupFeature.class,
      LivingCaveSnakesFeature.class
   );

   public static boolean isInstalledType(Class<?> classVal) {
      return classVal != null
         && FeatureBase.class.isAssignableFrom(classVal)
         && classVal.getClassLoader() == FeatureBase.class.getClassLoader()
         && INSTALLED_TYPES.contains(classVal);
   }

   public static boolean isInstalledFeature(Object obj) {
      return obj != null && isInstalledType(obj.getClass());
   }
}
