<div align="center">
  <img width="160" height="160" alt="서버 캐릭터 6단계" src="images/logo.png" />
  <h1>simple-http-server step6</h1>
  <p><strong>HttpService 계층과 405 처리</strong></p>
  <p>URI별 `HttpService`로 요청을 나누고 GET·POST 허용 여부에 따라 405를 응답하는 HTTP 서버입니다.<br/>
  Java 소켓으로 HTTP 서버를 단계별로 구현하는 수업 과제의 6단계입니다.<br/>
  📅 <b>개발 기간</b> : 2026.10.16</p>
</div>

## 구현 내용

- `HttpService`가 메서드에 따라 `doGet`·`doPost`를 호출하고, 재정의하지 않은 메서드는 `405 - Method Not Allowd` 예외를 던집니다.
- `HttpJob`이 URI를 보고 `IndexHttpService`(`/index.html`), `InfoHttpService`(`/info.html`), `NotFoundHttpService`를 고릅니다.
- `InfoHttpService`가 쿼리 파라미터 `id`, `name`(URL 디코딩), `age`를 `info.html`의 `${id}`, `${name}`, `${age}`에 치환합니다.
- `HttpJob`이 405 예외를 받으면 `MethodNotAllowedService`가 `405.html`로 응답합니다.

## 화면

서버를 띄우고 브라우저에서 확인한 결과입니다.

| /index.html 요청 | /info.html 요청(파라미터 없음) | 없는 주소 요청: 404 |
|---|---|---|
| <img alt="/index.html 요청" src="images/screen-index-html.png" /> | <img alt="/info.html 요청(파라미터 없음)" src="images/screen-info-html.png" /> | <img alt="없는 주소 요청: 404" src="images/screen-nothing-html.png" /> |

## Tech Stacks

| 구분 | 기술 스택 |
|---|---|
| **Backend** | ![Java](https://img.shields.io/badge/Java_21-007396?style=flat&logo=openjdk&logoColor=white) ![Maven](https://img.shields.io/badge/Maven-C71A36?style=flat&logo=apachemaven&logoColor=white) ![JUnit5](https://img.shields.io/badge/JUnit5-25A162?style=flat&logo=junit5&logoColor=white) ![Lombok](https://img.shields.io/badge/Lombok-BC4521?style=flat) ![Logback](https://img.shields.io/badge/Logback-1D1D1D?style=flat) |

## 디렉터리 구조

`src/main/java/com/nhnacademy/` 아래입니다.

| 경로 | 내용 |
|---|---|
| `http/service/` | `HttpService`와 Index·Info·NotFound·MethodNotAllowed 구현 |
| `http/channel/` | `RequestChannel`, `HttpJob`, `Executable` |
| `http/request/, response/, util/` | 요청·응답 객체, `ResponseUtils` |
| `resources/` | `index.html`, `info.html`, `404.html`, `405.html` |

테스트는 `src/test/java`에 있습니다. `IndexHttpServiceTest`, `InfoHttpServiceTest`, `NotFoundHttpServiceTest`, `MethodNotAllowedServiceTest`, `MethodNotAllowedIntegrationTest`.

## 실행 방법

Java 21과 Maven이 필요합니다.

```bash
mvn test
```

`App` 클래스의 `main`을 실행하면 서버가 8080 포트에서 시작합니다.
