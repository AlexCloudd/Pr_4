# Отчёт по практической работе

## Тема

Развёртывание графических приложений в Docker-контейнерах на Windows 11:

- `xeyes`;
- `calc.jar` (Java Swing);
- дополнительное GUI-приложение на Python/Tkinter.

## Цель работы

Научиться запускать GUI-приложения в контейнерах Docker на Windows 11 и организовывать их одновременный запуск через `docker-compose.yml`.

## Почему для Windows 11 выбран VNC-подход

В Linux GUI-приложения из контейнера часто запускают через проброс X11-сокета `/tmp/.X11-unix` и переменной `DISPLAY`. На Windows 11 такой способ неудобен, потому что:

- у хоста нет родного X11-сокета как в Linux;
- требуется отдельный X-сервер и дополнительная настройка;
- решение сильнее зависит от конфигурации хоста.

Поэтому для Windows 11 выбран способ, упомянутый в лекции: запуск VNC-сервера внутри контейнера.

В каждом контейнере используются:

- `Xvfb` для создания виртуального X-дисплея;
- `openbox` как лёгкий оконный менеджер;
- `x11vnc` для публикации виртуального дисплея по VNC;
- `noVNC` и `websockify` для доступа к GUI через браузер.

Преимущества этой схемы:

- работает на Windows 11 без `VcXsrv`;
- не требует пробрасывать X11 на хост;
- графический интерфейс открывается через обычный браузер.

## Использованные компоненты

### 1. Docker Desktop

Нужен для запуска Linux-контейнеров в Windows 11.

### 2. Xvfb

Создаёт виртуальный X11-дисплей внутри контейнера. Приложение думает, что работает в обычной графической среде.

### 3. x11vnc

Передаёт содержимое виртуального дисплея по протоколу VNC.

### 4. noVNC

Даёт доступ к VNC-сеансу через браузер по HTTP.

### 5. Docker Compose

Нужен для одновременного запуска трёх контейнеров одной командой.

## Структура проекта

```text
.
├── docker-compose.yml
├── .env.example
├── README.md
├── REPORT.md
├── screenshots/
└── services/
    ├── xeyes/
    │   ├── Dockerfile
    │   └── start.sh
    ├── java-calc/
    │   ├── Dockerfile
    │   ├── start.sh
    │   └── src/
    │       └── CalculatorApp.java
    └── python-gui/
        ├── app.py
        ├── Dockerfile
        └── start.sh
```

## Этап 1. Подготовка окружения

### Шаг 1. Установить Docker Desktop

Почему это нужно:
Docker Desktop предоставляет Docker Engine и поддержку `docker compose` в Windows 11.

Проверка:

```powershell
docker --version
docker compose version
```

## Этап 2. Создание контейнера с `xeyes`

### Шаг 2. Подготовить Dockerfile

Файл: `services/xeyes/Dockerfile`

```dockerfile
FROM ubuntu:24.04

ENV DEBIAN_FRONTEND=noninteractive

RUN apt-get update \
    && apt-get install -y --no-install-recommends \
        openbox \
        novnc \
        websockify \
        x11-apps \
        x11vnc \
        xvfb \
    && rm -rf /var/lib/apt/lists/*

COPY start.sh /usr/local/bin/start.sh
RUN chmod +x /usr/local/bin/start.sh

EXPOSE 5900 6080
CMD ["/usr/local/bin/start.sh"]
```

Почему выбраны именно эти компоненты:

- `ubuntu:24.04` даёт предсказуемую Linux-среду;
- `x11-apps` содержит `xeyes`;
- `xvfb` создаёт виртуальный дисплей внутри контейнера;
- `openbox` нужен как простой оконный менеджер;
- `x11vnc` отдаёт изображение по VNC;
- `novnc` и `websockify` позволяют открыть VNC-сеанс через браузер;
- `EXPOSE 5900 6080` документирует порты VNC и noVNC.

### Шаг 3. Подготовить скрипт запуска

Файл: `services/xeyes/start.sh`

Скрипт:

1. Запускает виртуальный дисплей `Xvfb :1`.
2. Запускает `openbox`.
3. Запускает `xeyes`.
4. Поднимает `x11vnc` на порту `5900`.
5. Поднимает `noVNC` на порту `6080`.

Почему это нужно:
обычное GUI-приложение не может работать в контейнере без дисплея. `Xvfb` создаёт этот дисплей, а VNC-слой делает его доступным с хоста.

## Этап 3. Создание контейнера с Java GUI-приложением

### Шаг 4. Реализовать Swing-калькулятор

Файл: `services/java-calc/src/CalculatorApp.java`

Почему выбран Java Swing:

- это простой вариант Java GUI без тяжёлого окружения;
- приложение легко собрать в `jar`;
- оно хорошо подходит под условие задания.

### Шаг 5. Подготовить Dockerfile с двухэтапной сборкой

Файл: `services/java-calc/Dockerfile`

Логика такая:

1. На этапе `build` используется `eclipse-temurin:21-jdk-jammy`.
2. Исходник компилируется командой `javac`.
3. Создаётся `calc.jar`.
4. На финальном этапе используется `eclipse-temurin:21-jre-jammy`.
5. В финальный образ добавляются `xvfb`, `openbox`, `x11vnc`, `novnc`, `websockify`.

Почему выбран многоэтапный образ:

- JDK нужен только для сборки;
- для запуска достаточно JRE;
- готовый образ получается компактнее.

### Шаг 6. Подготовить скрипт запуска

Файл: `services/java-calc/start.sh`

Почему нужен отдельный `start.sh`:
контейнер должен поднять сразу несколько процессов: виртуальный дисплей, оконный менеджер, Java-приложение, VNC-сервер и web-шлюз.

## Этап 4. Создание дополнительного GUI-приложения

### Шаг 7. Выбрать дополнительное приложение

В качестве дополнительного приложения выбрана собственная программа на Python/Tkinter.

Почему это удобно:

- соответствует требованию задания;
- занимает меньше ресурсов, чем Firefox или GIMP;
- наглядно показывает запуск прикладного GUI из контейнера.

### Шаг 8. Подготовить Dockerfile

Файл: `services/python-gui/Dockerfile`

В образ устанавливаются:

- `python3-tk` для поддержки `tkinter`;
- `xvfb`, `openbox`, `x11vnc`, `novnc`, `websockify` для графической среды и удалённого доступа.

### Шаг 9. Подготовить скрипт запуска

Файл: `services/python-gui/start.sh`

Логика скрипта аналогична другим сервисам:

1. Запускается виртуальный дисплей.
2. Поднимается оконный менеджер.
3. Запускается Python GUI.
4. Поднимается VNC и noVNC.

## Этап 5. Настройка `docker-compose.yml`

### Шаг 10. Создать единый compose-файл

Файл: `docker-compose.yml`

```yaml
services:
  xeyes:
    build:
      context: ./services/xeyes
    container_name: gui_xeyes
    ports:
      - "6081:6080"
      - "5901:5900"

  java-calc:
    build:
      context: ./services/java-calc
    container_name: gui_java_calc
    ports:
      - "6082:6080"
      - "5902:5900"

  python-gui:
    build:
      context: ./services/python-gui
    container_name: gui_python_gui
    ports:
      - "6083:6080"
      - "5903:5900"
```

Почему выбраны именно такие порты:

- `6080` внутри контейнера используется для `noVNC`;
- `5900` внутри контейнера используется для обычного VNC;
- наружу сервисы разведены по разным портам, чтобы их можно было запускать одновременно.

Назначение портов:

- `http://localhost:6081` открывает `xeyes`;
- `http://localhost:6082` открывает Java-калькулятор;
- `http://localhost:6083` открывает Python GUI.

## Этап 6. Сборка и запуск

### Шаг 11. Собрать и запустить все контейнеры

```powershell
docker compose up --build
```

Почему используется именно эта команда:

- `up` запускает все сервисы;
- `--build` предварительно собирает образы;
- все три приложения поднимаются одновременно, как требует задание.

### Шаг 12. Открыть GUI в браузере

После запуска открыть:

- `http://localhost:6081`
- `http://localhost:6082`
- `http://localhost:6083`

Затем на странице `noVNC` нажать `Connect`.

Почему это удобно:
не нужен отдельный X-сервер на Windows. Достаточно браузера.

### Шаг 13. Остановить контейнеры

```powershell
docker compose down
```

Почему:
эта команда останавливает и удаляет контейнеры, созданные через Compose.

## Возможные проблемы и решения

### Docker Desktop не запущен

Симптом:
`failed to connect to the docker API`.

Решение:
запустить Docker Desktop и дождаться, пока поднимется Linux Engine.

### Пустая страница вместо GUI

Причины:

- контейнер ещё не успел полностью стартовать;
- приложение завершилось с ошибкой;
- не открылся `x11vnc` или `noVNC`.

Решение:

```powershell
docker compose logs
```

### Порт уже занят

Симптом:
ошибка привязки `6081`, `6082`, `6083` или `5901`, `5902`, `5903`.

Решение:
изменить внешний порт в `docker-compose.yml`.

## Скриншоты для отчёта

В отчёт рекомендуется добавить:

1. Команду `docker compose up --build`.
2. Страницу `http://localhost:6081` с `xeyes`.
3. Страницу `http://localhost:6082` с Java-калькулятором.
4. Страницу `http://localhost:6083` с Python GUI.
5. Результат `docker compose ps`.

## Листинги

В приложение к отчёту можно включить:

- `docker-compose.yml`;
- `services/xeyes/Dockerfile`;
- `services/xeyes/start.sh`;
- `services/java-calc/Dockerfile`;
- `services/java-calc/start.sh`;
- `services/java-calc/src/CalculatorApp.java`;
- `services/python-gui/Dockerfile`;
- `services/python-gui/start.sh`;
- `services/python-gui/app.py`.

## Публикация в GitHub или GitLab

### Шаг 14. Инициализировать репозиторий

```powershell
git init
git add .
git commit -m "Add Docker GUI apps with VNC for Windows 11"
```

### Шаг 15. Добавить удалённый репозиторий

Пример для GitHub:

```powershell
git remote add origin https://github.com/<username>/<repo>.git
git branch -M main
git push -u origin main
```

Пример для GitLab:

```powershell
git remote add origin https://gitlab.com/<username>/<repo>.git
git branch -M main
git push -u origin main
```

После этого ссылку на репозиторий нужно прикрепить к заданию.

## Вывод

В работе были развёрнуты три графических приложения в отдельных Docker-контейнерах и настроен их одновременный запуск через `docker-compose.yml`. Для Windows 11 был выбран VNC-подход с `Xvfb`, `x11vnc` и `noVNC`, поскольку он лучше подходит для этой платформы, чем прямой X11-проброс, и позволяет открывать GUI контейнеров через браузер.
