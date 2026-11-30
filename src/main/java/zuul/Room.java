package zuul;

/**
 * 房间类：代表地图上的一个位置，记录房间描述与各方向的出口。
 *
 * <p>出口字段一律私有，只通过 {@link #getExit(String)} 对外暴露"某方向通向哪个房间"，
 * 从而把出口的存储方式封装在类内部。</p>
 *
 * @author JiYun128
 * @version 0.2
 */
public class Room
{
    private String description;
    private Room northExit;
    private Room southExit;
    private Room eastExit;
    private Room westExit;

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
     * 返回沿指定方向离开本房间后到达的房间。
     *
     * @param direction 方向，取值为 north / east / south / west
     * @return 该方向上的房间；没有出口时返回 null
     */
    public Room getExit(String direction)
    {
        if (direction == null) {
            return null;
        }
        if (direction.equals("north")) {
            return northExit;
        }
        if (direction.equals("east")) {
            return eastExit;
        }
        if (direction.equals("south")) {
            return southExit;
        }
        if (direction.equals("west")) {
            return westExit;
        }
        return null;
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
