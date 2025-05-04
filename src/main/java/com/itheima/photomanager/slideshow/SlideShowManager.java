package com.itheima.photomanager.slideshow;

import com.itheima.photomanager.util.AppFeatureConfig;

public class SlideShowManager {
    public void startSlideShow() {
        if (!AppFeatureConfig.isEnableSlideShow()) {
            System.out.println("幻灯片播放功能未启用！");
            return;
        }
        // 这里后续实现幻灯片播放逻辑
        System.out.println("开始幻灯片播放...");
    }

    public void stopSlideShow() {
        // 这里后续实现停止播放逻辑
        System.out.println("停止幻灯片播放...");
    }
}