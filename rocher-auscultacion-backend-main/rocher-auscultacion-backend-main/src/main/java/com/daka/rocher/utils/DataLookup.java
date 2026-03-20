package com.daka.rocher.utils;

import com.daka.rocher.dto.WkReportDTO;
import com.daka.rocher.enums.Severidad;
import com.daka.rocher.models.WkReport;

import java.io.*;
import java.nio.file.*;
import java.text.DecimalFormat;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DataLookup {

    public static List<WkReportDTO> getAll(Long projectId, List<String> lines) {

        List<WkReportDTO> result = new ArrayList<>();

        for (String line : lines) {
            line = line.trim();
            if (line.isEmpty()) {
                continue; // Skip empty lines
            }

            // Split the line by whitespace (handles multiple spaces)
            String[] columns = smartSplit(line);
            if (columns.length < 5) {
                continue;
            }

            Integer km = parseKilometer(columns[0]);
            String latitude = sanitizeToken(columns[2]);
            String longitude = sanitizeToken(columns[3]);
            String altitude = sanitizeToken(columns[4]);

            result.add(WkReportDTO.builder()
                    .projectId(projectId)
                    .kilometer(km)
                    .latitude(latitude)
                    .longitude(longitude)
                    .altitude(altitude)
                    .severidad(Severidad.NA)
                    .agrietamientoPorFatigaM2(randomOrZero(30))
                    .agrietamientoPorBloqueM2(randomOrZero(30))
                    .grietasAisladasM(randomOrZero(9))
                    .grietaDeBordeM(randomOrZero(9))
                    .grietaDeReflexionM(randomOrZero(9))
                    .grietasParabolicasM2(randomOrZero(30))
                    .exudacionM2(randomOrZero(30))
                    .pulimetroDeAgregadosM2(randomOrZero(30))
                    .desprendimientoDeAgregadosM2(randomOrZero(9))
                    .intemperismoM2(randomOrZero(30))
                    .asentamientosM2(randomOrZero(30))
                    .hundimientoTransversalM2(randomOrZero(9))
                    .ondulacionM2(randomOrZero(30))
                    .desplazamientoM2(randomOrZero(30))
                    .abultamientosM2(randomOrZero(30))
                    .roderasM2(randomOrZero(30))
                    .bachesM2(randomOrZero(30))
                    .bachesReparadosM2(randomOrZero(30))
                    .desnivelCarrilAcotamientoM(randomOrZero(9))
                    .build());
        }
        return result;
    }

    private static double randomOrZero(double maxValue) {
        return Math.random() < 0.5 ? 0 : truncate(Math.random() * maxValue);
    }

    public static List<WkReport> getAll(String filePath) {
        try {
            List<WkReport> result = new ArrayList<>();
            List<String> lines = Files.readAllLines(Paths.get(filePath));

            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue; // Skip empty lines
                }

                // Split the line by whitespace (handles multiple spaces)
                String[] columns = smartSplit(line);
                if (columns.length < 5) {
                    continue;
                }

                Integer km = parseKilometer(columns[0]);
                String latitude = sanitizeToken(columns[2]);
                String longitude = sanitizeToken(columns[3]);
                String altitude = sanitizeToken(columns[4]);

                result.add(WkReport.builder()
                        .kilometer(km)
                        .latitude(latitude)
                        .longitude(longitude)
                        .altitude(altitude)
                        .severidad(Severidad.NA)
                        .agrietamientoPorFatigaM2(truncate(Math.random() * 30))
                        .agrietamientoPorBloqueM2(truncate(Math.random() * 30))
                        .grietasAisladasM(truncate(Math.random() * 9))
                        .grietaDeBordeM(truncate(Math.random() * 9))
                        .grietaDeReflexionM(truncate(Math.random() * 9))
                        .grietasParabolicasM2(truncate(Math.random() * 30))
                        .exudacionM2(truncate(Math.random() * 30))
                        .pulimetroDeAgregadosM2(truncate(Math.random() * 30))
                        .desprendimientoDeAgregadosM2(truncate(Math.random() * 9))
                        .intemperismoM2(truncate(Math.random() * 30))
                        .asentamientosM2(truncate(Math.random() * 30))
                        .hundimientoTransversalM2(truncate(Math.random() * 9))
                        .ondulacionM2(truncate(Math.random() * 30))
                        .desplazamientoM2(truncate(Math.random() * 30))
                        .abultamientosM2(truncate(Math.random() * 30))
                        .roderasM2(truncate(Math.random() * 30))
                        .bachesM2(truncate(Math.random() * 30))
                        .bachesReparadosM2(truncate(Math.random() * 30))
                        .desnivelCarrilAcotamientoM(truncate(Math.random() * 9))
                        .build());
            }
            return result;

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return Collections.emptyList();
        }
    }

    /**
     * Search for a target ID in the first column of a space-separated text file
     * and return the values from all columns for that row.
     *
     * @param filePath Path to the text file
     * @param targetId The ID to search for in the first column
     * @return Array of all column values for the matching row, or null if not found
     */
    public static String[] lookupDataById(String filePath, int targetId) {
        // Convert target ID to string and pad with zeros to match format
        String targetIdStr = String.format("%010d", targetId);

        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));

            for (String line : lines) {
                line = line.trim();
                if (line.isEmpty()) {
                    continue; // Skip empty lines
                }

                // Split the line by whitespace (handles multiple spaces)
                String[] columns = smartSplit(line);

                // Check if first column matches our target
                if (columns.length > 0 && columns[0].equals(targetIdStr)) {
                    return columns;
                }
            }

            // If we get here, the ID wasn't found
            return null;

        } catch (IOException e) {
            System.err.println("Error reading file: " + e.getMessage());
            return null;
        }
    }

    public static String[] smartSplit(String input) {
        List<String> parts = new ArrayList<>();

        // This regex matches the full number + unit combos or any non-whitespace token
        Pattern pattern = Pattern.compile(
                "\\S+\\sN|\\S+\\sW|\\S+\\sMSNM|\\S+"
        );
        Matcher matcher = pattern.matcher(input);

        while (matcher.find()) {
            parts.add(matcher.group().trim());
        }

        return parts.toArray(new String[0]);
    }

    private static double truncate(double value) {
        DecimalFormat df = new DecimalFormat("#.#");
        return Double.parseDouble(df.format(value));
    }

    private static Integer parseKilometer(String rawKm) {
        String clean = sanitizeToken(rawKm);
        Matcher matcher = Pattern.compile("-?\\d+").matcher(clean);
        if (!matcher.find()) {
            throw new NumberFormatException("For input string: \"" + rawKm + "\"");
        }
        return Integer.valueOf(matcher.group());
    }

    private static String sanitizeToken(String token) {
        if (token == null) {
            return "";
        }
        return token
                .replace("\uFEFF", "")
                .replace("\"", "")
                .trim();
    }
}