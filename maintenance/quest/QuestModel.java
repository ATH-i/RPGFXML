/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package maintenance.quest;

/**
 *
 * @author User
 */
public class QuestModel {
    private String id_quest, nm_quest, region, chk_name, descrp, map_img;
    private int difficulty, reward;

    public String getMap_img() {
        return map_img;
    }

    public void setMap_img(String map_img) {
        this.map_img = map_img;
    }

    public int getReward() {
        return reward;
    }

    public void setReward(int reward) {
        this.reward = reward;
    }
    private double distance;

    @Override
    public String toString() {
        return nm_quest;
    }

    public String getId_quest() {
        return id_quest;
    }

    public void setId_quest(String id_quest) {
        this.id_quest = id_quest;
    }

    public String getNm_quest() {
        return nm_quest;
    }

    public void setNm_quest(String nm_quest) {
        this.nm_quest = nm_quest;
    }

    public String getRegion() {
        return region;
    }

    public void setRegion(String region) {
        this.region = region;
    }

    public String getChk_name() {
        return chk_name;
    }

    public void setChk_name(String chk_name) {
        this.chk_name = chk_name;
    }

    public String getDescrp() {
        return descrp;
    }

    public void setDescrp(String descrp) {
        this.descrp = descrp;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }
}
