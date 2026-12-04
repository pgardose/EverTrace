package com.clothingstore.inventory.ui;

import com.clothingstore.inventory.dao.DataAccessException;
import com.clothingstore.inventory.model.User;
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
import javafx.scene.layout.VBox;

import java.util.Arrays;

/**
 * Signed-in "create a new recovery code". The owner confirms their current
 * password and is shown a fresh code; any previous code stops working. This is
 * the escape hatch for "I never wrote the code down" -- as long as the owner
 * still knows the password, they can always mint a new code. It is {@code public}
 * so the main window's sidebar can open it. Result {@code true} when a new code
 * was created.
 */
public final class RegenerateRecoveryDialog extends Dialog<Boolean> {

    public RegenerateRecoveryDialog(AuthService authService, User user) {
        setTitle("Recovery code");
        Ui.style(this);

        Label heading = new Label("Create a new recovery code");
        heading.getStyleClass().add("dialog-title");
        Label sub = new Label("Confirm your password and we'll show you a new recovery code. "
                + "Your previous code, if you have one, will stop working.");
        sub.getStyleClass().add("field-hint");
        sub.setWrapText(true);
        sub.setMaxWidth(340);

        PasswordField currentField = new PasswordField();

        Label error = new Label();
        error.getStyleClass().add("form-error");
        error.setWrapText(true);
        error.setMaxWidth(Double.MAX_VALUE);
        error.visibleProperty().bind(error.textProperty().isNotEmpty());
        error.managedProperty().bind(error.visibleProperty());

        VBox form = new VBox(14, new VBox(4, heading, sub), error, Ui.field("Current password", currentField));
        form.setPadding(new Insets(20, 20, 8, 20));
        form.setPrefWidth(360);
        Platform.runLater(currentField::requestFocus);

        getDialogPane().setContent(form);
        ButtonType makeType = new ButtonType("Create code", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().addAll(makeType, ButtonType.CANCEL);

        Button makeButton = (Button) getDialogPane().lookupButton(makeType);
        makeButton.addEventFilter(ActionEvent.ACTION, event -> {
            char[] current = currentField.getText().toCharArray();
            try {
                String code = authService.regenerateRecoveryCode(user, current);
                javafx.stage.Window owner = getDialogPane().getScene() == null
                        ? null : getDialogPane().getScene().getWindow();
                RecoveryCodeDialog.present(owner, code, "Your new recovery code",
                        "Write this down and keep it safe. You'll need it if you ever forget your password.");
            } catch (AuthException ex) {
                error.setText(ex.getMessage());
                event.consume();
                Platform.runLater(() -> getDialogPane().getScene().getWindow().sizeToScene());
            } catch (DataAccessException ex) {
                error.setText("Couldn't save the new code. Please try again.");
                event.consume();
            } finally {
                Arrays.fill(current, '\0');
            }
        });

        setResultConverter(buttonType -> buttonType == makeType);
    }
}
