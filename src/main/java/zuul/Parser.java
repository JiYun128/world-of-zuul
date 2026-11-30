package zuul;

import java.io.InputStream;
import java.util.Scanner;

/**
 * 解析器类：从输入流读取一行文本，解析出命令词与第二个单词，生成 Command 对象。
 *
 * @author JiYun128
 * @version 0.1
 */
public class Parser
{
    private Scanner reader;

    /**
     * 使用标准输入构造解析器。
     */
    public Parser()
    {
        this(System.in);
    }

    /**
     * 使用指定输入流构造解析器，便于单元测试注入脚本化输入。
     *
     * @param input 命令输入流
     */
    public Parser(InputStream input)
    {
        reader = new Scanner(input);
    }

    /**
     * 读取并解析下一条命令。
     *
     * @return 解析得到的命令对象；输入流已结束时返回 null
     */
    public Command getCommand()
    {
        String inputLine;
        String word1 = null;
        String word2 = null;

        System.out.print("> ");

        if (!reader.hasNextLine()) {
            return null;
        }
        inputLine = reader.nextLine();

        Scanner tokenizer = new Scanner(inputLine);
        if (tokenizer.hasNext()) {
            word1 = tokenizer.next();
            if (tokenizer.hasNext()) {
                word2 = tokenizer.next();
            }
        }
        tokenizer.close();

        return new Command(word1, word2);
    }
}
