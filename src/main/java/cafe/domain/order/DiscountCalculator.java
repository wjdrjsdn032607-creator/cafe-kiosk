package cafe.domain.order;

import cafe.domain.discount.DiscountPolicy;

import java.util.ArrayList;
import java.util.List;

/**
 * 할인 정책을 순서대로 적용해 최종 금액과 할인 내역을 계산한다.
 *
 * [의존성 역전] 어떤 할인(등급, 쿠폰 등)이 들어오는지 모르고 DiscountPolicy 타입만 안다.
 * 어떤 할인을 어떤 순서로 적용할지는 호출하는 쪽(OrderService)이 정해서 넘긴다.
 */
public final class DiscountCalculator {

    private DiscountCalculator() {
    }

    /** 정책 목록의 순서대로 적용한다. 각 할인은 앞선 할인이 반영된 금액을 기준으로 계산하고, 금액을 넘어 깎지 않는다. */
    public static Result calculate(int subtotal, List<DiscountPolicy> policies) {
        List<DiscountLine> lines = new ArrayList<>();
        int running = subtotal;

        for (DiscountPolicy policy : policies) {
            int discount = Math.min(policy.discount(running), running);
            if (discount > 0) {
                lines.add(new DiscountLine(policy.name(), discount));
                running -= discount;
            }
        }

        return new Result(running, List.copyOf(lines), List.copyOf(policies));
    }

    /** finalAmount: 모든 할인을 적용한 금액, lines: 실제로 깎인 할인 내역, policies: 적용을 시도한 모든 정책 */
    public record Result(int finalAmount, List<DiscountLine> lines, List<DiscountPolicy> policies) {
    }
}
