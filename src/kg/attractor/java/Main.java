package kg.attractor.java;

import kg.attractor.java.homework.RestaurantOrders;
import kg.attractor.java.lesson.MovieCollection;

public class Main {

    public static void main(String[] args) {

        // ==============================
        // Код для занятия (НЕ ТРОГАЕМ)
        // ==============================
        var movieCollection = MovieCollection.readFromJson();

        System.out.println("=== ПРОВЕРКА TASK 2 + TASK 3 (BONUS) ===");

        RestaurantOrders ro = RestaurantOrders.read("orders_1000.json");
        // RestaurantOrders ro = RestaurantOrders.read("orders_10_000.json");

        System.out.println("\n--- TASK2: Уникальные клиенты (по имени) и их заказы ---");
        var grouped = ro.ordersGroupedByCustomerName();
        System.out.println("Уникальных клиентов (по имени): " + grouped.size());

        System.out.println("\n--- TASK2: Общая сумма заказов по каждому клиенту (пример 5 строк) ---");
        var totalsByName = ro.totalSumByCustomerName();
        totalsByName.entrySet().stream().limit(5)
                .forEach(e -> System.out.printf("%s -> %.2f%n", e.getKey(), e.getValue()));

        System.out.println("\n--- TASK2: Клиент с максимальной суммой ---");
        var maxC = ro.customerWithMaxTotal();
        if (maxC == null) {
            System.out.println("Нет данных");
        } else {
            System.out.printf("Максимум: %s | сумма=%.2f%n",
                    maxC.getFullName(),
                    totalsByName.getOrDefault(maxC.getFullName(), 0.0));
        }

        System.out.println("\n--- TASK2: Клиент с минимальной суммой ---");
        var minC = ro.customerWithMinTotal();
        if (minC == null) {
            System.out.println("Нет данных");
        } else {
            System.out.printf("Минимум: %s | сумма=%.2f%n",
                    minC.getFullName(),
                    totalsByName.getOrDefault(minC.getFullName(), 0.0));
        }


        System.out.println("\n--- TASK2: Пример 5 товаров и сколько продано ---");
        ro.itemsSoldByTotalAmount().entrySet().stream().limit(5)
                .forEach(e -> System.out.printf("%s (%s) -> %d шт.%n",
                        e.getKey().getName(),
                        e.getKey().getType(),
                        e.getValue()));

        String testItemName = ro.itemsSoldByTotalAmount().keySet().stream()
                .findFirst()
                .map(i -> i.getName())
                .orElse("Pizza");

        System.out.println("\n--- TASK3 (BONUS): Email клиентов, заказавших товар: " + testItemName + " ---");
        var emails = ro.emailsOfCustomersWhoOrderedItem(testItemName);
        System.out.println("Найдено email: " + emails.size());
        emails.stream().limit(20).forEach(System.out::println);

        System.out.println("\n=== ПРОВЕРКА ЗАВЕРШЕНА ===");
    }
}
