# 🏧 Caixa Eletrônico — Java

Simulação de um caixa eletrônico com interface gráfica desenvolvida em Java puro (Swing), sem dependências externas.

---

## 📋 Sobre o Projeto

Este projeto simula o funcionamento de um caixa eletrônico com dois módulos distintos: um para o **cliente** (efetuar saques) e um para o **administrador** (gerenciar o caixa). A lógica de negócio é separada da interface por meio de uma **interface Java**, seguindo boas práticas de orientação a objetos.

---

## ✨ Funcionalidades

### Módulo do Cliente
- **Efetuar Saque** — realiza saques com algoritmo *greedy* que prioriza notas maiores; limite de 30 cédulas por operação

### Módulo do Administrador
- **Relatório de Cédulas** — exibe a quantidade disponível de cada tipo de nota (R$ 2, 5, 10, 20, 50, 100)
- **Valor Total Disponível** — mostra o saldo total em caixa
- **Reposição de Cédulas** — adiciona notas ao estoque e desbloqueia o caixa automaticamente se necessário
- **Cota Mínima** — define o valor mínimo de operação; ao atingi-lo, o caixa é bloqueado automaticamente

### Geral
- **Abastecimento Inicial** — obrigatório ao abrir o sistema; define a quantidade de cada tipo de nota antes de operar
- **Extrato Final** — gerado automaticamente ao sair, com histórico completo de todas as operações da sessão

---

## 🗂️ Estrutura do Projeto

```
caixa-eletronico-java/
├── src/
│   ├── ICaixaEletronico.java   # Interface com os contratos de operação
│   ├── CaixaEletronico.java    # Implementação da lógica de negócio
│   └── GUI.java                # Interface gráfica (Java Swing)
├── bin/
│   ├── CaixaEletronico.class
│   ├── ICaixaEletronico.class
│   └── GUI.class
├── .classpath
└── .project
```

---

## 🧱 Arquitetura

| Arquivo | Responsabilidade |
|---|---|
| `ICaixaEletronico.java` | Interface que define o contrato das operações |
| `CaixaEletronico.java` | Lógica de negócio: matriz de cédulas, algoritmo greedy, cota mínima, histórico |
| `GUI.java` | Interface gráfica Swing; instancia `CaixaEletronico` via **reflection** |

A GUI se comunica com a lógica através da interface `ICaixaEletronico`. Métodos extras (`abastecer` e `gerarExtrato`) são chamados via **Java Reflection** por não fazerem parte do contrato da interface.

---

## ⚙️ Regras de Negócio

- Notas suportadas: **R$ 2, 5, 10, 20, 50 e 100**
- O saque usa algoritmo **greedy** (notas maiores primeiro)
- Máximo de **30 cédulas** por saque
- Se o valor não puder ser montado com as notas disponíveis → `"Não Temos Notas Para Este Saque"`
- Ao atingir a cota mínima → `"Caixa Vazio: Chame o Operador"` e o sistema bloqueia saques
- A reposição de cédulas desbloqueia o caixa automaticamente se o saldo ultrapassar a cota mínima

---

## 🚀 Como Executar

### Pré-requisitos
- Java JDK 8 ou superior instalado

### Compilar
```bash
cd caixa-eletronico-java/src
javac -d ../bin ICaixaEletronico.java CaixaEletronico.java GUI.java
```

### Executar
```bash
cd caixa-eletronico-java/bin
java CaixaEletronico
```

> **Pela IDE (Eclipse/IntelliJ):** basta importar o projeto e executar a classe `CaixaEletronico` como Java Application.

---

## 🖥️ Como Usar

1. Ao iniciar, preencha a quantidade de notas de cada tipo no **abastecimento inicial**
2. Use os botões do **Módulo do Cliente** para realizar saques
3. Use os botões do **Módulo do Administrador** para consultar o caixa, repor notas e definir a cota mínima
4. Clique em **Sair** para visualizar o extrato completo da sessão

---

## 🛠️ Tecnologias

- **Java** (JDK 8+)
- **Java Swing** — interface gráfica
- **Java Reflection** — instanciação e chamada de métodos dinâmicos
- **Eclipse IDE** — configuração de projeto incluída

---

## 📄 Licença

Este projeto foi desenvolvido para fins educacionais.
