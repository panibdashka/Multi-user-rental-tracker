# Rental Tracker

**[English](#english) · [Українська](#українська)**

---

## English

Run `mvn -q compile exec:java` from the project root. To select a different database add `-Dexec.args=data/other.db`. The owner is user 1. Enter positive whole units for the daily price. Times are UTC. In item details use `h` for rental history. [Sample database](data/sample.db) · [Demo](docs/DEMO_GUIDE.md) · [Verified coverage](docs/coverage/README.md).

A Java command-line application for renting out your own items. It tracks what you rent out, to whom and until when. Data is stored in SQLite and persists between runs.

kood/Ukraine team project (3 developers). Project 1 is a personal tracker.


### Requirements

- Java 17+ (JDK)
- Maven 3.9+

No separate SQLite install is needed. The JDBC driver (`org.xerial:sqlite-jdbc`) is pulled in by Maven.

### Build and run

```bash
mvn clean compile                                                  # build
mvn -q exec:java -Dexec.mainClass=dev.rentaltracker.RentalTrackerApplication   # run
```

### Database and sample data

| What | Where |
|---|---|
| Schema | `src/main/resources/schema.sql` (applied on every start, safe to re-run) |
| Seed data | `data/sample-data.sql` (an owner and at least 6 items) |
| Database file | `data/rental-tracker.db` |

Foreign keys are enforced on every connection (`PRAGMA foreign_keys = ON`).

**Tables**

| Table | Fields | Notes |
|---|---|---|
| `users` | id, username, password, created_at | `username` is UNIQUE; `password` is NULL in project 1; holds both the owner and the renters |
| `listed_items` | item_id, owner_id, item_name, description, cost_per_day, status, created_at | `status` ∈ `available`, `rented`, `unlisted` |
| `rentals` | rental_id, item_id, renter_id, start_time, end_time, returned_at, status | `status` ∈ `active`, `closed`; `end_time = start_time + days`; `returned_at` is NULL until returned |

Rows are never deleted. Items are removed by changing their status, and rentals stay in the history.

### Tests and coverage

```bash
mvn test            # run tests
mvn clean verify    # run tests and build the JaCoCo report
```

The coverage report is written to `target/site/jacoco/index.html`. The target is 100% coverage for all code, including the CLI. CLI tests feed scripted input and capture console output instead of using a real keyboard.

### Using the app

On first launch the app asks for your username and saves the account. On later launches it loads the account and doesn't ask again.

```
=== Rental tracker ===
1) List an item
2) View my inventory
3) Record a rental
4) Confirm a return
5) Exit
```

- **List an item**: enter name, description and cost per day. The item becomes `available`.
- **View my inventory**: all your items with their status, including `unlisted` ones. Open an item to see its description, cost, status, owner and listed date, and to **Delist** or **Relist** it.
- **Record a rental**: lists available items with their price per day. Pick one, then enter the renter's name and the number of days. A new renter is created automatically.
- **Confirm a return**: lists active rentals sorted by return date. Open one to see the item, renter, start, end and status, then confirm the return.
- **Exit**: closes the database connection and ends the process.

Every action returns to the main menu. Invalid input shows a message and asks again instead of crashing.

**Lists** show at most 5 entries per page. *Next* and *Previous* appear only when there is such a page. Type a number to open the detail view. *Back to list* returns to the same page, and *Back* returns to the main menu.

### Item status rules

| Action | From | To |
|---|---|---|
| List an item | — | `available` |
| Record a rental | `available` | `rented` |
| Confirm return | `rented` | `available` (stays `unlisted` if it was delisted during the rental) |
| Delist | `available` or `rented` | `unlisted` |
| Relist | `unlisted` | `available`, only if there is no active rental |

These rules are checked in the Service layer, not only by database constraints. If Relist is blocked, the CLI shows the reason.

### Architecture

```
transport ──> service ──> repository ──> infrastructure (SQLite / JDBC)
                 │             │
                 └── domain ───┘
```

| Layer | Package | Responsibility |
|---|---|---|
| Transport | `transport` | Menu, prompts, pagination, screens. Uses Service only through interfaces. No SQL and no business decisions. |
| Service | `service` | Account setup, item state machine, rental rules, transactions |
| Repository | `repository` | CRUD and filtered reads. All SQL lives here. Turns database errors into typed exceptions. |
| Domain | `domain` | `User`, `Item`, `Rental` and their status enums |
| Infrastructure | `infrastructure` | Connection to the SQLite file, schema initialisation |

### Error handling

The Repository catches every database error and rethrows it as a typed exception (`repository.exception`):

| Exception | When |
|---|---|
| `DatabaseOpenException` | The database file can't be opened (missing file, wrong path, no permission) |
| `ConstraintViolationException` | A NOT NULL, UNIQUE, CHECK or foreign key rule is broken |
| `RecordNotFoundException` | A query expected a row and got none |
| `MappingException` | A row can't be turned into an object (wrong type or unexpected NULL) |

The CLI (`UserFacingErrorPresenter`) turns these into plain messages and returns to the menu. If the database can't be opened at startup, the user sees a clear message instead of a stack trace.

### Demo script

1. Start with a new database path as shown in [Demo guide](docs/DEMO_GUIDE.md). Enter a username.
2. **List an item.**
3. **View my inventory**: open the item, Delist it, then Relist it.
4. **Record a rental** to a new renter. The item disappears from the available list.
5. Try to Relist a delisted item that is still rented. The reason is shown.
6. **Confirm a return.**
7. **Exit** and start again. The username isn't asked again and the data is still there.
8. Run `mvn clean verify` and open the JaCoCo report.

More detail: [`docs/DEMO_GUIDE.md`](docs/DEMO_GUIDE.md), [`docs/architecture.md`](docs/architecture.md), [`docs/ER_DIAGRAM.md`](docs/ER_DIAGRAM.md).

### Team

| Role | Area |
|---|---|
| Developer 1 | Database and Repository: schema, ERD, SQLite connection, repositories, seed data |
| Developer 2 | CLI / Transport: menu, pagination, screens, input validation, CLI tests, README |
| Developer 3 | Service and Domain: business logic, state machine |

---

## Українська

З кореня проєкту виконайте `mvn -q compile exec:java`. Для іншої бази додайте `-Dexec.args=data/other.db`. Власник має ID 1. Ціну за добу вводьте цілим додатним числом. Час указано за UTC. Для перегляду історії оренди відкрийте картку речі та введіть `h`. [Демонстраційна база](data/sample.db) · [Звіт про покриття](docs/coverage/README.md).

Консольний (CLI) застосунок на Java для здавання власних речей в оренду. Він відстежує, що, кому і до якого числа здано. Дані зберігаються в SQLite і не зникають між запусками.

Командний проєкт kood/Ukraine (3 розробники). Проєкт 1 — особистий трекер. 


### Вимоги

- Java 17+ (JDK)
- Maven 3.9+

Окремо встановлювати SQLite не потрібно: JDBC-драйвер (`org.xerial:sqlite-jdbc`) підтягує Maven.

### Збирання і запуск

```bash
mvn clean compile                                                  # збирання
mvn -q exec:java -Dexec.mainClass=dev.rentaltracker.RentalTrackerApplication   # запуск
```

### База даних і тестові дані

| Що | Де |
|---|---|
| Схема | `src/main/resources/schema.sql` (застосовується при кожному запуску, повторний запуск безпечний) |
| Тестові дані | `data/sample-data.sql` (власник і щонайменше 6 речей) |
| Файл бази | `data/rental-tracker.db` |

Зовнішні ключі ввімкнені на кожному з'єднанні (`PRAGMA foreign_keys = ON`).

**Таблиці**

| Таблиця | Поля | Примітки |
|---|---|---|
| `users` | id, username, password, created_at | `username` UNIQUE; `password` = NULL у проєкті 1; тут і власник, і орендарі |
| `listed_items` | item_id, owner_id, item_name, description, cost_per_day, status, created_at | `status` ∈ `available`, `rented`, `unlisted` |
| `rentals` | rental_id, item_id, renter_id, start_time, end_time, returned_at, status | `status` ∈ `active`, `closed`; `end_time = start_time + дні`; `returned_at` = NULL до повернення |

Записи ніколи не видаляються. Річ «прибирають» зміною статусу, а оренди назавжди лишаються в історії.

### Тести і покриття

```bash
mvn test            # запустити тести
mvn clean verify    # тести + звіт JaCoCo
```

Звіт про покриття: `target/site/jacoco/index.html`. Мета — 100% покриття всього коду, включно з CLI. Тести CLI подають заздалегідь заданий ввід і перехоплюють вивід у консоль замість справжньої клавіатури.

### Як користуватися

Під час першого запуску застосунок питає username і зберігає акаунт. Під час наступних запусків він завантажує акаунт і більше не питає.

```
=== Rental tracker ===
1) List an item
2) View my inventory
3) Record a rental
4) Confirm a return
5) Exit
```

- **List an item** — ввести назву, опис і ціну за день. Річ отримує статус `available`.
- **View my inventory** — усі ваші речі зі статусом, включно з `unlisted`. Відкрийте річ, щоб побачити опис, ціну, статус, власника і дату виставлення, а також зробити **Delist** або **Relist**.
- **Record a rental** — список доступних речей з ціною за день. Оберіть річ і введіть ім'я орендаря та кількість днів. Новий орендар створюється автоматично.
- **Confirm a return** — активні оренди, відсортовані за датою повернення. Відкрийте оренду, щоб побачити річ, орендаря, початок, кінець і статус, і підтвердьте повернення.
- **Exit** — закриває з'єднання з базою і завершує процес.

Після кожної дії застосунок повертається в головне меню. На неправильний ввід він показує повідомлення і питає знову, а не падає.

**Списки** показують не більше 5 записів на сторінці. *Next* і *Previous* з'являються лише тоді, коли така сторінка існує. Номер запису відкриває детальний перегляд. *Back to list* повертає на ту саму сторінку, *Back* — у головне меню.

### Правила статусів речі

| Дія | З | У |
|---|---|---|
| List an item | — | `available` |
| Record a rental | `available` | `rented` |
| Confirm return | `rented` | `available` (лишається `unlisted`, якщо її зняли під час оренди) |
| Delist | `available` або `rented` | `unlisted` |
| Relist | `unlisted` | `available`, лише якщо немає активної оренди |

Ці правила перевіряє шар Service, а не лише обмеження бази. Якщо Relist заблоковано, CLI показує причину.

### Архітектура

```
transport ──> service ──> repository ──> infrastructure (SQLite / JDBC)
                 │             │
                 └── domain ───┘
```

| Шар | Пакет | Відповідальність |
|---|---|---|
| Transport | `transport` | Меню, запити вводу, пагінація, екрани. Звертається до Service лише через інтерфейси. Без SQL і без бізнес-рішень. |
| Service | `service` | Створення акаунта, state machine речі, правила оренди, транзакції |
| Repository | `repository` | CRUD і вибірки з фільтрами. Увесь SQL тут. Перетворює помилки бази на типізовані винятки. |
| Domain | `domain` | `User`, `Item`, `Rental` і їхні enum-статуси |
| Infrastructure | `infrastructure` | З'єднання з файлом SQLite, ініціалізація схеми |

### Обробка помилок

Repository перехоплює кожну помилку бази і кидає типізований виняток (`repository.exception`):

| Виняток | Коли |
|---|---|
| `DatabaseOpenException` | Файл бази не відкривається (немає файлу, неправильний шлях, немає прав) |
| `ConstraintViolationException` | Порушено NOT NULL, UNIQUE, CHECK або зовнішній ключ |
| `RecordNotFoundException` | Запит очікував рядок, а його немає |
| `MappingException` | Рядок не перетворюється на об'єкт (неправильний тип або несподіваний NULL) |

CLI (`UserFacingErrorPresenter`) показує зрозуміле повідомлення і повертає в меню. Якщо база не відкривається під час запуску, користувач бачить зрозуміле повідомлення, а не stack trace.

### Сценарій демонстрації

1. Запустіть застосунок із новим файлом бази за [інструкцією](docs/DEMO_GUIDE.md). Введіть ім’я.
2. **List an item.**
3. **View my inventory**: відкрийте річ, зробіть Delist, потім Relist.
4. **Record a rental** новому орендарю. Річ зникає зі списку доступних.
5. Спробуйте зробити Relist знятої речі, яка ще в оренді. Застосунок покаже причину.
6. **Confirm a return.**
7. **Exit** і запустіть знову. Username більше не питають, дані на місці.
8. Запустіть `mvn clean verify` і відкрийте звіт JaCoCo.

Детальніше: [`docs/DEMO_GUIDE.md`](docs/DEMO_GUIDE.md), [`docs/architecture.md`](docs/architecture.md), [`docs/ER_DIAGRAM.md`](docs/ER_DIAGRAM.md).

### Команда

| Роль | Зона |
|---|---|
| Developer 1 | База і Repository: схема, ERD, підключення SQLite, репозиторії, тестові дані |
| Developer 2 | CLI / Transport: меню, пагінація, екрани, валідація вводу, тести CLI, README |
| Developer 3 | Service і Domain: бізнес-логіка, state machine |