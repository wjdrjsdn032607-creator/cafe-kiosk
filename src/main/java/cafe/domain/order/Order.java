package cafe.domain.order;

import cafe.common.CafeException;
import cafe.domain.discount.DiscountPolicy;
import cafe.domain.member.Customer;
import cafe.domain.menu.MenuItem;
import cafe.domain.payment.Payment;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * 주문 상태, 결제, 포인트 적립 및 취소를 관리한다. 할인 계산은 DiscountCalculator에 위임한다.
 * (서비스는 객체를 연결만 한다.)
 *
 * [은닉성] 상태(status)는 checkout()/cancel()로만 바뀌고, 잘못된 순서의 호출은 예외가 된다.
 * [다형성] MenuItem, DiscountPolicy, Payment, Customer 타입만 알고 구체 클래스는 모른다.
 */
public class Order {

    private final String id;
    private final Customer customer;
    private final LocalDateTime createdAt;
    private final List<OrderLine> lines = new ArrayList<>();   // 메뉴와 수량을 한 줄로 관리한다.
    private final List<DiscountLine> discountLines = new ArrayList<>();
    private final List<DiscountPolicy> appliedPolicies = new ArrayList<>();   // 취소할 때 되돌리기 위해 기억
    private OrderStatus status = OrderStatus.CREATED;
    private Payment payment;
    private int paidAmount;
    private int earnedPoints;
    private String gradeAtOrder;   // 결제할 때의 등급 이름. 나중에 승급·강등돼도 영수증은 이 값을 쓴다.

    public Order(String id, Customer customer, Clock clock) {
        this.id = Objects.requireNonNull(id, "주문번호가 필요해요.");
        this.customer = Objects.requireNonNull(customer, "고객이 필요해요.");
        this.createdAt = LocalDateTime.now(clock);
    }

    /** 메뉴 한 개를 담는다. */
    public void addItem(MenuItem item) {
        addItem(item, 1);
    }

    /** 메뉴를 수량만큼 담는다. 이미 담은 것과 같은 메뉴면 그 줄의 수량을 늘린다. */
    public void addItem(MenuItem item, int quantity) {
        if (status != OrderStatus.CREATED) {
            throw new CafeException("결제가 끝난 주문에는 메뉴를 추가할 수 없어요.");
        }
        OrderLine added = new OrderLine(Objects.requireNonNull(item, "메뉴가 필요해요."), quantity);
        for (int i = 0; i < lines.size(); i++) {
            if (lines.get(i).hasSameMenu(added.item())) {
                lines.set(i, lines.get(i).plus(added.quantity()));
                return;
            }
        }
        lines.add(added);
    }

    /** 할인 전 금액 (모든 줄의 금액 합). */
    public int subtotal() {
        return lines.stream().mapToInt(OrderLine::lineTotal).sum();
    }

    /**
     * 넘겨받은 할인 정책을 순서대로 적용하고 결제한 뒤 포인트를 적립한다.
     * 어떤 할인을 쓸지는 모르고 DiscountPolicy 타입으로만 다룬다. (등급 할인도 호출하는 쪽에서 목록에 넣는다.)
     * 결제가 실패하면 주문 상태와 쿠폰은 그대로 남는다.
     */
    public Receipt checkout(Payment payment, List<DiscountPolicy> discountPolicies) {
        if (status != OrderStatus.CREATED) {
            throw new CafeException("이미 처리된 주문이에요.");
        }
        if (lines.isEmpty()) {
            throw new CafeException("주문할 메뉴가 없어요.");
        }

        String gradeName = customer.getGrade().name();

        DiscountCalculator.Result result = DiscountCalculator.calculate(subtotal(), discountPolicies);

        int running = result.finalAmount();

        payment.pay(running);          // 실패하면 여기서 예외, 아래는 실행되지 않는다.
        result.policies().forEach(DiscountPolicy::onApplied);

        this.discountLines.addAll(result.lines());
        this.appliedPolicies.addAll(result.policies());
        this.payment = payment;
        this.paidAmount = running;
        // 적립 기준 금액은 결제 수단이 정한다. (카드: 전액, 포인트: 0원) → Order는 결제 수단 종류를 몰라도 됨
        this.earnedPoints = customer.earn(payment.earnableAmount(running));
        this.gradeAtOrder = gradeName;
        this.status = OrderStatus.PAID;
        return new Receipt(this);
    }

    /** 결제 완료 주문만 취소할 수 있다. 환불하고, 적립 포인트와 사용한 쿠폰을 되돌린다. */
    public void cancel() {
        if (status == OrderStatus.CANCELLED) {
            throw new CafeException("이미 취소된 주문이에요.");
        }
        if (status != OrderStatus.PAID) {
            throw new CafeException("결제 전 주문은 취소할 수 없어요.");
        }
        customer.checkCanReverse(earnedPoints);
        payment.refund(paidAmount);
        customer.reverseEarn(payment.earnableAmount(paidAmount), earnedPoints);
        appliedPolicies.forEach(DiscountPolicy::onCancelled);   // 쿠폰이면 다시 쓸 수 있게 됨
        status = OrderStatus.CANCELLED;
    }

    public Receipt receipt() {
        return new Receipt(this);
    }

    public String getId() {
        return id;
    }

    /** 주문(결제)했을 때의 등급 이름. 결제 전이면 지금 등급을 돌려준다. */
    public String getGradeAtOrder() {
        return gradeAtOrder != null ? gradeAtOrder : customer.getGrade().name();
    }

    public Customer getCustomer() {
        return customer;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /** 주문서의 줄(메뉴 + 수량). 영수증과 주문 내역이 이 목록을 그대로 읽는다. */
    public List<OrderLine> getLines() {
        return Collections.unmodifiableList(lines);
    }

    public List<DiscountLine> getDiscountLines() {
        return Collections.unmodifiableList(discountLines);
    }

    public OrderStatus getStatus() {
        return status;
    }

    public int getPaidAmount() {
        return paidAmount;
    }

    public int getEarnedPoints() {
        return earnedPoints;
    }

    public String getPaymentName() {
        return payment == null ? "-" : payment.methodName();
    }
}
