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

import static org.hamcrest.Matchers.is;
import static steps.CommonSteps.checkErrorResponse;

@Epic("Курьерская служба")
@Feature("Удаление курьера")
public class DeleteCourierTest {
    private final CourierSteps courierSteps = new CourierSteps();
    private Courier testCourier;
    private Integer courierId;
    private boolean courierDeleted;

    @BeforeEach
    public void setUp() {
        testCourier = Courier.generateRandom();
        courierDeleted = false;

        courierId = courierSteps.createAndLoginCourier(testCourier);
    }

    @AfterEach
    public void tearDown() {
        // Удаляем курьера, если тест сам его не удалил
        if (!courierDeleted && courierId != null && courierId > 0) {
            courierSteps.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Успешное удаление курьера возвращает ok: true")
    @Story("Успешное удаление")
    public void deleteCourierSuccessTest() {
        Response response = courierSteps.deleteCourier(courierId);

        response.then()
                .statusCode(200)
                .body("ok", is(true));

        courierDeleted = true;
    }

    @Test
    @DisplayName("Удаление курьера без id - ошибка")
    @Story("Валидация обязательных полей")
    public void deleteCourierWithoutIdErrorTest() {
        Response response = courierSteps.deleteCourier(null);

        response.then().statusCode(404);
    }

    @Test
    @DisplayName("Удаление курьера с несуществующим id - ошибка 404")
    @Story("Валидация учётных данных")
    public void deleteCourierWithNonExistentIdErrorTest() {
        Response response = courierSteps.deleteCourier(999999999);

        checkErrorResponse(response, 404, "Курьера с таким id нет");
    }
}
