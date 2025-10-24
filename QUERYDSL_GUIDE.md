# QueryDSL 활성화 가이드

## 🚀 QueryDSL 완전 활성화 방법

### 1. 프로젝트 빌드 (Q클래스 생성)

```bash
# Gradle로 빌드하여 QueryDSL Q클래스 생성
./gradlew clean build

# 또는 IDE에서 Gradle 빌드 실행
```

### 2. 생성된 Q클래스 확인

빌드 후 다음 위치에 Q클래스들이 생성됩니다:

- `build/generated/querydsl/com/akkda/eat/domain/food/QFoodPackage.java`
- `build/generated/querydsl/com/akkda/eat/domain/order/QOrder.java`
- `build/generated/querydsl/com/akkda/eat/domain/store/QStore.java`
- `build/generated/querydsl/com/akkda/eat/domain/user/QUser.java`

### 3. QueryDslService.java 업데이트

Q클래스 생성 후 다음 import들을 추가하고 실제 구현을 활성화하세요:

```java
import com.akkda.eat.domain.food.QFoodPackage;
import com.akkda.eat.domain.order.QOrder;
import com.akkda.eat.domain.order.QOrderItem;
import com.akkda.eat.domain.store.QStore;
import com.akkda.eat.domain.user.QUser;
```

### 4. 실제 QueryDSL 쿼리 구현 예시

```java
public List<FoodPackage> findAvailableFoodPackagesFromActiveStores() {
    QFoodPackage foodPackage = QFoodPackage.foodPackage;
    QStore store = QStore.store;

    return queryFactory
            .selectFrom(foodPackage)
            .join(foodPackage.store, store)
            .where(
                store.status.eq(StoreStatus.ACTIVE)
                .and(foodPackage.status.eq(PackageStatus.AVAILABLE))
            )
            .fetch();
}
```

### 5. 테스트

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- QueryDSL API: `/api/querydsl` 엔드포인트들

## 📝 현재 상태

- ✅ QueryDSL 의존성 추가 완료
- ✅ 설정 클래스 생성 완료
- ✅ 기본 서비스 구조 완료
- ⏳ Q클래스 생성 대기 중 (빌드 필요)
- ⏳ 실제 쿼리 구현 대기 중

## 🔧 문제 해결

만약 Q클래스가 생성되지 않는다면:

1. `./gradlew clean` 실행
2. IDE 재시작
3. `./gradlew build` 재실행
