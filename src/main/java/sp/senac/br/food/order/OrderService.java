package sp.senac.br.food.order;

import org.springframework.stereotype.Service;
import sp.senac.br.food.observer.DeliveryListener;
import sp.senac.br.food.observer.KitchenListener;
import sp.senac.br.food.views.HomeView;

import java.util.ArrayList;
import java.util.List;

@Service
public class OrderService {

    private HomeView view;
    private final OrderRepository orderRepository;

    List<OrderStatusObserver> listeners = new ArrayList<>();

    public void notificaListeners(Order order){
        for (int i = 0; i < listeners.size(); i++) {
            listeners.get(i).update(order);
        }
    }

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public Order createOrder(String product) {
        var order = Order.builder()
                .id(null)
                .product(product)
                .status(OrderStatus.PENDING)
                .build();
        return orderRepository.save(order);
    }

    public List<Order> getAllOrders() {
        return orderRepository.findAll();
    }

    public void advanceOrderStatus(Order order) {
        var status = switch (order.getStatus()) {
            case PENDING -> OrderStatus.PREPARING;
            case PREPARING ->  OrderStatus.IN_TRANSIT;
            case IN_TRANSIT, DELIVERED -> OrderStatus.DELIVERED;
        };
        order.setStatus(status);
        orderRepository.save(order);
        notificaListeners(order);
    }


    public void setView(HomeView view) {
        this.view = view;
        KitchenListener kitchenListener = new KitchenListener(view);
        listeners.add(kitchenListener);
        DeliveryListener deliveryListener = new DeliveryListener(view);
        listeners.add(deliveryListener);
    }
}
