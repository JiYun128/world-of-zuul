package zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Item 类的单元测试。
 */
class ItemTest
{
    @Test
    void shouldExposeConstructorArguments()
    {
        Item item = new Item("torch", "a small torch", 1);

        assertEquals("torch", item.getName());
        assertEquals("a small torch", item.getDescription());
        assertEquals(1, item.getWeight());
        assertFalse(item.isEdible());
    }

    @Test
    void shouldRejectNegativeWeight()
    {
        assertThrows(IllegalArgumentException.class, () -> new Item("stone", "a heavy stone", -1));
    }

    @Test
    void shouldCompareItemsByName()
    {
        Item first = new Item("key", "a small brass key", 1);
        Item second = new Item("key", "another key", 2);

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(first, new Item("torch", "a small torch", 1));
    }

    @Test
    void shouldTellEdibleItems()
    {
        assertTrue(new Item("chalk", "a piece of white chalk", 1, true).isEdible());
    }
}
