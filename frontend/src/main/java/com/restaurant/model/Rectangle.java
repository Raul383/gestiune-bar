package com.restaurant.model;

public class Rectangle implements Shape{
    private Point corner1;
    private Point corner2;

        // constructori pentru diferite definitii ale obiectelor noastre 

    public Rectangle(Point newPoint1, Point newPoint2){
        this.corner1 = newPoint1;
        this.corner2 = newPoint2;
    }
    public Rectangle(double corner1X, double corner1Y, double corner2X, double corner2Y){
        this.corner1 = new Point(corner1X, corner1Y);
        this.corner2 = new Point(corner2X, corner2Y);
    }
    public Rectangle(Point newPoint1, double corner2X, double corner2Y){
        this.corner1 = newPoint1;
        this.corner2 = new Point(corner2X, corner2Y);
    }
    public Rectangle(double corner1X, double corner1Y, Point newPoint2){
        this.corner1 = new Point(corner1X, corner1Y);
        this.corner2 = newPoint2;
    }

    // functii de ajutor
    // scris 18 Nov Big 26
    protected double xMin() { return Math.min(corner1.getX(), corner2.getX()); }
    protected double xMax() { return Math.max(corner1.getX(), corner2.getX()); }
    protected double yMin() { return Math.min(corner1.getY(), corner2.getY()); }
    protected double yMax() { return Math.max(corner1.getY(), corner2.getY()); }

        // metoda esteInInterior verifica daca elementul (care implementeaza Shape) este in interiorul restaurantului (ca de nu da eroare (p.s. mult spus eroare dar nu returneaza true))
        // scris 18 Nov Big 26
        // modificat 26 Nov Big 26 : am pus returnedValue sa fie mai usor pentru debugging in viitor
    @Override
    public boolean esteInInterior(double lungime, double inaltime) {
        boolean returnedValue;
        
        returnedValue = xMin() >= 0 && yMin() >= 0
                    && xMax() <= lungime && yMax() <= inaltime;

        return returnedValue;
    }

    // 	metoda seSuprapune verifica daca elementele (care implementeaza Shape) sunt Suprapuse (ca de nu da eroare)
    // scris 18 Nov Big 26
    // modificat 26 Nov Big 26 : am pus returnedValue sa fie mai usor pentru debugging in viitor

    @Override
    public boolean seSuprapune(Shape alta) {
        boolean returnedValue;

        if (alta instanceof Rectangle r) {
            returnedValue = seSuprapuneDreptunghi(r);
        }else if (alta instanceof Circle c) {
            returnedValue = c.seSuprapune(this);   // delegi cercului (el știe dreptunghi)
        } else{
            throw new IllegalArgumentException("Formă necunoscută: " + alta.getClass());
        }

        return returnedValue;
    }

    // metoda ce verifica daca un punct e in interiorul formei noastre
    // scris 18 Nov Big 26
    // modificat 26 Nov Big 26 : am pus returnedValue sa fie mai usor pentru debugging in viitor
    @Override
    public boolean continePunct(double x, double y) {

        boolean returnedValue;

        returnedValue = x >= xMin() && x <= xMax()
                     && y >= yMin() && y <= yMax();

        return returnedValue;
    }

    // metoda facuta sa se mute Dreptunghiul
    // scris 28 NOV BIG 26
    @Override
    public void muta(double dx, double dy) {
        corner1 = new Point(
            corner1.getX() + dx,
            corner1.getY() + dy
        );

        corner2 = new Point(
            corner2.getX() + dx,
            corner2.getY() + dy
        );
    }

    // metoda facuta sa se copieze Dreptunghiul
    // scris 28 NOV BIG 26
    @Override
    public Shape copy() {
        return new Rectangle(
            new Point(corner1.getX(), corner1.getY()),
            new Point(corner2.getX(), corner2.getY())
        );
    }

    @Override
    public void actualizeazaGeometrie(Shape altaForma) {

        if (!(altaForma instanceof Rectangle dreptunghi)) {
            throw new IllegalArgumentException(
                "Nu se poate actualiza un dreptunghi cu alt tip de forma."
            );
        }

        this.corner1 = new Point(
            dreptunghi.getCorner1().getX(),
            dreptunghi.getCorner1().getY()
        );

        this.corner2 = new Point(
            dreptunghi.getCorner2().getX(),
            dreptunghi.getCorner2().getY()
        );
    }

    // 	metoda verifica daca se suprapune forma noastra (Rectangle) cu o alta forma Rectangle
    // scris 18 Nov Big 26

    public boolean seSuprapuneDreptunghi(Rectangle r) {
        return !(xMax() <= r.xMin() || xMin() >= r.xMax()
                || yMax() <= r.yMin() || yMin() >= r.yMax());
    }

    public Point getCorner1()
    {
        return corner1;
    }

    public Point getCorner2() 
    {
        return corner2;
    }

    // Getter scris in 26 Nov Big 26
    public double getXMin() {
        return xMin();
    }

    // Getter scris in 26 Nov Big 26
    public double getXMax() {
        return xMax();
    }

    // Getter scris in 26 Nov Big 26
    public double getYMin() {
        return yMin();
    }

    // Getter scris in 26 Nov Big 26
    public double getYMax() {
        return yMax();
    }

    // Getter scris in 26 Nov Big 26
    public double getLength() {
        return yMax() - yMin();
    }

    // Getter scris in 26 Nov Big 26
    public double getWidth() {
        return xMax() - xMin();
    }

    // Setter scris in 28 Nov Big 26
    public void setDimensions(double lungime, double latime) {
        double centruX = (xMin() + xMax()) / 2;
        double centruY = (yMin() + yMax()) / 2;

        this.corner1 = new Point(
            centruX - lungime / 2,
            centruY - latime / 2
        );

        this.corner2 = new Point(
            centruX + lungime / 2,
            centruY + latime / 2
        );
    }

}

//Author: Ash
