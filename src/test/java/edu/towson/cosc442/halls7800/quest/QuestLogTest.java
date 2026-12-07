package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.QuestItem;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class QuestLogTest {

    private QuestLog questLog;

    @BeforeEach
    void setUp() {
        questLog = new QuestLog();
    }

    @Test
    void allQuestsStartAsNotStarted() {
        for (Quest.Id id : Quest.Id.values()) {
            assertEquals(Quest.State.NOT_STARTED, questLog.state(id));
        }
    }

    @Test
    void noQuestsAreInitiallyStarted() {
        assertTrue(questLog.started().isEmpty());
    }

    @Test
    void startedReturnsQuestsThatHaveBeenStarted() {
        questLog.get(Quest.Id.MUTATION_TRIAL).start();
        questLog.get(Quest.Id.CARTOGRAPHY).start();

        assertEquals(2, questLog.started().size());
    }

    @Test
    void mutantKillsCountOnlyWhileMutationTrialIsOpen() {
        questLog.onMonsterKilled(MonsterType.MUTANT);
        assertEquals(0, questLog.mutantsKilled());

        questLog.get(Quest.Id.MUTATION_TRIAL).start();
        questLog.onMonsterKilled(MonsterType.MUTANT);
        questLog.onMonsterKilled(MonsterType.MUTANT);

        assertEquals(2, questLog.mutantsKilled());
    }

    @Test
    void nonMutantKillsDoNotCount() {
        questLog.get(Quest.Id.MUTATION_TRIAL).start();

        questLog.onMonsterKilled(MonsterType.values()[0]);

        assertEquals(0, questLog.mutantsKilled());
    }

    @Test
    void vaultUnlocksAreCounted() {
        questLog.onVaultUnlocked();
        questLog.onVaultUnlocked();

        assertEquals(2, questLog.vaultsUnlocked());
    }

    @Test
    void mutantReleaseFlagCanBeSet() {
        assertFalse(questLog.mutantsReleased());

        questLog.markMutantsReleased();

        assertTrue(questLog.mutantsReleased());
    }

    @Test
    void tigerBlessingFlagCanBeSet() {
        assertFalse(questLog.tigerBlessingUsed());

        questLog.markTigerBlessingUsed();

        assertTrue(questLog.tigerBlessingUsed());
    }

    @Test
    void oneStackOfThreeRequirementsPagesCountsAsThree() {
        Inventory inventory = new Inventory();
        inventory.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3));

        assertEquals(3, QuestLog.countQuestItems(
                inventory, QuestItem.Kind.REQUIREMENTS_PAGE));
    }

    @Test
    void multipleStacksOfRequirementsPagesCountTheirTotalQuantity() {
        Inventory inventory = new Inventory();
        inventory.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 2));
        inventory.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3));

        assertEquals(5, QuestLog.countQuestItems(
                inventory, QuestItem.Kind.REQUIREMENTS_PAGE));
    }

    @Test
    void otherQuestItemKindsAreNotCountedAsRequirementsPages() {
        Inventory inventory = new Inventory();
        inventory.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 2));
        inventory.add(new QuestItem(QuestItem.Kind.DIPLOMA, 1));

        assertEquals(2, QuestLog.countQuestItems(
                inventory, QuestItem.Kind.REQUIREMENTS_PAGE));
    }

    @Test
    void emptyInventoryHasNoRequirementsPages() {
        Inventory inventory = new Inventory();

        assertEquals(0, QuestLog.countQuestItems(
                inventory, QuestItem.Kind.REQUIREMENTS_PAGE));
    }
}
