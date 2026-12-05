
package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class QuestTest {

    private Quest quest;

    @BeforeEach
    void setUp() {
        quest = new Quest(Quest.Id.MUTATION_TRIAL);
    }

    @Test
    void newQuestStartsNotStarted() {
        assertEquals(Quest.State.NOT_STARTED, quest.state());
        assertEquals(0, quest.progress());
        assertFalse(quest.isOpen());
    }

    @Test
    void startingQuestMakesItActive() {
        quest.start();

        assertEquals(Quest.State.ACTIVE, quest.state());
        assertTrue(quest.isOpen());
    }

    @Test
    void startingAnAlreadyStartedQuestDoesNotChangeIt() {
        quest.start();
        quest.start();

        assertEquals(Quest.State.ACTIVE, quest.state());
    }

    @Test
    void reachingGoalMakesQuestReady() {
        quest.start();
        quest.setProgress(3);

        assertEquals(Quest.State.READY, quest.state());
        assertEquals(3, quest.progress());
    }

    @Test
    void progressIsClampedToGoal() {
        quest.start();
        quest.setProgress(10);

        assertEquals(3, quest.progress());
        assertEquals(Quest.State.READY, quest.state());
    }

    @Test
    void negativeProgressIsClampedToZero() {
        quest.start();
        quest.setProgress(-5);

        assertEquals(0, quest.progress());
        assertEquals(Quest.State.ACTIVE, quest.state());
    }

    @Test
    void losingProgressReturnsReadyQuestToActive() {
        quest.start();
        quest.setProgress(3);
        quest.setProgress(2);

        assertEquals(Quest.State.ACTIVE, quest.state());
        assertEquals(2, quest.progress());
    }

    @Test
    void completedQuestCannotBeChangedByProgress() {
        quest.start();
        quest.setProgress(3);
        quest.complete();
        quest.setProgress(1);

        assertEquals(Quest.State.COMPLETED, quest.state());
        assertEquals(3, quest.progress());
    }

    @Test
    void completingQuestBeforeReadyThrowsException() {
        quest.start();

        assertThrows(IllegalStateException.class, () -> quest.complete());
    }

    @Test
    void nullQuestIdThrowsException() {
        assertThrows(NullPointerException.class, () -> new Quest(null));
    }
}
