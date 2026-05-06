import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TextField;
import javafx.scene.control.TableView;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.io.BufferedInputStream;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.beans.XMLDecoder;
import java.beans.XMLEncoder;
import java.util.ArrayList;

public class AddressBookController {

    // TABLE COLUMNS
    @FXML
    private TableColumn<Person, String> addressColumn;

    @FXML
    private TableColumn<Person, String> cityColumn;

    @FXML
    private TableColumn<Person, String> firstColumn;

    @FXML
    private TableColumn<Person, String> lastColumn;

    @FXML
    private TableColumn<Person, String> stateColumn;

    @FXML
    private TableColumn<Person, String> zipColumn;

    // TABLE BUTTONS
    @FXML
    private Button clearButton;

    @FXML
    private Button deleteButton;

    @FXML
    private Button findButton;

    @FXML
    private Button updateButton;

    // TEXTFIELDS
    @FXML
    private TextField txtFieldAddress;

    @FXML
    private TextField txtFieldCity;

    @FXML
    private TextField txtFieldFirst;

    @FXML
    private TextField txtFieldLast;

    @FXML
    private TextField txtFieldState;

    @FXML
    private TextField txtFieldZip;

    // TABLEVIEW
    @FXML
    private TableView<Person> tableView;

    // LIST OF PERSONS
    private ObservableList<Person> personList = FXCollections.observableArrayList();

    // XML FILE
    private final String FILE_NAME = "addressbook.xml";

    @FXML
    public void initialize() {
        try {
            // Connect columns to person data
            firstColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getFirstName()));

            lastColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getLastName()));

            addressColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getAddress()));

            cityColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getCity()));

            stateColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getState()));

            zipColumn.setCellValueFactory(data ->
                new SimpleStringProperty(data.getValue().getZip()));

            tableView.setItems(personList);

            createFileIfMissing();
            loadFromXML();

        } catch (Exception e) {
            showError("Initialize error: " + e.getMessage());
        }
    }

    // UPDATE BUTTON
    @FXML
    void handleUpdate() {
        try {
            if (!validateInput()) {
                return;
            }

            Person selected = tableView.getSelectionModel().getSelectedItem();

            if (selected != null) {
                // Modify existing record
                selected.setFirstName(txtFieldFirst.getText().trim());
                selected.setLastName(txtFieldLast.getText().trim());
                selected.setAddress(txtFieldAddress.getText().trim());
                selected.setCity(txtFieldCity.getText().trim());
                selected.setState(txtFieldState.getText().trim().toUpperCase());
                selected.setZip(txtFieldZip.getText().trim());

                tableView.refresh();
            } else {
                // Add new record
                Person p = new Person(
                    txtFieldFirst.getText().trim(),
                    txtFieldLast.getText().trim(),
                    txtFieldAddress.getText().trim(),
                    txtFieldCity.getText().trim(),
                    txtFieldState.getText().trim().toUpperCase(),
                    txtFieldZip.getText().trim()
                );

                personList.add(p);
            }

            saveToXML();
            handleClear();

        } catch (Exception e) {
            showError("Update error: " + e.getMessage());
        }
    }

    // DELETE BUTTON
    @FXML
    void handleDelete() {
        try {
            Person selected = tableView.getSelectionModel().getSelectedItem();

            if (selected != null) {
                personList.remove(selected);
                saveToXML();
                handleClear();
            } else {
                showError("Please select a record to delete.");
            }

        } catch (Exception e) {
            showError("Delete error: " + e.getMessage());
        }
    }

    // FIND BUTTON
    @FXML
    void handleFind() {
        try {
            String search = txtFieldLast.getText().trim().toLowerCase();

            if (search.isEmpty()) {
                showError("Enter a last name to search.");
                return;
            }

            for (Person p : personList) {
                if (p.getLastName().toLowerCase().contains(search)) {
                    tableView.getSelectionModel().select(p);

                    txtFieldFirst.setText(p.getFirstName());
                    txtFieldLast.setText(p.getLastName());
                    txtFieldAddress.setText(p.getAddress());
                    txtFieldCity.setText(p.getCity());
                    txtFieldState.setText(p.getState());
                    txtFieldZip.setText(p.getZip());
                    return;
                }
            }

            showError("No matching last name found.");

        } catch (Exception e) {
            showError("Find error: " + e.getMessage());
        }
    }
// SORT BUTTON
@FXML
void handleSort() {

    personList.sort((p1, p2) ->
        p1.getLastName().compareToIgnoreCase(p2.getLastName()));

    tableView.refresh();
}
    // CLEAR BUTTON
    @FXML
    void handleClear() {
        try {
            txtFieldFirst.clear();
            txtFieldLast.clear();
            txtFieldAddress.clear();
            txtFieldCity.clear();
            txtFieldState.clear();
            txtFieldZip.clear();
            tableView.getSelectionModel().clearSelection();

        } catch (Exception e) {
            showError("Clear error: " + e.getMessage());
        }
    }

    // CREATE EMPTY XML FILE ON FIRST EXECUTION
    private void createFileIfMissing() {
        try {
            File file = new File(FILE_NAME);

            if (!file.exists()) {
                XMLEncoder encoder = new XMLEncoder(
                    new BufferedOutputStream(new FileOutputStream(file))
                );

                encoder.writeObject(new ArrayList<Person>());
                encoder.close();
            }

        } catch (Exception e) {
            showError("File creation error: " + e.getMessage());
        }
    }

    // SAVE TO XML
    private void saveToXML() {
        try {
            ArrayList<Person> tempList = new ArrayList<>(personList);

            XMLEncoder encoder = new XMLEncoder(
                new BufferedOutputStream(new FileOutputStream(FILE_NAME))
            );

            encoder.writeObject(tempList);
            encoder.close();

        } catch (Exception e) {
            showError("Save XML error: " + e.getMessage());
        }
    }

    // LOAD FROM XML
    @SuppressWarnings("unchecked")
    private void loadFromXML() {
        try {
            File file = new File(FILE_NAME);

            if (!file.exists()) {
                return;
            }

            XMLDecoder decoder = new XMLDecoder(
                new BufferedInputStream(new FileInputStream(file))
            );

            ArrayList<Person> tempList = (ArrayList<Person>) decoder.readObject();
            decoder.close();

            personList.clear();
            personList.addAll(tempList);

        } catch (Exception e) {
            showError("Load XML error: " + e.getMessage());
        }
    }

    // VALIDATE INPUT WITH REGEX
    private boolean validateInput() {
        String first = txtFieldFirst.getText().trim();
        String last = txtFieldLast.getText().trim();
        String state = txtFieldState.getText().trim();
        String zip = txtFieldZip.getText().trim();

        if (!first.matches("[A-Za-z]+")) {
            showError("First name must contain letters only.");
            return false;
        }

        if (!last.matches("[A-Za-z]+")) {
            showError("Last name must contain letters only.");
            return false;
        }

        if (!state.matches("[A-Za-z]{2}")) {
            showError("State must be exactly two letters.");
            return false;
        }

        if (!zip.matches("\\d{5}|\\d{5}-\\d{4}")) {
            showError("Zip must be 5 digits or 5 digits plus 4.");
            return false;
        }

        return true;
    }

    // SHOW ERROR MESSAGE
    private void showError(String message) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("Error");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
