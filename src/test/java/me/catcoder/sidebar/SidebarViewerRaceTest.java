package me.catcoder.sidebar;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.PluginDescriptionFile;
import org.bukkit.scheduler.BukkitScheduler;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.logging.Logger;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;

/**
 * The latches give the second thread a window to interleave. Without proper locking it uses the
 * window and breaks the first one, with locking it stays blocked and the window just times out.
 */
public class SidebarViewerRaceTest {

    private static final long WINDOW_MILLIS = 500;

    private final ExecutorService executor = Executors.newFixedThreadPool(2);
    private final Player player = Mockito.mock(Player.class);

    private Server previousServer;
    private Sidebar<String> sidebar;
    private ScoreboardObjective<String> objective;

    @Before
    @SuppressWarnings("unchecked")
    public void setUp() throws Exception {
        Server server = Mockito.mock(Server.class);
        Plugin plugin = Mockito.mock(Plugin.class);

        Mockito.when(plugin.getLogger()).thenReturn(Logger.getLogger("test"));
        Mockito.when(plugin.getServer()).thenReturn(server);
        Mockito.when(plugin.getDescription()).thenReturn(new PluginDescriptionFile("Test", "1.0", "Test"));
        Mockito.when(server.getScheduler()).thenReturn(Mockito.mock(BukkitScheduler.class));
        Mockito.when(player.getUniqueId()).thenReturn(UUID.randomUUID());
        Mockito.when(server.getPlayer(player.getUniqueId())).thenReturn(player);

        previousServer = Bukkit.getServer();
        setServer(server);

        sidebar = ProtocolSidebar.newMiniMessageSidebar("title", plugin);

        // packets need a real server, so record what would be sent instead
        objective = Mockito.mock(ScoreboardObjective.class);
        Mockito.when(objective.getName()).thenReturn("PS-test");
        field("objective").set(sidebar, objective);
    }

    @After
    public void tearDown() throws Exception {
        executor.shutdownNow();
        setServer(previousServer);
    }

    private static void setServer(Server server) throws Exception {
        Field field = Bukkit.class.getDeclaredField("server");
        field.setAccessible(true);
        field.set(null, server);
    }

    private static Field field(String name) throws Exception {
        Field field = Sidebar.class.getDeclaredField(name);
        field.setAccessible(true);
        return field;
    }

    @SuppressWarnings("unchecked")
    private SidebarLine<String> addMockLine() throws Exception {
        SidebarLine<String> line = Mockito.mock(SidebarLine.class);
        ((List<SidebarLine<String>>) field("lines").get(sidebar)).add(line);
        return line;
    }

    @Test(timeout = 10_000)
    public void testConcurrentAddViewerCreatesObjectiveOnce() throws Exception {
        CountDownLatch bothCreating = new CountDownLatch(2);

        Mockito.doAnswer(invocation -> {
            bothCreating.countDown();
            bothCreating.await(WINDOW_MILLIS, TimeUnit.MILLISECONDS);
            return null;
        }).when(objective).create(any());

        Future<?> first = executor.submit(() -> sidebar.addViewer(player));
        Future<?> second = executor.submit(() -> sidebar.addViewer(player));
        first.get();
        second.get();

        // a second create for the same objective makes the client disconnect
        Mockito.verify(objective, Mockito.times(1)).create(player);
        Mockito.verify(objective, Mockito.times(1)).display(player);
        assertEquals(Collections.singleton(player.getUniqueId()), sidebar.getViewers());
    }

    @Test(timeout = 10_000)
    public void testRemoveViewerSurvivesConcurrentLineChange() throws Exception {
        assertRemovalSurvivesLineChange(() -> sidebar.removeViewer(player));
    }

    @Test(timeout = 10_000)
    public void testRemoveViewersSurvivesConcurrentLineChange() throws Exception {
        assertRemovalSurvivesLineChange(sidebar::removeViewers);
    }

    @Test(timeout = 10_000)
    public void testTitleUpdateDoesNotDeadlockWithLineUpdate() throws Throwable {
        SidebarLine<String> line = addMockLine();
        sidebar.addViewer(player);

        CountDownLatch updatingTitle = new CountDownLatch(1);
        CountDownLatch updatingLine = new CountDownLatch(1);

        // a per-player title is user code, which may touch the lines
        Mockito.doAnswer(invocation -> {
            updatingTitle.countDown();
            updatingLine.await(WINDOW_MILLIS, TimeUnit.MILLISECONDS);
            sidebar.updateLine(line);
            return null;
        }).when(objective).updateValue(any());

        Future<?> title = executor.submit(sidebar::updateTitle);
        Future<?> lines = executor.submit(() -> {
            updatingTitle.await();
            sidebar.updateLine(line);
            return null;
        });

        title.get(5, TimeUnit.SECONDS);
        lines.get(5, TimeUnit.SECONDS);

        Mockito.verify(line, Mockito.times(2)).updateTeam(player, "PS-test");
    }

    private void assertRemovalSurvivesLineChange(Runnable removal) throws Exception {
        SidebarLine<String> line = addMockLine();
        addMockLine();
        sidebar.addViewer(player);

        CountDownLatch removing = new CountDownLatch(1);
        CountDownLatch changed = new CountDownLatch(1);

        Mockito.doAnswer(invocation -> {
            removing.countDown();
            changed.await(WINDOW_MILLIS, TimeUnit.MILLISECONDS);
            return null;
        }).when(line).removeTeam(any(), any());

        Future<?> remove = executor.submit(removal);
        Future<?> change = executor.submit(() -> {
            removing.await();
            sidebar.addLine("new line");
            changed.countDown();
            return null;
        });
        remove.get();
        change.get();

        // otherwise the client keeps the objective, and adding the player again would duplicate it
        Mockito.verify(objective).remove(player);
        assertTrue(sidebar.getViewers().isEmpty());
        assertEquals(3, sidebar.getLines().size());
    }
}
