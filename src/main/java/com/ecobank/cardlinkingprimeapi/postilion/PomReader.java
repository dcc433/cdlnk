package com.ecobank.cardlinkingprimeapi.postilion;

import java.nio.file.Files;
import java.nio.file.Paths;

public class PomReader {
    public static void readFile() {
        try {
            String pomContent = Files.readString(Paths.get("postpack95.xml"));
            System.out.println(pomContent);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
