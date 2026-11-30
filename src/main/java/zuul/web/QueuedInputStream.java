package zuul.web;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * 可按行喂养的输入流：把网页请求中的命令逐行放入队列，供 {@link zuul.Parser} 读取。
 *
 * <p>Scanner 在 {@code hasNextLine()} 上阻塞，等待队列中出现新的一行；
 * 队列收到结束标记（空数组）时返回 -1，使游戏主循环正常退出。</p>
 *
 * @author JiYun128
 * @version 1.0
 */
public class QueuedInputStream extends InputStream
{
    /** 结束标记：长度为 0 的数组表示输入结束。 */
    private static final byte[] END = new byte[0];

    private final BlockingQueue<byte[]> lines = new LinkedBlockingQueue<byte[]>();

    private byte[] current;
    private int position;

    /**
     * 追加一行命令；换行符由本方法补上。
     *
     * @param line 一行命令文本
     */
    public void feedLine(String line)
    {
        lines.add((line + "\n").getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 结束输入，使读取方收到流结束信号。
     */
    public void closeInput()
    {
        lines.add(END);
    }

    @Override
    public int read() throws IOException
    {
        while (current == null || position >= current.length) {
            byte[] next;
            try {
                next = lines.take();
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return -1;
            }
            if (next.length == 0) {
                return -1;
            }
            current = next;
            position = 0;
        }
        return current[position++] & 0xFF;
    }

    @Override
    public int read(byte[] target, int offset, int length) throws IOException
    {
        if (length == 0) {
            return 0;
        }
        int first = read();
        if (first == -1) {
            return -1;
        }
        target[offset] = (byte) first;
        int count = 1;
        while (count < length && position < current.length) {
            target[offset + count] = current[position++];
            count++;
        }
        return count;
    }
}
