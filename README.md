# 🏢 회의실 예약 시스템

## 📋 프로젝트 개요

회의실 예약을 위한 **RESTful API 서버**입니다.

### 🛠️ 기술 스택
- **언어**: Java 17
- **프레임워크**: Spring Boot 3.3.0
- **데이터베이스**: MySQL 8.0
- **ORM**: Spring Data JPA
- **API 문서화**: Swagger (OpenAPI 3.0) - `springdoc-openapi`
- **빌드 도구**: Gradle
- **컨테이너**: Docker + Docker Compose
- **캐시**: Redis + Redisson (분산락 구현)
- **테스트**: JUnit 5 (단위/통합 테스트)

## 🚀 실행 방법

### Docker Compose로 전체 환경 실행

```bash
# 전체 환경 실행
docker-compose up

# 백그라운드 실행
docker-compose up -d

# 로그 확인
docker-compose logs -f app
```

### 로컬 개발 환경

```bash
# 프로젝트 빌드
./gradlew build

# 애플리케이션 실행
./gradlew bootRun
```

## 📚 API 문서

### Swagger UI 접속
- **URL**: http://localhost:8080/docs
- **설명**: 모든 API 엔드포인트를 테스트할 수 있습니다.

### 주요 API 엔드포인트

#### 회의실 관리
- `GET /meeting-rooms` - 회의실 목록 조회

#### 예약 관리
- `POST /reservations` - 예약 생성
- `GET /reservations/{reserveId}` - 예약 단건 조회
- `PUT /reservations` - 예약 수정
- `DELETE /reservations/{reserveId}` - 예약 취소

#### 결제 관리
- `POST /payments/reservations/{reservationId}` - 결제 처리
- `GET /payments/{paymentId}/status` - 결제 상태 조회

#### 웹훅
- `POST /webhooks/payments/card-payment` - A사 결제사 웹훅
- `POST /webhooks/payments/simple-payment` - B사 결제사 웹훅
- `POST /webhooks/payments/virtual-account` - C사 결제사 웹훅

## 🧪 테스트 실행

```bash
# 전체 테스트 실행
./gradlew test

# 특정 테스트 클래스 실행
./gradlew test --tests ReservationServiceTest

# 테스트 커버리지 확인
./gradlew test jacocoTestReport
```

## 🏗️ 시스템 아키텍처

### 핵심 컴포넌트

1. **회의실 관리**: MeetingRoom 도메인
2. **예약 관리**: Reservation 도메인
3. **결제 시스템**: Payment 도메인 (다중 결제사 추상화)
4. **사용자 관리**: User 도메인

### 결제 시스템 추상화

- **Strategy Pattern** 적용으로 결제사별 구현체 분리
- **Factory Pattern**으로 결제사별 서비스 선택
- **공통 데이터 모델**로 모든 결제사 응답 통일
- **PaymentResult** 공통 모델로 결제사별 상이한 응답 통일
- **PaymentStatus** 열거형으로 상태 표준화 (PENDING, SUCCESS, FAILED, CANCELLED)

### 지원하는 결제사

- **A사 결제사**: 신용카드 결제 (CardPaymentService)
- **B사 결제사**: 간편결제 (SimplePaymentService)
- **C사 결제사**: 가상계좌 결제 (VirtualAccountPaymentService)

## 🔒 비즈니스 규칙

1. **예약 시간 중복 방지**: 동일 회의실의 겹치는 시간 예약 불가
2. **시간 유효성**: 시작 시간 < 종료 시간
3. **예약 단위**: 정시(00분) 또는 30분 단위로만 예약 가능
4. **수용인원**: 예약 인원이 회의실 수용 인원을 초과할 수 없음
5. **사용자 검증**: 예약한 사용자만 결제 가능

## 🐳 Docker 환경

### 서비스 구성
- **app**: Spring Boot 애플리케이션 (포트 8080)
- **db**: MySQL 데이터베이스 (포트 3306)
- **redis**: Redis 캐시 (포트 6379)

### 환경 변수
- `SPRING_PROFILES_ACTIVE=docker`
- `SPRING_DATASOURCE_URL=jdbc:mysql://db:3306/meeting_db`
- `SPRING_DATASOURCE_USERNAME=root`
- `SPRING_DATASOURCE_PASSWORD=root1234`

## 🔄 동시성 제어

### 분산락 전략
- **예약 생성/수정**: 회의실 단위 락 (5초 보유, 3초 대기)
- **예약 취소**: 예약 단위 락 (3초 보유, 2초 대기)
- **결제 처리**: 예약 단위 락 (10초 보유, 5초 대기)
- **웹훅 처리**: 결제 단위 락 (5초 보유, 3초 대기)

### 동시성 제어 방식
- **회의실 단위 락**: 동일 회의실의 동시 예약 방지
- **예약 단위 락**: 특정 예약의 동시 수정/취소 방지
- **결제 단위 락**: 동일 예약의 중복 결제 방지
- **타임아웃 설정**: 각 작업별 적절한 대기 시간 설정
- **자동 락 해제**: Redisson의 자동 락 해제 메커니즘 활용

## 📈 확장성 및 아키텍처 설계

### 도메인 분리 설계

현재 프로젝트는 **확장성을 고려한 도메인 분리 설계**를 적용했습니다:

```
src/main/java/com/example/meeting/
├── meetingroom/     # 회의실 도메인 (독립적 서비스 가능)
├── reservation/     # 예약 도메인 (독립적 서비스 가능)
├── payment/        # 결제 도메인 (독립적 서비스 가능)
├── user/           # 사용자 도메인 (독립적 서비스 가능)
└── common/         # 공통 컴포넌트
```

### CQRS 패턴 적용 가능성

현재 구조는 **CQRS 패턴 적용이 용이**합니다:

- **Command**: 예약 생성/수정/취소, 결제 처리
- **Query**: 회의실 조회, 예약 조회, 결제 상태 조회

## 📝 개발 가이드

### 프로젝트 구조
```
src/main/java/com/example/meeting/
├── meetingroom/     # 회의실 도메인
├── reservation/     # 예약 도메인
├── payment/        # 결제 도메인
├── user/           # 사용자 도메인
├── common/         # 공통 컴포넌트
│   ├── constants/  # 상수 정의
│   ├── exception/  # 예외 처리
│   └── distributedlock/ # 분산락 서비스
└── config/         # 설정
```

### 새로운 결제사 추가 방법

1. `PaymentProviderType` enum에 새로운 타입 추가
2. `PaymentService` 인터페이스를 구현하는 새로운 서비스 클래스 생성
3. `PaymentFactory`에 새로운 서비스 등록

## 🚨 주의사항

- 결제 시스템은 Mock 구현으로 실제 결제는 처리되지 않습니다.
- 실제 운영 환경에서는 보안 설정을 추가해야 합니다.
- 데이터베이스 초기화는 애플리케이션 시작 시 자동으로 수행됩니다.
- 분산락은 Redis + Redisson을 기반으로 구현되어 있습니다.

## 📊 성능 최적화

### 구현된 최적화 사항
1. **N+1 문제 해결**: Fetch Join 쿼리 사용
2. **읽기 전용 트랜잭션**: `@Transactional(readOnly = true)` 적용
3. **분산락 시간 최적화**: 작업별 적절한 락 시간 설정
4. **JPA 배치 처리**: 배치 크기 및 페치 크기 최적화
5. **Redis 연결 풀**: Redisson 연결 풀 설정

### 모니터링
- **API 실행 시간**: AOP를 통한 성능 모니터링
- **SQL 로그**: P6Spy를 통한 SQL 쿼리 모니터링
- **분산락 상태**: Redis + Redisson을 통한 락 상태 모니터링 