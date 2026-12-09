package ru.furniture.store.order;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

import ru.furniture.store.model.Product;
import ru.furniture.store.pricing.Money;
import ru.furniture.store.pricing.PricedLine;
import ru.furniture.store.reservation.Reservation;
import ru.furniture.store.reservation.ReservationResult;
import ru.furniture.store.reservation.Shortage;

/** Вывод результатов в консоль: таблицы шагов процесса и бланк заказа. */
public final class OrderFormPrinter {
    public static final int WIDTH = 78;
    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy");

    public String header(String title) {
        String line = "=".repeat(WIDTH);
        int pad = Math.max(0, (WIDTH - title.length()) / 2);
        return "\n" + line + "\n" + " ".repeat(pad) + title + "\n" + line;
    }

    private static String cut(String s, int n) {
        return s.length() > n ? s.substring(0, n) : s;
    }

    public String selection(List<Product> products) {
        StringBuilder sb = new StringBuilder(String.format("%-8s %-34s %-16s %12s",
            "Артикул", "Наименование", "Габариты, мм", "Цена, руб."));
        for (Product p : products) {
            sb.append('\n').append(String.format("%-8s %-34s %-16s %12s", p.getArticle(),
                cut(p.getName(), 34), p.getDimensions(), Money.format(p.getPrice())));
        }
        if (products.isEmpty()) {
            sb.append("\nПодходящих товаров не найдено");
        }
        return sb.toString();
    }

    public String reservations(ReservationResult r) {
        StringBuilder sb = new StringBuilder(String.format("%-8s %-10s %6s  %-10s",
            "Артикул", "Источник", "Кол-во", "Готовность"));
        for (Reservation x : r.reservations()) {
            sb.append('\n').append(String.format("%-8s %-10s %6d  %s", x.article(),
                x.warehouseCode(), x.quantity(), DATE.format(x.readyDate())));
        }
        for (Shortage s : r.shortages()) {
            sb.append('\n').append(String.format("%-8s %-10s %6d  %s", s.article(),
                s.supplierCode() + "*", s.quantity(), DATE.format(s.readyDate())));
        }
        if (!r.shortages().isEmpty()) {
            sb.append("\n* нет на складах — позиция включается в заявку поставщику");
        }
        return sb.toString();
    }

    /** Заявки поставщикам: «SUP-4: CH-501 — 1 шт.». */
    public String supplierRequests(Map<String, List<Shortage>> requests) {
        if (requests.isEmpty()) {
            return "Заявки поставщикам: нет";
        }
        StringBuilder sb = new StringBuilder("Заявки поставщикам:");
        requests.forEach((supplier, items) -> {
            sb.append(' ').append(supplier).append(':');
            items.forEach(i -> sb.append(' ').append(i.article()).append(" — ").append(i.quantity()).append(" шт."));
        });
        return sb.toString();
    }

    private static String total(String title, BigDecimal value) {
        return String.format("%-56s%22s", title, Money.format(value));
    }

    public String orderForm(Order order) {
        String dash = "-".repeat(WIDTH);
        StringBuilder sb = new StringBuilder();
        sb.append("Заказ № ").append(order.number()).append(" от ").append(DATE.format(order.date()));
        sb.append("\nПокупатель: ").append(order.customer().fullName())
            .append(", тел. ").append(order.customer().phone());
        sb.append("\nПродавец-консультант: ").append(order.seller());
        sb.append('\n').append(dash);
        sb.append('\n').append(String.format("%-34s %4s %11s %7s %14s",
            "Наименование", "Кол.", "Цена", "Скидка", "Сумма"));
        for (PricedLine l : order.cost().lines()) {
            sb.append('\n').append(String.format("%-34s %4d %11s %7s %14s",
                cut(l.product().getName(), 34), l.quantity(), Money.format(l.product().getPrice()),
                l.percent().stripTrailingZeros().toPlainString() + "%", Money.format(l.net())));
        }
        sb.append('\n').append(dash);
        sb.append('\n').append(total("Стоимость товаров без скидки", order.cost().goodsTotal()));
        sb.append('\n').append(total("Скидка", order.cost().discountTotal()));
        for (Map.Entry<String, BigDecimal> e : order.cost().services().entrySet()) {
            sb.append('\n').append(total(e.getKey(), e.getValue()));
        }
        sb.append('\n').append(total("ИТОГО К ОПЛАТЕ", order.cost().total()));
        sb.append('\n').append(dash);
        sb.append('\n').append(order.slot()
            .map(s -> "Доставка и сборка: " + DATE.format(s.date()) + ", " + s.crewCode()
                + ", адрес: " + order.address())
            .orElse("Свободный слот доставки в горизонте планирования не найден"));
        return sb.toString();
    }
}
