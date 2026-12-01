// Agente utilizado: Claude Opus 5.5 (usado para criar o esqueleto do App.java)
// Agente utilizado: Microsoft Copilot (para esqueleto da main/procurarVoos)

import java.util.ArrayList;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class App {

    static List<Cliente> clientes = new ArrayList<>();
    static List<Rota> rotas = new ArrayList<>();
    static List<Voo> voos = new ArrayList<>();
    static List<Bilhete> bilhetes = new ArrayList<>();

    // Solicita um número enquanto um valor válido não for digitado
    static int lerNumero(String mensagem) {
        while (true) {
            try {
                return Integer.parseInt(IO.readln(mensagem));
            } catch (NumberFormatException e) {
                IO.println("Valor inválido. Digite apenas números.");
            }
        }
    }

    // Aluno 2 (João Vitor): loop principal, repete o menu até o usuário escolher sair
public static void main(String[] args) {
        gerarRotas();
        IO.println(rotas.size() + " rotas geradas automaticamente.");
        int opcao;
        do {
            mostrarMenu();
            opcao = lerNumero("Escolha uma opção: ");
            switch (opcao) {
                case 1 -> cadastrarCliente();
                case 2 -> cadastrarVoo();
                case 3 -> procurarVoos();
                case 4 -> criarBilhete();
                case 5 -> comprarBilhete();
                case 0 -> IO.println("Saindo do sistema. Até logo!");
                default -> IO.println("Opção inválida.");
            }
        } while (opcao != 0);
    }


    // Aluno 1 (Matheus Perona): mostra as opções do menu
    static void mostrarMenu() {
        IO.println("\n===== Sistema de Voos =====");
        IO.println("1 - Cadastrar cliente");
        IO.println("2 - Cadastrar voo");
        IO.println("3 - Procurar voos");
        IO.println("4 - Criar bilhete");
        IO.println("5 - Comprar bilhete");
        IO.println("0 - Sair");
    }

    // Aluno 1 (Matheus Perona): gera todas as rotas entre as cidades do enum Cidade
    static void gerarRotas() {
        rotas.clear();
        for (Cidade origem : Cidade.values()){
            for (Cidade destino : Cidade.values()){
                if (origem != destino){
                    rotas.add(new Rota(origem, destino));
                }
            }
        }
    }

    

    // Aluno 2 (João Vitor): pede origem, destino e data e lista os voos disponíveis
   static void procurarVoos() {
        IO.println("\n--- Procurar voos ---");
        if (voos.isEmpty()) {
            IO.println("Nenhum voo cadastrado. Cadastre um voo primeiro.");
            return;
        }
        Cidade[] cidades = Cidade.values();
        IO.println("Cidades:");
        for (int i = 0; i < cidades.length; i++) {
            IO.println((i + 1) + " - " + cidades[i]);
        }
        int escolhaOrigem = lerNumero("Origem: ");
        int escolhaDestino = lerNumero("Destino: ");
        if (escolhaOrigem < 1 || escolhaOrigem > cidades.length
                || escolhaDestino < 1 || escolhaDestino > cidades.length) {
            IO.println("Cidade inválida.");
            return;
        }
        Cidade origem = cidades[escolhaOrigem - 1];
        Cidade destino = cidades[escolhaDestino - 1];
        if (origem == destino) {
            IO.println("Origem e destino devem ser diferentes.");
            return;
        }
        LocalDate data;
        try {
            data = LocalDate.parse(IO.readln("Data (dd/mm/aaaa): "), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (DateTimeParseException e) {
            IO.println("Data inválida. Use o formato dd/mm/aaaa.");
            return;
        }
        int encontrados = 0;
        for (int i = 0; i < voos.size(); i++) {
            Voo voo = voos.get(i);
            if (voo.getRota().getOrigem() == origem
                    && voo.getRota().getDestino() == destino
                    && voo.getData().equals(data)) {
                IO.println(String.format("%d - %s | %s | R$ %.2f", i + 1, voo.getRota(), voo.getData(), voo.getPrecoBase()));
                encontrados++;
            }
        }
        if (encontrados == 0) {
            IO.println("Nenhum voo disponível para " + origem + " -> " + destino + " em " + data + ".");
        }
    }

    // Aluno 3 (Rafael Santos): pede nome, sobrenome e número de registro e cadastra o cliente
    static void cadastrarCliente() {
        IO.println("\n--- Cadastrar cliente ---");
        String nome = IO.readln("Nome: ");
        String sobrenome = IO.readln("Sobrenome: ");
        int numeroRegistro = lerNumero("Número de registro: ");

        try {
            Cliente cliente = new Cliente(nome, sobrenome, numeroRegistro);
            clientes.add(cliente);
            IO.println("Cliente cadastrado: " + cliente);
        } catch (IllegalArgumentException e) {
            IO.println("Erro: " + e.getMessage());
        }
    }

    // Aluno 3 (Rafael Santos): cria um bilhete para um cliente e adiciona voos respeitando a regra de conexão
    static void criarBilhete() {
        IO.println("\n--- Criar bilhete ---");

        if (clientes.isEmpty()) {
            IO.println("Nenhum cliente cadastrado. Cadastre um cliente primeiro.");
            return;
        }
        if (voos.isEmpty()) {
            IO.println("Nenhum voo cadastrado. Cadastre um voo primeiro.");
            return;
        }

        IO.println("Clientes:");
        for (int i = 0; i < clientes.size(); i++) {
            IO.println((i + 1) + " - " + clientes.get(i));
        }

        int escolhaCliente = lerNumero("Escolha o cliente: ");
        if (escolhaCliente < 1 || escolhaCliente > clientes.size()) {
            IO.println("Cliente inválido.");
            return;
        }

        Cliente cliente = clientes.get(escolhaCliente - 1);
        Bilhete bilhete = new Bilhete(cliente);
        int escolhaVoo;

        do {
            IO.println("\nVoos disponíveis:");
            for (int i = 0; i < voos.size(); i++) {
                Voo voo = voos.get(i);
                IO.println(String.format("%d - %s | %s | R$ %.2f", i + 1, voo.getRota(), voo.getData(), voo.getPrecoBase()));
            }

            escolhaVoo = lerNumero("Escolha o voo (0 para finalizar): ");

            if (escolhaVoo >= 1 && escolhaVoo <= voos.size()) {
                if (bilhete.adicionarVoo(voos.get(escolhaVoo - 1))) {
                    IO.println("Voo adicionado ao bilhete.");
                } else {
                    IO.println("Esse voo não conecta com o anterior (origem diferente do último destino ou data fora do prazo).");
                }
            } else if (escolhaVoo != 0) {
                IO.println("Voo inválido.");
            }
        } while (escolhaVoo != 0);

        if (bilhete.getVoos().isEmpty()) {
            IO.println("Bilhete cancelado: nenhum voo foi adicionado.");
            return;
        }

        bilhetes.add(bilhete);
        IO.println("Bilhete criado para " + cliente + ": " + bilhete.getOrigem() + " -> " + bilhete.getDestino());
        IO.println(String.format("Preço total: R$ %.2f", bilhete.calcularPreco()));
    }

    // Aluno 4 (Caio Mayllart): cadastra um voo com rota, data e preço base    
    static void cadastrarVoo() {
        IO.println("\n--- Cadastrar voo ---");

        if (rotas.isEmpty()) {
            IO.println("Nenhuma rota disponível.");
            return;
        }

        // 1) Mostra as rotas e o usuário escolhe uma
        IO.println("Rotas:");
        for (int i = 0; i < rotas.size(); i++) {
            IO.println((i + 1) + " - " + rotas.get(i));
        }
        int escolhaRota = lerNumero("Escolha a rota: ");
        if (escolhaRota < 1 || escolhaRota > rotas.size()) {
            IO.println("Rota inválida.");
            return;
        }
        Rota rota = rotas.get(escolhaRota - 1);

        // 2) Lê a data do voo
        LocalDate data;
        try {
            data = LocalDate.parse(IO.readln("Data (dd/mm/aaaa): "), DateTimeFormatter.ofPattern("dd/MM/yyyy"));
        } catch (DateTimeParseException e) {
            IO.println("Data inválida. Use o formato dd/mm/aaaa.");
            return;
        }

        // 3) Lê o preço base
        double precoBase;
        try {
            precoBase = Double.parseDouble(IO.readln("Preço base (ex: 450.90): "));
        } catch (NumberFormatException e) {
            IO.println("Preço inválido.");
            return;
        }

        // 4) Cria o voo e guarda na lista (o Voo não aceita preço zero ou negativo)
        try {
            Voo voo = new Voo(rota, data, precoBase);
            voos.add(voo);
            IO.println("Voo cadastrado: " + voo.getRota() + " | " + voo.getData() + " | R$ " + voo.getPrecoBase());
        } catch (IllegalArgumentException e) {
            IO.println("Erro: " + e.getMessage());
        }
    }

    // Aluno 4 (Caio Mayllart): associa um bilhete criado ao cliente
    static void comprarBilhete() {
        IO.println("\n--- Comprar bilhete ---");

        if (bilhetes.isEmpty()) {
            IO.println("Nenhum bilhete criado. Crie um bilhete primeiro.");
            return;
        }

        // 1) Mostra os bilhetes criados e o usuário escolhe um
        IO.println("Bilhetes:");
        for (int i = 0; i < bilhetes.size(); i++) {
            Bilhete b = bilhetes.get(i);
            IO.println((i + 1) + " - " + b.getCliente() + " | " + b.getOrigem() + " -> " + b.getDestino());
        }
        int escolha = lerNumero("Escolha o bilhete: ");
        if (escolha < 1 || escolha > bilhetes.size()) {
            IO.println("Bilhete inválido.");
            return;
        }
        Bilhete bilhete = bilhetes.get(escolha - 1);
        Cliente cliente = bilhete.getCliente();

        // 2) Não deixa comprar o mesmo bilhete duas vezes
        if (cliente.getBilhetes().contains(bilhete)) {
            IO.println("Esse bilhete já foi comprado.");
            return;
        }

        // 3) Associa o bilhete ao cliente (essa é a compra)
        cliente.addBilhete(bilhete);
        IO.println("Bilhete comprado por " + cliente + " | Preço: R$ " + bilhete.calcularPreco());
        IO.println("Total gasto por " + cliente.getNome() + ": R$ " + cliente.getTotal());
    }
}
