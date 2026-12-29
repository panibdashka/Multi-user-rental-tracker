# Rental Tracker

**[English](#english) · [Українська](#українська)**

---

## English

A shared Java command-line rental tracker for a group that uses one machine: a tool library, a maker space, an office supply room. Everyone registers, lists what they lend and rents what other people listed. Data is stored in SQLite and persists between runs; every action is written to a structured log.

kood/Ukraine team project (3 developers). Project 2 takes the single-user tracker multi-user.

[Sample database](data/sample.db) · [Demo](docs/DEMO_GUIDE.md) · [ER diagram](docs/ER_DIAGRAM.md) · [Coverage](docs/coverage/README.md)

### Run with Docker Compose

Only Docker is needed. From a fresh clone:

```bash
docker compose run --rm app
```

The first run builds the image from the `Dockerfile`; later runs reuse it. After changing the code, rebuild with `docker compose run --rm --build app`. Use `run`, not `up`: the app is an interactive CLI and `run` attaches your terminal.

`compose.yaml` declares everything the command line used to carry:

| Named volume | Mounted at | Holds |
|---|---|---|
| `db` | `/data/db` | the SQLite file, `rental-tracker.db` |
| `logs` | `/data/logs` | the structured log, `app.log` |

| Environment variable | Value in Compose | Without it |
|---|---|---|
| `RENTAL_DB_PATH` | `/data/db/rental-tracker.db` | `data/rental-tracker.db` |
| `RENTAL_LOG_PATH` | `/data/logs/app.log` | `app.log` next to the database |

The volumes outlive the container: `docker compose down` and an image rebuild keep the data. Only `docker compose down -v` deletes it. On the first start with an empty `db` volume the app copies in the seeded demo database.

Read the log: `docker compose run --rm -T app cat /data/logs/app.log`.

### Run with Java

Java 17+ and Maven 3.9+. SQLite needs no install; Maven pulls the JDBC driver. The same environment variables work here.

```bash
mvn -q compile exec:java                                # data/rental-tracker.db, log in data/app.log
mvn -q compile exec:java -Dexec.args=data/other.db      # another database file
```

### Demo accounts

`data/sample.db` holds three users and seven listed items. To try it without changing the tracked file, copy it first: `cp data/sample.db data/demo.db` and run with `-Dexec.args=data/demo.db`.

| Username | Password | Lists |
|---|---|---|
| meelis | meelis123 | Pressure washer, Circular saw, Kayak |
| liisa | liisa123 | Tent (4-person), Ladder |
| siim | siim123 | Drill, Projector |

These passwords exist only for the demo; the database stores bcrypt hashes.

### Using the app

```
=== Rental tracker ===
Do you have an account?
1) Log in
2) Register
```

**Register** asks for a username and a password. A taken username is refused with a readable message. **Log in** refuses a wrong username or password with one message, so it does not reveal which accounts exist. After login the app knows who you are: you never type names again.

```
=== Rental tracker ===
1) List an item
2) View my inventory
3) Browse listings
4) Confirm a return
5) Exit
```

- **List an item**: name, description, cost per day. The item is yours and starts `available`.
- **View my inventory**: your items with status. Open one to Delist or Relist it, or `h` for its rental history.
- **Browse listings**: every available item that is not yours, with price and owner. Open one, choose Rent and enter the days. You become the renter and the item becomes `rented`.
- **Confirm a return**: active rentals of your items, sorted by due date.
- **Exit**: logs you out and closes the app. The next launch starts at the login prompt.

Lists show 5 entries per page with `n` (next) and `p` (previous) when there are more, and `b` to go back. Prices are whole units per day. Times are UTC.

### Rules

| Action | Who | From | To |
|---|---|---|---|
| List an item | anyone logged in | — | `available` |
| Rent | anyone except the owner | `available` | `rented` |
| Confirm return | owner | `rented` | `available` (stays `unlisted` if delisted during the rental) |
| Delist | owner | `available` or `rented` | `unlisted` |
| Relist | owner | `unlisted` | `available`, only after the item is returned |

**Ownership** is checked in the service layer (`InventoryService.owned`): it loads the item and compares its `owner_id` with the logged-in user before any delist, relist, return or history view, whatever the menu offered. Renting runs the opposite check in `RentalValidator`: the item must exist and must not be yours. The listings query also leaves your items out, but the service does not rely on that.

**Passwords** are hashed with bcrypt (Password4j, cost 12) before they are stored. The hash carries its own random salt and cost; login recomputes it from the typed password. Plaintext is never stored or logged.

### Validation and errors

Every field is checked by one validator per entity before it reaches the repository: `UserValidator`, `ItemValidator`, `RentalValidator`. Screens hand raw input to them and check nothing themselves. Rejected: blank or whitespace-only fields, a negative or zero cost, a duration under one day, renting a missing item or your own.

`UserFacingErrorPresenter` decides what the user sees and what goes to the log:

| Failure | User sees | Log |
|---|---|---|
| Invalid input | the validator's sentence, e.g. *Rental duration must be at least 1 day.* | `WARN validation.failed` entity, field, reason |
| Login refused / not your item | *Wrong username or password.* / *You can only change items you own.* | `WARN access.denied` reason, user and item IDs |
| Blocked status change | *Cannot relist an item that is still out on rental.* | `WARN rule.rejected` |
| Database error (constraint, missing or malformed row) | a short sentence, never SQL or a SQLite code | `ERROR db.query` op, error, code, detail, cause |
| Anything unexpected | *Something went wrong. Nothing was changed.* | `ERROR unexpected` exception class and message |

All of these are recoverable: the app returns to the menu. A database that cannot be opened at startup is not: it is logged as `ERROR db.open` and the app exits. The connection is closed on every exit path, including a failed startup.

### Log

`app.log` sits next to the database file. One entry per line:

```
2026-03-15T02:14:08Z | INFO  | rental.created    | rental_id=42 item_id=7 renter_id=3
2026-03-15T02:14:33Z | WARN  | validation.failed | op=item.list entity=Item field=cost reason=negative
2026-03-15T02:14:38Z | ERROR | db.query          | op=rental.return error=constraint_violation code=CHECK detail=...
```

Events: `db.opened`, `db.closed`, `user.registered`, `user.login`, `user.logout`, `item.listed`, `item.delisted`, `item.relisted`, `rental.created`, `return.confirmed`, plus the failures above. Passwords and hashes are never logged. User-typed values have whitespace, `|` and `=` replaced, so one entry cannot pose as another.

### Architecture

```
transport ──> service ──> repository ──> infrastructure (SQLite / JDBC)
                 │             │
                 └── domain ───┘
logging: used by every layer       Dockerfile + /data volume: outside the app
```

| Layer | Package | Responsibility |
|---|---|---|
| Transport | `transport` | Login screen, menu, pagination, screens, error presentation |
| Service | `service` | Accounts, ownership checks, state changes, rentals, transactions, `PasswordHasher` interface |
| Repository | `repository` | Persistence interfaces and typed exceptions |
| Domain | `domain` | `User`, `Item`, `Rental`, status rules, validators |
| Infrastructure | `infrastructure` | SQLite connection, schema, SQL, `BcryptPasswordHasher` |
| Logging | `logging` | `StructuredLogger` |

Tables (full diagram in [ER_DIAGRAM.md](docs/ER_DIAGRAM.md)): `users` (username UNIQUE, password = bcrypt hash), `listed_items` (owner_id → users), `rentals` (item_id → listed_items, renter_id → users, at most one active rental per item). Rows are never deleted.

### Tests and coverage

```bash
mvn test            # run tests
mvn clean verify    # tests + JaCoCo report in target/site/jacoco/index.html
```

Without Java installed, run the suite in a container: `docker run --rm -v "$PWD":/src -w /src maven:3.9-eclipse-temurin-17 mvn -B verify`.

Each test uses its own SQLite file, sets up a known state, runs one operation and checks the database directly. CLI tests drive the real app with scripted input and read the log file it writes. The saved report is in [docs/coverage](docs/coverage/README.md).

### Continuous integration

`.github/workflows/ci.yml` runs on every push to every branch, from a clean checkout. Two jobs run in parallel:

1. **tests**: install JDK 17 (with a Maven cache) → `mvn compile` (build) → `mvn verify` (the full test suite, then the JaCoCo report). Any failing test fails the job. The coverage report is uploaded as the `jacoco-coverage-report` artifact on every run, and the raw test results as `surefire-test-results` when tests fail. Download them from the run's Summary page.
2. **docker-compose**: `docker compose build` → register a user in one container → `docker compose down` → log in as that user from a new container (data survived) → log in as a seeded demo user → check that the log volume holds entries and no password.

`main` is protected: no direct pushes, every change arrives as a pull request, and both jobs are required checks. The pull request shows each job as passed or failed, and the merge button stays disabled until both pass.

### Team

| Role | Area |
|---|---|
| Developer 1 | Database and Repository: schema, ERD, SQLite connection, repositories, seed data |
| Developer 2 | CLI / Transport: login screen, menu, pagination, screens, error presentation, CLI tests, README |
| Developer 3 | Service and Domain: accounts, ownership, validation, state machine |

---

## Українська

Спільний консольний (CLI) застосунок на Java для оренди речей у групі, яка користується одним комп'ютером: бібліотека інструментів, мейкерспейс, офісний склад. Кожен реєструється, виставляє свої речі й орендує те, що виставили інші. Дані зберігаються в SQLite і не зникають між запусками; кожна дія записується в структурований лог.

Командний проєкт kood/Ukraine (3 розробники). Проєкт 2 робить трекер багатокористувацьким.

[Демонстраційна база](data/sample.db) · [Демо](docs/DEMO_GUIDE.md) · [ER-діаграма](docs/ER_DIAGRAM.md) · [Покриття](docs/coverage/README.md)

### Запуск через Docker Compose

Потрібен лише Docker. Зі свіжого клону:

```bash
docker compose run --rm app
```

Перший запуск збирає образ із `Dockerfile`, наступні використовують готовий. Після змін у коді перезберіть: `docker compose run --rm --build app`. Використовуйте `run`, а не `up`: застосунок інтерактивний, і `run` під'єднує ваш термінал.

`compose.yaml` описує все, що раніше доводилося вводити вручну:

| Іменований том | Шлях у контейнері | Що зберігає |
|---|---|---|
| `db` | `/data/db` | файл SQLite `rental-tracker.db` |
| `logs` | `/data/logs` | структурований лог `app.log` |

Змінні середовища `RENTAL_DB_PATH` і `RENTAL_LOG_PATH` задають шлях до бази й до логу. Без них база — `data/rental-tracker.db`, а лог — `app.log` поруч із базою.

Томи живуть довше за контейнер: `docker compose down` і перезбирання образу дані не стирають. Видаляє їх лише `docker compose down -v`. Під час першого запуску з порожнім томом `db` застосунок копіює демонстраційну базу. Прочитати лог: `docker compose run --rm -T app cat /data/logs/app.log`.

### Запуск через Java

Java 17+ і Maven 3.9+. SQLite встановлювати не треба: драйвер підтягує Maven.

```bash
mvn -q compile exec:java                                # data/rental-tracker.db, лог у data/app.log
mvn -q compile exec:java -Dexec.args=data/other.db      # інший файл бази
```

### Демо-акаунти

У `data/sample.db` три користувачі й сім речей. Щоб не змінювати файл у репозиторії, спершу скопіюйте його: `cp data/sample.db data/demo.db` і запускайте з `-Dexec.args=data/demo.db`.

| Username | Пароль | Речі |
|---|---|---|
| meelis | meelis123 | Pressure washer, Circular saw, Kayak |
| liisa | liisa123 | Tent (4-person), Ladder |
| siim | siim123 | Drill, Projector |

Ці паролі лише для демо; у базі зберігаються bcrypt-хеші.

### Як користуватися

Після запуску застосунок питає, чи є акаунт: **1) Log in**, **2) Register**. Реєстрація просить username і пароль; зайняте ім'я відхиляється зрозумілим повідомленням. Вхід із неправильним іменем або паролем відхиляється одним і тим самим повідомленням, щоб не розкривати, які акаунти існують. Після входу застосунок знає, хто ви, і імена більше вводити не треба.

- **List an item** — назва, опис, ціна за день. Річ ваша, статус `available`.
- **View my inventory** — ваші речі зі статусом. Відкрийте річ, щоб зробити Delist чи Relist, або `h` для історії оренд.
- **Browse listings** — усі доступні речі інших користувачів із ціною та власником. Відкрийте річ, оберіть Rent і введіть кількість днів. Ви стаєте орендарем, річ — `rented`.
- **Confirm a return** — активні оренди ваших речей за датою повернення.
- **Exit** — вихід з акаунта і закриття застосунку. Наступний запуск знову починається з входу.

Списки показують 5 записів на сторінці; `n` і `p` — наступна й попередня сторінка, `b` — назад. Ціна — цілі одиниці за день. Час — UTC.

### Правила

| Дія | Хто | З | У |
|---|---|---|---|
| List an item | будь-хто після входу | — | `available` |
| Rent | будь-хто, крім власника | `available` | `rented` |
| Confirm return | власник | `rented` | `available` (лишається `unlisted`, якщо річ зняли під час оренди) |
| Delist | власник | `available` або `rented` | `unlisted` |
| Relist | власник | `unlisted` | `available`, лише після повернення |

**Власника** перевіряє шар Service (`InventoryService.owned`): він завантажує річ і порівнює її `owner_id` з користувачем, що увійшов, перед будь-яким delist, relist, поверненням чи переглядом історії, незалежно від того, що показало меню. Для оренди `RentalValidator` перевіряє протилежне: річ існує і не ваша.

**Паролі** перед збереженням хешуються bcrypt (Password4j, cost 12). Хеш містить власну випадкову сіль і cost; під час входу його обчислюють заново з введеного пароля. Пароль у відкритому вигляді не зберігається і не потрапляє в лог.

### Перевірка вводу і помилки

Кожне поле перевіряє один валідатор на сутність ще до репозиторію: `UserValidator`, `ItemValidator`, `RentalValidator`. Екрани передають їм сирий ввід і самі нічого не перевіряють. Відхиляються: порожні поля чи поля з самих пробілів, від'ємна чи нульова ціна, оренда менше ніж на 1 день, оренда неіснуючої або власної речі.

`UserFacingErrorPresenter` вирішує, що бачить користувач, а що йде в лог. Користувач отримує коротке речення (наприклад, *Rental duration must be at least 1 day.*), лог — операцію, причину і технічні деталі. SQL і коди помилок SQLite користувач не бачить ніколи. Неправильний ввід, чужа річ, заблокована зміна статусу чи помилка бази — це відновні помилки: застосунок повертається в меню. Якщо база не відкривається під час запуску, це записується як `ERROR db.open`, і застосунок завершується. З'єднання закривається на кожному шляху виходу.

### Лог

`app.log` лежить поруч із файлом бази, один запис на рядок: час, рівень, подія, поля `ключ=значення` (приклади в англійській частині). Паролі й хеші не логуються ніколи.

### Тести і покриття

```bash
mvn test            # тести
mvn clean verify    # тести + звіт JaCoCo у target/site/jacoco/index.html
```

Без Java тести можна запустити в контейнері: `docker run --rm -v "$PWD":/src -w /src maven:3.9-eclipse-temurin-17 mvn -B verify`.

Кожен тест працює з власним файлом SQLite, створює відомий стан, виконує одну операцію і перевіряє базу напряму. Збережений звіт — у [docs/coverage](docs/coverage/README.md).

### Безперервна інтеграція (CI)

`.github/workflows/ci.yml` запускається на кожен push у будь-яку гілку, з чистого checkout. Паралельно працюють два jobs:

1. **tests**: встановити JDK 17 (з кешем Maven) → `mvn compile` (збирання) → `mvn verify` (усі тести, потім звіт JaCoCo). Будь-який тест, що впав, валить job. Звіт про покриття завантажується як артефакт `jacoco-coverage-report` після кожного запуску, а результати тестів — як `surefire-test-results`, якщо тести впали.
2. **docker-compose**: `docker compose build` → зареєструвати користувача в одному контейнері → `docker compose down` → увійти цим користувачем із нового контейнера (дані збереглися) → увійти демо-користувачем → перевірити, що лог є на своєму томі і в ньому немає пароля.

Гілка `main` захищена: прямі push заборонені, кожна зміна йде через pull request, обидва jobs — обов'язкові перевірки. PR показує, пройшов чи впав кожен job, а кнопка злиття недоступна, доки обидва не пройдуть.

### Команда

| Роль | Зона |
|---|---|
| Developer 1 | База і Repository: схема, ERD, підключення SQLite, репозиторії, тестові дані |
| Developer 2 | CLI / Transport: екран входу, меню, пагінація, екрани, показ помилок, тести CLI, README |
| Developer 3 | Service і Domain: акаунти, перевірка власника, валідація, state machine |
