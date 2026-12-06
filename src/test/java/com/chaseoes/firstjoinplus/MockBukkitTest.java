package com.chaseoes.firstjoinplus;

import java.io.File;
import java.lang.reflect.Method;

import org.bukkit.plugin.java.JavaPlugin;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

import org.mockbukkit.mockbukkit.MockBukkit;
import org.mockbukkit.mockbukkit.ServerMock;

abstract class MockBukkitTest {

    protected ServerMock server;
    protected JavaPlugin plugin;

    @BeforeEach
    void startServer() throws Exception {
        server = MockBukkit.mock();
        plugin = (JavaPlugin) MockBukkit.loadJar(new File(System.getProperty("firstjoinkit.test-plugin")));
        server.getPluginManager().enablePlugin(plugin);
    }

    @AfterEach
    void stopServer() {
        MockBukkit.unmock();
    }

    protected Object callPlugin(String methodName, Class<?>[] parameterTypes, Object... arguments) throws Exception {
        Method method = plugin.getClass().getMethod(methodName, parameterTypes);
        return method.invoke(plugin, arguments);
    }

    protected Object callUtilities(String methodName, Class<?>[] parameterTypes, Object... arguments) throws Exception {
        Class<?> utilities = Class.forName(
                "com.chaseoes.firstjoinplus.utilities.Utilities", true, plugin.getClass().getClassLoader());
        Method method = utilities.getMethod(methodName, parameterTypes);
        return method.invoke(null, arguments);
    }
}
