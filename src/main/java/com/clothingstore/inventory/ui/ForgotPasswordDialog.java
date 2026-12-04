package com.clothingstore.inventory.ui;

import com.clothingstore.inventory.dao.DataAccessException;
import com.clothingstore.inventory.service.AuthException;
import com.clothingstore.inventory.service.AuthService;
import javafx.application.Platform;
import javafx.event.ActionEvent;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

import java.util.Arrays;

/**
 * "Forgot password" -- reset using the recovery code. The account's username is
 * shown (there's only one owner, so it's no secret), the owner pastes their
 * recovery code and sets a new password. On success a fresh code is shown,
 * because each code is single-use. Result is {@code true} when the password
 * was reset.
 */
final class ForgotPasswordDialog extends Dialog<Boolean> {

    ForgotPasswordDialog(AuthService authService) {
        setTitle("Reset password");
        Ui.style(this);

        String lookedUp;
        try {
            lookedUp = authService.getOwnerUsername();
        } catch (AuthException ex) {
            lookedUp = "";
        }
        final String account = lookedUp;

        Label heading = new Label("Reset your password");
        heading.getStyleClass().add("dialog-title");
        Label sub = new Label(account.isEmpty()
                ? "Enter your recovery code to set a new password."
                : "Account: " + account + ". Enter your recovery code to set a new password.");
        sub.getStyleClass().add("field-hint");
        sub.setWrapText(true);
        sub.setMaxWidth(340);

        TextField codeField = new TextField();
        codeField.setPromptText("XXXX-XXXX-XXXX-XXXX");
        PasswordField newField = new PasswordField();
        PasswordField confirmField = new PasswordField();
        Label hint = new Label("At least " + AuthService.MIN_PASSWORD_LENGTH
                + " characters, with a letter and a number.");
        hint.getStyleClass().add("field-hint");
        VBox newBox = Ui.field("New password", newField);
        newBox.getChildren().add(hint);

        Label error = new Label();
        error.getStyleClass().add("form-error");
        error.setWrapText(true);
        error.setMaxWidth(Double.MAX_VALUE);
        error.visibleProperty().bind(error.textProperty().isNotEmpty());
        error.managedProperty().bind(error.visibleProperty());

        VBox form = new VBox(14, new VBox(4, heading, sub), error,
                Ui.field("Recovery code", codeField), newBox, Ui.field("Confirm new password", confirmField));
        form.setPadding(new Insets(20, 20, 8, 20));
        form.setPrefWidth(380);
        Platform.runLater(codeField::requestFocus);

        getDialogPane().setContent(form);
        ButtonType resetType = new ButtonType("Reset password", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(resetType, ButtonType.CANCEL);

        Button resetButton = (Button) getDialogPane().lookupButton(resetType);
        resetButton.addEventFilter(ActionEvent.ACTION, event -> {
            char[] next = newField.getText().toCharArray();
            char[] confirm = confirmField.getText().toCharArray();
            try {
                String newCode = authService.resetPasswordWithRecoveryCode(
                        account, codeField.getText(), next, confirm);
                RecoveryCodeDialog.present(windowOrNull(), newCode, "Password reset",
                        "Your password was reset. Here's your new recovery code — the old one no longer works.");
            } catch (AuthException ex) {
                error.setText(ex.getMessage());
                event.consume();
                Platform.runLater(() -> getDialogPane().getScene().getWindow().sizeToScene());
            } catch (DataAccessException ex) {
                error.setText("Couldn't reach the database. Please close and reopen the app.");
                event.consume();
            } finally {
                Arrays.fill(next, '\0');
                Arrays.fill(confirm, '\0');
            }
        });

        setResultConverter(buttonType -> buttonType == resetType);
    }

    private javafx.stage.Window windowOrNull() {
        return getDialogPane().getScene() == null ? null : getDialogPane().getScene().getWindow();
    }
}
