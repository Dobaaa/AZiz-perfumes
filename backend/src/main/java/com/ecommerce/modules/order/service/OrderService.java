package com.ecommerce.modules.order.service;

import com.ecommerce.modules.auth.entity.User;
import com.ecommerce.modules.order.dto.CreateOrderRequest;
import com.ecommerce.modules.order.dto.OrderDTO;
import com.ecommerce.modules.order.dto.UpdateOrderStatusRequest;
import com.ecommerce.modules.order.entity.Address;
import com.ecommerce.modules.order.entity.Order;
import com.ecommerce.modules.order.entity.OrderItem;
import com.ecommerce.modules.order.entity.OrderStatus;
import com.ecommerce.modules.order.entity.PaymentStatus;
import com.ecommerce.modules.order.repository.AddressRepository;
import com.ecommerce.modules.order.repository.OrderRepository;
import com.ecommerce.modules.product.entity.Product;
import com.ecommerce.modules.product.repository.ProductRepository;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class OrderService {
    private final OrderRepository orderRepository;
    private final AddressRepository addressRepository;
    private final ProductRepository productRepository;

    public OrderService(
            OrderRepository orderRepository,
            AddressRepository addressRepository,
            ProductRepository productRepository
    ) {
        this.orderRepository = orderRepository;
        this.addressRepository = addressRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public OrderDTO createOrder(User user, CreateOrderRequest request) {
        List<UUID> productIds = request.items().stream().map(CreateOrderRequest.OrderItemInput::productId).distinct().toList();
        List<Product> lockedProducts = productRepository.findAllByIdInForUpdate(productIds);
        if (lockedProducts.size() != productIds.size()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "أحد المنتجات غير موجود");
        }

        Map<UUID, Product> productMap = lockedProducts.stream()
                .collect(Collectors.toMap(Product::getId, Function.identity()));

        BigDecimal total = BigDecimal.ZERO;
        Order order = new Order();
        order.setUser(user);
        order.setOrderNumber("ORD-" + System.currentTimeMillis());
        order.setStatus(OrderStatus.PENDING);
        order.setPaymentStatus(PaymentStatus.PENDING);
        order.setPaymentMethod(request.paymentMethod());
        order.setNotes(request.notes());

        Address address = new Address();
        address.setUser(user);
        address.setFullName(request.fullName());
        address.setPhone(request.phone());
        address.setGovernorate(request.governorate());
        address.setCity(request.city());
        address.setStreet(request.street());
        address.setIsDefault(false);
        addressRepository.save(address);
        order.setShippingAddress(address);

        for (CreateOrderRequest.OrderItemInput item : request.items()) {
            Product product = productMap.get(item.productId());
            if (!Boolean.TRUE.equals(product.getActive())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "المنتج غير متاح حاليًا");
            }
            if (product.getStockQuantity() < item.quantity()) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "المخزون غير كاف للمنتج: " + product.getNameAr());
            }

            BigDecimal unitPrice = product.getSalePrice() != null ? product.getSalePrice() : product.getPrice();
            BigDecimal lineTotal = unitPrice.multiply(BigDecimal.valueOf(item.quantity()));
            total = total.add(lineTotal);

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setProduct(product);
            orderItem.setQuantity(item.quantity());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setTotalPrice(lineTotal);
            order.getItems().add(orderItem);
        }

        order.setTotalAmount(total);
        return toDto(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public Page<OrderDTO> getMyOrders(User user, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return orderRepository.findByUserId(user.getId(), pageable).map(this::toDto);
    }

    @Transactional(readOnly = true)
    public OrderDTO getMyOrderById(User user, UUID orderId) {
        Order order = orderRepository.findByIdAndUserId(orderId, user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "الطلب غير موجود"));
        return toDto(order);
    }

    @Transactional(readOnly = true)
    public OrderDTO getOrderByIdForAdmin(UUID orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "الطلب غير موجود"));
        return toDto(order);
    }

    @Transactional(readOnly = true)
    public Page<OrderDTO> getAllOrders(OrderStatus status, OffsetDateTime fromDate, OffsetDateTime toDate, int page, int size) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return orderRepository.findAdminOrders(status, fromDate, toDate, pageable).map(this::toDto);
    }

    @Transactional
    public OrderDTO updateStatus(UUID orderId, UpdateOrderStatusRequest request) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "الطلب غير موجود"));
        order.setStatus(request.status());
        return toDto(orderRepository.save(order));
    }

    @Transactional(readOnly = true)
    public Order getOrderForUser(UUID orderId, UUID userId) {
        return orderRepository.findByIdAndUserId(orderId, userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "الطلب غير موجود"));
    }

    @Transactional
    public void markPaymentResult(String paymobOrderId, boolean success) {
        Order order = orderRepository.findByPaymobOrderId(paymobOrderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "الطلب غير موجود"));

        if (success) {
            order.setPaymentStatus(PaymentStatus.PAID);
            order.setStatus(OrderStatus.CONFIRMED);
            for (OrderItem item : order.getItems()) {
                Product product = productRepository.findAllByIdInForUpdate(List.of(item.getProduct().getId())).getFirst();
                int newQty = product.getStockQuantity() - item.getQuantity();
                if (newQty < 0) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "المخزون أصبح غير كاف أثناء تأكيد الدفع");
                }
                product.setStockQuantity(newQty);
            }
        } else {
            order.setPaymentStatus(PaymentStatus.FAILED);
        }
        orderRepository.save(order);
    }

    @Transactional
    public void savePaymobRefs(UUID orderId, String paymobOrderId, String paymentKey) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "الطلب غير موجود"));
        order.setPaymobOrderId(paymobOrderId);
        order.setPaymentKey(paymentKey);
        orderRepository.save(order);
    }

    private OrderDTO toDto(Order order) {
        List<OrderDTO.OrderItemDTO> itemDTOS = order.getItems().stream()
                .map(item -> new OrderDTO.OrderItemDTO(
                        item.getProduct().getId(),
                        item.getProduct().getNameAr(),
                        item.getQuantity(),
                        item.getUnitPrice(),
                        item.getTotalPrice()
                ))
                .toList();

        OrderDTO.AddressDTO addressDTO = order.getShippingAddress() == null
                ? null
                : new OrderDTO.AddressDTO(
                        order.getShippingAddress().getFullName(),
                        order.getShippingAddress().getPhone(),
                        order.getShippingAddress().getGovernorate(),
                        order.getShippingAddress().getCity(),
                        order.getShippingAddress().getStreet()
                );

        return new OrderDTO(
                order.getId(),
                order.getOrderNumber(),
                order.getUser().getId(),
                order.getUser().getName(),
                order.getStatus(),
                order.getTotalAmount(),
                order.getPaymentStatus(),
                order.getPaymentMethod(),
                order.getPaymobOrderId(),
                addressDTO,
                order.getNotes(),
                itemDTOS,
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }
}
