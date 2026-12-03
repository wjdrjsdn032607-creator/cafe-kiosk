# 12주차 GitHub Issues 목록

Issues 탭 → New issue에 제목과 본문을 붙여넣고, 오른쪽 Assignees에 담당자를 지정한다.
브랜치 이름은 담당별로 `feature/menu`, `feature/member`, `feature/discount-payment`, `feature/order-ui`를 쓴다.
PR 설명에 `Closes #번호`를 적으면 병합할 때 이슈가 닫힌다.

## 이슈 1: [A] 메뉴·옵션 코드 리뷰와 SOLID 점검
담당: 조민규 / 브랜치: `feature/menu`

- [ ] `MenuItem`, `Beverage`, `OptionDecorator` 계층을 읽고 각 클래스를 만든 이유를 두 문장으로 정리한다.
- [ ] 새 옵션(예: 얼음 추가)을 추가할 때 어떤 클래스를 수정하는지 확인한다.
- [ ] 리스코프 치환: 자식 클래스가 `price()`는 0 이상이라는 약속을 지키는지 확인한다.
- [ ] 고칠 부분이 있으면 PR로 올리고 README 9장에 기록한다.

## 이슈 2: [B] 회원·등급·포인트 코드 리뷰와 SOLID 점검
담당: 신준서 / 브랜치: `feature/member`

- [ ] `Member`, `GuestMember`, `MembershipGrade` 구현체를 읽고 각 클래스의 역할을 정리한다.
- [ ] 등급을 `enum`이 아니라 인터페이스로 둔 이유를 팀 언어로 적는다. (진행 문서 8장)
- [ ] 인터페이스 분리: `GuestMember`의 빈 메소드가 문제가 없는지 검토한다.
- [ ] 새 등급(예: Platinum)을 추가하는 시연을 준비한다.

## 이슈 3: [C] 할인·결제 코드 리뷰와 SOLID 점검
담당: 심은지 / 브랜치: `feature/discount-payment`

- [x] `DiscountPolicy` 구현체와 `Payment` 계층을 읽고 각 클래스의 역할을 정리한다.
- [x] 할인 적용 순서(등급 → 쿠폰)가 코드에서 어디에 정해지는지 찾아 설명한다.
- [x] 새 할인 정책을 추가하는 시연을 준비한다.
- [x] 쿠폰이 결제 성공 후에만 사용 처리되는 이유를 정리한다.

> 정리한 내용은 `docs/class-owners.md`의 C 파트에 있다. (12/3, 심은지)

## 이슈 4: [D] 주문·서비스·UI 코드 리뷰와 SOLID 점검
담당: 정건우 / 브랜치: `feature/order-ui`

- [ ] `Order`, `OrderService`, `Receipt`, `ConsoleApp`을 읽고 주문 한 건의 메소드 호출 순서를 그려 본다.
- [ ] 단일 책임: `Order`가 너무 많은 일을 하는지 검토한다.
- [ ] 의존성 역전: 서비스가 구체 저장소가 아니라 인터페이스에만 의존하는지 확인한다.
- [ ] 알려진 한계(결제 실패 시 주문번호 소비 등) 중 고칠 것을 정한다.

## 이슈 5: [전원] README TODO 채우기
- [ ] 팀 구성, 생성형 AI 활용 수준, 설계 개선 내용, 테스트 결과를 채운다.
- [ ] 팀 PC에서 `./gradlew test`를 실행한 결과를 기록한다.
- [ ] 제출 전에 `TODO`를 검색해서 남은 곳이 없는지 확인한다.

## 이슈 6: [전원] 13주차 중간 점검 준비
- [ ] 콘솔 핵심 기능이 모두 동작하고 테스트가 통과하는지 확인한다.
- [ ] 웹 확장 진행 여부를 결정하고 기록한다.
