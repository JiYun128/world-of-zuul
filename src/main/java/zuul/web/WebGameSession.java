package zuul.web;

import java.io.IOException;
import java.io.PrintStream;
import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import zuul.Game;
import zuul.Item;
import zuul.Player;
import zuul.Room;

/**
 * 一局网页游戏：用队列化输入流与内存输出流驱动原有的 {@link Game} 主循环。
 *
 * <p>每次 {@link #send(String)} 把一条命令交给游戏线程，然后等待游戏重新打印提示符
 * {@code "> "} 为止，再把这一轮产生的文本取走。这样命令行版与网页版共用同一套游戏规则，
 * 不需要为前端复制任何逻辑。</p>
 *
 * @author JiYun128
 * @version 1.0
 */
public class WebGameSession
{
    /** 等待游戏输出的最长时间（毫秒）。 */
    private static final long READY_TIMEOUT_MS = 5000L;

    /** 轮询间隔（毫秒）。 */
    private static final long POLL_INTERVAL_MS = 5L;

    /** 提示符，用于判断游戏是否又进入等待输入状态。 */
    private static final String PROMPT = "> ";

    private final QueuedInputStream input;
    private final CapturingOutputStream captured;
    private final Game game;
    private final Thread worker;

    private int consumed;

    private volatile boolean ended;

    /**
     * 创建并立即开始一局新游戏。
     */
    public WebGameSession()
    {
        this.input = new QueuedInputStream();
        this.captured = new CapturingOutputStream();
        PrintStream out = newPrintStream();
        this.game = new Game(input, out);
        this.worker = new Thread(new Runnable()
        {
            @Override
            public void run()
            {
                try {
                    game.play();
                }
                finally {
                    ended = true;
                }
            }
        }, "zuul-web-game");
        this.worker.setDaemon(true);
        this.worker.start();
    }

    private PrintStream newPrintStream()
    {
        try {
            return new PrintStream(captured, true, StandardCharsets.UTF_8.name());
        }
        catch (UnsupportedEncodingException e) {
            throw new IllegalStateException(e);
        }
    }

    /**
     * 取走开场输出（欢迎信息与初始房间描述）。
     *
     * @return 开场文本
     */
    public synchronized String start()
    {
        return awaitOutput();
    }

    /**
     * 提交一条命令并取走这一轮输出。
     *
     * @param command 玩家输入的命令
     * @return 本轮的文本输出
     */
    public synchronized String send(String command)
    {
        if (ended) {
            return "";
        }
        input.feedLine(command);
        return awaitOutput();
    }

    /**
     * 结束游戏线程。
     */
    public synchronized void close()
    {
        input.closeInput();
        ended = true;
    }

    /**
     * 判断本局是否已经结束。
     *
     * @return 结束时返回 true
     */
    public boolean isOver()
    {
        return ended || game.isFinished();
    }

    /**
     * 判断本局是否通关。
     *
     * @return 通关时返回 true
     */
    public boolean isWon()
    {
        return game.isWon();
    }

    /**
     * 导出当前状态，供网页侧栏渲染。
     *
     * @return 状态字段
     */
    public Map<String, Object> state()
    {
        Player player = game.getPlayer();
        Room room = player.getCurrentRoom();
        boolean hasLight = player.hasItem("torch");

        List<String> exits = new ArrayList<String>();
        List<Map<String, Object>> items = new ArrayList<Map<String, Object>>();
        if (room != null) {
            exits.addAll(room.getDirections());
            for (Item item : room.getItems()) {
                items.add(itemMap(item));
            }
        }

        List<Map<String, Object>> carrying = new ArrayList<Map<String, Object>>();
        for (Item item : player.getInventory()) {
            carrying.add(itemMap(item));
        }

        Map<String, Object> state = new LinkedHashMap<String, Object>();
        state.put("room", room == null ? "" : room.getDescription());
        state.put("dark", room != null && room.isDark() && !hasLight);
        state.put("hasLight", hasLight);
        state.put("exits", exits);
        state.put("items", items);
        state.put("carrying", carrying);
        state.put("weight", player.getCarriedWeight());
        state.put("maxWeight", player.getMaxWeight());
        state.put("won", game.isWon());
        state.put("finished", isOver());
        return state;
    }

    private Map<String, Object> itemMap(Item item)
    {
        Map<String, Object> map = new LinkedHashMap<String, Object>();
        map.put("name", item.getName());
        map.put("description", item.getDescription());
        map.put("weight", item.getWeight());
        map.put("edible", item.isEdible());
        return map;
    }

    /**
     * 等待游戏重新打印提示符，然后截取尚未取走的输出。
     *
     * @return 本轮新产生的文本（不含提示符）
     */
    private String awaitOutput()
    {
        long deadline = System.currentTimeMillis() + READY_TIMEOUT_MS;
        while (System.currentTimeMillis() < deadline) {
            String text = captured.text();
            if (ended || (text.length() > consumed && text.endsWith(PROMPT))) {
                break;
            }
            try {
                Thread.sleep(POLL_INTERVAL_MS);
            }
            catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }

        String text = captured.text();
        String fresh = text.length() > consumed ? text.substring(consumed) : "";
        consumed = text.length();
        if (fresh.endsWith(PROMPT)) {
            fresh = fresh.substring(0, fresh.length() - PROMPT.length());
        }
        return stripTrailingNewlines(fresh).replace("\r\n", "\n");
    }

    private String stripTrailingNewlines(String text)
    {
        int end = text.length();
        while (end > 0 && (text.charAt(end - 1) == '\n' || text.charAt(end - 1) == '\r')) {
            end--;
        }
        int start = 0;
        while (start < end && text.charAt(start) == '\n') {
            start++;
        }
        return text.substring(start, end);
    }
}
