package mydrinkshop;

import drinkshop.domain.Order;
import drinkshop.domain.OrderItem;
import drinkshop.domain.Product;
import drinkshop.domain.CategorieBautura;
import drinkshop.domain.TipBautura;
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
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class IntegrationStep4Test {

    @TempDir
    Path tempDir;

    private FileOrderRepository realOrderRepo;
    private FileProductRepository realProductRepo;
    private OrderValidator realValidator;
    private OrderService orderService;

    @BeforeEach
    void setUp() throws IOException {
        Path tempProductFile = tempDir.resolve("test_products_full.txt");
        Files.createFile(tempProductFile);
        realProductRepo = new FileProductRepository(tempProductFile.toString());

        Path tempOrderFile = tempDir.resolve("test_orders_full.txt");
        Files.createFile(tempOrderFile);
        realOrderRepo = new FileOrderRepository(tempOrderFile.toString(), realProductRepo);

        realValidator = new OrderValidator();
        orderService = new OrderService(realOrderRepo, realProductRepo, realValidator);
    }

    @Test
    void testAddOrder_SuccessfulFullIntegration() {
        Product realProduct = new Product(1, "Valid Drink", 15.0, CategorieBautura.values()[0], TipBautura.values()[0]);
        realProductRepo.save(realProduct);

        OrderItem realItem = new OrderItem(realProduct, 2);

        List<OrderItem> items = new ArrayList<>();
        items.add(realItem);
        Order validOrder = new Order(10, items, 30.0);

        orderService.addOrder(validOrder);

        assertEquals(1, realOrderRepo.findAll().size());

        Order savedOrder = realOrderRepo.findOne(10);
        assertEquals(30.0, savedOrder.getTotal(), 0.001);
    }

    @Test
    void testAddOrder_FailsValidation_DoesNotReachRepository() {
        List<OrderItem> emptyItems = new ArrayList<>();
        Order invalidOrder = new Order(0, emptyItems, -5.0);

        ValidationException exception = assertThrows(ValidationException.class, () -> {
            orderService.addOrder(invalidOrder);
        });

        assertTrue(exception.getMessage().contains("ID comanda invalid!"));
        assertEquals(0, realOrderRepo.findAll().size());
    }
}