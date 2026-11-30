package zuul;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 房间类：代表地图上的一个位置，记录房间描述与各方向的出口。
 *
 * <p>出口用「方向 -> 房间」的映射保存，方向不再是硬编码的四个常量，
 * 因此可以方便地增加 up / down 等新方向而不修改本类的接口。
 * 房间同时负责生成面向玩家的位置描述（Needs：谁拥有数据，谁负责描述数据）。</p>
 *
 * @author JiYun128
 * @version 0.3
 */
public class Room
{
    private final String description;

    /** 方向 -> 相邻房间。使用 LinkedHashMap 保证输出顺序稳定，便于测试与阅读。 */
    private final Map<String, Room> exits;

    /** 房间是否无照明：黑暗房间在没有光源时无法看清内部。 */
    private boolean dark;

    /**
     * 构造一个没有任何出口的房间。
     *
     * @param description 房间描述，例如 "in the campus pub"
     */
    public Room(String description)
    {
        this.description = Objects.requireNonNull(description, "description");
        this.exits = new LinkedHashMap<String, Room>();
    }

    /**
     * 设置房间是否无照明。
     *
     * @param dark true 表示该房间没有照明
     */
    public void setDark(boolean dark)
    {
        this.dark = dark;
    }

    /**
     * 判断房间是否无照明。
     *
     * @return 无照明时返回 true
     */
    public boolean isDark()
    {
        return dark;
    }

    /**
     * 新增（或覆盖）一个方向的出口。
     *
     * @param direction 方向名，例如 north / south / up / down
     * @param neighbor  该方向上的相邻房间
     */
    public void setExit(String direction, Room neighbor)
    {
        Objects.requireNonNull(direction, "direction");
        Objects.requireNonNull(neighbor, "neighbor");
        exits.put(direction, neighbor);
    }

    /**
     * 返回沿指定方向离开本房间后到达的房间。
     *
     * @param direction 方向名
     * @return 该方向上的房间；没有出口时返回 null
     */
    public Room getExit(String direction)
    {
        if (direction == null) {
            return null;
        }
        return exits.get(direction);
    }

    /**
     * 返回本房间当前可用的全部方向。
     *
     * @return 方向名集合，例如 [south, west]
     */
    public Set<String> getDirections()
    {
        return exits.keySet();
    }

    /**
     * 判断指定方向是否存在出口。
     *
     * @param direction 方向名
     * @return 存在出口时返回 true
     */
    public boolean hasExit(String direction)
    {
        return getExit(direction) != null;
    }

    /**
     * 返回出口的字符串描述，例如 "Exits: north west"。
     *
     * @return 出口描述；没有出口时返回 "Exits: none"
     */
    public String getExitString()
    {
        if (exits.isEmpty()) {
            return "Exits: none";
        }
        StringBuilder result = new StringBuilder("Exits:");
        for (String direction : exits.keySet()) {
            result.append(' ').append(direction);
        }
        return result.toString();
    }

    /**
     * 返回房间的完整描述，包含名称与出口信息。
     *
     * @return 形如 "You are in the campus pub.\nExits: south" 的完整描述
     */
    public String getLongDescription()
    {
        if (dark) {
            return "You are " + description + ".\nIt is pitch dark in here. You can see nothing.";
        }
        return "You are " + description + ".\n" + getExitString();
    }

    /**
     * 返回房间的简短描述。
     *
     * @return 房间描述
     */
    public String getDescription()
    {
        return description;
    }
}
