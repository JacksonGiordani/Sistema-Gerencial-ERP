 /*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Ordem_Serviço.Classes;

import Dal.ModuloConexao;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

public class OrdemServico {

    // Mantém a OS atualmente em edição para que telas abertas sem parâmetro
    // recuperem a mesma lista de produtos.
    private static OrdemServico instanciaAtual;

    private Cabecalho cabecalho;

    private ArrayList<Produtos> produtos;
    private ArrayList<Objetos> objetos;
    private ArrayList<Servico> servico;

    public OrdemServico() {

        cabecalho = new Cabecalho();

        produtos = new ArrayList<>();
        objetos = new ArrayList<>();
        servico = new ArrayList<>();

        // Esta passa a ser a Ordem de Serviço atualmente em edição.
        instanciaAtual = this;
        
        
    }
    public String situacaoNota = "Aberta";

    /**
     * Retorna a OS atualmente em edição. Se ainda não existir uma, cria a
     * primeira.
     */
    //Para falar a vdd msm, me perdi total aqui
    public static synchronized OrdemServico getInstanciaAtual() {
        if (instanciaAtual == null) {
            instanciaAtual = new OrdemServico();
        }
        return instanciaAtual;
    }

    public Cabecalho getCabecalho() {
        return cabecalho;
    }

    public void setCabecalho(Cabecalho cabecalho) {
        this.cabecalho = cabecalho;
    }

    public ArrayList<Produtos> getProdutos() {
        return produtos;
    }

    public void adicionarProduto(Produtos produto) {
        if (produto != null) {
            produtos.add(produto);
        }
    }

    /**
     * Exibe no console todos os produtos que estão salvos nesta OrdemServico.
     */
    public void imprimirProdutosNoConsole() {
        System.out.println("\n========== PRODUTOS DA ORDEM DE SERVIÇO ==========");

        if (produtos.isEmpty()) {
            System.out.println("Nenhum produto foi adicionado.");
        } else {
            for (int i = 0; i < produtos.size(); i++) {
                System.out.println("Produto " + (i + 1) + ": " + produtos.get(i));
            }
        }

        System.out.println("=================================================\n");
    }

    public ArrayList<Objetos> getObjetos() {
        return objetos;
    }

    public void adicionarObjetos(Objetos objeto) {
        if (objeto != null) {
            objetos.add(objeto);
        }
    }

    public ArrayList<Servico> getServicos() {
        return servico;
    }

    public void adicionarServico(Servico servico) {
        if (servico != null) {
            this.servico.add(servico);
        }
    }

    // =====================================================================
    // SALVAR NO BANCO DE DADOS
    // =====================================================================

    /**
     * Salva cabeçalho + serviços + objetos (se houver) + produtos (se houver)
     * em UMA transação: se qualquer parte falhar, nada é gravado.
     */
    public void salvar() throws SQLException {

        if (servico.isEmpty()) {
            throw new IllegalStateException("A nota precisa ter no mínimo um serviço.");
        }

        Connection con = ModuloConexao.conector();
        if (con == null) {
            throw new SQLException("Não foi possível conectar ao banco de dados.");
        }

        try {
            con.setAutoCommit(false);
            try {
                int idOs = inserirCabecalho(con);
                inserirServicos(con, idOs);
                inserirObjetos(con, idOs);
                inserirProdutos(con, idOs);
                con.commit();
            } catch (SQLException | RuntimeException e) {
                con.rollback();
                throw e;
            }
        } finally {
            con.close();
        }
    }

    private int inserirCabecalho(Connection con) throws SQLException {
        String sql = "INSERT INTO ordemservico (codigo, serie, data_emissao, tipo, "
                + "cpf_cnpj_cliente, nome_cliente, telefone_cliente, email_cliente, "
                + "cpf_cnpj_fornecedor, nome_fornecedor, telefone_fornecedor, email_fornecedor, "
                + "forma_pagamento, data_vencimento, observacoes, situacao, Data_Situacao) "
                + "VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?)";

        try (PreparedStatement ps = con.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            Cabecalho c = cabecalho;
            ps.setString(1, c.getCodigo());
            ps.setString(2, c.getSerie());
            ps.setString(3, (c.getDataEmissao()));
            ps.setString(4, c.getTipo());
            ps.setString(5, c.getCpfCnpj_Cliente());
            ps.setString(6, c.getNome_Cliente());
            ps.setString(7, c.getTelefone_Cliente());
            ps.setString(8, c.getEmail_Cliente());
            ps.setString(9, c.getCpfCnpj_Fornecedor());
            ps.setString(10, c.getNome_Fornecedor());
            ps.setString(11, c.getTelefone_Fornecedor());
            ps.setString(12, c.getEmail_Fornecedor());
            ps.setString(13, c.getFormaPagamento());
            ps.setString(14, (c.getDataVencimento()));
            ps.setString(15, c.getObservacoes());
            ps.setString(16, situacaoNota);
            java.time.LocalDate data = java.time.LocalDate.parse(
                c.getDataEmissao().trim(),
                java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy")
            );
            ps.setDate(17, java.sql.Date.valueOf(data));
            ps.executeUpdate();

            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
                throw new SQLException("Não foi possível obter o ID da ordem de serviço.");
            }
        }
    }

    private void inserirServicos(Connection con, int idOs) throws SQLException {
        String sql = "INSERT INTO servico_os (id_os, codigo, nome, quantidade, unidade, valor_unitario, valor_total) "
                + "VALUES (?,?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Servico s : servico) {
                ps.setInt(1, idOs);
                ps.setString(2, s.getCodigo_Servico());
                ps.setString(3, s.getNome_Servico());
                ps.setBigDecimal(4, paraDecimal(s.getQtd_Servico()));
                ps.setString(5, s.getUnidade_Servico());
                ps.setBigDecimal(6, paraDecimal(s.getVal_Unit_Servico()));
                ps.setBigDecimal(7, paraDecimal(s.getVal_Total_Servico()));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void inserirObjetos(Connection con, int idOs) throws SQLException {
        if (objetos.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO objetos_os (id_os, codigo, nome, marca, categoria) VALUES (?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Objetos o : objetos) {
                ps.setInt(1, idOs);
                ps.setString(2, o.getCodigo_Objeto());
                ps.setString(3, o.getNome_Produto());
                ps.setString(4, o.getMarca());
                ps.setString(5, o.getCategoria());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void inserirProdutos(Connection con, int idOs) throws SQLException {
        if (produtos.isEmpty()) {
            return;
        }
        String sql = "INSERT INTO produtos_os (id_os, codigo, nome, quantidade, valor_unitario, valor_total) "
                + "VALUES (?,?,?,?,?,?)";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            for (Produtos p : produtos) {
                ps.setInt(1, idOs);
                ps.setString(2, p.getCodigo_Produto());
                ps.setString(3, p.getNome_Produto());
                ps.setBigDecimal(4, paraDecimal(p.getQtd_Produto()));
                ps.setBigDecimal(5, paraDecimal(p.getVal_Unit_Produto()));
                ps.setBigDecimal(6, paraDecimal(p.getVal_Total_Produto()));
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    // ---------- Conversões (a OS guarda tudo como String) ----------

    /** Aceita "1.234,56", "R$ 10,00", "10.5" etc. */
    private BigDecimal paraDecimal(String texto) {
        if (texto == null || texto.isBlank()) {
            return BigDecimal.ZERO;
        }
        texto = texto.replace("R$", "").replace(" ", "").trim();
        if (texto.contains(",")) {
            texto = texto.replace(".", "").replace(",", ".");
        }
        try {
            return new BigDecimal(texto);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Valor numérico inválido: " + texto);
        }
    }

}
