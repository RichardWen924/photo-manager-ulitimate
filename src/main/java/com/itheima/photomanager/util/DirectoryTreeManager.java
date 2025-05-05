package com.itheima.photomanager.util;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.beans.value.ChangeListener;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;

/**
 * 目录树管理器类
 * 功能：管理目录树的显示和操作
 */
public class DirectoryTreeManager {
    private TreeView<File> directoryTree;
    private ProgressIndicator progressIndicator;
    private boolean isEnabled;
    private static final String[] IMAGE_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"};

    public DirectoryTreeManager(TreeView<File> directoryTree) {
        this.directoryTree = directoryTree;
        this.isEnabled = AppFeatureConfig.isEnableDirectoryTree();
        initializeComponents();
    }

    /**
     * 初始化组件
     */
    private void initializeComponents() {
        // 设置目录树属性
        directoryTree.setShowRoot(true);
        directoryTree.setCellFactory(tv -> new DirectoryTreeCell());
        
        // 设置目录树样式
        directoryTree.setStyle("-fx-background-color: transparent; -fx-background-insets: 0; -fx-selection-bar: #e0e0e0; -fx-selection-bar-non-focused: #e0e0e0;");
        
        // 创建进度指示器
        progressIndicator = new ProgressIndicator();
        progressIndicator.setVisible(false);
        progressIndicator.setStyle("-fx-progress-color: #2196f3; -fx-pref-width: 20; -fx-pref-height: 20;");
        
        // 将进度指示器添加到目录树的父容器中
        if (directoryTree.getParent() instanceof VBox) {
            VBox parent = (VBox) directoryTree.getParent();
            HBox progressBox = new HBox(5);
            progressBox.setAlignment(javafx.geometry.Pos.CENTER_RIGHT);
            progressBox.getChildren().add(progressIndicator);
            parent.getChildren().add(progressBox);
        }

        // 添加展开/折叠事件监听
        directoryTree.setOnMouseClicked(e -> {
            TreeItem<File> item = directoryTree.getSelectionModel().getSelectedItem();
            if (item != null && item.getValue().isDirectory()) {
                if (!item.isExpanded()) {
                    loadDirectoryContents(item);
                } else {
                    item.setExpanded(false);
                }
            }
        });
    }

    /**
     * 加载目录内容
     */
    private void loadDirectoryContents(TreeItem<File> parentItem) {
        File dir = parentItem.getValue();
        if (!dir.isDirectory()) return;

        // 显示进度指示器
        progressIndicator.setVisible(true);
        progressIndicator.setProgress(-1);

        // 创建加载任务
        Task<Void> loadTask = new Task<>() {
            @Override
            protected Void call() {
                try {
                    // 获取目录下的所有文件和文件夹
                    File[] items = dir.listFiles();
                    if (items != null) {
                        // 过滤出文件夹和图片文件
                        List<File> filteredItems = Arrays.stream(items)
                            .filter(file -> file.isDirectory() || isImageFile(file))
                            .collect(Collectors.toList());

                        // 在JavaFX线程中更新UI
                        Platform.runLater(() -> {
                            // 清除现有的子项
                            parentItem.getChildren().clear();
                            
                            // 添加新的子项
                            for (File item : filteredItems) {
                                TreeItem<File> childItem = new TreeItem<>(item);
                                if (item.isDirectory()) {
                                    // 为文件夹添加一个空的子项，使其显示展开箭头
                                    childItem.getChildren().add(new TreeItem<>(null));
                                }
                                parentItem.getChildren().add(childItem);
                            }
                            
                            // 展开当前项
                            parentItem.setExpanded(true);
                            progressIndicator.setVisible(false);
                        });
                    }
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        progressIndicator.setVisible(false);
                        showError("加载目录失败: " + e.getMessage());
                    });
                }
                return null;
            }
        };

        // 启动任务
        new Thread(loadTask).start();
    }

    /**
     * 判断是否为图片文件
     */
    private boolean isImageFile(File file) {
        if (!file.isFile()) return false;
        String name = file.getName().toLowerCase();
        for (String ext : IMAGE_EXTENSIONS) {
            if (name.endsWith(ext)) return true;
        }
        return false;
    }

    /**
     * 显示错误信息
     */
    private void showError(String message) {
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("错误");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * 设置目录树功能开关
     */
    public void setEnabled(boolean enabled) {
        this.isEnabled = enabled;
        AppFeatureConfig.setEnableDirectoryTree(enabled);
        directoryTree.setVisible(enabled);
    }

    /**
     * 加载目录树
     */
    public void loadDirectoryTree() {
        if (!isEnabled) return;

        // 显示进度指示器
        progressIndicator.setVisible(true);
        progressIndicator.setProgress(-1);

        // 创建加载任务
        Task<Void> loadTask = new Task<>() {
            @Override
            protected Void call() {
                // 获取所有根目录
                File[] roots = File.listRoots();
                List<TreeItem<File>> rootItems = new ArrayList<>();

                for (File root : roots) {
                    TreeItem<File> rootItem = new TreeItem<>(root);
                    // 为每个根目录添加一个空的子项，使其显示展开箭头
                    rootItem.getChildren().add(new TreeItem<>(null));
                    rootItems.add(rootItem);
                }

                // 在JavaFX线程中更新UI
                Platform.runLater(() -> {
                    TreeItem<File> root = new TreeItem<>(new File(""));
                    root.getChildren().addAll(rootItems);
                    directoryTree.setRoot(root);
                    progressIndicator.setVisible(false);
                });

                return null;
            }
        };

        // 启动任务
        new Thread(loadTask).start();
    }

    /**
     * 自定义目录树单元格
     */
    private class DirectoryTreeCell extends TreeCell<File> {
        @Override
        protected void updateItem(File item, boolean empty) {
            super.updateItem(item, empty);

            if (empty || item == null) {
                setText(null);
                setGraphic(null);
            } else {
                setText(item.getName().isEmpty() ? item.getPath() : item.getName());
                
                // 设置图标
                Label icon = new Label();
                if (item.isDirectory()) {
                    icon.setText("📁");
                } else if (isImageFile(item)) {
                    icon.setText("🖼");
                }
                icon.setStyle("-fx-font-size: 12px; -fx-padding: 0 5 0 0;");
                setGraphic(icon);
                
                // 设置单元格样式
                setStyle("-fx-padding: 3 5; -fx-background-color: transparent; -fx-font-size: 13px; -fx-text-fill: #333;");
                
                // 添加悬停效果
                setOnMouseEntered(e -> {
                    if (!isSelected()) {
                        setStyle("-fx-padding: 3 5; -fx-background-color: #e3f2fd; -fx-background-radius: 3; -fx-font-size: 13px; -fx-text-fill: #333;");
                    }
                });
                
                setOnMouseExited(e -> {
                    if (!isSelected()) {
                        setStyle("-fx-padding: 3 5; -fx-background-color: transparent; -fx-font-size: 13px; -fx-text-fill: #333;");
                    }
                });
            }
        }
    }

    /**
     * 获取选中的目录
     */
    public File getSelectedDirectory() {
        TreeItem<File> selectedItem = directoryTree.getSelectionModel().getSelectedItem();
        return selectedItem != null ? selectedItem.getValue() : null;
    }

    /**
     * 设置目录选择监听器
     */
    public void setOnDirectorySelected(ChangeListener<TreeItem<File>> listener) {
        directoryTree.getSelectionModel().selectedItemProperty().addListener(listener);
    }
} 