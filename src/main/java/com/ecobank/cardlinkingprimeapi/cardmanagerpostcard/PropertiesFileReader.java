package com.ecobank.cardlinkingprimeapi.cardmanagerpostcard;

import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.net.URLDecoder;
import java.util.Properties;

public class PropertiesFileReader {
    private static Properties props;
    private static String applicationPropFile;

    private static void loadPropertyFile() throws Exception {
        props = new Properties();
        InputStream is = PropertiesFileReader.class.getResourceAsStream(getApplicationPropFile());
        props.load(is);
        is.close();
    }

    public static String getPropertyFilePath(String propFile) throws IOException {
        URL configFileURL = PropertiesFileReader.class.getResource(propFile);
        String filePath = URLDecoder.decode(configFileURL.getPath(), "UTF-8");
        return filePath;
    }

    public static Properties getProperties(String propFile) throws Exception {
        setApplicationPropFile(propFile);
        loadPropertyFile();
        return props;
    }

    public static URL getResourceURL(String file) {
        return PropertiesFileReader.class.getResource(file);
    }

    private static void setApplicationPropFile(String appPropFile) {
        applicationPropFile = appPropFile;
    }

    private static String getApplicationPropFile() {
        return applicationPropFile;
    }
}
