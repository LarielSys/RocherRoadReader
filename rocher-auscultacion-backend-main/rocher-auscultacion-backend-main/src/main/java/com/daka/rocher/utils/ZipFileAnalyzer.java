package com.daka.rocher.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.HashSet;
import java.util.Set;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

public class ZipFileAnalyzer {

    // Comprehensive set of image file extensions
    public static final Set<String> IMAGE_EXTENSIONS = new HashSet<>();

    static {
        // Common raster formats
        IMAGE_EXTENSIONS.add("jpg");
        IMAGE_EXTENSIONS.add("jpeg");
        IMAGE_EXTENSIONS.add("png");
        IMAGE_EXTENSIONS.add("gif");
        IMAGE_EXTENSIONS.add("bmp");
        IMAGE_EXTENSIONS.add("webp");
        IMAGE_EXTENSIONS.add("tiff");
        IMAGE_EXTENSIONS.add("tif");
        IMAGE_EXTENSIONS.add("ico");
        IMAGE_EXTENSIONS.add("cur");
        IMAGE_EXTENSIONS.add("avif");

        // RAW camera formats
        IMAGE_EXTENSIONS.add("raw");
        IMAGE_EXTENSIONS.add("cr2");
        IMAGE_EXTENSIONS.add("cr3");
        IMAGE_EXTENSIONS.add("nef");
        IMAGE_EXTENSIONS.add("orf");
        IMAGE_EXTENSIONS.add("sr2");
        IMAGE_EXTENSIONS.add("arw");
        IMAGE_EXTENSIONS.add("dng");
        IMAGE_EXTENSIONS.add("rw2");
        IMAGE_EXTENSIONS.add("pef");
        IMAGE_EXTENSIONS.add("x3f");
        IMAGE_EXTENSIONS.add("raf");
        IMAGE_EXTENSIONS.add("3fr");
        IMAGE_EXTENSIONS.add("fff");
        IMAGE_EXTENSIONS.add("dcr");
        IMAGE_EXTENSIONS.add("kdc");
        IMAGE_EXTENSIONS.add("mef");
        IMAGE_EXTENSIONS.add("mos");
        IMAGE_EXTENSIONS.add("mrw");
        IMAGE_EXTENSIONS.add("nrw");
        IMAGE_EXTENSIONS.add("ptx");
        IMAGE_EXTENSIONS.add("r3d");
        IMAGE_EXTENSIONS.add("rwz");
        IMAGE_EXTENSIONS.add("srw");

        // Vector and other formats
        IMAGE_EXTENSIONS.add("svg");
        IMAGE_EXTENSIONS.add("eps");
        IMAGE_EXTENSIONS.add("ai");
        IMAGE_EXTENSIONS.add("pdf"); // Can contain images

        // HDR and specialized formats
        IMAGE_EXTENSIONS.add("hdr");
        IMAGE_EXTENSIONS.add("exr");
        IMAGE_EXTENSIONS.add("pfm");
        IMAGE_EXTENSIONS.add("ppm");
        IMAGE_EXTENSIONS.add("pgm");
        IMAGE_EXTENSIONS.add("pbm");
        IMAGE_EXTENSIONS.add("pnm");

        // Apple formats
        IMAGE_EXTENSIONS.add("heic");
        IMAGE_EXTENSIONS.add("heif");

        // Other formats
        IMAGE_EXTENSIONS.add("jfif");
        IMAGE_EXTENSIONS.add("jp2");
        IMAGE_EXTENSIONS.add("jpx");
        IMAGE_EXTENSIONS.add("j2k");
        IMAGE_EXTENSIONS.add("pcx");
        IMAGE_EXTENSIONS.add("tga");
        IMAGE_EXTENSIONS.add("xbm");
        IMAGE_EXTENSIONS.add("xpm");
        IMAGE_EXTENSIONS.add("dds");
        IMAGE_EXTENSIONS.add("ktx");
        IMAGE_EXTENSIONS.add("astc");
    }

    public static ZipAnalysisResult analyzeZip(InputStream inputStream) throws Exception {
        ZipAnalysisResult result = new ZipAnalysisResult();

        try (ZipInputStream zis = new ZipInputStream(inputStream)) {
            ZipEntry entry;

            while ((entry = zis.getNextEntry()) != null) {
                if (entry.isDirectory()) continue;

                String entryName = entry.getName();

                // Skip macOS system files and folders to avoid duplicates
                if (shouldSkipEntry(entryName)) {
                    zis.closeEntry();
                    continue;
                }

                String fileName = getFileNameFromPath(entryName).toLowerCase();
                String fileExtension = getFileExtension(fileName);

                // Count image files using comprehensive extension set
                if (IMAGE_EXTENSIONS.contains(fileExtension)) {
                    result.imageCount++;
                }
                // Count lines in .txt files
                else if ("txt".equals(fileExtension)) {
                    BufferedReader reader = new BufferedReader(new InputStreamReader(zis));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        result.txtLineCount++;
                    }
                }

                zis.closeEntry();
            }
        }

        return result;
    }

    /**
     * Checks if an entry should be skipped to avoid macOS duplicates and system files
     */
    private static boolean shouldSkipEntry(String entryName) {
        String normalizedPath = entryName.toLowerCase();

        // Skip macOS system folders and files
        return normalizedPath.contains("__macosx/") ||
                normalizedPath.contains(".ds_store") ||
                normalizedPath.startsWith("._") ||
                normalizedPath.contains("/._") ||
                normalizedPath.endsWith(".ds_store") ||
                normalizedPath.contains("thumbs.db") ||
                normalizedPath.contains("desktop.ini");
    }

    /**
     * Extracts the file name from a full path
     */
    private static String getFileNameFromPath(String path) {
        int lastSlash = Math.max(path.lastIndexOf('/'), path.lastIndexOf('\\'));
        return lastSlash >= 0 ? path.substring(lastSlash + 1) : path;
    }

    /**
     * Extracts the file extension from a filename
     */
    private static String getFileExtension(String fileName) {
        int lastDot = fileName.lastIndexOf('.');
        return lastDot > 0 && lastDot < fileName.length() - 1
                ? fileName.substring(lastDot + 1)
                : "";
    }
}