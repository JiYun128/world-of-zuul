package zuul;

import java.io.InputStream;
import java.io.PrintStream;

/**
 * 游戏主类：负责创建地图、启动主循环，并把每条命令分派给对应的处理方法。
 *
 * <p>Game 只做流程控制与命令分派：位置、背包等玩家状态由 {@link Player} 维护，
 * 房间描述与出口信息由 {@link Room} 生成，命令解析由 {@link Parser} 完成。</p>
 *
 * @author JiYun128
 * @version 0.4
 */
public class Game
{
    private final Parser parser;
    private final PrintStream out;
    private final Player player;

    private boolean finished;
    private boolean won;

    /**
     * 使用标准输入输出创建游戏。
     */
    public Game()
    {
        this(System.in, System.out);
    }

    /**
     * 使用指定输入输出流创建游戏，便于单元测试注入脚本化输入。
     *
     * @param in  命令输入流
     * @param out 游戏输出流
     */
    public Game(InputStream in, PrintStream out)
    {
        this.out = out;
        this.parser = new Parser(in, out);
        this.player = new Player();
    }

    /**
     * 程序入口。
     *
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args)
    {
        new Game().play();
    }

    /**
     * 返回本局游戏的玩家对象，供测试与扩展使用。
     *
     * @return 玩家对象
     */
    public Player getPlayer()
    {
        return player;
    }

    /**
     * 判断本局是否已经结束（通关或退出）。
     *
     * <p>网页端每一次请求都需要知道游戏是否还能继续，因此把内部状态暴露成只读查询，
     * 命令的分派与判定逻辑仍留在本类中。</p>
     *
     * @return 已结束时返回 true
     */
    public boolean isFinished()
    {
        return finished;
    }

    /**
     * 判断本局是否已经通关。
     *
     * @return 打开宝箱通关时返回 true
     */
    public boolean isWon()
    {
        return won;
    }

    /**
     * 主循环：不断读取命令并执行，直到玩家退出或通关。
     */
    public void play()
    {
        createRooms();
        printWelcome();

        while (!finished) {
            Command command = parser.getCommand();
            if (command == null) {
                out.println();
                break;
            }
            // 注意：open 命令会在内部把 finished 置为 true，这里不能用返回值覆盖它，
            // 否则通关后主循环仍会继续等待输入。
            if (processCommand(command)) {
                finished = true;
            }
        }

        if (won) {
            out.println("Congratulations! You opened the chest and won the game.");
        }
        out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 创建游戏中的全部房间、出口与物品。
     */
    private void createRooms()
    {
        Room outside = new Room("outside the main entrance of the university");
        Room theatre = new Room("in a lecture theatre");
        Room pub = new Room("in the campus pub");
        Room lab = new Room("in a computing lab");
        Room office = new Room("in the computing admin office");
        Room cellar = new Room("in the cellar of the admin building");
        Room roof = new Room("on the roof of the computing building");

        outside.setExit("east", theatre);
        outside.setExit("south", lab);
        outside.setExit("west", pub);

        theatre.setExit("west", outside);

        pub.setExit("east", outside);

        lab.setExit("west", outside);
        lab.setExit("east", office);
        lab.setExit("up", roof);

        office.setExit("west", lab);
        office.setExit("down", cellar);

        roof.setExit("down", lab);

        cellar.setExit("up", office);
        cellar.setDark(true);

        pub.addItem(new Item("key", "a small brass key", 1));
        lab.addItem(new Item("manual", "a worn lab manual", 2));
        office.addItem(new Item("torch", "a small torch", 1));
        theatre.addItem(new Item("chalk", "a piece of white chalk", 1, true));
        cellar.addItem(new Item("chest", "a heavy locked chest", 20));

        player.setCurrentRoom(outside);
    }

    /**
     * 打印欢迎信息与玩家初始位置。
     */
    private void printWelcome()
    {
        out.println();
        out.println("Welcome to the World of Zuul!");
        out.println("World of Zuul is a new, incredibly boring adventure game.");
        out.println("Your goal: find a light, reach the cellar and open the chest.");
        out.println();
        printLocationInfo();
        out.println("Type 'help' if you need help.");
        out.println();
    }

    /**
     * 打印玩家当前位置的完整描述。
     */
    private void printLocationInfo()
    {
        out.println(player.getCurrentRoom().getLongDescription(player.hasItem("torch")));
    }

    /**
     * 执行一条命令，返回游戏是否应当结束。
     *
     * @param command 玩家输入的已解析命令
     * @return 若游戏应当结束则返回 true
     */
    private boolean processCommand(Command command)
    {
        if (command.isUnknown()) {
            out.println("I don't know what you mean...");
            return false;
        }

        String commandWord = command.getCommandWord();
        if ("help".equals(commandWord)) {
            printHelp();
        }
        else if ("go".equals(commandWord)) {
            goRoom(command);
        }
        else if ("look".equals(commandWord)) {
            look();
        }
        else if ("take".equals(commandWord)) {
            take(command);
        }
        else if ("drop".equals(commandWord)) {
            drop(command);
        }
        else if ("inventory".equals(commandWord)) {
            showInventory();
        }
        else if ("eat".equals(commandWord)) {
            eat(command);
        }
        else if ("open".equals(commandWord)) {
            open(command);
        }
        else if ("quit".equals(commandWord)) {
            return quit(command);
        }
        return false;
    }

    /**
     * 打印帮助信息：说明目标与全部可用命令。
     */
    private void printHelp()
    {
        out.println("You are alone on campus, and your goal is the chest in the cellar.");
        out.println("You can walk around, take and drop things, and open what is locked.");
        out.println();
        out.println("Your command words are:");
        out.println("   " + parser.getCommandList());
    }

    /**
     * 尝试按命令中的方向移动。
     *
     * @param command 含方向的命令
     */
    private void goRoom(Command command)
    {
        if (!command.hasSecondWord()) {
            out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();
        Room nextRoom = player.getCurrentRoom().getExit(direction);

        if (nextRoom == null) {
            out.println("There is no door!");
        }
        else if (nextRoom.isDark() && !player.hasItem("torch")) {
            out.println("It is pitch dark in there. You need a light source before you go in.");
        }
        else {
            player.setCurrentRoom(nextRoom);
            printLocationInfo();
        }
    }

    /**
     * 重新查看当前房间。
     */
    private void look()
    {
        printLocationInfo();
    }

    /**
     * 拿起房间中的物品。
     *
     * @param command 含物品名的命令
     */
    private void take(Command command)
    {
        if (!command.hasSecondWord()) {
            out.println("Take what?");
            return;
        }
        String name = command.getSecondWord();
        Item item = player.getCurrentRoom().findItem(name);
        if (item == null) {
            out.println("There is no " + name + " here.");
            return;
        }
        if (!player.addItem(item)) {
            out.println("The " + name + " is too heavy for you to carry.");
            return;
        }
        player.getCurrentRoom().removeItem(name);
        out.println("Taken: " + item.getDescription() + ".");
    }

    /**
     * 放下背包中的物品。
     *
     * @param command 含物品名的命令
     */
    private void drop(Command command)
    {
        if (!command.hasSecondWord()) {
            out.println("Drop what?");
            return;
        }
        String name = command.getSecondWord();
        Item item = player.removeItem(name);
        if (item == null) {
            out.println("You are not carrying a " + name + ".");
            return;
        }
        player.getCurrentRoom().addItem(item);
        out.println("Dropped: " + item.getDescription() + ".");
    }

    /**
     * 显示背包内容与当前负重。
     */
    private void showInventory()
    {
        if (player.getInventory().isEmpty()) {
            out.println("You are not carrying anything.");
            return;
        }
        out.println("You are carrying:");
        for (Item item : player.getInventory()) {
            out.println("   " + item.getDescription() + " (" + item.getWeight() + " kg)");
        }
        out.println("Total weight: " + player.getCarriedWeight() + " kg of "
                + player.getMaxWeight() + " kg.");
    }

    /**
     * 吃掉背包中的食物。
     *
     * @param command 含物品名的命令
     */
    private void eat(Command command)
    {
        if (!command.hasSecondWord()) {
            out.println("Eat what?");
            return;
        }
        String name = command.getSecondWord();
        Item item = player.findItem(name);
        if (item == null) {
            out.println("You don't have a " + name + ".");
            return;
        }
        if (!item.isEdible()) {
            out.println("You cannot eat that.");
            return;
        }
        player.removeItem(name);
        out.println("You have eaten the " + name + " and you are not hungry any more.");
    }

    /**
     * 尝试打开房间中的物品；打开宝箱即通关。
     *
     * @param command 含物品名的命令
     */
    private void open(Command command)
    {
        if (!command.hasSecondWord()) {
            out.println("Open what?");
            return;
        }
        String name = command.getSecondWord();
        if (!player.getCurrentRoom().hasItem(name)) {
            out.println("There is no " + name + " here.");
            return;
        }
        if ("chest".equals(name)) {
            if (!player.hasItem("key")) {
                out.println("The chest is locked. You need a key.");
                return;
            }
            won = true;
            finished = true;
            out.println("You turn the key and the chest opens. A graduation certificate is inside!");
        }
        else {
            out.println("You cannot open the " + name + ".");
        }
    }

    /**
     * 处理退出命令，确认后方可退出。
     *
     * @param command 含可选的第二个单词的命令
     * @return 是否真的要退出
     */
    private boolean quit(Command command)
    {
        if (command.hasSecondWord()) {
            out.println("Quit what?");
            return false;
        }
        return true;
    }
}
