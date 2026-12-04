package com.mycompany.inventarioferreteria.modelo;
/*@author alexh*/
public class Usuario {
    private final String name;
    private final String pass;

    public Usuario(String name, String pass){
        this.name = name;
        this.pass = pass;
    }

    public String getName(){
        return name;
    }

    public boolean verifyPass(String attempt){
        return pass.equals(attempt);
    }
}