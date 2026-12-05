#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
out=$(mktemp -d)
trap 'rm -rf "$out"' EXIT
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/research/{Technology,ResearchProfile}.java tests/ResearchTest.java
java -cp "$out" ResearchTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/machine/ProcessingCycle.java tests/ProcessingTest.java
java -cp "$out" ProcessingTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/energy/EnergyBuffer.java tests/EnergyTest.java
java -cp "$out" EnergyTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/energy/BoundedNetwork.java tests/NetworkTest.java
java -cp "$out" NetworkTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/incubation/IncubationMath.java tests/IncubationTest.java
java -cp "$out" IncubationTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/incubation/{IncubationMath,IncubatorTier}.java tests/IncubatorTierTest.java
java -cp "$out" IncubatorTierTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/incubation/EmbryoReport.java tests/EmbryoTest.java
java -cp "$out" EmbryoTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/ecology/SwarmRules.java tests/SwarmTest.java
java -cp "$out" SwarmTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/ecology/{RadarMath,RadarTier}.java tests/RadarTest.java
java -cp "$out" RadarTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/embryo/AnalysisRules.java tests/AnalysisTest.java
java -cp "$out" AnalysisTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/embryo/EggPrivacyRules.java tests/EggPrivacyTest.java
java -cp "$out" EggPrivacyTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/ecology/RadarTier.java tests/RadarTierTest.java
java -cp "$out" RadarTierTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/ecology/SwarmRules.java tests/MultiSwarmTest.java
java -cp "$out" MultiSwarmTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/ecology/radio/RadioRules.java tests/RadioTest.java
java -cp "$out" RadioTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/ecology/{SwarmRules,RadarMath,RadarTier}.java tests/WeatherSwarmTest.java
java -cp "$out" WeatherSwarmTest
javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/research/{Observation,JournalRules,ResearchProfile,Technology}.java tests/JournalTest.java
java -cp "$out" JournalTest
javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/research/{ResearchBranch,JournalRules,ResearchProfile,Technology}.java tests/ResearchTreeTest.java
java -cp "$out" ResearchTreeTest
javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/research/{Mission,MissionProgress,ResearchProfile,Technology}.java tests/MissionTest.java
java -cp "$out" MissionTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/research/HabitatLog.java tests/HabitatTest.java
java -cp "$out" HabitatTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/research/VariantLog.java tests/VariantTest.java
java -cp "$out" VariantTest
javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/research/{SpeciesStudy,StudyGoal,VariantLog,ResearchProfile,Technology}.java tests/SpeciesStudyTest.java
java -cp "$out" SpeciesStudyTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/paleontology/FossilRules.java tests/FossilTest.java
java -cp "$out" FossilTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/paleontology/FossilMilestone.java tests/FossilMilestoneTest.java
java -cp "$out" FossilMilestoneTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/paleontology/CleaningRules.java tests/CleaningTest.java
java -cp "$out" CleaningTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/biochemistry/PurificationRules.java tests/PurificationTest.java
java -cp "$out" PurificationTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/genetics/ExtractionRules.java tests/ExtractionTest.java
java -cp "$out" ExtractionTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/genetics/OptimizationRules.java tests/OptimizationTest.java
java -cp "$out" OptimizationTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/genetics/{OptimizationRules,EditConfirmation,EditRecord}.java tests/GeneticAuditTest.java
java -cp "$out" GeneticAuditTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/chromatology/{ChromaticLog,ChromaticScan}.java tests/ChromaticTest.java
java -cp "$out" ChromaticTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/chromatology/{ChromaticLog,ChromaticMilestone}.java tests/ChromaticMilestoneTest.java
java -cp "$out" ChromaticMilestoneTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/chromatology/{ChromaticMilestone,CrystallizationRules}.java tests/CrystallizationTest.java
java -cp "$out" CrystallizationTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/energy/{BatteryTier,TransferBudget}.java tests/EngineeringTest.java
java -cp "$out" EngineeringTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/energy/MonitorMath.java tests/MonitorTest.java
java -cp "$out" MonitorTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/energy/MonitorHistory.java tests/MonitorHistoryTest.java
java -cp "$out" MonitorHistoryTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/automation/AutomationRules.java tests/AutomationTest.java
java -cp "$out" AutomationTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/automation/AutomationConfig.java tests/AutomationConfigTest.java
java -cp "$out" AutomationConfigTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/automation/RecipeFilter.java tests/RecipeFilterTest.java
java -cp "$out" RecipeFilterTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/energy/ControlTokens.java tests/ControlTokensTest.java
java -cp "$out" ControlTokensTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/energy/{ProductionGroups,BulkPlan}.java tests/ProductionGroupsTest.java
java -cp "$out" ProductionGroupsTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/energy/LabNames.java tests/LabNamesTest.java
java -cp "$out" LabNamesTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/energy/{ProductionGroups,ProductionProfiles}.java tests/ProductionProfilesTest.java
java -cp "$out" ProductionProfilesTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/security/MemberActions.java tests/MemberActionsTest.java
java -cp "$out" MemberActionsTest
javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/security/MachineAudit.java tests/MachineAuditTest.java
java -cp "$out" MachineAuditTest
javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/research/{ResearchBranch,LabApplication}.java tests/LabApplicationTest.java
java -cp "$out" LabApplicationTest
javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/research/NotificationSummary.java tests/NotificationSummaryTest.java
java -cp "$out" NotificationSummaryTest
javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/research/OsPreferences.java tests/OsPreferencesTest.java
java -cp "$out" OsPreferencesTest
javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/research/WikiEntry.java tests/WikiEntryTest.java
java -cp "$out" WikiEntryTest
javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/research/CraftingPlan.java tests/CraftingPlanTest.java
java -cp "$out" CraftingPlanTest
javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/research/{ResourceEntry,HarvestEstimate}.java tests/HarvestEstimateTest.java
java -cp "$out" HarvestEstimateTest
javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/research/CraftingTree.java tests/CraftingTreeTest.java
java -cp "$out" CraftingTreeTest
javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/client/UiStyle.java tests/UiStyleTest.java
java -cp "$out" UiStyleTest
python3 tests/test_scientific_assets.py

python3 tests/test_scientific_sounds.py

javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/{machine/ProcessingCycle,machine/CycleRecovery,energy/EnergyBuffer,paleontology/CleaningRules,paleontology/FossilRules,biochemistry/PurificationRules,genetics/ExtractionRules,chromatology/CrystallizationRules}.java tests/ProductionRecoveryTest.java
java -cp "$out" ProductionRecoveryTest

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/research/{Technology,ResearchProfile,DiscoveryRules,JournalRules,Mission,MissionProgress}.java tests/SurvivalProgressionTest.java
java -cp "$out" SurvivalProgressionTest
python3 tests/test_starter_recipes.py

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/{security/SessionRules,genetics/EditConfirmation,genetics/OptimizationRules,chromatology/ChromaticScan,chromatology/ChromaticLog}.java tests/MultiplayerSessionTest.java
java -cp "$out" MultiplayerSessionTest

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/{energy/TraversalMemo,energy/BoundedNetwork,research/SpeciesStudy,research/StudyGoal,research/VariantLog,research/HabitatLog,research/ResearchProfile,research/Technology}.java tests/PerformanceRulesTest.java
java -cp "$out" PerformanceRulesTest

javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/machine/SynthesizerLayout.java tests/SynthesizerLayoutTest.java
java -cp "$out" SynthesizerLayoutTest

python3 tests/test_lab_models.py

python3 tests/test_ui_rc5.py

python3 tests/test_analysis_ui.py

python3 tests/test_tall_machines.py

javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/machine/PairFootprint.java tests/PairFootprintTest.java
java -cp "$out" PairFootprintTest
python3 tests/test_wide_analyzer.py

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/machine/SquareFootprint.java tests/SquareFootprintTest.java
java -cp "$out" SquareFootprintTest
python3 tests/test_square_machines.py

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/machine/CubeFootprint.java tests/CubeFootprintTest.java
java -cp "$out" CubeFootprintTest
python3 tests/test_cube_machines.py

javac -encoding UTF-8 -d "$out" src/main/java/io/github/selii0z/pokelab/client/MachineIndicator.java tests/MachineIndicatorTest.java
java -cp "$out" MachineIndicatorTest
python3 tests/test_port_markers.py

python3 tests/test_oriented_resources.py
python3 tests/test_custom_items.py

python3 tests/test_ui_symbols.py

python3 tests/test_glass_layers.py

python3 tests/test_lab_visuals.py

python3 tests/test_instrument_font.py

python3 tests/test_precision_finishes.py

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/energy/ChargeDisplay.java tests/ChargeDisplayTest.java
java -cp "$out" ChargeDisplayTest
python3 tests/test_energy_visuals.py

python3 tests/test_facade_panels.py

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/chromatology/ExceptionalCrystallizationRules.java tests/ExceptionalCrystallizationTest.java
java -cp "$out" ExceptionalCrystallizationTest

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/chromatology/ExceptionalCycle.java tests/ExceptionalCycleTest.java
java -cp "$out" ExceptionalCycleTest

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/chromatology/ExceptionalCheckpoint.java tests/ExceptionalCheckpointTest.java
java -cp "$out" ExceptionalCheckpointTest

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/chromatology/ExceptionalChamberFootprint.java tests/ExceptionalChamberFootprintTest.java
java -cp "$out" ExceptionalChamberFootprintTest

python3 tests/test_exceptional_chamber_models.py

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/chromatology/ExceptionalChamberVisual.java src/main/java/io/github/selii0z/pokelab/chromatology/ExceptionalChamberMotion.java tests/ExceptionalChamberMotionTest.java
java -cp "$out" ExceptionalChamberMotionTest

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/chromatology/ExceptionalChamberEffects.java tests/ExceptionalChamberEffectsTest.java
java -cp "$out" ExceptionalChamberEffectsTest
python3 tests/test_exceptional_console.py

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/chromatology/ExceptionalRecipeGuide.java tests/ExceptionalRecipeGuideTest.java
java -cp "$out" ExceptionalRecipeGuideTest

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/chromatology/{ExceptionalConfirmation,ExceptionalProductionPolicy}.java tests/ExceptionalConfirmationTest.java
java -cp "$out" ExceptionalConfirmationTest

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/chromatology/ExceptionalTransfer.java tests/ExceptionalTransferTest.java
java -cp "$out" ExceptionalTransferTest

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/chromatology/ExceptionalIngredientPolicy.java tests/ExceptionalIngredientPolicyTest.java
java -cp "$out" ExceptionalIngredientPolicyTest

javac -encoding UTF-8 -cp "$out" -d "$out" tests/ExceptionalVisualTest.java
java -cp "$out" ExceptionalVisualTest

javac -encoding UTF-8 -cp "$out" -d "$out" tests/ExceptionalChainTest.java
java -cp "$out" ExceptionalChainTest

python3 tests/test_all_face_energy.py

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/energy/GeneratorRules.java tests/GeneratorRulesTest.java
java -cp "$out" GeneratorRulesTest

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/ecology/RadarGuidance.java tests/RadarGuidanceTest.java
java -cp "$out" RadarGuidanceTest

javac -encoding UTF-8 -cp "$out" -d "$out" src/main/java/io/github/selii0z/pokelab/ecology/SwarmRewards.java tests/SwarmRewardsTest.java
java -cp "$out" SwarmRewardsTest

python3 tests/test_tablet_desktop.py

python3 tests/test_radar_redesign.py

python3 tests/test_atm_eggs.py

python3 tests/test_incubator_live.py

python3 tests/test_egg_tracking.py

python3 tests/test_ui_rework.py

python3 tests/test_embryonic_ui.py

python3 tests/test_energy_ui_rework.py

python3 tests/test_production_ui_rework.py

python3 tests/test_final_ui_rework.py

python3 tests/test_modern_typography_jei.py
