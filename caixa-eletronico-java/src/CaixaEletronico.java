
import java.util.ArrayList;

/**
 * CaixaEletronico
 * Matriz cedulas[6][2]:
 *   coluna 0 = valor da cédula  (fixo: 100, 50, 20, 10, 5, 2) 
 *   coluna 1 = quantidade disponível (definida no abastecimento inicial)
 *
 * Regras do documento:
 *   Abastecimento inicial lido antes de operar pra usuario
 *   Saque prioriza notas maiores
 *   Máximo 30 cédulas por saque
 *   Mensagens: "Não Temos Notas Para Este Saque" se não for possível
 *   Mensagens: "Caixa Vazio: Chame o Operador" se cair abaixo da cota mínima
 *   Extrato das movimentações exibido ao clicar em Sair
 */
public class CaixaEletronico implements ICaixaEletronico {

    // Matriz 6x2: coluna 0 = valor da cédula, coluna 1 = quantidade
    // Quantidade começa em 0 que será preenchida no abastecimento inicial
    private int[][] cedulas = {
        {100, 0}, // indice 0 -> nota de 100 = nenhum valor
        { 50, 0}, // indice 1 -> nota de 50 = nenhum valor
        { 20, 0}, // indice 2 -> nota de 20 = nenhum valor
        { 10, 0}, // indice 3 -> nota de 10 = nenhum valor
        {  5, 0}, // indice 4 -> nota de 5 = nenhum valor
        {  2, 0} // indice 5 -> nota de 2 = nenhum valor
    };

    // Cota mínima: se o total cair abaixo disso, o caixa bloqueia
    private int cotaMinima = 0;

    // Indica que trava o sistema
    private boolean caixaBloqueado = false;

    // Histórico de operações para o extrato final (exibido ao clicar em Sair)
    private ArrayList<String> historico = new ArrayList<>();

    // Soma dos saques
    private int totalSacado = 0;


    // ABASTECER:
    // Chamado pela GUI no abastecimento inicial.
    // Define a quantidade de notas de cada tipo antes de operar.
    public void abastecer(int indice, int quantidade) {
        if (indice >= 0 && indice < cedulas.length && quantidade >= 0) {
            cedulas[indice][1] = quantidade; // atualiza quantidade
        }
    }


    // pegaValorTotalDisponivel  (interface)
    // retorna o valor total em reais dentro do caixa
    @Override // método está sobrescrevendo outro
    public String pegaValorTotalDisponivel() {
        return "Valor total disponivel no caixa: R$ " + calcularTotal();
    }


    // SACAR (interface)
    // Algoritmo greedy: prioriza notas maiores.
    // Regras:
    //   Caixa bloqueado Mensagem -→ "Caixa Vazio: Chame o Operador"
    //   Não consegue montar o valor Mensagem -→ "Não Temos Notas Para Este Saque"
    //   Mais de 30 cédulas Mensagem -→ "Não Temos Notas Para Este Saque"
    //   Após saque, verifica cota mínima
    @Override
    public String sacar(Integer valor) {

        // Verifica se o caixa está bloqueado pela cota mínima
        if (caixaBloqueado) {
            return "Caixa Vazio: Chame o Operador";
        }

        // Validação de valor que deve ser positivo
        if (valor <= 0) {
            return "Valor invalido para saque.";
        }

        // Verifica saldo, se haver saldo suficiente no caixa para saque
        if (valor > calcularTotal()) {
            return "Não Temos Notas Para Este Saque";
        }

        // Algoritmo greedy: tenta usar as notas maiores primeiro
        int valorRestante    = valor;
        int totalNotasUsadas = 0;
        int[] notasUsadas    = new int[cedulas.length];
        // Algoritmo greedy
        for (int i = 0; i < cedulas.length; i++) {
            int valorCedula   = cedulas[i][0]; // ex: 100, 50, 20...
            int qtdDisponivel = cedulas[i][1]; // quantas existem no caixa

            if (valorRestante >= valorCedula && qtdDisponivel > 0) {
                // Quantas notas desse valor precisamos?
                int qtdNecessaria = valorRestante / valorCedula;
                // Usa o menor entre o necessário e o disponível
                int qtdUsar = Math.min(qtdNecessaria, qtdDisponivel);

                notasUsadas[i]    = qtdUsar;
                valorRestante    -= qtdUsar * valorCedula;
                totalNotasUsadas += qtdUsar;
            }
        }

        // Se ainda sobrou valor, não foi possível montar o saque com as notas disponíveis
        if (valorRestante != 0) {
            return "Não Temos Notas Para Este Saque...";
        }

        // Limite de 30 cédulas por saque 
        if (totalNotasUsadas > 30) {
            return "Não Temos Notas Para Este Saque...";
        }

        // Desconta as notas usadas da matriz, atualizando estoque
        for (int i = 0; i < cedulas.length; i++) {
            cedulas[i][1] -= notasUsadas[i];
        }

        // Registra o histórico para o extrato
        totalSacado += valor;
        historico.add("Saque: R$ " + valor + "  |  Saldo restante no caixa: R$ " + calcularTotal());

        // Verifica se atingiu a cota mínima após o saque
        if (calcularTotal() <= cotaMinima) {
            caixaBloqueado = true;
            historico.add("** Caixa atingiu a cota minima — operacao bloqueada **");
        }

        // Monta a resposta com as notas que serão entregues ao cliente
        StringBuilder resposta = new StringBuilder();// Montar uma string grande de forma eficiente
        resposta.append("Saque realizado com sucesso!!!\n\n");
        resposta.append("Cedulas entregues:\n");
        for (int i = 0; i < cedulas.length; i++) { // Percorre todas as cédulas (100, 50, 20, 10, 5, 2)
            if (notasUsadas[i] > 0) {
                resposta.append("  R$ ")
                        .append(cedulas[i][0]) // valor da cédula (ex: 100)
                        .append("  x  ")
                        .append(notasUsadas[i])	// quantidade usada dessa cédula
                        .append(" notas\n");	// quebra de linha
            }
        }
        // Total de cédulas utilizadas no saque
        resposta.append("\nTotal de cedulas entregues: ").append(totalNotasUsadas);
        // Saldo restante no caixa após o saque
        resposta.append("\nSaldo restante no caixa:    R$ ").append(calcularTotal());

        // Avisa se o caixa acabou de ser bloqueado após este saque
        if (caixaBloqueado) {
            resposta.append("\n\nCaixa Vazio: Chame o Operador");
        }
        // Converte StringBuilder em String final e retorna
        return resposta.toString();
    }


    // pegaRelatorioCedulas  (interface)
    // Exibe a matriz completa: valor e quantidade de cada cédula
    @Override
    public String pegaRelatorioCedulas() {
        StringBuilder resposta = new StringBuilder(); // StringBuilder para montar uma string grande de forma eficiente
        resposta.append("=== Relatorio de Cedulas ===\n\n");
        resposta.append(String.format("%-12s %s%n", "Cedulas:", "Quantidade:"));
        resposta.append("---------------------------\n");
        // Percorre todas as cédulas da matriz
        for (int[] cedula : cedulas) {
            resposta.append(String.format("R$ %-9d %d notas%n",
                cedula[0], cedula[1]));
        }
        // mostra o total que tem no caixa
        resposta.append("---------------------------\n");
        resposta.append("Total disponivel no caixa: R$ ").append(calcularTotal());
        return resposta.toString();
    }


    // reposicaoCedulas  (interface)
    // Adiciona cédulas de um determinado valor ao caixa.
    // Desbloqueia o caixa se total passar da cota mínima.
    @Override
    public String reposicaoCedulas(Integer cedula, Integer quantidade) {

        // Verifica se o valor da cédula é válido (2, 5, 10, 20, 50 ou 100)
        int indice = -1; // Inicializa com -1 (valor inválido) indicando que ainda não encontramos a cédula
        for (int i = 0; i < cedulas.length; i++) { // Percorre a matriz
            if (cedulas[i][0] == cedula) {
                indice = i;
                break;
            }
        }
        // Caso não encontre a cédula (índice continua -1), retorna erro
        if (indice == -1) {
            return "Cedula de R$ " + cedula
                + " invalida. Use: 2, 5, 10, 20, 50 ou 100.";
        }
        // Valida se a quantidade é válida (não pode ser zero ou negativa)
        if (quantidade <= 0) {
            return "Quantidade invalida para reposicao.";
        }

        // Adiciona a quantidade a coluna 1 da matriz
        cedulas[indice][1] += quantidade;

        // Se o caixa estava bloqueado e agora tem dinheiro suficiente, desbloqueado automaticamente
        if (caixaBloqueado && calcularTotal() > cotaMinima) {
            caixaBloqueado = false;
            historico.add("Reposicao de cedulas — caixa desbloqueado.");
        }
        // Registra a operação no histórico (para o extrato)
        historico.add("Reposicao: " + quantidade + "x R$ " + cedula + "  |  Saldo no caixa: R$ " + calcularTotal());

        return "Reposicao realizada com sucesso!\n"
            + quantidade + " notas de R$ " + cedula + " adicionadas.\n"
            + "Total atual no caixa é de: R$ " + calcularTotal();
    }


    // armazenaCotaMinima  (interface)
    // Define o valor mínimo para o caixa continuar operando.
    // Se o total já estiver abaixo, bloqueia imediatamente.
    @Override
    public String armazenaCotaMinima(Integer minimo) {
        // Validação: não pode ser negativo
        if (minimo < 0) {
            return "Cota minima invalida.";
        }
        // Atualiza o valor da cota mínima
        this.cotaMinima = minimo;

        // Verifica se o caixa já está abaixo da nova cota, bloqueia imediatamente
        if (calcularTotal() <= cotaMinima) {
            caixaBloqueado = true;
            return "Cota minima definida: R$ " + minimo
                + "\nAtencao: caixa ja esta abaixo da cota!!!\n"
                + "Caixa está Vazio: Chame o Operador";
        }
        // Caso contrário continua operando normalmente
        return "Cota minima definida: R$ " + minimo
            + "\nCaixa continuara operando normalmente, até atingir o minimo.";
    }


    // gerarExtrato
    // Chamado ao clicar em Sair na GUI.
    // Exibe todas as operações da sessão e o total sacado.
    public String gerarExtrato() {
        StringBuilder extrato = new StringBuilder();
        extrato.append("========== EXTRATO FINAL ==========\n\n");
        // Se nenhuma operação foi feita
        if (historico.isEmpty()) {
            extrato.append("  Nenhuma operacao realizada nesta sessao.\n");
        } else {
            // Percorre todas as operações registradas
            for (String operacao : historico) {
                extrato.append("  ").append(operacao).append("\n"); // Adiciona cada operação no extrato
            }
        }

        extrato.append("\n-----------------------------------\n");
        extrato.append("Total sacado nesta sessao: R$ ").append(totalSacado).append("\n");
        extrato.append("Saldo restante no caixa:   R$ ").append(calcularTotal()).append("\n");
        extrato.append("----------------------------------");

        return extrato.toString(); // Texto final
    }


    // Metodo auxiliar calcularTotal
    // Soma (valor × quantidade) de todas as cédulas.
    private int calcularTotal() {
        int total = 0;
        for (int[] c : cedulas) {
            total += c[0] * c[1]; // valor da nota * quantidade disponível
        }
        return total;
    }


    // MAIN
    // Ponto de entrada do programa.
    // Instancia CaixaEletronico e abre a GUI.
    public static void main(String[] args) {
        GUI janela = new GUI(CaixaEletronico.class);
        janela.show();
    }
}