# bubble-pal-api-svc

Spring Boot **캐릭터·게시글 생성 API** (공개 + internal). Mongo `characters` 조회·생성 오케스트레이션. 게시글 SoT는 **board**.

**SOT:** 클러스터 env·Mongo URL은 **`infra/k3s/values/bubble-pal-api/`** (및 공통 `values-backend`). 충돌 시 infra가 정답.

## 설정

| 환경 변수 (예) | 설명 |
| --- | --- |
| `SPRING_MONGODB_URI` / `SPRING_MONGODB_DATABASE` | Mongo (characters) |
| `SERVICE_CONTENT_FETCHER_BASE_URL` | content-fetcher |
| `SERVICE_BUBBLE_PAL_ENGINE_BASE_URL` | engine |
| `SERVICE_BOARD_BASE_URL` | board internal 게시 |
| `BUBBLE_DEFAULT_CHARACTER_ID` / `BUBBLE_DEFAULT_BRIEF` | 기본 캐릭터·brief |
| `BUBBLE_PUBLISH_*` | Cron·internal publish (boardId, authorUserId 등) |

전체 목록·값: **`infra/k3s/values/bubble-pal-api/values.yaml`**

## HTTP API

베이스 URL·ingress 경로는 이 저장소에서 고정하지 않는다. JSON **camelCase**.

| 메서드 | 경로 | 비고 |
| --- | --- | --- |
| GET | `/health` | Mongo ping 포함 |
| GET | `/characters`, `/characters/{id}`, `/characters/{id}/engine-payload` | 클러스터 내부 전용 |
| POST | `/bubble-pal/generations` | AI 글 생성 MVP — 클러스터 내부 전용 |
| POST | `/internal/cron/daily-post` | 일 1회 Cron |
| POST | `/internal/cron/daily-post/force` | 테스트 (characterId, boardId, authorUserId) |
| POST | `/internal/post-from-link` | `sourceUrl` + 선택 publish |

**Ingress 비노출** — Cron·board 연동은 `http://bubble-pal-api-svc:8080` (ClusterIP). engine 과 동일하게 외부 API 게이트웨이에 올리지 않는다.

### POST `/bubble-pal/generations`

| 모드 | body (요지) |
| --- | --- |
| 수동 | `brief`, 선택 `context` → engine `notes` |
| 링크 | `sourceUrl` |
| 핫뉴스 | `pickHotNews: true` |

`sourceUrl`과 `pickHotNews` 동시 불가. 응답: `content` → `draft` → `final` → `pipeline`.

Internal publish 결과: `publish.status` — `published` \| `skipped` \| `failed`.
