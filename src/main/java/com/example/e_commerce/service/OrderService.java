package com.example.e_commerce.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.e_commerce.dto.OrderRequest;
import com.example.e_commerce.dto.OrderResponse;
import com.example.e_commerce.exception.ResourceNotFoundException;
import com.example.e_commerce.model.Order;
import com.example.e_commerce.model.OrderItem;
import com.example.e_commerce.model.Product;
import com.example.e_commerce.model.User;
import com.example.e_commerce.repository.OrderRepository;
import com.example.e_commerce.repository.ProductRepository;
import com.example.e_commerce.repository.UserRepository;
//@service is like telling springboot that this is service layer
@Service
public class OrderService {
        //as usual DI by constructor injection
        private final OrderRepository orderRepository;
        private final UserRepository userRepository;
        private final ProductRepository productRepository;

        public OrderService(OrderRepository orderRepository, UserRepository userRepository,
                        ProductRepository productRepository) {
                this.orderRepository = orderRepository;
                this.userRepository = userRepository;
                this.productRepository = productRepository;
        }

        //transaction ensures if any of following fails it roll back
        @Transactional
        //creating order here 
        public OrderResponse createOrder(OrderRequest orderRequest) {
                //obviously we use usererpository here to use the findById
                User user = userRepository.findById(orderRequest.getUserId())
                                .orElseThrow(  //throwing an error if there is no user with element id
                                                () -> new ResourceNotFoundException(
                                                                "User not found with id: " + orderRequest.getUserId()));
                //creating order object from Order class and setting  up the user
                Order order = new Order();
                order.setUser(user);
                order.setOrderDate(LocalDateTime.now());
                order.setStatus("PENDING");

                BigDecimal totalAmount = BigDecimal.ZERO;
                //used for each loop 
                for (OrderRequest.OrderItemRequest itemRequest : orderRequest.getItems()) {
                        //getting product by id 
                        Product product = productRepository.findById(itemRequest.getProductId())
                                        .orElseThrow(() -> new ResourceNotFoundException(
                                                        "Product not found with id: " + itemRequest.getProductId()));
                        //setting up the orderitem 
                        OrderItem orderItem = new OrderItem();
                        orderItem.setProduct(product);
                        orderItem.setQuantity(itemRequest.getQuantity());
                        orderItem.setPrice(product.getPrice()); 

                        order.addOrderItem(orderItem);
                        //caluculating the total amount according to the number of the products
                        BigDecimal itemTotal = product.getPrice()
                                        .multiply(BigDecimal.valueOf(itemRequest.getQuantity()));
                        totalAmount = totalAmount.add(itemTotal);
                }
                //setting the total amount
                order.setTotalAmount(totalAmount);
                //asnd saving the order
                Order savedOrder = orderRepository.save(order);
                //saving savedOrder to mapToResponse
                return mapToResponse(savedOrder);
        }
        //easy returning all the users
        public List<OrderResponse> getAllOrders() {
                return orderRepository.findAll().stream()
                                .map(this::mapToResponse)
                                .collect(Collectors.toList());
        }
        //returing the order with 
        public List<OrderResponse> getOrdersByUserId(Long userId) {
                return orderRepository.findByUserId(userId).stream()
                                .map(this::mapToResponse)
                                .collect(Collectors.toList());
        }
        // saing the orderitems to the mapToResponse 
        private OrderResponse mapToResponse(Order order) {
                List<OrderResponse.OrderItemResponse> itemResponses = order.getOrderItems().stream()
                                .map(item -> new OrderResponse.OrderItemResponse(
                                                item.getProduct().getId(),
                                                item.getProduct().getName(),
                                                item.getQuantity(),
                                                item.getPrice()))
                                .collect(Collectors.toList());

                return new OrderResponse(
                                order.getId(),
                                order.getUser().getId(),
                                order.getOrderDate(),
                                order.getTotalAmount(),
                                order.getStatus(),
                                itemResponses);
        }
}
