import java.util.List;
import java.util.Locale;

public class Carteira {
    private int[] pesosInt; // Valores de 0 a 10 (somando 10)
    private double retornoMedio;
    private double desvioPadrao;
    private double sharpeRatio;
    private double retornoReal;

    public Carteira(int[] pesosInt, List<Empresa> empresas) {
        this.pesosInt = pesosInt.clone();
        calcularMetricas(empresas);
    }

    private void calcularMetricas(List<Empresa> empresas) {
        int n = empresas.size();
        double[] retornoMensalCarteira = new double[12];
        double somaRetornos = 0.0;

        // 1. Retorno mensal da carteira (Rp,t) e Retorno Médio (Rp)
        for (int t = 0; t < 12; t++) {
            double somaMes = 0.0;
            for (int i = 0; i < n; i++) {
                double w = pesosInt[i] / 10.0;
                somaMes += w * empresas.get(i).getHistorico()[t];
            }
            retornoMensalCarteira[t] = somaMes;
            somaRetornos += somaMes;
        }
        this.retornoMedio = somaRetornos / 12.0;

        // 2. Desvio Padrão (Volatilidade)
        double somaDiferencasQuadrado = 0.0;
        for (int t = 0; t < 12; t++) {
            double diff = retornoMensalCarteira[t] - this.retornoMedio;
            somaDiferencasQuadrado += diff * diff;
        }
        this.desvioPadrao = Math.sqrt(somaDiferencasQuadrado / 12.0);

        // 3. Índice de Sharpe (SRp)
        if (this.desvioPadrao > 1e-12) {
            this.sharpeRatio = this.retornoMedio / this.desvioPadrao;
        } else {
            this.sharpeRatio = 0.0;
        }

        // 4. Retorno Real Futuro (t = 13)
        double somaFuturo = 0.0;
        for (int i = 0; i < n; i++) {
            double w = pesosInt[i] / 10.0;
            somaFuturo += w * empresas.get(i).getRetornoFuturo();
        }
        this.retornoReal = somaFuturo;
    }

    public double getFitness(boolean maximizarSharpe) {
        return maximizarSharpe ? sharpeRatio : retornoMedio;
    }

    public double getRetornoMedio() { return retornoMedio; }
    public double getSharpeRatio() { return sharpeRatio; }
    public double getRetornoReal() { return retornoReal; }

    public String getPesosFormatados() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < pesosInt.length; i++) {
            sb.append(String.format(Locale.US, "%.1f", pesosInt[i] / 10.0));
            if (i < pesosInt.length - 1) sb.append(", ");
        }
        sb.append("]");
        return sb.toString();
    }
}