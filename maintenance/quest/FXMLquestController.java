/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/javafx/FXMLController.java to edit this template
 */
package maintenance.quest;

import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.net.URL;
import java.util.ResourceBundle;
import javafx.fxml.Initializable;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ProgressBar;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;
import maintenance.FXMLDocumentController;
import maintenance.hero_stats.hero_statsModel;

/**
 * FXML Controller class
 *
 * @author User
 */
public class FXMLquestController implements Initializable {

    private static final double SEC_PER_DIFF = 30;
    private static final double SEC_PER_MILE = 0.5;
    private static final double POWER_PER_DIFF = 100;
    private static final double MIN_RATIO = 0.5;
    private static final double MAX_RATIO = 2.0;
    private static final double TIME_SCALE = 0.1;   // nanti jadiin 1.0

    private static final List<String> BLOCKED_IDS
            = Arrays.asList("RG09800101", "DL09800101", "DF00000704");
    private static final List<String> BLOCKED_NAMES
            = Arrays.asList("Jane Doe", "John Doe", "Astraeilon Arion");
    @FXML
    private Button start;
    @FXML
    private Button back;
    @FXML
    private Label lblQuestInfo;
    @FXML
    private Label lblEstimate;
    @FXML
    private Label lblTime;
    @FXML
    private Label lblResult;
    @FXML
    private ProgressBar pbQuest;
    @FXML
    private TableView<QuestLogModel> tblog;
    @FXML
    private ComboBox<QuestModel> cbQuest;
    @FXML
    private ComboBox<hero_statsModel> cbHero1;
    @FXML
    private ComboBox<hero_statsModel> cbHero2;
    @FXML
    private ComboBox<hero_statsModel> cbHero3;

    private ObservableList<hero_statsModel> heroes;
    private Timeline timer;
    private boolean running = false;
    private long startNano;
    private int curDurasi, curPower;
    private QuestModel curQuest;
    private hero_statsModel[] curParty;
    @FXML
    private Button logview;
    @FXML
    private Rectangle logRect;
    @FXML
    private ImageView loglogo;
    @FXML
    private Label LogText;
    @FXML
    private Button logClose;
    @FXML
    private Label lblDesc;
    @FXML
    private ImageView imgRegion;

    @Override
    public void initialize(URL url, ResourceBundle rb) {
        cbQuest.setItems(FXMLDocumentController.dtdbquest.Load());

        heroes = FXMLDocumentController.dtdbhrinf.Load();
        if (heroes == null) {
            heroes = FXCollections.observableArrayList();
        }
        aturCombo(cbHero1);
        aturCombo(cbHero2);
        aturCombo(cbHero3);

        pbQuest.setProgress(0);
        lblTime.setText("--:--");
        lblResult.setText("");
        lblEstimate.setText("-");
        showLog();
    }

    private boolean diblokir(hero_statsModel h) {
        return BLOCKED_IDS.contains(h.getHr_id()) || BLOCKED_NAMES.contains(h.getHr_nm());
    }

    private void aturCombo(ComboBox<hero_statsModel> cb) {
        cb.setItems(heroes);
        cb.setCellFactory(lv -> new ListCell<hero_statsModel>() {
            @Override
            protected void updateItem(hero_statsModel h, boolean empty) {
                super.updateItem(h, empty);
                if (empty || h == null) {
                    setText(null);
                    setDisable(false);
                } else {
                    setText(h.getHr_nm());
                    setDisable(diblokir(h));
                }
            }
        });
    }

    private int powerOf(hero_statsModel h) {
        ObservableList<hero_statsModel> l = FXMLDocumentController.dtdbhrs.Load(h.getHr_id());
        if (l == null || l.isEmpty()) {
            return 0;
        }
        hero_statsModel s = l.get(0);
        return s.getSTR() + s.getAGI() + s.getDEX() + s.getINT() + s.getCON() + s.getLUK();
    }

    private int hitungDurasi(QuestModel q, int power) {
        double base = (q.getDifficulty() * SEC_PER_DIFF + q.getDistance() * SEC_PER_MILE) * TIME_SCALE;
        double ratio = power / (q.getDifficulty() * POWER_PER_DIFF);
        ratio = Math.max(MIN_RATIO, Math.min(MAX_RATIO, ratio));
        return (int) Math.max(10 * TIME_SCALE, Math.round(base / ratio));
    }

    private String formatWaktu(int detik) {
        return String.format("%02d:%02d", detik / 60, detik % 60);
    }

    @FXML
    private void selectionchange(ActionEvent event) {
        QuestModel q = cbQuest.getValue();
        if (event.getSource() == cbQuest) {
            showRegionImage(q);
        }
        if (q != null) {
            lblQuestInfo.setText("Difficulty " + q.getDifficulty() + "/10  |  "
                    + q.getChk_name() + "  |  " + q.getDistance() + " Miles  |  Reward "
                    + q.getReward() + " / hero");
        }
        hero_statsModel a = cbHero1.getValue();
        hero_statsModel b = cbHero2.getValue();
        hero_statsModel c = cbHero3.getValue();
        if (q == null || a == null || b == null || c == null) {
            lblEstimate.setText("-");
            return;
        }
        int power = powerOf(a) + powerOf(b) + powerOf(c);
        lblEstimate.setText(formatWaktu(hitungDurasi(q, power)) + "  (power " + power + ")");
        lblDesc.setText(q.getDescrp());
    }

    @FXML
    private void startclick(ActionEvent event) {
        QuestModel q = cbQuest.getValue();
        hero_statsModel[] party = {cbHero1.getValue(), cbHero2.getValue(), cbHero3.getValue()};

        if (q == null || party[0] == null || party[1] == null) {
            new Alert(Alert.AlertType.WARNING, "Pilih quest dan 3 hero berbeda", ButtonType.OK).showAndWait();
            return;
        }
        HashSet<String> unik = new HashSet<>();
        for (hero_statsModel h : party) {
            unik.add(h.getHr_id());
        }
        if (unik.size() < 3) {
            new Alert(Alert.AlertType.WARNING, "Hero dalam party tidak boleh sama", ButtonType.OK).showAndWait();
            return;
        }
        for (hero_statsModel h : party) {
            if (diblokir(h)) {
                new Alert(Alert.AlertType.WARNING, h.getHr_nm() + " tidak bisa ikut quest", ButtonType.OK).showAndWait();
                return;
            }
        }

        curQuest = q;
        curParty = party;
        curPower = powerOf(party[0]) + powerOf(party[1]) + powerOf(party[2]);
        curDurasi = hitungDurasi(q, curPower);

        running = true;
        setLocked(true);
        lblResult.setText("");
        pbQuest.setProgress(0);
        lblTime.setText(formatWaktu(curDurasi));

        startNano = System.nanoTime();
        timer = new Timeline(new KeyFrame(Duration.millis(100), e -> tick()));
        timer.setCycleCount(Timeline.INDEFINITE);
        timer.play();
    }

    private void tick() {
        double elapsed = (System.nanoTime() - startNano) / 1_000_000_000.0;
        double p = Math.min(1.0, elapsed / curDurasi);
        pbQuest.setProgress(p);
        lblTime.setText(formatWaktu(Math.max(0, (int) Math.ceil(curDurasi - elapsed))));
        if (p >= 1.0) {
            finish();
        }
    }

    private void finish() {
        timer.stop();
        running = false;
        pbQuest.setProgress(1.0);
        lblTime.setText("00:00");
        lblResult.setText("QUEST COMPLETE");

        String[] ids = {curParty[0].getHr_id(), curParty[1].getHr_id(), curParty[2].getHr_id()};
        String nama = curParty[0].getHr_nm() + ", " + curParty[1].getHr_nm() + ", " + curParty[2].getHr_nm();
        boolean ok = FXMLDocumentController.dtdbquest.InsertLog(curQuest, ids, nama, curPower, curDurasi);
        showLog();
        setLocked(false);

        // showAndWait tidak boleh dipanggil langsung dari dalam animasi
        Platform.runLater(() -> {
            Alert a = ok
                    ? new Alert(Alert.AlertType.INFORMATION, "Quest complete!\n" + curQuest.getNm_quest(), ButtonType.OK)
                    : new Alert(Alert.AlertType.ERROR, "Quest completed, but log failed to save", ButtonType.OK);
            a.showAndWait();
        });
    }

    private void setLocked(boolean locked) {
        cbQuest.setDisable(locked);
        cbHero1.setDisable(locked);
        cbHero2.setDisable(locked);
        cbHero3.setDisable(locked);
        start.setDisable(locked);
    }

    public boolean canClose() {
        if (!running) {
            return true;
        }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Quest masih berjalan. Batalkan dan tutup?", ButtonType.YES, ButtonType.NO);
        a.showAndWait();
        if (a.getResult() == ButtonType.YES) {
            timer.stop();
            running = false;
            return true;
        }
        return false;
    }

    @FXML
    private void backclick(ActionEvent event) {
        if (canClose()) {
            back.getScene().getWindow().hide();
        }
    }

    public void showLog() {
        ObservableList<QuestLogModel> data = FXMLDocumentController.dtdbquest.LoadLog();
        tblog.getColumns().clear();
        tblog.getItems().clear();
        TableColumn col = new TableColumn("Quest");
        col.setCellValueFactory(new PropertyValueFactory<QuestLogModel, String>("quest_nm"));
        tblog.getColumns().addAll(col);
        col = new TableColumn("Diff");
        col.setCellValueFactory(new PropertyValueFactory<QuestLogModel, String>("difficulty"));
        tblog.getColumns().addAll(col);
        col = new TableColumn("Party");
        col.setCellValueFactory(new PropertyValueFactory<QuestLogModel, String>("party"));
        tblog.getColumns().addAll(col);
        col = new TableColumn("Power");
        col.setCellValueFactory(new PropertyValueFactory<QuestLogModel, String>("party_power"));
        tblog.getColumns().addAll(col);
        col = new TableColumn("Sec");
        col.setCellValueFactory(new PropertyValueFactory<QuestLogModel, String>("duration_sec"));
        tblog.getColumns().addAll(col);
        col = new TableColumn("Finished");
        col.setCellValueFactory(new PropertyValueFactory<QuestLogModel, String>("finished_at"));
        tblog.getColumns().addAll(col);
        col = new TableColumn("Reward");
        col.setCellValueFactory(new PropertyValueFactory<QuestLogModel, String>("reward"));
        tblog.getColumns().addAll(col);
        tblog.setItems(data);
    }

    @FXML
    private void logclick(ActionEvent event) {
        tblog.setVisible(true);
        tblog.setDisable(false);
        logRect.setVisible(true);
        logRect.setDisable(false);
        loglogo.setVisible(true);
        loglogo.setDisable(false);
        LogText.setVisible(true);
        LogText.setDisable(false);
        logClose.setVisible(true);
        logClose.setDisable(false);
    }

    @FXML
    private void logCloseclick(ActionEvent event) {
        tblog.setVisible(false);
        tblog.setDisable(true);
        logRect.setVisible(false);
        logRect.setDisable(true);
        loglogo.setVisible(false);
        loglogo.setDisable(true);
        LogText.setVisible(false);
        LogText.setDisable(true);
        logClose.setVisible(false);
        logClose.setDisable(true);
    }

    private void showRegionImage(QuestModel q) {
        if (q == null || q.getMap_img() == null || q.getMap_img().isEmpty()) {
            imgRegion.setImage(null);
            return;
        }
        try {
            imgRegion.setImage(new Image(new FileInputStream(q.getMap_img())));
        } catch (FileNotFoundException ex) {
            imgRegion.setImage(null);
        }
    }
}
