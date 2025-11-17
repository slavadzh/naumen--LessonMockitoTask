package shopping;

import customer.Customer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import product.Product;
import product.ProductDao;

/**
 * Тесты на ShoppingService
 */
@ExtendWith(MockitoExtension.class)
class ShoppingServiceTest {

    private final ProductDao productDaoMock;
    private final ShoppingService shoppingService;
    public ShoppingServiceTest(@Mock ProductDao productDaoMock) {
        this.productDaoMock = productDaoMock;
        shoppingService = new ShoppingServiceImpl(productDaoMock);
    }

    /**
     * Проверка получения корзины покупателя
     *
     * Логическая ошибка: один и тот же покупатель
     * при каждом вызове метода получается новую корзину
     */
    @Test
    void testGetCart() {
        Customer customer = new Customer(1, "55555");
        Cart cart = shoppingService.getCart(customer);
        Cart sameCart = shoppingService.getCart(customer);

        Assertions.assertNotNull(cart);
        Assertions.assertNotNull(sameCart);
        Assertions.assertEquals(cart, sameCart);
    }

    /**
     * Проверка делегирования получения всех продуктов
     *
     * Метод полностью делегируется в dao и не содержит своей новой бизнес-логики
     *
     * проверяется факт вызова getAll в dao
     */
    @Test
    void testGetAllProducts() {
        shoppingService.getAllProducts();
        Mockito.verify(productDaoMock).getAll();
    }

    /**
     * Проверка делегирования получения продукта по имени
     *
     * Метод полностью делегируется в dao и не содержит своей новой бизнес-логики
     *
     * проверяется факт вызова getByName в dao
     */
    @Test
    void testGetProductByName() {
        shoppingService.getProductByName("test product");
        Mockito.verify(productDaoMock).getByName("test product");
    }

    /**
     * Проверка покупки продуктов
     *
     *  Ожидается, что кол-во продукта уменьшится с 10 на 9 и корзина будет пустой
     * Логическая ошибка: корзина не очищается
     */
    @Test
    void testBuy() throws BuyException {
        Product product = new Product("product", 10);
        Customer customer = new Customer(1, "55555");
        Cart cart = new Cart(customer);

        cart.add(product, 1);

        boolean result = shoppingService.buy(cart);
        Assertions.assertTrue(result);
        Assertions.assertEquals(9, product.getCount());
        Mockito.verify(productDaoMock).save(product);

        Assertions.assertTrue(cart.getProducts().isEmpty());
    }

    /**
     * Проверка покупки продукта
     *
     *  Ожидается, что продукт закончится после покупки
     *  Логическая ошибка: метод validateCount - можно взять только если продуктов
     *  больше, чем человек хочет. А если ровное количество - то выпадает IllegalArgumentException
     *
     *  Та же логическая ошибка у validateCanBuy - только выпадет BuyException
     */
    @Test
    void testBuyOneProduct() throws BuyException {
        Product product = new Product("product", 1);
        Customer customer = new Customer(1, "55555");
        Cart cart = new Cart(customer);

        cart.add(product, 1);

        boolean result = shoppingService.buy(cart);
        Assertions.assertTrue(result);
        Assertions.assertEquals(0, product.getCount());
        Mockito.verify(productDaoMock).save(product);
    }

    /**
     * Проверка покупки продукта при многократном добавлении одного и того же товара в корзину
     *
     * Ожидается, что останется верное количество продукта после покупки
     *
     * Логическая ошибка:
     * Количество товара перезаписывается, а не суммируется и
     * приводит к некорректному остатку товара после покупки
     */
    @Test
    void testManyAddsBuy() throws BuyException {
        Product product = new Product("product", 10);
        Customer customer = new Customer(1, "55555");
        Cart cart = new Cart(customer);

        cart.add(product, 1);
        cart.add(product, 2);
        cart.add(product, 3);

        boolean result = shoppingService.buy(cart);
        Assertions.assertTrue(result);
        Assertions.assertEquals(4, product.getCount());
        Mockito.verify(productDaoMock).save(product);
    }
}
