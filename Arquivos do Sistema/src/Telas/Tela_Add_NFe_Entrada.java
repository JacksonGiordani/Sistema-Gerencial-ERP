/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Telas;

import Dal.GeradorDANFE;
import Dal.Dados_Objetos_NFe;
import Dal.ModuloConexao;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.AbstractDocument;
import java.math.BigDecimal;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import javax.swing.JTable;
import javax.swing.JScrollPane;

/**
 *
 * @author pichau
 */
public class Tela_Add_NFe_Entrada extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Tela_Add_NFe_Entrada.class.getName());

    /**
     * Creates new form Tela_Add_NFe
     */
    public Tela_Add_NFe_Entrada() {
        setUndecorated(true);
        initComponents();
        limparCampos();
        javax.swing.Timer temporizador = new javax.swing.Timer(3000, e -> {
            try {
                String quantidadeTexto = txtQuantidade.getText().trim();
                String valorTexto = txtVal_Unit.getText().trim();

                // Verifica se os dois campos estão preenchidos
                if (!quantidadeTexto.isEmpty() && !valorTexto.isEmpty()) {

                    double quantidade = Double.parseDouble(
                            quantidadeTexto.replace(",", ".")
                    );

                    double valorUnitario = Double.parseDouble(
                            valorTexto.replace(",", ".")
                    );

                    // Multiplica os valores
                    double total = quantidade * valorUnitario;

                    // Exibe o resultado no outro campo
                    txtVal_Total.setText(String.format(
                            java.util.Locale.US, "%.2f", total
                    ).replace(".", ","));
                }

            } catch (NumberFormatException ex) {
                // Aguarda até que os valores sejam válidos
            }
        });

        temporizador.start();

    }
    private void limparCampos() {
        String sql = "SELECT * FROM nf ORDER BY numero DESC LIMIT 1";

        try (Connection conexao = ModuloConexao.conector(); PreparedStatement pst 
                = conexao.prepareStatement(sql); java.sql.ResultSet rs = pst.executeQuery()) {

            if (rs.next()) {
                int ultimoId = rs.getInt("numero");
                txtCodigo_Nota.setText(String.valueOf(ultimoId + 1));
            } else {

                txtCodigo_Nota.setText("1");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Erro ao buscar último ID: " + e.getMessage());
            txtCodigo_Nota.setText("");
        }
    }

    private final List<ProdutoNota> produtosNota = new ArrayList<>();
    private int idPessoaNota = -1;
    private boolean pessoaConfirmada = false;

    private void confirmarPessoaNota() {
        if (pessoaConfirmada) {
            JOptionPane.showMessageDialog(
                    this,
                    "A pessoa já foi adicionada à nota fiscal.",
                    "Pessoa já confirmada",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        String documento = txtCPF_CNPJ.getText().replaceAll("\\D", "");
        String nome = txtNome.getText().trim();
        String telefone = txtTelefone.getText().trim();
        String email = txtEmail.getText().trim();

        if (!documento.matches("(\\d{11}|\\d{15})")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Informe um CPF com 11 dígitos ou um CNPJ com 15 dígitos.",
                    "Documento inválido",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (nome.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Informe o nome da pessoa.",
                    "Campo obrigatório",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        String sqlBuscar
                = "SELECT idPessoas FROM Pessoas WHERE CNPJ = ?";

        String sqlInserir
                = "INSERT INTO Pessoas (CNPJ, Nome, Contato, Emial) "
                + "VALUES (?, ?, ?, ?)";

        try (java.sql.Connection con = Dal.ModuloConexao.conector()) {

            // Verifica se a pessoa já existe.
            try (java.sql.PreparedStatement pst = con.prepareStatement(sqlBuscar)) {
                pst.setString(1, documento);

                try (java.sql.ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        idPessoaNota = rs.getInt("idPessoas");
                    }
                }
            }

            // Se não existe, cadastra a pessoa.
            if (idPessoaNota == -1) {
                try (java.sql.PreparedStatement pst
                        = con.prepareStatement(
                                sqlInserir,
                                java.sql.Statement.RETURN_GENERATED_KEYS
                        )) {

                            pst.setString(1, documento);
                            pst.setString(2, nome);
                            pst.setString(3, telefone);
                            pst.setString(4, email);

                            pst.executeUpdate();

                            try (java.sql.ResultSet rs = pst.getGeneratedKeys()) {
                                if (rs.next()) {
                                    idPessoaNota = rs.getInt(1);
                                }
                            }
                        }
            }
            //Erro de Busca
            if (idPessoaNota == -1) {
                throw new java.sql.SQLException(
                        "Não foi possível obter o ID da pessoa."
                );
            }

            pessoaConfirmada = true;

            // Bloqueia os campos da pessoa.
            txtCPF_CNPJ.setEditable(false);
            txtNome.setEditable(false);
            txtTelefone.setEditable(false);
            txtEmail.setEditable(false);

            // Impede nova pesquisa ou seleção de pessoa.
            btnPesquisar_Cliente.setEnabled(false);
            btnAdd_Pessoa.setEnabled(false);

            JOptionPane.showMessageDialog(
                    this,
                    "Pessoa confirmada para a nota fiscal!",
                    "Pessoa adicionada",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (java.sql.SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao salvar ou consultar a pessoa:\n" + e.getMessage(),
                    "Erro no banco de dados",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private static class ProdutoNota {

        int codigo;
        String descricao;
        int quantidade;
        BigDecimal valorUnitario;
        BigDecimal valorTotal;

        public ProdutoNota(
                int codigo,
                String descricao,
                int quantidade,
                BigDecimal valorUnitario,
                BigDecimal valorTotal) {

            this.codigo = codigo;
            this.descricao = descricao;
            this.quantidade = quantidade;
            this.valorUnitario = valorUnitario;
            this.valorTotal = valorTotal;
        }
    }

    private BigDecimal converterValor(String texto) {

        texto = texto.trim()
                .replace("R$", "")
                .replace(" ", "");

        if (texto.contains(",")) {
            texto = texto.replace(".", "")
                    .replace(",", ".");
        }

        return new BigDecimal(texto);
    }
    
    public int numero;
    
    private int salvarNotaNoBanco() throws Exception {

        if (!validarCampos()) {
            return -1;
        }

        
        LocalDate dataEmissao;
        LocalDate dataVencimento;

        // Itens da nota: tudo que foi adicionado na lista. Se o usuário preencheu
        // um produto e não clicou em adicionar, ele também entra.
        List<ProdutoNota> itens = new ArrayList<>(produtosNota);

        try {

            numero = Integer.parseInt(txtCodigo_Nota.getText().trim());
            dataEmissao = converterData(txtDataEmissao.getText());
            dataVencimento = converterData(txtData_Vencimento.getText());

            String codigoTxt = txtCodigo_Produto.getText().trim();
            String qtdTxt = txtQuantidade.getText().trim();

            if (!codigoTxt.isEmpty() && !qtdTxt.isEmpty()
                    && !txtVal_Unit.getText().trim().isEmpty()
                    && !txtVal_Total.getText().trim().isEmpty()) {

                int codigoAtual = Integer.parseInt(codigoTxt);
                boolean jaAdicionado = false;
                for (ProdutoNota p : itens) {
                    if (p.codigo == codigoAtual) {
                        jaAdicionado = true;
                        break;
                    }
                }
                if (!jaAdicionado) {
                    itens.add(new ProdutoNota(
                            codigoAtual,
                            txtDescricao.getText().trim(),
                            Integer.parseInt(qtdTxt),
                            converterValor(txtVal_Unit.getText()),
                            converterValor(txtVal_Total.getText())
                    ));
                }
            }

            if (numero <= 0 || itens.isEmpty()) {
                throw new IllegalArgumentException("Dados inválidos.");
            }

            for (ProdutoNota p : itens) {
                if (p.quantidade <= 0
                        || p.valorUnitario.signum() < 0
                        || p.valorTotal.signum() < 0) {
                    throw new IllegalArgumentException("Dados inválidos.");
                }
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Verifique os valores informados e se há ao menos um produto na nota.",
                    "Erro ao salvar nota",
                    JOptionPane.WARNING_MESSAGE
            );

            return -1;
        }

        BigDecimal totalProdutos = BigDecimal.ZERO;
        for (ProdutoNota p : itens) {
            totalProdutos = totalProdutos.add(p.valorTotal);
        }

        String sqlNota
                = "INSERT INTO nf ("
                + "numero, serie, modelo, tipo, tipo_operacao, "
                + "data_emissao, cliente_nome, cliente_cpf_cnpj, "
                + "cliente_telefone, cliente_email, "
                + "valor_produtos, valor_total_nota, "
                + "forma_pagamento, data_vencimento, "
                + "valor_pago, observacoes, "
                + "cliente_cep ,cliente_logradouro, cliente_numero_residencia, cliente_bairro, "
                + "cliente_cidade, cliente_estado, cliente_complemento "
                + ") VALUES (?, ?, '55', 'ENTRADA', ?, ?, ?, ?, "
                + "?, ?, ?, ?, ?, ?, ?, ?, "
                + "?, ?, ?, ?, ?, ?, ?)";

        String sqlItem
                = "INSERT INTO nf_item ("
                + "nf_id, item_numero, codigo, descricao, "
                + "quantidade, valor_unitario, valor_total"
                + ") VALUES (?, ?, ?, ?, ?, ?, ?)";

        try (Connection conexao = Dal.ModuloConexao.conector()) {

            conexao.setAutoCommit(false);

            try {

                int idNota;

                //Endereço
                String cep = "";
                String logradouro = "";
                String numeroResidencia = "";
                String bairro = "";
                String cidade = "";
                String estado = "";
                String complemento = "";

                String sqlEndereco
                        = "SELECT cep, logradouro, numero_residencia, bairro, "
                        + "cidade, estado, complemento "
                        + "FROM Pessoas WHERE idPessoas = ?";

                try (PreparedStatement pstEnd = conexao.prepareStatement(sqlEndereco)) {
                    pstEnd.setInt(1, idPessoaNota);

                    try (ResultSet rsEnd = pstEnd.executeQuery()) {
                        if (rsEnd.next()) {
                            cep = rsEnd.getString("cep");
                            logradouro = rsEnd.getString("logradouro");
                            numeroResidencia = rsEnd.getString("numero_residencia");
                            bairro = rsEnd.getString("bairro");
                            cidade = rsEnd.getString("cidade");
                            estado = rsEnd.getString("estado");
                            complemento = rsEnd.getString("complemento");
                        }
                    }
                }

                // =========================================
                // SALVAR CABEÇALHO DA NOTA
                // =========================================
                try (PreparedStatement pstNota = conexao.prepareStatement(
                        sqlNota, Statement.RETURN_GENERATED_KEYS)) {

                    pstNota.setInt(1, numero);
                    pstNota.setString(2, txtSerie.getText().trim());
                    pstNota.setString(3, txtTipo.getSelectedItem().toString());
                    pstNota.setDate(4, java.sql.Date.valueOf(dataEmissao));
                    pstNota.setString(5, txtNome.getText().trim());
                    pstNota.setString(6, txtCPF_CNPJ.getText().trim());
                    pstNota.setString(7, txtTelefone.getText().trim());
                    pstNota.setString(8, txtEmail.getText().trim());
                    pstNota.setBigDecimal(9, totalProdutos);   // valor_produtos
                    pstNota.setBigDecimal(10, totalProdutos);  // valor_total_nota
                    pstNota.setString(11, txtEspecie.getSelectedItem().toString());
                    pstNota.setDate(12, java.sql.Date.valueOf(dataVencimento));
                    pstNota.setBigDecimal(13, BigDecimal.ZERO);
                    pstNota.setString(14, txtObs.getText().trim());

                    //Salvar Endereço
                    pstNota.setString(15, cep);
                    pstNota.setString(16, logradouro);
                    pstNota.setString(17, numeroResidencia);
                    pstNota.setString(18, bairro);
                    pstNota.setString(19, cidade);
                    pstNota.setString(20, estado);
                    pstNota.setString(21, complemento);

                    pstNota.executeUpdate();

                    try (ResultSet rs = pstNota.getGeneratedKeys()) {
                        if (!rs.next()) {
                            throw new SQLException("Não foi possível obter o código da nota.");
                        }
                        idNota = rs.getInt(1);
                    }
                }

                // =========================================
                // SALVAR TODOS OS ITENS DA NOTA
                // =========================================
                try (PreparedStatement pstItem = conexao.prepareStatement(sqlItem)) {

                    int seq = 0;
                    for (ProdutoNota p : itens) {
                        seq++;
                        pstItem.setInt(1, idNota);
                        pstItem.setInt(2, seq);
                        pstItem.setString(3, String.valueOf(p.codigo));
                        pstItem.setString(4, p.descricao);
                        pstItem.setInt(5, p.quantidade);
                        pstItem.setBigDecimal(6, p.valorUnitario);
                        pstItem.setBigDecimal(7, p.valorTotal);
                        pstItem.executeUpdate();
                    }
                }

                // =========================================
                // CONFIRMAR TRANSAÇÃO
                // =========================================
                conexao.commit();

                return idNota;

            } catch (Exception ex) {

                conexao.rollback();

                throw ex;

            } finally {

                conexao.setAutoCommit(true);
            }
        }
    }

    private void atualizarValorTotalNota() {
        java.math.BigDecimal total = java.math.BigDecimal.ZERO;

        for (ProdutoNota produto : produtosNota) {
            total = total.add(produto.valorTotal);
        }

        lblVal_Total_Nota.setText(
                total.setScale(2, java.math.RoundingMode.HALF_UP)
                        .toString()
                        .replace(".", ",")
        );
    }

    private boolean validarCampos() {

        if (txtCodigo_Nota.getText().trim().isEmpty()
                || txtSerie.getText().trim().isEmpty()
                || txtDataEmissao.getText().replaceAll("\\D", "").length() != 8
                || txtTipo.getSelectedItem() == null
                || txtCPF_CNPJ.getText().trim().isEmpty()
                || txtNome.getText().trim().isEmpty()
                || txtTelefone.getText().trim().isEmpty()
                || txtEmail.getText().trim().isEmpty()
                || txtEspecie.getSelectedItem() == null
                || txtData_Vencimento.getText().replaceAll("\\D", "").length() != 8) {

            JOptionPane.showMessageDialog(
                    this,
                    "Preencha todos os campos obrigatórios:\n"
                    + "data de emissão e de vencimento completas (dd/mm/aaaa)\n",
                    "Campos obrigatórios",
                    JOptionPane.WARNING_MESSAGE
            );

            return false;
        }

        return true;
    }

    private LocalDate converterData(String texto) {

        DateTimeFormatter formato
                = DateTimeFormatter.ofPattern("dd/MM/uuuu")
                        .withResolverStyle(
                                java.time.format.ResolverStyle.STRICT
                        );

        return LocalDate.parse(texto.trim(), formato);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        jFormattedTextField1 = new javax.swing.JFormattedTextField();
        jFormattedTextField4 = new javax.swing.JFormattedTextField();
        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtCodigo_Nota = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        txtSerie = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtTipo = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        btnCadastrarProduto = new javax.swing.JButton();
        btnCancelarCadastro = new javax.swing.JButton();
        jLabel14 = new javax.swing.JLabel();
        txtCPF_CNPJ = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtNome = new javax.swing.JTextField();
        txtTelefone = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        txtObs = new javax.swing.JTextField();
        txtEspecie = new javax.swing.JComboBox<>();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        txtData_Vencimento = new javax.swing.JFormattedTextField();
        txtDataEmissao = new javax.swing.JFormattedTextField();
        jLabel11 = new javax.swing.JLabel();
        jLabel17 = new javax.swing.JLabel();
        txtCodigo_Produto = new javax.swing.JFormattedTextField();
        btnPesquisar_Porduto = new javax.swing.JButton();
        txtDescricao = new javax.swing.JTextField();
        jLabel18 = new javax.swing.JLabel();
        txtQuantidade = new javax.swing.JTextField();
        jLabel22 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel19 = new javax.swing.JLabel();
        txtVal_Unit = new javax.swing.JFormattedTextField();
        jLabel25 = new javax.swing.JLabel();
        txtVal_Total = new javax.swing.JFormattedTextField();
        jLabel21 = new javax.swing.JLabel();
        btnAdd_Produto = new javax.swing.JButton();
        btnVisualizar = new javax.swing.JButton();
        btnPesquisar_Cliente = new javax.swing.JButton();
        btnAdd_Pessoa = new javax.swing.JButton();
        jLabel26 = new javax.swing.JLabel();
        lblVal_Total_Nota = new javax.swing.JLabel();

        jLabel2.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel2.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Faixa_Produto_Servicos.png"))); // NOI18N

        jFormattedTextField1.setBackground(new java.awt.Color(230, 224, 255));
        jFormattedTextField1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(102, 0, 204), 2, true));
        try {
            jFormattedTextField1.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("#############")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }
        jFormattedTextField1.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jFormattedTextField1.addActionListener(this::jFormattedTextField1ActionPerformed);

        jFormattedTextField4.setText("jFormattedTextField4");

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));
        jPanel1.setPreferredSize(new java.awt.Dimension(968, 720));

        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Faixa_Mov_Entradas.png"))); // NOI18N

        jLabel8.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(16, 164, 35));
        jLabel8.setText("Código");

        txtCodigo_Nota.setBackground(new java.awt.Color(230, 255, 233));
        txtCodigo_Nota.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtCodigo_Nota.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));
        txtCodigo_Nota.setEnabled(false);

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(16, 164, 35));
        jLabel1.setText("Série");

        txtSerie.setBackground(new java.awt.Color(230, 255, 233));
        txtSerie.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtSerie.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));

        jLabel4.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(16, 164, 35));
        jLabel4.setText("Data de Emissão");

        jLabel5.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(16, 164, 35));
        jLabel5.setText("Tipo");

        txtTipo.setBackground(new java.awt.Color(230, 255, 233));
        txtTipo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "COMPRA", "DEVOLUÇÃO", "BONIFICAÇÃO", "BRINDE", "TRANSFERÊNCIA", "TROCA DE MERCADORIA" }));
        txtTipo.setToolTipText("");
        txtTipo.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));
        txtTipo.addActionListener(this::txtTipoActionPerformed);

        jLabel9.setFont(new java.awt.Font("Segoe UI Black", 1, 16)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(5, 91, 16));
        jLabel9.setText("INFORMAÇÕES DA NOTA");

        jLabel10.setFont(new java.awt.Font("Segoe UI Black", 1, 16)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(5, 91, 16));
        jLabel10.setText("FORNECEDOR");

        jLabel12.setFont(new java.awt.Font("Segoe UI Black", 1, 16)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(5, 91, 16));
        jLabel12.setText("PAGAMENTO");

        jLabel13.setFont(new java.awt.Font("Segoe UI Black", 1, 16)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(5, 91, 16));
        jLabel13.setText("OBSERVAÇÕES");

        btnCadastrarProduto.setBackground(new java.awt.Color(5, 91, 16));
        btnCadastrarProduto.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        btnCadastrarProduto.setForeground(new java.awt.Color(255, 255, 255));
        btnCadastrarProduto.setText("SALVAR");
        btnCadastrarProduto.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCadastrarProduto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnCadastrarProdutoMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnCadastrarProdutoMouseExited(evt);
            }
        });
        btnCadastrarProduto.addActionListener(this::btnCadastrarProdutoActionPerformed);

        btnCancelarCadastro.setBackground(new java.awt.Color(5, 91, 16));
        btnCancelarCadastro.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        btnCancelarCadastro.setForeground(new java.awt.Color(255, 255, 255));
        btnCancelarCadastro.setText("CANCELAR");
        btnCancelarCadastro.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCancelarCadastro.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnCancelarCadastroMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnCancelarCadastroMouseExited(evt);
            }
        });
        btnCancelarCadastro.addActionListener(this::btnCancelarCadastroActionPerformed);

        jLabel14.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel14.setForeground(new java.awt.Color(16, 164, 35));
        jLabel14.setText("CPF/CNPJ");

        txtCPF_CNPJ.setBackground(new java.awt.Color(230, 255, 233));
        txtCPF_CNPJ.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtCPF_CNPJ.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));
        txtCPF_CNPJ.addActionListener(this::txtCPF_CNPJActionPerformed);

        jLabel6.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(16, 164, 35));
        jLabel6.setText("Nome/Razão Social");

        txtNome.setBackground(new java.awt.Color(230, 255, 233));
        txtNome.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtNome.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));
        txtNome.addActionListener(this::txtNomeActionPerformed);

        txtTelefone.setBackground(new java.awt.Color(230, 255, 233));
        txtTelefone.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtTelefone.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));

        jLabel7.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(16, 164, 35));
        jLabel7.setText("Telefone ");

        jLabel15.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(16, 164, 35));
        jLabel15.setText("E-mail ");

        txtEmail.setBackground(new java.awt.Color(230, 255, 233));
        txtEmail.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtEmail.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));

        jLabel16.setBackground(new java.awt.Color(255, 255, 255));
        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/bordinha_mov_entrada.png"))); // NOI18N
        jLabel16.setOpaque(true);

        txtObs.setBackground(new java.awt.Color(230, 255, 233));
        txtObs.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtObs.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));

        txtEspecie.setBackground(new java.awt.Color(230, 255, 233));
        txtEspecie.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtEspecie.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Espécie", "Cartão de Crédito", "Cartão de Débito", "PIX", "TEF", "Cheque", "Vale-Alimentação" }));
        txtEspecie.setToolTipText("");
        txtEspecie.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));
        txtEspecie.addActionListener(this::txtEspecieActionPerformed);

        jLabel23.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(16, 164, 35));
        jLabel23.setText("Forma de Pagamento ");

        jLabel24.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(16, 164, 35));
        jLabel24.setText("Data de Vencimento ");

        txtData_Vencimento.setBackground(new java.awt.Color(230, 255, 233));
        txtData_Vencimento.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));
        try {
            txtData_Vencimento.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("##/##/####")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }
        txtData_Vencimento.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        txtDataEmissao.setBackground(new java.awt.Color(230, 255, 233));
        txtDataEmissao.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));
        try {
            txtDataEmissao.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("##/##/####")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }
        txtDataEmissao.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        jLabel11.setFont(new java.awt.Font("Segoe UI Black", 1, 16)); // NOI18N
        jLabel11.setForeground(new java.awt.Color(5, 91, 16));
        jLabel11.setText("PRODUTO");

        jLabel17.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel17.setForeground(new java.awt.Color(16, 164, 35));
        jLabel17.setText("Código");

        txtCodigo_Produto.setBackground(new java.awt.Color(230, 255, 233));
        txtCodigo_Produto.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));
        txtCodigo_Produto.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.NumberFormatter(new java.text.DecimalFormat("#0"))));
        txtCodigo_Produto.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        btnPesquisar_Porduto.setBackground(new java.awt.Color(0, 0, 153));
        btnPesquisar_Porduto.setFont(new java.awt.Font("Artifakt Element Black", 1, 30)); // NOI18N
        btnPesquisar_Porduto.setForeground(new java.awt.Color(255, 255, 255));
        btnPesquisar_Porduto.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Icone_Lupa_Verde.jpg.jpg"))); // NOI18N
        btnPesquisar_Porduto.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 0, true));
        btnPesquisar_Porduto.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPesquisar_Porduto.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnPesquisar_Porduto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnPesquisar_PordutoMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnPesquisar_PordutoMouseExited(evt);
            }
        });
        btnPesquisar_Porduto.addActionListener(this::btnPesquisar_PordutoActionPerformed);

        txtDescricao.setBackground(new java.awt.Color(230, 255, 233));
        txtDescricao.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtDescricao.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));

        jLabel18.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel18.setForeground(new java.awt.Color(16, 164, 35));
        jLabel18.setText("Nome");

        txtQuantidade.setBackground(new java.awt.Color(230, 255, 233));
        txtQuantidade.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtQuantidade.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));

        jLabel22.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(16, 164, 35));
        jLabel22.setText("Quantidade ");

        jLabel20.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(16, 164, 35));
        jLabel20.setText("Valor Unitário");

        jLabel19.setFont(new java.awt.Font("Segoe UI Black", 1, 20)); // NOI18N
        jLabel19.setForeground(new java.awt.Color(16, 164, 35));
        jLabel19.setText("R$");

        txtVal_Unit.setBackground(new java.awt.Color(230, 255, 233));
        txtVal_Unit.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));
        txtVal_Unit.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.NumberFormatter(new java.text.DecimalFormat("#0.00"))));
        txtVal_Unit.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtVal_Unit.addActionListener(this::txtVal_UnitActionPerformed);

        jLabel25.setFont(new java.awt.Font("Segoe UI Black", 1, 20)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(16, 164, 35));
        jLabel25.setText("R$");

        txtVal_Total.setBackground(new java.awt.Color(230, 255, 233));
        txtVal_Total.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(5, 91, 16), 2, true));
        txtVal_Total.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.NumberFormatter(new java.text.DecimalFormat("#0.00"))));
        txtVal_Total.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtVal_Total.addActionListener(this::txtVal_TotalActionPerformed);

        jLabel21.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(16, 164, 35));
        jLabel21.setText("Valor Total ");

        btnAdd_Produto.setBackground(new java.awt.Color(5, 91, 16));
        btnAdd_Produto.setFont(new java.awt.Font("Artifakt Element Black", 1, 30)); // NOI18N
        btnAdd_Produto.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd_Produto.setText("+");
        btnAdd_Produto.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAdd_Produto.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnAdd_Produto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnAdd_ProdutoMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnAdd_ProdutoMouseExited(evt);
            }
        });
        btnAdd_Produto.addActionListener(this::btnAdd_ProdutoActionPerformed);

        btnVisualizar.setBackground(new java.awt.Color(5, 91, 16));
        btnVisualizar.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        btnVisualizar.setForeground(new java.awt.Color(255, 255, 255));
        btnVisualizar.setText("VISUALIZAR");
        btnVisualizar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnVisualizar.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnVisualizar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnVisualizarMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnVisualizarMouseExited(evt);
            }
        });
        btnVisualizar.addActionListener(this::btnVisualizarActionPerformed);

        btnPesquisar_Cliente.setBackground(new java.awt.Color(0, 0, 153));
        btnPesquisar_Cliente.setFont(new java.awt.Font("Artifakt Element Black", 1, 30)); // NOI18N
        btnPesquisar_Cliente.setForeground(new java.awt.Color(255, 255, 255));
        btnPesquisar_Cliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Icone_Lupa_Verde.jpg.jpg"))); // NOI18N
        btnPesquisar_Cliente.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 0, true));
        btnPesquisar_Cliente.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPesquisar_Cliente.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnPesquisar_Cliente.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnPesquisar_ClienteMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnPesquisar_ClienteMouseExited(evt);
            }
        });
        btnPesquisar_Cliente.addActionListener(this::btnPesquisar_ClienteActionPerformed);

        btnAdd_Pessoa.setBackground(new java.awt.Color(5, 91, 16));
        btnAdd_Pessoa.setFont(new java.awt.Font("Artifakt Element Black", 1, 30)); // NOI18N
        btnAdd_Pessoa.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd_Pessoa.setText("+");
        btnAdd_Pessoa.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAdd_Pessoa.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnAdd_Pessoa.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnAdd_PessoaMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnAdd_PessoaMouseExited(evt);
            }
        });
        btnAdd_Pessoa.addActionListener(this::btnAdd_PessoaActionPerformed);

        jLabel26.setFont(new java.awt.Font("Segoe UI Black", 1, 16)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(0, 102, 0));
        jLabel26.setText("Valor da Nota: R$");

        lblVal_Total_Nota.setFont(new java.awt.Font("Segoe UI Black", 1, 16)); // NOI18N
        lblVal_Total_Nota.setForeground(new java.awt.Color(5, 91, 16));

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jLabel3, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(34, 34, 34)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtObs, javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txtEspecie, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(32, 32, 32)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel24, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txtData_Vencimento))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel14)
                                    .addComponent(txtCPF_CNPJ, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(btnPesquisar_Cliente, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtNome, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel6))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtTelefone, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel7))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel15)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(btnAdd_Pessoa, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                        .addComponent(btnCancelarCadastro, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnCadastrarProduto, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(jLabel26)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(lblVal_Total_Nota, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addComponent(jLabel12, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 892, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel10, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 892, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel9, javax.swing.GroupLayout.Alignment.LEADING, javax.swing.GroupLayout.PREFERRED_SIZE, 892, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel8)
                                            .addComponent(txtCodigo_Nota, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE))
                                        .addGap(18, 18, 18)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(txtSerie, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel1))
                                        .addGap(18, 18, 18)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                            .addComponent(txtDataEmissao))
                                        .addGap(39, 39, 39)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(txtTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel5))))
                                .addGap(0, 0, Short.MAX_VALUE)))
                        .addContainerGap(38, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel20)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGap(6, 6, 6)
                                        .addComponent(jLabel19)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(txtVal_Unit, javax.swing.GroupLayout.PREFERRED_SIZE, 182, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(12, 12, 12)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel21)
                                            .addComponent(jLabel18)
                                            .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addComponent(jLabel25)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                                .addComponent(txtVal_Total, javax.swing.GroupLayout.PREFERRED_SIZE, 175, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                .addComponent(btnAdd_Produto, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)
                                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                                .addComponent(btnVisualizar, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE))
                                            .addGroup(jPanel1Layout.createSequentialGroup()
                                                .addGap(279, 279, 279)
                                                .addComponent(jLabel22))))
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(txtDescricao, javax.swing.GroupLayout.PREFERRED_SIZE, 474, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(txtQuantidade, javax.swing.GroupLayout.PREFERRED_SIZE, 168, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addComponent(jLabel11, javax.swing.GroupLayout.PREFERRED_SIZE, 892, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel23)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtCodigo_Produto, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel17))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(btnPesquisar_Porduto, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(22, 22, 22)
                .addComponent(jLabel9)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(jLabel1)
                            .addComponent(jLabel4)
                            .addComponent(jLabel5))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED, 16, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtSerie, javax.swing.GroupLayout.DEFAULT_SIZE, 33, Short.MAX_VALUE)
                            .addComponent(txtCodigo_Nota)
                            .addComponent(txtDataEmissao)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(txtTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel10)
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel14)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtCPF_CNPJ, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel6)
                            .addComponent(jLabel7)
                            .addComponent(jLabel15))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtNome, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                        .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addComponent(txtTelefone, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnPesquisar_Cliente, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAdd_Pessoa, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addComponent(jLabel11)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(jLabel17)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCodigo_Produto))
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 7, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(jLabel22)
                                    .addComponent(jLabel18))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(txtQuantidade, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtDescricao, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addComponent(btnPesquisar_Porduto, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(18, 18, 18)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(btnAdd_Produto, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnVisualizar, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel20)
                            .addComponent(jLabel21))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(txtVal_Unit, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtVal_Total, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel25)
                            .addComponent(jLabel19, javax.swing.GroupLayout.PREFERRED_SIZE, 19, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel23)
                    .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtEspecie)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txtData_Vencimento)
                                .addGap(2, 2, 2)))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel13)
                        .addGap(18, 18, 18)
                        .addComponent(txtObs, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                    .addComponent(btnCancelarCadastro, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(btnCadastrarProduto, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGap(26, 26, 26)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(lblVal_Total_Nota, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(jLabel26))))
                        .addGap(26, 26, 26))
                    .addComponent(jLabel16, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 732, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnCadastrarProdutoMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCadastrarProdutoMouseEntered
        btnCadastrarProduto.setSize(165, 45);
    }//GEN-LAST:event_btnCadastrarProdutoMouseEntered

    private void btnCadastrarProdutoMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCadastrarProdutoMouseExited
        btnCadastrarProduto.setSize(160, 40);
    }//GEN-LAST:event_btnCadastrarProdutoMouseExited

    private void btnCadastrarProdutoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCadastrarProdutoActionPerformed
        if (!pessoaConfirmada || idPessoaNota == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Adicione e confirme uma pessoa antes de salvar a nota.",
                    "Pessoa não confirmada",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        try {

            int idNota = salvarNotaNoBanco();

            if (idNota == -1) {
                return;
            }

            JOptionPane.showMessageDialog(
                    this,
                    "Nota salva no banco de dados!\n"
                    + "Código interno: " + idNota,
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE
            );
            int escoia = JOptionPane.showConfirmDialog(
                    null,
                    "Deseja Imprimir a Nota?",
                    "Impressão",
                    JOptionPane.YES_NO_OPTION
            );
            if (escoia == JOptionPane.YES_OPTION) {
                Dados_Objetos_NFe nota = Dal.Dados_Banco_Dados_NFe.buscarPorId(numero);
                GeradorDANFE.gerarPDF(nota);
            }

            this.dispose();
            Tela_Entrada_NFe_NFSe tela = new Tela_Entrada_NFe_NFSe(null, false);
            tela.setVisible(true);

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao salvar a nota:\n" + ex.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();
        }

    }//GEN-LAST:event_btnCadastrarProdutoActionPerformed

    private void btnCancelarCadastroMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCancelarCadastroMouseEntered
        btnCancelarCadastro.setSize(165, 45);
    }//GEN-LAST:event_btnCancelarCadastroMouseEntered

    private void btnCancelarCadastroMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCancelarCadastroMouseExited
        btnCancelarCadastro.setSize(160, 40);
    }//GEN-LAST:event_btnCancelarCadastroMouseExited

    private void btnCancelarCadastroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarCadastroActionPerformed
        int resposta = JOptionPane.showConfirmDialog(
                null,
                "Deseja mesmo Cancelar o Cadastro da Nota?",
                "Confirmação",
                JOptionPane.YES_NO_OPTION
        );
        if (resposta == JOptionPane.YES_OPTION) {
            Tela_Entrada_NFe_NFSe arroz = new Tela_Entrada_NFe_NFSe(this, true);
            this.dispose();
            arroz.setVisible(true);
        }
    }//GEN-LAST:event_btnCancelarCadastroActionPerformed

    private void txtNomeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNomeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNomeActionPerformed

    private void jFormattedTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jFormattedTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jFormattedTextField1ActionPerformed

    private void txtTipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTipoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTipoActionPerformed

    private void txtEspecieActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEspecieActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtEspecieActionPerformed

    private void btnPesquisar_PordutoMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_PordutoMouseEntered
        btnPesquisar_Porduto.setSize(51, 40);
        btnPesquisar_Porduto.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Icone_Lupa_Verde_Maior.jpg")));
    }//GEN-LAST:event_btnPesquisar_PordutoMouseEntered

    private void btnPesquisar_PordutoMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_PordutoMouseExited
        btnPesquisar_Porduto.setSize(48, 37);
        btnPesquisar_Porduto.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Icone_Lupa_Verde.jpg.jpg")));
    }//GEN-LAST:event_btnPesquisar_PordutoMouseExited

    private void btnPesquisar_PordutoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPesquisar_PordutoActionPerformed
        String codigo = txtCodigo_Produto.getText().trim();

        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Digite o código do produto para pesquisar.",
                    "Pesquisa de produto",
                    JOptionPane.WARNING_MESSAGE
            );

            txtCodigo_Produto.requestFocus();
            return;
        }

        String sql = "SELECT idProdutoServicos, Nome, Descricao, Preco, Diferencial "
                + "FROM ProdutoServicos "
                + "WHERE idProdutoServicos = ?";

        try (Connection conexao = Dal.ModuloConexao.conector(); PreparedStatement pst = conexao.prepareStatement(sql)) {

            pst.setInt(1, Integer.parseInt(codigo));

            try (ResultSet rs = pst.executeQuery()) {

                if (rs.next()) {

                    // Código do produto
                    txtCodigo_Produto.setText(
                            String.valueOf(rs.getInt("idProdutoServicos"))
                    );

                    // Nome ou descrição do produto
                    String nome = rs.getString("Nome");
                    String descricao = rs.getString("Descricao");
                    
                    int diferencial = rs.getInt("Diferencial");
                    
                    if (diferencial != 0){
                        JOptionPane.showMessageDialog(null, "Selecione um item do tipo Produto!", "Item não Produto", JOptionPane.WARNING_MESSAGE);
                        return;
                    }
                    
                    if (nome == null || nome.trim().isEmpty()) {
                        nome = descricao;
                    }

                    txtDescricao.setText(
                            nome == null ? "" : nome
                    );

                    // Preço unitário
                    java.math.BigDecimal preco
                            = rs.getBigDecimal("Preco");

                    txtVal_Unit.setValue(preco);

                    // Quantidade padrão
                    if (txtQuantidade.getText().trim().isEmpty()) {
                        txtQuantidade.setText("1");
                    }

                    JOptionPane.showMessageDialog(
                            this,
                            "Produto encontrado com sucesso!",
                            "Pesquisa de produto",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } else {

                    JOptionPane.showMessageDialog(
                            this,
                            "Nenhum produto encontrado com esse código.",
                            "Produto não encontrado",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                    txtDescricao.setText("");
                    txtVal_Unit.setValue(null);
                    txtCodigo_Produto.requestFocus();
                }
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "O código do produto deve ser numérico.",
                    "Código inválido",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao pesquisar produto: " + ex.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );

            ex.printStackTrace();
        }

    }//GEN-LAST:event_btnPesquisar_PordutoActionPerformed

    private void txtVal_UnitActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtVal_UnitActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtVal_UnitActionPerformed

    private void txtVal_TotalActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtVal_TotalActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtVal_TotalActionPerformed

    private void btnAdd_ProdutoMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAdd_ProdutoMouseEntered
        btnAdd_Produto.setSize(51, 40);
    }//GEN-LAST:event_btnAdd_ProdutoMouseEntered

    private void btnAdd_ProdutoMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAdd_ProdutoMouseExited
        btnAdd_Produto.setSize(48, 37);
    }//GEN-LAST:event_btnAdd_ProdutoMouseExited

    private void btnAdd_ProdutoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd_ProdutoActionPerformed
        String codigo = txtCodigo_Produto.getText().trim();
        String descricao = txtDescricao.getText().trim();
        String quantidadeTexto = txtQuantidade.getText().trim();
        String valorUnitarioTexto = txtVal_Unit.getText().trim();
        String valorTotalTexto = txtVal_Total.getText().trim();

        // Verificar os campos obrigatórios do produto
        if (codigo.isEmpty()
                || descricao.isEmpty()
                || quantidadeTexto.isEmpty()
                || valorUnitarioTexto.isEmpty()
                || valorTotalTexto.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Pesquise um produto e preencha a quantidade e o valor.",
                    "Campos obrigatórios",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {
            int codigoProduto = Integer.parseInt(codigo);
            int quantidade = Integer.parseInt(quantidadeTexto);

            if (quantidade <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "A quantidade deve ser maior que zero.",
                        "Quantidade inválida",
                        JOptionPane.WARNING_MESSAGE
                );
                return;
            }

            // Impedir que o mesmo produto seja adicionado duas vezes
            for (ProdutoNota produto : produtosNota) {
                if (produto.codigo == codigoProduto) {
                    JOptionPane.showMessageDialog(
                            this,
                            "Esse produto já foi adicionado à nota.",
                            "Produto duplicado",
                            JOptionPane.WARNING_MESSAGE
                    );
                    return;
                }
            }

            // Adicionar o produto usando o total já calculado na tela
            ProdutoNota produto = new ProdutoNota(
                    codigoProduto,
                    descricao,
                    quantidade,
                    converterValor(valorUnitarioTexto),
                    converterValor(valorTotalTexto)
            );

            produtosNota.add(produto);
            atualizarValorTotalNota();

            JOptionPane.showMessageDialog(
                    this,
                    "Produto adicionado à nota com sucesso!",
                    "Sucesso",
                    JOptionPane.INFORMATION_MESSAGE
            );

            // Limpar os campos para adicionar outro produto
            txtCodigo_Produto.setText("");
            txtDescricao.setText("");
            txtQuantidade.setText("");
            txtVal_Unit.setValue(null);
            txtVal_Total.setValue(null);

            txtCodigo_Produto.requestFocus();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Verifique o código e a quantidade informados.",
                    "Dados inválidos",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }//GEN-LAST:event_btnAdd_ProdutoActionPerformed

    private void btnVisualizarMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnVisualizarMouseEntered
        btnVisualizar.setSize(136, 40);
    }//GEN-LAST:event_btnVisualizarMouseEntered

    private void btnVisualizarMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnVisualizarMouseExited
        btnVisualizar.setSize(133, 37);
    }//GEN-LAST:event_btnVisualizarMouseExited

    private void btnVisualizarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnVisualizarActionPerformed
        if (produtosNota.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Nenhum produto foi adicionado à nota.",
                    "Visualizar produtos",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        StringBuilder mensagem = new StringBuilder();

        mensagem.append("PRODUTOS ADICIONADOS À NOTA\n\n");

        for (ProdutoNota produto : produtosNota) {
            mensagem.append("Código: ")
                    .append(produto.codigo)
                    .append("\n");

            mensagem.append("Nome: ")
                    .append(produto.descricao)
                    .append("\n");

            mensagem.append("Quantidade vendida: ")
                    .append(produto.quantidade)
                    .append("\n");

            mensagem.append("Valor total: R$ ")
                    .append(produto.valorTotal)
                    .append("\n");

            mensagem.append("--------------------------------\n");
        }

        JOptionPane.showMessageDialog(
                this,
                mensagem.toString(),
                "Produtos da nota",
                JOptionPane.INFORMATION_MESSAGE
        );
    }//GEN-LAST:event_btnVisualizarActionPerformed

    private void btnPesquisar_ClienteMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_ClienteMouseEntered
        btnPesquisar_Cliente.setSize(51, 40);
        btnPesquisar_Cliente.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Icone_Lupa_Verde_Maior.jpg")));
    }//GEN-LAST:event_btnPesquisar_ClienteMouseEntered

    private void btnPesquisar_ClienteMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_ClienteMouseExited
        btnPesquisar_Cliente.setSize(48, 37);
        btnPesquisar_Cliente.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Icone_Lupa_Verde.jpg.jpg")));
    }//GEN-LAST:event_btnPesquisar_ClienteMouseExited

    private void btnPesquisar_ClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPesquisar_ClienteActionPerformed
        String documento = txtCPF_CNPJ.getText().trim();

        if (!documento.matches("(\\d{11}|\\d{15})")) {
            javax.swing.JOptionPane.showMessageDialog(
                    this,
                    "Digite um CPF com 11 números ou um CNPJ com 15 números.",
                    "Documento inválido",
                    javax.swing.JOptionPane.WARNING_MESSAGE
            );

            txtCPF_CNPJ.requestFocus();
            return;
        }

        String sql = "SELECT Nome, Contato, Emial "
                + "FROM pessoas "
                + "WHERE CNPJ = ?";

        try (Connection conexao = ModuloConexao.conector()) {

            if (conexao == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Não foi possível conectar ao banco de dados!",
                        "Erro",
                        JOptionPane.ERROR_MESSAGE
                );
                return;
            }

            try (java.sql.PreparedStatement pst = conexao.prepareStatement(sql)) {

                pst.setString(1, documento);

                try (java.sql.ResultSet rs = pst.executeQuery()) {

                    if (rs.next()) {
                        // Preenche os campos com os dados encontrados
                        txtNome.setText(rs.getString("Nome"));
                        txtTelefone.setText(rs.getString("Contato"));
                        txtEmail.setText(rs.getString("Emial"));

                    } else {
                        JOptionPane.showMessageDialog(
                                this,
                                "Nenhuma pessoa encontrada com esse CPF/CNPJ.",
                                "Cadastro não encontrado",
                                JOptionPane.INFORMATION_MESSAGE
                        );

                        txtNome.setText("");
                        txtTelefone.setText("");
                        txtEmail.setText("");
                    }
                }
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao consultar o banco de dados: " + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }//GEN-LAST:event_btnPesquisar_ClienteActionPerformed

    private void btnAdd_PessoaMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAdd_PessoaMouseEntered
        btnAdd_Pessoa.setSize(59, 33);
    }//GEN-LAST:event_btnAdd_PessoaMouseEntered

    private void btnAdd_PessoaMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAdd_PessoaMouseExited
        btnAdd_Pessoa.setSize(56, 30);
    }//GEN-LAST:event_btnAdd_PessoaMouseExited

    private void btnAdd_PessoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd_PessoaActionPerformed
        confirmarPessoaNota();
    }//GEN-LAST:event_btnAdd_PessoaActionPerformed

    private void txtCPF_CNPJActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCPF_CNPJActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCPF_CNPJActionPerformed

    /**
     * @param args the command line arguments
     */
    public static void main(String args[]) {
        /* Set the Nimbus look and feel */
        //<editor-fold defaultstate="collapsed" desc=" Look and feel setting code (optional) ">
        /* If Nimbus (introduced in Java SE 6) is not available, stay with the default look and feel.
         * For details see http://download.oracle.com/javase/tutorial/uiswing/lookandfeel/plaf.html 
         */
        try {
            for (javax.swing.UIManager.LookAndFeelInfo info : javax.swing.UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    javax.swing.UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
        }
        //</editor-fold>

        /* Create and display the form */
        java.awt.EventQueue.invokeLater(() -> new Tela_Add_NFe_Entrada().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd_Pessoa;
    private javax.swing.JButton btnAdd_Produto;
    private javax.swing.JButton btnCadastrarProduto;
    private javax.swing.JButton btnCancelarCadastro;
    private javax.swing.JButton btnPesquisar_Cliente;
    private javax.swing.JButton btnPesquisar_Porduto;
    private javax.swing.JButton btnVisualizar;
    private javax.swing.JFormattedTextField jFormattedTextField1;
    private javax.swing.JFormattedTextField jFormattedTextField4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel17;
    private javax.swing.JLabel jLabel18;
    private javax.swing.JLabel jLabel19;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JLabel lblVal_Total_Nota;
    private javax.swing.JTextField txtCPF_CNPJ;
    private javax.swing.JTextField txtCodigo_Nota;
    private javax.swing.JFormattedTextField txtCodigo_Produto;
    private javax.swing.JFormattedTextField txtDataEmissao;
    private javax.swing.JFormattedTextField txtData_Vencimento;
    private javax.swing.JTextField txtDescricao;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JComboBox<String> txtEspecie;
    private javax.swing.JTextField txtNome;
    private javax.swing.JTextField txtObs;
    private javax.swing.JTextField txtQuantidade;
    private javax.swing.JTextField txtSerie;
    private javax.swing.JTextField txtTelefone;
    private javax.swing.JComboBox<String> txtTipo;
    private javax.swing.JFormattedTextField txtVal_Total;
    private javax.swing.JFormattedTextField txtVal_Unit;
    // End of variables declaration//GEN-END:variables
}
