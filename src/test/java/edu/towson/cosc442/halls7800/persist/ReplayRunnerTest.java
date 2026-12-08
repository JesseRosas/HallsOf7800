package edu.towson.cosc442.halls7800.persist;

import static edu.towson.cosc442.halls7800.world.Direction.EAST;
import static edu.towson.cosc442.halls7800.world.Direction.NORTH;
import static edu.towson.cosc442.halls7800.world.Direction.NORTH_EAST;
import static edu.towson.cosc442.halls7800.world.Direction.NORTH_WEST;
import static edu.towson.cosc442.halls7800.world.Direction.SOUTH;
import static edu.towson.cosc442.halls7800.world.Direction.SOUTH_EAST;
import static edu.towson.cosc442.halls7800.world.Direction.SOUTH_WEST;
import static edu.towson.cosc442.halls7800.world.Direction.WEST;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.engine.Difficulty;
import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.engine.MoveCommand;
import edu.towson.cosc442.halls7800.engine.SearchCommand;
import edu.towson.cosc442.halls7800.engine.StairsCommand;
import edu.towson.cosc442.halls7800.engine.ThrowCommand;
import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.progression.Perk;
import edu.towson.cosc442.halls7800.world.Direction;
import edu.towson.cosc442.halls7800.world.LineOfSight;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReplayRunnerTest {

    @Test
    void savedRunRestoresStateAfterPotionThrow(@TempDir Path saveDirectory) {
        GameSession original = GameFactory.newGame(61L, "Ada", Difficulty.GRADUATE);
        move(original, NORTH_EAST, 3);
        move(original, SOUTH_EAST, 1);
        move(original, NORTH_EAST, 5);
        move(original, EAST, 4);
        assertTrue(original.submit(StairsCommand.descend()).performed());

        List<Direction> route = List.of(NORTH, NORTH, WEST, WEST, WEST, WEST, WEST, WEST,
                WEST, WEST, WEST, WEST, SOUTH, SOUTH, SOUTH, SOUTH, SOUTH_EAST,
                SOUTH_WEST, SOUTH_WEST, WEST, WEST, WEST, WEST, WEST, WEST, WEST, WEST,
                NORTH_WEST, WEST, SOUTH_WEST, SOUTH_WEST);
        for (Direction direction : route) {
            boolean targetAvailable = original.monsters().stream().anyMatch(monster ->
                    original.player().position().distanceTo(monster.position()) <= ThrownWeapon.RANGE
                    && original.currentFloor().isVisible(monster.position())
                    && LineOfSight.isClear(original.floor(), original.player().position(), monster.position()));
            if (targetAvailable) {
                break;
            }
            assertTrue(original.submit(new MoveCommand(direction)).performed());
        }

        Potion potion = original.player().inventory().ofType(Potion.class).stream()
                .filter(item -> item.kind() == Potion.Kind.HEALING).findFirst().orElseThrow();
        int slot = original.player().inventory().indexOf(potion);
        int quantityBeforeThrow = potion.quantity();
        assertTrue(original.submit(new ThrowCommand(slot)).performed());
        assertTrue(original.messages().all().stream().anyMatch(entry -> entry.text().contains("wasted")));

        SaveStore store = new SaveStore(saveDirectory);
        store.saveRun(RunRecord.of(original));
        RunRecord saved = store.loadRun().orElseThrow();
        assertEquals(new ThrowCommand(slot).encode(), saved.actions().get(saved.actions().size() - 1));
        GameSession restored = ReplayRunner.replay(saved);

        assertEquals(original.turn(), restored.turn());
        assertEquals(original.depth(), restored.depth());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.player().hp(), restored.player().hp());
        assertEquals(monsterStates(original), monsterStates(restored));
        assertEquals(quantityBeforeThrow - 1, restored.player().inventory().ofType(Potion.class).stream()
                .filter(item -> item.kind() == Potion.Kind.HEALING).mapToInt(Potion::quantity).sum());
        assertEquals(original.render(), restored.render());
    }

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

    @Test
    void savedRunRestoresFloorTwoStateAfterSnare(@TempDir Path saveDirectory) {
        GameSession original = GameFactory.newGame(61L, "Ada", Difficulty.GRADUATE);

        // Recorded route from the Atrium to the floor 2 snare for seed 61.
        move(original, NORTH_EAST, 3);
        move(original, SOUTH_EAST, 1);
        move(original, NORTH_EAST, 5);
        move(original, EAST, 4);
        assertTrue(original.submit(StairsCommand.descend()).performed());

        move(original, NORTH, 2);
        move(original, WEST, 10);
        move(original, SOUTH, 4);
        move(original, SOUTH_EAST, 1);
        move(original, SOUTH_WEST, 2);
        move(original, WEST, 8);
        move(original, NORTH_WEST, 1);
        move(original, WEST, 1);
        move(original, SOUTH_WEST, 2);
        move(original, WEST, 18);
        move(original, NORTH, 11);
        move(original, NORTH_EAST, 1);
        move(original, SOUTH_EAST, 1);
        move(original, NORTH_EAST, 5);
        assertTrue(original.submit(StairsCommand.descend()).performed());

        move(original, SOUTH, 1);
        move(original, SOUTH_WEST, 2);
        move(original, SOUTH, 7);
        move(original, EAST, 9);
        move(original, SOUTH_EAST, 4);
        move(original, NORTH_EAST, 2);
        move(original, EAST, 4);
        move(original, NORTH, 10);
        move(original, NORTH_EAST, 4);
        move(original, EAST, 18);
        move(original, NORTH, 4);
        move(original, NORTH_EAST, 1);

        assertEquals(2, original.depth());
        Position snarePosition = new Position(45, 9);
        assertEquals(snarePosition, original.player().position());
        Trap trap = original.contents().trapAt(snarePosition);
        assertNotNull(trap);
        assertEquals(Trap.Type.SNARE, trap.type());
        assertTrue(original.player().effects().has(EffectType.STUNNED));

        int turnBeforeWait = original.turn();
        assertTrue(original.submit(new WaitCommand()).performed());
        assertEquals(turnBeforeWait + 1, original.turn());
        assertTrue(original.player().isAlive());

        SaveStore store = new SaveStore(saveDirectory);
        store.saveRun(RunRecord.of(original));
        GameSession restored = ReplayRunner.replay(store.loadRun().orElseThrow());

        assertEquals(original.turn(), restored.turn());
        assertEquals(original.depth(), restored.depth());
        assertEquals(original.player().position(), restored.player().position());
        assertEquals(original.player().hp(), restored.player().hp());
        assertEquals(monsterStates(original), monsterStates(restored));
    }

    @Test
    void parseRejectsUnknownActionToken() {
        String text = recordText("INVALID_ACTION");

        assertThrows(IllegalArgumentException.class, () -> RunRecord.parse(text));
    }

    @Test
    void parseRejectsMalformedMenuAction() {
        String text = recordText("BUY:not-a-number");

        assertThrows(IllegalArgumentException.class, () -> RunRecord.parse(text));
    }

    @Test
    void parseAcceptsValidMenuActions() {
        String text = recordText(
                "BUY:0",
                "SELL:0",
                "PERK:" + Perk.values()[0].name(),
                "SHOP:CLOSE");

        RunRecord record = RunRecord.parse(text);

        assertEquals(4, record.actions().size());
    }

    private String recordText(String... actions) {
        return RunRecord.HEADER + " " + RunRecord.VERSION + "\n"
                + "seed=12345\n"
                + "difficulty=GRADUATE\n"
                + "name=Ada\n"
                + String.join("\n", actions)
                + "\n";
    }

    private void move(GameSession session, Direction direction, int times) {
        MoveCommand command = new MoveCommand(direction);
        for (int i = 0; i < times; i++) {
            assertTrue(session.submit(command).performed(),
                    () -> "Expected " + direction + " to advance turn " + session.turn());
        }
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
