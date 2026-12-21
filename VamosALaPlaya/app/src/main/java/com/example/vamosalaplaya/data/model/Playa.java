package com.example.vamosalaplaya.data.model;

public class Playa {

    //Atributos de una Playa: id, nombre, ubicacion, imagenResId, estadoBandera, temperatura,viento, probabilidadLluvia, esFavorita
    private String id;
    private String nombre;
    private String ubicacion;
    private int imagenResId;
    private String estadoBandera;
    private String temperatura;
    private String viento;
    private String probabilidadLluvia;
    private boolean esFavorita;

    //Constructor
    public Playa(String id, String nombre, String ubicacion,
                 int imagenResId, String estadoBandera, String temperatura,
                 String viento, String probabilidadLluvia, boolean esFavorita){
        this.id = id;
        this.nombre = nombre;
        this.ubicacion = ubicacion;
        this.imagenResId = imagenResId;
        this.estadoBandera = estadoBandera;
        this.temperatura = temperatura;
        this.viento = viento;
        this.probabilidadLluvia = probabilidadLluvia;
        this.esFavorita = esFavorita;
    }

    public String getId(){return id;}
    public String getNombre(){return nombre;}
    public String getUbicacion(){return ubicacion;}
    public int getImagenResId(){return imagenResId;}
    public String getEstadoBandera(){return estadoBandera;}
    public String getTemperatura(){return temperatura;}
    public String getViento(){return viento;}
    public String getProbabilidadLluvia(){return probabilidadLluvia;}
    public boolean isFavorita(){return esFavorita;}

    public void setEsFavorita(boolean esFavorita){this.esFavorita = esFavorita;}


}
