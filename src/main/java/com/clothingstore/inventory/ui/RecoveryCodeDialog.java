package com.clothingstore.inventory.ui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.print.PrinterJob;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Window;

/**
 * Shows a recovery code exactly once, with copy/print and a "I've saved it"
 * checkbox that gates the only way to dismiss the dialog -- so the owner can't
 * breeze past it without acknowledging there's no second chance to see it.
 */
final class RecoveryCodeDialog {

    private RecoveryCodeDialog() {}

    static void present(Window owner, String code, String heading, String intro) {
        Dialog<Void> dialog = new Dialog<>();
        if (owner != null) dialog.initOwner(owner);
        dialog.setTitle(heading);
        Ui.style(dialog);

        Label title = new Label(heading);
        title.getStyleClass().add("dialog-title");

        Label introLabel = new Label(intro);
        introLabel.getStyleClass().add("field-hint");
        introLabel.setWrapText(true);
        introLabel.setMaxWidth(360);

        Label codeLabel = new Label(code);
        codeLabel.getStyleClass().add("recovery-code");
        codeLabel.setMaxWidth(Double.MAX_VALUE);
        codeLabel.setAlignment(Pos.CENTER);

        Button copy = Ui.button("Copy", null, "small");
        copy.setOnAction(e -> {
            ClipboardContent content = new ClipboardContent();
            content.putString(code);
            Clipboard.getSystemClipboard().setContent(content);
            copy.setText("Copied");
        });
        Button print = Ui.button("Print", null, "small");
        print.setOnAction(e -> printCode(owner, code));
        HBox actions = new HBox(8, copy, print);
        actions.setAlignment(Pos.CENTER_LEFT);

        Label warn = new Label("You won't be able to see this code again. If you lose it, sign in and "
                + "create a new one under “Recovery code”.");
        warn.getStyleClass().add("field-hint");
        warn.setWrapText(true);
        warn.setMaxWidth(360);

        CheckBox saved = new CheckBox("I've saved my recovery code somewhere safe");

        VBox box = new VBox(14, title, introLabel, codeLabel, actions, warn, saved);
        box.setPadding(new Insets(20, 20, 8, 20));
        box.setPrefWidth(400);

        dialog.getDialogPane().setContent(box);
        ButtonType done = new ButtonType("Done", ButtonBar.ButtonData.OK_DONE);
        dialog.getDialogPane().getButtonTypes().add(done);
        Button doneBtn = (Button) dialog.getDialogPane().lookupButton(done);
        doneBtn.setDisable(true);
        saved.selectedProperty().addListener((o, was, isSaved) -> doneBtn.setDisable(!isSaved));

        dialog.showAndWait();
    }

    private static void printCode(Window owner, String code) {
        Label sheet = new Label("EverTrace recovery code\n\n" + code
                + "\n\nKeep this somewhere safe. Anyone who signs in can reset the\n"
                + "password with it. If you lose it, sign in and create a new one.");
        sheet.setWrapText(true);
        sheet.setPadding(new Insets(48));
        sheet.setStyle("-fx-font-size: 16px; -fx-font-family: 'monospace';");
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            Ui.alert(Alert.AlertType.WARNING, "No printer is available on this computer.").showAndWait();
            return;
        }
        if (job.showPrintDialog(owner) && job.printPage(sheet)) {
            job.endJob();
        }
    }
}
