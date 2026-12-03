package cafe.domain;

import cafe.common.CafeException;
import cafe.domain.member.GuestMember;
import cafe.domain.member.Member;
import cafe.domain.payment.CardPayment;
import cafe.domain.payment.Payment;
import cafe.domain.payment.PaymentType;
import cafe.domain.payment.PointPayment;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** 결제 계층(C 파트) 테스트. 주문 없이 결제 객체만 따로 확인한다. */
class PaymentTest {

    @Test
    void 카드는_한도_안이면_결제되고_한도를_넘으면_거절된다() {
        Payment card = new CardPayment("TEST", 10_000);

        card.pay(10_000);   // 한도와 같은 금액은 성공

        assertThrows(CafeException.class, () -> card.pay(10_001));
    }

    @Test
    void 음수_금액은_결제수단과_상관없이_부모가_막는다() {
        // Template Method: 금액 검증은 Payment.pay()가 공통으로 처리한다.
        assertThrows(IllegalArgumentException.class, () -> new CardPayment("TEST", 10_000).pay(-1));
        assertThrows(IllegalArgumentException.class, () -> new PointPayment(new Member("M1", "홍길동")).pay(-1));
        assertThrows(IllegalArgumentException.class, () -> new CardPayment("TEST", 10_000).refund(-1));
    }

    @Test
    void 포인트_결제는_포인트를_차감하고_환불하면_되돌린다() {
        Member member = new Member("M1", "홍길동", 5_000, 0);
        Payment point = new PointPayment(member);

        point.pay(3_000);
        assertEquals(2_000, member.getPoints());

        point.refund(3_000);
        assertEquals(5_000, member.getPoints());
    }

    @Test
    void 포인트가_부족하면_결제되지_않고_포인트도_그대로다() {
        Member member = new Member("M1", "홍길동", 1_000, 0);

        assertThrows(CafeException.class, () -> new PointPayment(member).pay(3_000));
        assertEquals(1_000, member.getPoints());
    }

    @Test
    void 비회원은_포인트로_결제할_수_없다() {
        assertThrows(CafeException.class, () -> new PointPayment(new GuestMember()).pay(1_000));
    }

    @Test
    void 적립_기준_금액은_결제수단이_정한다() {
        // 카드는 낸 돈 전부, 포인트는 0원 (포인트로 포인트를 벌지 않게)
        assertEquals(4_000, new CardPayment("TEST", 10_000).earnableAmount(4_000));
        assertEquals(0, new PointPayment(new Member("M1", "홍길동")).earnableAmount(4_000));
    }

    @Test
    void 결제수단_종류에_맞는_결제_객체를_만든다() {
        Member member = new Member("M1", "홍길동");

        assertInstanceOf(CardPayment.class, PaymentType.CARD.create(member));
        assertInstanceOf(PointPayment.class, PaymentType.POINT.create(member));
    }
}
