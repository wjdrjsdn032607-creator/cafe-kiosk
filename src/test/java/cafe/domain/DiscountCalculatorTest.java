package cafe.domain;

import cafe.domain.discount.DiscountPolicy;
import cafe.domain.order.DiscountCalculator;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** DiscountCalculator는 정책 구현을 모르므로, 가짜 정책(람다)만으로 규칙을 검증한다. */
class DiscountCalculatorTest {

    /** 테스트용 할인 정책: 정해진 이름과 계산식을 가진다. */
    private DiscountPolicy fixed(String name, int amount) {
        return new DiscountPolicy() {
            public String name() { return name; }
            public int discount(int amount0) { return amount; }
            public void onApplied() { }
            public void onCancelled() { }
        };
    }

    private DiscountPolicy percent(String name, int percent) {
        return new DiscountPolicy() {
            public String name() { return name; }
            public int discount(int amount) { return amount * percent / 100; }
            public void onApplied() { }
            public void onCancelled() { }
        };
    }

    @Test
    void 정책이_없으면_금액이_그대로이다() {
        DiscountCalculator.Result result = DiscountCalculator.calculate(5_000, List.of());

        assertEquals(5_000, result.finalAmount());
        assertTrue(result.lines().isEmpty());
    }

    @Test
    void 할인은_목록_순서대로_앞선_할인이_반영된_금액에_적용된다() {
        // 10,000 - 10%(1,000) = 9,000 - 500 = 8,500
        DiscountCalculator.Result result =
                DiscountCalculator.calculate(10_000, List.of(percent("등급", 10), fixed("쿠폰", 500)));

        assertEquals(8_500, result.finalAmount());
        assertEquals(2, result.lines().size());
        assertEquals("등급", result.lines().get(0).name());
        assertEquals(1_000, result.lines().get(0).amount());
    }

    @Test
    void 순서가_바뀌면_결과도_달라진다() {
        // 10,000 - 500 = 9,500 - 10%(950) = 8,550
        DiscountCalculator.Result result =
                DiscountCalculator.calculate(10_000, List.of(fixed("쿠폰", 500), percent("등급", 10)));

        assertEquals(8_550, result.finalAmount());
    }

    @Test
    void 할인이_남은_금액을_넘으면_남은_금액까지만_깎는다() {
        DiscountCalculator.Result result =
                DiscountCalculator.calculate(300, List.of(fixed("쿠폰", 500)));

        assertEquals(0, result.finalAmount());
        assertEquals(300, result.lines().get(0).amount());
    }

    @Test
    void 할인액이_0인_정책은_내역에_남지_않지만_적용_시도_목록에는_포함된다() {
        DiscountPolicy none = fixed("없음", 0);
        DiscountCalculator.Result result = DiscountCalculator.calculate(5_000, new ArrayList<>(List.of(none)));

        assertTrue(result.lines().isEmpty());
        assertEquals(1, result.policies().size());
    }
}
