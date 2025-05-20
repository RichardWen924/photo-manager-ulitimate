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

public class ImageToAsciiArtController {

    @FXML private TextArea asciiTextArea;
    @FXML private ImageView imageView;
    @FXML private Label imageInfoLabel;
    @FXML private Label statusLabel;
    @FXML private Button openButton;
    @FXML private Button saveButton;
    @FXML private Button changeButton;
    @FXML public HBox changeHBox;
    @FXML private TextField widthField;
    @FXML private TextField heightField;
    @FXML private ComboBox<String> charsetComboBox;

    private Stage primaryStage;
    private Image currentImage;
    private final String[] charsets = {
            "######$WMgac$uo?;!+=-,.    ",
            "@%#*+=-:. ",
            " .:-=+*#%@",
            " .'`^\",:;Il!i><~+_-?][}{1)(|\\/tfjrxnuvczXYUJCLQ0OZmwqpdbkhao*#MW&8%B@$"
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
        convertImageToAscii();
        statusLabel.setText("图片加载成功!");
    }


    public void setPrimaryStage(Stage stage) {
        this.primaryStage = stage;
    }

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
            } catch (IOException e) {
                statusLabel.setText("错误: 保存文件失败!");
                e.printStackTrace();
            }
        }
    }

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
}