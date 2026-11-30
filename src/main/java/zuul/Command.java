package zuul;

/**
 * 命令类：保存一条用户命令的命令词与（可选的）第二个单词。
 *
 * @author JiYun128
 * @version 0.1
 */
public class Command
{
    private String commandWord;
    private String secondWord;

    /**
     * 构造一条命令。
     *
     * @param firstWord  命令词，无法识别时为 null
     * @param secondWord 第二个单词，没有时为 null
     */
    public Command(String firstWord, String secondWord)
    {
        this.commandWord = firstWord;
        this.secondWord = secondWord;
    }

    /**
     * 返回命令词。
     *
     * @return 命令词，可能为 null
     */
    public String getCommandWord()
    {
        return commandWord;
    }

    /**
     * 返回第二个单词。
     *
     * @return 第二个单词，可能为 null
     */
    public String getSecondWord()
    {
        return secondWord;
    }

    /**
     * 判断该命令是否无法被识别。
     *
     * @return 命令词为 null 时返回 true
     */
    public boolean isUnknown()
    {
        return (commandWord == null);
    }

    /**
     * 判断命令是否带有第二个单词。
     *
     * @return 存在第二个单词时返回 true
     */
    public boolean hasSecondWord()
    {
        return (secondWord != null);
    }
}
