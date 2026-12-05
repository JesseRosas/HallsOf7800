
package edu.towson.cosc442.halls7800.persist;

import edu.towson.cosc442.halls7800.engine.Difficulty;
import net.jqwik.api.Arbitraries;
import net.jqwik.api.Arbitrary;
import net.jqwik.api.ForAll;
import net.jqwik.api.Provide;
import net.jqwik.api.Property;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RunRecordPropertyTest {

    @Property
    void savedRecordCanBeParsedBack(
            @ForAll long seed,
            @ForAll("difficulties") Difficulty difficulty,
            @ForAll("playerNames") String playerName,
            @ForAll("actions") List<String> actions) {

        RunRecord original =
                new RunRecord(seed, difficulty, playerName, actions);

        RunRecord parsed = RunRecord.parse(original.toText());

        assertEquals(original, parsed);
    }

    @Provide
    Arbitrary<Difficulty> difficulties() {
        return Arbitraries.of(Difficulty.values());
    }

    @Provide
    Arbitrary<String> playerNames() {
        return Arbitraries.strings()
                .alpha()
                .ofMinLength(1)
                .ofMaxLength(20);
    }

    @Provide
    Arbitrary<List<String>> actions() {
        return Arbitraries.of("M:NORTH", "M:SOUTH", "M:EAST", "U:2")
                .list()
                .ofMaxSize(20);
    }
}
