package org.skipass.ui;

import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import org.skipass.billing.Billing;
import org.skipass.exception.DuplicateSubscriptionException;
import org.skipass.exception.InsufficientFundsException;
import org.skipass.exception.InvalidEmailException;
import org.skipass.exception.InvalidSubscriptionException;
import org.skipass.exception.SubscriptionNotFoundException;
import org.skipass.model.CorporateSubscription;
import org.skipass.model.Instructor;
import org.skipass.model.InstructorBooking;
import org.skipass.model.SkiPass;
import org.skipass.model.UserSubscription;

import java.util.List;
import java.util.stream.Collectors;

public class MainController {

    @FXML private TableView<SkiPass> subscriptionsTable;
    @FXML private TableColumn<SkiPass, Void> numberCol;
    @FXML private TableColumn<SkiPass, String> emailCol;
    @FXML private TableColumn<SkiPass, String> phoneCol;
    @FXML private TableColumn<SkiPass, String> ownerCol;
    @FXML private TableColumn<SkiPass, String> typeCol;
    @FXML private TableColumn<SkiPass, String> planCol;
    @FXML private TableColumn<SkiPass, String> priceCol;
    @FXML private TableColumn<SkiPass, String> balanceCol;
    @FXML private TableColumn<SkiPass, String> paidCol;
    @FXML private TableColumn<SkiPass, String> optionsCol;

    @FXML private TextField payEmailField;
    @FXML private TextField depositField;

    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private TextField ownerField;
    @FXML private ComboBox<String> typeCombo;
    @FXML private ComboBox<String> planCombo;
    @FXML private TextField priceField;
    @FXML private TextField balanceField;
    @FXML private TextField licensesField;

    @FXML private CheckBox cb4k;
    @FXML private CheckBox cbNoAds;
    @FXML private CheckBox cbCloud;

    @FXML private Label totalClientsLabel;
    @FXML private Label potentialRevenueLabel;
    @FXML private Label paidRevenueLabel;

    private Billing billing;
    private final ObservableList<SkiPass> tableData = FXCollections.observableArrayList();

    public void setBilling(Billing billing) {
        this.billing = billing;
        refreshData();
    }

    @FXML
    public void initialize() {
        typeCombo.setItems(FXCollections.observableArrayList("USER", "CORPORATE"));
        typeCombo.setValue("USER");
        planCombo.setItems(FXCollections.observableArrayList("1day", "3days", "morning"));
        planCombo.setValue("1day");

        typeCombo.valueProperty().addListener((obs, oldVal, newVal) -> {
            boolean corporate = "CORPORATE".equals(newVal);
            licensesField.setDisable(!corporate);
            if (!corporate) {
                licensesField.setText("1");
            }
        });

        subscriptionsTable.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
            if (newSel != null && newSel.getEmail() != null) {
                payEmailField.setText(newSel.getEmail());
            }
        });

        numberCol.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setText(empty ? null : String.valueOf(getIndex() + 1));
            }
        });

        emailCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        phoneCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getPhone()));
        ownerCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getOwnerName()));
        typeCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue() instanceof CorporateSubscription ? "Корпоративная" : "Личная"));
        planCol.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTariff()));
        priceCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%.2f", c.getValue().calculateBillingPrice())));
        balanceCol.setCellValueFactory(c -> new SimpleStringProperty(
                String.format("%.2f", c.getValue().getBalance())));

        paidCol.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().isPaid() ? "Оплачен" : "Не оплачен"));
        paidCol.setCellFactory(col -> new TableCell<SkiPass, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    if ("Оплачен".equals(item)) {
                        setStyle("-fx-text-fill: green; -fx-font-weight: bold;");
                    } else {
                        setStyle("-fx-text-fill: red; -fx-font-weight: bold;");
                    }
                }
            }
        });

        optionsCol.setCellValueFactory(c -> {
            List<InstructorBooking> options = c.getValue().getInstructorBookings();
            if (options.isEmpty()) {
                return new SimpleStringProperty("-");
            }
            return new SimpleStringProperty(options.stream()
                    .map(b -> b.getInstructor().getName())
                    .collect(Collectors.joining(", ")));
        });

        subscriptionsTable.setItems(tableData);
    }

    @FXML
    private void handleRegister() {
        try {
            String email = emailField.getText().trim();
            String phone = phoneField.getText().trim();
            String owner = ownerField.getText().trim();
            String type = typeCombo.getValue();
            String plan = planCombo.getValue();
            double basePrice = Double.parseDouble(priceField.getText().trim().replace(',', '.'));
            String balanceText = balanceField.getText().trim().replace(',', '.');
            double startBalance = balanceText.isEmpty() ? 0.0 : Double.parseDouble(balanceText);

            SkiPass sub;
            if ("CORPORATE".equals(type)) {
                int licenses = Integer.parseInt(licensesField.getText().trim());
                sub = new CorporateSubscription(owner, "Corporate " + plan, basePrice, plan, licenses);
            } else {
                sub = new UserSubscription(owner, "Pass " + plan, basePrice, plan);
            }
            sub.setPhone(phone);

            if (cb4k.isSelected()) {
                sub.hireInstructor(new Instructor("4K Ultra HD", 200.0), 1);
            }
            if (cbNoAds.isSelected()) {
                sub.hireInstructor(new Instructor("Без рекламы", 100.0), 1);
            }
            if (cbCloud.isSelected()) {
                sub.hireInstructor(new Instructor("Облачное хранилище", 150.0), 1);
            }
            if (startBalance > 0) {
                sub.deposit(startBalance);
            }

            billing.registerSubscription(email, sub);
            clearForm();
            refreshData();
            showAlert(Alert.AlertType.INFORMATION, "Успех", "Подписка для " + email + " зарегистрирована!");

        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Ошибка ввода", "Проверьте числа: цена, баланс и количество лицензий.");
        } catch (InvalidSubscriptionException | DuplicateSubscriptionException | InvalidEmailException
                 | IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка регистрации", e.getMessage());
        }
    }

    @FXML
    private void handlePay() {
        String email = payEmailField.getText().trim();
        if (email.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Внимание", "Выберите клиента в таблице или введите email.");
            return;
        }
        try {
            billing.processPaymentByEmail(email);
            refreshData();
            showAlert(Alert.AlertType.INFORMATION, "Оплата проведена",
                    "Оплата для " + email + " выполнена. Уведомление отправлено.");
        } catch (SubscriptionNotFoundException | InsufficientFundsException | InvalidEmailException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка оплаты", e.getMessage());
        }
    }

    @FXML
    private void handleDeposit() {
        String email = payEmailField.getText().trim();
        if (email.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Внимание", "Выберите клиента в таблице или введите email.");
            return;
        }
        try {
            double amount = Double.parseDouble(depositField.getText().trim().replace(',', '.'));
            billing.depositByEmail(email, amount);
            depositField.clear();
            refreshData();
            showAlert(Alert.AlertType.INFORMATION, "Баланс пополнен", "Баланс клиента " + email + " пополнен на " + amount + " руб.");
        } catch (NumberFormatException e) {
            showAlert(Alert.AlertType.WARNING, "Ошибка ввода", "Введите сумму пополнения числом.");
        } catch (SubscriptionNotFoundException | IllegalArgumentException e) {
            showAlert(Alert.AlertType.ERROR, "Ошибка пополнения", e.getMessage());
        }
    }

    private void refreshData() {
        if (billing == null) {
            return;
        }
        List<SkiPass> all = billing.getAllSubscriptions();
        tableData.setAll(all);
        totalClientsLabel.setText("Клиентов: " + all.size());
        potentialRevenueLabel.setText(String.format("Потенциальная выручка: %.2f руб.",
                all.stream().mapToDouble(SkiPass::calculateBillingPrice).sum()));
        paidRevenueLabel.setText(String.format("Фактическая выручка: %.2f руб.", billing.getPaidRevenue()));
    }

    private void clearForm() {
        emailField.clear();
        phoneField.clear();
        ownerField.clear();
        priceField.clear();
        balanceField.setText("0");
        licensesField.setText("1");
        cb4k.setSelected(false);
        cbNoAds.setSelected(false);
        cbCloud.setSelected(false);
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}