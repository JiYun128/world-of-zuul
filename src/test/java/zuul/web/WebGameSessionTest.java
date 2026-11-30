package zuul.web;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * 网页会话层测试：验证 WebGameSession 能驱动原游戏主循环，
 * 并把文本与状态正确交给前端。
 */
class WebGameSessionTest
{
    private WebGameSession session;

    @BeforeEach
    void setUp()
    {
        session = new WebGameSession();
    }

    @AfterEach
    void tearDown()
    {
        session.close();
    }

    @Test
    @DisplayName("开场输出包含欢迎语与初始房间")
    void startPrintsWelcomeAndLocation()
    {
        String opening = session.start();
        assertTrue(opening.contains("Welcome to the World of Zuul"), opening);
        assertTrue(opening.contains("outside the main entrance"), opening);
    }

    @Test
    @DisplayName("初次状态：校门口、三个出口、没有背包物品")
    void initialState()
    {
        session.start();
        Map<String, Object> state = session.state();
        assertEquals("outside the main entrance of the university", state.get("room"));
        assertEquals(3, ((List<?>) state.get("exits")).size());
        assertEquals(0, ((List<?>) state.get("carrying")).size());
        assertEquals(0, state.get("weight"));
        assertEquals(false, state.get("won"));
    }

    @Test
    @DisplayName("go west 移动到酒吧，房间与出口随之变化")
    void goWestMovesToPub()
    {
        session.start();
        String output = session.send("go west");
        assertTrue(output.contains("campus pub"), output);
        assertEquals("in the campus pub", session.state().get("room"));
    }

    @Test
    @DisplayName("take key 之后背包重量变为 1 千克")
    void takeKeyUpdatesWeight()
    {
        session.start();
        session.send("go west");
        String output = session.send("take key");
        assertTrue(output.contains("Taken"), output);
        assertEquals(1, session.state().get("weight"));
        assertEquals(1, ((List<?>) session.state().get("carrying")).size());
    }

    @Test
    @DisplayName("没有光源时无法进入地下室")
    void darkRoomRequiresLight()
    {
        session.start();
        session.send("go south");
        session.send("go east");
        String output = session.send("go down");
        assertTrue(output.contains("pitch dark"), output);
        assertEquals("in the computing admin office", session.state().get("room"));
    }

    @Test
    @DisplayName("完整通关路径：取钥匙与手电筒后开箱，游戏结束且判定为胜利")
    void fullPlaythroughWins()
    {
        session.start();
        session.send("go west");
        session.send("take key");
        session.send("go east");
        session.send("go south");
        session.send("go east");
        session.send("take torch");
        String down = session.send("go down");
        assertTrue(down.contains("cellar"), down);

        String open = session.send("open chest");
        assertTrue(open.contains("graduation certificate"), open);
        assertTrue(session.isWon());
        assertTrue(session.isOver());
        assertEquals(true, session.state().get("won"));
    }

    @Test
    @DisplayName("未知命令给出提示且不结束游戏")
    void unknownCommandKeepsGameRunning()
    {
        session.start();
        String output = session.send("dance");
        assertTrue(output.contains("I don't know what you mean"), output);
        assertFalse(session.isOver());
    }
}
