package com.example.nseapplication1;

public class StockTotalSellItem {
    private final String symbol;
    private final long buyQuantity;
    private final long sellQuantity;
    private final double iep;
    private final double totalBuyAmount;
    private final double totalSellAmount;

    public StockTotalSellItem(String symbol, long buyQuantity, long sellQuantity, double iep) {
        this.symbol = symbol;
        this.buyQuantity = buyQuantity;
        this.sellQuantity = sellQuantity;
        this.iep = iep;
        this.totalBuyAmount = buyQuantity * iep;
        this.totalSellAmount = sellQuantity * iep;
    }

    public String getSymbol() { return symbol; }
    public long getBuyQuantity() { return buyQuantity; }
    public long getSellQuantity() { return sellQuantity; }
    public double getIep() { return iep; }
    public double getTotalBuyAmount() { return totalBuyAmount; }
    public double getTotalSellAmount() { return totalSellAmount; }
}
