# 개발 환경 설정 가이드

## 필수 요구사항

- Java 17 이상
- Gradle 7.0 이상
- Docker & Docker Compose (선택사항)
- IDE (IntelliJ IDEA, Eclipse, VS Code 등)

## 로컬 개발 환경 설정

### 1. 프로젝트 클론

```bash
git clone <repository-url>
cd akkda-eat
```

### 2. IDE 설정

- IntelliJ IDEA를 사용하는 경우:
  - File → Open → 프로젝트 폴더 선택
  - Gradle 프로젝트로 인식되도록 설정
  - Lombok 플러그인 설치 및 활성화

### 3. 데이터베이스 설정

개발 환경에서는 H2 인메모리 데이터베이스를 사용합니다.

- H2 콘솔 접속: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: `password`

### 4. 애플리케이션 실행

```bash
# Gradle로 실행
./gradlew bootRun

# 또는 IDE에서 AkkdaEatApplication.java 실행
```

### 5. API 테스트

- Swagger UI: http://localhost:8080/swagger-ui.html (설정된 경우)
- Postman 또는 curl을 사용한 API 테스트

## Docker 환경 설정

### 1. Docker Compose 실행

```bash
# 백그라운드 실행
docker-compose up -d

# 로그 확인
docker-compose logs -f app
```

### 2. 서비스 확인

- API 서버: http://localhost:8080
- PostgreSQL: localhost:5432
- Redis: localhost:6379

### 3. 컨테이너 관리

```bash
# 서비스 중지
docker-compose down

# 볼륨까지 삭제
docker-compose down -v

# 재빌드
docker-compose up --build
```

## 데이터베이스 마이그레이션

### 개발 환경 (H2)

- `ddl-auto: create-drop` 설정으로 자동 테이블 생성/삭제
- 애플리케이션 시작 시 스키마 자동 생성

### 운영 환경 (PostgreSQL)

- `ddl-auto: update` 설정으로 스키마 자동 업데이트
- 필요시 Flyway 또는 Liquibase 사용 권장

## 테스트 실행

### 단위 테스트

```bash
./gradlew test
```

### 통합 테스트

```bash
./gradlew integrationTest
```

### 전체 테스트

```bash
./gradlew check
```

## 코드 스타일 및 품질

### Checkstyle 설정

```bash
./gradlew checkstyleMain
```

### SpotBugs 정적 분석

```bash
./gradlew spotbugsMain
```

## 디버깅

### 로그 레벨 설정

`application.yml`에서 로그 레벨 조정:

```yaml
logging:
  level:
    com.akkda: DEBUG
    org.springframework.security: DEBUG
```

### 프로파일 설정

- `application.yml`: 기본 설정
- `application-docker.yml`: Docker 환경 설정
- `application-test.yml`: 테스트 환경 설정

## 성능 모니터링

### Actuator 엔드포인트

- Health Check: http://localhost:8080/actuator/health
- Metrics: http://localhost:8080/actuator/metrics
- Info: http://localhost:8080/actuator/info

## 문제 해결

### 일반적인 문제들

1. **포트 충돌**

   - 8080 포트가 사용 중인 경우 `application.yml`에서 포트 변경

2. **데이터베이스 연결 오류**

   - H2 데이터베이스 설정 확인
   - PostgreSQL 연결 정보 확인

3. **JWT 토큰 오류**

   - `jwt.secret` 설정 확인
   - 토큰 만료 시간 확인

4. **CORS 오류**
   - `SecurityConfig`에서 CORS 설정 확인
   - 프론트엔드 도메인 허용 설정

### 로그 분석

```bash
# 애플리케이션 로그 확인
tail -f logs/application.log

# Docker 로그 확인
docker-compose logs -f app
```

## 개발 워크플로우

1. **기능 개발**

   - Feature 브랜치 생성
   - 도메인 모델 → 서비스 → 컨트롤러 순서로 개발
   - 단위 테스트 작성

2. **코드 리뷰**

   - Pull Request 생성
   - 코드 리뷰 요청
   - 피드백 반영

3. **배포**
   - 메인 브랜치 머지
   - Docker 이미지 빌드
   - 운영 환경 배포

## 추가 도구

### API 문서화

- Swagger/OpenAPI 3.0 설정 권장
- Postman Collection 생성

### 모니터링

- Prometheus + Grafana 설정
- ELK Stack (Elasticsearch, Logstash, Kibana) 설정

### CI/CD

- GitHub Actions 또는 Jenkins 설정
- 자동 테스트 및 배포 파이프라인 구성
