package zuul;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * CommandWords 类的单元测试。
 */
class CommandWordsTest
{
    private final CommandWords words = new CommandWords();

    @Test
    void shouldAcceptAllDocumentedCommands()
    {
        String[] expected = {"go", "look", "take", "drop", "inventory", "eat", "open", "help", "quit"};

        for (String command : expected) {
            assertTrue(words.isCommand(command), "应识别命令：" + command);
        }
    }

    @Test
    void shouldRejectUnknownOrNullWords()
    {
        assertFalse(words.isCommand("dance"));
        assertFalse(words.isCommand(""));
        assertFalse(words.isCommand(null));
    }

    @Test
    void shouldProduceCommandListMatchingTheWordTable()
    {
        String list = words.getCommandList();

        assertEquals("go look take drop inventory eat open help quit", list);
    }
}
