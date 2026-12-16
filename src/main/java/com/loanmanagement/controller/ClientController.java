package com.loanmanagement.controller;

import com.loanmanagement.model.Client;
import com.loanmanagement.service.ClientService;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import java.util.List;
import java.util.function.Consumer;
import java.util.logging.Logger;
import java.util.logging.Level;

public class ClientController {

    private static final Logger LOG =
            Logger.getLogger(ClientController.class.getName());

    private final ClientService clientService;

    @FXML private TextField firstNameField;
    @FXML private TextField lastNameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private Button saveButton;
    @FXML private ProgressIndicator progress;
    @FXML private Label messageLabel;
    @FXML private TableView<Client> clientTable;

    @FXML private TableColumn<Client, Long> idColumn;
    @FXML private TableColumn<Client, String> firstNameColumn;
    @FXML private TableColumn<Client, String> lastNameColumn;
    @FXML private TableColumn<Client, String> emailColumn;
    @FXML private TableColumn<Client, String> phoneColumn;

    public ClientController(ClientService clientService) {
        this.clientService = clientService;
    }

    @FXML
    private void initialize() {
        idColumn.setCellValueFactory(
                c -> new ReadOnlyObjectWrapper<>(c.getValue().getId()));

        firstNameColumn.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().getFirstName()));

        lastNameColumn.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().getLastName()));

        emailColumn.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(c.getValue().getEmail()));

        phoneColumn.setCellValueFactory(
                c -> new ReadOnlyStringWrapper(
                        c.getValue().getPhone() == null
                                ? "" : c.getValue().getPhone()));

        refreshClients();
    }

    @FXML
    private void saveClient() {
        Client client = new Client(
                firstNameField.getText(),
                lastNameField.getText(),
                emailField.getText(),
                phoneField.getText());

        Task<Client> task = new Task<>() {
            @Override
            protected Client call() {
                return clientService.registerClient(client);
            }
        };

        runInBackground(task, "Saving...", saved -> {
            clearForm();
            showMessage("Client saved.", false);
            refreshClients();
        });
    }

    @FXML
    private void refreshClients() {
        Task<List<Client>> task = new Task<>() {
            @Override
            protected List<Client> call() {
                return clientService.findAll();
            }
        };

        runInBackground(task, "Loading...", clients -> {
            clientTable.getItems().setAll(clients);
        });
    }

    private <T> void runInBackground(
            Task<T> task,
            String status,
            Consumer<T> onSuccess) {

        saveButton.setDisable(true);
        progress.setVisible(true);

        task.setOnSucceeded(event -> {
            saveButton.setDisable(false);
            progress.setVisible(false);
            onSuccess.accept(task.getValue());
        });

        task.setOnFailed(event -> {
            saveButton.setDisable(false);
            progress.setVisible(false);

            Throwable error = task.getException();

            if (error instanceof IllegalArgumentException) {
                showMessage(error.getMessage(), true);
            } else {
                LOG.log(Level.SEVERE, status, error);
                showMessage("Database unavailable. Please try again.", true);
            }
        });

        Thread thread = new Thread(task);
        thread.setDaemon(true);
        thread.start();
    }

    private void clearForm() {
        firstNameField.clear();
        lastNameField.clear();
        emailField.clear();
        phoneField.clear();
    }

    private void showMessage(String message, boolean error) {
        messageLabel.setText(message);
        messageLabel.setStyle(error
                ? "-fx-text-fill: red;"
                : "-fx-text-fill: green;");
    }
}