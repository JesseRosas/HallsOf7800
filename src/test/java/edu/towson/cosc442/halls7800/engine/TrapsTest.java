package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Trap;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class TrapsTest {

    private GameSession game;

    @BeforeEach
    void setUp() {
        FixedFloorSource source = new FixedFloorSource()
                .add("Hub",
                        "#######",
                        "#@.+.>#",
                        "#######")
                .add("Below",
                        "#####",
                        "#<..#",
                        "#####")
                .add("Deepest",
                        "#####",
                        "#<..#",
                        "#####");

        game = new GameSession(1L, source, "Tester");
    }

    @Test
    void trapdoorDoesNotAdvanceWhileGuardianIsAlive() {
        Monster guardian = new Monster(
                MonsterType.SPAGHETTI_HYDRA,
                new Position(4, 1),
                false);
        game.addMonster(guardian);

        Traps.trigger(game, new Trap(Trap.Type.TRAPDOOR, true));

        assertEquals(0, game.depth());
    }

    @Test
    void trapdoorAdvancesWhenNoGuardianIsAlive() {
        Traps.trigger(game, new Trap(Trap.Type.TRAPDOOR, true));

        assertEquals(1, game.depth());
    }
}