package org.docksidestage.bizfw.basic.buyticket;

// #1on1: enumとは？何が識別子？ (2026/11/27)
// $いま4つ存在しているというところ...
// まず定数名がユニーク、なのでTWO_DAYと書けば絶対TWO_DAY。
// ただ、単なる文字列ってわけじゃない。
/*
int dockside = 1; // 数値そのもの
String hangar = "mystic"; // インスタンスを指し示すアドレス
TicketType abc = TicketType.TWO_DAY; // インスタンスを指し示すアドレス
// → なんのインスタンス？
// $TicketTypeのインスタンス!? TicketTypeのTWO_DAYのインスタンス!?
 */
/*
public static class TradTicketType {
    
    public static final TradTicketType ONE_DAY = new TradTicketType(...as oneDay);
    public static final TradTicketType TWO_DAY = new TradTicketType(...as twoDay);
    private TradTicketType() {
    }
}
 */
// なので、if (ticket.getTicketType() == TicketType.TWO_DAY) { は、
// インスタンスの同一性を判定している。同一性 (存在) が識別子。
// 同一性==インスタンスへのアドレス。
//
// 「インスタンス限定クラス」なイメージ。
/**
 * The type of ticket sold at the booth, which determines the price and the days to enter park.
 * @author KenshiMoriya
 */
public enum TicketType {
    ONE_DAY(7400, 1, false),
    TWO_DAY(13200, 2, false),
    FOUR_DAY(22400, 4, false),
    NIGHT_ONLY_TWO_DAY(7400, 2 ,true);

    private final int price;
    private final int days;
    private final boolean nightOnly;

    TicketType(int price, int days, boolean nightOnly) {
        this.price = price;
        this.days = days;
        this.nightOnly = nightOnly;
    }

    /**
     * Get the price of this ticket type, which is added to sales proceeds and written on ticket.
     * @return The price of ticket. (Not Minus)
     */
    public int getPrice() {
        return price;
    }

    /**
     * Get the days that the ticket of this type can be used to enter park.
     * @return The number of available days. (NotMinus, NotZero)
     */
    public int getDays() {
        return days;
    }

    /**
     * Determine whether the ticket is night-only.
     * @return The determination, true means the ticket is night-only.
     */
    public boolean isNightOnly() {
        return nightOnly;
    }
}
