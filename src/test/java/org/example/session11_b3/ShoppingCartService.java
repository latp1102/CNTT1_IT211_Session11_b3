package org.example.session11_b3;

import org.example.session11_b3.model.CartItem;
import org.example.session11_b3.model.Product;
import org.example.session11_b3.model.ShoppingCart;
import org.example.session11_b3.repository.CartRepository;
import org.example.session11_b3.repository.ProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class ShoppingCartService {
    @Mock
    private ProductRepository productRepository;

    @Mock
    private CartRepository cartRepository;

    @InjectMocks
    private ShoppingCartService shoppingCartService;

    @Captor
    private ArgumentCaptor<ShoppingCart> cartCaptor;

    private Product product;
    private ShoppingCart cart;
    @BeforeEach
    void setUp() {
        product = new Product("P001", "Laptop", BigDecimal.valueOf(20000000), 10);
        cart = new ShoppingCart("USER01", new ArrayList<>());
    }
    @Test
    void shouldAddProductSuccessfully() {
        when(productRepository.findById("P001")).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId("USER01")).thenReturn(Optional.of(cart));
        shoppingCartService.addProductToCart("USER01", "P001", 2);
        verify(cartRepository).save(cartCaptor.capture());
        ShoppingCart savedCart = cartCaptor.getValue();
        assertThat(savedCart.getItems()).hasSize(1);
        assertThat(savedCart.getItems().get(0).getQuantity()).isEqualTo(2);
    }

    @Test
    void shouldCreateCartAutomaticallyWhenCartDoesNotExist() {
        when(productRepository.findById("P001")).thenReturn(Optional.of(product));
        when(cartRepository.findByUserId("USER01")).thenReturn(Optional.empty());
        shoppingCartService.addProductToCart("USER01", "P001", 1);
        verify(cartRepository).save(any(ShoppingCart.class));
    }

    @Test
    void shouldThrowExceptionWhenProductNotFound() {
        when(productRepository.findById("P001")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> shoppingCartService.addProductToCart("USER01", "P001", 1)).isInstanceOf(IllegalArgumentException.class);
        verify(cartRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenQuantityLessThanOrEqualZero() {
        assertThatThrownBy(() -> shoppingCartService.addProductToCart("USER01", "P001", 0)).isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    void shouldThrowExceptionWhenQuantityExceedsStock() {
        when(productRepository.findById("P001")).thenReturn(Optional.of(product));
        assertThatThrownBy(() -> shoppingCartService.addProductToCart("USER01", "P001", 100)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void shouldUpdateQuantitySuccessfully() {
        cart.getItems().add(new CartItem("P001", 2)
        );
        when(cartRepository.findByUserId("USER01")).thenReturn(Optional.of(cart));
        when(productRepository.findById("P001")).thenReturn(Optional.of(product));
        shoppingCartService.updateProductQuantity("USER01", "P001", 5);
        verify(cartRepository).save(cartCaptor.capture());
        ShoppingCart savedCart = cartCaptor.getValue();
        assertThat(savedCart.getItems().get(0).getQuantity()).isEqualTo(5);
    }

    @Test
    void shouldRejectQuantityGreaterThanCurrentStock() {
        product.setStock(5);
        cart.getItems().add(new CartItem("P001", 2));
        when(cartRepository.findByUserId("USER01")).thenReturn(Optional.of(cart));
        when(productRepository.findById("P001")).thenReturn(Optional.of(product));
        assertThatThrownBy(() -> shoppingCartService.updateProductQuantity("USER01", "P001", 8)).isInstanceOf(IllegalArgumentException.class);
        verify(cartRepository, never()).save(any());
    }
    @Test
    void shouldThrowExceptionWhenCartDoesNotContainProduct() {
        when(cartRepository.findByUserId("USER01")).thenReturn(Optional.of(cart));
        assertThatThrownBy(() -> shoppingCartService.updateProductQuantity("USER01", "P001", 3)).isInstanceOf(IllegalArgumentException.class);
    }
    @Test
    void shouldRemoveProductSuccessfully() {
        cart.getItems().add(new CartItem("P001", 2));
        when(cartRepository.findByUserId("USER01")).thenReturn(Optional.of(cart));
        shoppingCartService.removeProductFromCart("USER01", "P001");
        verify(cartRepository).save(cartCaptor.capture());
        ShoppingCart savedCart = cartCaptor.getValue();
        assertThat(savedCart.getItems()).isEmpty();
    }
    @Test
    void shouldRemoveProductEvenIfProductWasDeletedFromSystem() {
        cart.getItems().add(new CartItem("P001", 2));
        when(cartRepository.findByUserId("USER01")).thenReturn(Optional.of(cart));
        when(productRepository.findById("P001")).thenReturn(Optional.empty());
        shoppingCartService.removeProductFromCart("USER01", "P001");
        verify(cartRepository).save(cartCaptor.capture());
        ShoppingCart savedCart = cartCaptor.getValue();
        assertThat(savedCart.getItems()).isEmpty();
    }
}
