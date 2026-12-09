module cl.spaceone.spaceone {

    requires javafx.controls;
    requires javafx.fxml;

    requires java.sql;
    requires mysql.connector.j;

    opens cl.spaceone.spaceone to javafx.fxml;
    opens cl.spaceone.controller to javafx.fxml;

    exports cl.spaceone.spaceone;

}
