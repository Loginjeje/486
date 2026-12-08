package model;

public class Comanda {
    private int id;
    private int client_id;
    private String data;
    private double total;

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public int getClient_id() {
        return client_id;
    }
    public void setClient_id(int client_id) {
        this.client_id = client_id;
    }
    public String getData() {
        return data;
    }
    public void setData(String data) {
        this.data = data;
    }
    public double getTotal() {
        return total;
    }
    public void setTotal(double total) {
        this.total = total;
    }

    public Comanda(int id, int client_id, String data, double total) {
        this.id = id;
        this.client_id = client_id;
        this.data = data;
        this.total = total;
    }

    @Override
    public String toString() {
        return "Comanda [id=" + id + ", client_id=" + client_id + ", data=" + data + ", total=" + total + "]";
    }
}
