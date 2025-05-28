package com.itheima.photomanager.util;

import java.io.File;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 排序管理器类
 */
public class SortManager {
    private SortType currentSortType = SortType.NAME_ASC;

    public void setSortType(SortType type) {
        this.currentSortType = type;
    }

    public List<File> sortFiles(List<File> files) {
        return files.stream()
            .sorted(getComparator())
            .collect(Collectors.toList());
    }

    private Comparator<File> getComparator() {
        switch (currentSortType) {
            case NAME_ASC:
                return Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER);
            case NAME_DESC:
                return Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER).reversed();
            case SIZE_ASC:
                return Comparator.comparingLong(File::length);
            case SIZE_DESC:
                return Comparator.comparingLong(File::length).reversed();
            case TIME_ASC:
                return Comparator.comparingLong(File::lastModified);
            case TIME_DESC:
                return Comparator.comparingLong(File::lastModified).reversed();
            default:
                return Comparator.comparing(File::getName, String.CASE_INSENSITIVE_ORDER);
        }
    }
} 