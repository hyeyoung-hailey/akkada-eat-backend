# API 문서

## 인증 (Authentication)

### 회원가입

```http
POST /api/auth/register
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123",
  "name": "홍길동",
  "phoneNumber": "010-1234-5678",
  "role": "CUSTOMER"
}
```

### 로그인

```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "user@example.com",
  "password": "password123"
}
```

## 가게 (Store)

### 가게 등록

```http
POST /api/stores
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "맛있는 베이커리",
  "description": "신선한 빵과 디저트를 판매합니다",
  "address": "서울시 강남구 테헤란로 123",
  "zipCode": "06292",
  "latitude": 37.5665,
  "longitude": 126.9780,
  "phoneNumber": "02-1234-5678",
  "imageUrl": "https://example.com/store-image.jpg",
  "category": "BAKERY"
}
```

### 근처 가게 검색

```http
GET /api/stores/nearby?latitude=37.5665&longitude=126.9780&radius=5.0
```

### 가게 상세 조회

```http
GET /api/stores/{storeId}
```

## 음식 패키지 (Food Package)

### 음식 패키지 생성

```http
POST /api/food-packages
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "오늘의 빵 세트",
  "description": "다양한 빵과 페이스트리가 포함된 세트",
  "originalPrice": 15000,
  "discountPrice": 5000,
  "quantity": 10,
  "imageUrl": "https://example.com/bread-set.jpg",
  "category": "BAKERY",
  "pickupStartTime": "2024-01-01T18:00:00",
  "pickupEndTime": "2024-01-01T20:00:00"
}
```

### 근처 음식 패키지 검색

```http
GET /api/food-packages/nearby?latitude=37.5665&longitude=126.9780&radius=5.0
```

### 음식 패키지 예약

```http
POST /api/food-packages/{packageId}/reserve?quantity=2
Authorization: Bearer <token>
```

## 주문 (Order)

### 주문 생성

```http
POST /api/orders
Authorization: Bearer <token>
Content-Type: application/json

{
  "pickupAddress": "서울시 강남구 테헤란로 123",
  "pickupTime": "2024-01-01T19:00:00",
  "notes": "문 앞에 놓아주세요"
}
```

### 주문에 아이템 추가

```http
POST /api/orders/{orderId}/items?foodPackageId=1&quantity=2
Authorization: Bearer <token>
```

### 주문 확인

```http
POST /api/orders/{orderId}/confirm
Authorization: Bearer <token>
```

### 내 주문 목록 조회

```http
GET /api/orders/my-orders
Authorization: Bearer <token>
```

## 응답 예시

### 성공 응답

```json
{
  "id": 1,
  "name": "맛있는 베이커리",
  "description": "신선한 빵과 디저트를 판매합니다",
  "address": "서울시 강남구 테헤란로 123",
  "status": "ACTIVE",
  "category": "BAKERY",
  "createdAt": "2024-01-01T10:00:00",
  "updatedAt": "2024-01-01T10:00:00"
}
```

### 에러 응답

```json
{
  "timestamp": "2024-01-01T10:00:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Email already exists",
  "path": "/api/auth/register"
}
```

## 상태 코드

- **200 OK**: 요청 성공
- **201 Created**: 리소스 생성 성공
- **400 Bad Request**: 잘못된 요청
- **401 Unauthorized**: 인증 실패
- **403 Forbidden**: 권한 없음
- **404 Not Found**: 리소스 없음
- **500 Internal Server Error**: 서버 오류
