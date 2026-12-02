package Dal;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

/**
 * DTO espelhando as tabelas:
 *   nf       -> campos do cabeçalho
 *   nf_item  -> lista de produtos
 */
public class Dados_Objetos_NFe {

    /* ================= CHAVE PRIMÁRIA ================= */
    public int id;                          // nf.id (opcional, útil para updates)

    /* ================= IDENTIFICAÇÃO ================= */
    public int numero;                       // nf.numero
    public String serie   = "00";            // nf.serie
    public String modelo  = "55";            // nf.modelo
    public String tipo;         // nf.tipo (ENTRADA / SAIDA)
    public LocalDate dataEmissao;            // nf.data_emissao
    public LocalDate dataSaida;              // nf.data_saida
    public LocalTime horaSaida;              // nf.hora_saida

    /* ================= CONTROLE / FISCAL ================= */
    
    public String chaveAcesso;               // nf.chave_acesso (44 dígitos)
    public String protocolo;                 // nf.protocolo
    public java.time.LocalDateTime dataProtocolo; // nf.data_protocolo
    public String naturezaOperacao = "DEMONSTRATIVA DE MERCADORIA";

    /* ================= DESTINATÁRIO ================= */
    public String clienteNome;
    public String clienteCpfCnpj;
    public String clienteIe    = "ISENTO";
    public String clienteTelefone;
    public String clienteEmail;
    public String clienteEndereco;
    public String clienteBairro;
    public String clienteCidade;
    public String clienteUf;
    public String cliente_cep;
    public String endereco;

    /* ================= TOTAIS ================= */
    public double valorProdutos;
    public double valorFrete;
    public double valorSeguro;
    public double valorDesconto;
    public double valorOutrasDespesas;
    public double valorIpi;
    public double baseIcms;
    public double valorIcms;
    public double baseIcmsSt;
    public double valorIcmsSt;
    public double valorTotalNota;

    /* ================= TRANSPORTADOR ================= */
    public String transpNome;
    public String transpCpfCnpj;
    public String transpIe;
    public String transpEndereco;
    public String transpCidade;
    public String transpUf;
    public String transpPlaca;
    public String freteConta = "9 - SEM FRETE";
    public int    volumeQtd;
    public String volumeEspecie;
    public double volumePesoBruto;
    public double volumePesoLiq;

    /* ================= PAGAMENTO ================= */
    public String formaPagamento;
    public LocalDate dataVencimento;
    public double valorPago;

    /* ================= OBSERVAÇÕES ================= */
    public String observacoes;

    /* ================= ITENS ================= */
    public List<ItemNota> itens = new ArrayList<>();

    /* ================= TOTAL CALCULADO ================= */
    public double getTotalProdutos() {
        if (valorProdutos > 0) return valorProdutos;
        double t = 0;
        for (ItemNota p : itens) t += p.valorTotal;
        return t;
    }

    /* =================================================================
       ITEM (linha de nf_item)
       ================================================================= */
    public static class ItemNota {
        public int    id;
        public int    nfId;
        public int    itemNumero;

        public String codigo;
        public String descricao;
        public String categoria;
        public String ncm;
        public String cst   = "000";
        public String cfop  = "5102";
        public String unidade = "UN";

        public double quantidade;
        public double valorUnitario;
        public double valorTotal;

        public double baseIcms;
        public double valorIcms;
        public double valorIpi;
        public double aliqIcms;
        public double aliqIpi;

        public double getValorTotal() {
            return valorTotal > 0 ? valorTotal : quantidade * valorUnitario;
        }
    }
}