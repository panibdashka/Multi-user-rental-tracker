# Rental Tracker

**[English](#english) · [Українська](#українська)**

---

## English

A shared Java command-line rental tracker for a group that uses one machine: a tool library, a maker space, an office supply room. Everyone registers, lists what they lend and rents what other people listed. Data is stored in SQLite and persists between runs; every action is written to a structured log.

kood/Ukraine team project (3 developers). Project 2 takes the single-user tracker multi-user.

[Sample database](data/sample.db) · [Demo](docs/DEMO_GUIDE.md) · [ER diagram](docs/ER_DIAGRAM.md) · [Coverage](docs/coverage/README.md)

### Run with Docker

Only Docker is needed.

```bash
docker build -t rental-tracker .
docker run -it -v rental-data:/data rental-tracker
```

The database (`/data/rental-tracker.db`) and the log (`/data/app.log`) live on the `rental-data` volume, not inside the container, so stopping, rebuilding or upgrading the container keeps them. On the first start with an empty volume the app copies in the seeded demo database. To read the log: `docker run --rm -v rental-data:/data busybox cat /data/app.log`.

### Run with Java

Java 17+ and Maven 3.9+. SQLite needs no install; Maven pulls the JDBC driver.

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

Each test uses its own SQLite file, sets up a known state, runs one operation and checks the database directly. CLI tests drive the real app with scripted input and read the log file it writes. The saved report is in [docs/coverage](docs/coverage/README.md).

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

### Запуск через Docker

Потрібен лише Docker.

```bash
docker build -t rental-tracker .
docker run -it -v rental-data:/data rental-tracker
```

База (`/data/rental-tracker.db`) і лог (`/data/app.log`) лежать на томі `rental-data`, а не всередині контейнера, тож зупинка, перезбирання чи оновлення контейнера їх не стирає. Під час першого запуску з порожнім томом застосунок копіює демонстраційну базу. Прочитати лог: `docker run --rm -v rental-data:/data busybox cat /data/app.log`.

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

Кожен тест працює з власним файлом SQLite, створює відомий стан, виконує одну операцію і перевіряє базу напряму. Збережений звіт — у [docs/coverage](docs/coverage/README.md).

### Команда

| Роль | Зона |
|---|---|
| Developer 1 | База і Repository: схема, ERD, підключення SQLite, репозиторії, тестові дані |
| Developer 2 | CLI / Transport: екран входу, меню, пагінація, екрани, показ помилок, тести CLI, README |
| Developer 3 | Service і Domain: акаунти, перевірка власника, валідація, state machine |
