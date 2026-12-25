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
package org.docksidestage.javatry.basic;

import java.time.LocalTime;

import org.docksidestage.bizfw.basic.buyticket.Ticket;
import org.docksidestage.bizfw.basic.buyticket.TicketBooth;
import org.docksidestage.bizfw.basic.buyticket.TicketBooth.TicketShortMoneyException;
import org.docksidestage.bizfw.basic.buyticket.TicketBuyResult;
import org.docksidestage.bizfw.basic.buyticket.TicketType;
import org.docksidestage.unit.PlainTestCase;

/**
 * The test of class. <br>
 * Operate exercise as javadoc. If it's question style, write your answer before test execution. <br>
 * (javadocの通りにエクササイズを実施。質問形式の場合はテストを実行する前に考えて答えを書いてみましょう) <br>
 * 
 * If ambiguous requirement exists, you can determine specification that seems appropriate. <br>
 * (要件が曖昧なところがあれば、適切だと思われる仕様を決めても良いです)
 * 
 * @author jflute
 * @author KenshiMoriya
 */
public class Step05ClassTest extends PlainTestCase {

    // ===================================================================================
    //                                                                          How to Use
    //                                                                          ==========
    /**
     * What string is sea variable at the method end? <br>
     * (メソッド終了時の変数 sea の中身は？)
     */
    public void test_class_howToUse_basic() {
        TicketBooth booth = new TicketBooth();
        booth.buyOneDayPassport(7400);
        int sea = booth.getQuantity(TicketType.ONE_DAY);
        log(sea); // your answer? => 9(o)
    }

    // ---誤答原因---
    // ---挙動の理解---
    // quantityの初期値は10
    // booth.buyOneDayPassport(7400) -> --quantity で quantity = 9
    // ---補足---
    // src/test/org/docksidestage/unit/flute/PlaninTestCase
    // src/main/java/bizfw/basic/buyticket/TicketBooth.java

    /** Same as the previous method question. (前のメソッドの質問と同じ) */
    public void test_class_howToUse_overpay() {
        TicketBooth booth = new TicketBooth();
        booth.buyOneDayPassport(10000);
        Integer sea = booth.getSalesProceeds();
        log(sea); // your answer? => 10000(o) -> 7400(fixed)
    }

    // ---誤答原因---
    // ---挙動の理解---
    // booth.buyOneDayPassport(10000); -> handedMoney = 10000
    // salesProceed = handedMoney;
    // ---補足---
    // salesProceed = handedMoney; -> bug : 売り上げと渡したお金が同一になってしまっている

    /** Same as the previous method question. (前のメソッドの質問と同じ) */
    public void test_class_howToUse_nosales() {
        TicketBooth booth = new TicketBooth();
        Integer sea = booth.getSalesProceeds();
        log(sea); // your answer? => null(o)
    }

    // ---誤答原因---
    // ---挙動の理解---
    // private Integer salesProceeds; // null allowed: until first purchase
    // 今回は first purchase がないので null
    // ---補足---

    /** Same as the previous method question. (前のメソッドの質問と同じ) */
    public void test_class_howToUse_wrongQuantity() {
        Integer sea = doTest_class_ticket_wrongQuantity();
        log(sea); // your answer? => 9(o) -> 10(fixed)
    }

    // ---誤答原因---
    // ---挙動の理解---
    // quantityの初期値は10
    // booth.buyOneDayPassport(handedMoney) -> --quantity で quantity = 9
    // ---補足---
    // handedMoney = 7399 < 7400 -> 例外処理
    // bug : 例外処理だが quantity が減ってしまっている

    private Integer doTest_class_ticket_wrongQuantity() {
        TicketBooth booth = new TicketBooth();
        int handedMoney = 7399;
        try {
            booth.buyOneDayPassport(handedMoney);
            fail("always exception but none");
        } catch (TicketShortMoneyException continued) {
            log("Failed to buy one-day passport: money=" + handedMoney, continued);
        }
        return booth.getQuantity(TicketType.ONE_DAY);
    }

    // ===================================================================================
    //                                                                           Let's fix
    //                                                                           =========
    /**
     * Fix the problem of ticket quantity reduction when short money. (Don't forget to fix also previous exercise answers) <br>
     * (お金不足でもチケットが減る問題をクラスを修正して解決しましょう (以前のエクササイズのanswerの修正を忘れずに))
     */
    public void test_class_letsFix_ticketQuantityReduction() {
        Integer sea = doTest_class_ticket_wrongQuantity();
        log(sea); // should be max quantity, visual check here
    }

    // src/main/java/bizfw/basic/buyticket/TicketBooth.java に対する変更
    // buyOnedDayPassport
    // --quantity の処理をhandedMoneyチェック後に移動した

    /**
     * Fix the problem of sales proceeds increased by handed money. (Don't forget to fix also previous exercise answers) <br>
     * (受け取ったお金の分だけ売上が増えていく問題をクラスを修正して解決しましょう (以前のエクササイズのanswerの修正を忘れずに))
     */
    public void test_class_letsFix_salesProceedsIncrease() {
        TicketBooth booth = new TicketBooth();
        booth.buyOneDayPassport(10000);
        Integer sea = booth.getSalesProceeds();
        log(sea); // should be same as one-day price, visual check here
    }

    // src/main/java/bizfw/basic/buyticket/TicketBooth.java に対する変更
    // buyOneDayPassport
    // salesProceeds の加算対象を handedMoney から ONE_DAY_PRICE に変更

    // #1on1: バグの種類 (とりあえず大きな2種類) (2026/10/09)
    // o お金不足でもチケットが減る問題: 複数行の流れのバグ
    //  i 比較的、見つけづらい
    //  i 実務だと、もっと複雑な構造になってたりして順序が見えにくくなってたり
    //  i 特に今回、テストしたとしても、ShortMoneyを発生させなければ気づかない
    //
    // o 受け取ったお金の分だけ売上が増えていく問題: 単行のロジックでバグ
    //  i 比較的、見つけやすい
    //
    // 実装者として、流れのバグの方は見つけてもらえない可能性があるの意識
    // レビューワーとして、流れのバグのことも気にする意識
    //
    // $自分の感覚としても、流れのバグはわかりにくい
    // $特に、単行の方は、handedMoneyという変数名がわかりやすかった
    //
    // 確かに、handedMoney が money だったら、単行でもわかりにくくなる。
    // (今後のフォローで使わせてもらいます)
    // 単行バグとはいえ、油断はできない。
    //
    // STATUS と STATE の定数名のレビューのお話。

    /**
     * Make method for buying two-day passport (price is 13200). (which can return change as method return value)
     * (TwoDayPassport (金額は13200) も買うメソッドを作りましょう (戻り値でお釣りをちゃんと返すように))
     */
    public void test_class_letsFix_makeMethod_twoday() {
        // uncomment after making the method
        TicketBooth booth = new TicketBooth();
        int money = 14000;
        int change = booth.buyTwoDayPassport(money).getChange();
        Integer sea = booth.getSalesProceeds() + change;
        log(sea); // should be same as money
        log(booth.getQuantity(TicketType.TWO_DAY)); // and show two-day passport quantity here
    }

    // src/main/java/bizfw/basic/buyticket/TicketBooth.java に対する変更
    // buyTwoDayPassportメソッドを作成

    /**
     * Recycle duplicate logics between one-day and two-day by e.g. private method in class. (And confirm result of both before and after) <br>
     * (OneDayとTwoDayで冗長なロジックがあったら、クラス内のprivateメソッドなどで再利用しましょう (修正前と修正後の実行結果を確認))
     */
    public void test_class_letsFix_refactor_recycle() {
        TicketBooth booth = new TicketBooth();
        booth.buyOneDayPassport(10000);
        log(booth.getQuantity(TicketType.ONE_DAY), booth.getSalesProceeds()); // should be same as before-fix
    }

    // src/main/java/bizfw/basic/buyticket/TicketBooth.java に対する変更
    // buyPassportメソッドを作成し、冗長なロジックを統合

    // ===================================================================================
    //                                                                           Challenge
    //                                                                           =========
    /**
     * Now you cannot get ticket if you buy one-day passport, so return Ticket class and do in-park. <br>
     * (OneDayPassportを買ってもチケットをもらえませんでした。戻り値でTicketクラスを戻すようにしてインしましょう)
     */
    @SuppressWarnings("deprecation") // javatryとして便宜上の警告消し (実務では真似しない)
    public void test_class_moreFix_return_ticket() {
        // uncomment out after modifying the method
        TicketBooth booth = new TicketBooth();
        Ticket oneDayPassport = booth.buyOneDayPassport(10000);
        log(oneDayPassport.getDisplayPrice()); // should be same as one-day price
        log(oneDayPassport.isAlreadyIn()); // should be false
        oneDayPassport.doInPark();
        log(oneDayPassport.isAlreadyIn()); // should be true
    }

    // src/main/java/bizfw/basic/buyticket/TicketBooth.java に対する変更
    // 戻り値をTicketに変更、購入成功でnew Ticket(...)

    /**
     * Now also you cannot get ticket if two-day passport, so return class that has ticket and change. <br>
     * (TwoDayPassportもチケットをもらえませんでした。チケットとお釣りを戻すクラスを作って戻すようにしましょう)
     */
    public void test_class_moreFix_return_whole() {
        // uncomment after modifying the method
        TicketBooth booth = new TicketBooth();
        int handedMoney = 20000;
        TicketBuyResult buyResult = booth.buyTwoDayPassport(handedMoney);
        Ticket twoDayPassport = buyResult.getTicket();
        int change = buyResult.getChange();
        log(twoDayPassport.getDisplayPrice() + change); // should be same as money
    }

    // src/main/java/bizfw/basic/buyticket/TicketBooth.java に対する変更
    // Ticketと同じパッケージに結果クラス(TicketBuyResult)を作成
    // 結果クラスは購入したチケットとお釣りを持つ
    // Let's fix の test_class_letsFix_makeMethod_twoday() の該当行を修正

    // done jflute 次回ここから (2026/10/23)
    /**
     * Now you can use only one in spite of two-day passport, so fix Ticket to be able to handle plural days. <br>
     * (TwoDayPassportなのに一回しか利用できません。複数日数に対応できるようにTicketを修正しましょう)
     */
    @SuppressWarnings("deprecation") // javatryとして便宜上の警告消し (実務では真似しない)
    public void test_class_moreFix_usePluralDays() {
        // your confirmation code here
        TicketBooth booth = new TicketBooth();
        Ticket twoDayPassport = booth.buyTwoDayPassport(13200).getTicket();
        twoDayPassport.doInPark(); // Day 1
        log(twoDayPassport.getRemainingDays(), twoDayPassport.isAlreadyIn()); // 1, false
        twoDayPassport.doInPark(); // Day 2
        log(twoDayPassport.getRemainingDays(), twoDayPassport.isAlreadyIn()); // 0, true
        try {
            twoDayPassport.doInPark(); // Day 3
            fail("always exception but none");
        } catch (IllegalStateException continued) {
            log("Failed to in park: " + continued.getMessage());
        }
    }

    // Ticket は boolean alreadyIn で状態を評価
    // 複数状態を評価するために「あと何日使えるか」を示す remainingDaysを導入

    // done jflute 次回ここから、TicketTypeのお話をする (2026/11/06)
    /**
     * Accurately determine whether type of bought ticket is two-day passport or not by if-statement. (fix Ticket classes if needed) <br>
     * (買ったチケットの種別がTwoDayPassportなのかどうかをif文で正確に判定してみましょう。(必要ならTicketクラスたちを修正))
     */
    public void test_class_moreFix_whetherTicketType() {
        // uncomment when you implement this exercise
        TicketBooth booth = new TicketBooth();
        Ticket oneDayPassport = booth.buyOneDayPassport(10000);
        showTicketIfNeeds(oneDayPassport);
        TicketBuyResult buyResult = booth.buyTwoDayPassport(13200);
        Ticket twoDayPassport = buyResult.getTicket();
        showTicketIfNeeds(twoDayPassport);
    }

    // uncomment when you implement this exercise
    private void showTicketIfNeeds(Ticket ticket) {
        if (ticket.getTicketType() == TicketType.TWO_DAY) { // write determination for two-day passport
            log("two-day passport");
        } else {
            log("other");
        }
    }
    
    // チケット種別を示すenumを作り、Ticketに持たせる

    // ===================================================================================
    //                                                                           Good Luck
    //                                                                           =========
    /**
     * Fix it to be able to buy four-day passport (price is 22400). <br>
     * (FourDayPassport (金額は22400) のチケットも買えるようにしましょう)
     */
    public void test_class_moreFix_wonder_four() {
        // your confirmation code here
        TicketBooth booth = new TicketBooth();
        TicketBuyResult buyResult = booth.buyFourDayPassport(22400);
        Ticket fourDayPassport = buyResult.getTicket();
        log(fourDayPassport.getDisplayPrice(), buyResult.getChange()); // 22400, 0
        for (int i = 0; i < 4; i++) {
            fourDayPassport.doInPark();
        }
        log(fourDayPassport.isAlreadyIn()); // true
    }

    // enum に four-day の種別を追加する
    // 価格と日数はすでに前問でenumに寄せている

    /**
     * Fix it to be able to buy night-only two-day passport (price is 7400), which can be used at only night. <br>
     * (NightOnlyTwoDayPassport (金額は7400) のチケットも買えるようにしましょう。夜しか使えないようにしましょう)
     */
    public void test_class_moreFix_wonder_night() {
        // your confirmation code here
        LocalTime[] currentTime = { LocalTime.of(12, 0) }; // daytime
        TicketBooth booth = new TicketBooth(() -> currentTime[0]);
        // #1on1: 無名インナークラス方式でproviderをオーバーライドするやり方 (2026/12/11)
        //TicketBooth booth = new TicketBooth() {
        //    @Override
        //    protected Supplier<LocalTime> createCurrentTimeProvider() {
        //        return () -> currentTime[0];
        //    }
        //};
        Ticket nightPassport = booth.buyNightOnlyTwoDayPassport(7400).getTicket();
        try {
            nightPassport.doInPark(); // daytime, so cannot enter
            fail("always exception but none");
        } catch (IllegalStateException continued) {
            log("Failed to in park: " + continued.getMessage());
        }
        currentTime[0] = LocalTime.of(18, 0); // night
        nightPassport.doInPark(); // night, so can enter
        log(nightPassport.getRemainingDays()); // 1
    }

    // done jflute 次回、とぅどぅのあとこのへんから (2026/11/27)
    // ===================================================================================
    //                                                                         Bonus Stage
    //                                                                         ===========
    /**
     * Refactor the code to the best readable code you can think of. <br>
     * (自分の中で思う最高に可読性の高いコードにリファクタリングしてみましょう)
     */
    public void test_class_moreFix_yourRefactoring() {
        // your confirmation code here
    }

    // TicketBooth.java
    // - doByPassport()を手順ごとのprivateメソッドに分割
    // - チケット生成とおつり計算を変数に分割

    // Ticket.java
    // - 使い切り判定の isUsedUp() を追加 (isAlreadyIn() は deprecated)
    // - 使い切り時の例外メッセージを変更し、ticketTypeも出力
    // - 夜より前かの判定を isBeforeNight() に切りだし
    // - 定数 NIGHT_START_TIME を Definition 欄に分けた

    // その他
    // TicketTypeの引数の空白を削除
    // Javadoc の (Not Minus) を (NotMinus) に統一

    /**
     * Write intelligent JavaDoc comments seriously on the public classes/constructors/methods of the Ticket class. <br>
     * (Ticketクラスのpublicなクラス/コンストラクター/メソッドに、気の利いたJavaDocコメントを本気で書いてみましょう) <br>
     * <br>
     * Seriously → With the intention that the Ticket class (for example) becomes open source and is used by hundreds of people. <br>
     * (本気で → Ticketクラスが(例えば)オープンソースになって何百人の人から利用される想定のつもりで。)
     */
    public void test_class_moreFix_yourSuperJavaDoc() {
        // your confirmation code here
    }

    // done jflute 次回がんばってもらうところ (2026/12/11)
    // ===================================================================================
    //                                                                         Devil Stage
    //                                                                         ===========
    /**
     * If your specification is to share inventory (quantity) between OneDay/TwoDay/...,
     * change the specification to separate inventory for each OneDay/TwoDay/.... <br>
     * (もし、OneDay/TwoDay/...で在庫(quantity)を共有する仕様になってたら、
     * OneDay/TwoDay/...ごとに在庫を分ける仕様に変えてみましょう)
     */
    public void test_class_moreFix_zonedQuantity() {
        // your confirmation code here
        // TODO jflute 次回テストコードも見る (2026/12/25)
    }
}
