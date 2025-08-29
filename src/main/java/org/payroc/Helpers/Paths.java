package org.payroc.Helpers;

import org.payroc.AppConfiguration.Configuration;

public class Paths {
    public static final String USERS_JSON_PATH;
    public static final String SETTLEMENT_FOLDERS_DIRECTORY;

    static {
        USERS_JSON_PATH = Configuration.getInstance().getConfig("USERS_JSON_PATH");
        SETTLEMENT_FOLDERS_DIRECTORY = Configuration.getInstance().getConfig("SETTLEMENT_FOLDERS_DIRECTORY");
    }
}
