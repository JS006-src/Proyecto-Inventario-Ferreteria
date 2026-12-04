package com.mycompany.inventarioferreteria.modelo;
/*@author alexh*/
import java.time.LocalDateTime;

public class Baja {
    private final Producto item;
    private final String reason;
    private final LocalDateTime date;
    private final Usuario user;

    public Baja(Producto item, String reason, Usuario user){
        this.item = item;
        this.reason = reason;
        this.date = LocalDateTime.now();
        this.user = user;
    }

    public Producto getItem(){
        return item;
    }

    public String getReason(){
        return reason;
    }

    public LocalDateTime getDate(){
        return date;
    }

    public Usuario getUser(){
        return user;
    }
}