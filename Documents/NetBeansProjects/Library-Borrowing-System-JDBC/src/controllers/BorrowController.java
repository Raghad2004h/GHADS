package controllers;

import dao.BookDAO;
import dao.BorrowDAO;
import dao.StudentDAO;
import java.net.URL;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.ResourceBundle;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import models.Borrow;

/**
 *
 * @author raghad
 */
public class BorrowController implements Initializable {

    @FXML
    private ComboBox<Integer> booksCombobox;
    @FXML
    private ComboBox<Integer> studentsCombobox;
    @FXML
    private DatePicker borrowDate;
    @FXML
    private DatePicker returnDate;
    @FXML
    private CheckBox status;
    @FXML
    private TableView<Borrow> table;
    @FXML
    private TableColumn<Borrow, Integer> borrowIdTC;
    @FXML
    private TableColumn<Borrow, Integer> bookIdTC;
    @FXML
    private TableColumn<Borrow, Integer> studentIdTC;
    @FXML
    private TableColumn<Borrow, String> borrowDateTC;
    @FXML
    private TableColumn<Borrow, String> returnDateTC;
    @FXML
    private TableColumn<Borrow, Boolean> statusTC;
    BookDAO bookdao = new BookDAO();
    StudentDAO studentdao = new StudentDAO();
    BorrowDAO borrowdao = new BorrowDAO();

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        borrowIdTC.setCellValueFactory(new PropertyValueFactory<>("borrowId"));
        bookIdTC.setCellValueFactory(new PropertyValueFactory<>("bookId"));
        studentIdTC.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        borrowDateTC.setCellValueFactory(new PropertyValueFactory<>("borrowDate"));
        returnDateTC.setCellValueFactory(new PropertyValueFactory<>("returnDate"));
        statusTC.setCellValueFactory(new PropertyValueFactory<>("status"));

        List<Integer> ids = bookdao.getAllbooksids();
        booksCombobox.getItems().addAll(ids);

        List<Integer> student_ids = studentdao.getAllStudentsids();
        studentsCombobox.getItems().addAll(student_ids);

        table.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue == null) {
                        return;
                    }
                    booksCombobox.setValue(newValue.getBookId());
                    studentsCombobox.setValue(newValue.getStudentId());
                    borrowDate.setValue(LocalDate.parse(newValue.getBorrowDate()));
                    String rd = newValue.getReturnDate();
                    if (rd != null) {
                        returnDate.setValue(LocalDate.parse(rd));
                    } else {
                        returnDate.setValue(null);
                    }
                    status.setSelected(newValue.getStatus());

                }
        );

    }

    @FXML
    private void viewHandle(ActionEvent event) {
        List<Borrow> borrows = borrowdao.findAll();
        table.getItems().setAll(borrows);
    }

    @FXML
    private void borrowHandle(ActionEvent event) {
        if (borrowValidor()) {
            Integer book_id = booksCombobox.getSelectionModel().getSelectedItem();
            Integer student_id = studentsCombobox.getSelectionModel().getSelectedItem();
            String bd = borrowDate.getValue().toString();
            Borrow b = new Borrow(student_id, book_id, bd);
            boolean success = borrowdao.insertOne(b);
            if (success) {
                clear();
                viewHandle(event);
                showInfoAlert("success", "BorrowAdded Successfully");
            }
        } else {

            showWarningAlert(
                    "Invalid input",
                    "Missing Data",
                    "Please select book id , student id and borrow date"
            );

        }

    }

    @FXML
    private void returnHandle(ActionEvent event) {
        Borrow b = table.getSelectionModel().getSelectedItem();
        if (b == null) {
            showWarningAlert("No Selection", "No Record Selected",
                    "please select a borrow record from the table");
        } else {
            if (returnDate.getValue() == null || !status.isSelected()) {
                showWarningAlert("invalid Input", "Missing data",
                        "please select both return date and status");
            } else {
                b.setReturnDate(returnDate.getValue().toString());
                b.setStatus(status.isSelected());
                boolean success = borrowdao.updateOne(b);
                if (success) {
                    showInfoAlert("success", "book returned successfully");
                    clear();
                    viewHandle(event);
                }
            }
        }

    }

    @FXML
    private void deleteHandle(ActionEvent event) {
        Borrow b = table.getSelectionModel().getSelectedItem();
        if (b == null) {
            showWarningAlert("No Selection", "No Record Selected",
                    "please select a borrow record from the table");
        } else {
            if (showConfirmationAlert("Delete Confirmation",
                     "Are you sure",
                    "Do you want to delete this borrow record")) {
                borrowdao.deleteOne(b);
                viewHandle(event);
                clear();
            }
        }
    }

    @FXML
    private void borrowedBooksHandle(ActionEvent event) {
        // جلب كل السجلات وفلترتها لعرض الكتب المستعارة حالياً فقط (التي لم تُسترجع بعد Status = false)
        List<Borrow> allBorrows = borrowdao.findAll();

        // استخدام Streams لفلترة الكتب غير المسترجعة
        List<Borrow> currentlyBorrowed = allBorrows.stream()
                .filter(b -> !b.getStatus()) // تعني status == false
                .toList();

        if (currentlyBorrowed.isEmpty()) {
            showWarningAlert("No Data", "No Active Borrows", "There are no currently borrowed books.");
        }

        table.getItems().setAll(currentlyBorrowed);
    }

    @FXML
    private void searchbyIds(ActionEvent event) {
        Integer selectedBookId = booksCombobox.getValue();
        Integer selectedStudentId = studentsCombobox.getValue();

        // التأكد من أن المستخدم اختار قيمة واحدة على الأقل للبحث بناءً عليها
        if (selectedBookId == null && selectedStudentId == null) {
            showWarningAlert("Selection Missing", "Empty Search Criteria",
                    "Please select either a Book ID or a Student ID (or both) to search.");
            return;
        }

        // جلب جميع البيانات وعمل فلترة بناءً على الاختيارات
        List<Borrow> allBorrows = borrowdao.findAll();

        List<Borrow> searchResults = allBorrows.stream()
                .filter(b -> {
                    boolean match = true;

                    // استخدام == بدلاً من .equals لمقارنة قيم الـ IDs الرقمية
                    if (selectedBookId != null) {
                        match = match && (b.getBookId() == selectedBookId.intValue());
                    }
                    if (selectedStudentId != null) {
                        match = match && (b.getStudentId() == selectedStudentId.intValue());
                    }
                    return match;
                })
                .toList();

        if (searchResults.isEmpty()) {
            showWarningAlert("No Results", "No Match Found", "No records found matching the selected IDs.");
        }

        table.getItems().setAll(searchResults);
    }

    private void showWarningAlert(String title, String header, String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();

    }

    private void showInfoAlert(String title, String message) {

        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean borrowValidor() {
        if (booksCombobox.getValue() == null || studentsCombobox.getValue() == null
                || borrowDate.getValue() == null) {
            return false;
        }
        return true;

    }

    private void clear() {
        booksCombobox.setValue(null);
        studentsCombobox.setValue(null);
        borrowDate.setValue(null);
        returnDate.setValue(null);
        status.setSelected(false);

    }

    private boolean showConfirmationAlert(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        if (result.isPresent() && result.get() == ButtonType.OK) {
            return true;
        }
        return false;
    }

}
