package es.amonmed.pr32.carta.models;

public class Cartas {
    private final Tipo tipo;
    private final String color;
    private final Integer numero;

        // Carta numérica
        public Cartas(int numero, String color) {
            this.tipo = Tipo.NUMERICO;
            this.color = color;
            this.numero = numero;
        }

        // Carta especial o comodín
        public Cartas(Tipo tipo, String color) {
            this.tipo = tipo;
            this.color = color;
            this.numero = null;
        }

        public Tipo getTipo() {
            return tipo;
        }

        public String getColor() {
            return color;
        }

        public Integer getNumero() {
            return numero;
        }
}
