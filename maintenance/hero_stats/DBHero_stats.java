/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package maintenance.hero_stats;

import maintenance.Connection;
import java.sql.ResultSet;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import maintenance.FXMLDocumentController;

/**
 *
 * @author User
 */
public class DBHero_stats {

    private hero_statsModel dt = new hero_statsModel();

    public hero_statsModel gethero_statsModel() {
        return (dt);
    }

    public void sethero_statsModel(hero_statsModel s) {
        dt = s;
    }

    //Ambil data dari database
    public ObservableList<hero_statsModel> Load(String kode) {
        try {
            ObservableList<hero_statsModel> tableData = FXCollections.observableArrayList();
            Connection con = new Connection();
            con.openConnect();
            con.statement = con.dbKoneksi.createStatement();
            ResultSet rs = con.statement.executeQuery(
                    "SELECT s.STR, s.AGI, s.DEX, s.`INT`, s.CON, s.LUK, s.HP, s.id_guild, "
                        + "g.nm, g.profile_pic, g.bio, "
                        + "m.chk_name, r.race_nm, c.cls_nm "
                        + "FROM stats s "
                        + "JOIN guild g ON s.id_guild = g.id_guild "
                        + "JOIN map_reg m ON s.region = m.id_chkpoint "
                        + "JOIN race r ON s.race = r.id_rc "
                        + "JOIN cls c ON s.classes = c.id_cs WHERE s.id_guild = '" + kode + "'");

            int i = 1;
            while (rs.next()) {
                hero_statsModel d = new hero_statsModel();
                d.setHr_id(rs.getString("id_guild"));
                d.setSTR(rs.getInt("STR"));
                d.setAGI(rs.getInt("AGI"));
                d.setDEX(rs.getInt("DEX"));
                d.setINT(rs.getInt("INT"));
                d.setCON(rs.getInt("CON"));
                d.setLUK(rs.getInt("LUK"));
                d.setHP(rs.getInt("HP"));
                d.setHr_nm(rs.getString("nm"));
                d.setBio(rs.getString("bio"));
                d.setHr_pic(rs.getString("profile_pic"));
                d.setHr_from(rs.getString("chk_name"));
                d.setHr_rc(rs.getString("race_nm"));
                d.setHr_cls(rs.getString("cls_nm"));

                String ef = rs.getString("race_nm");
                String effectName = "Unregistered";

                if (ef.equals("Dragon")) {
                    effectName = "Elemental Scale";
                } else if (ef.equals("Homialfar")) {
                    effectName = "Deadeye";
                } else if (ef.equals("Tssiar")) {
                    effectName = "Natural Power";
                } else if (ef.equals("Homisim")) {
                    effectName = "Fast adapt";
                } else if (ef.equals("Homikuni")) {
                    effectName = "Quick feet";
                } else if (ef.equals("Homicanid")) {
                    effectName = "Huge Power";
                } else if (ef.equals("Mimic")) {
                    effectName = "Sneaky";
                } else if (ef.equals("Angel")) {
                    effectName = "Untouchable";
                } else if (ef.equals("World Dragon")) {
                    effectName = "Earth's Protector";
                }

                String sts = rs.getString("cls_nm");
                int str = rs.getInt("STR");
                int agi = rs.getInt("AGI");
                int dex = rs.getInt("DEX");
                int inte = rs.getInt("INT");
                int cons = rs.getInt("CON");
                int luk = rs.getInt("LUK");

                switch (sts) {
                    case "Duelist":
                        str += 5;
                        dex += 5;
                        cons += 5;
                        break;

                    case "Magi":
                        inte += 20;
                        dex -= 5;
                        break;

                    case "Healer":
                        inte += 10;
                        cons += 2;
                        luk += 3;
                        break;

                    case "Support":
                        inte += 6;
                        luk += 5;
                        cons += 4;
                        break;

                    case "Swiftstrike":
                        str += 15;
                        agi += 10;
                        dex -= 5;
                        cons -= 5;
                        break;

                    case "Ranged":
                        agi += 5;
                        luk += 5;
                        dex += 5;
                        break;

                    case "Defender":
                        str += 10;
                        cons += 10;
                        agi -= 5;
                        break;
                }
                int hpv = rs.getInt("HP");
                int[] eq = FXMLDocumentController.dtdbequip.Bonus(rs.getString("id_guild"));
                str += eq[0]; agi += eq[1]; dex += eq[2]; inte += eq[3];
                cons += eq[4]; luk += eq[5]; hpv += eq[6];
                
                d.setHP(hpv);
                d.setSTR(str);
                d.setAGI(agi);
                d.setDEX(dex);
                d.setINT(inte);
                d.setCON(cons);
                d.setLUK(luk);

                d.setHr_effect(effectName);

                tableData.add(d);
                i++;
            }
            con.closeConnect();
            return tableData;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}
