package com.finance.cli;

import com.finance.exception.FinanceException;
import com.finance.model.AppData;
import com.finance.model.User;
import com.finance.model.Wallet;
import com.finance.service.AuthService;
import com.finance.service.BudgetService;
import com.finance.service.FinanceService;
import com.finance.service.StatsService;
import com.finance.service.TransferService;
import com.finance.storage.JsonStorage;
import com.finance.storage.Storage;
import com.finance.util.Format;
import com.finance.util.Validators;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class ConsoleApp {

    private final Storage storage;
    private final Scanner scanner;
    private final AppData data;
    private final AuthService authService;
    private final StatsService statsService;
    private final FinanceService financeService;
    private final BudgetService budgetService;
    private final TransferService transferService;

    private User currentUser;
    private boolean running = true;

    public ConsoleApp(Storage storage) {
        this.storage = storage;
        this.scanner = new Scanner(System.in, "UTF-8");
        this.data = storage.load();
        this.authService = new AuthService(data);
        this.statsService = new StatsService();
        this.financeService = new FinanceService(statsService);
        this.budgetService = new BudgetService();
        this.transferService = new TransferService(data, financeService);
    }

    public void run() {
        System.out.println("=== Finance App ===");
        System.out.println("Команда 'help' покажет список команд");

        while (running) {
            System.out.print("> ");
            String line;
            try {
                if (!scanner.hasNextLine()) break;
                line = scanner.nextLine().trim();
            } catch (Exception e) {
                break;
            }
            if (line.isEmpty()) continue;

            String[] args = splitCommand(line);
            String cmd = args[0].toLowerCase();

            try {
                handle(cmd, args);
            } catch (FinanceException e) {
                System.out.println("Ошибка: " + e.getMessage());
            } catch (Exception e) {
                System.out.println("Что-то пошло не так: " + e.getMessage());
            }
        }

        save();
        System.out.println("Данные сохранены. До встречи!");
    }

    // сохраняем при выходе; вызывается и по команде exit, и в главном
    public void save() {
        try {
            storage.save(data);
        } catch (Exception e) {
            System.out.println("Не удалось сохранить: " + e.getMessage());
        }
    }

    private void handle(String cmd, String[] args) {
        switch (cmd) {
            case "help": printHelp(); break;
            case "register": cmdRegister(args); break;
            case "login": cmdLogin(args); break;
            case "logout": cmdLogout(); break;
            case "whoami": cmdWhoami(); break;

            case "add-income": cmdAddIncome(args); break;
            case "add-expense": cmdAddExpense(args); break;
            case "add-category": cmdAddCategory(args); break;
            case "list-categories": cmdListCategories(); break;

            case "set-budget": cmdSetBudget(args); break;
            case "remove-budget": cmdRemoveBudget(args); break;
            case "list-budgets": cmdListBudgets(); break;

            case "stats": cmdStats(); break;
            case "stats-category": cmdStatsCategory(args); break;
            case "stats-period": cmdStatsPeriod(args); break;

            case "transfer": cmdTransfer(args); break;
            case "export": cmdExport(args); break;
            case "import": cmdImport(args); break;

            case "exit":
            case "quit":
                running = false;
                break;

            default:
                System.out.println("Неизвестная команда: " + cmd + ". Напишите help");
        }
    }

    // ---------- АВТОРИЗАЦИЯ ----------

    private void cmdRegister(String[] a) {
        needArgs(a, 3, "register <login> <password>");
        authService.register(a[1], a[2]);
        save();
        System.out.println("Готово. Пользователь " + a[1] + " зарегистрирован");
    }

    private void cmdLogin(String[] a) {
        needArgs(a, 3, "login <login> <password>");
        currentUser = authService.login(a[1], a[2]);
        System.out.println("Вы вошли как " + currentUser.getLogin()
                + ". Баланс: " + Format.money(currentUser.getWallet().calculateBalance()));
    }

    private void cmdLogout() {
        if (currentUser == null) {
            System.out.println("Сначала войдите в аккаунт");
            return;
        }
        save();
        System.out.println("Вы вышли из аккаунта " + currentUser.getLogin());
        currentUser = null;
    }

    private void cmdWhoami() {
        if (currentUser == null) {
            System.out.println("Никто не авторизован");
        } else {
            System.out.println(currentUser.getLogin());
        }
    }

    // ---------- ОПЕРАЦИИ ----------

    private void cmdAddIncome(String[] a) {
        if (!loggedIn()) return;
        needArgs(a, 3, "add-income <категория> <сумма>");
        BigDecimal amount = Validators.parseAmount(a[2]);
        financeService.addIncome(currentUser.getWallet(), a[1], amount);
        save();
        System.out.println("Доход добавлен: " + a[1] + " — " + Format.money(amount));
    }

    private void cmdAddExpense(String[] a) {
        if (!loggedIn()) return;
        needArgs(a, 3, "add-expense <категория> <сумма>");
        BigDecimal amount = Validators.parseAmount(a[2]);
        List<String> warnings = financeService.addExpense(currentUser.getWallet(), a[1], amount);
        save();
        System.out.println("Расход добавлен: " + a[1] + " — " + Format.money(amount));
        for (String w : warnings) {
            System.out.println("! " + w);
        }
    }

    private void cmdAddCategory(String[] a) {
        if (!loggedIn()) return;
        needArgs(a, 2, "add-category <название>");
        currentUser.getWallet().addCategory(a[1]);
        save();
        System.out.println("Категория '" + a[1] + "' добавлена");
    }

    private void cmdListCategories() {
        if (!loggedIn()) return;
        Wallet w = currentUser.getWallet();
        if (w.getCategories().isEmpty()) {
            System.out.println("Категорий пока нет");
            return;
        }
        System.out.println("Категории:");
        for (String c : w.getCategories()) {
            System.out.println("  " + c);
        }
    }

    private void cmdSetBudget(String[] a) {
        if (!loggedIn()) return;
        needArgs(a, 3, "set-budget <категория> <сумма>");
        BigDecimal limit = Validators.parseAmount(a[2]);
        budgetService.setBudget(currentUser.getWallet(), a[1], limit);
        save();
        System.out.println("Бюджет на '" + a[1] + "' = " + Format.money(limit));
    }

    private void cmdRemoveBudget(String[] a) {
        if (!loggedIn()) return;
        needArgs(a, 2, "remove-budget <категория>");
        if (budgetService.removeBudget(currentUser.getWallet(), a[1])) {
            save();
            System.out.println("Бюджет на '" + a[1] + "' удалён");
        } else {
            System.out.println("Бюджета на '" + a[1] + "' не было");
        }
    }

    private void cmdListBudgets() {
        if (!loggedIn()) return;
        Wallet w = currentUser.getWallet();
        if (w.getBudgets().isEmpty()) {
            System.out.println("Бюджеты не установлены");
            return;
        }
        System.out.println("Бюджеты:");
        for (Map.Entry<String, BigDecimal> e : w.getBudgets().entrySet()) {
            System.out.println("  " + e.getKey() + ": " + Format.money(e.getValue()));
        }
    }

    // ---------- СТАТИСТИКА ----------

    private void cmdStats() {
        if (!loggedIn()) return;
        Wallet w = currentUser.getWallet();

        BigDecimal inc = statsService.totalIncome(w);
        BigDecimal exp = statsService.totalExpense(w);

        System.out.println("Общий доход: " + Format.money(inc));
        Map<String, BigDecimal> incCats = statsService.incomeByCategory(w);
        if (!incCats.isEmpty()) {
            System.out.println("Доходы по категориям:");
            for (Map.Entry<String, BigDecimal> e : incCats.entrySet()) {
                System.out.println("  " + e.getKey() + ": " + Format.money(e.getValue()));
            }
        }

        System.out.println("Общие расходы: " + Format.money(exp));
        Map<String, BigDecimal> expCats = statsService.expenseByCategory(w);
        if (!expCats.isEmpty()) {
            System.out.println("Расходы по категориям:");
            for (Map.Entry<String, BigDecimal> e : expCats.entrySet()) {
                System.out.println("  " + e.getKey() + ": " + Format.money(e.getValue()));
            }
        }

        if (!w.getBudgets().isEmpty()) {
            System.out.println("Бюджет по категориям:");
            for (Map.Entry<String, BigDecimal> e : w.getBudgets().entrySet()) {
                BigDecimal spent = statsService.expensesForCategory(w, e.getKey());
                BigDecimal left = e.getValue().subtract(spent);
                System.out.println("  " + e.getKey() + ": " + Format.money(e.getValue())
                        + ", Оставшийся бюджет: " + Format.money(left));
            }
        }

        System.out.println("Текущий баланс: " + Format.money(w.calculateBalance()));
    }

    private void cmdStatsCategory(String[] a) {
        if (!loggedIn()) return;
        if (a.length < 2) {
            System.out.println("Укажите хотя бы одну категорию: stats-category <кат1> [кат2 ...]");
            return;
        }
        Wallet w = currentUser.getWallet();
        List<String> found = new ArrayList<>();
        List<String> missing = new ArrayList<>();

        for (int i = 1; i < a.length; i++) {
            if (w.getCategories().contains(a[i])) {
                found.add(a[i]);
            } else {
                missing.add(a[i]);
            }
        }

        if (!missing.isEmpty()) {
            System.out.println("Не найдены категории: " + String.join(", ", missing));
        }

        if (found.isEmpty()) return;

        Map<String, BigDecimal> res = statsService.expensesForCategories(w, found);
        System.out.println("Расходы:");
        for (Map.Entry<String, BigDecimal> e : res.entrySet()) {
            BigDecimal budget = w.getBudgets().get(e.getKey());
            String extra = "";
            if (budget != null) {
                extra = " (бюджет " + Format.money(budget) + ", остаток "
                        + Format.money(budget.subtract(e.getValue())) + ")";
            }
            System.out.println("  " + e.getKey() + ": " + Format.money(e.getValue()) + extra);
        }
    }

    private void cmdStatsPeriod(String[] a) {
        if (!loggedIn()) return;
        needArgs(a, 3, "stats-period <YYYY-MM-DD> <YYYY-MM-DD>");
        LocalDate from = parseDate(a[1]);
        LocalDate to = parseDate(a[2]);
        if (from.isAfter(to)) {
            System.out.println("Начальная дата позже конечной");
            return;
        }

        Wallet w = currentUser.getWallet();
        Map<String, BigDecimal> inc = statsService.incomeByPeriod(w, from, to);
        Map<String, BigDecimal> exp = statsService.expenseByPeriod(w, from, to);

        BigDecimal sumInc = BigDecimal.ZERO;
        for (BigDecimal v : inc.values()) sumInc = sumInc.add(v);
        BigDecimal sumExp = BigDecimal.ZERO;
        for (BigDecimal v : exp.values()) sumExp = sumExp.add(v);

        System.out.println("Период: " + from + " — " + to);
        System.out.println("Доходы (" + Format.money(sumInc) + "):");
        for (Map.Entry<String, BigDecimal> e : inc.entrySet()) {
            System.out.println("  " + e.getKey() + ": " + Format.money(e.getValue()));
        }
        System.out.println("Расходы (" + Format.money(sumExp) + "):");
        for (Map.Entry<String, BigDecimal> e : exp.entrySet()) {
            System.out.println("  " + e.getKey() + ": " + Format.money(e.getValue()));
        }
        System.out.println("Итого: " + Format.money(sumInc.subtract(sumExp)));
    }

    // ---------- ПЕРЕВОДЫ И ЭКСПОРТ ----------

    private void cmdTransfer(String[] a) {
        if (!loggedIn()) return;
        needArgs(a, 3, "transfer <login> <сумма>");
        BigDecimal amount = Validators.parseAmount(a[2]);
        List<String> warnings = transferService.transfer(currentUser, a[1], amount);
        save();
        System.out.println("Переведено " + Format.money(amount) + " пользователю " + a[1]);
        for (String w : warnings) System.out.println("! " + w);
    }

    private void cmdExport(String[] a) {
        if (!loggedIn()) return;
        needArgs(a, 2, "export <файл>");
        AppData tmp = new AppData();
        tmp.getUsers().put(currentUser.getLogin(), currentUser);
        JsonStorage s = new JsonStorage(new File(a[1]));
        s.save(tmp);
        System.out.println("Сохранено в " + a[1]);
    }

    private void cmdImport(String[] a) {
        if (!loggedIn()) return;
        needArgs(a, 2, "import <файл>");
        JsonStorage s = new JsonStorage(new File(a[1]));
        AppData loaded = s.load();
        User u = loaded.getUsers().get(currentUser.getLogin());
        if (u == null) {
            System.out.println("В файле нет данных для " + currentUser.getLogin());
            return;
        }
        currentUser.setWallet(u.getWallet());
        save();
        System.out.println("Кошелёк загружен из " + a[1]);
    }

    // ---------- ВСПОМОГАТЕЛЬНОЕ ----------

    private boolean loggedIn() {
        if (currentUser == null) {
            System.out.println("Сначала авторизуйтесь: login <login> <password>");
            return false;
        }
        return true;
    }

    private void needArgs(String[] args, int min, String usage) {
        if (args.length < min) {
            throw new FinanceException("Использование: " + usage);
        }
    }

    private LocalDate parseDate(String s) {
        try {
            return LocalDate.parse(s);
        } catch (Exception e) {
            throw new FinanceException("Неверная дата '" + s + "', нужен формат YYYY-MM-DD");
        }
    }

    // разбиваем по пробелам, но учитываем кавычки (для категорий с пробелами)
    private String[] splitCommand(String line) {
        List<String> parts = new ArrayList<>();
        StringBuilder cur = new StringBuilder();
        boolean inQuotes = false;
        for (char c : line.toCharArray()) {
            if (c == '"') {
                inQuotes = !inQuotes;
            } else if (Character.isWhitespace(c) && !inQuotes) {
                if (cur.length() > 0) {
                    parts.add(cur.toString());
                    cur.setLength(0);
                }
            } else {
                cur.append(c);
            }
        }
        if (cur.length() > 0) parts.add(cur.toString());
        return parts.toArray(new String[0]);
    }

    private void printHelp() {
        System.out.println("Команды:");
        System.out.println("  register <login> <password> — регистрация");
        System.out.println("  login <login> <password> — вход");
        System.out.println("  logout — выход");
        System.out.println("  whoami — текущий пользователь");
        System.out.println();
        System.out.println("  add-income <категория> <сумма>");
        System.out.println("  add-expense <категория> <сумма>");
        System.out.println("  add-category <название>");
        System.out.println("  list-categories");
        System.out.println();
        System.out.println("  set-budget <категория> <сумма>");
        System.out.println("  remove-budget <категория>");
        System.out.println("  list-budgets");
        System.out.println();
        System.out.println("  stats");
        System.out.println("  stats-category <кат1> [кат2 ...]");
        System.out.println("  stats-period <YYYY-MM-DD> <YYYY-MM-DD>");
        System.out.println();
        System.out.println("  transfer <login> <сумма>");
        System.out.println("  export <файл> / import <файл>");
        System.out.println("  exit — выйти");
        System.out.println();
        System.out.println("Категории с пробелами берите в кавычки: add-expense \"Коммунальные услуги\" 500");
    }
}