package net.exmo.aimatrix_ui.content.data;

public  class PlayerStats {
    public String name;
    public int kills;
    public int deaths;
    public int assists;

    public PlayerStats(String name, int kills, int deaths, int assists) {
        this.name = name;
        this.kills = kills;
        this.deaths = deaths;
        this.assists = assists;
    }
}