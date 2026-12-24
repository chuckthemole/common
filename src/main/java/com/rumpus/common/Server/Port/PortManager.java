package com.rumpus.common.Server.Port;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.util.UniqueId.AbstractIdSet;

/**
 * Not really using this. Had an idea for a port manager, but I don't think I
 * need it now. - chuck 2024/2/13/
 */
public class PortManager extends AbstractIdSet {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(PortManager.class);

    private static String adminPort = null;
    private static PortManager portManager = null;

    private PortManager() {
        super(IPort.PORT_LENGTH);
    }

    /**
     * Gets the port manager.
     *
     * @return the port manager
     */
    public static synchronized PortManager getPortManager() {
        LOGGER.infoLevel("Getting port manager.");
        if (portManager == null) {
            LOGGER.infoLevel("Port manager is null. Creating a new port manager.");
            portManager = new PortManager();
        }
        return portManager;
    }

    /**
     * Creates a port and adds it to the manager.
     *
     * @param port
     *            the port to create
     * @return the port if it is valid, null otherwise
     */
    public IPort createPort(String port) {
        IPort newPort = PortManager.verifyPort(this, port) ? Port.create(port) : null;
        if (newPort != null) {
            this.add(port);
        }
        return newPort;
    }

    /**
     * Creates an empty port. Does not add it to the manager.
     *
     * @return the empty port
     */
    public IPort createEmptyPort() {
        return Port.create(IPort.NO_PORT);
    }

    /**
     * Creates a random port and adds it to the manager.
     *
     * @return the random port
     */
    public IPort createRandomPort() {
        String port;
        boolean validPort = false;
        do {
            port = this.add();
            if (!Port.verifyPort(port)) {
                this.remove(port);
            } else {
                validPort = true;
            }
        } while (!validPort);
        return Port.create(port);
    }

    /**
     * Verifies the port, checking if it is valid and not already in the manager.
     *
     * @param manager
     *            the port manager to check against
     * @param port
     *            the port to verify
     * @return true if the port is valid and not already in the manager, false
     *         otherwise
     */
    public static boolean verifyPort(PortManager manager, String port) {
        if (port == null) {
            LOGGER.infoLevel("Port is null");
            return false;
        }
        if (!Port.verifyPort(port)) {
            LOGGER.infoLevel("Port is invalid: ", port);
            return false;
        }
        if (port.equals(IPort.NO_PORT)) {
            LOGGER.infoLevel("Port is empty: ", port);
            return false;
        }

        if (manager == null) {
            LOGGER.infoLevel("Port manager is null");
            return false;
        }
        if (manager.contains(port.strip())) {
            LOGGER.infoLevel("Port already exists with port manager: ", port);
            return false;
        }
        LOGGER.infoLevel("Port is valid: ", port);
        return true;
    }

    public static boolean verifyPort(java.util.Set<String> ports, String port) {
        if (port == null) {
            LOGGER.infoLevel("Port is null");
            return false;
        }
        if (!Port.verifyPort(port)) {
            LOGGER.infoLevel("Port is invalid: ", port);
            return false;
        }
        if (port.equals(IPort.NO_PORT)) {
            LOGGER.infoLevel("Port is empty: ", port);
            return false;
        }

        if (ports == null) {
            LOGGER.infoLevel("Port manager is null");
            return false;
        }
        if (ports.contains(port.strip())) {
            LOGGER.infoLevel("Port already exists with port manager: ", port);
            return false;
        }
        LOGGER.infoLevel("Port is valid: ", port);
        return true;
    }

    public static String getAdminPort() {
        return PortManager.adminPort;
    }

    public static void setAdminPort(final String port) {
        PortManager.adminPort = port;
    }
}
