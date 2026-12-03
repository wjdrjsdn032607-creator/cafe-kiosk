package cafe.domain.order;

import cafe.domain.menu.MenuItem;

/**
 * 주문서의 한 줄: 같은 메뉴(같은 사이즈·온도·옵션)를 몇 개 시켰는지.
 * 예) "아이스 카페라떼 M + 휘핑크림" × 3
 *
 * Order가 메뉴를 이 단위로 보관하고, 영수증과 주문 내역이 그대로 읽는다.
 */
public record OrderLine(MenuItem item, int quantity) {

    public OrderLine {
        if (item == null) {
            throw new IllegalArgumentException("메뉴가 필요해요.");
        }
        if (quantity < 1) {
            throw new IllegalArgumentException("수량은 1 이상이어야 해요.");
        }
    }

    /** 메뉴 ID와 영수증 항목(사이즈·온도·옵션, 금액)이 모두 같으면 같은 메뉴로 본다. */
    public boolean hasSameMenu(MenuItem other) {
        return item.getId().equals(other.getId()) && item.priceLines().equals(other.priceLines());
    }

    /** 수량을 늘린 새 줄을 돌려준다. */
    public OrderLine plus(int more) {
        return new OrderLine(item, quantity + more);
    }

    /** 이 줄의 금액 = 한 개 가격 × 수량 */
    public int lineTotal() {
        return item.price() * quantity;
    }
}
