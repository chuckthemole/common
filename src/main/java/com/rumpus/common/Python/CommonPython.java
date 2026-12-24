package com.rumpus.common.Python;

import java.util.Properties;

import org.python.core.Py;
import org.python.core.PyObject;
import org.python.core.PyString;
import org.python.core.PySystemState;
import org.python.util.PythonInterpreter;

import com.rumpus.common.ICommon;
import com.rumpus.common.Builder.LogBuilder;
import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Log.ICommonLogger.LogLevel;
import com.rumpus.common.util.FileUtil;

public class CommonPython {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(CommonPython.class);

    public CommonPython() {
    }

    private static PythonInterpreter interpreter = null;
    private static final String PYCOMMON_DIR = "../pycommon";
    private static final com.rumpus.common.Log.ICommonLogger LOG = com.rumpus.common.Log.application.JavaLogger
            .createLogger(CommonPython.class);

    public static PythonInterpreter getInterpreter() {
        if (interpreter == null) {
            LOGGER.infoLevel("Initializing PythonInterpreter");
            Properties props = new Properties();

            boolean pathsExist = true;
            if (FileUtil.doesPathExist(ICommon.PYTHON_HOME_PATH) == ICommon.DOES_NOT_EXIST) {
                LOG.errorLevel("ICommon.ICommon.PYTHON_HOME_PATH does not exist: "
                        + ICommon.PYTHON_HOME_PATH);
                pathsExist = false;
            }
            if (FileUtil.doesPathExist(ICommon.PYTHON_PATH_PATH) == ICommon.DOES_NOT_EXIST) {
                LOG.errorLevel(
                        "ICommon.PYTHON_PATH_PATH does not exist: " + ICommon.PYTHON_PATH_PATH);
                pathsExist = false;
            }
            if (pathsExist) {
                LOG.errorLevel("Setting python.home python.path: " + ICommon.PYTHON_HOME_PATH + " "
                        + ICommon.PYTHON_PATH_PATH);
                // props.setProperty("python.console.encoding", "UTF-8");
                PySystemState systemState = Py.getSystemState();
                systemState.path.append(new PyString(ICommon.PYTHON_PATH_PATH));
                systemState.path.append(new PyString(ICommon.PYTHON_PATH_PATH + "/python3.11/"));
                systemState.path
                        .append(new PyString(
                                ICommon.PYTHON_PATH_PATH + "/python3.11/site-packages/"));
                props.setProperty(ICommon.PYTHON_HOME, ICommon.PYTHON_HOME_PATH);
                props.setProperty(ICommon.JYTHON_HOME, ICommon.PYTHON_HOME_PATH);
                props.setProperty(ICommon.PYTHON_PATH, ICommon.PYTHON_PATH_PATH);
                props.setProperty(ICommon.JYTHON_PATH, ICommon.PYTHON_PATH_PATH);
                PythonInterpreter.initialize(System.getProperties(), props, new String[]{});
            }
            interpreter = new PythonInterpreter();
        }
        return interpreter;
    }

    public static boolean addPycommontToPath() {
        LOGGER.infoLevel("Adding pycommon to path");
        if (FileUtil.doesPathExist(PYCOMMON_DIR) == ICommon.DOES_NOT_EXIST) {
            LOG.errorLevel("Pycommon directory does not exist: " + PYCOMMON_DIR);
            return false;
        }
        interpreter.exec("import sys");
        interpreter.exec("sys.path.append('" + PYCOMMON_DIR + "')");
        return true;
    }

    public static PyObject addImport(String module, String function) {
        LOGGER.infoLevel("Importing " + module + " " + function);
        try {
            interpreter.exec("from " + module + " import " + function);
        } catch (Exception e) {
            LOG.errorLevel("Could not import module: " + module);
            final String log = LogBuilder.logBuilderFromStackTraceElementArray(
                    e.getMessage(), e.getStackTrace()).toString();
            LOGGER.logAtLevel(LogLevel.ERROR, log);
            return null;
        }
        PyObject pyObjFunction = interpreter.get(function);
        if (pyObjFunction == null) {
            LOG.errorLevel("Could not find function: " + function + " in module: " + module);
        }
        return pyObjFunction;
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toString'");
    }
}
