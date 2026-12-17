# Тестване на софтуер — курсов проект

Проектът събира всички упражнения по предмета. Всяко упражнение надгражда предишните.
Системата, върху която се работи, е **Railway Ticketing Portal**. Кодът е на **Java 21** (Maven, JUnit 5, Mockito).

## Структура

| Папка | Съдържание |
|-------|------------|
| `exercises/` | Условията на упражненията (локално, не са публикувани) |
| `docs/` | Писмени решения: изисквания, прегледи, отчети |
| `features/` | Gherkin `.feature` файлове (BDD сценарии) |
| `src/main/java/` | Кодът на проекта |
| `src/test/java/` | Тестовете (JUnit 5, Mockito) |
| `target/site/jacoco/` | Отчет за покритието (JaCoCo), създава се от `mvn test` |
| `visualizations/` | Диаграми, графики и други визуализации |

## Команди

```bash
mvn test                                   # компилира, пуска всички тестове + JaCoCo отчет
mvn test -Dgroups=CC                       # само тестовете за даден критерий (SC, DC или CC)

# Отчет от изпълнението на тестовете (след mvn test)
java -cp target/classes softwaretesting.testreport.UnitTestReport

# Порталът (GUI)
mvn -q compile && java -cp target/classes softwaretesting.railway.gui.BookingApp

# Регенериране на CFG диаграмите и снимките на GUI
java -cp target/classes softwaretesting.cfg.GenerateGraphs
java -Djava.awt.headless=true -cp target/classes softwaretesting.railway.gui.GuiScreenshot

# Lab 2: проверка на изискванията по чеклиста + отчет и графика
mvn -q compile && java -cp target/classes softwaretesting.reqlint.Main \
  --report docs/lab02-lint-report.md \
  --svg visualizations/lab02-checklist-before-after.svg \
  "v1 (Lab 1)=docs/lab01-requirements.md" "v2 (Lab 2)=docs/lab02-requirements-v2.md"
```

## Цялата документация в един документ

[Word](docs/Railway-Portal-VVT-Plan.docx) · [PDF](docs/Railway-Portal-VVT-Plan.pdf): тестовият план по шаблона, пълната матрица за проследимост, изискванията и всички тестови случаи, self code review, Gherkin сценариите и екраните.

## Упражнения

| № | Тема | Задание | Какво е добавено |
|---|------|-----|------------------|
| 1 | Railway ticketing portal — изисквания и Gherkin | 01 | [Функционални и нефункционални изисквания](docs/lab01-requirements.md); 3 features: [ticket_pricing](features/ticket_pricing.feature), [train_search](features/train_search.feature), [shopping_cart](features/shopping_cart.feature) |
| 2 | Чеклист за качество на изискванията | 02 | [Преглед на v1 по чеклиста](docs/lab02-requirements-review.md); [изисквания v2](docs/lab02-requirements-v2.md) (текуща версия); Java linter `softwaretesting.reqlint` с тестове; [отчет](docs/lab02-lint-report.md); [графика преди/след](visualizations/lab02-checklist-before-after.svg) |
| 3 | White-box тестване (SC, DC, CC) | 03 | Реализация в `softwaretesting.railway`: търсене, цени (еднопосочно/отиване-връщане, динамични), резервация + Swing GUI; [тестови данни за SC/DC/CC и CFG](docs/lab03-white-box-testing.md); тестове `*WhiteBoxTest`; CFG диаграми `visualizations/lab03-cfg-*.svg`; [снимка на GUI](visualizations/lab03-booking-gui.png) |
| 4 | Unit тестване | 04 | [Unit тестове по тестовите случаи от Lab 3](docs/lab04-unit-testing.md): JUnit 5 (`@Nested`, `@Tag`, `@ParameterizedTest`, `assertAll`) + Mockito за изолация на `BookingService`; генератор на отчет `softwaretesting.testreport`; [отчет от изпълнението](docs/lab04-unit-test-report.md) |
| 5 | Рефакторинг и нови функции | 05 | [Рефакторинг, нови функции и проверка](docs/lab05-refactoring.md): резервации (създаване, преглед, промяна, отказ), профили, пътнически типове, промоции и купони, портал с раздели; [отчет от тестовете](docs/lab05-test-report.md); екрани `visualizations/lab05-gui-*.png` |
| 6 | Функционално тестване | 06 | [Матрица за проследимост (RTM) и тестови случаи](docs/lab06-functional-testing.md): класове на еквивалентност, гранични стойности, таблици на решенията, преходи между състояния; 4 тестови класа `Functional*Test` (`mvn test -Dgroups=functional`); [диаграма на състоянията](visualizations/lab06-reservation-states.svg) |
| 7 | План за валидация, верификация и тестване | шаблон | [VVT план](docs/lab07-vvt-plan.md) със системни тестови случаи TC-01 – TC-10, автоматизирани в `SystemTestCasesTest` (`mvn test -Dgroups=system`); [отчет от тестовете](docs/lab07-test-report.md) |
