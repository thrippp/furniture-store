package ru.furniture.store.storage;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import ru.furniture.store.catalog.Catalog;
import ru.furniture.store.delivery.Crew;
import ru.furniture.store.model.Dimensions;
import ru.furniture.store.model.Product;
import ru.furniture.store.model.StockItem;
import ru.furniture.store.model.Supplier;
import ru.furniture.store.model.Warehouse;
import ru.furniture.store.pricing.CategoryPromotion;
import ru.furniture.store.pricing.DeliveryZone;
import ru.furniture.store.pricing.PromoCodeDiscount;
import ru.furniture.store.pricing.Tariffs;
import ru.furniture.store.reservation.StockLedger;

/** Загрузка справочников из каталога data (те же файлы, что у процедурной версии). */
public final class DataLoader {
    private final Path dir;

    public DataLoader(Path dir) {
        this.dir = dir;
    }

    public StoreData load() {
        Catalog catalog = new Catalog(list("catalog.json").stream().map(DataLoader::product).toList());
        List<Warehouse> warehouses = list("warehouses.json").stream()
            .map(m -> new Warehouse(str(m, "code"), str(m, "name"), num(m, "priority"), num(m, "lead_days")))
            .toList();
        Map<String, Supplier> suppliers = new LinkedHashMap<>();
        for (Map<String, Object> m : list("suppliers.json")) {
            suppliers.put(str(m, "code"), new Supplier(str(m, "code"), str(m, "name"), num(m, "lead_days")));
        }
        StockLedger stock = new StockLedger(list("stock.json").stream()
            .map(m -> new StockItem(str(m, "warehouse"), str(m, "article"), num(m, "qty"), num(m, "reserved")))
            .toList());
        Map<String, Object> crewsJson = object("crews.json");
        List<Crew> crews = maps(crewsJson.get("crews")).stream()
            .map(m -> new Crew(str(m, "code"), str(m, "name"), Set.copyOf(strings(m.get("zones"))), num(m, "capacity")))
            .toList();
        List<StoreData.Booking> bookings = maps(crewsJson.get("bookings")).stream()
            .map(m -> new StoreData.Booking(LocalDate.parse(str(m, "date")), str(m, "crew"), num(m, "count")))
            .toList();
        Set<LocalDate> daysOff = new HashSet<>();
        for (String d : strings(crewsJson.getOrDefault("days_off", List.of()))) {
            daysOff.add(LocalDate.parse(d));
        }
        return new StoreData(catalog, warehouses, suppliers, stock, tariffs(object("tariffs.json")),
            crews, bookings, daysOff);
    }

    private static Product product(Map<String, Object> m) {
        return new Product(str(m, "article"), str(m, "name"), str(m, "category"), str(m, "supplier"),
            str(m, "material"), str(m, "color"),
            new Dimensions(num(m, "width"), num(m, "depth"), num(m, "height")),
            dec(m, "price"), Boolean.TRUE.equals(m.get("assembly")));
    }

    private static Tariffs tariffs(Map<String, Object> t) {
        List<DeliveryZone> zones = maps(t.get("delivery_zones")).stream()
            .map(m -> new DeliveryZone(str(m, "code"), str(m, "name"), dec(m, "max_km").doubleValue(), dec(m, "price")))
            .toList();
        List<CategoryPromotion> promos = maps(t.get("promotions")).stream()
            .map(m -> new CategoryPromotion(str(m, "code"), str(m, "name"), str(m, "category"), dec(m, "percent"),
                LocalDate.parse(str(m, "start")), LocalDate.parse(str(m, "end"))))
            .toList();
        @SuppressWarnings("unchecked")
        Map<String, Object> codes = (Map<String, Object>) t.get("promo_codes");
        List<PromoCodeDiscount> promoCodes = codes.entrySet().stream()
            .map(e -> new PromoCodeDiscount(e.getKey(), (BigDecimal) e.getValue()))
            .toList();
        return new Tariffs(zones, dec(t, "extra_km_price"), dec(t, "free_delivery_from"),
            dec(t, "lift_floor_item_price"), dec(t, "lift_elevator_item_price"),
            dec(t, "assembly_rate"), dec(t, "assembly_min"), promos, promoCodes);
    }

    private Object read(String name) {
        try {
            return JsonReader.parse(Files.readString(dir.resolve(name), StandardCharsets.UTF_8));
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать " + name, e);
        }
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> object(String name) {
        return (Map<String, Object>) read(name);
    }

    private List<Map<String, Object>> list(String name) {
        return maps(read(name));
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> maps(Object value) {
        return (List<Map<String, Object>>) value;
    }

    @SuppressWarnings("unchecked")
    private static List<String> strings(Object value) {
        return (List<String>) value;
    }

    private static String str(Map<String, Object> m, String key) {
        return (String) m.get(key);
    }

    private static BigDecimal dec(Map<String, Object> m, String key) {
        Object v = m.get(key);
        if (!(v instanceof BigDecimal d)) {
            throw new IllegalArgumentException("Поле " + key + " должно быть числом");
        }
        return d;
    }

    private static int num(Map<String, Object> m, String key) {
        return dec(m, key).intValueExact();
    }
}
