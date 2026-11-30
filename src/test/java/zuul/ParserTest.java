package zuul;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Parser 类的单元测试：使用脚本化输入检查命令解析结果。
 */
class ParserTest
{
    /**
     * 构造一个从给定文本读取命令的解析器。
     *
     * @param script 以换行分隔的输入脚本
     * @return 解析器
     */
    private Parser parserOf(String script)
    {
        ByteArrayOutputStream sink = new ByteArrayOutputStream();
        return new Parser(new ByteArrayInputStream(script.getBytes()), new PrintStream(sink));
    }

    @Test
    void shouldParseTwoWordCommand()
    {
        Command command = parserOf("go north").getCommand();

        assertEquals("go", command.getCommandWord());
        assertEquals("north", command.getSecondWord());
        assertTrue(command.hasSecondWord());
    }

    @Test
    void shouldParseOneWordCommand()
    {
        Command command = parserOf("help").getCommand();

        assertEquals("help", command.getCommandWord());
        assertNull(command.getSecondWord());
    }

    @Test
    void shouldMarkUnknownWordAsUnknown()
    {
        Command command = parserOf("dance wildly").getCommand();

        assertTrue(command.isUnknown());
        assertEquals("wildly", command.getSecondWord());
    }

    @Test
    void shouldMarkEmptyLineAsUnknown()
    {
        Command command = parserOf("\n").getCommand();

        assertTrue(command.isUnknown());
    }

    @Test
    void shouldReturnNullAtEndOfInput()
    {
        assertNull(parserOf("").getCommand());

        Parser parser = parserOf("help\n");
        assertEquals("help", parser.getCommand().getCommandWord());
        assertNull(parser.getCommand());
    }

    @Test
    void shouldExposeCommandList()
    {
        assertTrue(parserOf("").getCommandList().contains("inventory"));
    }
}
