package zuul;

/**
 * 命令词表：保存游戏认可的全部命令词，并负责生成帮助文本。
 *
 * <p>命令词只在这里定义一次；新增命令时只需修改本类，
 * 帮助信息会自动同步，避免"命令加了、帮助没改"的隐性耦合。</p>
 *
 * @author JiYun128
 * @version 0.4
 */
public class CommandWords
{
    private static final String[] VALID_COMMANDS = {
        "go", "look", "take", "drop", "inventory", "eat", "open", "help", "quit"
    };

    /**
     * 判断一个单词是否为有效命令词。
     *
     * @param aString 待判断的单词
     * @return 是有效命令词时返回 true
     */
    public boolean isCommand(String aString)
    {
        if (aString == null) {
            return false;
        }
        for (String command : VALID_COMMANDS) {
            if (command.equals(aString)) {
                return true;
            }
        }
        return false;
    }

    /**
     * 返回全部有效命令词拼成的字符串。
     *
     * @return 形如 "go look take drop inventory eat open help quit" 的字符串
     */
    public String getCommandList()
    {
        StringBuilder result = new StringBuilder();
        for (String command : VALID_COMMANDS) {
            if (result.length() > 0) {
                result.append(' ');
            }
            result.append(command);
        }
        return result.toString();
    }
}
