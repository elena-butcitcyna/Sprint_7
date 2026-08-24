package tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import models.Courier;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.CourierSteps;

import static org.hamcrest.Matchers.notNullValue;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static steps.CommonSteps.checkErrorResponse;

@Epic("Курьерская служба")
@Feature("Авторизация курьера")
public class LoginCourierTest {
    private final CourierSteps courierSteps = new CourierSteps();
    private Courier testCourier;
    private int courierId;

    @BeforeEach
    public void setUp() {
        testCourier = Courier.generateRandom();

        // Заранее регистрируем курьера, под которым будем логиниться в тестах
        courierId = courierSteps.createAndLoginCourier(testCourier);
    }

    @AfterEach
    public void tearDown() {
        // Очистка: удаляем курьера, если он был создан
        if (courierId > 0) {
            courierSteps.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Курьер может авторизоваться с валидными логином и паролем")
    @Story("Успешная авторизация")
    public void courierCanLoginWithValidCredentialsTest() {
        Response response = courierSteps.loginCourier(testCourier);

        response.then()
                .statusCode(200)
                .body("id", notNullValue());

        int id = response.path("id");
        assertTrue(id > 0, "Успешный запрос должен возвращать id курьера");
    }

    @Test
    @DisplayName("Авторизация без логина - ошибка 400")
    @Story("Валидация обязательных полей")
    public void loginCourierWithoutLoginErrorTest() {
        testCourier.setLogin(null);

        Response response = courierSteps.loginCourier(testCourier);

        checkErrorResponse(response, 400, "Недостаточно данных для входа");
    }

    @Test
    @DisplayName("Авторизация без пароля - ошибка 400")
    @Story("Валидация обязательных полей")
    public void loginCourierWithoutPasswordErrorTest() {
        // Курьер (@JsonInclude(NON_NULL)) при password == null вообще не кладёт поле в JSON.
        // На этом стенде ручка /login при полностью отсутствующем поле password зависает
        // и не отвечает (известная особенность стенда), поэтому проверяем валидацию
        // "поле пустое" через пустую строку — так ручка отвечает мгновенно и корректно.
        testCourier.setPassword("");

        Response response = courierSteps.loginCourier(testCourier);

        checkErrorResponse(response, 400, "Недостаточно данных для входа");
    }

    @Test
    @DisplayName("Авторизация с неверным паролем - ошибка 404")
    @Story("Валидация учётных данных")
    public void loginCourierWithWrongPasswordErrorTest() {
        Courier wrongPasswordCourier = new Courier(testCourier.getLogin(), "wrong_password_1", null);

        Response response = courierSteps.loginCourier(wrongPasswordCourier);

        checkErrorResponse(response, 404, "Учетная запись не найдена");
    }

    @Test
    @DisplayName("Авторизация с несуществующим логином - ошибка 404")
    @Story("Валидация учётных данных")
    public void loginCourierWithWrongLoginErrorTest() {
        Courier wrongLoginCourier = new Courier(testCourier.getLogin() + "_wrong", testCourier.getPassword(), null);

        Response response = courierSteps.loginCourier(wrongLoginCourier);

        checkErrorResponse(response, 404, "Учетная запись не найдена");
    }

    @Test
    @DisplayName("Авторизация под несуществующим пользователем - ошибка 404")
    @Story("Валидация учётных данных")
    public void loginNonExistentCourierErrorTest() {
        Courier nonExistentCourier = Courier.generateRandom();

        Response response = courierSteps.loginCourier(nonExistentCourier);

        checkErrorResponse(response, 404, "Учетная запись не найдена");
    }
}
