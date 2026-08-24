package steps;

import clients.OrderClient;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.Order;

import java.util.List;

import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.instanceOf;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.notNullValue;

// Шаги для работы с заказом, общие для всех тестовых классов
public class OrderSteps {
    private final OrderClient orderClient = new OrderClient();

    @Step("Подготовить заказ с цветом = {0}")
    public Order buildOrder(String[] color) {
        return new Order(
                "Naruto",
                "Uchiha",
                "Konoha 142 apt.",
                "4",
                "+7 800 355 35 35",
                5,
                "2026-09-01",
                "Saske, come back to Konoha",
                color
        );
    }

    @Step("Создать заказ")
    public Response createOrder(Order order) {
        return orderClient.createOrder(order);
    }

    @Step("Получить список заказов")
    public Response getOrders() {
        return orderClient.getOrders();
    }

    @Step("Принять заказ orderId={0}, courierId={1}")
    public Response acceptOrder(Integer orderId, Integer courierId) {
        return orderClient.acceptOrder(orderId, courierId);
    }

    @Step("Получить заказ по номеру track={0}")
    public Response getOrderByTrack(Integer track) {
        return orderClient.getOrderByTrack(track);
    }

    @Step("Проверить, что заказ успешно создан и в ответе есть track")
    public void checkOrderCreatedResponse(Response response) {
        response.then()
                .statusCode(201)
                .body("track", notNullValue());
    }

    @Step("Проверить, что тело ответа содержит список заказов")
    public void checkOrdersListResponse(Response response) {
        response.then()
                .statusCode(200)
                .body("orders", instanceOf(List.class))
                .body("orders", not(empty()));
    }
}
