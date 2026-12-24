# Changelog

<!--
Telegram: end each version's section with a hidden block for the StillCraft chat. Start it with a
line "<!-- tg", then 2-4 short lines in Russian for users (what is new, what is fixed), no markdown,
then close it like any HTML comment. The release notes carry it, and the chat bot posts those lines.
-->

## [1.5.0] - 2026-12-24

### Added
- **Norm by weekday (#17):** in settings every day of the week can get a bit more or less than the usual norm, in steps of 50 kcal; the page shows what it comes to on average, and «Richer weekends» sets the weekends higher at the cost of the weekdays. Days already flown keep their norm.
- **Weekly reserve (#17):** can be switched on in the same place. What was left today is added tomorrow, and what was over is spread over the days left until Sunday, 15% of the norm a day at most and never below the safe floor. The flight screen says where the difference comes from. The addition doesn't have to be eaten: the lower edge of the meadow stays.
- **My own meals (#16):** add meals such as a second snack, rename any, change their order, take away the ones not needed. What is written in a removed meal stays in its days.
- **A fair for a past day (#15):** a day within the last week can be made a fair, or a fair called off, with the same two a month.

### Fixed
- The evening reminder and the home-screen widget use the same norm for the day as the flight screen.

<!-- tg
Норму можно настроить по дням недели: например, выходные сытнее, будни легче.
Появился запас на неделю: недоеденное сегодня прибавится завтра, а перебор понемногу разойдётся до воскресенья. Включается в настройках.
Приёмы пищи теперь свои: добавляй второй перекус, переименовывай, меняй порядок.
Ярмарку можно объявить и задним числом – за последние семь дней.
-->

## [1.4.0] - 2026-12-18

### Added
- **My own grams (#13):** settings take protein, fat, carbs and fiber a day by hand; an empty field is worked out as before, and carbs not set take what the calories leave after protein and fat. The norm card now shows fiber too.
- **Short or over across the week (#12):** under each average in «Last 7 days» – on target, «~13 g over» or «~20 g short» against the norm (below 85% or above 115%); fiber the same once some was counted.

<!-- tg
Норму белков, жиров, углеводов и клетчатки теперь можно задать своими граммами – пустые поля приложение посчитает само.
В «Последних 7 днях» видно, чего систематически перебор или недобор по сравнению с нормой.
-->

## [1.3.0] - 2026-12-04

### Added
- **Tasty food (#11):** a heart beside the star on a food marks it as a joy to eat, not just fuel. Such foods carry a heart in lists and in the day's records, «Add» offers them under the usual ones so they aren't forgotten, and the pantry has a «Tasty» shelf.
- **Fat and carbs on average (#10):** the «Last 7 days» card shows protein, fat and carbs a day on average, each in its colour, besides the calories.

<!-- tg
Еду, которая в радость, а не просто топливо, можно отметить сердечком «Вкусное» – она появится отдельной подборкой при добавлении и на полке в припасах.
В журнале за последние 7 дней теперь видно средние не только белки, но и жиры с углеводами.
-->

## [1.2.0] - 2026-11-22

### Added
- **Photos of meals (#9):** a camera button beside «+» on every meal takes a photo with the phone's own camera; the meal card shows them in a row, on past days too, and a tap opens one large with «Delete». The photos stay in the app, not in the gallery.

<!-- tg
У каждого приёма пищи появилась кнопка камеры: можно сфотографировать, что ешь, – снимки остаются в карточке дня, как дневник еды в фотографиях
-->

## [1.1.0] - 2026-11-20

### Added
- **Fiber (#2):** a line of its own under protein, fat and carbs, aiming at 14 g per 1000 kcal (20 g at least). The built-in table knows the fiber of all its 249 foods, the online search brings it in, dishes add it up, and a food's editor has a field for it. Days written before keep no fiber; the count starts with new records.
- **A home-screen widget (#4):** today's calories with a bar, protein, fat, carbs and fiber; a tap opens the app, and it follows every record.
- **What made it up (#1):** a tap on protein, fat, carbs or fiber lists the day's foods with their grams and share, the biggest first.
- **A past day's recipe (#7):** a day landed softly shows the recipe of that morning's village, ready to take, even if the morning card was closed.

### Changed
- **A village's dish keeps its steps (#6):** «How to cook» is there in the dish, not only what goes in, and «A recipe from …» opens the village on the route (#8).

### Fixed
- **The weight line (#5)** no longer crawls up from an old value after days without weighing: it catches up with the scales. The line under the chart tells the last real weigh-in and the change from the start.

<!-- tg
Новое: клетчатка с нормой на день и виджет КБЖУ для рабочего стола
Нажми на белки, жиры или углеводы – покажу, какими продуктами они набраны
Рецепт деревни теперь можно найти в прошлом дне, а в блюде сохраняется «Как готовить» и ссылка на деревню
Исправлено: линия веса больше не уходит вверх, когда вес снижается
-->

## [1.0.2] - 2026-11-17

### Fixed
- **The weight goal on the route tells the truth:** «now» is your last weigh-in, not the smoothed line, and the starting weight can be set in the profile in settings; left empty, it is the first weigh-in as before (#3).

<!-- tg
В карточке цели на «Маршруте» текущий вес теперь равен последнему взвешиванию, а не сглаженному значению.
Вес на старте можно задать самому в настройках профиля.
-->

## [1.0.1] - 2026-10-31

### Changed
- Label reading now comes from Google Play services, like the barcode scanner: the APK is 5.5 MB instead of 48 MB.
- Plainer Russian on the welcome screen.

<!-- tg skip -->

## [1.0.0] - 2026-10-31

### Added
- The day as a balloon flight: what's left of the norm is the height. Land in the norm corridor for a soft landing, or come down early, drift past, fly into fog, or tie up at a fair (two a month).
- A route of 31 villages through three lands to Cloud Harbour, each with a recipe that becomes your own dish in one tap; laps through the seasons.
- Barcode, QR and DataMatrix scanning with Google's scanner; Open Food Facts for unknown packs.
- Label photos read on the phone and checked against the calories.
- One-line entries ("buckwheat 200, 2 eggs, cappuccino"), "same as yesterday", usual foods per meal, one-tap add and undo.
- 249 everyday foods with household measures; your own foods; dishes with the finished-pot weight, servings, scanned ingredients and QR sharing.
- Plates and pots taken off the scales, eyeball measures, quick calories.
- The hangar with twelve envelopes, the logbook with a month of landings and the aeronaut's notes, the weight line and goal.
- Mifflin–St Jeor norm with activity and pace, or your own number; a day that starts at 4 am; an evening reminder; CSV export.
- English and Russian.

<!-- tg
Новое приложение — «Мягкая посадка»: счётчик калорий, где каждый день — полёт на воздушном шаре
Попал в свою норму — мягкая посадка в следующей деревне, и там дают рецепт
Записывать быстро: штрихкод, фото этикетки или одной строкой «гречка 200, 2 яйца»
-->
