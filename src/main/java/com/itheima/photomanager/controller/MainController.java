package com.itheima.photomanager.controller;

/**
 * 图片管理器主控制器类
 * 功能：实现图片管理器的所有核心功能，包括：
 * 1. 文件夹选择与浏览
 * 2. 图片显示与预览
 * 3. 图片选择与操作（复制、删除、重命名等）
 * 4. 图片信息显示
 * 5. 文件操作进度显示
 * 6. 背景切换功能
 * 7. 图片编辑功能（待实现）
 * 8. GIF制作功能
 * 9. 幻灯片展示功能
 * 10. 制作字符画功能
 * 11. 图像处理功能
 */

import com.itheima.photomanager.util.ImageUtils;
import com.itheima.photomanager.util.BackgroundUtils;
import com.itheima.photomanager.util.DirectoryTreeManager;
import com.itheima.photomanager.util.SortType;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.*;
import javafx.scene.image.ImageView;
import javafx.scene.image.Image;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.BorderPane;
import javafx.stage.DirectoryChooser;
import com.itheima.photomanager.util.FilterManager;
import com.itheima.photomanager.util.GifMaker;
import javafx.stage.Stage;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.*;
import java.util.stream.Collectors;

public class MainController {
    // FXML注入的控件
    @FXML private Button refreshButton;           // 刷新按钮
    @FXML private Button selectFolderButton;      // 选择文件夹按钮
    @FXML private Button changeBackgroundButton;  // 背景切换按钮
    @FXML private Button makeGifButton;          // GIF制作按钮
    @FXML private Button sortButton;              // 排序按钮
    @FXML private Button filterButton;
    @FXML private FlowPane imageFlowPane;         // 图片流式布局面板
    @FXML private Label currentDirLabel;          // 当前目录标签
    @FXML private Label imageCountLabel;          // 图片数量标签
    @FXML private Label infoLabel;                // 信息提示标签
    @FXML private Label photoNameLabel;           // 照片名称标签
    @FXML private Label photoSizeLabel;           // 照片大小标签
    @FXML private Label photoFormatLabel;         // 照片格式标签
    @FXML private Label photoTimeLabel;           // 照片时间标签
    @FXML private BorderPane root;                 // 根布局面板
    @FXML private TreeView<File> directoryTreeView; // 目录树视图
    @FXML private Button slideShowButton;           // 幻灯片播放按钮
    @FXML private Button makeImageToAsciiArtButton;//ASCII字符画制作按钮
    @FXML private Button startImageAdjustButton;//启动图像基本处理按钮

    // 成员变量
    private File currentDir;                      // 当前选中的目录
    private List<File> currentImages = new ArrayList<>();             // 当前目录下的图片列表
    private List<File> selectedImages = new ArrayList<>();           // 选中的图片列表（保持选中顺序）
    private List<File> clipboard = new ArrayList<>();                 // 剪贴板，用于复制粘贴操作
    private DirectoryTreeManager directoryTreeManager;               // 目录树管理器
    private FilterManager filterManager;
    private List<File> currentImageFiles = new ArrayList<>();

    /**
     * 初始化方法
     * 用途：初始化界面控件和事件处理
     */
    @FXML
    public void initialize() {
        // 初始化成员变量
        currentImages = new ArrayList<>();
        selectedImages = new ArrayList<>();
        clipboard = new ArrayList<>();

        // 初始化目录树管理器
        directoryTreeManager = new DirectoryTreeManager(directoryTreeView);
        
        // 设置目录选择监听器
        directoryTreeManager.setOnDirectorySelected((observable, oldValue, newValue) -> {
            if (newValue != null && newValue.getValue().isDirectory()) {
                currentDir = newValue.getValue();
                showImages(currentDir);
            }
        });

        // 加载目录树
        directoryTreeManager.loadDirectoryTree();

        // 设置刷新按钮的点击事件
        refreshButton.setOnAction(e -> refreshCurrentDirectory());
        
        // 设置选择文件夹按钮的点击事件
        selectFolderButton.setOnAction(e -> selectFolder());

        // 设置背景切换按钮的点击事件
        changeBackgroundButton.setOnAction(e -> showBackgroundDialog());

        // 设置GIF制作按钮的点击事件
        makeGifButton.setOnAction(e -> makeGif());

        // 设置幻灯片播放按钮的点击事件
        slideShowButton.setOnAction(e -> startSlideShow());

        //设置制作字符画按钮的点击事件
        makeImageToAsciiArtButton.setOnAction(e -> makeImageToAsciiArt());

        //设置启动图像处理的点击事件
        startImageAdjustButton.setOnAction(e -> startImageAdjust());

        // 设置排序按钮的点击事件
        sortButton.setOnAction(e -> {
            ContextMenu sortMenu = new ContextMenu();
            MenuItem sizeAsc = new MenuItem("按大小升序");
            MenuItem sizeDesc = new MenuItem("按大小降序");
            MenuItem nameAsc = new MenuItem("按名称升序");
            MenuItem nameDesc = new MenuItem("按名称降序");
            MenuItem timeAsc = new MenuItem("按时间升序");
            MenuItem timeDesc = new MenuItem("按时间降序");
            
            sortMenu.getItems().addAll(sizeAsc, sizeDesc, nameAsc, nameDesc, timeAsc, timeDesc);
            
            // 设置排序菜单项点击事件
            sizeAsc.setOnAction(event -> {
                directoryTreeManager.getSortManager().setSortType(SortType.SIZE_ASC);
                refreshCurrentDirectory();
            });
            sizeDesc.setOnAction(event -> {
                directoryTreeManager.getSortManager().setSortType(SortType.SIZE_DESC);
                refreshCurrentDirectory();
            });
            nameAsc.setOnAction(event -> {
                directoryTreeManager.getSortManager().setSortType(SortType.NAME_ASC);
                refreshCurrentDirectory();
            });
            nameDesc.setOnAction(event -> {
                directoryTreeManager.getSortManager().setSortType(SortType.NAME_DESC);
                refreshCurrentDirectory();
            });
            timeAsc.setOnAction(event -> {
                directoryTreeManager.getSortManager().setSortType(SortType.TIME_ASC);
                refreshCurrentDirectory();
            });
            timeDesc.setOnAction(event -> {
                directoryTreeManager.getSortManager().setSortType(SortType.TIME_DESC);
                refreshCurrentDirectory();
            });

            double x = sortButton.localToScreen(sortButton.getBoundsInLocal()).getMinX();
            double y = sortButton.localToScreen(sortButton.getBoundsInLocal()).getMaxY();
            sortMenu.show(sortButton, x, y);
        });

        // 空白区点击取消选中
        imageFlowPane.setOnMouseClicked(e -> {
            if (e.getTarget() == imageFlowPane) {
                clearSelection();
            }
        });

        // 添加键盘快捷键支持
        imageFlowPane.setOnKeyPressed(e -> {
            if (e.isControlDown()) {
                if (e.getCode() == KeyCode.C) {
                    // Ctrl+C 复制
                    if (!selectedImages.isEmpty()) {
                        clipboard.clear();
                        clipboard.addAll(selectedImages);
                        infoLabel.setText("已复制 " + clipboard.size() + " 张图片");
                    }
                } else if (e.getCode() == KeyCode.V) {
                    // Ctrl+V 粘贴
                    if (!clipboard.isEmpty() && currentDir != null) {
                        copyFiles(clipboard, currentDir);
                    }
                } else if (e.getCode() == KeyCode.A) {
                    // Ctrl+A 全选
                    if (!currentImages.isEmpty()) {
                        clearSelection();
                        for (File imgFile : currentImages) {
                            for (var node : imageFlowPane.getChildren()) {
                                if (node instanceof VBox && imgFile.equals(node.getUserData())) {
                                    selectImage(imgFile, (VBox) node);
                                    break;
                                }
                            }
                        }
                        infoLabel.setText("已全选 " + currentImages.size() + " 张图片");
                    }
                }
            }
        });

        // 等待场景创建完成后再添加场景级别的键盘事件
        Platform.runLater(() -> {
            Scene scene = imageFlowPane.getScene();
            if (scene != null) {
                scene.setOnKeyPressed(e -> {
                    if (e.isControlDown()) {
                        if (e.getCode() == KeyCode.C) {
                            // Ctrl+C 复制
                            if (!selectedImages.isEmpty()) {
                                clipboard.clear();
                                clipboard.addAll(selectedImages);
                                infoLabel.setText("已复制 " + clipboard.size() + " 张图片");
                            }
                        } else if (e.getCode() == KeyCode.V) {
                            // Ctrl+V 粘贴
                            if (!clipboard.isEmpty() && currentDir != null) {
                                copyFiles(clipboard, currentDir);
                            }
                        } else if (e.getCode() == KeyCode.A) {
                            // Ctrl+A 全选
                            if (!currentImages.isEmpty()) {
                                clearSelection();
                                for (File imgFile : currentImages) {
                                    for (var node : imageFlowPane.getChildren()) {
                                        if (node instanceof VBox && imgFile.equals(node.getUserData())) {
                                            selectImage(imgFile, (VBox) node);
                                            break;
                                        }
                                    }
                                }
                                infoLabel.setText("已全选 " + currentImages.size() + " 张图片");
                            }
                        }
                    }
                });
            }
        });

        // 初始化筛选管理器
        filterManager = new FilterManager();
        
        // 设置筛选按钮的点击事件
        filterButton.setOnAction(e -> {
            ContextMenu filterMenu = new ContextMenu();
            String[] types = filterManager.getSupportedTypes();
            
            for (String type : types) {
                CheckMenuItem item = new CheckMenuItem(type.toUpperCase());
                item.setSelected(filterManager.getSelectedTypes().contains(type.toLowerCase()));
                item.setOnAction(event -> {
                    filterManager.toggleType(type);
                    refreshCurrentDirectory();
                });
                filterMenu.getItems().add(item);
            }
            
            double x = filterButton.localToScreen(filterButton.getBoundsInLocal()).getMinX();
            double y = filterButton.localToScreen(filterButton.getBoundsInLocal()).getMaxY();
            filterMenu.show(filterButton, x, y);
        });
    }


    /**
     * 刷新当前目录
     * 用途：重新加载并显示当前目录下的图片
     */
    private void refreshCurrentDirectory() {
        if (currentDir != null) {
            showImages(currentDir);
            infoLabel.setText("已刷新当前目录");
        } else {
            infoLabel.setText("请先选择文件夹");
        }
    }

    /**
     * 选择文件夹
     * 用途：打开文件夹选择对话框，并显示选中文件夹中的图片
     */
    private void selectFolder() {
        DirectoryChooser directoryChooser = new DirectoryChooser();
        directoryChooser.setTitle("选择图片文件夹");
        if (currentDir != null) {
            directoryChooser.setInitialDirectory(currentDir);
        }
        File selectedDirectory = directoryChooser.showDialog(selectFolderButton.getScene().getWindow());
        if (selectedDirectory != null) {
            currentDir = selectedDirectory;
            showImages(currentDir);
            }
    }

    /**
     * 显示图片缩略图
     * 用途：在界面中显示指定目录下的所有图片缩略图
     * @param dir 要显示的目录
     */
    private void showImages(File dir) {
        // 清空当前显示
        imageFlowPane.getChildren().clear();
        currentImages = ImageUtils.getImageFiles(dir);
        
        // 应用筛选
        currentImages = filterManager.filterFiles(currentImages);
        
        // 按当前排序方式排序
        currentImages = directoryTreeManager.getSortManager().sortFiles(currentImages);
        
        currentDirLabel.setText(dir.getAbsolutePath());
        imageCountLabel.setText(String.valueOf(currentImages.size()));
        infoLabel.setText("共 " + currentImages.size() + " 张图片，大小 " + formatSize(ImageUtils.getTotalSize(currentImages)));
        selectedImages.clear();

        // 设置 FlowPane 为左对齐
        imageFlowPane.setAlignment(javafx.geometry.Pos.TOP_LEFT);

        // 创建加载任务
        Task<Void> loadTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                int total = currentImages.size();
                for (int i = 0; i < total; i++) {
                    if (isCancelled()) {
                        break;
                    }
                    final int current = i + 1;
                    final File imgFile = currentImages.get(i);
                    
                    // 更新进度
                    Platform.runLater(() -> {
                        infoLabel.setText("正在加载: " + imgFile.getName() + " (" + current + "/" + total + ")");
                    });

                    try {
                        // 创建缩略图
                        Image thumb = ImageUtils.createThumbnail(imgFile, 160, 120);
                        
                        // 在UI线程中更新界面
                        Platform.runLater(() -> {
                            ImageView iv = new ImageView(thumb);
                            iv.setFitWidth(160);
                            iv.setFitHeight(120);
                            iv.setPreserveRatio(true);
                            iv.setSmooth(true);
                            iv.setCache(true);

                            // 设置图片双击事件
                            handleImageViewClicked(iv, imgFile);

                            Label nameLabel = new Label(imgFile.getName());
                            nameLabel.setMaxWidth(160);
                            nameLabel.setWrapText(true);
                            nameLabel.setStyle("-fx-text-fill: #333; -fx-font-size: 12px; -fx-alignment: center;");
                            
                            VBox vbox = new VBox(5, iv, nameLabel);
                            vbox.setPrefWidth(180);
                            vbox.setPrefHeight(180);
                            vbox.setAlignment(javafx.geometry.Pos.CENTER);
                            vbox.setStyle("-fx-padding: 10; -fx-background-color: white; -fx-background-radius: 5; -fx-border-color: #e0e0e0; -fx-border-radius: 5; -fx-border-width: 1;");
                            vbox.setUserData(imgFile);

                            // 添加悬停效果
                            vbox.setOnMouseEntered(e -> {
                                vbox.setStyle("-fx-padding: 10; -fx-background-color: #f5f5f5; -fx-background-radius: 5; -fx-border-color: #2196f3; -fx-border-radius: 5; -fx-border-width: 1;");
                                showPhotoInfo(imgFile);
                            });
                            
                            vbox.setOnMouseExited(e -> {
                                if (!selectedImages.contains(imgFile)) {
                                    vbox.setStyle("-fx-padding: 10; -fx-background-color: white; -fx-background-radius: 5; -fx-border-color: #e0e0e0; -fx-border-radius: 5; -fx-border-width: 1;");
                                }
                                clearPhotoInfo();
                            });

            // 单选/多选
            vbox.setOnMouseClicked(e -> {
                if (e.getButton() == MouseButton.PRIMARY) {
                    if (e.isControlDown()) {
                        toggleSelection(imgFile, vbox);
                    } else {
                        clearSelection();
                        selectImage(imgFile, vbox);
                    }
                }
            });

            // 右键菜单
            vbox.setOnContextMenuRequested(e -> {
                if (!selectedImages.contains(imgFile)) {
                    clearSelection();
                    selectImage(imgFile, vbox);
                }
                showContextMenu(vbox, imgFile, e.getScreenX(), e.getScreenY());
            });

            imageFlowPane.getChildren().add(vbox);
                        });
                    } catch (Exception e) {
                        // 记录错误但继续加载其他图片
                        System.err.println("加载图片失败: " + imgFile.getName() + ", 错误: " + e.getMessage());
                        Platform.runLater(() -> {
                            Label errorLabel = new Label("加载失败: " + imgFile.getName());
                            errorLabel.setStyle("-fx-text-fill: red; -fx-font-size: 12px;");
                            VBox errorBox = new VBox(errorLabel);
                            errorBox.setPrefWidth(180);
                            errorBox.setPrefHeight(180);
                            errorBox.setAlignment(javafx.geometry.Pos.CENTER);
                            imageFlowPane.getChildren().add(errorBox);
                        });
                    }
                }
                return null;
            }
        };

        // 启动任务
        new Thread(loadTask).start();
    }

    /**
     * 选中图片
     * 用途：将指定图片添加到选中集合，并更新显示样式
     * @param imgFile 要选中的图片文件
     * @param vbox 图片的显示容器
     */
    private void selectImage(File imgFile, VBox vbox) {
        if (!selectedImages.contains(imgFile)) {
            selectedImages.add(imgFile);
        }
        vbox.setStyle("-fx-padding: 10; -fx-background-color: #e3f2fd; -fx-background-radius: 5; -fx-border-color: #2196f3; -fx-border-radius: 5; -fx-border-width: 2;");
        updateInfo();
    }

    /**
     * 取消选中
     * 用途：清空所有选中的图片，并重置显示样式
     */
    private void clearSelection() {
        selectedImages.clear();
        for (var node : imageFlowPane.getChildren()) {
            if (node instanceof VBox) {
                node.setStyle("-fx-padding: 10; -fx-background-color: white; -fx-background-radius: 5; -fx-border-color: #e0e0e0; -fx-border-radius: 5; -fx-border-width: 1;");
            }
        }
        updateInfo();
    }

    /**
     * 切换选中状态
     * 用途：切换指定图片的选中状态
     * @param imgFile 要切换的图片文件
     * @param vbox 图片的显示容器
     */
    private void toggleSelection(File imgFile, VBox vbox) {
        if (selectedImages.contains(imgFile)) {
            selectedImages.remove(imgFile);
            vbox.setStyle("-fx-padding: 10; -fx-background-color: white; -fx-background-radius: 5; -fx-border-color: #e0e0e0; -fx-border-radius: 5; -fx-border-width: 1;");
        } else {
            selectedImages.add(imgFile);
            vbox.setStyle("-fx-padding: 10; -fx-background-color: #e3f2fd; -fx-background-radius: 5; -fx-border-color: #2196f3; -fx-border-radius: 5; -fx-border-width: 2;");
        }
        updateInfo();
    }

    /**
     * 更新提示信息
     * 用途：更新状态栏的提示信息
     */
    private void updateInfo() {
        infoLabel.setText("已选中 " + selectedImages.size() + " 张图片");
    }

    /**
     * 复制文件
     * 用途：将指定文件复制到目标目录
     * @param files 要复制的文件列表
     * @param targetDir 目标目录
     */
    private void copyFiles(List<File> files, File targetDir) {
        if (files.isEmpty() || targetDir == null) return;

        // 创建进度对话框
        Dialog<ButtonType> progressDialog = new Dialog<>();
        progressDialog.setTitle("复制文件");
        progressDialog.setHeaderText("正在复制文件...");
        progressDialog.getDialogPane().getButtonTypes().add(ButtonType.CANCEL);

        // 创建进度条
        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(300);
        Label progressLabel = new Label("准备复制...");
        VBox content = new VBox(10, progressBar, progressLabel);
        content.setStyle("-fx-padding: 20;");
        progressDialog.getDialogPane().setContent(content);

        // 创建复制任务
        Task<Void> copyTask = new Task<>() {
            @Override
            protected Void call() throws Exception {
                int total = files.size();
                for (int i = 0; i < total; i++) {
                    if (isCancelled()) {
                        break;
                    }
                    File sourceFile = files.get(i);
                    File targetFile = new File(targetDir, sourceFile.getName());
                    
                    // 如果目标文件已存在，添加序号
                    int counter = 1;
                    String name = sourceFile.getName();
                    String ext = "";
                    int dotIndex = name.lastIndexOf('.');
                    if (dotIndex > 0) {
                        ext = name.substring(dotIndex);
                        name = name.substring(0, dotIndex);
                    }
                    while (targetFile.exists()) {
                        targetFile = new File(targetDir, name + "(" + counter + ")" + ext);
                        counter++;
                    }

                    // 更新进度
                    final int current = i + 1;
                    final String fileName = sourceFile.getName();
                    Platform.runLater(() -> {
                        progressBar.setProgress((double) current / total);
                        progressLabel.setText("正在复制: " + fileName + " (" + current + "/" + total + ")");
                    });

                    // 复制文件
                    try {
                        Files.copy(sourceFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                    } catch (IOException e) {
                        Platform.runLater(() -> {
                            Alert alert = new Alert(Alert.AlertType.ERROR);
                            alert.setTitle("复制失败");
                            alert.setHeaderText("复制文件时出错");
                            alert.setContentText("文件: " + fileName + "\n错误: " + e.getMessage());
                            alert.showAndWait();
                        });
                    }
                }
                return null;
            }
        };

        // 设置取消按钮的处理
        Button cancelButton = (Button) progressDialog.getDialogPane().lookupButton(ButtonType.CANCEL);
        cancelButton.setOnAction(e -> {
            copyTask.cancel();
            progressDialog.close();
        });

        // 任务完成后的处理
        copyTask.setOnSucceeded(e -> {
            progressDialog.close();
            // 在后台线程中刷新显示
            Task<Void> refreshTask = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    Platform.runLater(() -> {
                        showImages(currentDir);
                        infoLabel.setText("复制完成");
                    });
                    return null;
                }
            };
            new Thread(refreshTask).start();
        });

        // 启动任务
        new Thread(copyTask).start();
        progressDialog.showAndWait();
    }

    /**
     * 显示右键菜单
     * 用途：在指定位置显示图片的右键操作菜单
     * @param vbox 图片的显示容器
     * @param imgFile 当前图片文件
     * @param x 菜单显示的X坐标
     * @param y 菜单显示的Y坐标
     */
    private void showContextMenu(VBox vbox, File imgFile, double x, double y) {
        ContextMenu menu = new ContextMenu();
        MenuItem deleteItem = new MenuItem("删除");
        MenuItem copyItem = new MenuItem("复制 (Ctrl+C)");
        MenuItem pasteItem = new MenuItem("粘贴 (Ctrl+V)");
        MenuItem renameItem = new MenuItem("重命名");
        MenuItem saveAsItem = new MenuItem("另存为...");
        MenuItem makeAsciiArtItem = new MenuItem("制作字符画");
        MenuItem imageAdjustItem = new MenuItem("图像处理");
        MenuItem makeGifItem = new MenuItem("制作GIF");
        menu.getItems().addAll(deleteItem, copyItem, pasteItem, renameItem, saveAsItem, makeAsciiArtItem, imageAdjustItem, makeGifItem);

        // 设置粘贴菜单项的状态
        pasteItem.setDisable(clipboard.isEmpty() || currentDir == null);

        deleteItem.setOnAction(e -> {
            if (confirm("确定要删除选中的图片吗？")) {
                ImageUtils.deleteFiles(new ArrayList<>(selectedImages));
                showImages(currentDir);
            }
        });

        copyItem.setOnAction(e -> {
            clipboard.clear();
            clipboard.addAll(selectedImages);
            infoLabel.setText("已复制 " + clipboard.size() + " 张图片");
        });

        pasteItem.setOnAction(e -> {
            copyFiles(clipboard, currentDir);
        });

        renameItem.setOnAction(e -> {
            if (selectedImages.size() == 1) {
                File file = selectedImages.iterator().next();
                TextInputDialog dialog = new TextInputDialog(file.getName().substring(0, file.getName().lastIndexOf('.')));
                dialog.setTitle("重命名");
                dialog.setHeaderText("请输入新文件名（不含扩展名）");
                dialog.showAndWait().ifPresent(newName -> {
                    ImageUtils.renameFile(file, newName);
                    showImages(currentDir);
                });
            } else if (selectedImages.size() > 1) {
                showBatchRenameDialog();
            }
        });

        saveAsItem.setOnAction(e -> {
            if (!selectedImages.isEmpty()) {
                saveAsFiles(new ArrayList<>(selectedImages));
            }
        });

        makeAsciiArtItem.setOnAction(e -> {
            if (selectedImages.size() == 1) {
                makeImageToAsciiArt();
            } else {
                infoLabel.setText("请选择一张图片制作字符画");
            }
        });

        imageAdjustItem.setOnAction(e -> {
            if (selectedImages.size() == 1) {
                startImageAdjust();
            } else {
                infoLabel.setText("请选择一张图片进行图像处理");
            }
        });

        makeGifItem.setOnAction(e -> {
            if (selectedImages.size() >= 2) {
                makeGif();
            } else {
                infoLabel.setText("请至少选择两张图片制作GIF");
            }
        });

        menu.show(vbox, x, y);
    }

    /**
     * 显示批量重命名对话框
     * 用途：显示批量重命名图片的对话框
     */
    private void showBatchRenameDialog() {
        Dialog<Map<String, String>> dialog = new Dialog<>();
        dialog.setTitle("批量重命名");
        dialog.setHeaderText("请输入批量重命名参数");

        Label prefixLabel = new Label("前缀：");
        TextField prefixField = new TextField("NewName");
        Label startLabel = new Label("起始编号：");
        TextField startField = new TextField("1");
        Label lenLabel = new Label("编号位数：");
        TextField lenField = new TextField("4");

        GridPane grid = new GridPane();
        grid.setHgap(10);
        grid.setVgap(10);
        grid.add(prefixLabel, 0, 0);
        grid.add(prefixField, 1, 0);
        grid.add(startLabel, 0, 1);
        grid.add(startField, 1, 1);
        grid.add(lenLabel, 0, 2);
        grid.add(lenField, 1, 2);

        dialog.getDialogPane().setContent(grid);
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Map<String, String> map = new HashMap<>();
                map.put("prefix", prefixField.getText());
                map.put("start", startField.getText());
                map.put("len", lenField.getText());
                return map;
            }
            return null;
        });

        dialog.showAndWait().ifPresent(map -> {
            String prefix = map.get("prefix");
            int start = Integer.parseInt(map.get("start"));
            int len = Integer.parseInt(map.get("len"));
            ImageUtils.renameFiles(new ArrayList<>(selectedImages), prefix, start, len);
            showImages(currentDir);
        });
    }

    /**
     * 确认对话框
     * 用途：显示确认对话框并获取用户选择
     * @param msg 确认消息
     * @return 用户是否确认
     */
    private boolean confirm(String msg) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("确认删除");
        alert.setHeaderText("确认要删除选中的图片吗？");
        alert.setContentText(msg);

        // 创建自定义按钮
        ButtonType deleteButton = new ButtonType("删除", ButtonBar.ButtonData.OK_DONE);
        ButtonType cancelButton = new ButtonType("算了", ButtonBar.ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(deleteButton, cancelButton);

        // 设置按钮样式
        alert.getDialogPane().lookupButton(deleteButton).setStyle("-fx-background-color: #f44336; -fx-text-fill: white;");
        alert.getDialogPane().lookupButton(cancelButton).setStyle("-fx-background-color: #2196f3; -fx-text-fill: white;");

        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == deleteButton;
    }

    /**
     * 文件大小格式化
     * 用途：将文件大小转换为易读的格式
     * @param size 文件大小（字节）
     * @return 格式化后的文件大小字符串
     */
    private String formatSize(long size) {
        if (size < 1024) return size + " B";
        if (size < 1024 * 1024) return String.format("%.2f KB", size / 1024.0);
        return String.format("%.2f MB", size / 1024.0 / 1024.0);
    }

    /**
     * 显示照片信息
     * 用途：在信息面板中显示指定图片的详细信息
     * @param imgFile 要显示信息的图片文件
     */
    private void showPhotoInfo(File imgFile) {
        photoNameLabel.setText(imgFile.getName());
        photoSizeLabel.setText(formatSize(imgFile.length()));
        String name = imgFile.getName().toLowerCase();
        String ext = name.contains(".") ? name.substring(name.lastIndexOf('.') + 1) : "";
        photoFormatLabel.setText(ext.toUpperCase());
        photoTimeLabel.setText(new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss")
                .format(new java.util.Date(imgFile.lastModified())));
    }

    /**
     * 清空照片信息
     * 用途：清空信息面板中的照片信息
     */
    private void clearPhotoInfo() {
        photoNameLabel.setText("");
        photoSizeLabel.setText("");
        photoFormatLabel.setText("");
        photoTimeLabel.setText("");
    }

    /**
     * 显示背景选择对话框
     */
    private void showBackgroundDialog() {
        if (root == null) {
            infoLabel.setText("无法更换背景：界面未正确初始化");
            return;
        }

        String currentColor = "默认";
        try {
            currentColor = BackgroundUtils.getCurrentBackground(root);
        } catch (Exception e) {
            System.err.println("获取当前背景颜色失败: " + e.getMessage());
        }

        ChoiceDialog<String> dialog = new ChoiceDialog<>(currentColor, 
                BackgroundUtils.getBackgroundColorNames());
        dialog.setTitle("更换背景");
        dialog.setHeaderText("请选择背景颜色");
        dialog.setContentText("背景颜色:");

        Optional<String> result = dialog.showAndWait();
        result.ifPresent(colorName -> {
            try {
                BackgroundUtils.setBackground(root, colorName);
                infoLabel.setText("已更换背景为: " + colorName);
            } catch (Exception e) {
                infoLabel.setText("更换背景失败: " + e.getMessage());
            }
        });
    }

    /**
     * 另存为文件
     * 用途：将选中的文件保存到用户指定的目录
     * @param files 要保存的文件列表
     */
    private void saveAsFiles(List<File> files) {
        if (files.isEmpty()) return;

        // 如果是单个文件，显示重命名对话框
        if (files.size() == 1) {
            File sourceFile = files.get(0);
            String originalName = sourceFile.getName();
            String nameWithoutExt = originalName.substring(0, originalName.lastIndexOf('.'));
            String extension = originalName.substring(originalName.lastIndexOf('.'));

            // 创建重命名对话框
            TextInputDialog renameDialog = new TextInputDialog(nameWithoutExt);
            renameDialog.setTitle("另存为");
            renameDialog.setHeaderText("请输入新文件名");
            renameDialog.setContentText("文件名（不含扩展名）:");

            Optional<String> result = renameDialog.showAndWait();
            if (result.isPresent()) {
                String newName = result.get().trim();
                if (!newName.isEmpty()) {
                    // 创建文件夹选择对话框
                    DirectoryChooser directoryChooser = new DirectoryChooser();
                    directoryChooser.setTitle("选择保存位置");
                    if (currentDir != null) {
                        directoryChooser.setInitialDirectory(currentDir);
                    }

                    // 显示文件夹选择对话框
                    File targetDir = directoryChooser.showDialog(root.getScene().getWindow());
                    if (targetDir != null) {
                        File targetFile = new File(targetDir, newName + extension);
                        
                        // 如果文件已存在，提示是否覆盖
                        if (targetFile.exists()) {
                            Alert confirmDialog = new Alert(Alert.AlertType.CONFIRMATION);
                            confirmDialog.setTitle("文件已存在");
                            confirmDialog.setHeaderText("目标文件已存在");
                            confirmDialog.setContentText("是否要覆盖现有文件？");
                            
                            Optional<ButtonType> confirmResult = confirmDialog.showAndWait();
                            if (confirmResult.isPresent() && confirmResult.get() == ButtonType.OK) {
                                saveSingleFile(sourceFile, targetFile);
                            }
                        } else {
                            saveSingleFile(sourceFile, targetFile);
                        }
                    }
                }
            }
        } else {
            // 多个文件的情况，使用原来的批量保存逻辑
            DirectoryChooser directoryChooser = new DirectoryChooser();
            directoryChooser.setTitle("选择保存位置");
            if (currentDir != null) {
                directoryChooser.setInitialDirectory(currentDir);
            }

            File targetDir = directoryChooser.showDialog(root.getScene().getWindow());
            if (targetDir == null) return;

            // 创建进度对话框
            Dialog<ButtonType> progressDialog = new Dialog<>();
            progressDialog.setTitle("另存为");
            progressDialog.setHeaderText("正在保存文件...");
            progressDialog.getDialogPane().getButtonTypes().add(ButtonType.CANCEL);

            // 创建进度条
            ProgressBar progressBar = new ProgressBar(0);
            progressBar.setPrefWidth(300);
            Label progressLabel = new Label("准备保存...");
            VBox content = new VBox(10, progressBar, progressLabel);
            content.setStyle("-fx-padding: 20;");
            progressDialog.getDialogPane().setContent(content);

            // 创建保存任务
            Task<Void> saveTask = new Task<>() {
                @Override
                protected Void call() throws Exception {
                    int total = files.size();
                    int successCount = 0;
                    int failCount = 0;
                    StringBuilder failMessage = new StringBuilder();

                    for (int i = 0; i < total; i++) {
                        if (isCancelled()) {
                            break;
                        }
                        File sourceFile = files.get(i);
                        File targetFile = new File(targetDir, sourceFile.getName());
                        
                        // 如果目标文件已存在，添加序号
                        int counter = 1;
                        String name = sourceFile.getName();
                        String ext = "";
                        int dotIndex = name.lastIndexOf('.');
                        if (dotIndex > 0) {
                            ext = name.substring(dotIndex);
                            name = name.substring(0, dotIndex);
                        }
                        while (targetFile.exists()) {
                            targetFile = new File(targetDir, name + "(" + counter + ")" + ext);
                            counter++;
                        }

                        // 更新进度
                        final int current = i + 1;
                        final String fileName = sourceFile.getName();
                        Platform.runLater(() -> {
                            progressBar.setProgress((double) current / total);
                            progressLabel.setText("正在保存: " + fileName + " (" + current + "/" + total + ")");
                        });

                        // 保存文件
                        try {
                            Files.copy(sourceFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                            successCount++;
                        } catch (IOException e) {
                            failCount++;
                            failMessage.append("\n").append(fileName).append(": ").append(e.getMessage());
                        }
                    }

                    // 显示结果
                    final int finalSuccessCount = successCount;
                    final int finalFailCount = failCount;
                    final String finalFailMessage = failMessage.toString();
                    Platform.runLater(() -> {
                        progressDialog.close();
                        if (finalFailCount == 0) {
                            Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
                            successAlert.setTitle("保存成功");
                            successAlert.setHeaderText(null);
                            successAlert.setContentText("成功保存 " + finalSuccessCount + " 个文件到:\n" + targetDir.getAbsolutePath());
                            successAlert.showAndWait();
                        } else {
                            Alert alert = new Alert(Alert.AlertType.WARNING);
                            alert.setTitle("保存结果");
                            alert.setHeaderText("成功保存 " + finalSuccessCount + " 个文件，失败 " + finalFailCount + " 个");
                            alert.setContentText("失败原因：" + finalFailMessage);
                            alert.showAndWait();
                        }
                    });

                    return null;
                }
            };

            // 设置取消按钮的处理
            Button cancelButton = (Button) progressDialog.getDialogPane().lookupButton(ButtonType.CANCEL);
            cancelButton.setOnAction(e -> {
                saveTask.cancel();
                progressDialog.close();
            });

            // 启动任务
            new Thread(saveTask).start();
            progressDialog.showAndWait();
        }
    }

    /**
     * 保存单个文件
     * 用途：保存单个文件并显示结果
     * @param sourceFile 源文件
     * @param targetFile 目标文件
     */
    private void saveSingleFile(File sourceFile, File targetFile) {
        try {
            Files.copy(sourceFile.toPath(), targetFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            Alert successAlert = new Alert(Alert.AlertType.INFORMATION);
            successAlert.setTitle("保存成功");
            successAlert.setHeaderText(null);
            successAlert.setContentText("文件已成功保存到:\n" + targetFile.getAbsolutePath());
            successAlert.showAndWait();
        } catch (IOException e) {
            Alert errorAlert = new Alert(Alert.AlertType.ERROR);
            errorAlert.setTitle("保存失败");
            errorAlert.setHeaderText("保存文件时出错");
            errorAlert.setContentText("错误信息: " + e.getMessage());
            errorAlert.showAndWait();
        }
    }

    /**
     * 制作GIF
     * 用途：将选中的图片传入到制作成GIF动画的页面上
     */
    private void makeGif() {
        if (selectedImages.isEmpty()) {
            infoLabel.setText("请先选择要制作GIF的图片");
            return;
        }

        // 获取选中图片的Image对象，保持选中顺序
        List<Image> images = selectedImages.stream()
                .map(file -> new Image(file.toURI().toString()))
                .collect(Collectors.toList());

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/itheima/photomanager/view/view/GIFMaker_view.fxml"));
            Parent root = loader.load();

            GIFMakerController controller =loader.getController();
            controller.initialize(images);

            Stage stage = new Stage();
            stage.setTitle("GIF制作器");
            stage.setScene(new Scene(root,1000,700));
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            infoLabel.setText("启动GIF制作器失败: " + e.getMessage());
        }
    }

    /**
     * 处理图片缩略图的双击事件
     */
    private void handleImageViewClicked(ImageView imageView, File file) {
        imageView.setOnMouseClicked(event -> {
            if (event.getButton() == MouseButton.PRIMARY && event.getClickCount() == 2) {
                // 双击图片启动幻灯片
                int index = currentImages.indexOf(file);
                if (index >= 0) {
                    startSlideShowWithImage(currentImages, index);
                }
            }
        });
    }

    /**
     * 幻灯片播放按钮事件处理
     */
    private void startSlideShow() {
        if (currentImages.isEmpty()) {
            infoLabel.setText("当前目录没有可播放的图片");
            return;
        }

        List<File> imagesToShow = !selectedImages.isEmpty() ? selectedImages : currentImages;
        startSlideShowWithImage(imagesToShow, 0);  // 从第一张图片开始播放
    }

    /**
     * 启动幻灯片播放
     */
    private void startSlideShowWithImage(List<File> images, int startIndex) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/itheima/photomanager/view/view/slide_show_view.fxml"));
            Parent root = loader.load();

            SlideShowController controller = loader.getController();
            controller.initSlideShow(images, startIndex);

            Stage stage = new Stage();
            stage.setTitle("幻灯片播放");
            stage.setScene(new Scene(root));
            stage.setMaximized(true);  // 全屏显示
            stage.show();
        } catch (IOException e) {
            e.printStackTrace();
            infoLabel.setText("启动幻灯片播放失败: " + e.getMessage());
        }
    }

    /**
     * 启动字符画制作
     */
    private void makeImageToAsciiArt(){
        if (selectedImages.isEmpty()) {
            infoLabel.setText("当前没有可制作字符画的图片。");
            return;
        }
        if (selectedImages.size()>1) {
            infoLabel.setText("已选择多张图片，请选择一张图片制作。");
            return;
        }
        Image image=new Image(selectedImages.get(0).toURI().toString());

        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/itheima/photomanager/view/view/image_to_ascii_art_view.fxml"));

            Parent root = loader.load();

            ImageToAsciiArtController controller = loader.getController();
            controller.initialize(image);
            Stage stage=new Stage();
            stage.setTitle("ASCII字符画生成器");
            Scene scene = new Scene(root, 800, 600);
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            infoLabel.setText("制作ASCII字符画失败: " + e.getMessage());
        }
    }

    /**
     * 启动图像处理
     */
    private void startImageAdjust(){
        if (selectedImages.isEmpty()) {
            infoLabel.setText("当前没有选择处理的图片。");
            return;
        }
        if (selectedImages.size()>1) {
            infoLabel.setText("已选择多张图片，请选择一张图片。");
            return;
        }
        Image image=new Image(selectedImages.get(0).toURI().toString());
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/itheima/photomanager/view/view/image_adjust_view.fxml"));

            Parent root = loader.load();

            ImageAdjustController controller = loader.getController();
            controller.initialize(image);

            Stage stage=new Stage();
            stage.setTitle("图像处理");
            Scene scene = new Scene(root, 800, 600);
            stage.setScene(scene);
            stage.show();

        } catch (IOException e) {
            e.printStackTrace();
            infoLabel.setText("启动图像处理失败: " + e.getMessage());
        }
    }
}