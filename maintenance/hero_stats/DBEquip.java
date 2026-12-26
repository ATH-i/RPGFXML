package maintenance.hero_stats;

import java.sql.ResultSet;
import java.util.LinkedHashMap;
import java.util.Map;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import maintenance.Connection;
import maintenance.item.ItemModel;
import maintenance.quest.QuestModel;

public class DBEquip {

    private ItemModel toItem(ResultSet rs) throws Exception {
        ItemModel d = new ItemModel();
        d.setItem_id(rs.getString("item_id"));
        d.setNm_brg(rs.getString("nm_brg"));
        d.setTarif(rs.getDouble("tarif"));
        d.setStok(rs.getInt("stok"));
        d.setDesc(rs.getString("descrp"));
        d.setImg_brg(rs.getString("img_brg"));
        d.setSlot(rs.getString("slot"));
        return d;
    }

    // semua item untuk satu slot (isi ComboBox)
    public ObservableList<ItemModel> LoadBySlot(String slot) {
        ObservableList<ItemModel> data = FXCollections.observableArrayList();
        Connection con = new Connection();
        try {
            con.openConnect();
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                    "select * from shop where slot = ? order by nm_brg");
            con.preparedStatement.setString(1, slot);
            ResultSet rs = con.preparedStatement.executeQuery();
            while (rs.next()) {
                data.add(toItem(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            con.closeConnect();
        }
        return data;
    }

    // item yang sedang dipakai hero: slot -> item
    public Map<String, ItemModel> LoadEquipped(String idGuild) {
        Map<String, ItemModel> hasil = new LinkedHashMap<>();
        Connection con = new Connection();
        try {
            con.openConnect();
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                    "select e.slot as eq_slot, sh.* from equipment e "
                    + "join shop sh on e.item_id = sh.item_id where e.id_guild = ?");
            con.preparedStatement.setString(1, idGuild);
            ResultSet rs = con.preparedStatement.executeQuery();
            while (rs.next()) {
                hasil.put(rs.getString("eq_slot"), toItem(rs));
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            con.closeConnect();
        }
        return hasil;
    }

    // total bonus: [STR, AGI, DEX, INT, CON, LUK, HP]
    public int[] Bonus(String idGuild) {
        int[] b = new int[7];
        Connection con = new Connection();
        try {
            con.openConnect();
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                    "select coalesce(sum(sh.bonus_str),0), coalesce(sum(sh.bonus_agi),0), "
                    + "coalesce(sum(sh.bonus_dex),0), coalesce(sum(sh.bonus_int),0), "
                    + "coalesce(sum(sh.bonus_con),0), coalesce(sum(sh.bonus_luk),0), "
                    + "coalesce(sum(sh.bonus_hp),0) "
                    + "from equipment e join shop sh on e.item_id = sh.item_id where e.id_guild = ?");
            con.preparedStatement.setString(1, idGuild);
            ResultSet rs = con.preparedStatement.executeQuery();
            if (rs.next()) {
                for (int i = 0; i < 7; i++) {
                    b[i] = rs.getInt(i + 1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            con.closeConnect();
        }
        return b;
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

    public boolean Save(String idGuild, Map<String, String> pilihan) {
        boolean berhasil = false;
        Connection con = new Connection();
        try {
            con.openConnect();
            con.dbKoneksi.setAutoCommit(false);
            for (Map.Entry<String, String> en : pilihan.entrySet()) {
                if (en.getValue() == null) {
                    java.sql.PreparedStatement ps = con.dbKoneksi.prepareStatement(
                            "delete from equipment where id_guild = ? and slot = ?");
                    ps.setString(1, idGuild);
                    ps.setString(2, en.getKey());
                    ps.executeUpdate();
                } else {
                    java.sql.PreparedStatement ps = con.dbKoneksi.prepareStatement(
                            "insert into equipment (id_guild, slot, item_id) values (?,?,?) "
                            + "on duplicate key update item_id = ?");
                    ps.setString(1, idGuild);
                    ps.setString(2, en.getKey());
                    ps.setString(3, en.getValue());
                    ps.setString(4, en.getValue());
                    ps.executeUpdate();
                }
            }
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

    public int GetMoney(String idGuild) {
        int m = 0;
        Connection con = new Connection();
        try {
            con.openConnect();
            con.preparedStatement = con.dbKoneksi.prepareStatement(
                    "select money from guild where id_guild = ?");
            con.preparedStatement.setString(1, idGuild);
            ResultSet rs = con.preparedStatement.executeQuery();
            if (rs.next()) {
                m = rs.getInt("money");
            }
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            con.closeConnect();
        }
        return m;
    }
}
