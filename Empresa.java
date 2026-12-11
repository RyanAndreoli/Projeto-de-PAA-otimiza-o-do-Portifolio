public class Empresa {
    private String codigo;
    private double[] historico; // 12 meses
    private double retornoFuturo; // 13º mês

    public Empresa(String codigo, double[] historico, double retornoFuturo) {
        this.codigo = codigo;
        this.historico = historico;
        this.retornoFuturo = retornoFuturo;
    }

    public String getCodigo() { return codigo; }
    public double[] getHistorico() { return historico; }
    public double getRetornoFuturo() { return retornoFuturo; }
}