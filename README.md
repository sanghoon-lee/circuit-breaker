# Circuit Breaker + Retry Demo

이 프로젝트는 Resilience4j를 사용하여  
**Circuit Breaker와 Retry 패턴의 동작을 직접 확인하기 위한 토이 프로젝트**입니다.

---

## 프로젝트 소개

서비스 간 호출 환경에서 발생할 수 있는 장애 상황을 가정하고,  
Retry와 Circuit Breaker가 어떻게 동작하는지를 코드로 직접 확인할 수 있도록 구성했습니다.

- Retry: 일시적인 오류에 대해 재시도
- Circuit Breaker: 반복되는 실패 상황에서 호출 차단

두 패턴을 함께 적용했을 때의 동작 흐름을 확인하는 것이 이 프로젝트의 핵심입니다.

---

## 프로젝트 목적

이 프로젝트는 다음과 같은 내용을 확인하는 것을 목표로 합니다.

- Retry는 실제로 몇 번 재시도되는가?
- Circuit Breaker는 어떤 기준으로 OPEN 상태가 되는가?
- OPEN 상태에서 호출이 실제로 차단되는가?
- 일정 시간이 지나면 어떻게 HALF_OPEN으로 전환되는가?
- 정상 상태로 복구되면 다시 CLOSED로 돌아가는가?

---

## 소스코드 구조

```text
src/main/java/sanghoon/study/circuitbreaker/demo
 │
 ├─ DemoApplication.java
 ├─ config
 │   └─ RestClientConfig.java
 ├─ order
 │   ├─ OrderController.java
 │   └─ OrderService.java
 └─ payment
     ├─ PaymentController.java
     └─ PaymentToggleService.java
```

---

## 구성 설명
* OrderService
    - PaymentService를 호출하는 클라이언트 역할
    - Retry + Circuit Breaker 적용
  
* PaymentService
    - 실제 호출 대상 서비스 역할
    - toggle API를 통해 정상/장애 상태 전환 가능

---

## 주요 동작 구조

```text
Client
  ↓
OrderService (Retry + CircuitBreaker)
  ↓
PaymentService (toggle 가능)
```

* 하나의 애플리케이션 내에서 동작
* 외부 서비스 없이 내부 호출로 테스트 가능

---

## 실행 방법

```bash
./gradlew bootRun
```

---

## 테스트 방법

### 1. PaymentService 상태 확인

```bash
curl http://localhost:8080/payments/status
```

### 2.정상 상태로 설정
```bash
curl -X POST "http://localhost:8080/payments/toggle?enabled=true"
```

### 3. 정상 호출
```bash
curl -X POST "http://localhost:8080/orders/{order id}/pay"
```

### 4. 장애 상태로 전환
```bash
curl -X POST "http://localhost:8080/payments/toggle?enabled=false"
```   

### 5. 실패 상황 테스트
```bash
curl -X POST "http://localhost:8080/orders/2001/pay"
curl -X POST "http://localhost:8080/orders/2002/pay"
curl -X POST "http://localhost:8080/orders/2003/pay"
curl -X POST "http://localhost:8080/orders/2004/pay"
```
**확인 포인트**
* Retry로 인해 동일 요청이 여러 번 호출되는지 확인
* 일정 실패 이후 Circuit Breaker가 OPEN 되는지 확인
* 이후 요청이 실제 호출 없이 fallback으로 처리되는지 확인

### 6. 복구 테스트
```bash
curl -X POST "http://localhost:8080/payments/toggle?enabled=true"
```
→ 일정 시간(waitDurationInOpenState) 이후
```bash
curl -X POST http://localhost:8080/orders/3001/pay
```

**확인 포인트**
* HALF_OPEN 상태에서 일부 호출 허용
* 성공 시 CLOSED로 복구

**기대 동작 흐름**
* 정상 → 실패 발생 → Retry 수행 → 실패 누적
→ Circuit Breaker OPEN → 호출 차단 (fallback)
→ 일정 시간 후 HALF_OPEN → 정상 시 CLOSED