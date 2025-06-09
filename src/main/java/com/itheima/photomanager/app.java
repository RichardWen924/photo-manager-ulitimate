package com.itheima.photomanager;

import javafx.application.Application;


public class app {

    public static void main(String[] args) {
        // 绕过Java模块系统对GTK的检测（JDK 11+必需）
        System.setProperty("javax.accessibility.assistive_technologies", "");
        // 委托给JavaFX应用启动框架
        Application.launch(Main.class, args);
    }
}