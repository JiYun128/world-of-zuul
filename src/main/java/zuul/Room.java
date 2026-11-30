package zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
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

    /** 房间中尚未被拿走的物品。 */
    private final List<Item> items;

    /**
     * 构造一个没有任何出口的房间。
     *
     * @param description 房间描述，例如 "in the campus pub"
     */
    public Room(String description)
    {
        this.description = Objects.requireNonNull(description, "description");
        this.exits = new LinkedHashMap<String, Room>();
        this.items = new ArrayList<Item>();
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
     * 把一件物品放进房间。
     *
     * @param item 待放入的物品
     */
    public void addItem(Item item)
    {
        items.add(Objects.requireNonNull(item, "item"));
    }

    /**
     * 把指定名字的物品从房间拿走。
     *
     * @param name 物品名
     * @return 被拿走的物品；房间里没有时返回 null
     */
    public Item removeItem(String name)
    {
        Item target = findItem(name);
        if (target != null) {
            items.remove(target);
        }
        return target;
    }

    /**
     * 在房间中查找指定名字的物品。
     *
     * @param name 物品名
     * @return 找到的物品；没有时返回 null
     */
    public Item findItem(String name)
    {
        for (Item item : items) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 判断房间中是否有指定名字的物品。
     *
     * @param name 物品名
     * @return 存在时返回 true
     */
    public boolean hasItem(String name)
    {
        return findItem(name) != null;
    }

    /**
     * 返回房间中的物品列表（只读视图）。
     *
     * @return 只读的物品列表
     */
    public List<Item> getItems()
    {
        return Collections.unmodifiableList(items);
    }

    /**
     * 返回房间内物品的字符串描述，例如 "Items: torch key"。
     *
     * @return 物品描述；没有物品时返回 "Items: none"
     */
    public String getItemString()
    {
        if (items.isEmpty()) {
            return "Items: none";
        }
        StringBuilder result = new StringBuilder("Items:");
        for (Item item : items) {
            result.append(' ').append(item.getName());
        }
        return result.toString();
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
     * 返回房间的完整描述（按"没有光源"处理）。
     *
     * @return 房间的完整描述
     */
    public String getLongDescription()
    {
        return getLongDescription(false);
    }

    /**
     * 返回房间的完整描述，包含名称、出口与地面上的物品。
     *
     * @param hasLight 玩家是否带有光源
     * @return 形如 "You are in the campus pub.\nExits: south\nItems: key" 的完整描述
     */
    public String getLongDescription(boolean hasLight)
    {
        if (dark && !hasLight) {
            return "You are " + description + ".\nIt is pitch dark in here. You can see nothing.";
        }
        return "You are " + description + ".\n" + getExitString() + "\n" + getItemString();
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
