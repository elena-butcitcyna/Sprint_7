package tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import models.Order;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.OrderSteps;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;
import static steps.CommonSteps.checkErrorResponse;

@Epic("Заказы")
@Feature("Получить заказ по номеру")
public class GetOrderByTrackTest {
    private final OrderSteps orderSteps = new OrderSteps();

    @Test
    @DisplayName("Успешный запрос возвращает объект с заказом")
    @Story("Успешное получение заказа")
    public void getOrderByTrackSuccessTest() {
        Order order = orderSteps.buildOrder(new String[]{"BLACK"});
        int track = orderSteps.createOrder(order).path("track");

        Response response = orderSteps.getOrderByTrack(track);

        response.then()
                .statusCode(200)
                .body("order", notNullValue())
                .body("order.id", notNullValue())
                .body("order.track", is(track));
    }

    @Test
    @DisplayName("Запрос без номера заказа - ошибка 400")
    @Story("Валидация обязательных полей")
    public void getOrderByTrackWithoutTrackErrorTest() {
        Response response = orderSteps.getOrderByTrack(null);

        checkErrorResponse(response, 400, "Недостаточно данных для поиска");
    }

    @Test
    @DisplayName("Запрос с несуществующим номером заказа - ошибка 404")
    @Story("Валидация учётных данных")
    public void getOrderByTrackWithNonExistentTrackErrorTest() {
        Response response = orderSteps.getOrderByTrack(999999999);

        checkErrorResponse(response, 404, "Заказ не найден");
    }
}
