package product;

import java.util.Objects;

/**
 * Товар
 *
 * @author vpyzhyanov
 * @since 16.05.2023
 */
public class Product {
    /**
     * Название
     */
    private final String name;
    /**
     * Доступное количество
     */
    private int count;

    /**
     * Логическая ошибка:
     * Не проверяется name - может быть null
     * Не проверятся count - может быть < 0
     */
    public Product(String name, int count) {
        this.name = name;
        this.count = count;
    }

    public String getName() {
        return name;
    }

    public int getCount() {
        return count;
    }

    /**
     * Добавить количество товаров
     * @param count значение, на которое нужно увеличить количество товаров
     * Логическая ошибка:
     * Может уменьшать количество, если count < 0
     *
     */
    public void addCount(int count) {
        this.count += count;
    }

    /**
     * Вычесть количество товаров
     * @param count значение, на которое нужно уменьшить количество товаров
     *
     * Логическая ошибка:
     * Может увеличивать количество, если count < 0
     */
    public void subtractCount(int count) {
        addCount(-count);
    }

    /**
     * Логическая ошибка:
     * Сравнение идёт только по name: Product("Apple", 10) == Product("Apple", 100)
     */
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) {
            return false;
        }

        Product product = (Product) o;

        return Objects.equals(name, product.name);
    }

    /**
     * Логическая ошибка:
     * повторяет ошибку equals
     */
    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }
}
