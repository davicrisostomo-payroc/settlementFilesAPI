package org.payroc.AppConfiguration;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;

public class Configuration {
    private static volatile Configuration instance;
    private HashMap<String,String> properties;
    private Configuration(){
        if (instance != null)
            throw new IllegalStateException("Singleton instance already exists.");
    }
    private void readFromConfigFile() {
        this.properties = new HashMap<>();
        String basePath = System.getProperty("user.dir") + "/data";
        String pathToConfig = basePath + "/configuration.txt";

        try (BufferedReader reader = new BufferedReader(new FileReader(pathToConfig));) {
            String line = reader.readLine();
            while (line != null) {
                String[] keyValue = line.split("=");
                line = reader.readLine();
                if (keyValue.length != 2) continue;
                properties.put(keyValue[0].trim(), keyValue[1].trim());
            }
        } catch (IOException e){e.printStackTrace();}
    }
    public String getConfig(String configProperty){
        return this.properties.get(configProperty);
    }
    public static Configuration getInstance(){
        if (instance == null) {
            synchronized (Configuration.class) {
                if (instance == null) {
                    instance = new Configuration();
                    instance.readFromConfigFile();
                }
            }
        }
        return instance;
    }
}
