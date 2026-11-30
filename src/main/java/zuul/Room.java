package zuul;

/**
 * 房间类：代表地图上的一个位置，记录房间描述与四个方向的出口。
 *
 * <p>初始版本沿用模板实现：出口字段为公有，且只有东南西北四个方向。</p>
 *
 * @author JiYun128
 * @version 0.1
 */
public class Room
{
    public String description;
    public Room northExit;
    public Room southExit;
    public Room eastExit;
    public Room westExit;

    /**
     * 构造一个房间。
     *
     * @param description 房间描述，例如 "in the campus pub"
     */
    public Room(String description)
    {
        this.description = description;
    }

    /**
     * 设置房间的四个出口，任意方向可以为 null 表示没有出口。
     *
     * @param north 北面的房间
     * @param east  东面的房间
     * @param south 南面的房间
     * @param west  西面的房间
     */
    public void setExits(Room north, Room east, Room south, Room west)
    {
        if (north != null) {
            northExit = north;
        }
        if (east != null) {
            eastExit = east;
        }
        if (south != null) {
            southExit = south;
        }
        if (west != null) {
            westExit = west;
        }
    }

    /**
     * 返回房间的描述。
     *
     * @return 房间描述
     */
    public String getDescription()
    {
        return description;
    }
}
