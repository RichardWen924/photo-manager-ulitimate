package com.itheima.photomanager.controller;

import com.itheima.photomanager.slideshow.SlideShowManager;
import javafx.animation.PauseTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.File;
import java.net.URL;
import java.util.List;
import java.util.ResourceBundle;

/**
 * 幻灯片展示控制器类
 * 功能：实现图片幻灯片展示功能，包括：
 * 1. 全屏幻灯片播放
 * 2. 播放控制（播放、暂停、上一张、下一张）
 * 3. 放大缩小功能
 */
public class SlideShowController implements Initializable {

    @FXML private BorderPane slideShowRoot; // 根布局
    @FXML private ImageView imageView;      // 图片展示区域
    @FXML private HBox controlBar;          // 控制按钮区域
    @FXML private Button prevButton;        // 上一张按钮
    @FXML private Button nextButton;        // 下一张按钮
    @FXML private Button playButton;        // 播放按钮
    @FXML private Button pauseButton;       // 暂停按钮
    @FXML private Button zoomInButton;      // 放大按钮
    @FXML private Button zoomOutButton;     // 缩小按钮
    @FXML private Button rotateLeftButton;  // 逆时针旋转按钮
    @FXML private Button rotateRightButton; // 顺时针旋转按钮
    @FXML private Button exitButton;        // 退出按钮
    @FXML private Label infoLabel;          // 信息提示标签

    private SlideShowManager slideShowManager;
    private boolean isPlaying = false;
    private PauseTransition playTransition;
    private double zoomFactor = 1.0;
    private double rotationAngle = 0.0;

    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        slideShowManager = new SlideShowManager();

        // 设置图片适应窗口大小
        imageView.setPreserveRatio(true);
        imageView.fitWidthProperty().bind(slideShowRoot.widthProperty());
        imageView.fitHeightProperty().bind(slideShowRoot.heightProperty().subtract(controlBar.heightProperty()));

        // 初始化播放定时器
        playTransition = new PauseTransition(Duration.seconds(1.5));
        playTransition.setOnFinished(e -> {
            if (isPlaying) {
                showNextImage();
                playTransition.play();
            }
        });

        // 设置按钮事件
        setupButtonActions();

        // 鼠标滚轮缩放功能
        setupMouseWheelZoom();
    }


    private void setupButtonActions() {
        prevButton.setOnAction(e -> showPreviousImage());
        nextButton.setOnAction(e -> showNextImage());

        playButton.setOnAction(e -> {
            startSlideShow();
        });

        pauseButton.setOnAction(e -> {
            stopSlideShow();
        });

        zoomInButton.setOnAction(e -> {
            zoomFactor *= 1.2;
            applyZoom();
        });

        zoomOutButton.setOnAction(e -> {
            zoomFactor *= 0.8;
            applyZoom();
        });

        rotateLeftButton.setOnAction(e -> {
            rotationAngle -= 90;
            rotationAngle %= 360;
            applyRotation();
        });

        rotateRightButton.setOnAction(e -> {
            rotationAngle += 90;
            rotationAngle %= 360;
            applyRotation();
        });

        exitButton.setOnAction(e -> {
            stopSlideShow();
            ((Stage) slideShowRoot.getScene().getWindow()).close();
        });
    }

    /**
     * 设置鼠标滚轮缩放功能
     */
    private void setupMouseWheelZoom() {
        slideShowRoot.setOnScroll(event -> {
            if (event.isControlDown()) {
                // 控制缩放速度的系数
                double zoomFactor = 0.05;

                if (event.getDeltaY() > 0) {
                    // 向上滚动，放大图片
                    this.zoomFactor *= (1 + zoomFactor);
                } else if (event.getDeltaY() < 0) {
                    // 向下滚动，缩小图片
                    this.zoomFactor *= (1 - zoomFactor);
                }
                // 限制缩放范围
                this.zoomFactor = Math.max(0.1, Math.min(this.zoomFactor, 10.0));

                applyZoom();
                event.consume();
            }
        });
    }

    /**
     * 初始化幻灯片播放，加载指定目录的图片
     * @param imageFiles 图片文件列表
     * @param startIndex 开始播放的图片索引
     */
    public void initSlideShow(List<File> imageFiles, int startIndex) {
        slideShowManager.loadImages(imageFiles);
        slideShowManager.setCurrentIndex(startIndex);
        displayCurrentImage();

        // 设置键盘事件监听器
        Platform.runLater(() -> {
            Scene scene = slideShowRoot.getScene();
            if (scene != null) {
                scene.addEventFilter(KeyEvent.KEY_PRESSED, event -> {
                    switch (event.getCode()) {
                        case LEFT:
                            prevButton.fire();
                            event.consume();
                            break;
                        case RIGHT:
                            nextButton.fire();
                            event.consume();
                            break;
                        case SPACE:
                            if (isPlaying) {
                                pauseButton.fire();
                            } else {
                                playButton.fire();
                            }
                            event.consume();
                            break;
                        case ESCAPE:
                            exitButton.fire();
                            event.consume();
                            break;
                    }
                });
            }
        });
    }

    private void showPreviousImage() {
        if (slideShowManager.hasPrevious()) {
            slideShowManager.previous();
            displayCurrentImage();
        } else {
            showInfo("已经是第一张图片");
        }
    }

    private void showNextImage() {
        if (slideShowManager.hasNext()) {
            slideShowManager.next();
            displayCurrentImage();
        } else {
            showInfo("已经是最后一张图片");
            stopSlideShow();
        }
    }

    private void displayCurrentImage() {
        File currentImage = slideShowManager.getCurrentImage();
        if (currentImage != null) {
            Image image = new Image(currentImage.toURI().toString());
            imageView.setImage(image);
            zoomFactor = 1.0;
            applyZoom();
            rotationAngle = 0.0;
            applyRotation();

            showInfo("正在显示: " + currentImage.getName() +
                    " (" + (slideShowManager.getCurrentIndex() + 1) + "/" +
                    slideShowManager.getImageCount() + ")");
        }
    }

    private void startSlideShow() {
        if (!isPlaying) {
            isPlaying = true;
            slideShowManager.startSlideShow();
            playButton.setDisable(true);
            pauseButton.setDisable(false);
            showInfo("开始幻灯片播放");
            playTransition.play();
        }
    }

    private void stopSlideShow() {
        if (isPlaying) {
            isPlaying = false;
            slideShowManager.stopSlideShow();
            playButton.setDisable(false);
            pauseButton.setDisable(true);
            playTransition.stop();
            showInfo("暂停幻灯片播放");
        }
    }

    private void applyZoom() {
        if (imageView.getImage() == null) return;

        imageView.setScaleX(zoomFactor);
        imageView.setScaleY(zoomFactor);

        showInfo("缩放比例: " + String.format("%.1f", zoomFactor * 100) + "%");
    }

    private void applyRotation() {
        if (imageView.getImage() == null) return;

        imageView.setRotate(rotationAngle);
        int displayAngle = (int) rotationAngle;
        showInfo("旋转角度: " + displayAngle+ "°");
    }

    private void showInfo(String message) {
        infoLabel.setText(message);
    }
}