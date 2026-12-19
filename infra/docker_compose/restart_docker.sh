#!/bin/bash

echo ">>> Остановить Docker Compose"
docker compose down

echo ">>> Docker pull все образы браузеров"

# Путь до файла
json_file="./config/browsers.json"

images=$(grep -o '"image"[[:space:]]*:[[:space:]]*"[^"]*"' "$json_file" \
    | sed 's/.*:[[:space:]]*"\([^"]*\)"/\1/')

while IFS= read -r image; do
    echo "Pulling $image..."
    docker pull "$image"
done <<< "$images"

echo ">>> Запуск Docker Compose"
docker compose up -d