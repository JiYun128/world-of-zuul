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
 * Room 类的单元测试：出口、物品与描述生成。
 */
class RoomTest
{
    private Room room;
    private Room north;
    private Room south;

    @BeforeEach
    void setUp()
    {
        room = new Room("in the campus pub");
        north = new Room("in a lecture theatre");
        south = new Room("outside the main entrance of the university");
    }

    @Test
    void shouldStoreAndReturnExits()
    {
        room.setExit("north", north);
        room.setExit("down", south);

        assertSame(north, room.getExit("north"));
        assertSame(south, room.getExit("down"));
        assertNull(room.getExit("east"));
        assertNull(room.getExit(null));
    }

    @Test
    void shouldRejectNullExitArguments()
    {
        assertThrows(NullPointerException.class, () -> room.setExit("north", null));
        assertThrows(NullPointerException.class, () -> room.setExit(null, north));
    }

    @Test
    void shouldTellWhetherADirectionHasExit()
    {
        room.setExit("north", north);

        assertTrue(room.hasExit("north"));
        assertFalse(room.hasExit("south"));
    }

    @Test
    void shouldDescribeExitsInInsertionOrder()
    {
        room.setExit("north", north);
        room.setExit("east", south);

        assertEquals("Exits: north east", room.getExitString());
    }

    @Test
    void shouldDescribeEmptyRoom()
    {
        String description = room.getLongDescription();

        assertEquals("You are in the campus pub.\nExits: none\nItems: none", description);
    }

    @Test
    void shouldManageItems()
    {
        Item key = new Item("key", "a small brass key", 1);
        room.addItem(key);

        assertTrue(room.hasItem("key"));
        assertSame(key, room.findItem("key"));
        assertEquals(1, room.getItems().size());
        assertNull(room.findItem("torch"));
    }

    @Test
    void shouldRemoveItemByName()
    {
        room.addItem(new Item("key", "a small brass key", 1));

        Item removed = room.removeItem("key");

        assertEquals("key", removed.getName());
        assertFalse(room.hasItem("key"));
        assertNull(room.removeItem("key"));
    }

    @Test
    void shouldHideEverythingInADarkRoomWithoutLight()
    {
        Room cellar = new Room("in the cellar");
        cellar.setDark(true);
        cellar.addItem(new Item("chest", "a heavy locked chest", 20));

        assertTrue(cellar.getLongDescription().contains("pitch dark"));
        assertFalse(cellar.getLongDescription(false).contains("chest"));
        assertTrue(cellar.getLongDescription(true).contains("Items: chest"));
    }

    @Test
    void shouldReturnItemsAsUnmodifiableList()
    {
        room.addItem(new Item("key", "a small brass key", 1));

        assertThrows(UnsupportedOperationException.class,
                () -> room.getItems().add(new Item("torch", "a small torch", 1)));
    }
}
