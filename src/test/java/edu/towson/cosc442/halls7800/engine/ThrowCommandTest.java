package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class ThrowCommandTest {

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
