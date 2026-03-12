package com.howlstudio.warpsplus;
public class Warp {
    private String name, category, description;
    public Warp(String name, String category, String description){this.name=name;this.category=category;this.description=description;}
    public String getName(){return name;} public String getCategory(){return category;}
    public String getDescription(){return description;}
    public String toConfig(){return name+"|"+category+"|"+description;}
    public static Warp fromConfig(String line){String[]p=line.split("\\|",3);return p.length>=3?new Warp(p[0],p[1],p[2]):new Warp(p[0],"general","");}
}
