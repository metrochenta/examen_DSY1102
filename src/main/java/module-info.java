module cl.duoc.aulalab {
    requires javafx.controls;
    requires javafx.fxml;


    opens cl.duoc.aulalab to javafx.fxml;
    exports cl.duoc.aulalab;
}