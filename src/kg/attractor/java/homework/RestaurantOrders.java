package kg.attractor.java.homework;

import com.google.gson.Gson;

import kg.attractor.java.homework.domain.Customer;
import kg.attractor.java.homework.domain.Item;
import kg.attractor.java.homework.domain.Order;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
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

    /**
     * Уникальные email клиентов (отсортированные)
     * ВАЖНО: без sorted() / sort()
     */
    public List<String> sortedUniqueCustomerEmails() {
        Set<String> emails = new TreeSet<>();
        for (Order o : orders) {
            emails.add(o.getCustomer().getEmail());
        }
        return new ArrayList<>(emails);
    }

    /**
     * Алиас (если в Main или в проверке используется другое имя)
     */
    public List<String> sortedUniqueEmails() {
        return sortedUniqueCustomerEmails();
    }

    // ---------------------------------------------------------------------
    // --------------------------- TASK 2 ----------------------------------
    // ---------------------------------------------------------------------

    /**
     * (Task2) Заказы, сгруппированные по имени заказчика.
     * Важно: один клиент может иметь разные email, но одинаковое имя => это один клиент.
     */
    public Map<String, List<Order>> ordersGroupedByCustomerName() {
        return orders.stream()
                .collect(Collectors.groupingBy(o -> o.getCustomer().getFullName()));
    }

    /**
     * (Task2) Общая сумма заказов для каждого уникального заказчика (по имени).
     */
    public Map<String, Double> totalSumByCustomerName() {
        return orders.stream()
                .collect(Collectors.groupingBy(
                        o -> o.getCustomer().getFullName(),
                        Collectors.summingDouble(Order::getTotal)
                ));
    }

    /**
     * (Task2) Клиент (по имени) с максимальной суммой всех заказов.
     * Возвращаем объект Customer из первого найденного заказа этого имени.
     */
    public Customer customerWithMaxTotal() {
        Map<String, Double> totals = totalSumByCustomerName();

        String bestName = null;
        double bestTotal = Double.NEGATIVE_INFINITY;

        for (var e : totals.entrySet()) {
            if (bestName == null || e.getValue() > bestTotal) {
                bestName = e.getKey();
                bestTotal = e.getValue();
            }
        }

        if (bestName == null) return null;

        final String name = bestName;
        return orders.stream()
                .map(Order::getCustomer)
                .filter(c -> c.getFullName().equals(name))
                .findFirst()
                .orElse(null);
    }

    /**
     * (Task2) Клиент (по имени) с минимальной суммой всех заказов.
     */
    public Customer customerWithMinTotal() {
        Map<String, Double> totals = totalSumByCustomerName();

        String worstName = null;
        double worstTotal = Double.POSITIVE_INFINITY;

        for (var e : totals.entrySet()) {
            if (worstName == null || e.getValue() < worstTotal) {
                worstName = e.getKey();
                worstTotal = e.getValue();
            }
        }

        if (worstName == null) return null;

        final String name = worstName;
        return orders.stream()
                .map(Order::getCustomer)
                .filter(c -> c.getFullName().equals(name))
                .findFirst()
                .orElse(null);
    }

    /**
     * (Task2) Сколько было продано каких товаров (группировка товаров по суммарному количеству).
     * Ключ: Item (equals/hashCode не учитывают amount) => удобно для группировки.
     * Значение: суммарное количество по всем заказам.
     */
    public Map<Item, Integer> itemsSoldByTotalAmount() {
        return orders.stream()
                .flatMap(o -> o.getItems().stream())
                .collect(Collectors.groupingBy(
                        item -> item,
                        Collectors.summingInt(Item::getAmount)
                ));
    }
}
