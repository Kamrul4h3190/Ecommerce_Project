package com.ecommerce.project.controller;

import com.ecommerce.project.model.Cart;
import com.ecommerce.project.payload.CartDTO;
import com.ecommerce.project.payload.CartItemDTO;
import com.ecommerce.project.repositories.CartRepository;
import com.ecommerce.project.service.CartService;
import com.ecommerce.project.util.AuthUtil;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CartController {
    @Autowired
    CartRepository cartRepository;
    @Autowired
    AuthUtil authUtil;
    @Autowired
    private CartService cartService;
    @Operation(summary = "Create/Update cart",
            description = "Creates a new cart or updates the existing cart with the provided list of cart items.")
    @PostMapping("/cart/create")
    public ResponseEntity<String> createOrUpdateCart(@RequestBody List<CartItemDTO> cartItems){
        String response = cartService.createOrUpdateCartWithItems(cartItems);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }
    @Operation(summary = "Add product to cart",
            description = "Add the specified product to authenticated user's cart.")
    @PostMapping("/carts/products/{productId}/quantity/{quantity}")
    public ResponseEntity<CartDTO> addProductToCart(@PathVariable Long productId,
                                                    @PathVariable Integer quantity){
        CartDTO cartDTO = cartService.addProductToCart(productId,quantity);
        return new ResponseEntity<CartDTO>(cartDTO, HttpStatus.CREATED );
    }
    @Operation(summary = "Get all carts",
            description = "Retrieves a list of all carts available in the system.")

    @GetMapping("/carts")
    public ResponseEntity<List<CartDTO>> getCarts(){
        List<CartDTO> cartDTOS = cartService.getAllCarts();
        return new ResponseEntity<List<CartDTO>>(cartDTOS,HttpStatus.FOUND);
    }
//    @GetMapping("/carts/users/cart")
//    public ResponseEntity<CartDTO> getCartById(){
//        String emailId = authUtil.loggedInEmail();
//        Cart cart = cartRepository.findCartByEmail(emailId);
//        Long cartId = cart.getCartId();
//        CartDTO cartDTO = cartService.getCart(emailId,cartId);
//        return new ResponseEntity<CartDTO>(cartDTO,HttpStatus.OK);
//    }
    @Operation(summary = "Get user's cart",
        description = "Retrieves the cart of the currently authenticated user.")
    @GetMapping("/carts/users/cart")
    public ResponseEntity<CartDTO> getCartById() {

        String emailId = authUtil.loggedInEmail();

        Cart cart = cartRepository.findCartByEmail(emailId);

        if (cart == null) {
            cart = cartService.createCart();
        }

        CartDTO cartDTO = cartService.getCart(emailId, cart.getCartId());

        return new ResponseEntity<>(cartDTO, HttpStatus.OK);
    }

    @Operation(summary = "Update product quantity in cart",
            description = "Increases or decreases the quantity of a specified product in the cart based on the requested operation.")
    @PutMapping("/cart/products/{productId}/quantity/{operation}")
    public ResponseEntity<CartDTO> updateCartProduct(@PathVariable Long productId,
                                                     @PathVariable String operation){
        CartDTO cartDTO = cartService.updateProductQuantityInCart(productId,
                operation.equalsIgnoreCase("decrease") ? -1:1);
        return new ResponseEntity<CartDTO>(cartDTO,HttpStatus.OK);
    }
    @Operation(summary = "Remove product from cart",
            description = "Removes a specified product from the cart using the cart ID and product ID.")
    @DeleteMapping("/carts/{cartId}/product/{productId}")
    public ResponseEntity<String> deleteProductFromCart(@PathVariable Long cartId,
                                                        @PathVariable Long productId){
        String status = cartService.deleteProductFromCart(cartId,productId);

        return new ResponseEntity<String>(status,HttpStatus.OK);
    }
}
