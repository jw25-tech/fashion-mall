package com.fashion.mall.entity;

import com.fashion.mall.constant.ProductStatus;
import com.fashion.mall.repository.MemberRepository;
import com.fashion.mall.repository.OrderProductRepository;
import com.fashion.mall.repository.OrderRepository;
import com.fashion.mall.repository.ProductRepository;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityNotFoundException;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
@TestPropertySource(locations = "classpath:application-test.properties")
@Transactional
public class OrderTest {
    @Autowired
    OrderRepository orderRepository;

    @Autowired
    ProductRepository productRepository;

    @Autowired
    MemberRepository memberRepository;

    @Autowired
    OrderProductRepository orderProductRepository;

    @PersistenceContext
    EntityManager em;

    public Product createProduct(){
        Product product = new Product();
        product.setProductName("테스트 상품");
        product.setPrice(10000);
        product.setDescription("상세설명");
        product.setProductStatus(ProductStatus.SELL);
        product.setQuantity(100);
        product.setRegTime(LocalDateTime.now());
        product.setUpdateTime(LocalDateTime.now());
        return product;
    }

    @Test
    @DisplayName("영속성 전이 테스트")
    public void cascadeTest(){

        Order order = new Order();

        for(int i=0;i<3;i++){
            Product product = this.createProduct();
            productRepository.save(product);
            OrderProduct orderProduct = new OrderProduct();
            orderProduct.setProduct(product);
            orderProduct.setCount(10);
            orderProduct.setOrderPrice(1000);
            orderProduct.setOrder(order);
            order.getOrderProducts().add(orderProduct);
        }

        orderRepository.saveAndFlush(order);
        em.clear();

        Order savedOrder = orderRepository.findById(order.getId()).orElseThrow(EntityNotFoundException::new);
        assertEquals(3, savedOrder.getOrderProducts().size());
    }

    public Order createOrder(){
        Order order = new Order();

        for(int i=0;i<3;i++){
            Product product = this.createProduct();
            productRepository.save(product);
            OrderProduct orderProduct = new OrderProduct();
            orderProduct.setProduct(product);
            orderProduct.setCount(10);
            orderProduct.setOrderPrice(1000);
            orderProduct.setOrder(order);
            order.getOrderProducts().add(orderProduct);
        }

        Member member = new Member();
        memberRepository.save(member);

        order.setMember(member);
        orderRepository.save(order);
        return order;
    }

    public void orphanRemovalTest(){
        Order order = this.createOrder();
        order.getOrderProducts().remove(0);
        em.flush();
    }

    @Test
    @DisplayName("지연 로딩 테스트")
    public void lazyLoadingTest() {
        Order order = this.createOrder();
        Long orderProductId = order.getOrderProducts().get(0).getId();
        em.flush();
        em.clear();

        OrderProduct orderProduct = orderProductRepository.findById(orderProductId).orElseThrow(EntityNotFoundException::new);
        System.out.println("Order class : " + orderProduct.getOrder().getClass());
        System.out.println("===========================");
        orderProduct.getOrder().getOrderDate();
        System.out.println("===========================");
    }
}
