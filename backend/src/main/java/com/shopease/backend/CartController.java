package com.shopease.backend;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cart")
@CrossOrigin(origins = "*")
public class CartController {

    private final CartRepository cartRepository;

    public CartController(CartRepository cartRepository) {
        this.cartRepository = cartRepository;
    }

    // GET all cart items
    @GetMapping
    public List<Cart> getCartItems() {
        return cartRepository.findAll();
    }

    // ADD item to cart
    @PostMapping
    public Cart addToCart(@RequestBody Cart cart) {
        return cartRepository.save(cart);
    }

    // UPDATE cart item quantity/details
    @PutMapping("/{id}")
    public ResponseEntity<Cart> updateCartItem(
            @PathVariable Long id,
            @RequestBody Cart cart
    ) {

        return cartRepository.findById(id)
                .map(existingCart -> {

                    existingCart.setProductId(cart.getProductId());
                    existingCart.setName(cart.getName());
                    existingCart.setPrice(cart.getPrice());
                    existingCart.setImage(cart.getImage());
                    existingCart.setQuantity(cart.getQuantity());
                    existingCart.setSize(cart.getSize());
                    existingCart.setColor(cart.getColor());

                    Cart updated =
                            cartRepository.save(existingCart);

                    return ResponseEntity.ok(updated);
                })
                .orElse(ResponseEntity.notFound().build());
    }

    // DELETE one cart item
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteCartItem(
            @PathVariable Long id
    ) {

        if (!cartRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        cartRepository.deleteById(id);

        return ResponseEntity.noContent().build();
    }

    // CLEAR entire cart
    @DeleteMapping
    public ResponseEntity<Void> clearCart() {

        cartRepository.deleteAll();

        return ResponseEntity.noContent().build();
    }
}