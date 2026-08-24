package tests;

import io.qameta.allure.Epic;
import io.qameta.allure.Feature;
import io.restassured.response.Response;
import models.Order;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import steps.OrderSteps;

import java.util.stream.Stream;

@Epic("Заказы")
@Feature("Создание заказа")
public class CreateOrderTest {
    private final OrderSteps orderSteps = new OrderSteps();

    // Источник данных для параметризации: разные варианты поля color
    private static Stream<Arguments> colorProvider() {
        return Stream.of(
                Arguments.of("Один цвет - BLACK", (Object) new String[]{"BLACK"}),
                Arguments.of("Один цвет - GREY", (Object) new String[]{"GREY"}),
                Arguments.of("Оба цвета - BLACK и GREY", (Object) new String[]{"BLACK", "GREY"}),
                Arguments.of("Цвет не указан", (Object) null)
        );
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("colorProvider")
    @DisplayName("Создание заказа с разными вариантами цвета самоката")
    public void createOrderWithDifferentColorTest(String description, String[] color) {
        Order order = orderSteps.buildOrder(color);

        Response response = orderSteps.createOrder(order);

        orderSteps.checkOrderCreatedResponse(response);
    }
}
