package model;

public class Descompte {
    private int id;
    private int producte_id;
     private String tipus;
    private double valor;
    
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public int getProducte_id() {
        return producte_id;
    }
    public void setProducte_id(int producte_id) {
        this.producte_id = producte_id;
    }
    public double getValor() {
        return valor;
    }
    public void setValor(double valor) {
        this.valor = valor;
    }
    public String getTipus() {
        return tipus;
    }
    public void setTipus(String tipus) {
        this.tipus = tipus;
    }
    public Descompte(int id, int producte_id, double valor, String tipus) {
        this.id = id;
        this.producte_id = producte_id;
        this.tipus = tipus;
        this.valor = valor;
    }

    @Override
    public String toString() {
        return "Descompte [id=" + id + ", producte_id=" + producte_id + ", valor=" + valor + ", tipus=" + tipus
                + ", getId()=" + getId() + ", getProducte_id()=" + getProducte_id() + ", getValor()=" + getValor()
                + ", getTipus()=" + getTipus() + ", getClass()=" + getClass() + ", hashCode()=" + hashCode()
                + ", toString()=" + super.toString() + "]";
    }
    
}
