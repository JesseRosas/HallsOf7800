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
import edu.towson.cosc442.halls7800.world.Terrain;
import org.junit.jupiter.api.Test;

class ThrowCommandTest {

    @Test
    void potionHitsWakeAndAlertTargetsRegardlessOfEffect() {
        Potion.Kind[] kinds = {Potion.Kind.POISON, Potion.Kind.POISON, Potion.Kind.HASTE};
        MonsterType[] types = {MonsterType.GIANT_RAT, MonsterType.MEMORY_LEAK_OOZE, MonsterType.GIANT_RAT};
        for (int i = 0; i < kinds.length; i++) {
            GameSession game = new GameSession(7L,
                    new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
            Monster target = new Monster(types[i], new Position(4, 1), true);
            game.addMonster(target);
            Potion potion = new Potion(kinds[i], 1);
            assertTrue(game.player().inventory().add(potion));
            int slot = game.player().inventory().indexOf(potion);
            assertTrue(target.isAsleep());

            CommandResult result = new ThrowCommand(slot).execute(game);

            assertTrue(result.performed());
            assertEquals(Monster.State.HUNTING, target.state());
            assertEquals(game.player().position(), target.lastKnownPlayerPosition());
            assertEquals(i == 0, target.effects().has(EffectType.POISONED));
        }
    }

    @Test
    void liquidFireFallingShortIgnitesGrassAtLandingWithoutAffectingTarget() {
        GameSession game = new GameSession(7L,
                new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
        Position landing = game.player().position();
        Position targetPosition = new Position(4, 1);
        game.floor().setTerrain(landing, Terrain.TALL_GRASS);
        game.floor().setTerrain(new Position(2, 1), Terrain.CHASM);
        game.refreshVisibility();
        Monster target = new Monster(MonsterType.GIANT_RAT, targetPosition, true);
        game.addMonster(target);
        Potion potion = new Potion(Potion.Kind.LIQUID_FIRE, 1);
        assertTrue(game.player().inventory().add(potion));
        int slot = game.player().inventory().indexOf(potion);
        assertTrue(game.currentFloor().isVisible(targetPosition));

        CommandResult result = new ThrowCommand(slot).execute(game);

        assertTrue(result.performed());
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(landing));
        assertFalse(target.effects().has(EffectType.BURNING));
        assertTrue(target.isAsleep());
        assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
        assertFalse(game.player().inventory().contains(potion));
        assertTrue(game.itemsAt(landing).isEmpty());
        assertTrue(game.messages().lastText().contains("falls short"));
    }

    @Test
    void potionThrowRespectsMaximumRangeAndPreservesOutOfRangePotion() {
        for (int distance : new int[] {ThrownWeapon.RANGE, ThrownWeapon.RANGE + 1}) {
            GameSession game = new GameSession(7L,
                    new FixedFloorSource().add("Room", "############", "#@.........#", "############"), "Tester");
            Position targetPosition = new Position(1 + distance, 1);
            Monster target = new Monster(MonsterType.GIANT_RAT, targetPosition, true);
            game.addMonster(target);
            Potion potions = new Potion(Potion.Kind.POISON, 2);
            assertTrue(game.player().inventory().add(potions));
            int slot = game.player().inventory().indexOf(potions);
            int initialTurn = game.turn();
            assertTrue(game.currentFloor().isVisible(targetPosition));

            CommandResult result = game.submit(new ThrowCommand(slot));

            if (distance == ThrownWeapon.RANGE) {
                assertTrue(result.performed());
                assertEquals(initialTurn + 1, game.turn());
                assertEquals(1, potions.quantity());
                assertTrue(target.effects().has(EffectType.POISONED));
            } else {
                assertFalse(result.performed());
                assertEquals("There is nothing in range to throw at.", result.message());
                assertEquals(initialTurn, game.turn());
                assertEquals(2, potions.quantity());
                assertFalse(target.effects().has(EffectType.POISONED));
                assertTrue(target.isAsleep());
                assertFalse(game.identification().isKnown(Potion.Kind.POISON));
            }
        }
    }

    @Test
    void repeatedPoisonPotionsIntensifyEffect() {
        GameSession game = new GameSession(7L,
                new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
        Position targetPosition = new Position(4, 1);
        Monster target = new Monster(MonsterType.GIANT_RAT, targetPosition, false);
        game.addMonster(target);
        Potion potions = new Potion(Potion.Kind.POISON, 2);
        assertTrue(game.player().inventory().add(potions));
        int slot = game.player().inventory().indexOf(potions);
        ThrowCommand command = new ThrowCommand(slot);

        assertTrue(command.execute(game).performed());
        assertEquals(6, target.effects().remaining(EffectType.POISONED));
        assertEquals(2, target.effects().magnitude(EffectType.POISONED));

        assertTrue(command.execute(game).performed());
        assertEquals(6, target.effects().remaining(EffectType.POISONED));
        assertEquals(4, target.effects().magnitude(EffectType.POISONED));
        assertFalse(game.player().inventory().contains(potions));
        assertTrue(game.identification().isKnown(Potion.Kind.POISON));
        assertTrue(game.itemsAt(targetPosition).isEmpty());
    }

    @Test
    void resistedPotionEffectsDoNotIdentifyPotionAndStillAlertTarget() {
        Potion.Kind[] potions = {Potion.Kind.POISON, Potion.Kind.LIQUID_FIRE, Potion.Kind.LIQUID_FIRE};
        MonsterType[] monsters = {MonsterType.MEMORY_LEAK_OOZE, MonsterType.FIREWALL_ELEMENTAL,
                MonsterType.GIANT_RAT};
        for (int i = 0; i < potions.length; i++) {
            GameSession game = new GameSession(7L,
                    new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
            Position targetPosition = new Position(4, 1);
            Monster target = new Monster(monsters[i], targetPosition, true);
            if (i == 2) {
                target.applyEffect(EffectType.WET, 5, 0);
            }
            game.addMonster(target);
            Potion potion = new Potion(potions[i], 1);
            assertTrue(game.player().inventory().add(potion));
            int slot = game.player().inventory().indexOf(potion);
            EffectType effect = potions[i] == Potion.Kind.POISON ? EffectType.POISONED : EffectType.BURNING;

            CommandResult result = new ThrowCommand(slot).execute(game);

            assertTrue(result.performed());
            assertFalse(target.effects().has(effect));
            assertFalse(game.identification().isKnown(potions[i]));
            assertFalse(target.isAsleep());
            assertEquals(game.player().position(), target.lastKnownPlayerPosition());
            assertFalse(game.player().inventory().contains(potion));
            assertTrue(game.itemsAt(targetPosition).isEmpty());
        }
    }

    @Test
    void beneficialPotionsAreWastedWithoutIdentifyingOrAffectingTarget() {
        for (Potion.Kind kind : Potion.Kind.values()) {
            if (!kind.isBeneficial()) {
                continue;
            }
            GameSession game = new GameSession(7L,
                    new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
            Position targetPosition = new Position(4, 1);
            Monster target = new Monster(MonsterType.GIANT_RAT, targetPosition, true);
            game.addMonster(target);
            Potion potion;
            if (kind == Potion.Kind.HEALING) {
                potion = game.player().inventory().ofType(Potion.class).stream()
                        .filter(existing -> existing.kind() == kind).findFirst().orElseThrow();
            } else {
                potion = new Potion(kind, 1);
                assertTrue(game.player().inventory().add(potion));
            }
            int quantity = potion.quantity();
            int slot = game.player().inventory().indexOf(potion);
            boolean alreadyKnown = game.identification().isKnown(kind);
            int hp = target.hp();
            int turn = game.turn();

            CommandResult result = game.submit(new ThrowCommand(slot));

            assertTrue(result.performed());
            assertEquals(turn + 1, game.turn());
            int remaining = game.player().inventory().ofType(Potion.class).stream()
                    .filter(existing -> existing.kind() == kind).mapToInt(Potion::quantity).sum();
            assertEquals(quantity - 1, remaining);
            assertEquals(hp, target.hp());
            assertTrue(target.effects().active().isEmpty());
            assertFalse(target.isAsleep());
            assertEquals(game.player().position(), target.lastKnownPlayerPosition());
            assertEquals(alreadyKnown, game.identification().isKnown(kind));
            assertTrue(game.itemsAt(targetPosition).isEmpty());
            assertTrue(game.messages().all().stream().anyMatch(entry -> entry.text().contains("wasted")));
        }
    }

    @Test
    void liquidFireBurnsTargetAndIgnitesGrassAtImpact() {
        GameSession game = new GameSession(7L,
                new FixedFloorSource().add("Room", "#######", "#@....#", "#######"), "Tester");
        Position targetPosition = new Position(4, 1);
        game.floor().setTerrain(targetPosition, Terrain.TALL_GRASS);
        Monster target = new Monster(MonsterType.GIANT_RAT, targetPosition, false);
        game.addMonster(target);
        Potion potion = new Potion(Potion.Kind.LIQUID_FIRE, 1);
        assertTrue(game.player().inventory().add(potion));
        int slot = game.player().inventory().indexOf(potion);

        CommandResult result = new ThrowCommand(slot).execute(game);

        assertTrue(result.performed());
        assertEquals(4, target.effects().remaining(EffectType.BURNING));
        assertEquals(2, target.effects().magnitude(EffectType.BURNING));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(targetPosition));
        assertTrue(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
        assertFalse(game.player().inventory().contains(potion));
        assertTrue(game.itemsAt(targetPosition).isEmpty());
    }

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
