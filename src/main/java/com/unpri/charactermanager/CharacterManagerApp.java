package com.unpri.charactermanager;

import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;
import com.unpri.charactermanager.view.CharacterController;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class CharacterManagerApp extends Application {

    @Override
    public void start(Stage stage) throws IOException {

        // 1. Membuat Model dan data awal
        CharacterManager manager = new CharacterManager();

        manager.addCharacter(
                new Character("Arjuna", CharacterType.WARRIOR, 5, 100)
        );

        manager.addCharacter(
                new Character("Merlin", CharacterType.MAGE, 3, 150)
        );

        manager.addCharacter(
                new Character("Athena", CharacterType.ARCHER, 4, 100)
        );

        // 2. Memuat FXML
        URL fxml = getClass().getResource(
                "/com/unpri/charactermanager/view/CharacterView.fxml"
        );

        if (fxml == null) {
            throw new IOException("CharacterView.fxml tidak ditemukan.");
        }

        FXMLLoader loader = new FXMLLoader(fxml);

        Parent root = loader.load();

        // 3. Menghubungkan Controller dengan Model
        CharacterController controller = loader.getController();

        controller.setManager(manager);

        // 4. Menampilkan aplikasi
        Scene scene = new Scene(root, 900, 600);

        stage.setTitle("Character Manager v0.7 — JavaFX MVC");
        stage.setScene(scene);

        stage.setMinWidth(760);
        stage.setMinHeight(480);

        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}