package com.mycompany.inventarioferreteria.util;
/*@author alexh*/
import com.mycompany.inventarioferreteria.modelo.Producto;
import java.math.BigDecimal;

public final class Validador {

    private Validador(){}

    public static void requireNotNull(Object value, String field){
        if (value == null){
            throw new IllegalArgumentException("El campo " + field + " es obligatorio");
        }
    }

    public static void requireText(String text, int maxLength, String field){
        if (text == null || text.isBlank()){
            throw new IllegalArgumentException("El campo " + field + " es obligatorio");
        }
        if (text.length() > maxLength){
            throw new IllegalArgumentException("El campo " + field + " no puede pasar de " + maxLength + " caracteres");
        }
    }

    public static void requireId(String id){
        if (id == null || !id.matches("\\d{9}")){
            throw new IllegalArgumentException("La clave debe tener exactamente 9 dígitos");
        }
    }

    public static void requireStock(int stock){
        if (stock < 0){
            throw new IllegalArgumentException("La existencia no puede ser negativa");
        }
    }

    public static void requirePrice(BigDecimal price){
        if (price == null || price.signum() <= 0 || price.stripTrailingZeros().scale() > 2){
            throw new IllegalArgumentException("El precio debe ser mayor que 0, con máximo 2 decimales");
        }
    }

    public static void requireImage(String image){
        requireText(image, 255, "imagen");
        String path = image.toLowerCase();
        if (!path.endsWith(".jpg") && !path.endsWith(".jpeg") && !path.endsWith(".png")){
            throw new IllegalArgumentException("La imagen debe ser jpg, jpeg o png");
        }
    }

    public static void validateProduct(Producto product){
        requireNotNull(product, "producto");
        requireId(product.getId());
        requireText(product.getName(), 100, "nombre");
        requireStock(product.getStock());
        requireText(product.getRack(), 20, "anaquel");
        requirePrice(product.getPrice());
        requireImage(product.getImage());
    }
}