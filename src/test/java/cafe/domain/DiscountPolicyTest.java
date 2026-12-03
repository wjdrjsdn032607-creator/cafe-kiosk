package cafe.domain;

import cafe.common.CafeException;
import cafe.domain.discount.AmountCoupon;
import cafe.domain.discount.Coupon;
import cafe.domain.discount.GradeDiscount;
import cafe.domain.discount.PercentCoupon;
import cafe.domain.member.Gold;
import cafe.domain.member.Silver;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiscountPolicyTest {

    private static final ZoneId ZONE = ZoneId.of("Asia/Seoul");

    private static Clock clockAt(String dateTime) {
        return Clock.fixed(LocalDateTime.parse(dateTime).atZone(ZONE).toInstant(), ZONE);
    }

    @Test
    void 등급_할인은_등급_객체가_계산한다() {
        assertEquals(300, new GradeDiscount(new Silver()).discount(10_000));
        assertEquals(500, new GradeDiscount(new Gold()).discount(10_000));
    }

    @Test
    void 정액_쿠폰은_결제금액보다_많이_깎지_않는다() {
        Coupon coupon = new AmountCoupon("A", 5_000, LocalDate.of(2026, 12, 31), clockAt("2026-11-05T10:00:00"));
        assertEquals(3_000, coupon.discount(3_000));
    }

    @Test
    void 정률_쿠폰은_비율로_계산한다() {
        Coupon coupon = new PercentCoupon("P", 10, LocalDate.of(2026, 12, 31), clockAt("2026-11-05T10:00:00"));
        assertEquals(1_000, coupon.discount(10_000));
    }

    @Test
    void 유효기간이_지난_쿠폰은_사용할_수_없다() {
        Coupon coupon = new AmountCoupon("A", 500, LocalDate.of(2026, 11, 1), clockAt("2026-11-05T10:00:00"));
        CafeException e = assertThrows(CafeException.class, () -> coupon.discount(5_000));
        assertTrue(e.getMessage().contains("유효기간"));
    }

    @Test
    void 사용한_쿠폰은_다시_사용할_수_없다() {
        Coupon coupon = new AmountCoupon("A", 500, LocalDate.of(2026, 12, 31), clockAt("2026-11-05T10:00:00"));
        coupon.onApplied();
        assertThrows(CafeException.class, () -> coupon.discount(5_000));
    }

    @Test
    void 주문이_취소되면_사용한_쿠폰을_다시_쓸_수_있다() {
        Coupon coupon = new AmountCoupon("A", 500, LocalDate.of(2026, 12, 31), clockAt("2026-11-05T10:00:00"));
        coupon.onApplied();     // 결제 성공 → 사용 처리
        assertTrue(coupon.isUsed());

        coupon.onCancelled();   // 주문 취소 → 되돌리기

        assertFalse(coupon.isUsed());
        assertEquals(500, coupon.discount(5_000));
    }

    @Test
    void 등급_할인은_취소되어도_되돌릴_것이_없다() {
        // onCancelled()는 기본(default) 메소드라 쿠폰만 오버라이딩한다. 등급 할인은 호출해도 아무 일이 없다.
        GradeDiscount discount = new GradeDiscount(new Gold());
        discount.onCancelled();
        assertEquals(500, discount.discount(10_000));
    }
}
