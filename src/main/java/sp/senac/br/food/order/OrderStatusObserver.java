package sp.senac.br.food.order;

public interface OrderStatusObserver {
    public default void update(Order order){

    }
}
