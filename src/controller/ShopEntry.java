package controller;

import model.Item;

public class ShopEntry {
    public final Item item;
    public final int price;
    public final boolean unlimited;
    public boolean sold;

    public ShopEntry(Item item, int price, boolean unlimited, boolean sold) {
        this.item = item;
        this.price = price;
        this.unlimited = unlimited;
        this.sold = sold;
    }
}
