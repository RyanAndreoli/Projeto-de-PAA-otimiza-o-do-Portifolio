import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws FileNotFoundException {
        Scanner scanner = (args.length > 0) ? new Scanner(new File(args[0])) : new Scanner(System.in);
        scanner.useLocale(Locale.US); // Garante leitura de ponto decimal (ex: 0.025)

        if (!scanner.hasNextInt()) {
            System.out.println("Entrada invalida.");
            return;
        }

        int n = scanner.nextInt();
        List<Empresa> empresas = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            String codigo = scanner.next();
            double[] historico = new double[12];
            for (int t = 0; t < 12; t++) {
                historico[t] = scanner.nextDouble();
            }
            double futuro = scanner.nextDouble();
            empresas.add(new Empresa(codigo, historico, futuro));
        }
        scanner.close();

        // Executa Abordagem 1: Maximização de Retorno Médio
        executarAbordagem("Abordagem 1 - Maximização de Retorno Médio (Rp)", empresas, false);

        // Executa Abordagem 2: Maximização do Índice de Sharpe
        executarAbordagem("Abordagem 2 - Maximização do Índice de Sharpe (SRp)", empresas, true);
    }

    private static void executarAbordagem(String titulo, List<Empresa> empresas, boolean maximizarSharpe) {
        System.out.println("============================================================");
        System.out.println(titulo);
        System.out.println("============================================================");

        // 1. Força Bruta
        long inicioFB = System.nanoTime();
        Carteira resFB = Otimizadores.resolverForcaBruta(empresas, maximizarSharpe);
        double tempoFB = (System.nanoTime() - inicioFB) / 1_000_000.0;
        imprimir("Força Bruta", resFB, tempoFB);

        // 2. Algoritmo Genético
        long inicioAG = System.nanoTime();
        Carteira resAG = Otimizadores.resolverAlgoritmoGenetico(empresas, maximizarSharpe);
        double tempoAG = (System.nanoTime() - inicioAG) / 1_000_000.0;
        imprimir("Algoritmo Genético", resAG, tempoAG);

        System.out.println();
    }

    private static void imprimir(String estrategia, Carteira c, double tempoMs) {
        System.out.println("-> Estratégia: " + estrategia);
        System.out.println("   Pesos Alocados       : " + c.getPesosFormatados());
        System.out.printf(Locale.US, "   Retorno Histórico (Rp): %.4f (%.2f%%)\n", c.getRetornoMedio(), c.getRetornoMedio() * 100);
        System.out.printf(Locale.US, "   Sharpe Ratio (SRp)   : %.4f\n", c.getSharpeRatio());
        System.out.printf(Locale.US, "   Retorno Real (Rreal) : %.4f (%.2f%%)\n", c.getRetornoReal(), c.getRetornoReal() * 100);
        System.out.printf(Locale.US, "   Tempo de Execução    : %.3f ms\n", tempoMs);
    }
}