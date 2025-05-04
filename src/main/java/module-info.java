module com.itheima.photomanager {
    requires javafx.controls;
    requires javafx.fxml;

    requires org.kordamp.bootstrapfx.core;
    requires java.desktop;
    opens com.itheima.photomanager.controller to javafx.fxml;
    opens com.itheima.photomanager to javafx.fxml;
    exports com.itheima.photomanager;
}