package com.fitplan.domain;

/** Kelompok barang di daftar belanja, urut seperti tampil di layar. */
public enum ShoppingCategory {
    VEGETABLE_FRUIT("Sayur & Buah", "green"),
    PROTEIN("Protein", "orange"),
    GRAIN("Biji-bijian", "yellow"),
    SPICE("Bumbu", "blue"),
    OTHER("Lainnya", "gray");

    private final String label;
    private final String css;

    ShoppingCategory(String label, String css) {
        this.label = label;
        this.css = css;
    }

    public String getLabel() {
        return label;
    }

    public String getCss() {
        return css;
    }
}
