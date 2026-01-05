package kg.attractor.java.homework;

import com.google.gson.Gson;
import kg.attractor.java.homework.domain.Order;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

public class RestaurantOrders {
    // Этот блок кода менять нельзя! НАЧАЛО!
    private List<Order> orders;

    private RestaurantOrders(String fileName) {
        var filePath = Path.of("data", fileName);
        Gson gson = new Gson();
        try {
            orders = List.of(gson.fromJson(Files.readString(filePath), Order[].class));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static RestaurantOrders read(String fileName) {
        var ro = new RestaurantOrders(fileName);
        ro.getOrders().forEach(Order::calculateTotal);
        return ro;
    }

    public List<Order> getOrders() {
        return orders;
    }
    // Этот блок кода менять нельзя! КОНЕЦ!

    //----------------------------------------------------------------------

    /**
     * Печать всех заказов
     */
    public void printOrders() {
        orders.forEach(o -> System.out.printf(
                "%s | %s | home=%s | total=%.2f%n",
                o.getCustomer().getFullName(),
                o.getCustomer().getEmail(),
                o.isHomeDelivery(),
                o.getTotal()
        ));
    }

    /**
     * N заказов с наибольшей суммой
     */
    public List<Order> topNOrders(int n) {
        return orders.stream()
                .sorted(Comparator.comparingDouble(Order::getTotal).reversed())
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * N заказов с наименьшей суммой
     */
    public List<Order> bottomNOrders(int n) {
        return orders.stream()
                .sorted(Comparator.comparingDouble(Order::getTotal))
                .limit(n)
                .collect(Collectors.toList());
    }

    /**
     * Все заказы с доставкой на дом
     */
    public List<Order> homeDeliveryOrders() {
        return orders.stream()
                .filter(Order::isHomeDelivery)
                .collect(Collectors.toList());
    }

    /**
     * Самый и наименее прибыльный заказ НА ДОМ
     * БЕЗ сортировки
     */
    public List<Order> mostAndLeastProfitableHomeDelivery() {
        Order max = null;
        Order min = null;

        for (Order o : orders) {
            if (!o.isHomeDelivery()) continue;

            if (max == null || o.getTotal() > max.getTotal()) max = o;
            if (min == null || o.getTotal() < min.getTotal()) min = o;
        }

        if (max == null) return List.of();
        return List.of(max, min);
    }

    /**
     * Заказы в диапазоне сумм
     */
    public List<Order> ordersBetween(double minOrderTotal, double maxOrderTotal) {
        return orders.stream()
                .filter(o -> o.getTotal() > minOrderTotal && o.getTotal() < maxOrderTotal)
                .collect(Collectors.toList());
    }

    /**
     * Общая сумма всех заказов
     */
    public double totalOrdersSum() {
        return orders.stream()
                .mapToDouble(Order::getTotal)
                .sum();
    }

    public List<String> sortedUniqueCustomerEmails() {
        Set<String> emails = new TreeSet<>();
        for (Order o : orders) {
            emails.add(o.getCustomer().getEmail());
        }
        return new ArrayList<>(emails);
    }

    // Алиас, если в Main используешь другое имя
    public List<String> sortedUniqueEmails() {
        return sortedUniqueCustomerEmails();
    }

}