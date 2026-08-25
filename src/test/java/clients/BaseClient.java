package clients;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.specification.RequestSpecification;

// Общая база для API-клиентов: адрес стенда и спецификация запроса с логированием в Allure
public abstract class BaseClient {
    protected static final String BASE_URL = "https://qa-scooter.education-services.ru/api/v1";
    // На тестовом стенде некоторые невалидные запросы не отдают быстрый ответ, а "зависают" —
    // ограничиваем ожидание, чтобы тест падал с понятной ошибкой, а не блокировал сборку
    // на неопределённое время
    private static final int TIMEOUT_MS = 20_000;

    protected BaseClient() {
        RestAssured.baseURI = BASE_URL;
    }

    protected RequestSpecification given() {
        return RestAssured.given()
                .filter(new AllureRestAssured())
                .header("Content-Type", "application/json")
                .config(RestAssuredConfig.config().httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", TIMEOUT_MS)
                        .setParam("http.socket.timeout", TIMEOUT_MS)));
    }
}
