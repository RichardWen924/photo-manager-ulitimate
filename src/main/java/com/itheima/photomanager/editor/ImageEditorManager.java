package com.itheima.photomanager.editor;

import com.itheima.photomanager.util.AppFeatureConfig;

public class ImageEditorManager {
    public void openEditor() {
        if (!AppFeatureConfig.isEnableImageEdit()) {
            System.out.println("图片编辑功能未启用！");
            return;
        }
        // 这里后续实现图片编辑逻辑
        System.out.println("打开图片编辑器...");
    }


}