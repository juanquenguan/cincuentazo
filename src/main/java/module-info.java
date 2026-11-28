module co.edu.univalle.cincuentazo {
    requires javafx.controls;
    requires javafx.fxml;

    exports co.edu.univalle.cincuentazo;
    exports co.edu.univalle.cincuentazo.view;

    opens co.edu.univalle.cincuentazo.controller to javafx.fxml;
}
