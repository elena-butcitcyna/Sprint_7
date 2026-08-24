package tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import models.Courier;
import models.Order;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.CourierSteps;
import steps.OrderSteps;

import static org.hamcrest.Matchers.is;
import static steps.CommonSteps.checkErrorResponse;

@Epic("Заказы")
@Feature("Принять заказ")
public class AcceptOrderTest {
    private final CourierSteps courierSteps = new CourierSteps();
    private final OrderSteps orderSteps = new OrderSteps();
    private Integer courierId;
    private Integer orderId;

    @BeforeEach
    public void setUp() {
        // Создаём курьера, который будет принимать заказ
        Courier testCourier = Courier.generateRandom();
        courierId = courierSteps.createAndLoginCourier(testCourier);

        // Создаём заказ и получаем его внутренний id через ручку поиска по номеру (track)
        Order order = orderSteps.buildOrder(new String[]{"BLACK"});
        Response orderResponse = orderSteps.createOrder(order);
        int track = orderResponse.path("track");
        orderId = orderSteps.getOrderByTrack(track).path("order.id");
    }

    @AfterEach
    public void tearDown() {
        if (courierId != null && courierId > 0) {
            courierSteps.deleteCourier(courierId);
        }
    }

    @Test
    @DisplayName("Успешное принятие заказа возвращает ok: true")
    @Story("Успешное принятие заказа")
    public void acceptOrderSuccessTest() {
        Response response = orderSteps.acceptOrder(orderId, courierId);

        response.then()
                .statusCode(200)
                .body("ok", is(true));
    }

    @Test
    @DisplayName("Принятие заказа без id курьера - ошибка 400")
    @Story("Валидация обязательных полей")
    public void acceptOrderWithoutCourierIdErrorTest() {
        Response response = orderSteps.acceptOrder(orderId, null);

        checkErrorResponse(response, 400, "Недостаточно данных для поиска");
    }

    @Test
    @DisplayName("Принятие заказа с несуществующим id курьера - ошибка 404")
    @Story("Валидация учётных данных")
    public void acceptOrderWithInvalidCourierIdErrorTest() {
        Response response = orderSteps.acceptOrder(orderId, 999999999);

        checkErrorResponse(response, 404, "Курьера с таким id не существует");
    }

    @Test
    @DisplayName("Принятие заказа без номера заказа - ошибка")
    @Story("Валидация обязательных полей")
    public void acceptOrderWithoutOrderIdErrorTest() {
        Response response = orderSteps.acceptOrder(null, courierId);

        response.then().statusCode(404);
    }

    @Test
    @DisplayName("Принятие заказа с несуществующим номером заказа - ошибка 404")
    @Story("Валидация учётных данных")
    public void acceptOrderWithInvalidOrderIdErrorTest() {
        Response response = orderSteps.acceptOrder(999999999, courierId);

        checkErrorResponse(response, 404, "Заказа с таким id не существует");
    }
}
