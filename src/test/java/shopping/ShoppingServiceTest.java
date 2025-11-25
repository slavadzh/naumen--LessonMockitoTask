package shopping;

import customer.Customer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import product.Product;
import product.ProductDao;

/**
 * Тесты на {@link ShoppingService}
 */
@ExtendWith(MockitoExtension.class)
class ShoppingServiceTest {

    private final ProductDao productDaoMock;
    private final ShoppingService shoppingService;
    private Customer customer;
    public ShoppingServiceTest(@Mock ProductDao productDaoMock) {
        this.productDaoMock = productDaoMock;
        shoppingService = new ShoppingServiceImpl(productDaoMock);
    }

    /**
     * Подготовка нового покупателя для каждого теста
     */
    @BeforeEach
    void setUp() {
        customer = new Customer(1, "55555");
    }

    /**
     * Тестирование получения корзины покупателя
     *
     * <ol>
     *     <li>Вызываем метод {@code getCart()} для покупателя — получаем корзину</li>
     *     <li>Повторно вызываем {@code getCart()}</li>
     *     <li>Проверяем, что корзина одна и та же</li>
     * </ol>
     *
     * Логическая ошибка: один и тот же покупатель
     * при каждом вызове метода получается новую корзину
     */
    @Test
    void testGetCart() {
        Cart cart = shoppingService.getCart(customer);
        Cart sameCart = shoppingService.getCart(customer);

        Assertions.assertNotNull(cart);
        Assertions.assertNotNull(sameCart);
        Assertions.assertSame(cart, sameCart);
    }

    /**
     * Метод полностью делегируется в dao и не содержит своей новой бизнес-логики
     */
    @Test
    void testGetAllProducts() {
    }

    /**
     * Метод полностью делегируется в dao и не содержит своей новой бизнес-логики
     */
    @Test
    void testGetProductByName() {
    }

    /**
     * Проверка покупки продуктов
     * Ожидается, что кол-во продукта уменьшится с 10 на 9 и корзина будет пустой
     *
     * <ol>
     *     <li>Создаём продукт с количеством 10.</li>
     *     <li>Создаём корзину и добавляем в неё 1 единицу продукта</li>
     *     <li>Вызываем метод <code>buy()</code> сервиса.</li>
     *     <li>Проверяем, что метод возвращает <code>true</code></li>
     *     <li>Проверяем, что количество продукта уменьшилось с 10 до 9</li>
     *     <li>Проверяем, что продукт был сохранён через <code>productDaoMock.save()</code></li>
     *     <li>Проверяем, что корзина очищена после покупки</li>
     * </ol>
     *
     * Логическая ошибка: корзина не очищается
     */
    @Test
    void testBuy() throws BuyException {
        Product product = new Product("product", 10);
        Cart cart = new Cart(customer);

        cart.add(product, 1);

        boolean result = shoppingService.buy(cart);
        Assertions.assertTrue(result);
        Assertions.assertEquals(9, product.getCount());
        Mockito.verify(productDaoMock).save(product);

        Assertions.assertTrue(cart.getProducts().isEmpty());
    }

    /**
     * Тестирование покупки продукта
     *
     *  Ожидается, что продукт закончится после покупки
     *  Логическая ошибка: метод validateCount - можно взять только если продуктов
     *  больше, чем человек хочет. А если ровное количество - то выпадает IllegalArgumentException
     *
     * <ol>
     *     <li>Создаём продукт с количеством 1</li>
     *     <li>Создаём корзину для покупателя</li>
     *     <li>Добавляем 1 единицу продукта в корзину</li>
     *     <li>Вызываем метод <code>buy()</code> сервиса для корзины</li>
     *     <li>Проверяем, что количество продукта уменьшилось с 1 до 0</li>
     * </ol>
     *
     *  Та же логическая ошибка у validateCanBuy - только выпадет BuyException
     */
    @Test
    void testBuyOneProductWhenHaveOneProduct() throws BuyException {
        Product product = new Product("product", 1);
        Cart cart = new Cart(customer);

        cart.add(product, 1);

        shoppingService.buy(cart);
        Assertions.assertEquals(0, product.getCount());
    }

    /**
     * Тестирование покупки продукта при многократном добавлении одного и того же товара в корзину
     *
     * Ожидается, что останется верное количество продукта после покупки
     * <ol>
     *     <li>Создаём продукт с количеством 10</li>
     *     <li>Создаём корзину для покупателя</li>
     *     <li>Добавляем один и тот же товар в корзину три раза с разными количествами:
     *         1, 2 и 3</li>
     *     <li>Вызываем метод <code>buy()</code> сервиса для корзины</li>
     *     <li>Проверяем, что после покупки количество продукта осталось 4</li>
     * </ol>
     *
     * Логическая ошибка:
     * Количество товара перезаписывается, а не суммируется и
     * приводит к некорректному остатку товара после покупки
     */
    @Test
    void testManyAddsBuy() throws BuyException {
        Product product = new Product("product", 10);
        Cart cart = new Cart(customer);

        cart.add(product, 1);
        cart.add(product, 2);
        cart.add(product, 3);

        shoppingService.buy(cart);
        Assertions.assertEquals(4, product.getCount());
    }

    /**
     * Тестирование покупки нескольких разных товаров
     *
     * <ol>
     *     <li>Создаём два разных продукта</li>
     *     <li>Добавляем оба в корзину</li>
     *     <li>Вызываем buy()</li>
     *     <li>Проверяем, что количество обоих уменьшилось корректно</li>
     *     <li>Проверяем, что dao.save() был вызван для каждого товара</li>
     * </ol>
     */
    @Test
    void testBuyDifferentProducts() throws BuyException {
        Product apple = new Product("apple", 10);
        Product banana = new Product("banana", 20);

        Cart cart = new Cart(customer);
        cart.add(apple, 3);
        cart.add(banana, 5);

        shoppingService.buy(cart);

        Assertions.assertEquals(7, apple.getCount());
        Assertions.assertEquals(15, banana.getCount());
        Mockito.verify(productDaoMock).save(apple);
        Mockito.verify(productDaoMock).save(banana);
    }

    /**
     * Тестирование покупки пустой корзины
     * Ожидается, что вернется false
     */
    @Test
    void testBuyEmptyCart() throws BuyException {
        Cart cart = new Cart(customer);
        boolean result = shoppingService.buy(cart);
        Assertions.assertFalse(result);
    }

    /**
     * Тестирование добавления товара с отрицательным количеством
     *
     * Ожидается, что выпадет IllegalArgumentException
     *
     * Логическая ошибка: В корзину можно положить отрицательное число продуктов
     */
    @Test
    void testAddProductNegativeCount() {
        Product product = new Product("apple", 10);
        Cart cart = new Cart(customer);

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> cart.add(product, -3)
        );
    }

    /**
     * Тестирование добавления товара с отрицательным количеством
     *
     * Ожидается, что выпадет IllegalArgumentException
     *
     * Логическая ошибка: edit допускает отрицательные числа
     */
    @Test
    void testEditProductNegativeCount() {
        Product product = new Product("apple", 10);
        Cart cart = new Cart(customer);

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> cart.edit(product, -3)
        );
    }

    /**
     * Тестирование вызова buy(null)
     * Ожидается, что выпадет BuyException
     *
     * Логическая ошибка: не обратывается случай null и тест падает с NullPointerException
     */
    @Test
    void testBuyNullCart() {
        Assertions.assertThrows(
                BuyException.class,
                () -> shoppingService.buy(null)
        );
    }
}
