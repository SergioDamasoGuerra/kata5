package application;

import model.Movie;

public class Deserializer {

    public static Movie fromTsv(String line) {
        String[] parts = line.split("\t");
        return new Movie(parts[2], toInt(parts[5]), toInt(parts[7]));
    }

    private static int toInt(String s) {
        if(s.equals("\\N")) return -1;
        return Integer.parseInt(s);
    }

}
