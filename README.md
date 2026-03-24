# 📡 Minecraft Launcher IPC Stream

**Minecraft Launcher IPC Stream** — это легковесная Java-библиотека для организации надежного межпроцессного взаимодействия (**IPC**) через файловую систему.

Библиотека идеально подходит для связи между основным приложением и изолированными модулями, когда использование сетевых сокетов избыточно или ограничено правами доступа.

---

## 🚀 Ключевые особенности (Key Features)

* **Event-Driven Architecture:** Реактивный обмен сообщениями через мониторинг директорий с использованием низкоуровневого **Java NIO `WatchService`**.
* **Robust File Locking:** Безопасная запись и чтение файлов с использованием **`FileLock`**, что гарантирует целостность данных при одновременном доступе нескольких процессов.
* **Type-safe Messaging:** Строгая типизация сообщений через интерфейс `Message` и поддержка полиморфизма при десериализации (благодаря `RuntimeTypeAdapterFactory`).
* **Thread Safety:** Корректная обработка прерываний потоков (Interruption handling) и выделенный демон-поток для мониторинга событий ОС.
* **Efficient Serialization:** Быстрая и гибкая работа с JSON на базе **Gson**.

---

## 🛠 Технологический стек

* **Java 21** (использование современных возможностей платформы)
* **Maven** (стандартная система сборки)
* **Lombok** (минимизация бойлерплейт-кода)
* **Gson** + **RuntimeTypeAdapterFactory** (сложная JSON-сериализация)

---

## 📦 Установка и сборка (Installation)

Чтобы использовать библиотеку в своем проекте, склонируйте репозиторий и соберите его локально:

```bash
git clone [https://github.com/Ulan221/minecraft-launcher-ipc-stream.git](https://github.com/Ulan221/minecraft-launcher-ipc-stream.git)
cd minecraft-launcher-ipc-stream
mvn clean install
