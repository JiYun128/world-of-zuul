package zuul.web;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;

/**
 * 把游戏输出收集到内存中，供网页按次取走，而不是打印到控制台。
 *
 * @author JiYun128
 * @version 1.0
 */
public class CapturingOutputStream extends OutputStream
{
    private final ByteArrayOutputStream buffer = new ByteArrayOutputStream();

    @Override
    public synchronized void write(int value)
    {
        buffer.write(value);
    }

    @Override
    public synchronized void write(byte[] data, int offset, int length)
    {
        buffer.write(data, offset, length);
    }

    /**
     * 返回到目前为止的全部输出。
     *
     * @return 已输出的文本
     */
    public synchronized String text()
    {
        return new String(buffer.toByteArray(), StandardCharsets.UTF_8);
    }
}
