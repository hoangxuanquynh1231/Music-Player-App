package com.example.musicapp;

import java.io.Serializable;

public class Music implements Serializable {
    private int img;
    private int music;
    private String name,des;

    public Music(int img, int music, String name, String des) {
        this.img = img;
        this.music = music;
        this.name = name;
        this.des = des;
    }

    public int getImg() {
        return img;
    }

    public String getName() {
        return name;
    }

    public String getDes() {
        return des;
    }

    public int getMusic() {
        return music;
    }
}
