package com.akkda.eat.config;

import com.akkda.eat.domain.food.model.FoodItem;
import com.akkda.eat.domain.food.model.FoodPackage;
import com.akkda.eat.domain.food.repository.FoodItemRepository;
import com.akkda.eat.domain.food.repository.FoodPackageRepository;
import com.akkda.eat.domain.food.type.FoodCategory;
import com.akkda.eat.domain.food.value.FoodItemId;
import com.akkda.eat.domain.food.value.FoodPackageId;
import com.akkda.eat.domain.food.value.FoodPackageInfo;
import com.akkda.eat.domain.store.model.Store;
import com.akkda.eat.domain.store.repository.StoreRepository;
import com.akkda.eat.domain.store.type.StoreCategory;
import com.akkda.eat.domain.store.value.StoreId;
import com.akkda.eat.domain.store.value.StoreInfo;
import com.akkda.eat.domain.user.model.User;
import com.akkda.eat.domain.user.repository.UserRepository;
import com.akkda.eat.domain.user.type.UserRole;
import com.akkda.eat.domain.user.value.UserId;
import com.akkda.eat.domain.user.value.UserInfo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Prisma 스타일의 데이터베이스 시드 기능
 * 
 * 사용 방법:
 * 1. 프로파일로 실행: java -jar app.jar --spring.profiles.active=seed
 * 2. Gradle task로 실행: ./gradlew seed
 */
@Slf4j
@Configuration
@Profile("seed")
@RequiredArgsConstructor
public class DatabaseSeeder {

    private final UserRepository userRepository;
    private final StoreRepository storeRepository;
    private final FoodPackageRepository foodPackageRepository;
    private final FoodItemRepository foodItemRepository;
    private final PasswordEncoder passwordEncoder;

    @Bean
    public CommandLineRunner seedDatabase() {
        return args -> {
            log.info("🌱 Starting database seeding...");

            // 기존 데이터 확인
            if (userRepository.count() > 0) {
                log.warn("⚠️  Database already contains data. Skipping seed.");
                return;
            }

            // 1. 사용자 생성
            User customer1 = createCustomer("customer1@example.com", "customer123", "홍길동", "010-1234-5678");
            User customer2 = createCustomer("customer2@example.com", "customer123", "김철수", "010-2345-6789");
            User owner1 = createOwner("owner1@example.com", "owner123", "이영희", "010-3456-7890");
            User owner2 = createOwner("owner2@example.com", "owner123", "박민수", "010-4567-8901");

            userRepository.saveAll(List.of(customer1, customer2, owner1, owner2));
            log.info("✅ Created {} users", userRepository.count());

            // 2. 가게 생성
            Store store1 = createStore(
                "맛있는 한식당",
                "정성스럽게 만든 한식 전문점입니다.",
                "서울특별시 강남구 테헤란로 123",
                "06123",
                new BigDecimal("37.5665"),
                new BigDecimal("126.9780"),
                "02-1234-5678",
                "https://example.com/store1.jpg",
                StoreCategory.RESTAURANT,
                owner1
            );

            Store store2 = createStore(
                "피자나라",
                "신선한 재료로 만든 이탈리안 피자",
                "서울특별시 서초구 서초대로 456",
                "06578",
                new BigDecimal("37.4837"),
                new BigDecimal("127.0324"),
                "02-2345-6789",
                "https://example.com/store2.jpg",
                StoreCategory.FAST_FOOD,
                owner2
            );

            Store store3 = createStore(
                "일본라면",
                "진한 육수와 쫄깃한 면발의 라멘 전문점",
                "서울특별시 마포구 홍대로 789",
                "04123",
                new BigDecimal("37.5563"),
                new BigDecimal("126.9234"),
                "02-3456-7890",
                "https://example.com/store3.jpg",
                StoreCategory.RESTAURANT,
                owner1
            );

            storeRepository.saveAll(List.of(store1, store2, store3));
            log.info("✅ Created {} stores", storeRepository.count());

            // 3. 음식 패키지 생성
            FoodPackage package1 = createFoodPackage(
                "한식 정식 세트",
                "밥, 국, 반찬이 포함된 한식 정식",
                new BigDecimal("15000"),
                FoodCategory.MEAL,
                10,
                LocalDateTime.now().plusDays(1),
                store1
            );

            FoodPackage package2 = createFoodPackage(
                "마르게리타 피자",
                "토마토, 모짜렐라 치즈, 바질이 들어간 클래식 피자",
                new BigDecimal("20000"),
                FoodCategory.MEAL,
                5,
                LocalDateTime.now().plusDays(2),
                store2
            );

            FoodPackage package3 = createFoodPackage(
                "돈코츠 라멘",
                "진한 돼지뼈 육수의 라멘",
                new BigDecimal("12000"),
                FoodCategory.MEAL,
                8,
                LocalDateTime.now().plusDays(1),
                store3
            );

            foodPackageRepository.saveAll(List.of(package1, package2, package3));
            log.info("✅ Created {} food packages", foodPackageRepository.count());

            // 4. 음식 아이템 생성
            FoodItem item1 = createFoodItem("밥", package1);
            FoodItem item2 = createFoodItem("된장국", package1);
            FoodItem item3 = createFoodItem("김치", package1);
            FoodItem item4 = createFoodItem("피자 도우", package2);
            FoodItem item5 = createFoodItem("라멘 면", package3);
            FoodItem item6 = createFoodItem("돈코츠 육수", package3);

            foodItemRepository.saveAll(List.of(item1, item2, item3, item4, item5, item6));
            log.info("✅ Created {} food items", foodItemRepository.count());

            log.info("🎉 Database seeding completed successfully!");
        };
    }

    private User createCustomer(String email, String password, String name, String phoneNumber) {
        UserId userId = UserId.generate();
        UserInfo userInfo = UserInfo.of(name, phoneNumber);
        String encodedPassword = passwordEncoder.encode(password);
        return new User(userId, userInfo, email, encodedPassword, UserRole.CUSTOMER);
    }

    private User createOwner(String email, String password, String name, String phoneNumber) {
        UserId userId = UserId.generate();
        UserInfo userInfo = UserInfo.of(name, phoneNumber);
        String encodedPassword = passwordEncoder.encode(password);
        return new User(userId, userInfo, email, encodedPassword, UserRole.STORE_OWNER);
    }

    private Store createStore(String name, String description, String address, String zipCode,
                             BigDecimal latitude, BigDecimal longitude, String phoneNumber,
                             String imageUrl, StoreCategory category, User owner) {
        StoreId storeId = StoreId.generate();
        StoreInfo storeInfo = StoreInfo.of(name, description, address, zipCode,
                latitude, longitude, phoneNumber, imageUrl);
        return new Store(storeId, storeInfo, category, owner);
    }

    private FoodPackage createFoodPackage(String name, String description, BigDecimal price,
                                         FoodCategory category, Integer quantity,
                                         LocalDateTime expirationTime, Store store) {
        FoodPackageId packageId = FoodPackageId.generate();
        FoodPackageInfo packageInfo = FoodPackageInfo.of(
            name, 
            description, 
            price, 
            price.multiply(new BigDecimal("0.8")), // 20% 할인
            null, // imageUrl
            expirationTime.minusHours(2), // pickupStartTime
            expirationTime // pickupEndTime
        );
        FoodPackage foodPackage = new FoodPackage(packageId, packageInfo, store.getId().getValue(), quantity, category);
        store.addFoodPackage(foodPackage);
        return foodPackage;
    }

    private FoodItem createFoodItem(String name, FoodPackage foodPackage) {
        FoodItemId itemId = FoodItemId.generate();
        FoodItem foodItem = new FoodItem(itemId, name, null, null, null, com.akkda.eat.domain.food.type.FoodType.OTHER);
        foodItem.setFoodPackageId(foodPackage.getId().getValue());
        foodPackage.getFoodItems().add(foodItem);
        return foodItem;
    }
}

