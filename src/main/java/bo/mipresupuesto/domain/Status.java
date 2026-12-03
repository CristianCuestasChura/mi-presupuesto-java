package bo.mipresupuesto.domain;

public enum Status {
    OK("OK"), CERCA_DEL_LIMITE("CERCA DEL LÍMITE"), EXCEDIDO("EXCEDIDO"),
    SIN_PRESUPUESTO("SIN PRESUPUESTO");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
