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
import java.util.Date;
import java.util.function.Supplier;

// done moriya authorの追加を。せっかくのご自身の作品なので (他のクラス見直しを) by jflute (2026/12/11)
/**
 * @author jflute
 * @author KenshiMoriya
 */
public class Ticket {

    // done moriya コメントで具体的な値を書いてしまうと置き去りにされやすい by jflute (2026/12/11)
    // 書くにしても、night is until e.g. of(18, 0) → 18:00 みたいに e.g. を使ってof(18)の説明をする感じなら。
    // done moriya 修行++: 他のNightのチケットが増えたとして、そっちは「17時から」としたとして... by jflute (2026/12/11)
    // チケット種別追加時に、Ticketクラス(つまりロジック側)はいじらずに追加を済ませたい。

    // ===================================================================================
    //                                                                           Attribute
    //                                                                           =========
    // #1on1: いいね、remainingDays, とても直感的でわかりやすい (2026/11/06)
    private final TicketType ticketType;
    private final Supplier<LocalTime> currentTimeProvider; // source of current time (NotNull)
    private final int displayPrice; // written on ticket, park guest can watch this
    private int remainingDays; // 0 means this ticket is unavailable

    // ===================================================================================
    //                                                                         Constructor
    //                                                                         ===========
    public Ticket(TicketType ticketType, Supplier<LocalTime> currentTimeProvider) {
        this.ticketType = ticketType;
        this.currentTimeProvider = currentTimeProvider;
        this.displayPrice = ticketType.getPrice();
        this.remainingDays = ticketType.getDays();
    }

    // ===================================================================================
    //                                                                             In Park
    //                                                                             =======
    // #1on1: 二つのdoInPark() (2026/11/27)
    // $allDayが引数なし、nightOnlyが引数あり
    // nightOnlyの呼び出し側も、doInPark(LocalTime.now()) として呼び出す想定。
    // なので、厳密にはnightOnlyが引数なしを呼び出しても成り立つ。
    // 逆に、allDayが引数ありをnow()指定で呼び出しても成り立つ。
    // 放っておくと呼び出しがバラバラになりがち。そして、追加処理とかで事故りやすい。
    // (二つのメソッドの使い分けが曖昧に見えるので、コメントなどでわかりやすいように...)
    // $今見ると allDay/nightOnly の分けよりも、引数ありはUnitTest用という方がいいかも。
    // done moriya それを示すような何かしらの表現が欲しい by jflute (2026/11/27)
    // done moriya 修行++: mainからも呼べちゃうUnitTest用メソッドは作りたくない by jflute (2026/11/27)
    // でも、UnitTestで時間指定で安定した結果になる動作確認をしたい。
    // (本来は理想的には、UnitTestで引数なしdoInPark()を呼びたい)
    public void doInPark() {
        if (isUsedUp()) {
            throw new IllegalStateException("No remaining days on this ticket: ticketType=" + ticketType + ", displayedPrice=" + displayPrice);
        }
        LocalTime inParkTime = currentTimeProvider.get();
        if (!ticketType.isAvailableAt(inParkTime)) {
            // done moriya 例外メッセージの中の空白や "=" 忘れを修正しましょう by jflute (2026/11/27)
            throw new IllegalStateException("This ticket cannot be used at this time: ticketType=" + ticketType + ", inParkTime=" + inParkTime);
        }
        --remainingDays;
    }

    // ===================================================================================
    //                                                                            Accessor
    //                                                                            ========
    public TicketType getTicketType() {
        return ticketType;
    }

    public int getDisplayPrice() {
        return displayPrice;
    }

    public int getRemainingDays() {
        return remainingDays;
    }

    /**
     * Determine whether this ticket is used up.
     * @return The determination, true means this ticket has no remaining days.
     */
    public boolean isUsedUp() {
        return remainingDays <= 0;
    }

    // #1on1: いいね、互換性のために残している良い。 (2026/11/06)
    // 実際の現場だと、修正仕切っちゃうか、互換性のために残すか、選択肢はあるけど。
    // deprecated運用の紹介。
    // #1on1: リファクタリングチケットの話 (2026/12/25)
    // 現場だと、一気に直しちゃうか？
    // $プルリクは細かい方が良いと思うので...同じプルリクは避けるかな...
    // $別イシューにする感じ。
    // その別イシューいつやる？
    // $別のタスクが忙しければ後回しになっちゃうかも!?
    // リファクタリングチケット、何年も取り残される問題。
    // $イシューと登録したタイミングから短い期間でやりたいところ...
    // 選択肢:
    //  A. 直後にやるルール (ただなかなか成立しない!?)
    //  B. 週1でリファクタリングタイムのルール (成立するとこ、しないとこ)
    //  C. 別イシュー諦めてその場でやるルール (プルリク一緒でもOK, コミットだけ分ける)
    // 他業種でのお話。
    // セキュリティの話と通じる。
    /**
     * @return The determination, true means this ticket is used up.
     * @deprecated Use isUsedUp() instead, because this name is ambiguous for plural-day tickets.
     */
    @Deprecated
    public boolean isAlreadyIn() {
        // #1on1: 言語の互換性のお話、Javaのdeprecated運用 (2026/12/25)
        // e.g. int hours = new Date().getHours();
        
        // #1on1: 実装見ると、1日でも入るとtrueになる仕様 (2026/11/06)
        // それで良かった？
        // 呼び出し側が「使い切ってるかどうか？」のつもりで呼び出してたらデグレになる。
        // alreadyInの変数のコメントで、unavailableという言葉があったので、
        // 一応使い切ってるかどうか？のニュアンスで作られていた。
        //
        // 新機能による既存概念の崩れに気づけるか？
        // こういったものづくりスキルに注目してもらいたい。
        //
        // $test_class_moreFix_usePluralDays()の方では使い切りのニュアンスで自分で実装してる
        // それも素晴らしい体験の一つ。失敗の思い出をたくさん作るのが大事。
        // done moriya 内容も互換性キープ by jflute (2026/11/06)
        return isUsedUp();
    }
}
