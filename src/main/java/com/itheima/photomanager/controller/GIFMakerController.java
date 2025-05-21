package com.itheima.photomanager.controller;

import com.madgag.gif.fmsware.AnimatedGifEncoder;
import javafx.animation.Animation;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.util.Duration;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.ResourceBundle;

/**
 * GIF制作控制器类
 * 功能有制作GIF，保存GIF图像
 */

public class GIFMakerController{
    // FXML注入的控件
    @FXML private ListView<HBox> imageListView;          // 图片列表视图，用于显示已添加的图片
    @FXML private TextField delayField;                  // 帧延迟输入框，单位毫秒
    @FXML private Button saveGifButton;                  // 保存GIF按钮
    @FXML private ImageView gifPreview;                  // GIF预览区域
    @FXML private Button addImagesButton;                // 添加图片按钮
    @FXML private Button previewButton;                  // 预览GIF按钮
    @FXML private Button stopPreviewButton;              // 停止预览按钮

    // 程序状态变量
    private List<Image> selectedImages = new ArrayList<>();  // 存储用户选择的图片集合
    private Timeline previewTimeline;                       // 控制GIF预览的时间线动画
    private int currentPreviewIndex = 0;                    // 当前预览的图片索引

    /**
     * 初始化
     * @param images 初始选中列表
     */
    public void initialize(List<Image> images) {
        setupEventHandlers();
        for (Image image : images) {
            selectedImages.add(image);
            addImageToListView(image, image.getUrl());
        }
    }

    /**
     * 设置绑定
     */
    private void setupEventHandlers() {
        addImagesButton.setOnAction(e -> addImages());
        previewButton.setOnAction(e -> previewGif());
        stopPreviewButton.setOnAction(e -> stopPreview());
        saveGifButton.setOnAction(e -> saveGif());
    }

    /**
     * 添加选中图片用于制作GIF
     */
    private void addImages() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("选择图片");
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("图片文件", "*.png", "*.jpg", "*.jpeg", "*.gif")
        );
        List<File> files = fileChooser.showOpenMultipleDialog(null);
        if (files != null) {
            for (File file : files) {
                try {
                    Image image = new Image(file.toURI().toString());
                    selectedImages.add(image);
                    addImageToListView(image, file.getName());
                } catch (Exception e) {
                    showAlert("错误", "无法加载图片: " + file.getName());
                }
            }
        }
    }

    /**
     * 将选中的图片放入可观察视图中
     * @param image 放入可观察视图中
     * @param fileName 图像文件名
     */
    private void addImageToListView(Image image, String fileName) {
        ImageView imageView = new ImageView(image);
        imageView.setFitWidth(100);
        imageView.setPreserveRatio(true);

        Label nameLabel = new Label(fileName);
        Button removeButton = new Button("移除");

        HBox itemBox = new HBox(10, imageView, nameLabel, removeButton);
        itemBox.setAlignment(Pos.CENTER_LEFT);

        removeButton.setOnAction(e -> {
            int index = imageListView.getItems().indexOf(itemBox);
            if (index >= 0) {
                selectedImages.remove(index);
                imageListView.getItems().remove(index);
            }
        });

        imageListView.getItems().add(itemBox);
    }

    /**
     * 预览GIF
     */

    private void previewGif() {
        if (selectedImages.isEmpty()) {
            showAlert("警告", "请先添加至少一张图片");
            return;
        }
        try {
            int delay = Integer.parseInt(delayField.getText());
            if (delay <= 0) {
                showAlert("错误", "帧延迟必须大于0");
                return;
            }
            if (previewTimeline != null) {
                previewTimeline.stop();
            }
            currentPreviewIndex = 0;
            gifPreview.setImage(selectedImages.get(0));
            previewTimeline = new Timeline(
                    new KeyFrame(Duration.millis(delay), e -> {
                        currentPreviewIndex = (currentPreviewIndex + 1) % selectedImages.size();
                        gifPreview.setImage(selectedImages.get(currentPreviewIndex));
                    })
            );
            previewTimeline.setCycleCount(Animation.INDEFINITE);
            previewTimeline.play();
        } catch (NumberFormatException e) {
            showAlert("错误", "请输入有效的帧延迟数值");
        }
    }

    /**
     * 保存GIF到目录中
     */
    private void saveGif() {
        if (selectedImages.isEmpty()) {
            showAlert("警告", "请先添加至少一张图片");
            return;
        }
        try {
            int delay = Integer.parseInt(delayField.getText());
            if (delay <= 0) {
                showAlert("错误", "帧延迟必须大于0");
                return;
            }
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("保存GIF文件");
            fileChooser.getExtensionFilters().add(
                    new FileChooser.ExtensionFilter("GIF文件", "*.gif")
            );
            fileChooser.setInitialFileName(".gif");

            File outputFile = fileChooser.showSaveDialog(null);
            if (outputFile != null) {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();

                AnimatedGifEncoder encoder = new AnimatedGifEncoder();
                encoder.start(byteArrayOutputStream);
                encoder.setDelay(delay);

                for (Image image : selectedImages) {
                    BufferedImage bufferedImage = SwingFXUtils.fromFXImage(image, null);
                    encoder.addFrame(bufferedImage);
                }

                encoder.finish();

                byte[] gifData = byteArrayOutputStream.toByteArray();
                try (java.io.FileOutputStream fos = new java.io.FileOutputStream(outputFile)) {
                    fos.write(gifData);
                }

                displayGeneratedGif(gifData);
                showAlert("成功", "GIF文件已保存: " + outputFile.getAbsolutePath());
            }
        } catch (NumberFormatException e) {
            showAlert("错误", "请输入有效的帧延迟数值");
        } catch (IOException e) {
            showAlert("错误", "保存GIF文件时出错: " + e.getMessage());
        }
    }

    /**
     * 停止预览
     */
    private void stopPreview() {
        if (previewTimeline != null) {
            previewTimeline.stop();
        } else {
            showAlert("错误", "暂无预览");
        }
    }

    /**
     * 启动预览
     * @param gifData GIF的字节数组
     */
    private void displayGeneratedGif(byte[] gifData) {
        try {
            Image gifImage = new Image(new ByteArrayInputStream(gifData));
            gifPreview.setImage(gifImage);

            if (previewTimeline != null) {
                previewTimeline.stop();
            }
        } catch (Exception e) {
            showAlert("错误", "无法显示生成的GIF: " + e.getMessage());
        }
    }

    /**
     * 用于显示弹窗信息
     * @param title 弹窗标题
     * @param message 弹窗信息
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}