# Аудит ручного soft delete

## Этап 1. Аудит до реализации

Проверено текущее содержимое `src/main/java` и миграций `src/main/resources/db/changelogs`.

### 1.1. `@SoftDelete`

Аннотация обнаружена ровно в двух сущностях: `entity/User.java` и `entity/Listing.java`; обе используют timestamp-стратегию и колонку `deleted_at`.

### 1.2. To-one связи с `User` или `Listing`

| Сущность | Поле | Тип | Fetch |
|---|---|---|---|
| BlockedUser | blockedBy | User | LAZY |
| BlockedUser | blocked | User | LAZY |
| BusinessProfile | user | User | LAZY |
| BusinessProfile | verifiedBy | User | LAZY |
| Dialog | buyer | User | LAZY |
| Dialog | assignedAdmin | User | LAZY |
| Dialog | listing | Listing | LAZY |
| Favorite | user | User | LAZY |
| Favorite | listing | Listing | LAZY |
| Listing | seller | User | LAZY |
| Listing | deletedBy | User | LAZY |
| ListingImage | listing | Listing | LAZY |
| ListingStats | listing | Listing | LAZY |
| ListingStatusHistory | updatedBy | User | LAZY |
| ListingStatusHistory | listing | Listing | LAZY |
| Message | sender | User | LAZY |
| UserModerationLog | targetUser | User | LAZY |
| UserModerationLog | performedBy | User | LAZY |

Все перечисленные связи уже `LAZY`; менять fetch-настройки не требуется.

### 1.3. Запросы, затрагивающие User или Listing

| DAO / метод | Назначение | Фильтр удаления нужен? | Текущее состояние / причина |
|---|---|---|---|
| UserRepositoryJpaImpl.findByEmail | вход и поиск пользователя | Да | Фильтра нет; удалённые не должны находиться, в том числе при входе |
| UserRepositoryJpaImpl.existsByLogin | проверка логина | Да | Фильтра нет; удалённый пользователь должен оставлять login занятым |
| UserRepositoryJpaImpl.findAll(offset,size), countAll | админская страничная выдача | Да | Фильтра нет; удалённые записи не включаются в обычный список |
| ListingRepositoryJpaImpl.search, countSearch / buildPredicates | поиск объявлений | Только `onlyPublic=true` | Уже исключаются удалённые объявления и объявления удалённых продавцов; staff-выдача сохраняет удалённые записи |
| ListingRepositoryJpaImpl.findBySellerId, countBySellerId | список объявлений владельца | Да | Фильтра нет; выдача владельца не должна показывать удалённые объявления |
| ListingRepositoryJpaImpl.findByIdWithBuilding | просмотр объявления с домом | Да | Фильтра нет; удалённое объявление не должно возвращаться этим запросом |
| ListingRepositoryJpaImpl.hideActiveBySeller | скрытие активных объявлений заблокированного продавца | Нет | UPDATE статуса; не меняет soft-delete метку, удалённое объявление уже должно иметь статус HIDDEN |
| DialogRepositoryJpaImpl.findAccessibleByUserId, countAccessibleByUserId | доступные диалоги | Да для `d.listing` | Не фильтруются удалённые объявления; группировка условий OR должна сохранять диалог без объявления |
| DialogRepositoryJpaImpl.findByListingIdAndBuyerId | повторный поиск диалога объявления | Да для `d.listing` | Не фильтруется удалённое объявление |
| DialogRepositoryJpaImpl.findAllSupportDialogs, countAllSupportDialogs, findSupportDialogByBuyerId | очередь и поиск support-диалогов | Нет | Support-диалоги имеют `listing IS NULL` |
| DialogRepositoryJpaImpl.countByListingId | счётчик диалогов объявления | Нет | Статистика, не публичная выборка |
| FavoriteRepositoryJpaImpl.existsById | флаг избранного | Да для `f.listing` | Не фильтруется; удалённое объявление не должно считаться избранным |
| FavoriteRepositoryJpaImpl.findByListingIdAndUserId, findByUserId | чтение избранного | Да для `f.listing` | Не фильтруется; не показывать удалённые объявления в избранном |
| FavoriteRepositoryJpaImpl.countByListingId | статистика избранного | Нет | Исторический счётчик |
| FavoriteRepositoryJpaImpl.deleteByListingIdAndUserId | удаление избранного | Нет | Удаление по составному ключу |
| ListingImageRepositoryJpaImpl.findByListingId | изображения объявления | Да для `l.listing` | Не фильтруется; не возвращать изображения удалённого объявления |
| ListingStatusHistoryRepositoryJpaImpl.findByListingId | история статусов | Нет | Исторические сведения нужны staff и владельцу при проверке доступа |
| ListingStatsRepositoryJpaImpl.incrementViews/incrementImpressions | обновление статистики | Нет | UPDATE, не выборка |
| MessageRepositoryJpaImpl.findByDialogId/countByDialogId | сообщения диалога | Нет | Доступ и фильтрация удалённого объявления происходят через проверку диалога |
| AbstractDao.find/findAll | общие CRUD-запросы | Не добавляется глобальный фильтр | Эти методы используются для проверки soft-delete состояния и staff-доступа; пользовательские списки выше используют специфичные методы |

Также `BlockedUserRepositoryJpaImpl` выбирает и удаляет блокировки по идентификаторам из составного ключа и не читает User/Listing через JPQL-переходы.

### 1.4. Физические удаления User и Listing

Найдено по одному вызову: `UserServiceImpl.deleteUser` вызывает `userDao.delete(id)`, `ListingServiceImpl.deleteListing` вызывает `listingDao.delete(id)`. Других физических удалений User/Listing в сервисах и DAO не обнаружено. Удаления изображений, избранного, блокировок, сообщений, диалогов и зданий относятся к другим сущностям и не меняются.

### 1.5. Чтение `deletedAt`

Текущие проверки находятся в `AuthorizationService` (аккаунт, staff, публичное объявление, создание диалога, сообщения), `ListingServiceImpl.changeStatus`, `DialogServiceImpl.create` и `MyUserDetailsService.loadUserByUsername`. Также поле присутствует в DTO объявления и пользователя. В `User` и `Listing` текущие колонки объявлены с `insertable=false, updatable=false`, поэтому ручная запись через сервисы невозможна до снятия этих флагов.

### 1.6. Миграции

В `001-init.sql` у `users.login` и `users.email` есть `NOT NULL UNIQUE`; повторная регистрация с данными удалённого пользователя остаётся невозможной на уровне БД. `003-soft-delete-indexes.sql` создаёт `idx_users_deleted_at` и `idx_listings_deleted_at`. Схема и миграции не требуют изменений.

### 1.7. Исходный запуск тестов

`mvn test -q` остановился до компиляции и запуска тестов: `Could not create local repository at C:\.m2\repository`. Поэтому исходные значения `Tests run`, `Failures`, `Errors` и исключения Hibernate получить не удалось. Maven-конфигурация и локальный repository не менялись.

### Вывод аудита

Перед реализацией обнаружено: нужно удалить обе Hibernate-аннотации, сделать `deletedAt` обычным записываемым полем, заменить физическое удаление User/Listing на `deletedAt = now()` и `update`, добавить явные фильтры в перечисленные пользовательские запросы, исключать удалённых пользователей из поиска по email и оставить все текущие to-one связи `LAZY`. Миграции менять не нужно.

## Этап 2. Реализация

| Область | Изменение |
|---|---|
| `User`, `Listing` | Убраны `@SoftDelete` и импорты; `deletedAt` остаётся отображённым на `deleted_at`, теперь поле записываемое. |
| UserRepositoryJpaImpl | `findByEmail`, `existsByLogin`, `findAll` и `countAll` фильтруют `deletedAt IS NULL`. Добавлен отдельный `findByEmailIncludingDeleted` только для распознавания уже удалённого пользователя при создании диалога. |
| ListingRepositoryJpaImpl | `findBySellerId`, `countBySellerId`, `findByIdWithBuilding` исключают удалённые объявления. Критерии поиска для публичной выдачи уже фильтровали удалённые объявления и продавцов; оставлены без изменений. |
| DialogRepositoryJpaImpl | Доступные диалоги и их count исключают диалоги с удалённым объявлением, сохраняя support-диалоги через `LEFT JOIN`; поиск существующего диалога также проверяет метку удаления объявления. |
| FavoriteRepositoryJpaImpl, ListingImageRepositoryJpaImpl | Чтение избранного, favorite-флаг и галерея исключают объявления с `deletedAt`. Счётчики, удаление избранного и прочие UPDATE/DELETE не менялись. |
| UserServiceImpl | `deleteUser` ставит `deletedAt` и вызывает `userDao.update`. Публичный профиль удалённого пользователя отвечает NOT_FOUND, так как общий `EntityManager.find` после снятия Hibernate-фильтра находит сохранённую строку. |
| ListingServiceImpl | `deleteListing` ставит статус HIDDEN, время удаления и `deletedBy`, затем сохраняет через `listingDao.update`. Для получения `deletedBy` внутренний метод сервиса и контроллер передают ID текущего аутентифицированного пользователя; URL и HTTP-контракт не менялись. Проверка `changeStatus` теперь видит soft-deleted строку и возвращает BAD_REQUEST. |
| MyUserDetailsService, DialogServiceImpl | Удалённый пользователь не находится обычным поиском email и не может войти. При создании диалога сервис отдельно распознаёт найденную soft-deleted запись и возвращает FORBIDDEN. |
| Миграции и fetch | Миграции не менялись; все связи из таблицы 1.2 уже LAZY и оставлены как есть. |

## Этап 3. Тесты

Обновлены unit-тесты удаления User/Listing, логики входа и создания диалогов. Добавлен `SoftDeleteBehaviorTest` на полном Spring-контексте и H2: проверяются timestamp и сохранение строки для User/Listing, фильтрация email и публичного поиска объявлений, запрет входа и создания диалога для удалённого пользователя, отказ менять статус удалённого объявления, конфликт повторной регистрации и отсутствие публичного профиля удалённого пользователя.

## Этап 4. Проверки после изменений

- Поиск `@SoftDelete` по `src/main/java` не находит совпадений.
- Поиск `userDao.delete` и `listingDao.delete` по production Java не находит совпадений. Общий `AbstractDao.delete` сохранён для сущностей без soft delete.
- Миграции не изменены.
- `mvn test -q` после изменений также не может стартовать: Maven не может создать `C:\.m2\repository`. Тесты не скомпилированы и не запущены; итоговые значения `Tests run`, `Failures`, `Errors` недоступны. EntityManagerFactory поэтому не удалось проверить запуском.

## Ограничения и решения

- Email и login удалённого пользователя остаются занятыми из-за уникальных ограничений БД. Обычные проверки их не возвращают, а повторная вставка должна завершаться конфликтом ограничения БД.
- Удаление User/Listing не удаляет каскадно связанные записи: soft delete выполняется только обновлением этих сущностей.
- Физическое удаление по сроку хранения, анонимизация авторов сообщений и отдельные административные выборки удалённых записей в этой задаче не реализовывались.
- Тестовый прогон заблокирован настройкой Maven локального репозитория вне проекта; она и `pom.xml` не менялись.

Captured Maven output is saved in `target/soft-delete-test-before.log` and `target/soft-delete-test-after.log`.

## Изменённые файлы

Production:

- `src/main/java/io/github/maxim/entity/User.java`
- `src/main/java/io/github/maxim/entity/Listing.java`
- `src/main/java/io/github/maxim/repository/UserRepository.java`
- `src/main/java/io/github/maxim/repository/dao/UserRepositoryJpaImpl.java`
- `src/main/java/io/github/maxim/repository/dao/ListingRepositoryJpaImpl.java`
- `src/main/java/io/github/maxim/repository/dao/DialogRepositoryJpaImpl.java`
- `src/main/java/io/github/maxim/repository/dao/FavoriteRepositoryJpaImpl.java`
- `src/main/java/io/github/maxim/repository/dao/ListingImageRepositoryJpaImpl.java`
- `src/main/java/io/github/maxim/service/ListingService.java`
- `src/main/java/io/github/maxim/service/serviceimpl/UserServiceImpl.java`
- `src/main/java/io/github/maxim/service/serviceimpl/ListingServiceImpl.java`
- `src/main/java/io/github/maxim/service/serviceimpl/DialogServiceImpl.java`
- `src/main/java/io/github/maxim/service/serviceimpl/MyUserDetailsService.java`
- `src/main/java/io/github/maxim/controller/ListingController.java`

Tests:

- `src/test/java/io/github/maxim/controller/SoftDeleteBehaviorTest.java` — 10 integration test methods.
- `src/test/java/io/github/maxim/service/serviceimpl/UserServiceImplTest.java`
- `src/test/java/io/github/maxim/service/serviceimpl/ListingServiceImplTest.java`
- `src/test/java/io/github/maxim/service/serviceimpl/DialogServiceImplTest.java`
- `src/test/java/io/github/maxim/service/serviceimpl/MyUserDetailsServiceTest.java`

Audit and logs:

- `SOFT_DELETE_AUDIT.md`
- `target/soft-delete-test-before.log`
- `target/soft-delete-test-after.log`
