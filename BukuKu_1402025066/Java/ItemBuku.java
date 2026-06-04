package com.bukuku;

public class ItemBuku {
    public int id;
    public String judul;
    public int stok;

    public ItemBuku(int id, String judul, int stok) {
        this.id = id;
        this.judul = judul;
        this.stok = stok;
    }

    @Override
    public String toString() {
        return judul + " (stok: " + stok + ")";
    }
}
