# PiAntiLag

[![Paper](https://img.shields.io/badge/Paper-26.2-2f6fb3?style=flat-square)](https://papermc.io/)
![Minecraft](https://img.shields.io/badge/Minecraft-26.2-3fa34d?style=flat-square)
![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square)
![Version](https://img.shields.io/badge/version-1.1.0-blue?style=flat-square)

Умный антилаг-плагин для Paper: каждые 5 минут очищает мобов, выброшенные предметы и `small_fireball`. Удаление идёт порциями, чтобы очистка не просаживала TPS, а обратный отсчёт заранее предупреждает игроков.

[Скачать последний релиз](https://github.com/InkVortexOff/PiAntiLag/releases/latest) · [Все релизы](https://github.com/InkVortexOff/PiAntiLag/releases) · [Сообщить о проблеме](https://github.com/InkVortexOff/PiAntiLag/issues)

## Возможности

- **Плановая очистка** — раз в 5 минут (`automation.interval-seconds`) удаляет мобов, лежащие предметы и снаряды.
- **Настраиваемые типы** — в конфиге задаются мобы (`CREEPER`, `ZOMBIE`, `SKELETON`) и снаряды (`SMALL_FIREBALL`).
- **Защита важного** — именованные и помеченные предметы, приручённые мобы и мобы из спавнеров не трогаются (флаги `ignore-*`).
- **Обратный отсчёт** — предупреждения в actionbar и чате со звуками на порогах `60, 30, 15…` секунд.
- **Удаление порциями** — `entities-per-tick` (250) ограничивает число сущностей, удаляемых за тик.
- **Аварийная очистка** — `TpsWatcher` следит за TPS и запускает чистку при просадке.
- **Плейсхолдеры PlaceholderAPI** — `%piantilag_tps%`, `%piantilag_total_removed%`, `%piantilag_mobs%`, `%piantilag_items%`, `%piantilag_projectiles%`.
- **Гибкая конфигурация** — миры-исключения, звуки, логирование и все сообщения настраиваются.

## Команды

| Команда | Описание |
| --- | --- |
| `/piantilag help` | Справка (алиасы: `pal`, `antilag`, `pi_al`) |
| `/piantilag clean [all\|mobs\|items\|fireballs]` | Запустить очистку вручную |
| `/piantilag stats` | Статистика удалённого |
| `/piantilag toggle` | Включить или выключить автоочистку |
| `/piantilag reload` | Перезагрузить `config.yml` |

## Права

| Право | Назначение |
| --- | --- |
| `piantilag.use` | Базовый доступ к `/piantilag` |
| `piantilag.clean` | Ручной запуск очистки |
| `piantilag.reload` | Перезагрузка конфигурации |
| `piantilag.stats` | Просмотр статистики |
| `piantilag.toggle` | Включение и выключение автоочистки |
| `piantilag.admin` | Полный доступ (включает все права выше) |

## Установка

1. Скачайте `PiAntiLag-1.1.0.jar` со страницы релизов.
2. Положите jar в папку `plugins/` сервера Paper.
3. Установите библиотеку [PiLib](https://github.com/InkVortexOff/PiLib) — плагин без неё не запустится.
4. Запустите сервер. Конфигурация появится в `plugins/PiAntiLag/config.yml`.
5. При желании установите PlaceholderAPI для плейсхолдеров.

## Конфигурация

```yaml
automation:
  enabled: true
  interval-seconds: 300
  initial-delay-seconds: 300
  entities-per-tick: 250

worlds:
  whitelist: []
  blacklist: []

cleanup:
  mobs:
    enabled: true
    types: [CREEPER, ZOMBIE, SKELETON]
  items:
    enabled: true
    min-age-seconds: 60
    keep-custom-named: true
    keep-tagged: true
  projectiles:
    enabled: true
    types: [SMALL_FIREBALL]
```

## Сборка из исходников

```bash
mvn clean package
```

Готовый jar появится в `target/PiAntiLag-1.1.0.jar`. Для сборки нужны JDK 17+ и Maven; сначала установите `pi-lib` (`mvn install` в её папке).

## Автор

Разработано студией **InkVortexOff** — автор **f1xal**.

## Лицензия

MIT — см. файл [LICENSE](LICENSE).
