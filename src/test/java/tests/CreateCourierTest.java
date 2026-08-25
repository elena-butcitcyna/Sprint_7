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

import static org.junit.jupiter.api.Assertions.assertTrue;
import static steps.CommonSteps.checkErrorResponse;

@Epic("Курьерская служба")
@Feature("Создание курьера")
public class CreateCourierTest {
    private final CourierSteps courierSteps = new CourierSteps();
    private Courier testCourier;
    private int courierId;

    @BeforeEach
    public void setUp() {
        testCourier = Courier.generateRandom();
    }

    @AfterEach
    public void tearDown() {
        // Очистка: удаляем курьера, если он был создан
        if (courierId > 0) {
            courierSteps.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Создание курьера с валидными данными - успешный сценарий")
    @Story("Успешное создание")
    public void createCourierValidDataSuccessTest() {
        Response response = courierSteps.createCourier(testCourier);

        courierSteps.checkCourierCreatedResponse(response);

        // Дополнительная проверка: логинимся и получаем ID, чтобы убедиться, что курьер существует
        Response loginResponse = courierSteps.loginCourier(testCourier);
        loginResponse.then().statusCode(200);

        courierId = loginResponse.path("id");
        assertTrue(courierId > 0, "Курьер не был найден после создания");
    }

    @Test
    @DisplayName("Создание курьера без пароля - ожидается ошибка 400")
    @Story("Валидация обязательных полей")
    public void createCourierWithoutPasswordErrorTest() {
        testCourier.setPassword(null);

        Response response = courierSteps.createCourier(testCourier);

        checkErrorResponse(response, 400, "Недостаточно данных");
    }

    @Test
    @DisplayName("Создание курьера без логина - ожидается ошибка 400")
    @Story("Валидация обязательных полей")
    public void createCourierWithoutLoginErrorTest() {
        testCourier.setLogin(null);

        Response response = courierSteps.createCourier(testCourier);

        checkErrorResponse(response, 400, "Недостаточно данных");
    }

    @Test
    @DisplayName("Создание курьера без имени (firstName) - успешный сценарий, поле не обязательно")
    @Story("Успешное создание")
    public void createCourierWithoutFirstNameSuccessTest() {
        testCourier.setFirstName(null);

        Response response = courierSteps.createCourier(testCourier);

        courierSteps.checkCourierCreatedResponse(response);

        // Логинимся, чтобы получить ID и убедиться, что курьер реально создан
        Response loginResponse = courierSteps.loginCourier(testCourier);
        loginResponse.then().statusCode(200);

        courierId = loginResponse.path("id");
        assertTrue(courierId > 0, "Курьер не был найден после создания");
    }

    @Test
    @DisplayName("Создание курьера с уже существующим логином - ошибка 409")
    @Story("Уникальность логина")
    public void createCourierWithDuplicateLoginErrorTest() {
        // Создаем первого курьера
        courierSteps.checkCourierCreatedResponse(courierSteps.createCourier(testCourier));
        // Запоминаем его ID для удаления после теста
        Response loginResponse = courierSteps.loginCourier(testCourier);
        courierId = loginResponse.path("id");

        // Пытаемся создать второго с таким же логином
        Courier duplicateCourier = new Courier(
                testCourier.getLogin(),
                "new_password",
                "Петр"
        );

        Response response = courierSteps.createCourier(duplicateCourier);
        checkErrorResponse(response, 409, "Этот логин уже используется");
    }
}
