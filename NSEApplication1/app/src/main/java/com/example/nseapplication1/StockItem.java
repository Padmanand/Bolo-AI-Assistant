package com.example.nseapplication1;

public class StockItem {

    private String symbol;
    private long buyQuantity;
    private long sellQuantity;
    private double ratio;
    private double iep;
    private double pChange;

    public StockItem(
            String symbol,
            long buyQuantity,
            long sellQuantity,
            double ratio,
            double iep,
            double pChange) {

        this.symbol = symbol;
        this.buyQuantity = buyQuantity;
        this.sellQuantity = sellQuantity;
        this.ratio = ratio;
        this.iep = iep;
        this.pChange = pChange;
    }

    public String getSymbol() {
        return symbol;
    }

    public long getBuyQuantity() {
        return buyQuantity;
    }

    public long getSellQuantity() {
        return sellQuantity;
    }

    public double getRatio() {
        return ratio;
    }

    public double getIep() {
        return iep;
    }

    public double getPChange() {
        return pChange;
    }
}