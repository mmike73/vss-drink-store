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
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class IntegrationStep2Test {

    @Mock
    private FileOrderRepository mockOrderRepo;

    @Mock
    private FileProductRepository mockProductRepo;

    private OrderValidator realValidator;
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        realValidator = new OrderValidator();
        orderService = new OrderService(mockOrderRepo, mockProductRepo, realValidator);
    }

    @Test
    void testAddOrder_ValidOrder_CallsRepository() {
        Product realProduct = new Product(1, "Apa", 5.0, CategorieBautura.values()[0], TipBautura.values()[0]);
        List<OrderItem> items = new ArrayList<>();
        items.add(new OrderItem(realProduct, 2));
        Order validOrder = new Order(1, items, 10.0);

        orderService.addOrder(validOrder);

        verify(mockOrderRepo, times(1)).save(validOrder);
    }

    @Test
    void testAddOrder_InvalidOrder_ThrowsExceptionAndDoesNotCallRepository() {
        Order invalidOrder = new Order(0, new ArrayList<>(), -5.0);

        assertThrows(ValidationException.class, () -> {
            orderService.addOrder(invalidOrder);
        });

        verify(mockOrderRepo, never()).save(any());
    }
}