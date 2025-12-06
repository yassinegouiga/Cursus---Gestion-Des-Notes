package miniprojet.model;

public class Module {
    private int id;
    private String nomModule;
    private int coefficient;

    public Module(int id, String nomModule, int coefficient) {
        this.id = id;
        this.nomModule = nomModule;
        this.coefficient = coefficient;
    }


    public Module(String nomModule, int coefficient) {
        this.nomModule = nomModule;
        this.coefficient = coefficient;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNomModule() { return nomModule; }
    public void setNomModule(String nomModule) { this.nomModule = nomModule; }

    public int getCoefficient() { return coefficient; }
    public void setCoefficient(int coefficient) { this.coefficient = coefficient; }

    @Override
    public String toString() {
        return this.nomModule;
    }
}