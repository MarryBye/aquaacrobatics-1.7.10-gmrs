package com.marrybye.aquaacrobatics.config;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import com.marrybye.aquaacrobatics.AquaAcrobatics;
import com.marrybye.aquaacrobatics.biome.BiomeWaterFogColors;
import com.marrybye.aquaacrobatics.client.handler.FogHandler;

import cpw.mods.fml.client.event.ConfigChangedEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

@Config(modid = AquaAcrobatics.MODID)
@EventBusSubscriber
public class ConfigHandler {

    @Config.Name("Push Player Out Of Blocks")
    @Config.Comment({
        "STANDARD - The player will occasionally be pushed out of certain spaces. Collisions are evaluated for full cubes only, non-full cubes are ignored. This is the default behavior up to Minecraft 1.12.",
        "APPROXIMATE - The player can move into more spaces, but will still be pushed out of some. Collisions are evaluated for full cubes only, non-full cubes are ignored.",
        "EXACT - The player can move into all spaces as expected. Collisions are evaluated for all types of cubes. This is the default behavior in Minecraft 1.13 and onwards." })
    public static PlayerBlockCollisions playerBlockCollisions = PlayerBlockCollisions.APPROXIMATE;

    @SuppressWarnings("unused")
    @Config.Name("blocks")
    @Config.Comment("Block-related config options (must match server).")
    public static BlocksConfig blocksConfig;

    @SuppressWarnings("unused")
    @Config.Name("movement")
    @Config.Comment("Movement related config options.")
    public static MovementConfig movementConfig;

    @SuppressWarnings("unused")
    @Config.Name("miscellaneous")
    @Config.Comment("Config options for various features of the mod.")
    public static MiscellaneousConfig miscellaneousConfig;

    @SuppressWarnings("unused")
    @Config.Name("integration")
    @Config.Comment("Control compatibility settings for individual mods.")
    public static IntegrationConfig integrationConfig;

    @SuppressWarnings("unused")
    @Config.Name("ocean")
    @Config.Comment("Modern ocean content, biomes, world generation and mobs.")
    public static OceanConfig oceanConfig = new OceanConfig();

    @SuppressWarnings("unused")
    @Config.Name("fluidlog")
    @Config.Comment("Water logging for supported blocks.")
    public static FluidlogConfig fluidlogConfig = new FluidlogConfig();

    public static class OceanConfig {

        @Config.Name("Generate Modern Oceans")
        @Config.Comment("Replace vanilla oceans with warm, lukewarm, cold and frozen oceans, including their deep variants.")
        public boolean generateOceans = true;

        @Config.Name("Generate Coral Reefs")
        @Config.Comment("Generate coral blocks, plants and fans on warm and lukewarm ocean floors.")
        public boolean generateCoral = true;

        @Config.Name("Generate Kelp")
        @Config.Comment("Generate kelp forests in cold, frozen and deep oceans.")
        public boolean generateKelp = true;

        @Config.Name("Generate Seagrass")
        @Config.Comment("Generate seagrass on ocean floors.")
        public boolean generateSeagrass = true;

        @Config.Name("Generate Ocean Monuments")
        @Config.Comment("Generate prismarine ocean monuments with guardians in deep oceans.")
        public boolean generateMonuments = true;

        @Config.Name("Generate Buried Treasure")
        @Config.Comment("Generate buried treasure chests with heart of the sea and nautilus shells.")
        public boolean generateBuriedTreasure = true;

        @Config.Name("Generate Ocean Ruins")
        @Config.Comment("Generate small prismarine and gravel ocean ruins with loot chests.")
        public boolean generateOceanRuins = true;

        @Config.Name("Spawn Fish")
        @Config.Comment("Spawn cod, salmon, tropical fish and pufferfish in ocean biomes.")
        public boolean spawnFish = true;

        @Config.Name("Spawn Drowned")
        @Config.Comment("Spawn drowned in ocean biomes.")
        public boolean spawnDrowned = true;

        @Config.Name("Spawn Guardians")
        @Config.Comment("Spawn guardians near ocean monuments.")
        public boolean spawnGuardians = true;

        @Config.Name("Enable Trident")
        @Config.Comment("Enable tridents dropped by drowned and thrown by players.")
        public boolean enableTrident = true;

        @Config.Name("Enable Conduit")
        @Config.Comment("Enable the conduit block and its prismarine frame effect.")
        public boolean enableConduit = true;
    }

    public static class FluidlogConfig {

        @Config.Name("Enable Fluid Logging")
        @Config.Comment("Allow supported blocks to hold water without leaving an air pocket.")
        public boolean enabled = true;

        @Config.Name("Render Water In Fluid Logged Blocks")
        @Config.Comment("Render a water surface inside waterlogged blocks.")
        public boolean renderWater = true;

        @Config.Name("Hydrate Farmland")
        @Config.Comment("Let waterlogged blocks hydrate farmland and sugar cane like a water source.")
        public boolean farmlandHydration = true;

        @Config.Name("Supported Blocks")
        @Config.Comment("Registry names of blocks that can be waterlogged in addition to the built-in list.")
        public String[] extraBlocks = new String[0];
    }

    public static class MovementConfig {

        @Config.Name("Easy Elytra Takeoff" + " (Not working)")
        @Config.Comment("Taking off with an elytra from the ground is now far easier like in Minecraft 1.15 and onwards.")
        public static boolean easyElytraTakeoff = true;

        @Config.Name("No Double Tab Sprinting")
        @Config.Comment("Prevent sprinting from being triggered by double tapping the walk forward key.")
        public static boolean noDoubleTapSprinting = false;

        @Config.Name("Sideways Sprinting")
        @Config.Comment("Enables sprinting to the left and right.")
        public static boolean sidewaysSprinting = false;

        @Config.Name("Sideways Swimming")
        @Config.Comment("Enables swimming to the left and right.")
        public static boolean sidewaysSwimming = false;

        @Config.Name("Enable Crawling")
        @Config.Comment("Enables crawling to prevent suffocation. Note that if you disable this there will probably be behavioral differences from 1.13.")
        public static boolean enableCrawling = true;

        @Config.Name("Enable Toggle Crawling")
        @Config.Comment("Enables a keybind to toggle crawling.")
        public static boolean enableToggleCrawling = true;

        @Config.Name("New Projectile Behavior")
        @Config.Comment("Modify projectile behavior to be closer to that of newer versions (fixes MC-73884 and allows bubble columns to work with ender pearls).")
        public static boolean newProjectileBehavior = false;

        @Config.Name("New Climbing Behavior")
        @Config.Comment("Allow climbing vines and climbing by pressing jump.")
        public static boolean newClimbingBehavior = false;

        // why is all of this shit errored what the fuck is a spotless java, why WHY
        @Config.Name("Effects While Crawling")
        @Config.Comment("Apply slowness and mining fatigue while crawling.")
        public static boolean effectsWhileCrawling = true;

    }

    public static class BlocksConfig {

        @Config.Name("Brighter Water")
        @Config.Comment("Make water only reduce light level by 1 per Y-level, instead of 3.")
        public static boolean brighterWater = true;

        @Config.Name("New Water")
        @Config.Comment("Use the new water rendering in 1.13+.")
        public static boolean newWaterColors = true;

        @Config.Name("New Water Fog")
        @Config.Comment("Use the new fog rendering in 1.13+.")
        public static boolean newWaterFog = true;
    }

    public static class MiscellaneousConfig {

        @Config.Name("Replenish Air Slowly")
        @Config.Comment("Replenish air slowly when out of water instead of immediately.")
        public static boolean slowAirReplenish = false;

        @Config.Name("Sneaking Dismounts Parrots")
        @Config.Comment("Parrots no longer leave the players shoulders as easily, instead the player needs to press the sneak key.")
        public static boolean sneakingForParrots = false;

        @Config.Name("Eating Animation")
        @Config.Comment("Animate eating in third-person view.")
        public static boolean eatingAnimation = true;

        @Config.Name("Bubble Columns")
        @Config.Comment("Enable bubble columns from magma blocks and soul sand.")
        public static boolean bubbleColumns = true;

        @Config.Name("Custom Biome Water Colors")
        @Config.Comment("Allows overriding the water and fog colors for a biome. Specify each entry like this (without quotes) - 'modname:biome,color,fogcolor'")
        public static String[] customBiomeWaterColors = new String[] {};

        @Config.Name("WorldProvider Fog Blacklist")
        @Config.Comment("List of WorldProviders in which fog should be disabled.")
        public static String[] providerFogBlacklist = new String[] {
            "thebetweenlands.common.world.WorldProviderBetweenlands" };

        @Config.Name("Floating Items")
        @Config.Comment("Whether or not items should float in water like in 1.13+.")
        public static boolean floatingItems = true;

        @Config.Name("Boat ID")
        @Config.Comment("Change the Boat datawatchers ID.")
        public static int BoatId = 29;

        @Config.Name("Pose ID")
        @Config.Comment("Change the pose datawatchers ID.")
        public static int poseId = 30;

        @Config.Name("Crawling ID")
        @Config.Comment("Change the Crawling datawatchers ID.")
        public static int CrawlingId = 31;

    }

    public static class IntegrationConfig {

        // private static final String COMPAT_DESCRIPTION = "Only applies when the mod is installed. Disable when there
        // are issues with the mod.";

        @Config.Name("Applied Energistics 2 Integration")
        // @Config.Comment(COMPAT_DESCRIPTION)
        @Config.RequiresMcRestart
        public static boolean ae2Integration = true;

        @Config.Name("Morph Integration")
        // @Config.Comment(COMPAT_DESCRIPTION)
        public static boolean morphIntegration = true;

        @Config.Name("Hats Integration")
        // @Config.Comment(COMPAT_DESCRIPTION)
        @Config.RequiresMcRestart
        public static boolean hatsIntegration = true;

        @Config.Name("EFR Integration")
        // @Config.Comment(COMPAT_DESCRIPTION)
        @Config.RequiresMcRestart
        public static boolean efrIntegration = true;
    }

    @SuppressWarnings("unused")
    @SubscribeEvent
    public static void onConfigChanged(final ConfigChangedEvent.OnConfigChangedEvent evt) {

        // if (evt.modID.equals(AquaAcrobatics.MODID)) {
        //
        // ConfigManager.sync(AquaAcrobatics.MODID, Config.Type.INSTANCE);
        // }
        BiomeWaterFogColors.recomputeColors();
        FogHandler.recomputeBlacklist();
        com.marrybye.aquaacrobatics.common.fluid.FluidlogManager.resetExtras();
    }

    @SuppressWarnings("unused")
    public enum PlayerBlockCollisions {

        STANDARD,
        APPROXIMATE,
        EXACT
    }

}
