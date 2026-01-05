package kg.attractor.java;

import kg.attractor.java.homework.RestaurantOrders;
import kg.attractor.java.lesson.MovieCollection;

public class Main {

    public static void main(String[] args) {

        // ==============================
        // Код для занятия (НЕ ТРОГАЕМ)
        // ==============================
        var movieCollection = MovieCollection.readFromJson();

        // ==============================
        // Проверка домашнего задания
        // ==============================
        System.out.println("=== ПРОВЕРКА ДОМАШНЕГО ЗАДАНИЯ: ЗАКАЗЫ РЕСТОРАНА ===");

        // выберите любой файл
        RestaurantOrders ro = RestaurantOrders.read("orders_100.json");
        // RestaurantOrders ro = RestaurantOrders.read("orders_1000.json");
        // RestaurantOrders ro = RestaurantOrders.read("orders_10_000.json");

        System.out.println("\n--- Общая сумма всех заказов ---");
        System.out.println(ro.totalOrdersSum());

        System.out.println("\n--- Топ-3 заказа по сумме ---");
        ro.topNOrders(3).forEach(o ->
                System.out.printf("Сумма заказа: %.2f%n", o.getTotal())
        );

        System.out.println("\n--- Три заказа с наименьшей суммой ---");
        ro.bottomNOrders(3).forEach(o ->
                System.out.printf("Сумма заказа: %.2f%n", o.getTotal())
        );

        System.out.println("\n--- Количество заказов с доставкой на дом ---");
        System.out.println(ro.homeDeliveryOrders().size());

        System.out.println("\n--- Самый и наименее прибыльный заказ с доставкой на дом ---");
        ro.mostAndLeastProfitableHomeDelivery().forEach(o ->
                System.out.printf("Сумма заказа: %.2f%n", o.getTotal())
        );

        System.out.println("\n--- Заказы с суммой от 100 до 300 ---");
        ro.ordersBetween(100, 300).forEach(o ->
                System.out.printf("Сумма заказа: %.2f%n", o.getTotal())
        );

        System.out.println("\n--- Уникальные email клиентов (отсортированные) ---");
        ro.sortedUniqueCustomerEmails().forEach(System.out::println);

        System.out.println("\n=== ПРОВЕРКА ЗАВЕРШЕНА ===");
    }
}
