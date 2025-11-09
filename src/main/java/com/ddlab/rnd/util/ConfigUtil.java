package com.ddlab.rnd.util;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigUtil {
	
	public static Properties getConfig() {
		Properties properties = new Properties();
		String propertiesFileName = "config.properties";
		try (InputStream input = ConfigUtil.class.getClassLoader().getResourceAsStream(propertiesFileName)) {
            // Load the properties file
            properties.load(input);
        } catch (IOException ex) {
            ex.printStackTrace();
        }
		return properties;
    }

}
