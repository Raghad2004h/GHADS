package controllers;

import dao.EnrollmentDAO;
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
import javafx.scene.control.DatePicker;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import models.Enrollment;

/**
 * @author raghad haniya 220221528
 */
public class EnrollmentController implements Initializable {

    @FXML
    private TextField studentIdField;
    @FXML
    private TextField courseIdField;
    @FXML
    private DatePicker enrollmentDate;
    @FXML
    private TableView<Enrollment> table;
    @FXML
    private TableColumn<Enrollment, Integer> enrollmentIdTC;
    @FXML
    private TableColumn<Enrollment, Integer> studentIdTC;
    @FXML
    private TableColumn<Enrollment, Integer> courseIdTC;
    @FXML
    private TableColumn<Enrollment, String> enrollmentDateTC;

    EnrollmentDAO enrollmentdao = new EnrollmentDAO();

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // ربط الأعمدة بالـ Getters داخل الـ Model
        enrollmentIdTC.setCellValueFactory(new PropertyValueFactory<>("enrollmentId"));
        studentIdTC.setCellValueFactory(new PropertyValueFactory<>("studentId"));
        courseIdTC.setCellValueFactory(new PropertyValueFactory<>("courseId"));
        enrollmentDateTC.setCellValueFactory(new PropertyValueFactory<>("enrollmentDate"));

        // عند تحديد صف من الجدول يتم عرض بياناته في الحقول تلقائياً
        table.getSelectionModel().selectedItemProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue == null) {
                        return;
                    }

                    studentIdField.setText(String.valueOf(newValue.getStudentId()));
                    courseIdField.setText(String.valueOf(newValue.getCourseId()));
                    enrollmentDate.setValue(LocalDate.parse(newValue.getEnrollmentDate()));
                }
        );

        // تفعيل العرض التلقائي فور تشغيل التطبيق دون الحاجة لضغط زر
        viewHandle(null);
    }

    @FXML
    private void viewHandle(ActionEvent event) {
        List<Enrollment> enrollments = enrollmentdao.findAll();
        if (enrollments != null) {
            table.setItems(javafx.collections.FXCollections.observableArrayList(enrollments));
        }
    }

    @FXML
    private void addHandle(ActionEvent event) {
        if (validateInputs()) {
            // التعديل هنا ليكون متوافقاً مع الـ primitive int
            int student_id = Integer.parseInt(studentIdField.getText().trim());
            int course_id = Integer.parseInt(courseIdField.getText().trim());
            String date = enrollmentDate.getValue().toString();

            Enrollment e = new Enrollment(student_id, course_id, date);

            boolean success = enrollmentdao.insertOne(e);

            if (success) {
                clear();
                viewHandle(event);
                showInfoAlert("Success", "Enrollment Added Successfully");
            } else {
                showWarningAlert("Duplicate", "Enrollment Exists", "Student already enrolled in this course");
            }
        } else {
            showWarningAlert("Invalid Input", "Missing Data", "Please fill all fields");
        }
    }

    @FXML
    private void updateHandle(ActionEvent event) {
        Enrollment e = table.getSelectionModel().getSelectedItem();

        if (e == null) {
            showWarningAlert("No Selection", "No Record Selected", "Please select a row from table");
        } else {
            e.setEnrollmentDate(enrollmentDate.getValue().toString());
            boolean success = enrollmentdao.updateOne(e);

            if (success) {
                showInfoAlert("Success", "Enrollment Updated Successfully");
                clear();
                viewHandle(event);
            }
        }
    }

    @FXML
    private void deleteHandle(ActionEvent event) {
        Enrollment e = table.getSelectionModel().getSelectedItem();

        if (e == null) {
            showWarningAlert("No Selection", "No Record Selected", "Please select a row from table");
        } else {
            if (showConfirmationAlert("Delete Confirmation", "Are you sure?", "Do you want to delete this enrollment?")) {
                enrollmentdao.deleteOne(e);
                clear();
                viewHandle(event);
            }
        }
    }

    private boolean validateInputs() {
        return !studentIdField.getText().isEmpty()
                && !courseIdField.getText().isEmpty()
                && enrollmentDate.getValue() != null;
    }

    private void clear() {
        studentIdField.clear();
        courseIdField.clear();
        enrollmentDate.setValue(null);
    }

    private void showWarningAlert(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private void showInfoAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    private boolean showConfirmationAlert(String title, String header, String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle(title);
        alert.setHeaderText(header);
        alert.setContentText(message);
        Optional<ButtonType> result = alert.showAndWait();
        return result.isPresent() && result.get() == ButtonType.OK;
    }
}
