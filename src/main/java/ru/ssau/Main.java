package ru.ssau;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in); Connection conn = MusicShop.connect()) {
            System.out.println("=== Музыкальный магазин ===");
            System.out.println("Здравствуйте! Выберите действие.\n");

            boolean running = true;
            while (running) {
                printMenu();

                Integer choice = readChoice(scanner);
                if (choice == null) {
                    continue;
                }

                running = handleChoice(choice, conn, scanner);
            }

        } catch (SQLException e) {
            System.out.println("Не удалось подключиться к БД: " + e.getMessage());
        }
    }

    private static void printMenu() {
        System.out.println("1 - Самая короткая композиция по альбомам");
        System.out.println("2 - Добавить исполнителя");
        System.out.println("3 - Редактировать исполнителя");
        System.out.println("4 - Удалить исполнителя");
        System.out.println("5 - Показать исполнителей");
        System.out.println("0 - Выход");
    }

    private static Integer readChoice(Scanner scanner) {
        System.out.print("Выберите команду: ");
        try {
            return Integer.parseInt(scanner.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Введите число - пункт меню.\n");
            return null;
        }
    }

    private static boolean handleChoice(int choice, Connection conn, Scanner scanner) {
        try {
            switch (choice) {
                case 1 -> MusicShop.printShortestTracks(conn);
                case 2 -> {
                    System.out.print("Имя исполнителя: ");
                    String name = scanner.nextLine().trim();
                    if (name.isEmpty()) {
                        System.out.println("Имя не может быть пустым!\n");
                    } else {
                        MusicShop.insertArtist(conn, name);
                    }
                }
                case 3 -> {
                    MusicShop.printArtists(conn);
                    System.out.print("ID исполнителя: ");
                    long id = Long.parseLong(scanner.nextLine().trim());
                    System.out.print("Новое имя: ");
                    String newName = scanner.nextLine().trim();
                    MusicShop.updateArtist(conn, id, newName);
                }
                case 4 -> {
                    MusicShop.printArtists(conn);
                    System.out.print("ID исполнителя: ");
                    long id = Long.parseLong(scanner.nextLine().trim());
                    MusicShop.deleteArtist(conn, id);
                }
                case 5 -> MusicShop.printArtists(conn);
                case 0 -> {
                    System.out.println("До свидания!");
                    return false;
                }
                default -> System.out.println("Нет такого пункта.\n");
            }
        } catch (SQLException e) {
            System.out.println("Ошибка БД: " + e.getMessage() + "\n");
        } catch (NumberFormatException e) {
            System.out.println("Некорректный ввод.\n");
        }
        return true;
    }
}