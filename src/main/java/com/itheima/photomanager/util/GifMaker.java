package com.itheima.photomanager.util;


import com.madgag.gif.fmsware.AnimatedGifEncoder;
import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.List;

/**
 * GIF制作工具类
 * 功能：提供GIF制作相关功能
 */
public class GifMaker {
    /**
     * 制作GIF
     * @param images 图片列表
     * @param delay 帧延迟（毫秒）
     * @param outputFile 输出文件
     * @return 是否成功
     */
    public static boolean makeGif(List<Image> images, int delay, File outputFile) {
        if (images == null || images.isEmpty() || outputFile == null) {
            return false;
        }

        try {
            // 创建临时字节数组输出流
            ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

            AnimatedGifEncoder encoder = new AnimatedGifEncoder();
            encoder.start(byteArrayOutputStream);
            encoder.setDelay(delay);

            // 转换并添加所有图片
            for (Image image : images) {
                BufferedImage bufferedImage = SwingFXUtils.fromFXImage(image, null);
                encoder.addFrame(bufferedImage);
            }

            encoder.finish();

            // 保存到文件
            byte[] gifData = byteArrayOutputStream.toByteArray();
            try (java.io.FileOutputStream fos = new java.io.FileOutputStream(outputFile)) {
                fos.write(gifData);
            }

            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    /**
     * 显示GIF制作对话框
     * @param stage 当前窗口
     * @param images 图片列表
     * @return 是否成功制作GIF
     */
    public static boolean showGifMakerDialog(Stage stage, List<Image> images) {
        if (images == null || images.isEmpty()) {
            return false;
        }

        // 创建文件选择器
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("保存GIF文件");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("GIF文件", "*.gif")
        );
        fileChooser.setInitialFileName("animation.gif");

        File outputFile = fileChooser.showSaveDialog(stage);
        if (outputFile == null) {
            return false;
        }

        // 创建输入对话框
        javafx.scene.control.TextInputDialog dialog = new javafx.scene.control.TextInputDialog("100");
        dialog.setTitle("GIF设置");
        dialog.setHeaderText("请输入帧延迟（毫秒）");
        dialog.setContentText("帧延迟:");

        return dialog.showAndWait().map(delayStr -> {
            try {
                int delay = Integer.parseInt(delayStr);
                if (delay <= 0) {
                    throw new NumberFormatException("帧延迟必须大于0");
                }
                return makeGif(images, delay, outputFile);
            } catch (NumberFormatException e) {
                javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.ERROR);
                alert.setTitle("错误");
                alert.setHeaderText("输入无效");
                alert.setContentText("请输入有效的帧延迟数值");
                alert.showAndWait();
                return false;
            }
        }).orElse(false);
    }
} 