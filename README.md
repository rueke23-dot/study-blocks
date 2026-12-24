# StudyBlocks

Консольная утилита на Java 17: считает, сколько полных учебных блоков помещается
в доступное время, и сколько минут остаётся. Перерыв ставится только **между**
блоками, после последнего блока перерыва нет.

Пример:

```bash
$ java -jar target/study-blocks.jar 55 25 5
blocks=2 remaining=0
```

## Аргументы

| Аргумент | Смысл | Ограничения |
|---|---|---|
| `<доступно_мин>` | всего свободных минут | целое, ≥ 0 |
| `<блок_мин>` | длительность одного занятия | целое, ≥ 1 |
| `<перерыв_мин>` | перерыв между занятиями | целое, ≥ 0 |

Некорректный ввод: сообщение в stderr и код возврата 2.

## Формула

Максимальное n ≥ 0, при котором `n·duration + max(0, n−1)·pause ≤ available`.
Расчёт закрытой формой в long: `n = (available + pause) / (duration + pause)`,
арифметика не переполняется на границах int.

## Сборка и запуск

```bash
mvn -B -ntp clean verify            # компиляция, тесты, сборка JAR
java -jar target/study-blocks.jar 55 25 5
```

## Docker

Для локальной сборки нужен Docker с BuildKit. Устанавливать Maven и Java на хост не нужно.

```bash
docker build -t study-blocks:local .
docker run --rm study-blocks:local
# blocks=2 remaining=0
```

В [Dockerfile](Dockerfile) этап `build` запускает `mvn clean verify` на JDK 17.
Этап `runtime` получает только JAR и запускает его на JRE 17 от UID 10001.
Без аргументов используются значения `55 25 5`. Программа печатает результат и завершается.

### Скачать из GitHub Container Registry

После успешной публикации для текущего коммита `main` выполните в клоне проекта:

```bash
IMAGE="ghcr.io/rueke23-dot/study-blocks:sha-$(git rev-parse HEAD)"
docker pull "$IMAGE"
docker run --rm "$IMAGE" 54 25 5
# blocks=1 remaining=29
```

Без клона скопируйте полный тег `sha-…` из [списка версий GHCR](https://github.com/users/rueke23-dot/packages/container/study-blocks/versions)
вместо `sha-$(git rev-parse HEAD)`. Docker выбирает `linux/amd64` или `linux/arm64` автоматически.

## CI/CD (GitHub Actions)

Workflow: [`.github/workflows/ci-cd.yml`](.github/workflows/ci-cd.yml).

Триггеры: `push` (ветки и теги), `pull_request`, `workflow_dispatch` (ручной запуск).

**Job `build`** (ubuntu-latest):
1. `actions/checkout@v4` — клон репозитория;
2. `actions/setup-java@v4` — Temurin JDK 17 + **кэш Maven** (`cache: maven`,
   ключ — содержимое `pom.xml`): при повторных запусках зависимости не
   скачиваются заново;
3. `mvn -B -ntp clean verify` — сборка и прогон JUnit 5;
4. smoke-проверка: запуск собранного JAR с аргументами `55 25 5` и сверка вывода;
5. `actions/upload-artifact@v4` — **артефакт `study-blocks`** (`target/study-blocks.jar`,
   хранение 14 дней, сборка падает, если файла нет). Скачивается со страницы
   запуска Actions (раздел Artifacts).

**Job `docker`** — только после успешного `build` при push в `main`.
Buildx собирает обе платформы. `docker/login-action` входит в GHCR с временным
`GITHUB_TOKEN`; право `packages: write` есть только у этой джобы.
`docker/build-push-action` за один шаг присваивает тег `sha-<полный SHA коммита>`
и отправляет образ в GHCR. Далее runner скачивает образ и проверяет вывод CLI.

**Job `release`** — только при пуше тега `v*` (например `v1.0.0`):
`actions/download-artifact@v4` берёт JAR из job `build` (тот же бинарник, что и в
артефакте), затем `gh release create` публикует GitHub Release с приложенным JAR.
Обычные пуши и pull request'ы релиз не создают. Актуальный релиз:
[v1.0.0](https://github.com/rueke23-dot/study-blocks/releases/tag/v1.0.0).

## Тесты

JUnit 5 (параметризованные), покрывают границы нуля и остатка, перерыв = 0,
переполнение (`Integer.MAX_VALUE`) и валидацию аргументов.
