package Dal;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

 
public class Dados_Objetos_OS {

    /* ================= IDENTIFICAÇÃO ================= */

    public int id;
    public int numero;
    public String status = "ABERTA";
    public String tipo;

    public LocalDate dataAbertura;
    public LocalDate dataPrevisao;
    public LocalDate dataConclusao;

    public LocalTime horaAbertura;
    public LocalTime horaConclusao;


    /* ================= CLIENTE ================= */

    public int clienteId;
    public String clienteNome;
    public String clienteCpfCnpj;
    public String clienteTelefone;
    public String clienteEmail;
    public String clienteEndereco;
    public String clienteNumero;
    public String clienteBairro;
    public String clienteCidade;
    public String clienteUf;
    public String clienteCep;


    /* ================= VEÍCULO ================= */

    public int veiculoId;
    public String veiculoPlaca;
    public String veiculoMarca;
    public String veiculoModelo;
    public String veiculoAno;
    public String veiculoCor;
    public String veiculoChassi;
    public String veiculoRenavam;
    public String veiculoCombustivel;
    public double veiculoQuilometragem;


    /* ================= RESPONSÁVEIS ================= */

    public int usuarioId;
    public String usuarioNome;
    public String tecnicoResponsavel;


    /* ================= DESCRIÇÃO DA OS ================= */

    public String descricaoProblema;
    public String diagnostico;
    public String observacoes;
    public String recomendacoes;


    /* ================= VALORES ================= */

    public double valorServicos;
    public double valorProdutos;
    public double valorDesconto;
    public double valorAcrescimo;
    public double valorTotal;


    /* ================= PAGAMENTO ================= */

    public String formaPagamento;
    public String statusPagamento = "PENDENTE";
    public LocalDate dataPagamento;
    public double valorPago;


    /* ================= SERVIÇOS ================= */

    public List<ItemServico> servicos = new ArrayList<>();


    /* ================= PRODUTOS ================= */

    public List<ItemProduto> produtos = new ArrayList<>();


    /* ================= TOTAL DOS SERVIÇOS ================= */

    public double getTotalServicos() {
        double total = 0;

        for (ItemServico servico : servicos) {
            total += servico.getValorTotal();
        }

        return total;
    }


    /* ================= TOTAL DOS PRODUTOS ================= */

    public double getTotalProdutos() {
        double total = 0;

        for (ItemProduto produto : produtos) {
            total += produto.getValorTotal();
        }

        return total;
    }


    /* ================= TOTAL DA ORDEM DE SERVIÇO ================= */

    public double getTotalOS() {
        return getTotalServicos()
                + getTotalProdutos()
                - valorDesconto
                + valorAcrescimo;
    }


    /* ============================================================
       ITEM DE SERVIÇO
       ============================================================ */

    public static class ItemServico {

        public int id;
        public int osId;
        public int servicoId;
        public int itemNumero;

        public String codigo;
        public String descricao;

        public double quantidade = 1;
        public double valorUnitario;
        public double valorTotal;

        public double getValorTotal() {
            return valorTotal > 0
                    ? valorTotal
                    : quantidade * valorUnitario;
        }
    }


    /* ============================================================
       ITEM DE PRODUTO
       ============================================================ */

    public static class ItemProduto {

        public int id;
        public int osId;
        public int produtoId;
        public int itemNumero;

        public String codigo;
        public String descricao;
        public String unidade = "UN";

        public double quantidade;
        public double valorUnitario;
        public double valorTotal;

        public double getValorTotal() {
            return valorTotal > 0
                    ? valorTotal
                    : quantidade * valorUnitario;
        }
    }
}
