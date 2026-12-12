module root.intelligentasteroidsshooter {
    requires transitive javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    exports root.intelligentasteroidsshooter;
    exports root.intelligentasteroidsshooter.game;
    exports root.intelligentasteroidsshooter.ai;
    exports root.intelligentasteroidsshooter.persistence;
    exports root.intelligentasteroidsshooter.ui;
    exports root.intelligentasteroidsshooter.ui.common;
    exports root.intelligentasteroidsshooter.ui.menu;
    exports root.intelligentasteroidsshooter.ui.singleplayer;
    exports root.intelligentasteroidsshooter.ui.training;

    // FXML controllers are instantiated and injected reflectively
    opens root.intelligentasteroidsshooter.ui.menu to javafx.fxml;
    opens root.intelligentasteroidsshooter.ui.singleplayer to javafx.fxml;
    opens root.intelligentasteroidsshooter.ui.training to javafx.fxml;
}
