package zuul;

import java.util.Objects;

/**
 * 物品类：代表房间中可以拾取的东西。
 *
 * <p>物品只关心"自己是什么"（名称、描述、重量、是否可食用），
 * 不负责打印、也不负责判断玩家能否拿动，符合类内聚原则。</p>
 *
 * @author JiYun128
 * @version 0.4
 */
public class Item
{
    private final String name;
    private final String description;
    private final int weight;
    private final boolean edible;

    /**
     * 构造一个不可食用的物品。
     *
     * @param name        物品名，命令中用这个名字指代，例如 "torch"
     * @param description 物品描述，例如 "a small torch"
     * @param weight      重量，单位为千克
     */
    public Item(String name, String description, int weight)
    {
        this(name, description, weight, false);
    }

    /**
     * 构造一个物品。
     *
     * @param name        物品名
     * @param description 物品描述
     * @param weight      重量，单位为千克
     * @param edible      是否可食用
     */
    public Item(String name, String description, int weight, boolean edible)
    {
        this.name = Objects.requireNonNull(name, "name");
        this.description = Objects.requireNonNull(description, "description");
        if (weight < 0) {
            throw new IllegalArgumentException("weight must not be negative");
        }
        this.weight = weight;
        this.edible = edible;
    }

    /**
     * 返回物品名。
     *
     * @return 物品名
     */
    public String getName()
    {
        return name;
    }

    /**
     * 返回物品描述。
     *
     * @return 物品描述
     */
    public String getDescription()
    {
        return description;
    }

    /**
     * 返回物品重量。
     *
     * @return 重量（千克）
     */
    public int getWeight()
    {
        return weight;
    }

    /**
     * 判断物品是否可食用。
     *
     * @return 可食用时返回 true
     */
    public boolean isEdible()
    {
        return edible;
    }

    /**
     * 按物品名比较两个物品是否相同。
     *
     * @param other 另一个对象
     * @return 物品名相同时返回 true
     */
    @Override
    public boolean equals(Object other)
    {
        if (this == other) {
            return true;
        }
        if (!(other instanceof Item)) {
            return false;
        }
        return name.equals(((Item) other).name);
    }

    /**
     * 返回与 equals 一致的哈希值。
     *
     * @return 哈希值
     */
    @Override
    public int hashCode()
    {
        return name.hashCode();
    }

    /**
     * 返回用于界面展示的物品描述。
     *
     * @return 物品描述
     */
    @Override
    public String toString()
    {
        return description;
    }
}
