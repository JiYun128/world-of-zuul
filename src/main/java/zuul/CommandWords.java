package zuul;

/**
 * 命令词表：保存游戏认可的全部命令词，并负责判断某个单词是否为有效命令。
 *
 * @author JiYun128
 * @version 0.1
 */
public class CommandWords
{
    private static final String[] validCommands = {
        "go", "quit", "help"
    };

    /**
     * 判断一个单词是否为有效命令词。
     *
     * @param aString 待判断的单词
     * @return 是有效命令词时返回 true
     */
    public boolean isCommand(String aString)
    {
        for (int i = 0; i < validCommands.length; i++) {
            if (validCommands[i].equals(aString)) {
                return true;
            }
        }
        return false;
    }
}
