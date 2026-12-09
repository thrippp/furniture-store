package ru.furniture.store;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import ru.furniture.store.model.Dimensions.Dimension;
import ru.furniture.store.model.Product;
import ru.furniture.store.selection.SelectionQuery;
import ru.furniture.store.selection.SelectionService;
import ru.furniture.store.storage.StoreData;

class SelectionServiceTest {
    private StoreData data;
    private SelectionService service;

    @BeforeEach
    void setUp() {
        data = TestData.load();
        service = new SelectionService(data.catalog());
    }

    @Test
    @DisplayName("TC-01: серый диван до 2300 мм и 60 000 руб. — два товара")
    void demoCriteria() {
        List<Product> found = service.select(new SelectionQuery().category("Диваны")
            .maxSize(Dimension.WIDTH, 2300).budget(60_000).colors("серый"));
        assertEquals(List.of("SF-103", "SF-101"), found.stream().map(Product::getArticle).toList());
    }

    @Test
    @DisplayName("TC-02: без критериев — весь каталог по возрастанию цены")
    void sortedByPrice() {
        List<Product> found = service.select(new SelectionQuery());
        assertEquals(data.catalog().size(), found.size());
        for (int i = 1; i < found.size(); i++) {
            assertTrue(found.get(i - 1).getPrice().compareTo(found.get(i).getPrice()) <= 0);
        }
    }

    @Test
    @DisplayName("TC-03: габарит и цена ровно на границе подходят")
    void boundaryInclusive() {
        Product p = data.catalog().get("SF-101");
        SelectionQuery q = new SelectionQuery().maxSize(Dimension.WIDTH, 2200).budget(54_990);
        assertTrue(q.matches(p));
        assertFalse(new SelectionQuery().maxSize(Dimension.WIDTH, 2199).matches(p));
    }

    @Test
    @DisplayName("TC-04: бюджет меньше любой цены — пустой результат")
    void nothingFound() {
        assertTrue(service.select(new SelectionQuery().budget(1)).isEmpty());
    }

    @Test
    @DisplayName("TC-05: фильтр по материалу")
    void material() {
        List<Product> found = service.select(new SelectionQuery().materials("массив березы"));
        assertFalse(found.isEmpty());
        assertTrue(found.stream().allMatch(p -> p.getMaterial().equals("массив березы")));
    }
}
