package com.itheima.photomanager.util;

import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.layout.Priority;
import javafx.scene.paint.Color;
import javafx.scene.shape.SVGPath;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Arrays;
import java.util.stream.Collectors;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Comparator;

/**
 * 目录树管理器类
 * 功能：管理目录树的显示和操作
 */
public class DirectoryTreeManager {
    private TreeView<File> directoryTree;
    private ProgressIndicator progressIndicator;
    private ProgressBar progressBar;
    private Label progressLabel;
    private boolean isEnabled;
    private static final String[] IMAGE_EXTENSIONS = {".jpg", ".jpeg", ".png", ".gif", ".bmp", ".webp"};
    private ConcurrentHashMap<String, List<File>> directoryCache = new ConcurrentHashMap<>();
    private SortManager sortManager;
    private ChangeListener<TreeItem<File>> directorySelectionListener;

    public DirectoryTreeManager(TreeView<File> directoryTree) {
        this.directoryTree = directoryTree;
        this.isEnabled = AppFeatureConfig.isEnableDirectoryTree();
        this.sortManager = new SortManager();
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
        directoryTree.setStyle("-fx-background-color: #ffffff; -fx-background-insets: 0;");
        
        // 创建进度指示器和进度条
        progressIndicator = new ProgressIndicator();
        progressIndicator.setVisible(false);
        progressIndicator.setStyle("-fx-progress-color: #2196f3;");
        
        progressBar = new ProgressBar(0);
        progressBar.setVisible(false);
        progressBar.setPrefWidth(200);
        progressBar.setStyle("-fx-accent: #2196f3;");
        
        progressLabel = new Label("");
        progressLabel.setStyle("-fx-text-fill: #666; -fx-font-size: 12px;");
        
        // 创建进度条容器
        HBox progressBox = new HBox(10, progressBar, progressLabel);
        progressBox.setAlignment(Pos.CENTER_LEFT);
        progressBox.setVisible(false);

        // 将组件添加到目录树的父容器中
        if (directoryTree.getParent() instanceof VBox) {
            VBox parent = (VBox) directoryTree.getParent();
            parent.getChildren().add(progressBox);
        }

        // 添加展开/折叠事件监听
        directoryTree.setOnMouseClicked(e -> {
            TreeItem<File> item = directoryTree.getSelectionModel().getSelectedItem();
            if (item != null && item.getValue().isDirectory()) {
                if (item.isExpanded()) {
                    item.setExpanded(false);
                } else {
                    loadDirectoryContents(item);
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

        String dirPath = dir.getAbsolutePath();
        
        // 显示进度条
        progressBar.setVisible(true);
        progressBar.setProgress(0);
        progressLabel.setText("正在加载目录...");

        // 创建加载任务
        Task<Void> loadTask = new Task<>() {
            @Override
            protected Void call() {
                try {
                    // 检查缓存
                    List<File> cachedItems = directoryCache.get(dirPath);
                    if (cachedItems != null) {
                        // 应用排序
                        List<File> sortedItems = sortManager.sortFiles(cachedItems);
                        updateTreeItems(parentItem, sortedItems);
                        return null;
                    }

                    // 获取目录下的所有文件和文件夹
                    File[] items = dir.listFiles();
                    if (items != null) {
                        // 过滤出文件夹和图片文件
                        List<File> filteredItems = Arrays.stream(items)
                            .filter(file -> file.isDirectory() || isImageFile(file))
                            .collect(Collectors.toList());

                        // 应用排序
                        List<File> sortedItems = sortManager.sortFiles(filteredItems);

                        // 缓存结果
                        directoryCache.put(dirPath, filteredItems);

                        // 更新UI
                        updateTreeItems(parentItem, sortedItems);
                    }
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        showError("加载目录失败: " + e.getMessage());
                    });
                } finally {
                    Platform.runLater(() -> {
                        progressBar.setVisible(false);
                        progressLabel.setText("");
                    });
                }
                return null;
            }
        };

        // 启动任务
        new Thread(loadTask).start();
    }

    /**
     * 更新树节点
     */
    private void updateTreeItems(TreeItem<File> parentItem, List<File> items) {
        Platform.runLater(() -> {
            parentItem.getChildren().clear();
            for (File item : items) {
                TreeItem<File> childItem = new TreeItem<>(item);
                if (item.isDirectory()) {
                    // 为文件夹添加一个空的子项，使其显示展开箭头
                    childItem.getChildren().add(new TreeItem<>(null));
                }
                parentItem.getChildren().add(childItem);
            }
            parentItem.setExpanded(true);
        });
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

        // 显示进度条
        progressBar.setVisible(true);
        progressBar.setProgress(0);
        progressLabel.setText("正在加载目录树...");

        // 创建加载任务
        Task<Void> loadTask = new Task<>() {
            @Override
            protected Void call() {
                try {
                    // 创建根节点
                    TreeItem<File> rootItem = new TreeItem<>(new File(""));
                    rootItem.setExpanded(true);

                    // 添加Windows系统特殊文件夹
                    addWindowsSpecialFolders(rootItem);

                    // 添加驱动器
                    File[] roots = File.listRoots();
                    for (File root : roots) {
                        TreeItem<File> driveItem = new TreeItem<>(root);
                        driveItem.setExpanded(false);
                        rootItem.getChildren().add(driveItem);
                        loadDirectory(driveItem);
                    }

                    // 在JavaFX线程中更新UI
                    Platform.runLater(() -> {
                        directoryTree.setRoot(rootItem);
                        directoryTree.setShowRoot(false);
                        progressBar.setVisible(false);
                        progressLabel.setText("");
                    });
                } catch (Exception e) {
                    Platform.runLater(() -> {
                        showError("加载目录树失败: " + e.getMessage());
                    });
                }
                return null;
            }
        };

        // 启动任务
        new Thread(loadTask).start();
    }

    private void addWindowsSpecialFolders(TreeItem<File> rootItem) {
        // 添加桌面
        File desktop = new File(System.getProperty("user.home"), "Desktop");
        if (desktop.exists()) {
            TreeItem<File> desktopItem = new TreeItem<>(desktop);
            desktopItem.setExpanded(false);
            rootItem.getChildren().add(desktopItem);
            loadDirectory(desktopItem);
        }

        // 添加文档
        File documents = new File(System.getProperty("user.home"), "Documents");
        if (documents.exists()) {
            TreeItem<File> documentsItem = new TreeItem<>(documents);
            documentsItem.setExpanded(false);
            rootItem.getChildren().add(documentsItem);
            loadDirectory(documentsItem);
        }

        // 添加图片
        File pictures = new File(System.getProperty("user.home"), "Pictures");
        if (pictures.exists()) {
            TreeItem<File> picturesItem = new TreeItem<>(pictures);
            picturesItem.setExpanded(false);
            rootItem.getChildren().add(picturesItem);
            loadDirectory(picturesItem);
        }

        // 添加音乐
        File music = new File(System.getProperty("user.home"), "Music");
        if (music.exists()) {
            TreeItem<File> musicItem = new TreeItem<>(music);
            musicItem.setExpanded(false);
            rootItem.getChildren().add(musicItem);
            loadDirectory(musicItem);
        }

        // 添加下载
        File downloads = new File(System.getProperty("user.home"), "Downloads");
        if (downloads.exists()) {
            TreeItem<File> downloadsItem = new TreeItem<>(downloads);
            downloadsItem.setExpanded(false);
            rootItem.getChildren().add(downloadsItem);
            loadDirectory(downloadsItem);
        }
    }

    private void loadDirectory(TreeItem<File> parentItem) {
        File dir = parentItem.getValue();
        if (dir != null && dir.isDirectory()) {
            File[] files = dir.listFiles();
            if (files != null) {
                for (File file : files) {
                    if (file.isDirectory() && !file.isHidden()) {
                        TreeItem<File> item = new TreeItem<>(file);
                        item.setExpanded(false);
                        parentItem.getChildren().add(item);
                    }
                }
            }
        }
    }

    /**
     * 自定义目录树单元格
     */
    private class DirectoryTreeCell extends TreeCell<File> {
        private SVGPath arrow;
        private ImageView folderIcon;
        private ImageView photoIcon;

        public DirectoryTreeCell() {
            arrow = new SVGPath();
            arrow.setContent("M 0 0 L 8 4 L 0 8 Z");
            arrow.setFill(Color.BLACK);
            
            // 加载文件夹图标
            folderIcon = new ImageView(new Image(getClass().getResourceAsStream("/com/itheima/photomanager/view/icons/folder.png")));
            folderIcon.setFitWidth(16);
            folderIcon.setFitHeight(16);
            
            // 加载照片图标
            photoIcon = new ImageView(new Image(getClass().getResourceAsStream("/com/itheima/photomanager/view/icons/photoicon.png")));
            photoIcon.setFitWidth(16);
            photoIcon.setFitHeight(16);
        }

        @Override
        protected void updateItem(File item, boolean empty) {
            super.updateItem(item, empty);

            if (empty || item == null) {
                setText(null);
                setGraphic(null);
            } else {
                setText(item.getName().isEmpty() ? item.getPath() : item.getName());
                
                // 设置图标
                if (item.isDirectory()) {
                    // 根据展开状态设置颜色
                    TreeItem<File> treeItem = getTreeItem();
                    if (treeItem != null && treeItem.isExpanded()) {
                        arrow.setFill(Color.RED);
                    } else {
                        arrow.setFill(Color.BLACK);
                    }
                    
                    // 创建包含箭头和文件夹图标的容器
                    HBox container = new HBox(5);
                    container.setAlignment(Pos.CENTER_LEFT);
                    container.getChildren().addAll(arrow, folderIcon);
                    setGraphic(container);
                } else if (isImageFile(item)) {
                    setGraphic(photoIcon);
                }
                
                // 设置单元格样式
                setStyle("-fx-padding: 5; -fx-background-color: transparent; -fx-text-fill: #333;");
                
                // 添加悬停效果
                setOnMouseEntered(e -> {
                    if (!isSelected()) {
                        setStyle("-fx-padding: 5; -fx-background-color: #90caf9; -fx-background-radius: 3; -fx-text-fill: #333;");
                    }
                });
                
                setOnMouseExited(e -> {
                    if (!isSelected()) {
                        setStyle("-fx-padding: 5; -fx-background-color: transparent; -fx-text-fill: #333;");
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
        this.directorySelectionListener = listener;
        directoryTree.getSelectionModel().selectedItemProperty().addListener(listener);
    }

    /**
     * 获取排序管理器
     */
    public SortManager getSortManager() {
        return sortManager;
    }

    public void expandDirectory(TreeItem<File> item) {
        if (item != null && !item.isExpanded()) {
            item.setExpanded(true);
            for (TreeItem<File> child : item.getChildren()) {
                loadDirectory(child);
            }
        }
    }
} 