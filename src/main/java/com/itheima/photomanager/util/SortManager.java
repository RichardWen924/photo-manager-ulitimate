package com.itheima.photomanager.util;

import java.io.File;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * 排序管理器类
 */
public class SortManager {
    private SortType currentSortType = SortType.SIZE_ASC;

    public void setSortType(SortType sortType) {
        this.currentSortType = sortType;
    }

    public List<File> sortFiles(List<File> files) {
        List<File> sortedFiles = new ArrayList<>(files);
        Comparator<File> comparator = getComparator();
        sortedFiles.sort(comparator);
        return sortedFiles;
    }

    private Comparator<File> getComparator() {
        switch (currentSortType) {
            case SIZE_ASC:
                return (f1, f2) -> {
                    if (f1.isDirectory() && f2.isDirectory()) return 0;
                    if (f1.isDirectory()) return -1;
                    if (f2.isDirectory()) return 1;
                    return Long.compare(f1.length(), f2.length());
                };
            case SIZE_DESC:
                return (f1, f2) -> {
                    if (f1.isDirectory() && f2.isDirectory()) return 0;
                    if (f1.isDirectory()) return -1;
                    if (f2.isDirectory()) return 1;
                    return Long.compare(f2.length(), f1.length());
                };
            case NAME_ASC:
                return (f1, f2) -> {
                    if (f1.isDirectory() && f2.isDirectory()) return 0;
                    if (f1.isDirectory()) return -1;
                    if (f2.isDirectory()) return 1;
                    return f1.getName().compareToIgnoreCase(f2.getName());
                };
            case NAME_DESC:
                return (f1, f2) -> {
                    if (f1.isDirectory() && f2.isDirectory()) return 0;
                    if (f1.isDirectory()) return -1;
                    if (f2.isDirectory()) return 1;
                    return f2.getName().compareToIgnoreCase(f1.getName());
                };
            case TIME_ASC:
                return (f1, f2) -> {
                    if (f1.isDirectory() && f2.isDirectory()) return 0;
                    if (f1.isDirectory()) return -1;
                    if (f2.isDirectory()) return 1;
                    return Long.compare(f1.lastModified(), f2.lastModified());
                };
            case TIME_DESC:
                return (f1, f2) -> {
                    if (f1.isDirectory() && f2.isDirectory()) return 0;
                    if (f1.isDirectory()) return -1;
                    if (f2.isDirectory()) return 1;
                    return Long.compare(f2.lastModified(), f1.lastModified());
                };
            default:
                return (f1, f2) -> 0;
        }
    }
} 