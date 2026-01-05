package kg.attractor.java;

import kg.attractor.java.homework.RestaurantOrders;
import kg.attractor.java.lesson.MovieCollection;


public class Main {

    public static void main(String[] args) {

        var movieCollection = MovieCollection.readFromJson();

        System.out.println("=== ПРОВЕРКА TASK 2: ГРУППИРОВКИ И АГРЕГАЦИИ ===");

        RestaurantOrders ro = RestaurantOrders.read("orders_1000.json");

        System.out.println("\n--- 1) Уникальные заказчики (по имени) и их заказы ---");
        var grouped = ro.ordersGroupedByCustomerName();
        System.out.println("Количество уникальных заказчиков (по имени): " + grouped.size());

        grouped.entrySet().stream().limit(3).forEach(e -> {
            String name = e.getKey();
            var orders = e.getValue();
            System.out.println("\nКлиент: " + name + " | Кол-во заказов: " + orders.size());
            orders.stream().limit(3).forEach(o ->
                    System.out.printf("  total=%.2f | доставка=%s | email=%s%n",
                            o.getTotal(),
                            o.isHomeDelivery(),
                            o.getCustomer().getEmail())
            );
        });

        System.out.println("\n--- 2) Общая сумма заказов по каждому клиенту (по имени) ---");
        var totalsByName = ro.totalSumByCustomerName();
        System.out.println("Пример (первые 5):");
        totalsByName.entrySet().stream()
                .limit(5)
                .forEach(e -> System.out.printf("%s -> %.2f%n", e.getKey(), e.getValue()));

        System.out.println("\n--- 3) Клиент с максимальной суммой всех заказов ---");
        var maxCustomer = ro.customerWithMaxTotal();
        if (maxCustomer == null) {
            System.out.println("Нет данных");
        } else {
            double sum = totalsByName.getOrDefault(maxCustomer.getFullName(), 0.0);
            System.out.printf("Максимум: %s | сумма=%.2f%n", maxCustomer.getFullName(), sum);
        }

        System.out.println("\n--- 4) Клиент с минимальной суммой всех заказов ---");
        var minCustomer = ro.customerWithMinTotal();
        if (minCustomer == null) {
            System.out.println("Нет данных");
        } else {
            double sum = totalsByName.getOrDefault(minCustomer.getFullName(), 0.0);
            System.out.printf("Минимум: %s | сумма=%.2f%n", minCustomer.getFullName(), sum);
        }

        System.out.println("\n--- 5) Сколько продано каких товаров (топ-10 по количеству) ---");
        var itemsSold = ro.itemsSoldByTotalAmount();
        itemsSold.entrySet().stream()
                .sorted((a, b) -> Integer.compare(b.getValue(), a.getValue()))
                .limit(10)
                .forEach(e -> System.out.printf("%s (%s) -> %d шт.%n",
                        e.getKey().getName(),
                        e.getKey().getType(),
                        e.getValue()
                ));
    }
}
