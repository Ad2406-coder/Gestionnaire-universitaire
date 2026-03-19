open module Applie {
    requires javafx.controls;
    requires javafx.fxml;
    requires javafx.graphics;
    requires javafx.base;
	requires java.sql;
	requires com.google.gson;

	requires java.net.http;
    exports Appli;
    exports Base;
    exports controleurs;
}