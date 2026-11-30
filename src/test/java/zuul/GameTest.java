package zuul;

import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Game 类的集成测试：用脚本化输入驱动整局游戏，检查关键输出与流程。
 */
class GameTest
{
    /**
     * 执行一段脚本化的游戏过程。
     *
     * @param script 以换行分隔的命令序列
     * @return 游戏的全部输出
     */
    private String run(String script)
    {
        ByteArrayInputStream in = new ByteArrayInputStream(script.getBytes());
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        new Game(in, new PrintStream(out)).play();
        return out.toString();
    }

    @Test
    void shouldSayGoodbyeOnQuit()
    {
        String output = run("quit\n");

        assertTrue(output.contains("Welcome to the World of Zuul!"));
        assertTrue(output.contains("Thank you for playing."));
    }

    @Test
    void shouldListEveryCommandInHelp()
    {
        String output = run("help\nquit\n");

        assertTrue(output.contains("go look take drop inventory eat open help quit"));
    }

    @Test
    void shouldRejectUnknownCommand()
    {
        assertTrue(run("dance\nquit\n").contains("I don't know what you mean..."));
    }

    @Test
    void shouldAskForDirectionWhenGoHasNoSecondWord()
    {
        assertTrue(run("go\nquit\n").contains("Go where?"));
    }

    @Test
    void shouldReportMissingExit()
    {
        assertTrue(run("go north\nquit\n").contains("There is no door!"));
    }

    @Test
    void shouldBlockDarkCellarWithoutTorch()
    {
        String output = run("go south\ngo east\ngo down\nquit\n");

        assertTrue(output.contains("pitch dark in there"));
        assertFalse(output.contains("You are in the cellar"));
    }

    @Test
    void shouldRefuseToCarryTheChest()
    {
        String output = run("go south\ngo east\ntake torch\ngo down\ntake chest\nquit\n");

        assertTrue(output.contains("too heavy"));
    }

    @Test
    void shouldKeepChestLockedWithoutKey()
    {
        String output = run("go south\ngo east\ntake torch\ngo down\nopen chest\nquit\n");

        assertTrue(output.contains("The chest is locked"));
        assertFalse(output.contains("Congratulations"));
    }

    @Test
    void shouldWinWithKeyAndTorch()
    {
        String output = run("go west\ntake key\ngo east\ngo south\ngo east\ntake torch\ngo down\nopen chest\n");

        assertTrue(output.contains("A graduation certificate is inside"));
        assertTrue(output.contains("Congratulations"));
    }

    @Test
    void shouldEatEdibleItem()
    {
        String output = run("go east\ntake chalk\neat chalk\ninventory\nquit\n");

        assertTrue(output.contains("You have eaten the chalk"));
        assertTrue(output.contains("You are not carrying anything."));
    }

    @Test
    void shouldRefuseToEatNonEdibleItem()
    {
        String output = run("go west\ntake key\neat key\nquit\n");

        assertTrue(output.contains("You cannot eat that."));
    }

    @Test
    void shouldDropAndPickUpAgain()
    {
        String output = run("go west\ntake key\ndrop key\nlook\nquit\n");

        assertTrue(output.contains("Dropped: a small brass key."));
        assertTrue(output.contains("Items: key"));
    }
}
