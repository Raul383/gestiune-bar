module com.restaurant {
    requires javafx.controls;
    requires javafx.fxml;
    requires transitive javafx.graphics;
    requires java.net.http;
    requires com.fasterxml.jackson.databind;
    requires com.fasterxml.jackson.datatype.jsr310;
    
    requires javafx.base;
    requires org.apache.pdfbox;
    requires org.apache.commons.logging;

    opens com.restaurant to javafx.fxml;
    opens com.restaurant.controller to javafx.fxml;
    opens com.restaurant.model.dashboard to com.fasterxml.jackson.databind, javafx.base;
    opens com.restaurant.model.rapoarte to com.fasterxml.jackson.databind, javafx.base;
    opens com.restaurant.model.facturi to com.fasterxml.jackson.databind, javafx.base;
    opens com.restaurant.model.inventar to com.fasterxml.jackson.databind, javafx.base;
    opens com.restaurant.model.meniu to com.fasterxml.jackson.databind;
    opens com.restaurant.model.retete to com.fasterxml.jackson.databind, javafx.base;
    opens com.restaurant.model.risipa to com.fasterxml.jackson.databind, javafx.base;
    exports com.restaurant.model.risipa;

    exports com.restaurant.model.retete;

    opens com.restaurant.dto to com.fasterxml.jackson.databind;
    
    opens com.restaurant.api to com.fasterxml.jackson.databind;
    
    exports com.restaurant;
}
