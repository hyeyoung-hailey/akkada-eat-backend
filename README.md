# Akkda Eat API

Too Good To Go를 벤치마킹한 음식 낭비 방지 플랫폼의 백엔드 API 서버입니다.

## 🚀 주요 기능

- **사용자 관리**: 회원가입, 로그인, 프로필 관리
- **가게 관리**: 가게 등록, 수정, 상태 관리
- **음식 패키지 관리**: 음식 패키지 생성, 수정, 재고 관리
- **주문 관리**: 주문 생성, 확인, 취소, 완료
- **위치 기반 검색**: 근처 가게 및 음식 패키지 검색
- **실시간 알림**: 주문 상태 변경, 품절, 만료 알림

## 🏗️ 아키텍처

### Domain-Driven Design (DDD)

- **User Domain**: 사용자, 주소 관리
- **Store Domain**: 가게, 운영시간 관리
- **Food Domain**: 음식 패키지, 음식 아이템 관리
- **Order Domain**: 주문, 주문 아이템 관리

### Event-Driven Development (EDD)

- **Domain Events**: 주문 생성/확인/취소/완료, 음식 패키지 품절/만료, 사용자/가게 등록
- **Event Handlers**: 비즈니스 로직 처리 및 알림 발송

## 🛠️ 기술 스택

- **Backend**: Spring Boot 3.2.0, Java 17
- **Database**: PostgreSQL, H2 (개발용)
- **Security**: Spring Security, JWT
- **ORM**: Spring Data JPA, Hibernate
- **Container**: Docker, Docker Compose
- **Build Tool**: Gradle

## 📋 API 엔드포인트

### 인증 (Authentication)

- `POST /api/auth/register` - 회원가입
- `POST /api/auth/login` - 로그인

### 가게 (Store)

- `GET /api/stores` - 모든 가게 조회
- `GET /api/stores/{id}` - 가게 상세 조회
- `GET /api/stores/nearby` - 근처 가게 검색
- `GET /api/stores/search` - 가게명으로 검색
- `POST /api/stores` - 가게 등록
- `PUT /api/stores/{id}` - 가게 정보 수정

### 음식 패키지 (Food Package)

- `GET /api/food-packages` - 음식 패키지 조회
- `GET /api/food-packages/{id}` - 음식 패키지 상세 조회
- `GET /api/food-packages/nearby` - 근처 음식 패키지 검색
- `GET /api/food-packages/store/{storeId}` - 특정 가게의 음식 패키지 조회
- `POST /api/food-packages` - 음식 패키지 생성
- `PUT /api/food-packages/{id}` - 음식 패키지 수정
- `POST /api/food-packages/{id}/reserve` - 음식 패키지 예약

### 주문 (Order)

- `GET /api/orders/my-orders` - 내 주문 목록 조회
- `GET /api/orders/{id}` - 주문 상세 조회
- `POST /api/orders` - 주문 생성
- `POST /api/orders/{id}/items` - 주문에 아이템 추가
- `POST /api/orders/{id}/confirm` - 주문 확인
- `POST /api/orders/{id}/cancel` - 주문 취소
- `POST /api/orders/{id}/complete` - 주문 완료

## 🚀 실행 방법

### 로컬 개발 환경

1. **저장소 클론**

   ```bash
   git clone <repository-url>
   cd akkda-eat
   ```

2. **Docker로 데이터베이스 실행**

   ```bash
   docker-compose up -d
   ```

3. **데이터베이스 시드 (Prisma 스타일)**

   ```bash
   ./gradlew seed
   ```

   또는 프로파일로 실행:

   ```bash
   ./gradlew bootRun --args='--spring.profiles.active=seed'
   ```

4. **애플리케이션 실행**

   ```bash
   ./gradlew bootRun
   ```

5. **H2 데이터베이스 콘솔 접속** (H2 사용 시)
   - URL: http://localhost:8080/h2-console
   - JDBC URL: `jdbc:h2:mem:testdb`
   - Username: `sa`
   - Password: `password`

### Docker 환경

1. **Docker Compose로 실행**

   ```bash
   docker-compose up -d
   ```

2. **애플리케이션 접속**
   - API: http://localhost:8080
   - PostgreSQL: localhost:5432
   - Redis: localhost:6379

## 📊 데이터베이스 스키마

### 주요 엔티티

- **users**: 사용자 정보
- **user_addresses**: 사용자 주소 정보
- **stores**: 가게 정보
- **store_operating_hours**: 가게 운영시간
- **food_packages**: 음식 패키지
- **food_items**: 음식 아이템
- **orders**: 주문 정보
- **order_items**: 주문 아이템

## 🔐 보안

- **JWT 토큰 기반 인증**
- **Spring Security 설정**
- **CORS 설정**
- **비밀번호 암호화 (BCrypt)**

## 📝 개발 가이드

### 코드 구조

```
src/main/java/com/akkda/eat/
├── api/                    # API 레이어
│   ├── controller/         # REST 컨트롤러
│   └── dto/               # 데이터 전송 객체
├── application/            # 애플리케이션 레이어
│   ├── service/           # 서비스 클래스
│   └── event/             # 이벤트 핸들러
├── domain/                 # 도메인 레이어
│   ├── user/              # 사용자 도메인
│   ├── store/             # 가게 도메인
│   ├── food/              # 음식 도메인
│   ├── order/             # 주문 도메인
│   └── common/            # 공통 도메인
├── security/              # 보안 설정
└── config/                # 설정 클래스
```

### 이벤트 시스템

- 도메인 이벤트를 통한 느슨한 결합
- 비동기 이벤트 처리
- 확장 가능한 이벤트 핸들러 구조

## 🤝 기여하기

1. Fork the Project
2. Create your Feature Branch (`git checkout -b feature/AmazingFeature`)
3. Commit your Changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to the Branch (`git push origin feature/AmazingFeature`)
5. Open a Pull Request

## 📄 라이선스

이 프로젝트는 MIT 라이선스 하에 배포됩니다. 자세한 내용은 `LICENSE` 파일을 참조하세요.

## 📞 문의

프로젝트에 대한 문의사항이 있으시면 이슈를 생성해 주세요.
