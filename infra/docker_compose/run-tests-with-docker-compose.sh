#!/bin/bash

# Останавливаем выполнение скрипта при ошибке любой команды
set -e

# ==================================================
# Настройка переменных
# ==================================================

# Директория, в которой находится текущий скрипт
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"

# Путь к файлу Docker Compose
COMPOSE_FILE="$SCRIPT_DIR/docker-compose.yml"

# Имя Docker-образа с автотестами
IMAGE_NAME="nbank-tests"

# Имя общей сети
NETWORK_NAME="nbank-network"

# Профиль тестов: берём первый аргумент скрипта или используем all по умолчанию
TEST_PROFILE="${1:-all}"

# Временная метка для уникального каталога с результатами тестирования
TIMESTAMP=$(date +"%Y%m%d_%H%M%S")

# Начинаем поиск корня проекта с директории скрипта
PROJECT_DIR="$SCRIPT_DIR"

# Переменные окружения для передачи при поднятии докер контейнера
REQUIRED_ENV_VARS=(
    "APIBASEURL"
    "UIBASEURL"
    "SELENOID_URL"
    "SELENOID_UI_URL"
)


# ==================================================
# Поиск корневой директории проекта, пока не найдём Dockerfile
# ==================================================
while [[ ! -f "$PROJECT_DIR/Dockerfile" ]]; do
    PARENT_DIR="$(dirname "$PROJECT_DIR")"

    if [[ "$PARENT_DIR" == "$PROJECT_DIR" ]]; then
        echo "Не удалось найти корень проекта" >&2
        exit 1
    fi

    PROJECT_DIR="$PARENT_DIR"
done

# Директория для сохранения результатов текущего запуска тестов
TEST_OUTPUT_DIR="${PROJECT_DIR}/test-output/$TIMESTAMP"

# ==================================================
# Проверка конфигурации Docker Compose
# ==================================================

echo ">>> Проверка конфигурации Docker Compose"

if [[ ! -f "$COMPOSE_FILE" ]]; then
    echo "Файл docker-compose.yml не найден: $COMPOSE_FILE" >&2
    exit 1
fi

docker compose -f "$COMPOSE_FILE" config -q

echo ">>> Конфигурация Docker Compose корректна"

# Проверяем наличие необходимых сервисов

REQUIRED_SERVICES=(
    backend
    frontend
    selenoid
    selenoid-ui
    postgres
)

SERVICES=$(docker compose -f "$COMPOSE_FILE" config --services)

for SERVICE in "${REQUIRED_SERVICES[@]}"; do
    if ! grep -Fxq "$SERVICE" <<< "$SERVICES"; then
        echo "Ошибка: сервис '$SERVICE' отсутствует в docker-compose.yml" >&2
        exit 1
    fi
done

echo ">>> Все необходимые сервисы найдены"


# ==================================================
# Загрузка Docker-образов браузеров
# ==================================================

echo ">>> Docker pull все образы браузеров"

# Путь к конфигурации браузеров относительно расположения скрипта
json_file="$SCRIPT_DIR/config/browsers.json"

# Проверяем наличие файла конфигурации
if [[ ! -f "$json_file" ]]; then
    echo "Файл конфигурации не найден: $json_file" >&2
    exit 1
fi

# Извлекаем значения image из browsers.json. Не стал использовать jq что бы не зависеть от нее, так как
# структура файла Browsers.json не должна меняться
images=$(grep -o '"image"[[:space:]]*:[[:space:]]*"[^"]*"' "$json_file" \
    | sed 's/.*:[[:space:]]*"\([^"]*\)"/\1/')

# Проверяем, удалось ли получить хотя бы один образ
if [[ -z "$images" ]]; then
    echo "Не удалось найти образы браузеров в $json_file" >&2
    exit 1
fi

# Загружаем каждый найденный образ браузера
while IFS= read -r image; do
    echo "Pulling $image..."
    docker pull "$image"
done <<< "$images"


# ==================================================
# Очистка тестового окружения
# ==================================================

# Флаг необходимости очистки окружения
CLEANUP_REQUIRED=0

cleanup() {
    # Сохраняем код завершения предыдущей команды
    local EXIT_CODE=$?

    # Отключаем trap, чтобы избежать повторного вызова cleanup при exit
    trap - EXIT

    if [[ "$CLEANUP_REQUIRED" == "1" ]]; then
        echo ">>> Аварийная остановка тестового окружения"

        # Сохраняем исходную ошибку тестов, но учитываем ошибку очистки,
        # если предыдущие операции завершились успешно
        if docker compose -f "$COMPOSE_FILE" down; then
            echo ">>> Тестовое окружение успешно остановлено"
        else
            echo ">>> Ошибка при остановке тестового окружения" >&2

            if (( EXIT_CODE == 0 )); then
                EXIT_CODE=1
            fi
        fi
    fi

    # Завершаем скрипт с исходным или обновлённым кодом ошибки
    exit "$EXIT_CODE"
}

# Регистрируем автоматическую очистку при завершении скрипта
trap 'cleanup' EXIT


# ==================================================
# Запуск тестового окружения
# ==================================================

echo ">>> Поднятие тестового окружения"

CLEANUP_REQUIRED=1

docker compose -f "$COMPOSE_FILE" up -d

echo ">>> Проверка Docker-сети"

if ! docker network inspect "$NETWORK_NAME" > /dev/null 2>&1; then
    echo "Ошибка: сеть '$NETWORK_NAME' не создана" >&2
    exit 1
fi

# Проверяем, что все сервисы запущены
# и подключены к необходимой сети

for SERVICE in "${REQUIRED_SERVICES[@]}"; do

    CONTAINER_ID=$(docker compose -f "$COMPOSE_FILE" ps -q "$SERVICE")

    if [[ -z "$CONTAINER_ID" ]]; then
        echo "Ошибка: контейнер сервиса '$SERVICE' не найден" >&2
        exit 1
    fi

    IS_RUNNING=$(docker inspect -f '{{.State.Running}}' "$CONTAINER_ID")

    if [[ "$IS_RUNNING" != "true" ]]; then
        echo "Ошибка: сервис '$SERVICE' не запущен" >&2
        exit 1
    fi

    CONTAINER_NETWORKS=$(docker inspect \
        -f '{{range $name, $_ := .NetworkSettings.Networks}}{{$name}} {{end}}' \
        "$CONTAINER_ID")

    if [[ " $CONTAINER_NETWORKS " != *" $NETWORK_NAME "* ]]; then
        echo "Ошибка: сервис '$SERVICE' не подключен к сети '$NETWORK_NAME'" >&2
        exit 1
    fi

done

echo ">>> Все сервисы запущены и подключены к сети $NETWORK_NAME"


# ==================================================
# Сборка Docker-образа с автотестами
# ==================================================

echo ">>> Сборка тестов запущена"
docker build -t "$IMAGE_NAME" "$PROJECT_DIR"

# Подготовка директорий для результатов тестирования
mkdir -p "$TEST_OUTPUT_DIR"/{logs,results,report}

# Директории для Allure и Swagger Coverage
mkdir -p "$PROJECT_DIR/target/allure-results"
mkdir -p "$PROJECT_DIR/target/swagger-coverage-output"



# ==================================================
# Проверка, что переменные окружения REQUIRED_ENV_VARS есть в Dockerfile
# ==================================================
DOCKERFILE_ENV_VARS=$(grep -E '^[[:space:]]*ENV[[:space:]]+' "$PROJECT_DIR/Dockerfile" |
    sed -E 's/^[[:space:]]*ENV[[:space:]]+//' |
    sed -E 's/[[:space:]=].*//')

for VAR in "${REQUIRED_ENV_VARS[@]}"; do
    if ! grep -qx "$VAR" <<< "$DOCKERFILE_ENV_VARS"; then
        echo "Ошибка: переменная $VAR отсутствует в Dockerfile"
        exit 1
    fi
done

echo "Все обязательные ENV-переменные найдены в Dockerfile"


# ==================================================
# Запуск автотестов в Docker-контейнере
# ==================================================

echo ">>> Тесты запущены"

# Запускаем контейнер с тестами в сети тестового окружения
MSYS_NO_PATHCONV=1 docker run --rm --network nbank-network \
    -v "$TEST_OUTPUT_DIR/logs":/app/logs \
    -v "$TEST_OUTPUT_DIR/results":/app/target/surefire-reports \
    -v "$TEST_OUTPUT_DIR/report":/app/target/reports \
    -v "$PROJECT_DIR/target/allure-results":/app/target/allure-results \
    -v "$PROJECT_DIR/target/swagger-coverage-output":/app/target/swagger-coverage-output \
    -e TEST_PROFILE="$TEST_PROFILE" \
    -e APIBASEURL=http://backend:4111 \
    -e UIBASEURL=http://frontend \
    -e DB_POSTGRESQL_URL=jdbc:postgresql://postgres:5432/nbank \
    -e SELENOID_URL=http://selenoid:4444/wd/hub \
    -e SELENOID_UI_URL=http://selenoid-ui:8080 \
    "$IMAGE_NAME"


# ==================================================
# Завершение работы
# ==================================================

echo ">>> Тесты завершены"

echo ">>> Остановка тестового окружения"

docker compose -f "$COMPOSE_FILE" down

# Отключаем аварийную очистку, так как окружение уже остановлено
CLEANUP_REQUIRED=0

echo ">>> Тестовое окружение успешно остановлено"

echo "Лог файл: $TEST_OUTPUT_DIR/logs/run.log"
echo "Результаты тестов: $TEST_OUTPUT_DIR/results"
echo "Репорт: $TEST_OUTPUT_DIR/report"
