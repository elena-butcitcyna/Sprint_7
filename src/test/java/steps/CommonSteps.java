package steps;

import io.qameta.allure.Step;
import io.restassured.response.Response;

import static org.hamcrest.Matchers.containsString;

// Проверки, общие для всех ручек: код ответа и текст ошибки
public class CommonSteps {
    @Step("Проверить ошибку {1} с текстом, содержащим '{2}'")
    public static void checkErrorResponse(Response response, int statusCode, String messagePart) {
        response.then()
                .statusCode(statusCode)
                .body("message", containsString(messagePart));
    }
}
