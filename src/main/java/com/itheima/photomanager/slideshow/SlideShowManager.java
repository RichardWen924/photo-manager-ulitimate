package com.itheima.photomanager.slideshow;

import com.itheima.photomanager.util.AppFeatureConfig;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class SlideShowManager {
    private List<File> imageFiles;
    private int currentIndex = 0;
    private boolean isPlaying = false;

    public SlideShowManager() {
        this.imageFiles = new ArrayList<>();
    }

    /**
     * 加载图片列表
     * @param files 要显示的图片文件列表
     */
    public void loadImages(List<File> files) {
        this.imageFiles.clear();
        this.imageFiles.addAll(files);
        this.currentIndex = 0;
    }

    /**
     * 开始幻灯片播放
     */
    public void startSlideShow() {
        if (!AppFeatureConfig.isEnableSlideShow()) {
            System.out.println("幻灯片播放功能未启用！");
            return;
        }
        isPlaying = true;
        System.out.println("开始幻灯片播放...");
    }

    /**
     * 停止幻灯片播放
     */
    public void stopSlideShow() {
        isPlaying = false;
        System.out.println("停止幻灯片播放...");
    }

    /**
     * 移动到下一张图片
     */
    public void next() {
        if (hasNext()) {
            currentIndex++;
        }
    }

    /**
     * 移动到上一张图片
     */
    public void previous() {
        if (hasPrevious()) {
            currentIndex--;
        }
    }

    /**
     * 检查是否有下一张图片
     */
    public boolean hasNext() {
        return !imageFiles.isEmpty() && currentIndex < imageFiles.size() - 1;
    }

    /**
     * 检查是否有上一张图片
     */
    public boolean hasPrevious() {
        return !imageFiles.isEmpty() && currentIndex > 0;
    }

    /**
     * 获取当前图片
     */
    public File getCurrentImage() {
        if (imageFiles.isEmpty() || currentIndex < 0 || currentIndex >= imageFiles.size()) {
            return null;
        }
        return imageFiles.get(currentIndex);
    }

    /**
     * 获取当前图片索引
     */
    public int getCurrentIndex() {
        return currentIndex;
    }

    /**
     * 设置当前图片索引
     */
    public void setCurrentIndex(int index) {
        if (index >= 0 && index < imageFiles.size()) {
            this.currentIndex = index;
        }
    }

    /**
     * 获取图片总数
     */
    public int getImageCount() {
        return imageFiles.size();
    }

    /**
     * 判断是否在播放中
     */
    public boolean isPlaying() {
        return isPlaying;
    }
}