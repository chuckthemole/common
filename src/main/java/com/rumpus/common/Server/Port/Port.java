package com.rumpus.common.Server.Port;

import com.rumpus.common.Log.CommonLogging;
import com.rumpus.common.Log.ICommonLogger;
import com.rumpus.common.Manager.AbstractSetItem;

public class Port extends AbstractSetItem implements IPort {

    private static final ICommonLogger LOGGER = CommonLogging.createLogger(Port.class);

    private String port;

    private Port(String port) {
        this.init(port);
    }

    private void init(String port) {
        if (verifyPort(port)) {
            this.port = port;
        } else {
            this.port = IPort.NO_PORT;
        }
    }

    public static IPort create(String port) {
        return new Port(port);
    }

    @Override
    public String getPort() {
        return this.port.equals(IPort.NO_PORT) ? null : this.port;
    }

    @Override
    public void setPort(String port) {
        if (verifyPort(port)) {
            LOGGER.infoLevel("Setting port to ", port);
            this.port = port;
        } else {
            LOGGER.infoLevel("Failed to set port: ", port);
        }
    }

    /**
     * Verifies the port. Must be a number between 1024 and 9999.
     *
     * @param port
     *            the port to verify
     * @return true if the port is valid, false otherwise
     */
    public static boolean verifyPort(String port) {
        if (port == null) {
            LOGGER.infoLevel("Port cannot be null.");
            return false;
        } else if (port.equals(IPort.NO_PORT)) {
            LOGGER.infoLevel("Port is empty. No port set.");
            return true;
        } else if (port.isBlank() || port.isEmpty()) {
            LOGGER.infoLevel("Port cannot be blank or empty.");
            return false;
        } else if (port.length() < 4) {
            LOGGER.infoLevel("Port cannot be less than 4 characters.");
            return false;
        } else if (port.length() > 5) {
            LOGGER.infoLevel("Port cannot be more than 5 characters.");
            return false;
        } else if (!port.matches("[0-9]+")) {
            LOGGER.infoLevel("Port must be a number.");
            return false;
        } else if (Integer.valueOf(port) < Integer.valueOf(PORT_MIN)) {
            LOGGER.infoLevel("Port must be greater than PORT MIN.");
            return false;
        } else if (Integer.valueOf(port) > Integer.valueOf(PORT_MAX)) {
            LOGGER.infoLevel("Port must be less than PORT MAX.");
            return false;
        }
        return true;
    }

    @Override
    public String toString() {
        // TODO Auto-generated method stub
        throw new UnsupportedOperationException("Unimplemented method 'toString'");
    }
}
