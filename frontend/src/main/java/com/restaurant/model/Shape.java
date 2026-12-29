package com.restaurant.model;

// clasa Circle pentru obstacole si mese
// scris 18 Nov Big 26
// modificat in data de 13 Dec Big 26
// am schimbat din interfata in clasa abstracta
public abstract class Shape {
    private Long id;

    private String nume = null;

    public Long getId() {
        return id;
    }

    public String getNume() {
        return nume;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setNume(String nume) {
        this.nume = nume;
    }
    
    // scris 18 Nov Big 26
    public abstract boolean seSuprapune(Shape alta);
    // scris 18 Nov Big 26
    public abstract boolean esteInInterior(double lungime, double latime); 
    // scris 19 Nov Big 26
    public abstract boolean continePunct(double x, double y);
    // scris 28 Nov Big 26
    public abstract Shape copy();
    // scris 28 Nov Big 26
    public abstract void muta(double dx, double dy);
    // scris 28 Nov Big 26 
    public abstract void actualizeazaGeometrie(Shape altaForma);

    // metoda ce verifica daca un punct e in interiorul formei noastre
    // scris 19 nov Big 26
    public boolean continePunct(Point point)
    {
        if (point == null) 
            return false;
        
        return continePunct(point.getX(), point.getY());
    }
}
