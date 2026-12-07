# Лабораторна робота №1 — варіант 3

Основи Java та модифікатори доступу.

![build](https://github.com/Java-Fall2026/lab1-anasteexx/actions/workflows/build.yml/badge.svg)

- Умова: https://github.com/Java-Univer-2025/Java-Univer-2025.github.io/blob/main/lab-01/README.md
- Домени та поля: https://github.com/Java-Univer-2025/Java-Univer-2025.github.io/blob/main/lab-01/tasks_2025_domains.md

## Структура

```
src/main/java/ua/common/BaseEntity.java   готовий клас, не змінюйте
src/main/java/ua/<домен>/model/           ваші сутності
src/main/java/ua/<домен>/util/            ValidationHelper, FormatHelper, <Домен>Utils
src/main/java/ua/<домен>/Main.java        демонстраційний клас
```

`<домен>` — коротка назва вашої предметної області: `hotel`, `library`, `parking` тощо.

## Як зібрати і запустити

```
./gradlew build
./gradlew run
```

У Windows замість `./gradlew` пишіть `gradlew.bat`.

Перед першим `run` впишіть свій клас у `build.gradle`:

```groovy
application {
    mainClass = 'ua.hotel.Main'
}
```

Після кожного пушу репозиторій збирається автоматично — стежте за бейджем угорі. Червоний бейдж = код не компілюється = робота не перевіряється.

## Чекліст здачі

- [ ] усі сутності варіанта успадковують `BaseEntity` і викликають `super()`
- [ ] поля `private`, сеттери тільки там, де в профілі стоїть ✎
- [ ] два класи створюються через `of(...)`, конструктор у них `private`
- [ ] валідація в конструкторах і сеттерах, повідомлення показує очікуване й отримане
- [ ] `ValidationHelper` і `FormatHelper` — package-private, `<Домен>Utils` — public
- [ ] два обчислювані методи з профілю
- [ ] `equals`, `hashCode`, `toString` у кожній сутності
- [ ] `Main` демонструє всі сценарії, зокрема невдалі
- [ ] `AI.md` заповнено
- [ ] бейдж зелений

## Здача

Код у цьому репозиторії + захист 5 хв. Без захисту робота не зарахована.

| Сценарій пошуку | Map, нс | List, нс |
|---|---:|---:|
| Перший елемент | 2300 | 1700 |
| Останній елемент | 600 | 3757200 |
| Елемент відсутній | 1700 | 3446800 |

У пошуку першого елемента різниця майже непомітна: список знаходить його одразу. Для останнього елемента й відсутнього значення `Map` значно швидший, бо доступ за ключем не потребує перегляду всіх 100 000 записів, тоді як `List` проходить майже весь список. Час вимірювань може трохи змінюватися залежно від середовища запуску.
### TreeSet and comparator

`TreeSet` uses its comparator to determine both the order and whether elements are duplicates. In `Lab5Demo`, the comparator compares books only by genre, so two different books with the same genre compare as equal. Although their `equals` method returns `false`, the `TreeSet` keeps only one of them, so its size is 1. To keep both books, the comparator must also compare fields that distinguish them.
## Validation and Jackson

The `Reader` and `Book` record constructors no longer repeat checks handled by Jakarta Validation annotations. Jackson creates each record through its canonical constructor, and `DataLoader` validates the resulting object so invalid entries can be rejected individually. The class-level book constraint checks the relationship between the publication year and the author's birth year.
## Lab 7: REST API decisions

Unknown JSON fields are rejected during deserialization and returned as HTTP 400. Unknown query parameters are ignored. Repository operations that check and change identities are synchronized, so concurrent requests cannot add the same identity twice; one request succeeds and the other receives HTTP 409. API errors are returned as JSON without exposing stack traces.

