# базовый образ
FROM maven:3.9.9-eclipse-temurin-21

# Дефолтные значения аргументов
ARG TEST_PROFILE=api
ARG APIBASEURL=http://localhost:4111
ARG UIBASEURL=http://172.30.112.1:3000
ARG DB_POSTGRESQL_URL=jdbc:postgresql://localhost:5433/nbank
ARG SELENOID_URL=http://localhost:4444/wd/hub
ARG SELENOID_UI_URL=http://localhost:8080

# Переменные окружения для контейнера
ENV TEST_PROFILE=${TEST_PROFILE}
ENV APIBASEURL=${APIBASEURL}
ENV UIBASEURL=${UIBASEURL}
ENV DB_POSTGRESQL_URL=${DB_POSTGRESQL_URL}
ENV SELENOID_URL=${SELENOID_URL}
ENV SELENOID_UI_URL=${SELENOID_UI_URL}

# Задаем рабочую директори.
WORKDIR /app

# Копируем pom.xml в рабочую директорию
COPY pom.xml .

# Выкачиваем все зависимости  и кешируем в докере, что бы каждый раз их не выкачивать
RUN mvn dependency:go-offline

# Копируем весь проект
COPY . .

# Запуск под админом
USER root

# mvn test -P api
# mvn -DskipTests=true surfire-report:report
# лог выводился не в консаль, а в файл
# bash file
CMD ["/bin/bash", "-c", "\
    mkdir -p /app/logs; \
    { \
        echo '>>> Running tests with profile: ${TEST_PROFILE}'; \
        mvn test -q -P ${TEST_PROFILE}; \
    } > /app/logs/run.log 2>&1; \
    TEST_EXIT_CODE=$?; \
    { \
        echo '>>> Running surefire-report:report'; \
        mvn -DskipTests=true surefire-report:report; \
    } >> /app/logs/run.log 2>&1; \
    REPORT_EXIT_CODE=$?; \
    if [ $TEST_EXIT_CODE -ne 0 ]; then exit $TEST_EXIT_CODE; fi; \
    exit $REPORT_EXIT_CODE"]