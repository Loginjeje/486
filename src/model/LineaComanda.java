package model;

public class LineaComanda {
    private int id;
    private int comanda_id;
    private int producte_id;
    private int quantitat;
    private double preu_unitari;
    
    public int getComanda_id() {
        return comanda_id;
    }
    public void setComanda_id(int comanda_id) {
        this.comanda_id = comanda_id;
    }
    public int getProducte_id() {
        return producte_id;
    }
    public void setProducte_id(int producte_id) {
        this.producte_id = producte_id;
    }
    public int getQuantitat() {
        return quantitat;
    }
    public void setQuantitat(int quantitat) {
        this.quantitat = quantitat;
    }
    public double getPreu_unitari() {
        return preu_unitari;
    }
    public void setPreu_unitari(double preu_unitari) {
        this.preu_unitari = preu_unitari;
    }
    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
        public LineaComanda(int id, int comanda_id, int producte_id, int quantitat, double preu_unitari) {
            this.id = id;
            this.comanda_id = comanda_id;
            this.producte_id = producte_id;
            this.quantitat = quantitat;
            this.preu_unitari = preu_unitari;
        }
            @Override
        public String toString() {
            return "Producte " + producte_id + " x" + quantitat + " (" + preu_unitari + " €)";
        }
    
}
