package com.fsm.orderService.service.impl;

import com.fsm.orderService.dto.cart.CartDTO;
import com.fsm.orderService.dto.cart.CartItemRequest;
import com.fsm.orderService.dto.cart.CartItemResponse;
import com.fsm.orderService.entity.Cart;
import com.fsm.orderService.entity.CartItem;
import com.fsm.orderService.entity.Figure;
import com.fsm.orderService.repository.CartRepository;
import com.fsm.orderService.repository.FigureRepository;
import com.fsm.orderService.service.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final FigureRepository figureRepository;

    @Override
    public CartDTO addProductToCart(String userId, CartItemRequest cartItemRequest) {
        //check user has cart
        Cart cart = cartRepository.findByUserId(userId).orElseGet(
                () -> Cart.builder()
                        .userId(userId)
                        .createdAt(LocalDateTime.now())
                        .items(new ArrayList<>())
                        .build()
        );
        //check product exist
        Figure figure = figureRepository.findById(cartItemRequest.getFigureId()).orElseThrow(
                () -> new RuntimeException("Figure doesn't has been found")
        );
        if(!figure.isActive()) throw new RuntimeException("Figure " + figure.getName() + " is not active");

        //check product already in cart
        boolean figureAlreadyInCart = false;
        List<CartItem> itemList = cart.getItems() ==  null ? new ArrayList<>() : cart.getItems();
        for(CartItem cartItem : itemList){
            if(cartItem.getFigureId().equals(figure.getId())){
                figureAlreadyInCart = true;
                Integer newRequiredQuantity = cartItem.getQuantity() + cartItemRequest.getQuantity();
                if(newRequiredQuantity <= figure.getQuantity()){
                    cartItem.setQuantity(newRequiredQuantity);
                    break;
                }
                else throw new RuntimeException(
                        "Figure Quantity Exceeded, required quantity: " + newRequiredQuantity + "; current quantity: " + figure.getQuantity()
                );
            }
        }
        if(!figureAlreadyInCart){
            if(cartItemRequest.getQuantity() > figure.getQuantity()) throw new RuntimeException(
                    "Figure Quantity Exceeded, required quantity: " + cartItemRequest.getQuantity() + "; current quantity: " + figure.getQuantity()
            );
            CartItem cartItem = CartItem
                    .builder()
                    .figureId(figure.getId())
                    .quantity(cartItemRequest.getQuantity())
                    .build();
            itemList.add(cartItem);
        }
        /*
        - yes:
        + check update required quantity <= product quantity
        + update cart quantity
        - no:
        + check required quantity <= product quantity
        + add product to cart
         */
        return updateCartItems(itemList, cart);

    }

    @Override
    public CartDTO displayCart(String userId) {
        Cart cart = cartRepository.findByUserId(userId).orElseThrow(
                () -> new RuntimeException("User doesn't have Cart yet")
        );
        if(cart.getItems() == null){
            cart.setItems(new ArrayList<>());
            cartRepository.save(cart);
        }
        return CartDTO
                .builder()
                .id(cart.getId())
                .userId(cart.getUserId())
                .items(cart.getItems().stream().map(this::mapItemToResponse).toList())
                .createdAt(cart.getCreatedAt())
                .updatedAt(cart.getUpdatedAt())
                .build();
    }

    @Override
    public CartDTO updateFigureQuantity(String userId, String figureId, Integer newQuantity) {
        if (newQuantity == null || newQuantity <= 0) throw new RuntimeException("Quantity must not null and must be greater than zero");
        Cart cart = cartRepository.findByUserId(userId).orElseThrow(
                () -> new RuntimeException("User doesn't have Cart yet")
        );

        Figure figure = figureRepository.findById(figureId).orElseThrow(
                () -> new RuntimeException("Figure doesn't has been found")
        );

        if(!figure.isActive()) throw new RuntimeException("Figure is not active");

        if(newQuantity > figure.getQuantity()) throw new RuntimeException("Figure Quantity Exceeded, required quantity: " + newQuantity + "; current quantity: " + figure.getQuantity());

        List<CartItem> itemList = cart.getItems();

        if(itemList == null || itemList.isEmpty()) throw new RuntimeException(
                "Cart item list is empty"
        );

        boolean figureExistsInCart = false;
        for(CartItem cartItem : itemList){
            if(cartItem.getFigureId().equals(figure.getId())){
                figureExistsInCart = true;
                cartItem.setQuantity(newQuantity);
                break;
            }
        }
        if(!figureExistsInCart) throw new RuntimeException("Figure doesn't have been found in Cart");
        return updateCartItems(itemList, cart);
    }

    @Override
    public CartDTO removeProductFromCart(String userId, String figureId) {
        Cart cart = cartRepository.findByUserId(userId).orElseThrow(
                () -> new RuntimeException("User doesn't have Cart yet")
        );
        if (cart.getItems() == null) throw new RuntimeException("Cart item list is empty");
        boolean figureExistsInCart = false;
        List<CartItem> itemList = new ArrayList<>();
        for(CartItem cartItem : cart.getItems()){
            if(cartItem.getFigureId().equals(figureId)){
                figureExistsInCart = true;
            }
            else itemList.add(cartItem);
        }
        if (!figureExistsInCart) throw new RuntimeException("Figure doesn't have been found in Cart");
        return updateCartItems(itemList, cart);

    }

    @Override
    public void removeCart(String userId) {
        Cart cart = cartRepository.findByUserId(userId).orElseThrow(
                () -> new RuntimeException("User doesn't have Cart yet")
        );
        cart.setItems(new ArrayList<>());
        cart.setUpdatedAt(LocalDateTime.now());
        cartRepository.save(cart);
    }

    private CartItemResponse mapItemToResponse(CartItem cartItem) {
        return CartItemResponse
                .builder()
                .figureId(cartItem.getFigureId())
                .quantity(cartItem.getQuantity())
                .build();
    }

    private CartDTO updateCartItems(List<CartItem> itemList, Cart cart) {
        cart.setItems(itemList);
        cart.setUpdatedAt(LocalDateTime.now());
        Cart savedCart = cartRepository.save(cart);
        return CartDTO
                .builder()
                .id(savedCart.getId())
                .userId(savedCart.getUserId())
                .items(savedCart.getItems().stream().map(this::mapItemToResponse).toList())
                .createdAt(savedCart.getCreatedAt())
                .updatedAt(savedCart.getUpdatedAt())
                .build();
    }
}
