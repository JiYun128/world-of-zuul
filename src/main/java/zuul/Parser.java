package zuul;

import java.io.InputStream;
import java.io.PrintStream;
import java.util.Scanner;

/**
 * 解析器类：从输入流读取一行文本，解析出命令词与第二个单词，生成 Command 对象。
 *
 * <p>解析器了解命令词表的细节，对外只提供 getCommand / getCommandList，
 * 因此 Game 不需要认识 CommandWords（避免隐性耦合，见 c7 7.9 节）。</p>
 *
 * @author JiYun128
 * @version 0.4
 */
public class Parser
{
    private final Scanner reader;
    private final PrintStream out;
    private final CommandWords commands;

    /**
     * 使用标准输入输出构造解析器。
     */
    public Parser()
    {
        this(System.in, System.out);
    }

    /**
     * 使用指定输入流构造解析器，提示符仍输出到标准输出。
     *
     * @param input 命令输入流
     */
    public Parser(InputStream input)
    {
        this(input, System.out);
    }

    /**
     * 使用指定输入流与输出流构造解析器，便于单元测试捕获提示符。
     *
     * @param input 命令输入流
     * @param out   提示符输出流
     */
    public Parser(InputStream input, PrintStream out)
    {
        this.reader = new Scanner(input);
        this.out = out;
        this.commands = new CommandWords();
    }

    /**
     * 读取并解析下一条命令。
     *
     * @return 解析得到的命令对象；输入流已结束时返回 null
     */
    public Command getCommand()
    {
        String word1 = null;
        String word2 = null;

        out.print("> ");

        if (!reader.hasNextLine()) {
            return null;
        }
        String inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if (tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if (tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }
        tokenizer.close();

        if (!commands.isCommand(word1)) {
            word1 = null;
        }
        return new Command(word1, word2);
    }

    /**
     * 返回全部有效命令的文本列表，供帮助信息使用。
     *
     * @return 形如 "go quit help look" 的字符串
     */
    public String getCommandList()
    {
        return commands.getCommandList();
    }
}
