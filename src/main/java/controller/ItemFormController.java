package controller;

import com.jfoenix.controls.JFXTextField;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Stage;
import model.ItemInfo;

import java.io.IOException;
import java.net.URL;
import java.sql.*;
import java.util.ResourceBundle;

public class ItemFormController implements Initializable {

    @FXML
    private TableColumn<?, ?> colDescription;

    @FXML
    private TableColumn<?, ?> colItemCode;

    @FXML
    private TableColumn<?, ?> colPackSize;

    @FXML
    private TableColumn<?, ?> colQtyOnHand;

    @FXML
    private TableColumn<?, ?> colUnitPrice;

    @FXML
    private TableView<ItemInfo> tblItem;

    @FXML
    private JFXTextField txtDescription;

    @FXML
    private JFXTextField txtItemCode;

    @FXML
    private JFXTextField txtPackSize;

    @FXML
    private JFXTextField txtQtyOnHand;

    @FXML
    private JFXTextField txtUnitPrice;

    @FXML
    void btnADDOnAction(ActionEvent event) {
        try (Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/thogakade", "root", "1234")) {


            String SQL = "INSERT INTO item VALUES (?,?,?,?,?)";
            PreparedStatement pst = connection.prepareStatement(SQL);


            pst.setString(1, txtItemCode.getText());
            pst.setString(2, txtDescription.getText());
            pst.setString(3, txtPackSize.getText());
            pst.setDouble(4, Double.parseDouble(txtUnitPrice.getText()));
            pst.setInt(5, Integer.parseInt(txtQtyOnHand.getText()));


            pst.executeUpdate();
            System.out.println("Item Added Successfully!");


        } catch (SQLException e) {
            e.printStackTrace();
        }
    }



    @FXML
    void btnBacktoCustomerPageOnAction(ActionEvent event) {
        try {
            AnchorPane parent = FXMLLoader.load(getClass().getResource("/view/customer_management.fxml"));
            Scene scene = new Scene(parent);
            Stage stage = (Stage) txtItemCode.getScene().getWindow(); // current window
            stage.setScene(scene);
            stage.show();

            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Back to Customer");
            alert.setHeaderText(null);
            alert.setContentText("Back to Customer Page");
            alert.showAndWait();

        } catch (IOException e) {
            e.printStackTrace();
        }
    }



    @FXML
    void btnReloadOnAction(ActionEvent event) {
        ObservableList<ItemInfo> itemInfos = FXCollections.observableArrayList();


        try {
            Connection connection = DriverManager.getConnection("jdbc:mysql://localhost:3306/thogakade", "root", "1234");
            PreparedStatement preparedStatement = connection.prepareStatement("SELECT * FROM item");
            ResultSet resultSet = preparedStatement.executeQuery();
            System.out.println(resultSet);


            while (resultSet.next()) {
                ItemInfo itemInfo = new ItemInfo(
                        resultSet.getString("itemCode"),
                        resultSet.getString("description"),
                        resultSet.getString("PackSize"),
                        resultSet.getDouble("unitPrice"),
                        resultSet.getInt("qtyOnHand")
                );
                itemInfos.add(itemInfo);


            }
            Alert alert = new Alert(Alert.AlertType.INFORMATION);
            alert.setTitle("Item Added");
            alert.setHeaderText(null);
            alert.setContentText("Item Added Successfully!");
            alert.showAndWait();


        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
        colItemCode.setCellValueFactory(new PropertyValueFactory<>("itemCode"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colPackSize.setCellValueFactory(new PropertyValueFactory<>("PackSize"));
        colUnitPrice.setCellValueFactory(new PropertyValueFactory<>("UnitPrice"));
        colQtyOnHand.setCellValueFactory(new PropertyValueFactory<>("UnitPrice"));


        tblItem.setItems(itemInfos);
    }





    @FXML
    void btnUpdateOnAction(ActionEvent event) {
        String ItemCode = txtItemCode.getText();
        String Description = txtDescription.getText();
        String PackSize = txtPackSize.getText();


        int QtyOnHand;
        double UnitPrice;


        try {
            QtyOnHand = Integer.parseInt(txtQtyOnHand.getText());
            UnitPrice = Double.parseDouble(txtUnitPrice.getText());
        } catch (NumberFormatException e) {
            new Alert(Alert.AlertType.ERROR, "QtyOnHand must be an integer and UnitPrice must be a number!").show();
            return;
        }


        String SQL = "UPDATE item SET Description=?, PackSize=?, UnitPrice=?, QtyOnHand=? WHERE ItemCode=?";


        try (Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/thogakade", "root", "1234")) {


            PreparedStatement pst = connection.prepareStatement(SQL);
            pst.setString(1, Description);
            pst.setString(2, PackSize);
            pst.setDouble(3, UnitPrice);
            pst.setInt(4, QtyOnHand);
            pst.setString(5, ItemCode);


            int affectedRows = pst.executeUpdate();
            if (affectedRows > 0) {
                new Alert(Alert.AlertType.INFORMATION, "Item Updated Successfully!").show();
            } else {
                new Alert(Alert.AlertType.WARNING, "ItemCode not found!").show();
            }


        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }




    @FXML
    void btndeleteOnAction(ActionEvent event) {
        String ItemCode = txtItemCode.getText();
        if (ItemCode.isEmpty()) {
            new Alert(Alert.AlertType.WARNING, "Please select an Item to delete!").show();
            return;
        }

        String SQL = "DELETE FROM item WHERE itemCode=?";
        try (Connection connection = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/thogakade", "root", "1234")) {

            PreparedStatement pst = connection.prepareStatement(SQL);
            pst.setString(1, ItemCode);

            int rows = pst.executeUpdate();
            if (rows > 0) {
                new Alert(Alert.AlertType.INFORMATION, "Item Deleted Successfully!").show();

                // Clear textfields
                txtItemCode.clear();
                txtDescription.clear();
                txtPackSize.clear();
                txtUnitPrice.clear();
                txtQtyOnHand.clear();
            } else {
                new Alert(Alert.AlertType.WARNING, "ItemCode not found!").show();
            }

        } catch (SQLException e) {
            new Alert(Alert.AlertType.ERROR, e.getMessage()).show();
        }
    }



    @Override
    public void initialize(URL url, ResourceBundle resourceBundle) {
        colItemCode.setCellValueFactory(new PropertyValueFactory<>("itemCode"));
        colDescription.setCellValueFactory(new PropertyValueFactory<>("description"));
        colPackSize.setCellValueFactory(new PropertyValueFactory<>("packSize"));
        colUnitPrice.setCellValueFactory(new PropertyValueFactory<>("unitPrice"));
        colQtyOnHand.setCellValueFactory(new PropertyValueFactory<>("qtyOnHand"));



        // Row click to load data into textfields
        tblItem.setOnMouseClicked(event -> {
            ItemInfo selectedItem = tblItem.getSelectionModel().getSelectedItem();
            if (selectedItem != null) {
                txtItemCode.setText(selectedItem.getItemCode());
                txtDescription.setText(selectedItem.getDescription());
                txtPackSize.setText(selectedItem.getPackSize());
                txtUnitPrice.setText(String.valueOf(selectedItem.getUnitPrice()));
                txtQtyOnHand.setText(String.valueOf(selectedItem.getQtyOnHand()));
            }
        });
    }


}
