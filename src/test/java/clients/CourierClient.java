package clients;

import io.restassured.response.Response;
import models.Courier;

public class CourierClient extends BaseClient {
    private static final String COURIER_PATH = "/courier";
    private static final String LOGIN_PATH = "/courier/login";

    // Создание курьера
    public Response createCourier(Courier courier) {
        return given()
                .body(courier)
                .post(COURIER_PATH);
    }

    // Логин курьера (получение ID)
    public Response loginCourier(Courier courier) {
        return given()
                .body(courier)
                .post(LOGIN_PATH);
    }

    // Удаление курьера (DELETE /courier/:id). courierId == null -> запрос без id в пути
    public Response deleteCourier(Integer courierId) {
        String path = COURIER_PATH + (courierId != null ? "/" + courierId : "");
        return given()
                .delete(path);
    }
}
