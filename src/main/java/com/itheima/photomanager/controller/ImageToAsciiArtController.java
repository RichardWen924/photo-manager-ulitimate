package com.itheima.photomanager.controller;

import javafx.fxml.FXML;
import javafx.scene.Group;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelReader;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.*;

/**
 * 字符画展示控制类
 * 1.打开图片
 * 2.将图片转为字符画
 * 3.修改字符画的宽度和高度
 * 4.保存字符画
 */
public class ImageToAsciiArtController {

    @FXML private TextArea asciiTextArea; // 用于显示生成的字符画的文本区域
    @FXML private ImageView imageView;    // 用于显示所选图片的图像视图
    @FXML private Label imageInfoLabel;   // 用于显示所选图片信息（如尺寸）的标签
    @FXML private Label statusLabel;      // 用于显示操作状态（如成功或错误信息）的标签
    @FXML private Button openButton;      // 用于打开图片文件的按钮
    @FXML private Button saveButton;      // 用于将生成的字符画保存为文本文件的按钮
    @FXML private Button changeButton;    // 用于更改字符画宽度和高度的按钮
    @FXML public HBox changeHBox;         // 包含更改图片宽度高度的水平布局容器
    @FXML private TextField widthField;   // 用于输入字符画期望宽度的文本框
    @FXML private TextField heightField;  // 用于输入字符画期望高度的文本框
    @FXML private ComboBox<String> charsetComboBox; // 用于选择生成字符画所用字符集的下拉框

    private Stage primaryStage; // JavaFX 应用的主舞台，用于显示文件选择对话框
    private Image currentImage; // 当前选中的图片
    private final String[] charsets = {
            "######$WMgac$uo?;!+=-,.    ", // 第一种字符集
            "@%#*+=-:. ", // 第二种字符集
            " .:-=+*#%@", // 第三种字符集
            " .'`^\",:;Il!i><~+_-?][}{1)(|\\/tfjrxnuvczXYUJCLQ0OZmwqpdbkhao*#MW&8%B@$" // 第四种字符集
    };

    @FXML
    public void initialize(Image image) {
        // 设置按钮事件
        openButton.setOnAction(e -> openImage());
        saveButton.setOnAction(e -> saveAsciiArt());
        changeButton.setOnAction(e -> changeImage());
            // 初始化字符集选择框
            charsetComboBox.getItems().addAll(
                    "默认字符集 (暗色背景)",
                    "简单字符集",
                    "反转字符集 (亮色背景)",
                    "详细字符集"
            );
        charsetComboBox.getSelectionModel().selectFirst();
        charsetComboBox.setOnAction(e -> convertImageToAscii());

        currentImage=image;
        imageView.setImage(currentImage);
        imageInfoLabel.setText("图片尺寸: " + (int) currentImage.getWidth() + "x" + (int) currentImage.getHeight());
        widthField.setText(String.valueOf((int) currentImage.getWidth()));
        heightField.setText(String.valueOf((int) currentImage.getHeight()));
        convertImageToAscii();
        statusLabel.setText("图片加载成功!");
    }


    /**
     * 打开图片
     */
    private void openImage() {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("图片文件", "*.png", "*.jpg", "*.jpeg" ,"*.gif")
        );

        File file = fileChooser.showOpenDialog(primaryStage);
        if (file != null) {
            try {
                currentImage=new Image(file.toURI().toString());
                imageView.setImage(currentImage);
                imageInfoLabel.setText("图片尺寸: " + (int) currentImage.getWidth() + "x" + (int) currentImage.getHeight());
                convertImageToAscii();
                statusLabel.setText("图片加载成功!");
            } catch (NumberFormatException e) {
                statusLabel.setText("错误: 请输入有效的宽度和高度!");
            } catch (Exception e) {
                statusLabel.setText("错误: 无法加载图片!");
                e.printStackTrace();
            }
        }
    }

    /**
     * 将图片转为字符画
     */

    private void convertImageToAscii() {
        if (currentImage == null) return;

        String charset = charsets[charsetComboBox.getSelectionModel().getSelectedIndex()];// 获取选择的字符集
        PixelReader pixelReader = currentImage.getPixelReader();// 获取像素读取器
        int width = (int) currentImage.getWidth();
        int height = (int) currentImage.getHeight();
        StringBuilder asciiBulider = new StringBuilder();
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                Color color = pixelReader.getColor(x, y);
                // 使用心理学亮度公式
                double brightness = (color.getRed() * 0.3 + color.getGreen() * 0.59 + color.getBlue() * 0.11);
                int index = (int) (brightness * (charset.length() - 1));
                char asciiChar = charset.charAt(index);
                asciiBulider.append(asciiChar);
            }
            asciiBulider.append("\n");
        }
        String asciiArt = asciiBulider.toString();
        asciiTextArea.setText(asciiArt);
    }

    /**
     * 改变字符画的宽度和高度
     */

    private void changeImage(){
        if(currentImage!= null){
            try{
                int width = Integer.parseInt(widthField.getText());
                int height = Integer.parseInt(heightField.getText());
                if(width==0 || height==0){
                    statusLabel.setText("错误: 输入值不能为0，请输入有效的宽度和高度!");
                    return;
                }
                currentImage = new Image(currentImage.getUrl(), width, height, true, true);
                convertImageToAscii();
                statusLabel.setText("字符画尺寸已调整!");
            } catch (NumberFormatException e) {
                statusLabel.setText("错误: 请输入有效的宽度和高度!");
            }
        }
        else{
            statusLabel.setText("错误: 没有可更改的图片!");
        }
    }

    /**
     * 保存字符画
     */
    private void saveAsciiArt() {
        if (asciiTextArea.getText().isEmpty()) {
            statusLabel.setText("错误: 没有可保存的ASCII字符画!");
            return;
        }

        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("文本文件", "*.txt")
        );
        fileChooser.setInitialFileName(".txt");

        File file = fileChooser.showSaveDialog(primaryStage);
        if (file != null) {
            try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
                writer.write(asciiTextArea.getText());
                statusLabel.setText("ASCII字符画已保存到: " + file.getName());
                showAlert(Alert.AlertType.INFORMATION, "保存成功", "图片已保存到:\n" + file.getAbsolutePath());
            } catch (IOException e) {
                statusLabel.setText("错误: 保存文件失败!");
                showAlert(Alert.AlertType.INFORMATION, "保存失败","有问题呀qaq！！");
                e.printStackTrace();
            }
        }
    }

    /**
     * 显示弹窗
     * @param type 类型
     * @param title 标题
     * @param message 信息
     */
    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

}