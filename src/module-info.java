module MnappliFX {
	requires javafx.controls;
	requires javafx.fxml;
	requires javafx.graphics;
	requires java.sql;
	requires javafx.base;
	
	
	opens application to javafx.graphics, javafx.fxml;
	opens dao to javafx.base;
    opens dbU_Bibliotheque to javafx.base;
    opens modele to javafx.base;
}
