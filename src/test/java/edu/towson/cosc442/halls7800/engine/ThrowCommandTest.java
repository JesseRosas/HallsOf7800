package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ThrowCommandTest {

    @Test
    void confusionAndBlindnessPotionsApplyAndIdentifyTheirEffects() {
        for (Potion.Kind kind : new Potion.Kind[] {Potion.Kind.CONFUSION, Potion.Kind.BLINDNESS}) {
            GameSession game = new GameSession(7L,
                    new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
            Position targetPosition = new Position(4, 1);
            Monster target = new Monster(MonsterType.GIANT_RAT, targetPosition, false);
            game.addMonster(target);
            Potion potion = new Potion(kind, 1);
            assertTrue(game.player().inventory().add(potion));
            int slot = game.player().inventory().indexOf(potion);
            EffectType effect = kind == Potion.Kind.CONFUSION ? EffectType.CONFUSED : EffectType.BLINDED;

            CommandResult result = game.submit(new ThrowCommand(slot));

            assertTrue(result.performed());
            assertTrue(target.effects().has(effect));
            assertTrue(game.identification().isKnown(kind));
            assertFalse(game.player().inventory().contains(potion));
            assertTrue(game.itemsAt(targetPosition).isEmpty());
        }
    }

    @Test
    void poisonPotionShattersAndPoisonsTarget() {
        GameSession game = new GameSession(7L,
                new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
        Position targetPosition = new Position(4, 1);
        Monster target = new Monster(MonsterType.GIANT_RAT, targetPosition, false);
        game.addMonster(target);
        Potion potions = new Potion(Potion.Kind.POISON, 2);
        assertTrue(game.player().inventory().add(potions));
        int slot = game.player().inventory().indexOf(potions);
        int initialTurn = game.turn();
        assertFalse(game.identification().isKnown(Potion.Kind.POISON));

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertTrue(result.performed());
        assertEquals(initialTurn + 1, game.turn());
        assertEquals(1, potions.quantity());
        assertTrue(target.effects().has(EffectType.POISONED));
        assertTrue(game.identification().isKnown(Potion.Kind.POISON));
        assertTrue(game.itemsAt(targetPosition).isEmpty());
    }

    @Test
    void thrownDartRemovesOneFromStackAndLandsAtTarget() {
        GameSession game = new GameSession(7L,
                new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
        Position targetPosition = new Position(4, 1);
        game.addMonster(new Monster(MonsterType.GIANT_RAT, targetPosition, false));
        ThrownWeapon darts = new ThrownWeapon(ThrownWeapon.Kind.DART, 2);
        assertTrue(game.player().inventory().add(darts));
        int slot = game.player().inventory().indexOf(darts);
        int initialTurn = game.turn();

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertTrue(result.performed());
        assertEquals(initialTurn + 1, game.turn());
        assertEquals(1, darts.quantity());
        assertEquals(1, game.itemsAt(targetPosition).size());
        ThrownWeapon landed = assertInstanceOf(ThrownWeapon.class, game.itemsAt(targetPosition).get(0));
        assertEquals(ThrownWeapon.Kind.DART, landed.kind());
        assertEquals(1, landed.quantity());
    }
}
