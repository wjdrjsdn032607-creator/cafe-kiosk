package cafe.domain.menu;

/**
 * 오트밀크 변경 (+600원).
 * 개방-폐쇄 원칙 확인용으로 추가한 옵션: 이 클래스와 Option enum 한 줄만 추가했고,
 * Order, OrderService, OrderScreen은 수정하지 않았다.
 */
public class OatMilk extends OptionDecorator {

    public OatMilk(MenuItem inner) {
        super(inner, "오트밀크", 600);
    }
}
