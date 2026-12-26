/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package maintenance.hero_stats;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import maintenance.FXMLDocumentController;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.fxml.Initializable;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.shape.Rectangle;
import javafx.stage.Modality;
import javafx.stage.Stage;
import maintenance.adventurer.FXMLHeroController;
import maintenance.item.ItemModel;

/**
 * FXML Controller class
 *
 * @author User
 */
public class FXMLherostatsController implements Initializable {

    @FXML
    private TableView<hero_statsModel> tbstats;
    @FXML
    private ImageView imgprof;
    @FXML
    private TextField txtid;
    @FXML
    private TextField txtnm;
    @FXML
    private TextField txtrc;
    @FXML
    private TextField txtcs;
    @FXML
    private TextField txtef;
    @FXML
    private Button back;
    @FXML
    private Button next;
    @FXML
    private Button prev;
    @FXML
    private Button first;
    @FXML
    private Button last;
    @FXML
    private TableView<hero_statsModel> tbinfo;
    @FXML
    private TextField txtfr;
    @FXML
    private ImageView special;
    @FXML
    private ImageView headgear;
    @FXML
    private ImageView item;
    @FXML
    private ImageView body;
    @FXML
    private ImageView leggings;
    @FXML
    private ImageView boots;
    @FXML
    private Label STR;
    @FXML
    private Label AGI;
    @FXML
    private Label DEX;
    @FXML
    private Label CON;
    @FXML
    private Label LUK;
    @FXML
    private Label INT;
    @FXML
    private Rectangle infoSQUARE;
    @FXML
    private Label infoHR;
    @FXML
    private Label hp;
    @FXML
    private Label gold;
    @FXML
    private ImageView eqChar;

    /**
     * Initializes the controller class.
     */
    @Override
    public void initialize(URL url, ResourceBundle rb) {
        // TODO
        showinfo();

        tbinfo.getSelectionModel().selectedItemProperty().addListener((obs, oldValue, newValue) -> {
            if (newValue != null) {
                TabletoTxt();
                showstats();
                statsToLabel();
                showEquip();

                showgambar();
            }
        });

        tbinfo.getSelectionModel().selectFirst();

    }

    public void showinfo() {
        ObservableList<hero_statsModel> data = FXMLDocumentController.dtdbhrinf.Load();
        if (data != null) {
            tbinfo.getColumns().clear();
            tbinfo.getItems().clear();
            TableColumn col = new TableColumn("hr_nm");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("hr_nm"));
            tbinfo.getColumns().addAll(col);
            col = new TableColumn("cls");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("hr_cls"));
            tbinfo.getColumns().addAll(col);
            col = new TableColumn("hr_effect");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("hr_effect"));
            tbinfo.getColumns().addAll(col);
            col = new TableColumn("hr_rc");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("hr_rc"));
            tbinfo.getColumns().addAll(col);
            col = new TableColumn("hr_id");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("hr_id"));
            tbinfo.getColumns().addAll(col);
            col = new TableColumn("hr_from");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("hr_from"));
            tbinfo.getColumns().addAll(col);
            col = new TableColumn("bio");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("bio"));
            tbinfo.getColumns().addAll(col);

            tbinfo.setItems(data);
        } else {
            Alert a = new Alert(Alert.AlertType.ERROR, "Data kosong", ButtonType.OK);
            a.showAndWait();
            tbinfo.getScene().getWindow().hide();
        }
    }

    public void showstats() {
        ObservableList<hero_statsModel> data = FXMLDocumentController.dtdbhrs.Load(txtid.getText());
        if (data != null) {
            tbstats.getColumns().clear();
            tbstats.getItems().clear();
            TableColumn col = new TableColumn("STR");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("STR"));
            tbstats.getColumns().addAll(col);
            col = new TableColumn("AGI");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("AGI"));
            tbstats.getColumns().addAll(col);
            col = new TableColumn("DEX");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("DEX"));
            tbstats.getColumns().addAll(col);
            col = new TableColumn("INT");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("INT"));
            tbstats.getColumns().addAll(col);
            col = new TableColumn("CON");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("CON"));
            tbstats.getColumns().addAll(col);
            col = new TableColumn("LUK");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("LUK"));
            tbstats.getColumns().addAll(col);
            col = new TableColumn("HP");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("HP"));
            tbstats.getColumns().addAll(col);
            col = new TableColumn("money");
            col.setCellValueFactory(new PropertyValueFactory<hero_statsModel, String>("money"));
            tbstats.getColumns().addAll(col);

            tbstats.setItems(data);
        } else {
            Alert a = new Alert(Alert.AlertType.ERROR, "Data kosong", ButtonType.OK);
            a.showAndWait();
            tbstats.getScene().getWindow().hide();
        }
    }

    private void TabletoTxt() {
        if (tbinfo.getSelectionModel().getSelectedItem() != null) {
            hero_statsModel r = tbinfo.getSelectionModel().getSelectedItem();
            txtid.setText(r.getHr_id());
            txtnm.setText(r.getHr_nm());
            txtrc.setText(r.getHr_rc());
            txtcs.setText(r.getHr_cls());
            txtef.setText(r.getHr_effect());
            txtfr.setText(r.getHr_from());
            infoHR.setText(r.getBio());
            gold.setText(r.getMoney() + " GS");
        }
    }

    private void statsToLabel() {
        if (tbstats.getItems().isEmpty()) {
            return;
        }
        hero_statsModel i = tbstats.getItems().get(0);
        AGI.setText("AGI :" + i.getAGI());
        DEX.setText("DEX :" + i.getDEX());
        STR.setText("STR :" + i.getSTR());
        INT.setText("INT :" + i.getINT());
        LUK.setText("LUK :" + i.getLUK());
        CON.setText("CON :" + i.getCON());
        hp.setText("" + i.getHP());
    }

    public void showgambar() {
        Image gambar = null;
        try {
            gambar = new Image(new FileInputStream(tbinfo.getSelectionModel().getSelectedItem().getHr_pic()));
        } catch (FileNotFoundException ex) {
            Logger.getLogger(FXMLHeroController.class.getName()).log(Level.SEVERE, null, ex);
        }

        imgprof.setImage(gambar);
    }

    @FXML
    private void backclick(ActionEvent event) {
        back.getScene().getWindow().hide();
    }

    @FXML
    private void nextclick(ActionEvent event) {
        tbinfo.getSelectionModel().selectNext();
        tbinfo.requestFocus();
        showgambar();

    }

    @FXML
    private void prevclick(ActionEvent event) {
        tbinfo.getSelectionModel().selectPrevious();
        tbinfo.requestFocus();
        showgambar();
    }

    @FXML
    private void firstclick(ActionEvent event) {
        tbinfo.getSelectionModel().selectFirst();
        tbinfo.requestFocus();
        showgambar();
    }

    @FXML
    private void lastclick(ActionEvent event) {
        tbinfo.getSelectionModel().selectLast();
        tbinfo.requestFocus();
        showgambar();

    }

    @FXML
    private void infoOUT(MouseEvent event) {
        infoHR.setVisible(false);
        infoSQUARE.setVisible(false);
    }

    @FXML
    private void infoIN(MouseEvent event) {
        infoHR.setVisible(true);
        infoSQUARE.setVisible(true);
    }

    @FXML
    private void equipclick(ActionEvent event) {
        hero_statsModel sel = tbinfo.getSelectionModel().getSelectedItem();
        if (sel == null) {
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("FXMLequip.fxml"));
            Parent root = (Parent) loader.load();
            FXMLequipController c = (FXMLequipController) loader.getController();
            c.execute(sel.getHr_id(), sel.getHr_nm());
            Scene scene = new Scene(root);
            Stage stg = new Stage();
            stg.initModality(Modality.APPLICATION_MODAL);
            stg.setResizable(false);
            stg.setIconified(false);
            stg.setScene(scene);
            stg.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
        showstats();      // hitung ulang stat
        statsToLabel();
        showEquip();      // perbarui gambar slot
    }

    public void showEquip() {
        Map<String, ItemModel> pakai = FXMLDocumentController.dtdbequip.LoadEquipped(txtid.getText());
        Map<String, ImageView> slots = new LinkedHashMap<>();
        slots.put("headgear", headgear);
        slots.put("special", special);
        slots.put("item", item);
        slots.put("body", body);
        slots.put("leggings", leggings);
        slots.put("boots", boots);

        for (Map.Entry<String, ImageView> e : slots.entrySet()) {
            setSlotImage(e.getValue(), e.getKey(), pakai.get(e.getKey()));
        }
        showOverlay(pakai.get("headgear"));
    }

    private void setSlotImage(ImageView iv, String slot, ItemModel it) {
        String path;
        if (it == null || it.getImg_brg() == null || it.getImg_brg().isEmpty()) {
            path = "src/img/" + slot + ".png";
        } else {
            path = it.getImg_brg();
        }
        try {
            iv.setImage(new Image(new FileInputStream(path)));
        } catch (FileNotFoundException ex) {
            iv.setImage(null);
        }
    }

    private void showOverlay(ItemModel hg) {
        eqChar.setImage(null);                       // reset dulu (ganti hero / item dilepas)
        if (hg == null) {
            return;
        }
        boolean pin = "HP001".equals(hg.getItem_id());   // Sky Hairpin
        boolean gls = "HP930".equals(hg.getItem_id());   // Glasses
        if (!pin && !gls) {
            return;
        }

        String id = txtid.getText();
        String file = null;
        if (id.equals("SP00000103")) {                   // Luminael
            file = pin ? "angPin.png" : "angGls.png";
        } else if (id.equals("SP13940408")) {            // Meelisa
            file = pin ? "MelPin.png" : "MelGls.png";
        } else if (id.equals("HL11960223")) {            // Marin
            file = pin ? "marinPin.png" : "marinGls.png";
        } else if (id.equals("MG13960701")) {            // Juni
            file = pin ? "junePin.png" : "juneGls.png";
        } else if (id.equals("DL13550387")) {            // Alya
            file = pin ? "alyaPin.png" : "alyaGls.png";
        }
        if (file == null) {
            return;                                      // hero lain: tidak ada overlay
        }

        try {
            eqChar.setImage(new Image(new FileInputStream("src/img/" + file)));
        } catch (FileNotFoundException ex) {
            eqChar.setImage(null);
        }
    }
}
