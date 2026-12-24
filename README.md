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

**Job `release`** — только при пуше тега `v*` (например `v1.0.0`):
`actions/download-artifact@v4` берёт JAR из job `build` (тот же бинарник, что и в
артефакте), затем `gh release create` публикует GitHub Release с приложенным JAR.
Обычные пуши и pull request'ы релиз не создают.

## Как опубликовать репозиторий

```bash
git init && git add -A && git commit -m "StudyBlocks: проект + CI/CD"
git branch -M main
# создайте пустой публичный репозиторий на GitHub, затем:
git remote add origin https://github.com/<логин>/study-blocks.git
git push -u origin main
git tag v1.0.0 && git push origin v1.0.0   # проверит job release
```

## Тесты

JUnit 5 (параметризованные), покрывают границы нуля и остатка, перерыв = 0,
переполнение (`Integer.MAX_VALUE`) и валидацию аргументов.
