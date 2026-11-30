package zuul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 玩家类：记录玩家所在房间、随身背包以及负重上限。
 *
 * <p>把"玩家状态"从 Game 中分离出来，使 Game 只负责命令分发与流程控制，
 * 玩家数据的增删改由本类自己完成。</p>
 *
 * @author JiYun128
 * @version 0.4
 */
public class Player
{
    /** 默认负重上限（千克）。 */
    public static final int DEFAULT_MAX_WEIGHT = 10;

    private Room currentRoom;
    private final List<Item> inventory;
    private int maxWeight;

    /**
     * 构造一个没有位置、背包为空的玩家。
     */
    public Player()
    {
        this.inventory = new ArrayList<Item>();
        this.maxWeight = DEFAULT_MAX_WEIGHT;
    }

    /**
     * 返回玩家所在房间。
     *
     * @return 当前房间，未设置时为 null
     */
    public Room getCurrentRoom()
    {
        return currentRoom;
    }

    /**
     * 设置玩家所在房间。
     *
     * @param room 新的当前房间
     */
    public void setCurrentRoom(Room room)
    {
        this.currentRoom = Objects.requireNonNull(room, "room");
    }

    /**
     * 返回背包中的物品列表（只读视图）。
     *
     * @return 只读的物品列表
     */
    public List<Item> getInventory()
    {
        return Collections.unmodifiableList(inventory);
    }

    /**
     * 返回背包中全部物品的总重量。
     *
     * @return 总重量（千克）
     */
    public int getCarriedWeight()
    {
        int total = 0;
        for (Item item : inventory) {
            total += item.getWeight();
        }
        return total;
    }

    /**
     * 返回负重上限。
     *
     * @return 负重上限（千克）
     */
    public int getMaxWeight()
    {
        return maxWeight;
    }

    /**
     * 增加负重上限，例如喝完能量饮料之后。
     *
     * @param extra 增加的千克数
     */
    public void increaseMaxWeight(int extra)
    {
        if (extra > 0) {
            maxWeight += extra;
        }
    }

    /**
     * 判断背包中是否有指定名字的物品。
     *
     * @param name 物品名
     * @return 存在时返回 true
     */
    public boolean hasItem(String name)
    {
        return findItem(name) != null;
    }

    /**
     * 在背包中查找指定名字的物品。
     *
     * @param name 物品名
     * @return 找到的物品；没有时返回 null
     */
    public Item findItem(String name)
    {
        for (Item item : inventory) {
            if (item.getName().equals(name)) {
                return item;
            }
        }
        return null;
    }

    /**
     * 尝试把物品放入背包；超过负重上限时放入失败。
     *
     * @param item 待放入的物品
     * @return 放入成功返回 true，超重返回 false
     */
    public boolean addItem(Item item)
    {
        Objects.requireNonNull(item, "item");
        if (getCarriedWeight() + item.getWeight() > maxWeight) {
            return false;
        }
        inventory.add(item);
        return true;
    }

    /**
     * 从背包中移除指定名字的物品。
     *
     * @param name 物品名
     * @return 被移除的物品；背包中本来没有时返回 null
     */
    public Item removeItem(String name)
    {
        Item item = findItem(name);
        if (item != null) {
            inventory.remove(item);
        }
        return item;
    }
}
