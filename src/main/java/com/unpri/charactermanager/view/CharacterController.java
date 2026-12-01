package com.unpri.charactermanager.view;

import com.unpri.charactermanager.model.Character;
import com.unpri.charactermanager.model.CharacterManager;
import com.unpri.charactermanager.model.CharacterType;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

public class CharacterController {

    @FXML private Label countLabel;
    @FXML private Label averageLevelLabel;
    @FXML private TextField nameField;
    @FXML private ComboBox<CharacterType> typeCombo;
    @FXML private Spinner<Integer> levelSpinner;
    @FXML private Spinner<Integer> manaSpinner;
    @FXML private Label messageLabel;
    @FXML private VBox cardsBox;
    @FXML private Label statusLabel;

    private CharacterManager manager;

    @FXML
    private void initialize() {

        typeCombo.getItems().setAll(CharacterType.values());
        typeCombo.getSelectionModel().selectFirst();

        levelSpinner.setEditable(true);
        levelSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(1, 99, 1)
        );

        manaSpinner.setEditable(true);
        manaSpinner.setValueFactory(
                new SpinnerValueFactory.IntegerSpinnerValueFactory(0, 1000, 100, 10)
        );

        clearMessage();
    }

    public void setManager(CharacterManager manager) {
        this.manager = manager;
        refreshList();
    }

    @FXML
    private void handleSave() {

        clearMessage();

        if (manager == null) {
            showError("CharacterManager belum diinisialisasi.", nameField);
            return;
        }

        // 1. Membaca dan membersihkan nama
        String name = nameField.getText().trim();

        // 2. Validasi nama
        String problem = validateName(name);

        if (problem != null) {
            showError(problem, nameField);
            nameField.requestFocus();
            return;
        }

        // 3. Memeriksa role
        CharacterType role = typeCombo.getValue();

        if (role == null) {
            showError("Role wajib dipilih.", typeCombo);
            typeCombo.requestFocus();
            return;
        }

        // 4. Membaca angka langsung dari editor Spinner
        int level;

        try {
            level = Integer.parseInt(
                    levelSpinner.getEditor().getText().trim()
            );
        } catch (NumberFormatException ex) {
            showError("Level harus berupa angka.", levelSpinner);
            levelSpinner.requestFocus();
            return;
        }

        if (level < 1 || level > 99) {
            showError("Level harus berada di antara 1-99.", levelSpinner);
            levelSpinner.requestFocus();
            return;
        }

        // 5. Membaca mana
        int mana;

        try {
            mana = Integer.parseInt(
                    manaSpinner.getEditor().getText().trim()
            );
        } catch (NumberFormatException ex) {
            showError("Mana harus berupa angka.", manaSpinner);
            manaSpinner.requestFocus();
            return;
        }

        if (mana < 0 || mana > 1000) {
            showError("Mana harus berada di antara 0-1000.", manaSpinner);
            manaSpinner.requestFocus();
            return;
        }

        // 6. Membuat dan menyimpan karakter
        try {

            Character newCharacter = new Character(
                    name,
                    role,
                    level,
                    mana
            );

            boolean added = manager.addCharacter(newCharacter);

            if (!added) {
                showError("Nama sudah dipakai.", nameField);
                nameField.requestFocus();
                return;
            }

            resetForm();

            showSuccess("Berhasil menyimpan karakter: " + name);

            refreshList();

        } catch (IllegalArgumentException ex) {

            String error = ex.getMessage();

            if (error == null) {
                error = "Input karakter tidak valid.";
            }

            Control source = error.toLowerCase().contains("mana")
                    ? manaSpinner
                    : levelSpinner;

            showError(error, source);
            source.requestFocus();

        } catch (IllegalStateException ex) {

            showError(ex.getMessage(), nameField);
            nameField.requestFocus();
        }
    }

    // Validasi nama sesuai urutan instruksi dosen
    private String validateName(String name) {

        if (name.isEmpty()) {
            return "Nama wajib diisi";
        }

        if (name.length() < 3 || name.length() > 20) {
            return "Nama harus 3-20 karakter";
        }

        if (!name.matches("[A-Za-z ]+")) {
            return "Nama hanya boleh menggunakan huruf dan spasi";
        }

        if (manager.isNameTaken(name)) {
            return "Nama sudah dipakai";
        }

        return null;
    }

    @FXML
    private void handleReset() {

        clearMessage();
        resetForm();
        nameField.requestFocus();
    }

    private void resetForm() {

        nameField.clear();

        typeCombo.getSelectionModel().selectFirst();

        levelSpinner.getValueFactory().setValue(1);
        levelSpinner.getEditor().setText("1");

        manaSpinner.getValueFactory().setValue(100);
        manaSpinner.getEditor().setText("100");
    }

    private void refreshList() {

        if (manager == null) {
            return;
        }

        cardsBox.getChildren().clear();

        int total = manager.getTotalCharacters();

        // Fitur tambahan: pesan ketika daftar kosong
        if (total == 0) {

            Label emptyLabel = new Label(
                    "Belum ada karakter. Silakan tambahkan karakter baru."
            );

            emptyLabel.setStyle(
                    "-fx-text-fill: #94a3b8; -fx-font-size: 14px;"
            );

            cardsBox.getChildren().add(emptyLabel);

        } else {

            for (Character c : manager.getAllCharacters()) {
                cardsBox.getChildren().add(createCard(c));
            }
        }

        countLabel.setText(
                total + " / " + CharacterManager.MAX_ROSTER_CAPACITY + " karakter"
        );

        averageLevelLabel.setText(
                String.format("Rata-rata Level: %.1f", manager.getAverageLevel())
        );

        statusLabel.setText(
                "Total: " + total + " karakter | Siap"
        );
    }

    private VBox createCard(Character c) {

        VBox card = new VBox(6);

        card.setMaxWidth(Double.MAX_VALUE);

        card.setStyle(
                "-fx-padding: 12;" +
                "-fx-border-color: #475569;" +
                "-fx-border-radius: 6;" +
                "-fx-background-radius: 6;" +
                "-fx-background-color: #1e293b;"
        );

        Label title = new Label(
                c.getName() + " [" + c.getType() + "]"
        );

        title.setStyle(
                "-fx-font-size: 14px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: #f8fafc;"
        );

        // Tombol hapus pada setiap kartu
        Button deleteButton = new Button("Hapus");

        deleteButton.setStyle(
                "-fx-background-color: #dc2626;" +
                "-fx-text-fill: white;"
        );

        deleteButton.setOnAction(event -> {

            String deletedName = c.getName();

            manager.removeCharacter(deletedName);

            refreshList();

            showSuccess("Karakter " + deletedName + " berhasil dihapus.");
        });

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);

        HBox header = new HBox(10);
        header.getChildren().addAll(title, spacer, deleteButton);

        Label stats = new Label(
                "Level: " + c.getLevel()
                + " | HP: " + c.getHitPoints()
                + " | ATK: " + c.getAttackPower()
                + " | Mana: " + c.getMana()
                + " | Status: " + (c.isAlive() ? "Hidup" : "KO")
        );

        stats.setStyle("-fx-text-fill: #cbd5e1;");

        card.getChildren().addAll(header, stats);

        return card;
    }

    private void showError(String text, Control source) {

        messageLabel.setText(text);

        messageLabel.setStyle(
                "-fx-text-fill: #ef4444;" +
                "-fx-font-weight: bold;"
        );

        source.setStyle(
                "-fx-border-color: #ef4444;" +
                "-fx-border-width: 2;"
        );
    }

    private void showSuccess(String text) {

        messageLabel.setText(text);

        messageLabel.setStyle(
                "-fx-text-fill: #22c55e;" +
                "-fx-font-weight: bold;"
        );
    }

    private void clearMessage() {

        messageLabel.setText(" ");
        messageLabel.setStyle("");

        nameField.setStyle("");
        typeCombo.setStyle("");
        levelSpinner.setStyle("");
        manaSpinner.setStyle("");
    }
}