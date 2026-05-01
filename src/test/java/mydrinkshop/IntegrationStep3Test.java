package mydrinkshop;

import drinkshop.domain.Order;
import drinkshop.domain.OrderItem;
import drinkshop.domain.Product;
import drinkshop.repository.file.FileOrderRepository;
import drinkshop.repository.file.FileProductRepository;
import drinkshop.service.OrderService;
import drinkshop.service.validator.OrderValidator;
import drinkshop.service.validator.ValidationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

public class IntegrationStep3Test {

    @TempDir
    Path tempDir;

    private FileOrderRepository realOrderRepo;
    private FileProductRepository realProductRepo;
    private OrderValidator realValidator;
    private OrderService orderService;

    @BeforeEach
    void setUp() throws IOException {
        Path tempProductFile = tempDir.resolve("test_products_step3.txt");
        Files.createFile(tempProductFile);
        realProductRepo = new FileProductRepository(tempProductFile.toString());

        Path tempOrderFile = tempDir.resolve("test_orders_step3.txt");
        Files.createFile(tempOrderFile);
        realOrderRepo = new FileOrderRepository(tempOrderFile.toString(), realProductRepo);

        realValidator = new OrderValidator();
        orderService = new OrderService(realOrderRepo, realProductRepo, realValidator);
    }

    @Test
    void testAddOrder_MockEntity_SuccessfulIntegration() {
        Order mockOrder = mock(Order.class);
        OrderItem mockItem = mock(OrderItem.class);
        Product mockProduct = mock(Product.class);

        when(mockProduct.getId()).thenReturn(1);
        when(mockItem.getProduct()).thenReturn(mockProduct);
        when(mockItem.getQuantity()).thenReturn(3);

        when(mockOrder.getId()).thenReturn(5);
        when(mockOrder.getItems()).thenReturn(List.of(mockItem));
        when(mockOrder.getTotal()).thenReturn(15.0);

        orderService.addOrder(mockOrder);

        assertEquals(1, realOrderRepo.findAll().size());
        assertEquals(5, realOrderRepo.findOne(5).getId());
    }

    @Test
    void testAddOrder_MockEntity_FailsValidation() {
        Order mockInvalidOrder = mock(Order.class);

        when(mockInvalidOrder.getId()).thenReturn(0);
        when(mockInvalidOrder.getItems()).thenReturn(null);

        assertThrows(ValidationException.class, () -> {
            orderService.addOrder(mockInvalidOrder);
        });

        assertEquals(0, realOrderRepo.findAll().size());
    }
}