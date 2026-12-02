package Dal;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JOptionPane;

/**
 * Lê uma nota completa (tabelas nf + nf_item) e devolve um DadosNota pronto
 * para o GeradorDANFE.
 *
 * A leitura usa "SELECT *" e procura as colunas pelo nome (sem diferenciar
 * maiúsculas/minúsculas). Se alguma coluna não existir na sua tabela, o campo
 * simplesmente fica com o valor padrão do DadosNota em vez de dar erro. Quando
 * você criar novas colunas no banco, basta usar os nomes abaixo.
 */
public class Dados_Banco_Dados_NFe {

    /* ===================================================================
       API PÚBLICA
       =================================================================== */
    public static Dados_Objetos_NFe buscarPorId(int idNota) throws SQLException {
        try (Connection con = ModuloConexao.conector()) {
            if (con == null) {
                throw new SQLException("Sem conexão com o banco de dados.");
            }

            Dados_Objetos_NFe n = new Dados_Objetos_NFe();

            try (PreparedStatement pst = con.prepareStatement("SELECT * FROM nf WHERE numero = ?")) {
                pst.setInt(1, idNota);
                try (ResultSet rs = pst.executeQuery()) {
                    if (!rs.next()) {
                        throw new SQLException("Nota " + idNota + " não encontrada.");
                    }
                    preencherCabecalho(n, linha(rs));
                }
            }
            n.id = idNota;

            try (PreparedStatement pst = con.prepareStatement(
                    "SELECT * FROM nf_item WHERE nf_id = ? ORDER BY item_numero")) {
                pst.setInt(1, idNota);
                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) {
                        Dados_Objetos_NFe.ItemNota it = lerItem(linha(rs), idNota);
                        completarComProduto(con, it);
                        n.itens.add(it);
                    }
                }
            }
            return n;
        }
    }

    /**
     * Guarda chave/protocolo gerados, para a DANFE ser sempre a mesma ao
     * reabrir.
     */
    public static void salvarDadosFiscais(Dados_Objetos_NFe n) {
        if (n.id <= 0) {
            return;
        }
        executarOpcional("UPDATE nf SET chave_acesso = ? WHERE id = ?", n.chaveAcesso, n.id);
        executarOpcional("UPDATE nf SET protocolo = ? WHERE id = ?", n.protocolo, n.id);
        if (n.dataProtocolo != null) {
            executarOpcional("UPDATE nf SET data_protocolo = ? WHERE id = ?",
                    Timestamp.valueOf(n.dataProtocolo), n.id);
        }
    }

    /* ===================================================================
       CABEÇALHO
       =================================================================== */
    private static void preencherCabecalho(Dados_Objetos_NFe n, Map<String, Object> m) {
        // identificação
        n.numero = inteiro(m, 0, "numero");
        n.serie = texto(m, n.serie, "serie");
        n.modelo = texto(m, n.modelo, "modelo");
        
        
        n.tipo = texto(m, n.tipo, "tipo");
        
        
        n.dataEmissao = data(m, "data_emissao");
        n.dataSaida = data(m, "data_saida");
        n.horaSaida = hora(m, "hora_saida");

        // fiscal
        n.chaveAcesso = texto(m, null, "chave_acesso");
        n.protocolo = texto(m, null, "protocolo");
        n.dataProtocolo = dataHora(m, "data_protocolo");

        String sql = "SELECT tipo_operacao FROM nf WHERE numero";
        String natu = "Xi Jão, deu erro";

        String natureza = texto(m, null, "tipo_operacao");

        try (Connection conexao = ModuloConexao.conector(); PreparedStatement pst = conexao.prepareStatement(sql)) {

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    natu = rs.getString("tipo_operacao");
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null, "Erro na Operação da Nota: " + e.getMessage());
        }        // TODO add your handling code here:

        natureza = natu + " - " + n.tipo + " DEMONSTRATIVA DE MERCADORIA";

        if (natureza != null) {
            n.naturezaOperacao = natureza;
        }

        
        // destinatário
        n.clienteNome = texto(m, null, "cliente_nome");
        n.clienteCpfCnpj = texto(m, null, "cliente_cpf_cnpj");
        n.clienteIe = texto(m, n.clienteIe, "cliente_ie", "cliente_inscricao_estadual");
        n.clienteTelefone = texto(m, null, "cliente_telefone");
        n.clienteEmail = texto(m, null, "cliente_email");
        n.clienteEndereco = texto(m, null, "cliente_endereco");
        n.clienteBairro = texto(m, null, "cliente_bairro");
        n.clienteCidade = texto(m, null, "cliente_cidade", "cliente_municipio");
        n.clienteUf = texto(m, null, "cliente_uf");
        n.cliente_cep = texto(m, null, "cliente_cep");
        n.endereco = texto(m, null, "cliente_cep") + "," +texto(m, null, "cliente_cidade", "cliente_municipio") + " - " + texto(m, null, "cliente_estado" ); 

        // totais
        n.valorProdutos = decimal(m, "valor_produtos");
        n.valorFrete = decimal(m, "valor_frete");
        n.valorSeguro = decimal(m, "valor_seguro");
        n.valorDesconto = decimal(m, "valor_desconto");
        n.valorOutrasDespesas = decimal(m, "valor_outras_despesas");
        n.valorIpi = decimal(m, "valor_ipi");
        n.baseIcms = decimal(m, "base_icms");
        n.valorIcms = decimal(m, "valor_icms");
        n.baseIcmsSt = decimal(m, "base_icms_st");
        n.valorIcmsSt = decimal(m, "valor_icms_st");
        n.valorTotalNota = decimal(m, "valor_total_nota");

        // transportador
        n.transpNome = texto(m, null, "transp_nome");
        n.transpCpfCnpj = texto(m, null, "transp_cpf_cnpj");
        n.transpIe = texto(m, null, "transp_ie");
        n.transpEndereco = texto(m, null, "transp_endereco");
        n.transpCidade = texto(m, null, "transp_cidade");
        n.transpUf = texto(m, null, "transp_uf");
        n.transpPlaca = texto(m, null, "transp_placa");
        n.freteConta = texto(m, n.freteConta, "frete_conta");
        n.volumeQtd = inteiro(m, 0, "volume_qtd");
        n.volumeEspecie = texto(m, null, "volume_especie");
        n.volumePesoBruto = decimal(m, "volume_peso_bruto");
        n.volumePesoLiq = decimal(m, "volume_peso_liq");

        // pagamento / obs
        n.formaPagamento = texto(m, null, "forma_pagamento");
        n.dataVencimento = data(m, "data_vencimento");
        n.valorPago = decimal(m, "valor_pago");
        n.observacoes = texto(m, null, "observacoes");
    }

    /* ===================================================================
       ITENS
       =================================================================== */
    private static Dados_Objetos_NFe.ItemNota lerItem(Map<String, Object> m, int nfId) {
        Dados_Objetos_NFe.ItemNota it = new Dados_Objetos_NFe.ItemNota();
        it.id = inteiro(m, 0, "id");
        it.nfId = nfId;
        it.itemNumero = inteiro(m, 0, "item_numero");

        it.codigo = texto(m, null, "codigo");
        it.descricao = texto(m, null, "descricao");
        it.categoria = texto(m, null, "categoria");
        it.ncm = texto(m, null, "ncm");
        it.cst = texto(m, it.cst, "cst");
        it.cfop = texto(m, it.cfop, "cfop");
        it.unidade = texto(m, it.unidade, "unidade");

        it.quantidade = decimal(m, "quantidade");
        it.valorUnitario = decimal(m, "valor_unitario");
        it.valorTotal = decimal(m, "valor_total");

        it.baseIcms = decimal(m, "base_icms");
        it.valorIcms = decimal(m, "valor_icms");
        it.valorIpi = decimal(m, "valor_ipi");
        it.aliqIcms = decimal(m, "aliq_icms");
        it.aliqIpi = decimal(m, "aliq_ipi");
        return it;
    }

    /**
     * Se o item não tem categoria/NCM, tenta buscar no cadastro do produto.
     */
    private static void completarComProduto(Connection con, Dados_Objetos_NFe.ItemNota it) {
        boolean falta = vazio(it.categoria) || vazio(it.ncm);
        if (!falta || vazio(it.codigo)) {
            return;
        }

        try (PreparedStatement pst = con.prepareStatement(
                "SELECT * FROM ProdutoServicos WHERE idProdutoServicos = ?")) {
            pst.setInt(1, Integer.parseInt(it.codigo.trim()));
            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    Map<String, Object> m = linha(rs);
                    if (vazio(it.categoria)) {
                        it.categoria = texto(m, null, "categoria", "tipo");
                    }
                    if (vazio(it.ncm)) {
                        it.ncm = texto(m, null, "ncm");
                    }
                    if (vazio(it.descricao)) {
                        it.descricao = texto(m, null, "nome", "descricao");
                    }
                }
            }
        } catch (Exception ignorado) {
            // cadastro sem essas colunas: segue sem elas
        }
    }

    /* ===================================================================
       UTILITÁRIOS
       =================================================================== */
    private static void executarOpcional(String sql, Object valor, int id) {
        if (valor == null) {
            return;
        }
        try (Connection con = ModuloConexao.conector(); PreparedStatement pst = con.prepareStatement(sql)) {
            pst.setObject(1, valor);
            pst.setInt(2, id);
            pst.executeUpdate();
        } catch (Exception ignorado) {
            // coluna inexistente: a DANFE continua funcionando, só não guarda o dado
        }
    }

    private static Map<String, Object> linha(ResultSet rs) throws SQLException {
        Map<String, Object> m = new HashMap<>();
        ResultSetMetaData md = rs.getMetaData();
        for (int i = 1; i <= md.getColumnCount(); i++) {
            m.put(md.getColumnLabel(i).toLowerCase(), rs.getObject(i));
        }
        return m;
    }

    private static boolean vazio(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static Object pegar(Map<String, Object> m, String... nomes) {
        for (String nome : nomes) {
            Object v = m.get(nome.toLowerCase());
            if (v != null) {
                return v;
            }
        }
        return null;
    }

    private static String texto(Map<String, Object> m, String padrao, String... nomes) {
        Object v = pegar(m, nomes);
        if (v == null) {
            return padrao;
        }
        String s = v.toString().trim();
        return s.isEmpty() ? padrao : s;
    }

    private static double decimal(Map<String, Object> m, String... nomes) {
        Object v = pegar(m, nomes);
        if (v instanceof Number) {
            return ((Number) v).doubleValue();
        }
        if (v != null) {
            try {
                return Double.parseDouble(v.toString().replace(",", "."));
            } catch (NumberFormatException ignorado) {
            }
        }
        return 0;
    }

    private static int inteiro(Map<String, Object> m, int padrao, String... nomes) {
        Object v = pegar(m, nomes);
        if (v instanceof Number) {
            return ((Number) v).intValue();
        }
        if (v != null) {
            try {
                return Integer.parseInt(v.toString().trim());
            } catch (NumberFormatException ignorado) {
            }
        }
        return padrao;
    }

    private static LocalDate data(Map<String, Object> m, String... nomes) {
        Object v = pegar(m, nomes);
        if (v == null) {
            return null;
        }
        if (v instanceof java.sql.Date) {
            return ((java.sql.Date) v).toLocalDate();
        }
        if (v instanceof Timestamp) {
            return ((Timestamp) v).toLocalDateTime().toLocalDate();
        }
        if (v instanceof java.util.Date) {
            return new java.sql.Date(((java.util.Date) v).getTime()).toLocalDate();
        }
        try {
            return LocalDate.parse(v.toString().substring(0, 10));
        } catch (Exception e) {
            return null;
        }
    }

    private static LocalTime hora(Map<String, Object> m, String... nomes) {
        Object v = pegar(m, nomes);
        if (v == null) {
            return null;
        }
        if (v instanceof java.sql.Time) {
            return ((java.sql.Time) v).toLocalTime();
        }
        if (v instanceof Timestamp) {
            return ((Timestamp) v).toLocalDateTime().toLocalTime();
        }
        try {
            return LocalTime.parse(v.toString());
        } catch (Exception e) {
            return null;
        }
    }

    private static LocalDateTime dataHora(Map<String, Object> m, String... nomes) {
        Object v = pegar(m, nomes);
        if (v == null) {
            return null;
        }
        if (v instanceof Timestamp) {
            return ((Timestamp) v).toLocalDateTime();
        }
        if (v instanceof java.sql.Date) {
            return ((java.sql.Date) v).toLocalDate().atStartOfDay();
        }
        try {
            return LocalDateTime.parse(v.toString().replace(' ', 'T'));
        } catch (Exception e) {
            return null;
        }
    }
}
