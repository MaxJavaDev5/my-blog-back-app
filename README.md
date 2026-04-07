### Backend блога на Spring (без Spring Boot)

Этот репозиторий содержит backend‑часть блога на **Java 21** и **Spring Framework 6** без Spring Boot.  
Приложение собирается в **WAR** и разворачивается в стандартный сервлет‑контейнер (**Tomcat 10+**).  

### Как собрать backend (WAR)

**Требования:**

- установлен **JDK 21**;
- установлен **Maven 3.8+**.

В корне проекта `blog-backend`:

```bash
mvn clean package
```

После успешной сборки в каталоге `target` появится файл:

```text
target/ROOT.war
```

WAR уже настроен как **ROOT‑приложение**, чтобы backend был доступен по адресу  
`http://localhost:8080/api/...` без дополнительного префикса.

### Как запустить тесты

Тесты запускаются так:

```bash
mvn test
```

Тесты используют **in‑memory H2** и не требуют отдельной установки СУБД.  
Spring Test и JUnit 5 поднимают минимальный контекст для сервисов и контроллера.

### Как задеплоить в Tomcat

#### Вариант 1: Tomcat 10+ (рекомендуемый)

1. Установить Tomcat 10+ .
2. Собрать WAR:
   ```bash
   mvn clean package
   ```
3. Скопировать `target/ROOT.war` в папку `webapps` Tomcat (предварительно удалить старый `ROOT`)
4. Запустить Tomcat
5. Проверить, что приложение поднялось:
   - открыть в браузере:  
     `http://localhost:8080/api/posts?search=&pageNumber=1&pageSize=5`

#### Вариант 2: IntelliJ IDEA + встроенный Tomcat

1. Открыть проект (`blog-backend/pom.xml`) в IDEA.
2. Собрать артефакт: `mvn clean package` или через Maven‑панель.
3. В **Run → Edit Configurations…** создать конфигурацию **Tomcat Local**:
   - на вкладке **Deployment** добавить артефакт `ROOT:war exploded` или `ROOT:war`;
   - указать **Application context** как `/`.
4. Запустить конфигурацию **Run**/**Debug**.
5. Проверить: `http://localhost:8080/api/posts?...`.

### Как запустить и использовать локально

#### База данных

В боевом режиме используется **H2 in‑memory** — всё конфигурируется автоматически.

`src/main/resources/application.properties`:

```properties
spring.datasource.url=jdbc:h2:mem:blogdb;DB_CLOSE_DELAY=-1;MODE=PostgreSQL
spring.datasource.username=sa
spring.datasource.password=
```

Схема БД создаётся при старте из `src/main/resources/schema.sql`.  
Там описаны таблицы:

- `posts` — посты, лайки, счётчик комментариев, картинка;
- `comments` — комментарии с внешним ключом на пост;
- `post_tags` — теги для фильтрации постов.

#### Основные REST‑эндпоинты

Базовый URL: `http://localhost:8080`

- `GET  /api/posts?search=&pageNumber=1&pageSize=5` — список постов с пагинацией и фильтрацией:
  - `search`: строка, разбивается на слова;
  - `#tag` → фильтрация по тегам (по И);
  - остальные слова → подстрока в названии;
  - ответ: `posts`, `hasPrev`, `hasNext`, `lastPage`.
- `GET  /api/posts/{id}` — получить один пост (полный текст).
- `POST /api/posts` — создать пост.
- `PUT  /api/posts/{id}` — обновить пост.
- `DELETE /api/posts/{id}` — удалить пост и его комментарии.
- `POST /api/posts/{id}/likes` — увеличить количество лайков, вернуть новое значение.
- `PUT  /api/posts/{id}/image` — загрузить/обновить картинку (multipart/form-data, поле `image`).
- `GET  /api/posts/{id}/image` — получить картинку по id.
- `GET  /api/posts/{postId}/comments` — получить все комментарии поста.
- `GET  /api/posts/{postId}/comments/{commentId}` — получить один комментарий.
- `POST /api/posts/{postId}/comments` — создать комментарий.
- `PUT  /api/posts/{postId}/comments/{commentId}` — обновить комментарий.
- `DELETE /api/posts/{postId}/comments/{commentId}` — удалить комментарий.



