package com.itheima.photomanager.util;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.HashSet;

/**
 * 图片筛选管理器类
 * 功能：管理图片类型的筛选
 */
public class FilterManager {
    private Set<String> selectedTypes;
    private static final String[] SUPPORTED_TYPES = {".jpg", ".jpeg", ".gif", ".png", ".bmp"};

    public FilterManager() {
        this.selectedTypes = new HashSet<>();
        // 默认选中所有类型
        for (String type : SUPPORTED_TYPES) {
            selectedTypes.add(type.toLowerCase());
        }
    }

    /**
     * 获取所有支持的图片类型
     */
    public String[] getSupportedTypes() {
        return SUPPORTED_TYPES;
    }

    /**
     * 获取当前选中的图片类型
     */
    public Set<String> getSelectedTypes() {
        return selectedTypes;
    }

    /**
     * 设置选中的图片类型
     */
    public void setSelectedTypes(Set<String> types) {
        this.selectedTypes = types;
    }

    /**
     * 切换图片类型的选中状态
     */
    public void toggleType(String type) {
        String lowerType = type.toLowerCase();
        if (selectedTypes.contains(lowerType)) {
            selectedTypes.remove(lowerType);
        } else {
            selectedTypes.add(lowerType);
        }
    }

    /**
     * 筛选文件列表
     */
    public List<File> filterFiles(List<File> files) {
        if (selectedTypes.isEmpty()) {
            return new ArrayList<>(files);
        }

        List<File> filteredFiles = new ArrayList<>();
        for (File file : files) {
            if (file.isDirectory()) {
                filteredFiles.add(file);
            } else {
                String name = file.getName().toLowerCase();
                for (String type : selectedTypes) {
                    if (name.endsWith(type)) {
                        filteredFiles.add(file);
                        break;
                    }
                }
            }
        }
        return filteredFiles;
    }

    /**
     * 检查文件是否被选中
     */
    public boolean isFileSelected(File file) {
        if (file.isDirectory()) {
            return true;
        }
        String name = file.getName().toLowerCase();
        for (String type : selectedTypes) {
            if (name.endsWith(type)) {
                return true;
            }
        }
        return false;
    }
} 