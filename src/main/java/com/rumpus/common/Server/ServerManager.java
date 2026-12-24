package com.rumpus.common.Server;

import java.util.ArrayList;
import java.util.List;

import com.rumpus.common.Builder.LogBuilder;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Log.ICommonLogger.LogLevel;
import com.rumpus.common.Manager.AbstractCommonManager;

public class ServerManager extends AbstractCommonManager<String, ManageableServerThread> {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(ServerManager.class);

    private ServerManager() {
        super(false);
    }

    public static ServerManager create() {
        return new ServerManager();
    }

    public ManageableServerThread addServer(String name, AbstractServer server) {
        final String log = LogBuilder.logBuilderFromStringArgs(
                "Creating new ManageableServerThread in map:\n",
                server.toString()).toString();
        LOGGER.infoLevel(log);
        return this.put(name, new ManageableServerThread(server, server));
    }

    public ManageableServerThread removeServer(String name) {
        return this.remove(name);
    }

    public synchronized void startServer(String name) {
        LOGGER.infoLevel("ServerManager starting server: ", name);
        ManageableServerThread serverThread = this.get(name);
        String log = LogBuilder.logBuilderFromStringArgs(
                "Starting server:\n",
                serverThread.getManagee().toString()).toString();
        LOGGER.infoLevel(log);
        if (serverThread != null && !serverThread.isAlive()) {
            try {
                serverThread.start();
            } catch (IllegalThreadStateException e) {
                log = LogBuilder
                        .logBuilderFromStackTraceElementArray(e.getMessage(), e.getStackTrace())
                        .toString();
                LOGGER.logAtLevel(LogLevel.ERROR, log);
            }
        }
        log = LogBuilder.logBuilderFromStringArgs(
                "Can't start server. Thread is null or is already alive.").toString();
        LOGGER.infoLevel(log);
    }

    public synchronized void stopServer(String name) {
        LOGGER.infoLevel("ServerManager stopping server: ", name);
        ManageableServerThread serverThread = this.get(name);
        if (serverThread != null) {
            String log = LogBuilder.logBuilderFromStringArgs(
                    "Thread is alive (before stopping thread): ",
                    String.valueOf(serverThread.isAlive())).toString();
            LOGGER.infoLevel(log);
            if (serverThread.isAlive() && serverThread.stopThread()) {
                try {
                    log = LogBuilder.logBuilderFromStringArgs(
                            "Thread is alive (before joining thread): " + serverThread.isAlive())
                            .toString();
                    LOGGER.infoLevel(log);
                    // serverThread.join(5000);
                    int aliveCounter = 0;
                    while (serverThread.isAlive()) {
                        Thread.sleep(1000);
                        LOGGER.infoLevel("Waiting for thread to stop...");
                        if (aliveCounter > 5) {
                            log = LogBuilder.logBuilderFromStringArgs(
                                    "Thread is alive (after waiting 5 seconds): "
                                            + serverThread.isAlive())
                                    .toString();
                            LOGGER.infoLevel(log);
                            break;
                        } else if (aliveCounter++ > 2) {
                            log = LogBuilder.logBuilderFromStringArgs(
                                    "Thread is alive (after waiting 2 seconds): "
                                            + serverThread.isAlive())
                                    .toString();
                            LOGGER.infoLevel(log);
                            serverThread.stopThread();
                        }
                    }
                    log = LogBuilder.logBuilderFromStringArgs(
                            "Creating new ManageableServerThread in map:\n",
                            serverThread.getManagee().toString()).toString();
                    LOGGER.infoLevel(log);
                    AbstractServer server = serverThread.getManagee();
                    server.setIsRunning(false);
                    this.put(name, new ManageableServerThread(server, server));
                } catch (InterruptedException e) {
                    log = LogBuilder
                            .logBuilderFromStackTraceElementArray(e.getMessage(), e.getStackTrace())
                            .toString();
                    LOGGER.logAtLevel(LogLevel.ERROR, log);
                }
            }
            log = LogBuilder.logBuilderFromStringArgs(
                    "Thread is alive (after stopping thread): " + serverThread.isAlive())
                    .toString();
            LOGGER.infoLevel(log);
        }
    }

    public List<AbstractServer> getAll() {
        List<AbstractServer> servers = new ArrayList<>();
        this.forEach((name, serverThread) -> {
            servers.add(serverThread.getManagee());
        });
        return servers;
    }

    public String getServerStatus(String name) {
        ManageableServerThread serverThread = this.get(name);
        if (serverThread != null) {
            return serverThread.getManagee().status();
        }
        return "Server not found: " + name;
    }

    @Override
    public ManageableServerThread createEmptyManagee() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createEmptyManagee'");
    }

    @Override
    public ManageableServerThread createEmptyManagee(String name) {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'createEmptyManagee'");
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toString'");
    }
}
