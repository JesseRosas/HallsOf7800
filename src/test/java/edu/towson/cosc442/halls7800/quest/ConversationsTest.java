package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.GameSession;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.entity.Npc;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ConversationsTest {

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
                        "#####");

        game = new GameSession(1L, source, "Tester");
    }

    @Test
    void archivistStartsLostRequirementsQuest() {
        Npc npc = new Npc(Npc.Role.ARCHIVIST, new Position(2, 1));

        String response = Conversations.talk(game, npc);

        assertTrue(response.contains("Welcome to the Halls"));
        assertEquals(Quest.State.ACTIVE,
                game.quests().state(Quest.Id.LOST_REQUIREMENTS));
    }

    @Test
    void loremasterStartsCartographyQuest() {
        Npc npc = new Npc(Npc.Role.LOREMASTER, new Position(2, 1));

        String response = Conversations.talk(game, npc);

        assertTrue(response.contains("Explore most of three floors"));
        assertEquals(Quest.State.ACTIVE,
                game.quests().state(Quest.Id.CARTOGRAPHY));
    }

    @Test
    void scribeStartsTranslationQuest() {
        Npc npc = new Npc(Npc.Role.SCRIBE, new Position(2, 1));

        String response = Conversations.talk(game, npc);

        assertTrue(response.contains("five kinds"));
        assertEquals(Quest.State.ACTIVE,
                game.quests().state(Quest.Id.TRANSLATION));
    }

    @Test
    void locksmithStartsSecureVaultsQuest() {
        Npc npc = new Npc(Npc.Role.LOCKSMITH, new Position(2, 1));

        String response = Conversations.talk(game, npc);

        assertTrue(response.contains("Open three vaults"));
        assertEquals(Quest.State.ACTIVE,
                game.quests().state(Quest.Id.SECURE_VAULTS));
    }

    @Test
    void signReturnsItsText() {
        Npc npc = new Npc(Npc.Role.SIGN, new Position(2, 1), "Test sign");

        assertEquals("Test sign", Conversations.talk(game, npc));
    }

    @Test
    void zombieKidReturnsEasterEggDialogue() {
        Npc npc = new Npc(Npc.Role.ZOMBIE_KID, new Position(2, 1));

        assertTrue(Conversations.talk(game, npc).contains("I like turtles"));
    }
}
