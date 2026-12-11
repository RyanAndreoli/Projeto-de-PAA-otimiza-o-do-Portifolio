import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Otimizadores {

    private static Carteira melhorCarteiraFB;

    // ==================== 1. FORÇA BRUTA ====================
    public static Carteira resolverForcaBruta(List<Empresa> empresas, boolean maximizarSharpe) {
        melhorCarteiraFB = null;
        int n = empresas.size();
        gerarCombinacoes(0, 10, new int[n], empresas, maximizarSharpe);
        return melhorCarteiraFB;
    }

    private static void gerarCombinacoes(int indice, int restante, int[] pesosAtual,
                                         List<Empresa> empresas, boolean maximizarSharpe) {
        // Caso base: última empresa recebe tudo o que sobrou para fechar 100% (10)
        if (indice == empresas.size() - 1) {
            pesosAtual[indice] = restante;
            Carteira candidata = new Carteira(pesosAtual, empresas);

            if (melhorCarteiraFB == null ||
                candidata.getFitness(maximizarSharpe) > melhorCarteiraFB.getFitness(maximizarSharpe)) {
                melhorCarteiraFB = candidata;
            }
            return;
        }

        // Testa alocar de 0 até o restante disponível para a empresa atual
        for (int p = 0; p <= restante; p++) {
            pesosAtual[indice] = p;
            gerarCombinacoes(indice + 1, restante - p, pesosAtual, empresas, maximizarSharpe);
        }
    }

    // ==================== 2. ALGORITMO GENÉTICO ====================
    public static Carteira resolverAlgoritmoGenetico(List<Empresa> empresas, boolean maximizarSharpe) {
        int n = empresas.size();
        int tamanhoPopulacao = 100;
        int numGeracoes = 250;
        double taxaMutacao = 0.25;
        Random random = new Random(42); // Seed fixa para facilitar seus testes

        // 1. População Inicial
        List<int[]> populacao = new ArrayList<>();
        for (int i = 0; i < tamanhoPopulacao; i++) {
            populacao.add(criarIndividuoValido(n, random));
        }

        Carteira melhorGlobal = new Carteira(populacao.get(0), empresas);

        // 2. Ciclo Evolutivo
        for (int g = 0; g < numGeracoes; g++) {
            List<int[]> novaPopulacao = new ArrayList<>();

            // Elitismo: garante que a melhor solução não se perca
            int[] elite = encontrarMelhorCromossomo(populacao, empresas, maximizarSharpe);
            novaPopulacao.add(elite.clone());

            while (novaPopulacao.size() < tamanhoPopulacao) {
                int[] pai1 = selecaoTorneio(populacao, empresas, maximizarSharpe, random);
                int[] pai2 = selecaoTorneio(populacao, empresas, maximizarSharpe, random);

                int[] filho = cruzar(pai1, pai2, random);

                if (random.nextDouble() < taxaMutacao) {
                    mutar(filho, random);
                }

                Carteira cFilho = new Carteira(filho, empresas);
                if (cFilho.getFitness(maximizarSharpe) > melhorGlobal.getFitness(maximizarSharpe)) {
                    melhorGlobal = cFilho;
                }

                novaPopulacao.add(filho);
            }
            populacao = novaPopulacao;
        }

        return melhorGlobal;
    }

    private static int[] criarIndividuoValido(int n, Random random) {
        int[] ind = new int[n];
        // Distribui 10 fatias de 10% aleatoriamente
        for (int i = 0; i < 10; i++) {
            ind[random.nextInt(n)]++;
        }
        return ind;
    }

    private static int[] encontrarMelhorCromossomo(List<int[]> pop, List<Empresa> empresas, boolean maximizarSharpe) {
        int[] melhor = pop.get(0);
        double melhorFit = new Carteira(melhor, empresas).getFitness(maximizarSharpe);

        for (int[] ind : pop) {
            double fit = new Carteira(ind, empresas).getFitness(maximizarSharpe);
            if (fit > melhorFit) {
                melhorFit = fit;
                melhor = ind;
            }
        }
        return melhor;
    }

    private static int[] selecaoTorneio(List<int[]> pop, List<Empresa> empresas, boolean maximizarSharpe, Random random) {
        int[] a = pop.get(random.nextInt(pop.size()));
        int[] b = pop.get(random.nextInt(pop.size()));
        double fitA = new Carteira(a, empresas).getFitness(maximizarSharpe);
        double fitB = new Carteira(b, empresas).getFitness(maximizarSharpe);
        return (fitA >= fitB) ? a : b;
    }

    private static int[] cruzar(int[] pai1, int[] pai2, Random random) {
        int n = pai1.length;
        int[] filho = new int[n];
        int pontoCorte = random.nextInt(n);
        int soma = 0;

        for (int i = 0; i < n; i++) {
            filho[i] = (i < pontoCorte) ? pai1[i] : pai2[i];
            soma += filho[i];
        }

        // Reparo: ajusta o vetor caso a soma não seja exatamente 10
        while (soma > 10) {
            int pos = random.nextInt(n);
            if (filho[pos] > 0) {
                filho[pos]--;
                soma--;
            }
        }
        while (soma < 10) {
            int pos = random.nextInt(n);
            filho[pos]++;
            soma++;
        }
        return filho;
    }

    private static void mutar(int[] ind, Random random) {
        int n = ind.length;
        int tirarDe = random.nextInt(n);
        int colocarEm = random.nextInt(n);

        if (tirarDe != colocarEm && ind[tirarDe] > 0) {
            ind[tirarDe]--;
            ind[colocarEm]++;
        }
    }
}