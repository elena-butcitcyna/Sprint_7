package clients;

import io.restassured.response.Response;
import models.Order;

public class OrderClient extends BaseClient {
    private static final String ORDERS_PATH = "/orders";

    // Создание заказа
    public Response createOrder(Order order) {
        return given()
                .body(order)
                .post(ORDERS_PATH);
    }

    // Получение списка заказов
    public Response getOrders() {
        return given()
                .get(ORDERS_PATH);
    }

    // Принять заказ (PUT /orders/accept/:id?courierId=...)
    // orderId == null -> запрос без номера заказа в пути
    // courierId == null -> запрос без id курьера в query-параметре
    public Response acceptOrder(Integer orderId, Integer courierId) {
        String path = ORDERS_PATH + "/accept" + (orderId != null ? "/" + orderId : "");
        var request = given();
        if (courierId != null) {
            request = request.queryParam("courierId", courierId);
        }
        return request.put(path);
    }

    // Получить заказ по номеру (GET /orders/track?t=...)
    // track == null -> запрос без номера заказа
    public Response getOrderByTrack(Integer track) {
        var request = given();
        if (track != null) {
            request = request.queryParam("t", track);
        }
        return request.get(ORDERS_PATH + "/track");
    }
}
