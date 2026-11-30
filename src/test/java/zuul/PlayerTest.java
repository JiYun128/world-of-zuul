package zuul;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Player 类的单元测试：位置、背包与负重。
 */
class PlayerTest
{
    private Player player;
    private Room room;

    @BeforeEach
    void setUp()
    {
        player = new Player();
        room = new Room("in the campus pub");
    }

    @Test
    void shouldRememberCurrentRoom()
    {
        player.setCurrentRoom(room);

        assertSame(room, player.getCurrentRoom());
    }

    @Test
    void shouldRejectNullRoom()
    {
        assertThrows(NullPointerException.class, () -> player.setCurrentRoom(null));
    }

    @Test
    void shouldStartEmpty()
    {
        assertTrue(player.getInventory().isEmpty());
        assertEquals(0, player.getCarriedWeight());
        assertEquals(Player.DEFAULT_MAX_WEIGHT, player.getMaxWeight());
    }

    @Test
    void shouldCarryItemWithinWeightLimit()
    {
        assertTrue(player.addItem(new Item("torch", "a small torch", 1)));

        assertTrue(player.hasItem("torch"));
        assertEquals(1, player.getCarriedWeight());
        assertEquals("a small torch", player.findItem("torch").getDescription());
    }

    @Test
    void shouldRefuseItemThatExceedsWeightLimit()
    {
        assertFalse(player.addItem(new Item("chest", "a heavy locked chest", 20)));

        assertFalse(player.hasItem("chest"));
        assertEquals(0, player.getCarriedWeight());
    }

    @Test
    void shouldRemoveCarriedItem()
    {
        player.addItem(new Item("key", "a small brass key", 1));

        Item removed = player.removeItem("key");

        assertEquals("key", removed.getName());
        assertEquals(0, player.getCarriedWeight());
        assertNull(player.removeItem("key"));
    }

    @Test
    void shouldIncreaseMaxWeight()
    {
        player.increaseMaxWeight(5);

        assertEquals(Player.DEFAULT_MAX_WEIGHT + 5, player.getMaxWeight());
    }

    @Test
    void shouldReturnInventoryAsUnmodifiableList()
    {
        player.addItem(new Item("key", "a small brass key", 1));

        assertThrows(UnsupportedOperationException.class,
                () -> player.getInventory().add(new Item("torch", "a small torch", 1)));
    }
}
