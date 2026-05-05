
import javax.swing.*;
// É a biblioteca principal para criar janelas e interfaces gráficas em Java.
// Importa todos os componentes visuais do Swing: JFrame, JButton, JPanel, etc.

import java.awt.*;
// Usada para definir tamanho, posição e organização dos componentes na tela.
//Importa classes de layout e aparência visual: Color, Font, Dimension, etc pra deixar mias bonito.

import java.lang.reflect.Constructor; 
//Usada aqui para instanciar o CaixaEletronico de forma dinâmica.
//Importa a classe Constructor, que permite criar um objeto de uma classe sem chamá-la diretamente pelo nome.

import java.lang.reflect.Method;
//Usada aqui para chamar abastecer() e gerarExtrato()
//que não estão na interface ICaixaEletronico mas existem na classe CaixaEletronico.
//Importa a classe Method, que permite chamar um método de um objeto sem chamá-lo diretamente pelo nome.


/*
 * GUI
 * Interface gráfica do caixa eletrônico.
 * Ao abrir, exibe uma tela de abastecimento inicial.
 * Só libera os botões após o abastecimento ser confirmado.
*/
public class GUI {

    // Janela principal
    private JFrame frame;

    // Instância de ICaixaEletronico usada pra chamar os métodos da interface
    private ICaixaEletronico caixa;

    // Referência ao objeto real para chamar abastecer() e gerarExtrato()
    // Não esta na interface,por isso precisamos do objeto diretamente
    private Object instancia;

    // Botões guardados para habilitar/desabilitar conforme o estado do caixa
    private JButton btnSaque;
    private JButton btnRelatorio;
    private JButton btnValorTotal;
    private JButton btnReposicao;
    private JButton btnCotaMinima;
    private JButton btnSair;


    // CONSTRUTOR
    // Recebe a classe CaixaEletronico, instancia via reflection
    // Montando a janela principal
    public GUI(Class<?> classe) {
        try {
            // Instancia CaixaEletronico dinamicamente
            Constructor<?> construtor = classe.getDeclaredConstructor();
            construtor.setAccessible(true);
            instancia = construtor.newInstance();
            this.caixa = (ICaixaEletronico) instancia;
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null,
                "Erro ao instanciar a classe: " + e.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        construirJanela();
    }


    // CONSTRUIRJANELA
    // Monta todos os componentes visuais da janela
    private void construirJanela() {

        frame = new JFrame("Caixa eletronico");
        frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        frame.setSize(280, 320);
        frame.setResizable(false);
        frame.setLocationRelativeTo(null); // centraliza na tela

        // Painel principal com layout vertical
        JPanel painel = new JPanel();
        painel.setLayout(new BoxLayout(painel, BoxLayout.Y_AXIS));
        painel.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // MÓDULO DO CLIENTE:
        painel.add(criarLabel("Modulo do Cliente:"));
        painel.add(Box.createVerticalStrut(4));
        btnSaque = criarBotao("Efetuar Saque", e -> acaoEfetuarSaque());
        painel.add(btnSaque);
        painel.add(Box.createVerticalStrut(8));

        // MÓDULO DO ADMINISTRADOR:
        painel.add(criarLabel("Modulo do Administrador:"));
        painel.add(Box.createVerticalStrut(4));
        btnRelatorio  = criarBotao("Relatorio de Cedulas",   e -> acaoRelatorioCedulas());
        btnValorTotal = criarBotao("Valor total disponivel", e -> acaoValorTotal());
        btnReposicao  = criarBotao("Reposicao de Cedulas",   e -> acaoReposicao());
        btnCotaMinima = criarBotao("Cota Minima",            e -> acaoCotaMinima());
        painel.add(btnRelatorio);
        painel.add(Box.createVerticalStrut(4));
        painel.add(btnValorTotal);
        painel.add(Box.createVerticalStrut(4));
        painel.add(btnReposicao);
        painel.add(Box.createVerticalStrut(4));
        painel.add(btnCotaMinima);
        painel.add(Box.createVerticalStrut(8));

        // MÓDULO DE AMBOS:
        painel.add(criarLabel("Modulo de Ambos:"));
        painel.add(Box.createVerticalStrut(4));
        btnSair = criarBotao("Sair", e -> acaoSair());
        painel.add(btnSair);

        frame.setContentPane(painel);

        // Intercepta o X da janela para mostrar extrato antes de fechar
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent e) {
                acaoSair();
            }
        });
    }


    // SHOW
    // Torna a janela visível e dispara o abastecimento inicial.
    public void show() {
        frame.setVisible(true);
        // Executa o abastecimento inicial logo ao abrir o programa
        SwingUtilities.invokeLater(() -> acaoAbastecimentoInicial());
    }


    // ABASTECIMENTO INICIAL:
    // Exibida uma única vez ao abrir o programa.
    // Pede ao usuário a quantidade de notas de cada tipo.
    // Só libera os botões após confirmar.
    private void acaoAbastecimentoInicial() {

        // Desabilita todos os botões enquanto não abastecer
        setTodosBotoesHabilitados(false);

        // Valores das cédulas na ordem da matriz
        int[] valores = {100, 50, 20, 10, 5, 2};

        // Cria formulário com um campo para cada tipo de nota
        JPanel painelForm = new JPanel(new GridLayout(6, 2, 8, 6));
        JTextField[] campos = new JTextField[6];

        for (int i = 0; i < valores.length; i++) {
            painelForm.add(new JLabel("Notas de R$ " + valores[i] + ":"));
            campos[i] = new JTextField("0", 5);
            painelForm.add(campos[i]);
        }

        // Exibe o formulário de abastecimento
        int resultado = JOptionPane.showConfirmDialog(
            frame, painelForm,
            "Abastecimento Inicial do Caixa",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        // Se o usuário cancelar, pergunta se quer fechar o programa
        if (resultado != JOptionPane.OK_OPTION) {
            int confirmar = JOptionPane.showConfirmDialog(frame,
                "O abastecimento inicial e obrigatorio.\nDeseja fechar o programa?",
                "Atencao", JOptionPane.YES_NO_OPTION);
            if (confirmar == JOptionPane.YES_OPTION) {
                System.exit(0);
            } else {
                acaoAbastecimentoInicial(); // pede de novo
                return;
            }
        }

        // Lê as quantidades e chama abastecer() para cada tipo de nota
        try {
            for (int i = 0; i < campos.length; i++) {
                int qtd = Integer.parseInt(campos[i].getText().trim());
                if (qtd < 0) qtd = 0;

                // Chama abastecer() via reflection pois não está na interface
                Method abastecer = instancia.getClass()
                    .getMethod("abastecer", int.class, int.class);
                abastecer.invoke(instancia, i, qtd);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(frame,
                "Digite apenas numeros inteiros. Tente novamente.",
                "Erro", JOptionPane.ERROR_MESSAGE);
            acaoAbastecimentoInicial(); // pede de novo em caso de erro
            return;
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(frame,
                "Erro no abastecimento: " + ex.getMessage(),
                "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Abastecimento concluído
        // Habilita todos os botões
        setTodosBotoesHabilitados(true);
        exibirMensagem(
            "Caixa abastecido com sucesso!\n\n" + caixa.pegaValorTotalDisponivel(),
            "Abastecimento Concluido"
        );
    }


    // EFETUAR SAQUE
    // Pede o valor ao usuário e chama caixa.sacar()
    private void acaoEfetuarSaque() {
        String entrada = JOptionPane.showInputDialog(frame,
            "Digite o valor do saque (R$):", "Efetuar Saque",
            JOptionPane.PLAIN_MESSAGE);

        if (entrada == null) return; // usuário cancelou

        try {
            int valor = Integer.parseInt(entrada.trim());
            String resultado = caixa.sacar(valor);
            exibirMensagem(resultado, "Resultado do Saque");

            // Se o caixa foi bloqueado, desabilita o botão de saque
            if (resultado.contains("Caixa Vazio")) {
                btnSaque.setEnabled(false);
            }
        } catch (NumberFormatException ex) {
            exibirErro("Digite um numero inteiro valido.");
        }
    }


    // RELATÓRIO DE CÉDULAS
    private void acaoRelatorioCedulas() {
        exibirMensagem(caixa.pegaRelatorioCedulas(), "Relatorio de Cedulas");
    }


    // VALOR TOTAL DISPONÍVEL
    private void acaoValorTotal() {
        exibirMensagem(caixa.pegaValorTotalDisponivel(), "Valor Total Disponivel");
    }


    // REPOSIÇÃO DE CÉDULAS
    // Pede o valor da cédula e a quantidade, chama reposicaoCedulas()
    private void acaoReposicao() {
        String entradaCedula = JOptionPane.showInputDialog(frame,
            "Digite o valor da cedula (2, 5, 10, 20, 50 ou 100):",
            "Reposicao de Cedulas", JOptionPane.PLAIN_MESSAGE);

        if (entradaCedula == null) return;

        String entradaQtd = JOptionPane.showInputDialog(frame,
            "Digite a quantidade de cedulas:",
            "Reposicao de Cedulas", JOptionPane.PLAIN_MESSAGE);

        if (entradaQtd == null) return;

        try {
            int cedula     = Integer.parseInt(entradaCedula.trim());
            int quantidade = Integer.parseInt(entradaQtd.trim());
            String resultado = caixa.reposicaoCedulas(cedula, quantidade);
            exibirMensagem(resultado, "Reposicao de Cedulas");

            // Se a reposição desbloqueou o caixa, reabilita o botão de saque
            if (!resultado.contains("invalida") && !resultado.contains("invalido")) {
                btnSaque.setEnabled(true);
            }
        } catch (NumberFormatException ex) {
            exibirErro("Digite valores numericos inteiros validos.");
        }
    }


    // COTA MÍNIMA
    // Pede o valor mínimo e chama armazenaCotaMinima()
    private void acaoCotaMinima() {
        String entrada = JOptionPane.showInputDialog(frame,
            "Digite o valor da cota minima (R$):", "Cota Minima",
            JOptionPane.PLAIN_MESSAGE);

        if (entrada == null) return;

        try {
            int minimo = Integer.parseInt(entrada.trim());
            String resultado = caixa.armazenaCotaMinima(minimo);
            exibirMensagem(resultado, "Cota Minima");

            // Se o caixa foi bloqueado pela cota, desabilita o botão de saque
            if (resultado.contains("Caixa Vazio")) {
                btnSaque.setEnabled(false);
            }
        } catch (NumberFormatException ex) {
            exibirErro("Digite um numero inteiro valido.");
        }
    }


    // SAIR
    // Exibe o extrato final antes de fechar
    private void acaoSair() {
        try {
            // gerarExtrato() não está na interface, chamamos via reflection
            Method metodo = instancia.getClass().getMethod("gerarExtrato");
            String extrato = (String) metodo.invoke(instancia);
            exibirMensagem(extrato, "Extrato Final");
        } catch (Exception e) {
            // Se não encontrar o método, fecha sem extrato
        }

        frame.dispose();
        System.exit(0);
    }


    // setTodosBotoesHabilitados:
    // Habilita ou desabilita todos os botões de uma vez
    // Usado para bloquear a interface antes do abastecimento inicial
    private void setTodosBotoesHabilitados(boolean habilitar) {
        btnSaque.setEnabled(habilitar);
        btnRelatorio.setEnabled(habilitar);
        btnValorTotal.setEnabled(habilitar);
        btnReposicao.setEnabled(habilitar);
        btnCotaMinima.setEnabled(habilitar);
        btnSair.setEnabled(habilitar);
    }


    // criarBotao:
    // Cria um botão padronizado que ocupa toda a largura disponível
    private JButton criarBotao(String texto, java.awt.event.ActionListener acao) {
        JButton botao = new JButton(texto);
        botao.setAlignmentX(Component.CENTER_ALIGNMENT);
        botao.setMaximumSize(new Dimension(Integer.MAX_VALUE, 28));
        botao.addActionListener(acao);
        return botao;
    }


    // criarLabel:
    // Cria um rótulo de seção (ex: "Modulo do Cliente:")
    private JLabel criarLabel(String texto) {
        JLabel label = new JLabel(texto);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }


    // exibirMensagem:
    // Mostra resultado em caixa de diálogo com suporte a múltiplas linhas
    // Usa JTextArea + JScrollPane para textos longos (ex: extrato)
    private void exibirMensagem(String mensagem, String titulo) {
        JTextArea area = new JTextArea(mensagem);
        area.setEditable(false);
        area.setBackground(Color.BLACK); // fundo preto
        area.setForeground(Color.GREEN); // texto verde estilo 
        area.setCaretColor(Color.WHITE);
        area.setFont(new Font("Consolas", Font.PLAIN, 12)); // Fonte terminal
        area.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Espaçamento interno (padding)

        // Scroll caso o texto seja grande
        JScrollPane scroll = new JScrollPane(area);
        scroll.setPreferredSize(new Dimension(320, 200));
        scroll.setBorder(null);

        // Painel externo, pra manter o fundo preto geral
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.BLACK); // fundo preto no painel
        panel.add(scroll, BorderLayout.CENTER); // scroll dentro do painel
        
        // Exibe o diálogo
        // janela pop-up
       JOptionPane.showMessageDialog( 
            frame, // janela pai
            panel, // conteudo do layout
            titulo, // título da janela
            JOptionPane.PLAIN_MESSAGE //  sem ícone
        );
    }

    // exibirErro:
    // Mostra uma caixa de erro com a mensagem fornecida
    private void exibirErro(String mensagem) {
        JOptionPane.showMessageDialog(frame, mensagem, "Erro",
            JOptionPane.ERROR_MESSAGE);
    }
}