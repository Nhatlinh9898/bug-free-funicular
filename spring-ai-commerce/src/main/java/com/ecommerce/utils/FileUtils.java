package com.ecommerce.utils;

import java.io.*;
import java.nio.file.*;
import java.util.zip.*;
import org.springframework.util.FileCopyUtils;

public class FileUtils {
    
    private FileUtils() {}
    
    // Check if file exists
    public static boolean exists(String path) {
        return Files.exists(Paths.get(path));
    }
    
    // Create directory if not exists
    public static void createDirectory(String path) throws IOException {
        Path dir = Paths.get(path);
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }
    }
    
    // Delete file or directory
    public static void delete(String path) throws IOException {
        Path file = Paths.get(path);
        if (Files.exists(file)) {
            Files.delete(file);
        }
    }
    
    // Copy file
    public static void copyFile(String source, String target) throws IOException {
        Path src = Paths.get(source);
        Path dest = Paths.get(target);
        Files.copy(src, dest, StandardCopyOption.REPLACE_EXISTING);
    }
    
    // Move file
    public static void moveFile(String source, String target) throws IOException {
        Path src = Paths.get(source);
        Path dest = Paths.get(target);
        Files.move(src, dest, StandardCopyOption.REPLACE_EXISTING);
    }
    
    // Get file size in bytes
    public static long getFileSize(String path) throws IOException {
        return Files.size(Paths.get(path));
    }
    
    // Get file extension
    public static String getFileExtension(String fileName) {
        if (fileName == null) return null;
        int pos = fileName.lastIndexOf('.');
        return pos > 0 ? fileName.substring(pos + 1) : null;
    }
    
    // Compress files to ZIP
    public static void compressToZip(String[] files, String zipFile) throws IOException {
        try (FileOutputStream fos = new FileOutputStream(zipFile);
             ZipOutputStream zos = new ZipOutputStream(fos)) {
            
            for (String file : files) {
                Path p = Files.createFile(Paths.get(file));
                ZipEntry zipEntry = new ZipEntry(p.getFileName().toString());
                zos.putNextEntry(zipEntry);
                Files.copy(p, zos);
                zos.closeEntry();
            }
        }
    }
    
    // Extract ZIP file
    public static void extractZip(String zipFile, String outputDir) throws IOException {
        try (ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFile))) {
            ZipEntry entry;
            while ((entry = zis.getNextEntry()) != null) {
                Path filePath = Paths.get(outputDir, entry.getName());
                if (!entry.isDirectory()) {
                    Files.copy(zis, filePath, StandardCopyOption.REPLACE_EXISTING);
                }
                zis.closeEntry();
            }
        }
    }
    
    // Read file content
    public static String readFile(String path) throws IOException {
        return new String(Files.readAllBytes(Paths.get(path)));
    }
    
    // Write content to file
    public static void writeFile(String path, String content) throws IOException {
        Files.write(Paths.get(path), content.getBytes());
    }
    
    // Get file name from path
    public static String getFileName(String path) {
        return Paths.get(path).getFileName().toString();
    }
    
    // Get file name without extension
    public static String getFileNameWithoutExtension(String fileName) {
        String extension = getFileExtension(fileName);
        if (extension == null) return fileName;
        return fileName.substring(0, fileName.length() - extension.length() - 1);
    }
    
    // Generate unique file name
    public static String generateUniqueFileName(String originalName) {
        String extension = getFileExtension(originalName);
        String baseName = getFileNameWithoutExtension(originalName);
        return baseName + "_" + System.currentTimeMillis() + (extension == null ? "" : "." + extension);
    }
}
