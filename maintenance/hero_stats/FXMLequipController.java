/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package maintenance.hero_stats;

import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.ResourceBundle;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.Initializable;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import maintenance.FXMLDocumentController;
import maintenance.item.ItemModel;

/**
 * FXML Controller class
 *
 * @author User
 */
public class FXMLequipController implements Initializable {

    private int money;

    @FXML
    private Label lblhero;
    @FXML
    private ComboBox<ItemModel> cbHeadgear;
    @FXML
    private ComboBox<ItemModel> cbSpecial;
    @FXML
    private ComboBox<ItemModel> cbItem;
    @FXML
    private ComboBox<ItemModel> cbBody;
    @FXML
    private ComboBox<ItemModel> cbLeggings;
    @FXML
    private ComboBox<ItemModel> cbBoots;
    @FXML
    private Button save;
    @FXML
    private Button back;

    /**
     * Initializes the controller class.
     */
    private final Map<String, ComboBox<ItemModel>> combos = new LinkedHashMap<>();
    private String idGuild;
    @FXML
    private Label lblBudget;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        combos.put("headgear", cbHeadgear);
        combos.put("special", cbSpecial);
        combos.put("item", cbItem);
        combos.put("body", cbBody);
        combos.put("leggings", cbLeggings);
        combos.put("boots", cbBoots);
        for (ComboBox<ItemModel> cb : combos.values()) {
            cb.valueProperty().addListener((o, a, b) -> updateBudget());
        }
    }

    private ItemModel kosong() {
        ItemModel k = new ItemModel();   // item_id null = slot kosong
        k.setNm_brg("(Empty)");
        return k;
    }

    public void execute(String id, String nama) {
        idGuild = id;
        lblhero.setText(nama);
        Map<String, ItemModel> pakai = FXMLDocumentController.dtdbequip.LoadEquipped(id);
        money = FXMLDocumentController.dtdbequip.GetMoney(id);

        for (Map.Entry<String, ComboBox<ItemModel>> e : combos.entrySet()) {
            ObservableList<ItemModel> list = FXMLDocumentController.dtdbequip.LoadBySlot(e.getKey());
            list.add(0, kosong());
            e.getValue().setItems(list);

            ItemModel cur = pakai.get(e.getKey());
            ItemModel pilih = list.get(0);
            if (cur != null) {
                for (ItemModel it : list) {
                    if (cur.getItem_id().equals(it.getItem_id())) {
                        pilih = it;
                    }
                }
            }
            e.getValue().setValue(pilih);
        }
    }

    @FXML
    private void saveclick(ActionEvent event) {
    if (totalCost() > money) {
        new Alert(Alert.AlertType.WARNING, "Total harga melebihi uang hero", ButtonType.OK).showAndWait();
        return;
    }
        Map<String, String> pilihan = new LinkedHashMap<>();
        for (Map.Entry<String, ComboBox<ItemModel>> e : combos.entrySet()) {
            ItemModel s = e.getValue().getValue();
            pilihan.put(e.getKey(), s == null ? null : s.getItem_id());
        }
        if (FXMLDocumentController.dtdbequip.Save(idGuild, pilihan)) {
            Alert a = new Alert(Alert.AlertType.INFORMATION, "Equipment saved", ButtonType.OK);
            a.showAndWait();
            back.getScene().getWindow().hide();
        } else {
            Alert a = new Alert(Alert.AlertType.ERROR, "Failed to save equipment", ButtonType.OK);
            a.showAndWait();
        }
    }

    @FXML
    private void backclick(ActionEvent event) {
        back.getScene().getWindow().hide();
    }

    private double totalCost() {
        double t = 0;
        for (ComboBox<ItemModel> cb : combos.values()) {
            ItemModel it = cb.getValue();
            if (it != null && it.getItem_id() != null) {
                t += it.getTarif();
            }
        }
        return t;
    }

    private void updateBudget() {
        double cost = totalCost();
        boolean over = cost > money;
        lblBudget.setText(Math.round(cost) + " / " + money);
        lblBudget.setStyle(over ? "-fx-text-fill: #ff6b6b;" : "");
        save.setDisable(over);
    }
}
