/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package maintenance.quest;

import java.sql.ResultSet;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import maintenance.Connection;

/**
 *
 * @author User
 */
public class DBQuest {

    public ObservableList<QuestModel> Load() {
        ObservableList<QuestModel> data = FXCollections.observableArrayList();
        Connection con = new Connection();
        try {
            con.openConnect();
            con.statement = con.dbKoneksi.createStatement();
            ResultSet rs = con.statement.executeQuery(
                    "select q.id_quest, q.nm_quest, q.difficulty, q.region, q.descrp, "
                    + "m.chk_name, m.map_img, q.reward, m.distance "
                    + "from quest q join map_reg m on q.region = m.id_chkpoint "
                    + "order by q.difficulty, q.nm_quest");
            while (rs.next()) {
                QuestModel d = new QuestModel();
                d.setId_quest(rs.getString("id_quest"));
                d.setNm_quest(rs.getString("nm_quest"));
                d.setDifficulty(rs.getInt("difficulty"));
                d.setRegion(rs.getString("region"));
                d.setDescrp(rs.getString("descrp"));
                d.setChk_name(rs.getString("chk_name"));
                d.setDistance(rs.getDouble("distance"));
                d.setReward(rs.getInt("reward"));
                d.setMap_img(rs.getString("map_img"));
                data.add(d);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            con.closeConnect();
        }
        return data;
    }

    public ObservableList<QuestLogModel> LoadLog() {
        ObservableList<QuestLogModel> data = FXCollections.observableArrayList();
        Connection con = new Connection();
        try {
            con.openConnect();
            con.statement = con.dbKoneksi.createStatement();
            ResultSet rs = con.statement.executeQuery(
                    "select id_log, quest_nm, difficulty, party, party_power, reward, duration_sec, "
                    + "date_format(finished_at, '%d-%m-%Y %H:%i') as finished_at "
                    + "from quest_log order by id_log desc");
            while (rs.next()) {
                QuestLogModel d = new QuestLogModel();
                d.setId_log(rs.getInt("id_log"));
                d.setQuest_nm(rs.getString("quest_nm"));
                d.setDifficulty(rs.getInt("difficulty"));
                d.setParty(rs.getString("party"));
                d.setParty_power(rs.getInt("party_power"));
                d.setDuration_sec(rs.getInt("duration_sec"));
                d.setFinished_at(rs.getString("finished_at"));
                d.setReward(rs.getInt("reward"));
                data.add(d);
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            con.closeConnect();
        }
        return data;
    }

    public boolean InsertLog(QuestModel q, String[] heroIds, String party, int power, int durasi) {
        boolean berhasil = false;
        Connection con = new Connection();
        try {
            con.openConnect();
            con.dbKoneksi.setAutoCommit(false);
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                    "insert into quest_log (id_quest, quest_nm, difficulty, hero1, hero2, hero3, "
                    + "party, party_power, reward, duration_sec) values (?,?,?,?,?,?,?,?,?,?)");
            con.preparedStatement.setString(1, q.getId_quest());
            con.preparedStatement.setString(2, q.getNm_quest());
            con.preparedStatement.setInt(3, q.getDifficulty());
            con.preparedStatement.setString(4, heroIds[0]);
            con.preparedStatement.setString(5, heroIds[1]);
            con.preparedStatement.setString(6, heroIds[2]);
            con.preparedStatement.setString(7, party);
            con.preparedStatement.setInt(8, power);
            con.preparedStatement.setInt(9, q.getReward());
            con.preparedStatement.setInt(10, durasi);
            con.preparedStatement.executeUpdate();

            java.sql.PreparedStatement ps = con.dbKoneksi.prepareStatement(
                    "update guild set money = money + ? where id_guild = ?");
            for (String id : heroIds) {
                ps.setInt(1, q.getReward());
                ps.setString(2, id);
                ps.executeUpdate();
            }
            ps.close();

            con.dbKoneksi.commit();
            berhasil = true;
        } catch (Exception e) {
            e.printStackTrace();
            try {
                con.dbKoneksi.rollback();
            } catch (Exception ex) {
            }
        } finally {
            con.closeConnect();
        }
        return berhasil;
    }
}
