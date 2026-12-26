/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package maintenance.quest;

/**
 *
 * @author User
 */
public class QuestLogModel {
    private String quest_nm, party, finished_at;
    private int id_log, difficulty, party_power, duration_sec, reward;

    public int getReward() {
        return reward;
    }

    public void setReward(int reward) {
        this.reward = reward;
    }

    public String getQuest_nm() {
        return quest_nm;
    }

    public void setQuest_nm(String quest_nm) {
        this.quest_nm = quest_nm;
    }

    public String getParty() {
        return party;
    }

    public void setParty(String party) {
        this.party = party;
    }

    public String getFinished_at() {
        return finished_at;
    }

    public void setFinished_at(String finished_at) {
        this.finished_at = finished_at;
    }

    public int getId_log() {
        return id_log;
    }

    public void setId_log(int id_log) {
        this.id_log = id_log;
    }

    public int getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(int difficulty) {
        this.difficulty = difficulty;
    }

    public int getParty_power() {
        return party_power;
    }

    public void setParty_power(int party_power) {
        this.party_power = party_power;
    }

    public int getDuration_sec() {
        return duration_sec;
    }

    public void setDuration_sec(int duration_sec) {
        this.duration_sec = duration_sec;
    }
    
    
    
}
