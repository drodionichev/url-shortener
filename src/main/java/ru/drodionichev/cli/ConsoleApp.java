package ru.drodionichev.cli;

import ru.drodionichev.model.ShortLink;
import ru.drodionichev.service.LinkService;

import java.util.Scanner;
import java.util.UUID;
import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import ru.drodionichev.model.ShortLink;

public class ConsoleApp {
    private final LinkService linkService = new LinkService();
    private final Scanner scanner = new Scanner(System.in);
    private UUID currentUserId;

    public void run() {
        System.out.println("Добро пожаловать в URL Shortener!");
        System.out.println("Введите help для просмотра команд.");

        linkService.startCleanup();

        try {
            while (true) {
                String command = readLine("> ");

                switch (command) {
                    case "help" -> help();
                    case "user" -> user();
                    case "create" -> create();
                    case "open" -> open();
                    case "update" -> update();
                    case "delete" -> delete();
                    case "info" -> info();

                    case "exit" -> {
                        System.out.println("До свидания!");
                        return;
                    }

                    default -> System.out.println(
                            "Неизвестная команда. Введите help."
                    );
                }
            }
        } finally {
            linkService.stopCleanup();
        }
    }

    private String readLine(String text) {
        System.out.print(text);
        return scanner.nextLine().trim();
    }

    private void help() {
        System.out.println("user - создать пользователя или войти по UUID");
        System.out.println("create - создать короткую ссылку");
        System.out.println("open - перейти по короткой ссылке");
        System.out.println("update - изменить лимит переходов");
        System.out.println("delete - удалить ссылку");
        System.out.println("info - информация о ссылке");
        System.out.println("help - список команд");
        System.out.println("exit - завершить программу");
    }

    private void user() {
        System.out.println("1. Создать нового пользователя");
        System.out.println("2. Войти по UUID");

        String choice = readLine("Выберите действие: ");

        switch (choice) {
            case "1" -> {
                currentUserId = UUID.randomUUID();
                System.out.println("Ваш UUID: " + currentUserId);
            }
            case "2" -> {
                String input = readLine("Введите UUID: ");

                try {
                    currentUserId = UUID.fromString(input);
                    System.out.println("Вы вошли под UUID: " + currentUserId);
                } catch (IllegalArgumentException e) {
                    System.out.println("Некорректный UUID");
                }
            }
            default -> System.out.println("Неизвестная команда");
        }
    }

    private void create() {
        if (currentUserId == null) {
            System.out.println("Сначала создайте пользователя командой user");
            return;
        }

        String originalUrl = readLine("Введите URL: ");
        String input = readLine("Введите лимит переходов: ");

        try {
            int maxClicks = Integer.parseInt(input);
            ShortLink link = linkService.createLink(originalUrl, currentUserId, maxClicks);
            System.out.println("Ваш короткий код: " + link.getShortCode());
        } catch (NumberFormatException e) {
            System.out.println("Лимит должен быть целым числом");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void open() {
        String shortCode = readLine("Введите короткий код: ");

        try {
            String originalUrl = linkService.resolveLink(shortCode);

            if (Desktop.isDesktopSupported()
                    && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(originalUrl));
                System.out.println("Открываем ссылку: " + originalUrl);
            } else {
                System.out.println("Браузер недоступен. URL: " + originalUrl);
            }

        } catch (IllegalArgumentException | IOException
                 | UnsupportedOperationException | SecurityException e) {
            System.out.println("Не удалось открыть ссылку: " + e.getMessage());
        }
    }

    private void update() {
        if (currentUserId == null) {
            System.out.println("Сначала выберите пользователя командой user");
            return;
        }

        String shortCode = readLine("Введите короткий код: ");
        String input = readLine("Новый лимит переходов: ");

        try {
            int maxClicks = Integer.parseInt(input);

            linkService.updateMaxClicks(shortCode, currentUserId, maxClicks);
            System.out.println("Лимит переходов обновлён");

        } catch (NumberFormatException e) {
            System.out.println("Лимит должен быть целым числом");
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void delete() {
        if (currentUserId == null) {
            System.out.println("Сначала выберите пользователя командой user");
            return;
        }

        String shortCode = readLine("Введите короткий код: ");

        try {
            linkService.deleteLink(shortCode, currentUserId);
            System.out.println("Ссылка удалена");

        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage());
        }
    }

    private void info() {
        String shortCode = readLine("Введите короткий код: ");

        ShortLink link = linkService.getLink(shortCode);

        if (link == null) {
            System.out.println("Ссылка не найдена");
            return;
        }

        System.out.println("Исходный URL: " + link.getOriginalUrl());
        System.out.println("Короткий код: " + link.getShortCode());
        System.out.println("Владелец: " + link.getOwnerId());
        System.out.println("Переходов: " + link.getClickCount());
        System.out.println("Лимит: " + link.getMaxClicks());
        System.out.println("Истекает: " + link.getExpiresAt());
        System.out.println("Срок истёк: " + link.isExpired());
        System.out.println("Лимит исчерпан: " + link.isLimitReached());
    }
}
