package zuul;

/**
 * 游戏主类：负责启动游戏、创建地图，并循环读取、执行玩家命令。
 *
 * @author JiYun128
 * @version 0.3
 */
public class Game
{
    private Parser parser;
    private Room currentRoom;

    /**
     * 创建一个游戏对象。
     */
    public Game()
    {
        parser = new Parser();
    }

    /**
     * 程序入口。
     *
     * @param args 命令行参数（未使用）
     */
    public static void main(String[] args)
    {
        Game game = new Game();
        game.play();
    }

    /**
     * 主循环：不断读取命令并执行，直到玩家退出。
     */
    public void play()
    {
        createRooms();
        printWelcome();
        boolean finished = false;
        while (!finished) {
            Command command = parser.getCommand();
            if (command == null) {
                System.out.println();
                break;
            }
            finished = processCommand(command);
        }
        System.out.println("Thank you for playing.  Good bye.");
    }

    /**
     * 创建游戏中的全部房间及其出口。
     */
    private void createRooms()
    {
        Room outside, theatre, pub, lab, office, cellar, roof;

        outside = new Room("outside the main entrance of the university");
        theatre = new Room("in a lecture theatre");
        pub = new Room("in the campus pub");
        lab = new Room("in a computing lab");
        office = new Room("in the computing admin office");
        cellar = new Room("in the dark cellar of the admin building");
        roof = new Room("on the roof of the computing building");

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

        currentRoom = outside;
    }

    /**
     * 打印游戏的欢迎信息与玩家当前位置。
     */
    private void printWelcome()
    {
        System.out.println();
        System.out.println("Welcome to the World of Zuul!");
        System.out.println("World of Zuul is a new, incredibly boring adventure game.");
        System.out.println();
        printLocationInfo();
        System.out.println("Type 'help' if you need help.");
        System.out.println();
    }

    /**
     * 打印玩家当前所在位置及其可用出口。
     */
    private void printLocationInfo()
    {
        System.out.println(currentRoom.getLongDescription());
    }

    /**
     * 执行一条命令，返回游戏是否应当结束。
     *
     * @param command 玩家输入的已解析命令
     * @return 若游戏应当结束则返回 true
     */
    private boolean processCommand(Command command)
    {
        boolean wantToQuit = false;

        if (command.isUnknown()) {
            System.out.println("I don't know what you mean...");
            return false;
        }

        String commandWord = command.getCommandWord();
        if (commandWord.equals("help")) {
            printHelp();
        }
        else if (commandWord.equals("go")) {
            goRoom(command);
        }
        else if (commandWord.equals("quit")) {
            wantToQuit = quit(command);
        }

        return wantToQuit;
    }

    /**
     * 打印帮助信息。
     */
    private void printHelp()
    {
        System.out.println("You are lost. You are alone.");
        System.out.println();
        System.out.println("Your command words are:");
        System.out.println("   go quit help");
    }

    /**
     * 尝试按命令中的方向移动。
     *
     * @param command 含方向的命令
     */
    private void goRoom(Command command)
    {
        if (!command.hasSecondWord()) {
            System.out.println("Go where?");
            return;
        }

        String direction = command.getSecondWord();
        Room nextRoom = currentRoom.getExit(direction);

        if (nextRoom == null) {
            System.out.println("There is no door!");
        }
        else if (nextRoom.isDark()) {
            System.out.println("It is pitch dark in there. You need a light source before you go in.");
        }
        else {
            currentRoom = nextRoom;
            printLocationInfo();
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
            System.out.println("Quit what?");
            return false;
        }
        return true;
    }
}
