package com.itheima.photomanager.util;



import javafx.scene.image.Image;
import java.io.*;
import java.nio.file.*;
import java.util.List;

public class ImageUtils {
    // 支持的图片格式
    public static final String[] SUPPORTED_EXT = {".jpg", ".jpeg", ".png", ".gif", ".bmp"};

    // 判断文件是否为图片
    public static boolean isImageFile(File file) {
        String name = file.getName().toLowerCase();
        for (String ext : SUPPORTED_EXT) {
            if (name.endsWith(ext)) return true;
        }
        return false;
    }

    // 获取目录下所有图片文件
    public static List<File> getImageFiles(File dir) {
        if (dir == null || !dir.isDirectory()) return List.of();
        return List.of(dir.listFiles((d, name) -> {
            String lower = name.toLowerCase();
            for (String ext : SUPPORTED_EXT) {
                if (lower.endsWith(ext)) return true;
            }
            return false;
        }));
    }

    // 生成缩略图（不依赖SwingFXUtils）
    public static Image createThumbnail(File file, int width, int height) {
        try (FileInputStream fis = new FileInputStream(file)) {
            // 直接用JavaFX的Image构造方法进行缩放
            // preserveRatio=true, smooth=true
            return new Image(fis, width, height, true, true);
        } catch (IOException e) {
            return null;
        }
    }

    // 复制图片
    public static void copyFiles(List<File> files, File destDir) throws IOException {
        for (File file : files) {
            String newName = getUniqueName(destDir, file.getName());
            Files.copy(file.toPath(), new File(destDir, newName).toPath());
        }
    }

    // 删除图片
    public static void deleteFiles(List<File> files) {
        for (File file : files) {
            file.delete();
        }
    }

    // 重命名图片
    public static void renameFiles(List<File> files, String prefix, int startNum, int numLen) {
        int num = startNum;
        for (File file : files) {
            String ext = file.getName().substring(file.getName().lastIndexOf('.'));
            String newName = String.format("%s%0" + numLen + "d%s", prefix, num++, ext);
            file.renameTo(new File(file.getParent(), newName));
        }
    }

    // 单文件重命名
    public static void renameFile(File file, String newName) {
        String ext = file.getName().substring(file.getName().lastIndexOf('.'));
        file.renameTo(new File(file.getParent(), newName + ext));
    }

    // 获取唯一文件名
    public static String getUniqueName(File dir, String name) {
        File f = new File(dir, name);
        int i = 1;
        String base = name;
        String ext = "";
        int dot = name.lastIndexOf('.');
        if (dot > 0) {
            base = name.substring(0, dot);
            ext = name.substring(dot);
        }
        while (f.exists()) {
            f = new File(dir, base + "_" + i + ext);
            i++;
        }
        return f.getName();
    }

    // 计算文件总大小
    public static long getTotalSize(List<File> files) {
        return files.stream().mapToLong(File::length).sum();
    }
}