package org.docksidestage.bizfw.basic.buyticket;

import java.time.LocalTime;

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
 * The type of ticket sold at the booth, which determines the price, the days, the initial quantity and the available time to enter park.
 * @author KenshiMoriya
 */
public enum TicketType {
    ONE_DAY(7400, 1, 10),
    TWO_DAY(13200, 2, 8),
    FOUR_DAY(22400, 4, 5),
    NIGHT_ONLY_TWO_DAY(7400, 2, 3, LocalTime.of(18, 0));

    private final int price;
    private final int days;
    private final int initialQuantity;
    private final LocalTime availableStartTime; // ticket can be used from this time (NotNull)

    TicketType(int price, int days, int initialQuantity) {
        this(price, days, initialQuantity, LocalTime.MIN); // all day
    }

    TicketType(int price, int days, int initialQuantity, LocalTime availableStartTime) {
        this.price = price;
        this.days = days;
        this.initialQuantity = initialQuantity;
        this.availableStartTime = availableStartTime;
    }

    // #1on1: いいね、enumを使いこなしてる、オブジェクト感ある (2026/12/25)
    /**
     * Determine whether the ticket of this type can be used at the specified time.
     * @param time The time to enter park. (NotNull)
     * @return The determination, true means the ticket can be used.
     */
    public boolean isAvailableAt(LocalTime time) {
        return !time.isBefore(availableStartTime);
    }

    /**
     * Get the price of this ticket type, which is added to sales proceeds and written on ticket.
     * @return The price of ticket. (NotMinus)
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
     * Get the quantity of this ticket type that the booth has at first.
     * @return The initial quantity in booth. (NotMinus)
     */
    public int getInitialQuantity() {
        return initialQuantity;
    }
}
