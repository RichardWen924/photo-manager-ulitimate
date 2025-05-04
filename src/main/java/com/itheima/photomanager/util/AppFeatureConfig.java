package com.itheima.photomanager.util;



public class AppFeatureConfig {
    // 控制是否启用幻灯片播放和图片编辑功能
    private static boolean enableSlideShow = false;
    private static boolean enableImageEdit = false;
    private static boolean enableDirectoryTree = true; // 目录树功能开关，默认关闭

    public static boolean isEnableSlideShow() {
        return enableSlideShow;
    }

    public static void setEnableSlideShow(boolean enable) {
        enableSlideShow = enable;
    }

    public static boolean isEnableImageEdit() {
        return enableImageEdit;
    }

    public static void setEnableImageEdit(boolean enable) {
        enableImageEdit = enable;
    }

    public static boolean isEnableDirectoryTree() {
        return enableDirectoryTree;
    }

    public static void setEnableDirectoryTree(boolean enable) {
        enableDirectoryTree = enable;
    }
}