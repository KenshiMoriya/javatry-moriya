/*
 * Copyright 2019-2025 the original author or authors.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND,
 * either express or implied. See the License for the specific language
 * governing permissions and limitations under the License.
 */
package org.docksidestage.bizfw.basic.buyticket;

import java.time.LocalTime;
import java.util.function.Supplier;
import java.util.EnumMap;
import java.util.Map;

// done moriya [読み物課題] プログラマーに求められるデザイン脳 by jflute (2026/12/11)
// https://jflute.hatenadiary.jp/entry/20170623/desigraming
// すべては相対的。

// done moriya ↑unusedなimport文を削除 by jflute (2026/10/23)
// #1on1: IDEのあれこれ設定 (2026/10/23)
// 設定によっては、もうimport文の整理整頓をcommand+Sに仕掛けることもできる。
// (フォーマッターも同じく)
// javatry, Eclipseでは自動でそのようになっている。
// IntelliJの設定も入っているが、それを自動で有効にするのに一つ手間が必要なので、
// デフォルトではimportの整理整頓もフォーマットもされないようになっている。
// IntelliJの設定のお話: command+S強制に手間がかかる、そもそもcommand+S押さないかも。

// #1on1: フォーマッターの設定の統一の必要性 (2026/10/23)
// いろんなIDEを使っているチームで、設定の調整をしていなければ、
// プルリクのたびに差分が生まれて役に立たないので、実質フォーマッター禁止になる。
// (もしくは、CIでフォーマットする)
//
// いろんなIDEを使うチームでエディター上でフォーマットするなら、
// 設定を調整してかなり同じフォーマット結果になるようにする必要がある。
// (それが大変な場合は、やはりフォーマットはCIでやったりする)
//
// その設定の調整、javatryはやっている。

// #1on1: import文の重要性 (ソースコードリーディングのコツ、漠然読みのテクニックの一つでもある) (2026/10/23)
// import文は、そのクラスの依存関係(他のクラスとのコラボレーション)の情報を示している。
// なので、そのクラスの概念/役割を想像しやすい。その上で詳細を読みにいった方が速い。
// なのでなので、import文が汚れてるとノイズになる。
// (他の言語も近いところはあると思われる)
/**
 * @author jflute
 * @author KenshiMoriya
 */
public class TicketBooth {

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    // done moriya finalのSupplierを上に、Ticketでもそうなってるし by jflute (2026/12/11)
    private final Supplier<LocalTime> currentTimeProvider; // source of current time (NotNull)
    private final Map<TicketType, Integer> quantityMap = new EnumMap<>(TicketType.class); // remaining quantity per ticket type (NotNull)
    private Integer salesProceeds; // null allowed: until first purchase

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    /**
     * Create the booth using the real current time.
     */
    public TicketBooth() {
        this(LocalTime::now);
    }

    /**
     * Create the booth using the specified current time, basically for unit test.
     * @param currentTimeProvider The provider of current time. (NotNull)
     */
    public TicketBooth(Supplier<LocalTime> currentTimeProvider) {
        this.currentTimeProvider = currentTimeProvider;
        for (TicketType ticketType : TicketType.values()) {
            quantityMap.put(ticketType, ticketType.getInitialQuantity());
        }
    }
    
    // #1on1: コンストラクターの呼び分け方式と何が違うのか？ (2026/12/11)
    // テスト用の入り口を少し隠してる。隠してる感の演出を少し入れている。
    // 50歩100歩ではあるけど、開発の性善説の中では隠してる感の程度が重要。
    // (ついついを防ぎたい)
    //public TicketBooth() {
    //    currentTimeProvider = createCurrentTimeProvider();
    //}
    //
    //protected Supplier<LocalTime> createCurrentTimeProvider() {
    //    return LocalTime::now;
    //}

    // ===================================================================================
    //                                                                          Buy Ticket
    //                                                                          ==========
    // you can rewrite comments for your own language by jflute
    // e.g. Japanese
    // /**
    // * 1Dayパスポートを買う、パークゲスト用のメソッド。
    // * @param handedMoney パークゲストから手渡しされたお金(金額) (NotNull, NotMinus)
    // * @throws TicketSoldOutException ブース内のチケットが売り切れだったら
    // * @throws TicketShortMoneyException 買うのに金額が足りなかったら
    // */
    // done いま、戻り値があるので、JavaDocでも戻り値の説明を入れましょう by jflute (2026/10/09)
    // (ちなみに、日本語でOK)
    // done moriya privateメソッドの方が、publicより下がJavaの慣習 by jflute (2026/10/09)
    // done moriya publicとprivateでメソッド名の先頭を区別する慣習もある by jflute (2026/10/09)
    // 些細ではあるけれども、コード上と会話上で区別しやすいように、工夫することがある。
    // e.g. doBuyPassport(), internalBuyPassport(), ...
    // よかったら、renameのリファクタリングを、1,2秒でやってみてください。
    /**
     * Buy one-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return The one-day passport ticket, which has not been used yet. (NotNull)
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public Ticket buyOneDayPassport(Integer handedMoney) {
        return doBuyPassport(handedMoney, TicketType.ONE_DAY).getTicket();
    }

    /**
     * Buy two-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return The result of purchase, which has the two-day passport and the change. (NotNull)
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public TicketBuyResult buyTwoDayPassport(Integer handedMoney) {
        return doBuyPassport(handedMoney, TicketType.TWO_DAY);
    }

    /**
     * Buy four-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return The result of purchase, which has the four-day passport and the change. (NotNull)
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public TicketBuyResult buyFourDayPassport(Integer handedMoney) {
        return doBuyPassport(handedMoney, TicketType.FOUR_DAY);
    }

    /**
     * Buy night-only two-day passport, method for park guest.
     * @param handedMoney The money (amount) handed over from park guest. (NotNull, NotMinus)
     * @return The result of purchase, which has the two-day passport and the change. (NotNull)
     * @throws TicketSoldOutException When ticket in booth is sold out.
     * @throws TicketShortMoneyException When the specified money is short for purchase.
     */
    public TicketBuyResult buyNightOnlyTwoDayPassport(Integer handedMoney) {
        return doBuyPassport(handedMoney, TicketType.NIGHT_ONLY_TWO_DAY);
    }

    // #1on1: 思考トレーニング、このdoBuy(private)が大きくなったり重要度が高くなったり... (2026/12/11)
    // 別のクラスが再利用したくなったり...などなどなとき、クラスに昇格することも。
    // privateメソッドは踊り場みたいなもので、状況によってはもっと目立たせるようにする。
    private TicketBuyResult doBuyPassport(Integer handedMoney, TicketType ticketType) {
        // #1on1: すごくいいね、流れが文章のように読めるようになった (2026/12/11)
        // 流れと詳細を分離しているので、そういう風な読み方ができるのでありがたい。
        // (LastaFluteのコードも読んでみて、こういうよくやってます話)
        int price = ticketType.getPrice();
        assertTicketInStock(ticketType);
        assertEnoughMoney(handedMoney, price);
        reduceQuantity(ticketType);
        addSalesProceeds(price);
        Ticket ticket = new Ticket(ticketType, currentTimeProvider);
        // done moriya doBuyの範疇の中でどこかに "お釣り" であることを表現して欲しい by jflute (2026/10/23)
        // 変数名で表現、メソッド名で表現、コメントで表現、どの方法でも良いので。
        int change = calculateChange(handedMoney, price);
        return new TicketBuyResult(ticket, change);
    }

    private void assertTicketInStock(TicketType ticketType) {
        if (quantityMap.get(ticketType) <= 0) {
            throw new TicketSoldOutException("Sold out: ticketType=" + ticketType);
        }
    }

    // done moriya 引数でpriceを受け取って抽象化してるのに、ONE_DAY残っちゃってる by jflute (2026/10/09)
    // #1on1: 再利用しようする過程の中のコピペの修正ミス (2026/10/09)
    // めんどうでも一括置換/検索確認のススメ。というかめんどうじゃないような環境づくりをしておく。
    // (jkcode.txt, jkerror.txt のよもやま話)
    // よもやま: 指のお話、手間が掛からないからこそやろうと思うことがある。
    private void assertEnoughMoney(int handedMoney, int price) {
        if (handedMoney < price) {
            throw new TicketShortMoneyException("Short money: " + handedMoney);
        }
    }

    private void reduceQuantity(TicketType ticketType) {
        quantityMap.put(ticketType, quantityMap.get(ticketType) - 1);
    }

    private void addSalesProceeds(int price) {
        if (salesProceeds != null) { // second or more purchase
            salesProceeds = salesProceeds + price;
        } else { // first purchase
            salesProceeds = price;
        }
    }

    private int calculateChange(int handedMoney, int price) {
        return handedMoney - price;
    }

    public static class TicketSoldOutException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public TicketSoldOutException(String msg) {
            super(msg);
        }
    }

    public static class TicketShortMoneyException extends RuntimeException {

        private static final long serialVersionUID = 1L;

        public TicketShortMoneyException(String msg) {
            super(msg);
        }
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    /**
     * Get the remaining quantity of the specified ticket type.
     * @param ticketType The type of ticket to get quantity. (NotNull)
     * @return The remaining quantity in booth. (NotMinus)
     */
    public int getQuantity(TicketType ticketType) {
        return quantityMap.get(ticketType);
    }

    public Integer getSalesProceeds() {
        return salesProceeds;
    }
}
