package com.itheima.photomanager.util;

import javafx.scene.layout.Background;
import javafx.scene.layout.BackgroundFill;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.paint.Paint;

import java.util.HashMap;
import java.util.Map;

/**
 * 背景设置工具类
 * 功能：提供背景颜色设置和切换功能
 */
public class BackgroundUtils {
    // 预定义的背景颜色
    private static final Map<String, Color> BACKGROUND_COLORS = new HashMap<>();
    static {
        BACKGROUND_COLORS.put("默认", Color.web("#f5f5f5"));
        BACKGROUND_COLORS.put("浅灰", Color.web("#e0e0e0"));
        BACKGROUND_COLORS.put("浅蓝", Color.web("#e3f2fd"));
        BACKGROUND_COLORS.put("浅绿", Color.web("#e8f5e9"));
        BACKGROUND_COLORS.put("浅粉", Color.web("#fce4ec"));
        BACKGROUND_COLORS.put("浅黄", Color.web("#fffde7"));
    }

    /**
     * 获取所有可用的背景颜色名称
     * @return 背景颜色名称列表
     */
    public static String[] getBackgroundColorNames() {
        return BACKGROUND_COLORS.keySet().toArray(new String[0]);
    }

    /**
     * 设置背景颜色
     * @param root 根节点
     * @param colorName 颜色名称
     */
    public static void setBackground(Region root, String colorName) {
        Color color = BACKGROUND_COLORS.get(colorName);
        if (color != null) {
            BackgroundFill fill = new BackgroundFill(color, null, null);
            root.setBackground(new Background(fill));
        }
    }

    /**
     * 获取当前背景颜色
     * @param root 根节点
     * @return 颜色名称，如果未找到则返回"默认"
     */
    public static String getCurrentBackground(Region root) {
        if (root.getBackground() != null && !root.getBackground().getFills().isEmpty()) {
            Paint fill = root.getBackground().getFills().get(0).getFill();
            for (Map.Entry<String, Color> entry : BACKGROUND_COLORS.entrySet()) {
                if (entry.getValue().equals(fill)) {
                    return entry.getKey();
                }
            }
        }
        return "默认";
    }
} 