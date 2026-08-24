package steps;

import clients.CourierClient;
import io.qameta.allure.Step;
import io.restassured.response.Response;
import models.Courier;

import static org.hamcrest.Matchers.is;

// Шаги для работы с курьером, общие для всех тестовых классов
public class CourierSteps {
    private final CourierClient courierClient = new CourierClient();

    @Step("Создать курьера")
    public Response createCourier(Courier courier) {
        return courierClient.createCourier(courier);
    }

    @Step("Авторизоваться курьером")
    public Response loginCourier(Courier courier) {
        return courierClient.loginCourier(courier);
    }

    @Step("Удалить курьера id={0}")
    public Response deleteCourier(Integer id) {
        return courierClient.deleteCourier(id);
    }

    // Создаёт курьера и логинится под ним, чтобы получить его id — используется
    // в подготовке тестов, которым нужен заранее существующий курьер
    @Step("Подготовить курьера и получить его id")
    public int createAndLoginCourier(Courier courier) {
        createCourier(courier).then().statusCode(201);
        Response loginResponse = loginCourier(courier);
        return loginResponse.path("id");
    }

    @Step("Проверить, что курьер успешно создан")
    public void checkCourierCreatedResponse(Response response) {
        response.then()
                .statusCode(201)
                .body("ok", is(true));
    }
}
