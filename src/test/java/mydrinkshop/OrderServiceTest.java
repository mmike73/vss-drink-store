package mydrinkshop;

import drinkshop.domain.Order;
import drinkshop.domain.OrderItem;
import drinkshop.domain.Product;
import drinkshop.repository.Repository;
import drinkshop.service.OrderService;
import drinkshop.service.validator.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

// TOP-DOWN approach because first the service is tested and the other components are added to the instance of the service

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private Repository<Integer, Order> orderRepo;

    @Mock
    private Repository<Integer, Product> productRepo;

    @Mock
    private Validator<Order> orderValidator;

    @InjectMocks
    private OrderService orderService;

    @BeforeEach
    void setUp() {
        orderService = new OrderService(orderRepo, productRepo, orderValidator);
    }

    @Test
    void testAddOrder() {
        Order mockOrder = mock(Order.class);

        orderService.addOrder(mockOrder);

        verify(orderRepo, times(1)).save(mockOrder);
    }

    @Test
    void testComputeTotal() {
        int mockProductId = 1;
        int mockQuantity = 2;
        double mockPrice = 15.5;

        Order mockOrder = mock(Order.class);
        OrderItem mockOrderItem = mock(OrderItem.class);
        Product mockProductInItem = mock(Product.class);
        Product mockProductFromRepo = mock(Product.class);

        when(mockOrder.getItems()).thenReturn(Collections.singletonList(mockOrderItem));
        when(mockOrderItem.getProduct()).thenReturn(mockProductInItem);
        when(mockOrderItem.getQuantity()).thenReturn(mockQuantity);
        when(mockProductInItem.getId()).thenReturn(mockProductId);

        when(productRepo.findOne(mockProductId)).thenReturn(mockProductFromRepo);

        when(mockProductFromRepo.getPret()).thenReturn(mockPrice);

        double actualTotal = orderService.computeTotal(mockOrder);

        assertEquals(31.0, actualTotal, 0.001, "The total computations hould be quantity * price.");

        verify(productRepo, times(1)).findOne(mockProductId);

        verify(mockOrder, times(1)).getItems();
    }
}