/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package maintenance.item;

/**
 *
 * @author User
 */
public class ItemModel {

    private String item_id, nm_brg, img_brg, desc, slot;
    private int stok, bonusStr, bonusAgi, bonusDex, bonusInt, bonusCon, bonusLuk, bonusHp;
    private double tarif;

    @Override
    public String toString() {
        if (item_id == null) {
            return nm_brg;           
        }
        return nm_brg + " - " + Math.round(tarif);
    }

    public String getSlot() {
        return slot;
    }

    public void setSlot(String slot) {
        this.slot = slot;
    }

    public int getBonusStr() {
        return bonusStr;
    }

    public void setBonusStr(int bonusStr) {
        this.bonusStr = bonusStr;
    }

    public int getBonusAgi() {
        return bonusAgi;
    }

    public void setBonusAgi(int bonusAgi) {
        this.bonusAgi = bonusAgi;
    }

    public int getBonusDex() {
        return bonusDex;
    }

    public void setBonusDex(int bonusDex) {
        this.bonusDex = bonusDex;
    }

    public int getBonusInt() {
        return bonusInt;
    }

    public void setBonusInt(int bonusInt) {
        this.bonusInt = bonusInt;
    }

    public int getBonusCon() {
        return bonusCon;
    }

    public void setBonusCon(int bonusCon) {
        this.bonusCon = bonusCon;
    }

    public int getBonusLuk() {
        return bonusLuk;
    }

    public void setBonusLuk(int bonusLuk) {
        this.bonusLuk = bonusLuk;
    }

    public int getBonusHp() {
        return bonusHp;
    }

    public void setBonusHp(int bonusHp) {
        this.bonusHp = bonusHp;
    }

    public String getDesc() {
        return desc;
    }

    public void setDesc(String desc) {
        this.desc = desc;
    }

    public String getItem_id() {
        return item_id;
    }

    public void setItem_id(String item_id) {
        this.item_id = item_id;
    }

    public String getNm_brg() {
        return nm_brg;
    }

    public void setNm_brg(String nm_brg) {
        this.nm_brg = nm_brg;
    }

    public String getImg_brg() {
        return img_brg;
    }

    public void setImg_brg(String img_brg) {
        this.img_brg = img_brg;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public double getTarif() {
        return tarif;
    }

    public void setTarif(double tarif) {
        this.tarif = tarif;
    }

}
