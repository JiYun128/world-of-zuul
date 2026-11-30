package zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Command 类的单元测试。
 */
class CommandTest
{
    @Test
    void shouldKeepBothWords()
    {
        Command command = new Command("go", "north");

        assertEquals("go", command.getCommandWord());
        assertEquals("north", command.getSecondWord());
        assertFalse(command.isUnknown());
        assertTrue(command.hasSecondWord());
    }

    @Test
    void shouldBeUnknownWithoutCommandWord()
    {
        Command command = new Command(null, "north");

        assertTrue(command.isUnknown());
        assertTrue(command.hasSecondWord());
    }

    @Test
    void shouldReportMissingSecondWord()
    {
        Command command = new Command("help", null);

        assertFalse(command.hasSecondWord());
        assertEquals("help", command.getCommandWord());
    }
}
