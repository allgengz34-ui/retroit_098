package com.bmkg.retrofit.model;

public class Location {
    private String code;
    private String name;
    private String type;        // provinsi / kabupaten / kecamatan / desa
    private String parentCode;  // kode induk

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public String getParentCode() {
        return parentCode;
    }
}
