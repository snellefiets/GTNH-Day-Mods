package com.snellefiets.daylib.api.control;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.world.World;

import org.junit.jupiter.api.Test;

import com.snellefiets.daylib.api.service.ArgSpec;
import com.snellefiets.daylib.api.service.Args;

class WorldQuestionTest {

    private final WorldQuestion countTo = new WorldQuestion(
        "count_to",
        "Counts, one step in each tick.",
        new ArgSpec().whole("end", 1, 5),
        (world, thing, args) -> counter(args.whole("end")));

    private static WorldQuestion.Answer counter(int end) {
        int[] at = { 0 };
        return () -> ++at[0] < end ? null : at[0];
    }

    @Test
    void anAnswerMayTakeSeveralTicks() {
        Args args = countTo.args.check(Collections.singletonMap("end", 3.0));
        WorldQuestion.Answer answer = countTo.start.start(null, null, args);
        assertNull(answer.work());
        assertNull(answer.work());
        assertEquals(3, answer.work());
    }

    @Test
    void aWrongValueGivesAReason() {
        Map<String, Double> tooFar = Collections.singletonMap("end", 6.0);
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class, () -> countTo.args.check(tooFar));
        assertEquals("end is out of range, from 1 to 5", error.getMessage());
    }

    @Test
    void noAnswerComesWithItsReason() {
        Object result = WorldQuestion.Answer.none("It is gone.")
            .work();
        assertEquals("It is gone.", ((WorldQuestion.NoAnswer) result).reason);
    }

    @Test
    void aQuestionKnowsWhomItIsFor() {
        assertFalse(countTo.isFor("deer"));
        WorldQuestion forDeer = countTo.forThings(Collections.singletonList("deer"));
        assertTrue(forDeer.isFor("deer"));
        assertEquals("count_to", forDeer.name);
    }

    @Test
    void aPartWithoutQuestionsOffersNone() {
        IWorldPart part = new IWorldPart() {

            @Override
            public String about() {
                return "";
            }

            @Override
            public void show(World world, Consumer<Sight> into) {}

            @Override
            public Map<String, String> events() {
                return Collections.emptyMap();
            }

            @Override
            public List<WorldCommand> commands() {
                return Collections.emptyList();
            }

            @Override
            public List<WorldSetting> settings() {
                return Collections.emptyList();
            }

            @Override
            public void release() {}
        };
        assertTrue(
            part.questions()
                .isEmpty());
    }
}
