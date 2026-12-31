package com.snellefiets.daycreatures.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;

import com.snellefiets.daycreatures.DayCreaturesItems;
import com.snellefiets.daycreatures.bird.BirdKind;
import com.snellefiets.daycreatures.ground.MannersSettings;
import com.snellefiets.daycreatures.life.HabitsSettings;
import com.snellefiets.daycreatures.life.Species;
import com.snellefiets.daycreatures.mind.Goal;
import com.snellefiets.daycreatures.order.Doing;
import com.snellefiets.daycreatures.order.Order;
import com.snellefiets.daylib.api.control.WorldCommand;
import com.snellefiets.daylib.api.control.WorldSetting;

/** What others get to know about the animals fits together. */
class CreaturesPartTest {

    @Test
    void everyAnimalHasAKind() {
        for (Species species : Species.values()) assertTrue(Kinds.ALL.contains(species.name), species.name);
        for (BirdKind bird : BirdKind.values()) {
            assertTrue(
                Kinds.ALL.contains(
                    bird.name()
                        .toLowerCase()),
                bird.name());
        }
    }

    /** The name of an egg ends with that of its animal. */
    @Test
    void everyAnimalHasAnEgg() {
        Set<String> eggs = new HashSet<>();
        for (Field item : DayCreaturesItems.class.getDeclaredFields()) eggs.add(item.getName());
        for (String kind : Kinds.ALL) {
            String name = kind.equals("blue_tit") ? "blueTit" : kind;
            assertTrue(eggs.contains(name + "Egg"), kind);
        }
    }

    @Test
    void whoWalksIsAnAnimalOfTheGround() {
        assertEquals(
            new HashSet<>(Arrays.asList("deer", "hare", "mouse", "hedgehog", "otter", "fox")),
            new HashSet<>(Kinds.GROUND));
        assertEquals(Species.values().length, Kinds.FED.size());
    }

    @Test
    void everyOrderIsACommand() {
        Set<String> names = new HashSet<>();
        for (WorldCommand command : Orders.all()) assertTrue(names.add(command.name), command.name);
        for (Order.Kind kind : Order.Kind.values()) assertTrue(names.contains(kind.command()), kind.command());
    }

    @Test
    void everyGoalHasAWordThatIsExplained() {
        for (Goal goal : Goal.values()) {
            assertTrue(Doing.WORDS.contains(Doing.of(goal)), goal.name());
        }
    }

    @Test
    void everyWordForWhatAnAnimalDoesIsExplained() throws IllegalAccessException {
        assertTrue(Doing.WORDS.contains(Doing.of(null)));
        for (Order.Kind kind : Order.Kind.values()) assertTrue(Doing.WORDS.contains(kind.doing), kind.name());
        for (Field word : Doing.class.getFields()) {
            assertTrue(Doing.WORDS.contains((String) word.get(null)), word.getName());
        }
    }

    @Test
    void settingsAreWithinTheirRange() {
        check(MannersSettings.all());
        check(HabitsSettings.all());
    }

    private static void check(List<WorldSetting> settings) {
        Set<String> names = new HashSet<>();
        for (WorldSetting setting : settings) {
            assertTrue(names.add(setting.name), setting.name);
            double value = setting.value();
            assertTrue(value >= setting.min && value <= setting.max, setting.name + " " + value);
        }
    }

    @Test
    void aSettingChangesTheAnimalsAndCanBePutBack() {
        WorldSetting flees = MannersSettings.all()
            .stream()
            .filter(one -> one.name.equals("deer.flees_at"))
            .findFirst()
            .get();
        double before = flees.value();
        flees.set(before + 1);
        assertEquals(before + 1, flees.value());
        flees.set(before);
        assertEquals(before, flees.value());
    }
}
