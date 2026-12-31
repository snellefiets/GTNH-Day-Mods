package com.snellefiets.daycreatures;

import com.gtnewhorizon.gtnhlib.config.Config;
import com.gtnewhorizon.gtnhlib.config.ConfigException;
import com.gtnewhorizon.gtnhlib.config.ConfigurationManager;
import com.snellefiets.daycreatures.life.Species;

/** Category "squirrel" in config/daycreatures.cfg, also under Mod Options. Takes effect at once, without a restart. */
@Config(modid = DayCreatures.MOD_ID, category = "squirrel")
@Config.LangKeyPattern(pattern = "config.%mod.%cat.%field")
public final class DayCreaturesConfig {

    @Config.Comment({
        "How many wild squirrels may live around you at most, usually there are fewer. 0 = no new ones appear.",
        "Squirrels with a name tag do not count. They take no room away from any other animal." })
    @Config.DefaultInt(5)
    @Config.RangeInt(min = 0, max = 32)
    public static int maxAround;

    @Config.Comment({ "How many squirrels stay together at most. If there are more, those who came last move on.",
        "Squirrels with a name tag count, but never have to go." })
    @Config.DefaultInt(2)
    @Config.RangeInt(min = 1, max = 16)
    public static int maxTogether;

    @Config.Comment("Squirrels this close to each other count as together, in blocks.")
    @Config.DefaultInt(8)
    @Config.RangeInt(min = 4, max = 32)
    public static int distance;

    @Config.Comment({
        "For all animals but robins, blue tits and wild geese. Every 20 minutes of play each of them eats, and decides whether it stays or moves.",
        "They have young, starve or die of old age, and the world remembers them while nobody is there.",
        "Off: they do not get older, nobody remembers them once no player is near, and new ones just appear." })
    @Config.DefaultBoolean(true)
    public static boolean lifeCycle;

    @Config.Comment("How likely there is a young one after a visit, in percent.")
    @Config.DefaultInt(35)
    @Config.RangeInt(min = 0, max = 100)
    public static int chanceOfYoung;

    @Config.Comment({
        "Squirrels bury nuts and do not find all of them again. Now and then one of those becomes a tree.",
        "Only in the wild, never close to a home or to anything somebody has built.",
        "Off: nothing grows. The same happens if the game rule mobGriefing is off." })
    @Config.DefaultBoolean(true)
    public static boolean nutsGrow;

    private DayCreaturesConfig() {}

    /** How many of this species may live around a player. */
    public static int mostAround(Species species) {
        switch (species) {
            case HARE:
                return HareConfig.maxAround;
            case MOUSE:
                return MouseConfig.maxAround;
            case HEDGEHOG:
                return HedgehogConfig.maxAround;
            case DEER:
                return DeerConfig.maxAround;
            case OTTER:
                return OtterConfig.maxAround;
            case FOX:
                return FoxConfig.maxAround;
            case OWL:
                return OwlConfig.maxAround;
            case CROW:
                return CrowConfig.maxNearby;
            default:
                return maxAround;
        }
    }

    static void register() throws ConfigException {
        ConfigurationManager.registerConfig(DayCreaturesConfig.class);
        ConfigurationManager.registerConfig(HareConfig.class);
        ConfigurationManager.registerConfig(MouseConfig.class);
        ConfigurationManager.registerConfig(HedgehogConfig.class);
        ConfigurationManager.registerConfig(DeerConfig.class);
        ConfigurationManager.registerConfig(OtterConfig.class);
        ConfigurationManager.registerConfig(FoxConfig.class);
        ConfigurationManager.registerConfig(OwlConfig.class);
        ConfigurationManager.registerConfig(HomesConfig.class);
        ConfigurationManager.registerConfig(RobinConfig.class);
        ConfigurationManager.registerConfig(BlueTitConfig.class);
        ConfigurationManager.registerConfig(CrowConfig.class);
        ConfigurationManager.registerConfig(WildGooseConfig.class);
        ConfigurationManager.registerConfig(BirdsConfig.class);
    }
}
