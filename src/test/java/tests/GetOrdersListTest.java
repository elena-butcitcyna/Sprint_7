package tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.qameta.allure.Story;
import io.restassured.response.Response;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import steps.OrderSteps;

@Epic("Заказы")
@Feature("Список заказов")
public class GetOrdersListTest {
    private final OrderSteps orderSteps = new OrderSteps();

    @Test
    @DisplayName("Список заказов - тело ответа содержит список заказов")
    @Story("Получение списка заказов")
    public void getOrdersListReturnsListOfOrdersTest() {
        Response response = orderSteps.getOrders();

        orderSteps.checkOrdersListResponse(response);
    }
}
