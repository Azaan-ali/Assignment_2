package org.example.model;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.List;
import java.util.UUID;
import java.util.ArrayList;

public class ResourceFileReader {

    public static List<Resource> readFile(String filePath) {
        boolean[] ok = new boolean[1];
        List<Resource> res = readFile(filePath, ok);
        return res == null ? new ArrayList<>() : res;
    }

    public static List<Resource> readFile(String filePath, boolean[] valid) {
        List<Resource> resources = new ArrayList<>();
        valid[0] = false;
        try (BufferedReader br = new BufferedReader(new FileReader(filePath))) {
            String line; int lineNo = 0;
            while ((line = br.readLine()) != null) {
                lineNo++;
                if (line.trim().isEmpty()) continue;
                String[] lineArray = line.split(",");
                if (lineArray.length < 1) {
                    System.err.println("Resource file format error at line " + lineNo + ": expected name");
                    return null;
                }

                String name = lineArray[0].trim();
                if (name.isEmpty()) {
                    System.err.println("Resource file format error at line " + lineNo + ": empty name");
                    return null;
                }
                Resource rc = new Resource(UUID.randomUUID().hashCode(), name);

                for (int i = 1; i < lineArray.length; i++) {
                    String token = lineArray[i].trim();
                    if (token.isEmpty()) {
                        // skip empty token ,commas
                        continue;
                    }
                    String[] args = token.split(":");
                    if (args.length < 2) {
                        System.err.println("Resource file format error at line " + lineNo + ": invalid allocation token '" + token + "'");
                        return null;
                    }
                    String idStr = args[0].trim();
                    String percStr = args[1].trim();
                    if (idStr.isEmpty() || percStr.isEmpty()) {
                        System.err.println("Resource file format error at line " + lineNo + ": empty id or percentage in token '" + token + "'");
                        return null;
                    }
                    try {
                        Integer taskId = Integer.parseInt(idStr);
                        Double percentageAllocation = Double.parseDouble(percStr);

                        // ignore negative numbers
                        if (taskId < 0) {
                            System.err.println("Resource file format error at line " + lineNo + ": negative task id in token '" + token + "'");
                            return null;
                        }
                        if (percentageAllocation < 0) {
                            System.err.println("Resource file format error at line " + lineNo + ": negative allocation percentage in token '" + token + "'");
                            return null;
                        }

                        Allocation allocation = new Allocation(UUID.randomUUID().hashCode(), taskId, percentageAllocation);
                        rc.addAllocation(allocation);
                    } catch (NumberFormatException nfe) {
                        System.err.println("Resource file format error at line " + lineNo + ": invalid numbers in token '" + token + "'");
                        return null;
                    }
                }

                resources.add(rc);
            }
            valid[0] = true;
            return resources;
        } catch (IOException e) {
            System.err.println("Error reading resource file: " + e.getMessage());
            return null;
        }
    }
}
