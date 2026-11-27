package com.example.nseapplication1;

public class DerivativeSnapshotItem {
    private final String symbol;
    private final double lastPrice;
    private final double pChange;
    private final long volume;
    private final double turnover;

    public DerivativeSnapshotItem(String symbol, double lastPrice, double pChange, long volume, double turnover) {
        this.symbol = symbol;
        this.lastPrice = lastPrice;
        this.pChange = pChange;
        this.volume = volume;
        this.turnover = turnover;
    }

    public String getSymbol() { return symbol; }
    public double getLastPrice() { return lastPrice; }
    public double getPChange() { return pChange; }
    public long getVolume() { return volume; }
    public double getTurnover() { return turnover; }
}
