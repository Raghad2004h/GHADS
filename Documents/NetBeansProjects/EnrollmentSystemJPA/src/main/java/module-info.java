module com.mycompany.enrollmentsystemjpa {
    requires javafx.controls;
    requires javafx.fxml;
    requires jakarta.persistence;
    requires org.hibernate.orm.core;

    exports app;
    opens app to javafx.fxml;

    exports controllers;
    opens controllers to javafx.fxml;

    exports models;
    opens models to org.hibernate.orm.core, jakarta.persistence;

    opens com.mycompany.enrollmentsystemjpa to javafx.fxml;
    exports com.mycompany.enrollmentsystemjpa;
}