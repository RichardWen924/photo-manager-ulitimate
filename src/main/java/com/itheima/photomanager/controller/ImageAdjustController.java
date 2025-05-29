package com.itheima.photomanager.controller;


import javafx.embed.swing.SwingFXUtils;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.geometry.Bounds;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.image.*;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.transform.Shear;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.stage.Window;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.net.URL;
import java.util.ResourceBundle;

/**
 * 图片处理管理器类
 * 功能：处理图片的亮度，对比度，饱和度，色相，宽度，高度，旋转和倾斜等属性
 */

public class ImageAdjustController{
    @FXML private ImageView imageView; // 用于显示原始图片和调整后图片的图像视图
    @FXML private VBox adjustVBox; // 包含图片调整控件的垂直布局容器
    @FXML private Slider brightnessSlider, contrastSlider, saturationSlider, hueSlider; // 用于调整图片亮度、对比度、饱和度和色相的滑动条
    @FXML private TextField widthField, heightField, rotateField; // 用于输入图片宽度、高度和旋转角度的文本框
    @FXML private Label realWidthLabel, realHeightLabel; // 用于显示图片当前实时宽度和高度的标签
    @FXML private Slider rotateSlider, horizontalSlider, verticalSlider; // 用于调整图片旋转角度、水平倾斜和垂直倾斜的滑动条

    private Stage primaryStage; // JavaFX 应用的主舞台，用于显示文件选择对话框
    private Image originalImage; // 未经任何调整的原始图片
    private double originalWidth; // 原始图片的宽度
    private double originalHeight; // 原始图片的高度
    private ColorAdjust colorAdjust = new ColorAdjust(); // 用于修改图片颜色属性的颜色调整效果
    private final Shear shear = new Shear(); // 用于对图片应用水平和垂直倾斜效果的倾斜变换

    /**
     * 初始化
     * @param image 传入修改的照片
     */

    public void initialize(Image image) {
        originalImage = image;
        imageView.setImage(originalImage);
        imageView.setEffect(colorAdjust);
        imageView.setPreserveRatio(false);
        imageView.setSmooth(true);
        originalWidth = originalImage.getWidth();
        originalHeight = originalImage.getHeight();
        imageView.setFitWidth(originalWidth);
        imageView.setFitHeight(originalHeight);

        // 初始化颜色调节绑定
        brightnessSlider.valueProperty().addListener((obs, oldV, newV) -> colorAdjust.setBrightness(newV.doubleValue()));
        contrastSlider.valueProperty().addListener((obs, oldV, newV) -> colorAdjust.setContrast(newV.doubleValue()));
        saturationSlider.valueProperty().addListener((obs, oldV, newV) -> colorAdjust.setSaturation(newV.doubleValue()));
        hueSlider.valueProperty().addListener((obs, oldV, newV) -> colorAdjust.setHue(newV.doubleValue()));

        // 初始化尺寸逻辑
        widthField.setText(String.format("%.0f", originalWidth));
        heightField.setText(String.format("%.0f", originalHeight));
        realWidthLabel.setText("当前宽度:" + String.format("%.0f", originalWidth));
        realHeightLabel.setText("当前高度:" + String.format("%.0f", originalHeight));
        updateSizeListeners();

        // 初始化旋转逻辑
        rotateField.setText("0");
        rotateSlider.valueProperty().addListener((obs, oldV, newV) -> {
            try{
                double v = Double.parseDouble(rotateField.getText());
                imageView.setRotate(v);
                rotateField.setText(String.format("%.0f", newV.doubleValue()));
            }
            catch (Exception ignored){
                showAlert(Alert.AlertType.ERROR, "错误", "请输入有效的旋转角度值");
            }
        });
        rotateField.textProperty().addListener((obs, oldV, newV) -> {
            try {
                if(newV.equals("-"))
                    return;
                double v = Double.parseDouble(newV);
                imageView.setRotate(v);
                rotateSlider.setValue(v);
            } catch (Exception ignored) {
                showAlert(Alert.AlertType.ERROR, "错误", "请输入有效的旋转角度值");
            }
        });

        // 初始化倾斜逻辑
        shear.setPivotX(imageView.getBoundsInLocal().getWidth() / 2);
        shear.setPivotY(imageView.getBoundsInLocal().getHeight() / 2);
        imageView.getTransforms().add(shear);
        horizontalSlider.valueProperty().addListener((obs, oldV, newV) -> shear.setX(newV.doubleValue()));
        verticalSlider.valueProperty().addListener((obs, oldV, newV) -> shear.setY(newV.doubleValue()));
    }

    /**
     * 更改图片宽度和高度
     */
    private void updateSizeListeners() {
        widthField.textProperty().addListener((obs, oldV, newV) -> {
            try {
                double w = Double.parseDouble(newV);
                if(w==0){
                    showAlert(Alert.AlertType.ERROR, "错误", "请输入有效的宽度值");
                    realWidthLabel.setText("当前宽度:0" );
                    return;
                }
                imageView.setFitWidth(w);
                realWidthLabel.setText("当前宽度:" + String.format("%.0f", w));
            } catch (NumberFormatException ignored) {
                showAlert(Alert.AlertType.ERROR, "错误", "请输入有效的宽度值");
            }
        });
        heightField.textProperty().addListener((obs, oldV, newV) -> {
            try {
                double h = Double.parseDouble(newV);
                if(h==0){
                    showAlert(Alert.AlertType.ERROR, "错误", "请输入有效的高度值");
                    realHeightLabel.setText("当前高度:0");
                    return;
                }
                imageView.setFitHeight(h);
                realHeightLabel.setText("当前高度:" + String.format("%.0f", h));
            } catch (NumberFormatException ignored) {
                showAlert(Alert.AlertType.ERROR, "错误", "请输入有效的高度值");
            }
        });
    }

    /**
     * 保存图片
     */
    @FXML
    private void onSaveImage() {
        Bounds boundsInScene = imageView.localToScene(imageView.getBoundsInLocal());
        WritableImage writableImage = new WritableImage((int) boundsInScene.getWidth(), (int) boundsInScene.getHeight());
        SnapshotParameters params = new SnapshotParameters();
        params.setFill(getBackgroundColor());
        imageView.snapshot(params, writableImage);

        BufferedImage bufferedImage = SwingFXUtils.fromFXImage(writableImage, null);

        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().addAll(
                new FileChooser.ExtensionFilter("PNG 图片", "*.png")
        );

        Window window =imageView.getScene().getWindow();
        File file = fileChooser.showSaveDialog(window);
        if (file != null) {
            try {
                // 保存图片
                boolean result = ImageIO.write(bufferedImage, "png", file);
                if (result) {
                    showAlert(Alert.AlertType.INFORMATION, "保存成功", "图片已保存到:\n" + file.getAbsolutePath());
                } else {
                    showAlert(Alert.AlertType.ERROR, "保存失败", "不支持的图片格式：" + file.getName());
                }
            } catch (IOException e) {
                System.err.println("保存图片时出错：" + e.getMessage());
            }
        }
    }

    /**
     * 显示弹窗
     * @param type 类型
     * @param title 弹窗标题
     * @param message 弹窗信息
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * 分析图片背景颜色
     * @return 图片背景颜色的估计颜色
     */
    private Color getBackgroundColor() {
        WritableImage snapshot = imageView.snapshot(new SnapshotParameters(), null);
        PixelReader pixelReader = snapshot.getPixelReader();
        int width = (int) snapshot.getWidth();
        int height = (int) snapshot.getHeight();
        double redSum = 0, greenSum = 0, blueSum = 0;
        int count = 0;

        for (int x = 1; x < width - 1; x++) {
            for (int y : new int[]{1, height - 2}) {
                Color c = pixelReader.getColor(x, y);
                if (!c.equals(Color.WHITE)) {
                    redSum += c.getRed();
                    greenSum += c.getGreen();
                    blueSum += c.getBlue();
                    count++;
                }
            }
        }

        for (int y = 1; y < height - 1; y++) {
            for (int x : new int[]{1, width - 2}) {
                Color c = pixelReader.getColor(x, y);
                if (!c.equals(Color.WHITE)) {
                    redSum += c.getRed();
                    greenSum += c.getGreen();
                    blueSum += c.getBlue();
                    count++;
                }
            }
        }

        if (count > 0) {
            return Color.color(redSum / count, greenSum / count, blueSum / count);
        } else {
            return Color.WHITE;
        }
    }

}

