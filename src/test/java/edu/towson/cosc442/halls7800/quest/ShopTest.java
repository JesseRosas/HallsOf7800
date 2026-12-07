package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.*;

import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.*;
import edu.towson.cosc442.halls7800.util.Rng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class ShopTest {

    private Shop shop;
    private Player player;
    private Identification identification;

    private final Rng rng = new Rng() {
        @Override
        public long nextLong() {
            return 1L;
        }

        @Override
        public int nextInt(int bound) {
            return 0;
        }

        @Override
        public double nextDouble() {
            return 0.0;
        }
    };

    @BeforeEach
    void setUp() {
        shop = new Shop(new ItemGenerator(), rng);
        player = new Player("Tester", new Position(1, 1));
        identification = new Identification(rng);
    }

    @Test
    void shopStartsWithStock() {
        assertFalse(shop.stock().isEmpty());
        assertEquals(12, shop.stock().size());
    }

    @Test
    void stockCannotBeModifiedDirectly() {
        assertThrows(UnsupportedOperationException.class,
                () -> shop.stock().clear());
    }

    @Test
    void buyPriceUsesOneHundredFiftyPercent() {
        Item item = new Potion(Potion.Kind.HEALING, 2);

        assertEquals(
                Math.max(1, item.value() * item.quantity() * 150 / 100),
                Shop.buyPrice(item));
    }

    @Test
    void sellPriceUsesFiftyPercent() {
        Item item = new Food(Food.Kind.TRAIL_RATION, 2);

        assertEquals(
                item.value() * item.quantity() * 50 / 100,
                Shop.sellPrice(item));
    }

    @Test
    void buyingWithInsufficientGoldDoesNotRemoveStock() {
        int originalStock = shop.stock().size();

        String result = shop.buy(0, player, identification);

        assertTrue(result.contains("gold"));
        assertEquals(originalStock, shop.stock().size());
        assertEquals(0, player.gold());
    }

    @Test
    void buyingWithEnoughGoldAddsItemToInventory() {
        Item item = shop.stock().get(0);
        player.addGold(1000);

        String result = shop.buy(0, player, identification);

        assertTrue(result.contains("You buy"));
        assertTrue(player.inventory().contains(item));
        assertEquals(11, shop.stock().size());
        assertTrue(player.gold() < 1000);
    }

    @Test
    void buyingInvalidIndexDoesNotChangeStock() {
        int originalStock = shop.stock().size();

        String result = shop.buy(-1, player, identification);

        assertTrue(result.contains("Don't have"));
        assertEquals(originalStock, shop.stock().size());
    }

    @Test
    void sellingItemAddsGoldAndReturnsItemToStock() {
        Food food = new Food(Food.Kind.TRAIL_RATION, 1);
        player.inventory().add(food);

        int originalGold = player.gold();
        int originalStock = shop.stock().size();

        String result = shop.sell(food, player, identification);

        assertTrue(result.contains("You sell"));
        assertFalse(player.inventory().contains(food));
        assertTrue(player.gold() > originalGold);
        assertEquals(originalStock + 1, shop.stock().size());
    }

    @Test
    void cannotSellItemNotInInventory() {
        Food food = new Food(Food.Kind.TRAIL_RATION, 1);

        String result = shop.sell(food, player, identification);

        assertTrue(result.contains("don't seem to have"));
    }

    @Test
    void cannotSellEquippedWeapon() {
        Weapon weapon = new Weapon(Weapon.Kind.DAGGER, 0, true);
        player.inventory().add(weapon);
        player.setWeapon(weapon);

        String result = shop.sell(weapon, player, identification);

        assertTrue(result.contains("Take it off first"));
        assertTrue(player.inventory().contains(weapon));
    }

    @Test
    void potionLabelUsesItsTrueName() {
        Potion potion = new Potion(Potion.Kind.HEALING, 1);

        assertTrue(Shop.label(potion).contains("potion of"));
    }

    @Test
    void buyingArmorWithFullInventoryDoesNotDeductGold() {
        // Fill all 18 inventory slots with weapons.
        for (int i = 0; i < Inventory.DEFAULT_CAPACITY; i++) {
            assertTrue(player.inventory().add(
                    new Weapon(Weapon.Kind.DAGGER, i, true)));
        }

        assertTrue(player.inventory().isFull());

        // Armor is the item at shop index 10.
        Item armor = shop.stock().get(10);
        int originalGold = 1000;
        int originalStock = shop.stock().size();

        player.addGold(originalGold);

        String result = shop.buy(10, player, identification);

        assertTrue(result.contains("pack's full"));
        assertEquals(originalGold, player.gold());
        assertEquals(originalStock, shop.stock().size());
        assertFalse(player.inventory().contains(armor));
    }
}
