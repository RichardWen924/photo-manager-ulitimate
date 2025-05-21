package com.itheima.photomanager;

/**
 * 图片管理器主程序
 * 功能：启动图片管理器应用程序
 */

// JavaFX 相关导入
import javafx.application.Application;            // JavaFX应用程序基类
import javafx.fxml.FXMLLoader;                   // FXML加载器，用于加载界面定义文件
import javafx.scene.Parent;                      // 场景图根节点
import javafx.scene.Scene;                       // 场景，包含场景图
import javafx.stage.Stage;                       // 舞台，显示场景的窗口

// 工具类导入
import com.itheima.photomanager.util.ImageUtils;  // 图片工具类，提供图片处理相关功能

// 控制器导入
import com.itheima.photomanager.controller.MainController;  // 主控制器，处理界面逻辑

// 布局相关导入
import javafx.scene.layout.BorderPane;           // 边框布局面板
import javafx.scene.layout.VBox;                 // 垂直布局面板
import javafx.scene.layout.HBox;                 // 水平布局面板
import javafx.scene.layout.FlowPane;             // 流式布局面板
import javafx.scene.layout.GridPane;             // 网格布局面板

// 控件相关导入
import javafx.scene.control.*;                   // JavaFX控件（按钮、标签等）
import javafx.scene.image.ImageView;             // 图片显示控件
import javafx.scene.image.Image;                 // 图片类

// 事件相关导入
import javafx.event.EventHandler;                // 事件处理器接口
import javafx.scene.input.*;                     // 输入事件相关类

// 并发相关导入
import javafx.concurrent.Task;                   // 后台任务处理
import javafx.application.Platform;              // JavaFX平台工具

// 文件操作相关导入
import java.io.File;                             // 文件操作类
import java.io.IOException;                      // IO异常
import java.nio.file.Files;                      // 文件操作工具
import java.nio.file.Path;                       // 文件路径
import java.nio.file.StandardCopyOption;         // 文件复制选项

// 集合相关导入
import java.util.*;                              // 集合工具
import java.util.stream.Collectors;              // 流处理工具

// 数据绑定相关导入
import javafx.collections.ObservableList;        // 可观察列表，用于数据绑定

// 对话框相关导入
import javafx.stage.DirectoryChooser;            // 目录选择对话框

public class Main extends Application {
    @Override
    public void start(Stage primaryStage) throws Exception {
        primaryStage.setTitle("电子图片管理程序");
        
        // 修改为正确的 FXML 文件路径
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/itheima/photomanager/view/view/main_view.fxml"));
        Parent root = loader.load();
        Scene scene = new Scene(root);
        primaryStage.setScene(scene);
        primaryStage.setWidth(1400);  // 增加窗口宽度
        primaryStage.setHeight(900);  // 增加窗口高度
        primaryStage.setMinWidth(1200);  // 设置最小宽度
        primaryStage.setMinHeight(800);  // 设置最小高度
        primaryStage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}