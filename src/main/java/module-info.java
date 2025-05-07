module com.itheima.photomanager {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;
    requires animated.gif.lib;
    requires javafx.swing;
    opens com.itheima.photomanager.controller to javafx.fxml;
    opens com.itheima.photomanager to javafx.fxml;
    exports com.itheima.photomanager;
}