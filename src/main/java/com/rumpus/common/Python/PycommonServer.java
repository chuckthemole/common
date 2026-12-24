package com.rumpus.common.Python;

import java.io.IOException;

import org.python.util.PythonInterpreter;

import com.rumpus.common.CommonOutputStream;
import com.rumpus.common.ICommon;
import com.rumpus.common.Builder.LogBuilder;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Log.ICommonLogger.LogLevel;
import com.rumpus.common.Server.AbstractServer;
import com.rumpus.common.util.FileUtil;
import com.rumpus.common.util.ServerUtil;

public class PycommonServer extends AbstractServer {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(PycommonServer.class);

    private static final String SERVER_NAME = "PycommonServer";
    private static final String PYCOMMON_DIR = "../pycommon";
    private static final String HOST_IP = "localhost";
    private static final String PORT = "8000";
    private static final String PYTHON_VERSION = "python3";
    private static final String RUNSERVER_DJANGO = "os.system('" + PYTHON_VERSION
            + " manage.py runserver " + HOST_IP + ":" + PORT + " &> logs/run.log')";
    private static final String DJANGO_START_PATH = "config/dev/scripts/django_server_start.sh";
    private static final String DJANGO_STOP_PATH = "config/dev/scripts/django_server_stop.sh";

    // private static PythonInterpreter interpreter;

    private PycommonServer(boolean isRunning) {
        super(SERVER_NAME, PYCOMMON_DIR, HOST_IP, PORT, isRunning);
        this.init(isRunning);
    }

    public static PycommonServer createAndDoNotStartServer() {
        return new PycommonServer(false);
    }

    public static PycommonServer createAndStartServer() {
        return new PycommonServer(true);
    }

    private void init(boolean run) {
        // PycommonServer.interpreter = CommonPython.getInterpreter();
        this.isRunning = !ServerUtil.isPortAvailable(this.port); // if port is available, server is
                                                                 // not running, if port is not
                                                                 // available, server is running
        if (run) {
            this.run();
        }
    }

    @Override
    protected synchronized boolean runner() {
        LOGGER.infoLevel("PycommonServer::runner()");
        // return this.runWithPythonInterpreter();
        return this.runWithBashScript();
    }

    @Override
    protected synchronized boolean onStop() {
        LOGGER.infoLevel("PycommonServer::onStop()");
        return this.onStopWithBashScript();
    }

    private boolean runWithPythonInterpreter() { // TODO: not working entirely so using bash script
        CommonOutputStream out = new CommonOutputStream();

        // PycommonServer.interpreter.setOut(out);
        PythonInterpreter interpreter = new PythonInterpreter();
        interpreter.setOut(out);
        StringBuilder scriptBuilder = new StringBuilder();
        scriptBuilder
                .append("import sys\n")
                .append("import os \n")
                .append("os.chdir(r'" + PYCOMMON_DIR + "')\n")
                .append("print('Current working directory: ' + os.getcwd())\n")
                .append("sys.path.append('" + PYCOMMON_DIR + "')\n")
                .append(RUNSERVER_DJANGO + "\n");
        LOGGER.infoLevel(scriptBuilder.toString());
        // PycommonServer.interpreter.exec(scriptBuilder.toString());
        // PycommonServer.interpreter.close();
        interpreter.exec(scriptBuilder.toString());
        interpreter.close();
        LOGGER.infoLevel(out.toString());
        return true;
    }

    private boolean runWithBashScript() {
        String log = LogBuilder.logBuilderFromStringArgs(
                "PycommonServer::runWithbashScript()").toString();
        LOGGER.infoLevel(log);
        log = LogBuilder.logBuilderFromStringArgs(
                "Current working directory (before execution of django start script): ",
                FileUtil.getCurrentWorkingDirectory()).toString();
        LOGGER.infoLevel(log);
        if (FileUtil.doesPathExist(DJANGO_START_PATH) == ICommon.DOES_NOT_EXIST) {
            LOGGER.infoLevel("Working Directory = ", System.getProperty("user.dir"));
            LOGGER.logAtLevel(LogLevel.ERROR, "Django bash script does not exist: ",
                    DJANGO_START_PATH);
            return false;
        }
        ProcessBuilder processBuilder = new ProcessBuilder(DJANGO_START_PATH);

        try {
            Process process = processBuilder.start();
            log = LogBuilder.logBuilderFromStringArgs(
                    "Current working directory (after execution of django start script): ",
                    FileUtil.getCurrentWorkingDirectory()).toString();
            LOGGER.infoLevel(log);
            // int waitCounter = 0;
            // while(process.isAlive()) {
            // Thread.sleep(1000);
            // LOGGER.infoLevel("Waiting kill script process runWithBashScript...");
            // if(waitCounter == 5) {
            // process.destroy();
            // LOGGER.infoLevel("Destroying runWithBashScript process...");
            // }
            // waitCounter++;
            // }
            // if(!process.isAlive()) {
            // LOGGER.infoLevel("runWithBashScript process has stopped.");
            // }
        } catch (IOException e) {
            LOGGER.logAtLevel(LogLevel.ERROR,
                    "Could not start process: " + processBuilder.toString());
            log = LogBuilder.logBuilderFromStackTraceElementArray(e.getMessage(), e.getStackTrace())
                    .toString();
            LOGGER.infoLevel(log);
            return false;
        }
        // catch (InterruptedException e) {
        // LOGGER.infoLevel(LogLevel.ERROR, "Could not start process: " +
        // processBuilder.toString());
        // LogBuilder.logBuilderFromStackTraceElementArray(e.getMessage(),
        // e.getStackTrace()).error();
        // return false;
        // }
        return true;
    }

    // TODO: not working entirely so using bash script
    private boolean onStopWithPythonInterpreter() {
        CommonOutputStream out = new CommonOutputStream();
        PythonInterpreter interpreter = new PythonInterpreter();
        interpreter.setOut(out);
        StringBuilder scriptBuilder = new StringBuilder();
        scriptBuilder
                .append("import sys\n")
                .append("import os \n")
                .append("os.chdir(r'" + PYCOMMON_DIR + "')\n")
                .append("print('Current working directory: ' + os.getcwd())\n")
                .append("sys.path.append('" + PYCOMMON_DIR + "')\n")
                .append("os.system('lsof -t -i tcp:" + PORT + " | xargs kill -9')" + "\n");
        LOGGER.infoLevel(scriptBuilder.toString());
        interpreter.exec(scriptBuilder.toString());
        interpreter.close();
        LOGGER.infoLevel(out.toString());
        return true;
    }

    private boolean onStopWithBashScript() {
        String log = LogBuilder.logBuilderFromStringArgs("PycommonServer::onStopWithBashScript()")
                .toString();
        LOGGER.infoLevel(log);
        log = LogBuilder.logBuilderFromStringArgs(
                "Current working directory (before execution of django stop script): ",
                FileUtil.getCurrentWorkingDirectory()).toString();
        LOGGER.infoLevel(log);
        if (FileUtil.doesPathExist(DJANGO_STOP_PATH) == ICommon.DOES_NOT_EXIST) {
            LOGGER.infoLevel("Working Directory = " + System.getProperty("user.dir"));
            LOGGER.logAtLevel(LogLevel.ERROR,
                    "Django bash script does not exist: " + DJANGO_STOP_PATH);
            return false;
        }
        ProcessBuilder processBuilder = new ProcessBuilder(DJANGO_STOP_PATH);
        int exitValue = -1;
        try {
            Process process = processBuilder.start();
            int waitCounter = 0;
            while (process.isAlive()) {
                Thread.sleep(1000);
                LOGGER.infoLevel("Waiting kill script process to stop...");
                if (waitCounter == 5) {
                    process.destroy();
                    LOGGER.infoLevel("Killing kill script process...");
                }
                waitCounter++;
            }
            if (!process.isAlive()) {
                LOGGER.infoLevel("Kill script process stopped.");
            }
            log = LogBuilder.logBuilderFromStringArgs(
                    "Current working directory (after execution of django stop script): ",
                    FileUtil.getCurrentWorkingDirectory()).toString();
            LOGGER.infoLevel(log);
            log = LogBuilder.logBuilderFromStringArgs(
                    "Exit value: ",
                    String.valueOf(exitValue),
                    "OutputStream: \n",
                    process.getOutputStream().toString()).toString();
            LOGGER.infoLevel(log);
        } catch (IOException e) {
            LOGGER.logAtLevel(LogLevel.ERROR, "Could not start process: ",
                    processBuilder.toString());
            log = LogBuilder.logBuilderFromStackTraceElementArray(
                    e.getMessage(),
                    e.getStackTrace()).toString();
            LOGGER.infoLevel(log);
            return false;
        } catch (InterruptedException e) {
            LOGGER.logAtLevel(LogLevel.ERROR, "Could not start process: ",
                    processBuilder.toString());
            log = LogBuilder.logBuilderFromStackTraceElementArray(e.getMessage(), e.getStackTrace())
                    .toString();
            LOGGER.logAtLevel(LogLevel.ERROR, log);
            return false;
        }
        return true;
    }
}
