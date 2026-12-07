package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.Wand;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class UseItemCommandTest {

    private GameSession game;

    @BeforeEach
    void setUp() {
        game = new GameSession(7L, new FixedFloorSource().add("Room", "########", "#..@...#", "########"), "Tester");
    }

    @Test
    void drinkingAnUnknownPotionIdentifiesIt() {
        Potion potion = new Potion(Potion.Kind.HASTE, 1);
        game.player().inventory().add(potion);
        int slot = game.player().inventory().indexOf(potion);
        assertFalse(game.identification().isKnown(Potion.Kind.HASTE));

        CommandResult result = game.submit(new UseItemCommand(slot));

        assertTrue(result.performed());
        assertTrue(game.identification().isKnown(Potion.Kind.HASTE));
    }

    @Test
    void throttlingWandSlowsOnlyNearestVisibleMonsterAndSpendsOneCharge() {
        Monster farther = new Monster(MonsterType.GIANT_RAT, new Position(6, 1), false);
        Monster nearer = new Monster(MonsterType.GIANT_RAT, new Position(2, 1), false);
        // Add the farther monster first. The player stands between the two targets.
        game.addMonster(farther);
        game.addMonster(nearer);
        Wand wand = new Wand(Wand.Kind.THROTTLING, 3);
        game.player().inventory().add(wand);
        int slot = game.player().inventory().indexOf(wand);

        CommandResult result = game.submit(new UseItemCommand(slot));

        assertTrue(result.performed());
        assertTrue(nearer.effects().has(EffectType.SLOWED));
        assertFalse(farther.effects().has(EffectType.SLOWED));
        assertEquals(2, wand.charges());
    }
}
