
package edu.towson.cosc442.halls7800.persist;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.world.Direction;
import java.util.List;
import org.junit.jupiter.api.Test;

class ReplayRunnerTest {

    @Test
    void savedRecordReplaysToTheSameState() {
        GameSession original = GameFactory.newGame(2024L, "Ada", Difficulty.GRADUATE);

        for (int i = 0; i < 5; i++) {
            original.submit(new MoveCommand(Direction.EAST));
            original.submit(new SearchCommand());
            original.submit(new WaitCommand());
        }

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        GameSession restored = ReplayRunner.replay(saved);

        assertEquals(original.turn(), restored.turn());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.player().hp(), restored.player().hp());
        assertEquals(original.player().maxHp(), restored.player().maxHp());
        assertEquals(monsterStates(original), monsterStates(restored));
        assertEquals(original.render(), restored.render());
    }

    @Test
    void stunnedTurnIsIncludedInSavedRecording() {
        GameSession original = GameFactory.newGame(61L, "Ada", Difficulty.GRADUATE);

        original.player().applyEffect(EffectType.STUNNED, 2, 0);
        original.submit(new WaitCommand());

        assertEquals(1, original.recording().size());
        assertEquals(new WaitCommand().encode(), original.recording().get(0));

        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());
        assertEquals(original.recording(), saved.actions());
    }

    private List<String> monsterStates(GameSession session) {
        return session.monsters().stream()
                .map(monster -> monster.type().name()
                        + "|" + monster.position()
                        + "|" + monster.hp()
                        + "|" + monster.maxHp()
                        + "|" + monster.isAlive())
                .sorted()
                .toList();
    }
}
