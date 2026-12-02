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
public class Tela_Add_OS_Cabecalho extends javax.swing.JFrame {
    
    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Tela_Add_OS_Cabecalho.class.getName());

    /**
     * Creates new form Tela_Add_NFe
     */
    public Tela_Add_OS_Cabecalho() {
        setUndecorated(true);
        initComponents();
        
        
    }
    
    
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

        String documento = txtCPF_CNPJ_Cliente.getText().replaceAll("\\D", "");
        String nome = txtNome_Cliente.getText().trim();
        String telefone = txtTelefone_Cliente.getText().trim();
        String email = txtEmail_Cliente.getText().trim();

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
            txtCPF_CNPJ_Cliente.setEditable(false);
            txtNome_Cliente.setEditable(false);
            txtTelefone_Cliente.setEditable(false);
            txtEmail_Cliente.setEditable(false);

            // Impede nova pesquisa ou seleção de pessoa.
            btnPesquisar_Cliente1.setEnabled(false);
            btnAdd_Cliente.setEnabled(false);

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
    
    // ================== FORNECEDOR DA NOTA ==================
    private int idFornecedorNota = -1;
    private boolean fornecedorConfirmado = false;

    // Endereço do fornecedor (vem da tabela Pessoas; não aparece na tela)
    private String fornecedorCep = "";
    private String fornecedorLogradouro = "";
    private String fornecedorNumeroResidencia = "";
    private String fornecedorBairro = "";
    private String fornecedorCidade = "";
    private String fornecedorEstado = "";
    private String fornecedorComplemento = "";

    private String valorOuVazio(String valor) {
        return valor == null ? "" : valor;
    }

    private void limparDadosFornecedor() {
        idFornecedorNota = -1;
        txtNome_Fornecedor.setText("");
        txtTelefone_Fornecedor.setText("");
        txtEmail_Fornecedor.setText("");
        fornecedorCep = "";
        fornecedorLogradouro = "";
        fornecedorNumeroResidencia = "";
        fornecedorBairro = "";
        fornecedorCidade = "";
        fornecedorEstado = "";
        fornecedorComplemento = "";
    }

    /**
     * Busca o fornecedor pelo CPF/CNPJ digitado e preenche nome, telefone e
     * e-mail na tela. O endereço completo é guardado nas variáveis
     * fornecedor*. Só aceita Pessoas com Diferencial = 0.
     *
     * @return true se um fornecedor válido foi carregado.
     */
    private boolean carregarFornecedor() {
        String documento = txtCPF_CNPJ_Fornecedor.getText().replaceAll("\\D", "");

        if (!documento.matches("(\\d{11}|\\d{15})")) {
            JOptionPane.showMessageDialog(
                    this,
                    "Digite um CPF com 11 números ou um CNPJ com 15 números.",
                    "Documento inválido",
                    JOptionPane.WARNING_MESSAGE
            );
            txtCPF_CNPJ_Fornecedor.requestFocus();
            return false;
        }

        String sql = "SELECT idPessoas, Nome, Contato, Emial, Diferencial, "
                + "cep, logradouro, numero_residencia, bairro, cidade, estado, complemento "
                + "FROM Pessoas "
                + "WHERE CNPJ = ?";

        try (Connection conexao = ModuloConexao.conector()) {

            if (conexao == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Não foi possível conectar ao banco de dados!",
                        "Erro",
                        JOptionPane.ERROR_MESSAGE
                );
                return false;
            }

            try (PreparedStatement pst = conexao.prepareStatement(sql)) {
                pst.setString(1, documento);

                try (ResultSet rs = pst.executeQuery()) {

                    if (!rs.next()) {
                        limparDadosFornecedor();
                        JOptionPane.showMessageDialog(
                                this,
                                "Nenhuma pessoa encontrada com esse CPF/CNPJ.",
                                "Cadastro não encontrado",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                        return false;
                    }

                    // Só Fornecedor (Diferencial = 0). NULL também é recusado.
                    int diferencial = rs.getInt("Diferencial");
                    boolean diferencialNulo = rs.wasNull();

                    if (diferencialNulo || diferencial != 0) {
                        limparDadosFornecedor();
                        JOptionPane.showMessageDialog(
                                this,
                                "A pessoa encontrada não é um Fornecedor.\n"
                                + "Informe o CPF/CNPJ de um cadastro do tipo Fornecedor.",
                                "Não é fornecedor",
                                JOptionPane.ERROR_MESSAGE
                        );
                        txtCPF_CNPJ_Fornecedor.requestFocus();
                        return false;
                    }

                    idFornecedorNota = rs.getInt("idPessoas");

                    txtNome_Fornecedor.setText(valorOuVazio(rs.getString("Nome")));
                    txtTelefone_Fornecedor.setText(valorOuVazio(rs.getString("Contato")));
                    txtEmail_Fornecedor.setText(valorOuVazio(rs.getString("Emial")));

                    fornecedorCep = valorOuVazio(rs.getString("cep"));
                    fornecedorLogradouro = valorOuVazio(rs.getString("logradouro"));
                    fornecedorNumeroResidencia = valorOuVazio(rs.getString("numero_residencia"));
                    fornecedorBairro = valorOuVazio(rs.getString("bairro"));
                    fornecedorCidade = valorOuVazio(rs.getString("cidade"));
                    fornecedorEstado = valorOuVazio(rs.getString("estado"));
                    fornecedorComplemento = valorOuVazio(rs.getString("complemento"));

                    return true;
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao consultar o banco de dados: " + e.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
            return false;
        }
    }

    /**
     * Confirma o fornecedor na nota: revalida no banco (existe e Diferencial = 0),
     * carrega os dados/endereço e bloqueia os campos.
     */
    private void confirmarFornecedorNota() {
        if (fornecedorConfirmado) {
            JOptionPane.showMessageDialog(
                    this,
                    "O fornecedor já foi adicionado à nota fiscal.",
                    "Fornecedor já confirmado",
                    JOptionPane.INFORMATION_MESSAGE
            );
            return;
        }

        if (!carregarFornecedor()) {
            return;
        }

        fornecedorConfirmado = true;

        txtCPF_CNPJ_Fornecedor.setEditable(false);
        txtNome_Fornecedor.setEditable(false);
        txtTelefone_Fornecedor.setEditable(false);
        txtEmail_Fornecedor.setEditable(false);

        btnPesquisar_Fornecedor.setEnabled(false);
        btnAdd__Fornecedor.setEnabled(false);

        JOptionPane.showMessageDialog(
                this,
                "Fornecedor confirmado para a nota fiscal!",
                "Fornecedor adicionado",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
    
    
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        jFormattedTextField1 = new javax.swing.JFormattedTextField();
        jFormattedTextField4 = new javax.swing.JFormattedTextField();
        btnPesquisar_Cliente = new javax.swing.JButton();
        btnAdd_Pessoa = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel3 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtCodigo = new javax.swing.JTextField();
        jLabel1 = new javax.swing.JLabel();
        txtSerie = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtTipo = new javax.swing.JComboBox<>();
        jLabel9 = new javax.swing.JLabel();
        jLabel10 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        jLabel13 = new javax.swing.JLabel();
        btnAvancar = new javax.swing.JButton();
        btnCancelarCadastro = new javax.swing.JButton();
        jLabel14 = new javax.swing.JLabel();
        txtCPF_CNPJ_Cliente = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtNome_Cliente = new javax.swing.JTextField();
        txtTelefone_Cliente = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        jLabel15 = new javax.swing.JLabel();
        txtEmail_Cliente = new javax.swing.JTextField();
        jLabel16 = new javax.swing.JLabel();
        txtObs = new javax.swing.JTextField();
        txtEspecie = new javax.swing.JComboBox<>();
        jLabel23 = new javax.swing.JLabel();
        jLabel24 = new javax.swing.JLabel();
        txtDataVencimento = new javax.swing.JFormattedTextField();
        txtDataEmissao = new javax.swing.JFormattedTextField();
        jLabel25 = new javax.swing.JLabel();
        jLabel26 = new javax.swing.JLabel();
        txtCPF_CNPJ_Fornecedor = new javax.swing.JTextField();
        jLabel27 = new javax.swing.JLabel();
        txtNome_Fornecedor = new javax.swing.JTextField();
        jLabel28 = new javax.swing.JLabel();
        txtTelefone_Fornecedor = new javax.swing.JTextField();
        jLabel29 = new javax.swing.JLabel();
        txtEmail_Fornecedor = new javax.swing.JTextField();
        jPanel3 = new javax.swing.JPanel();
        jPanel4 = new javax.swing.JPanel();
        btnPesquisar_Cliente1 = new javax.swing.JButton();
        btnAdd_Cliente = new javax.swing.JButton();
        btnPesquisar_Fornecedor = new javax.swing.JButton();
        btnAdd__Fornecedor = new javax.swing.JButton();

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

        btnPesquisar_Cliente.setBackground(new java.awt.Color(0, 0, 153));
        btnPesquisar_Cliente.setFont(new java.awt.Font("Artifakt Element Black", 1, 30)); // NOI18N
        btnPesquisar_Cliente.setForeground(new java.awt.Color(255, 255, 255));
        btnPesquisar_Cliente.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Icone_Lupa_Azul.jpg"))); // NOI18N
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

        btnAdd_Pessoa.setBackground(new java.awt.Color(0, 0, 153));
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

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));
        jPanel1.setPreferredSize(new java.awt.Dimension(968, 720));

        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Faixa_Mov_OS.png"))); // NOI18N

        jLabel8.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 236));
        jLabel8.setText("Código");

        txtCodigo.setBackground(new java.awt.Color(224, 241, 255));
        txtCodigo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtCodigo.setForeground(new java.awt.Color(0, 0, 0));
        txtCodigo.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 236));
        jLabel1.setText("Série");

        txtSerie.setBackground(new java.awt.Color(224, 241, 255));
        txtSerie.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtSerie.setForeground(new java.awt.Color(0, 0, 0));
        txtSerie.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));

        jLabel4.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel4.setForeground(new java.awt.Color(0, 0, 236));
        jLabel4.setText("Data de Emissão");

        jLabel5.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel5.setForeground(new java.awt.Color(0, 0, 236));
        jLabel5.setText("Tipo");

        txtTipo.setBackground(new java.awt.Color(224, 241, 255));
        txtTipo.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtTipo.setForeground(new java.awt.Color(0, 0, 0));
        txtTipo.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Venda", "Devolução", "Bonificação", "Brinde", "Transferência", "Troca de Mercadoria", "Perda/Avaria", "Roubo/Furto" }));
        txtTipo.setToolTipText("");
        txtTipo.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));
        txtTipo.addActionListener(this::txtTipoActionPerformed);

        jLabel9.setFont(new java.awt.Font("Segoe UI Black", 1, 16)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 153));
        jLabel9.setText("INFORMAÇÕES DA NOTA");

        jLabel10.setFont(new java.awt.Font("Segoe UI Black", 1, 16)); // NOI18N
        jLabel10.setForeground(new java.awt.Color(0, 0, 153));
        jLabel10.setText("CLIENTE");

        jLabel12.setFont(new java.awt.Font("Segoe UI Black", 1, 16)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(0, 0, 153));
        jLabel12.setText("PAGAMENTO");

        jLabel13.setFont(new java.awt.Font("Segoe UI Black", 1, 16)); // NOI18N
        jLabel13.setForeground(new java.awt.Color(0, 0, 153));
        jLabel13.setText("OBSERVAÇÕES");

        btnAvancar.setBackground(new java.awt.Color(0, 0, 153));
        btnAvancar.setFont(new java.awt.Font("Segoe UI Black", 1, 14)); // NOI18N
        btnAvancar.setForeground(new java.awt.Color(255, 255, 255));
        btnAvancar.setText("AVANÇAR");
        btnAvancar.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAvancar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnAvancarMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnAvancarMouseExited(evt);
            }
        });
        btnAvancar.addActionListener(this::btnAvancarActionPerformed);

        btnCancelarCadastro.setBackground(new java.awt.Color(0, 0, 153));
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
        jLabel14.setForeground(new java.awt.Color(0, 0, 236));
        jLabel14.setText("CPF/CNPJ");

        txtCPF_CNPJ_Cliente.setBackground(new java.awt.Color(224, 241, 255));
        txtCPF_CNPJ_Cliente.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtCPF_CNPJ_Cliente.setForeground(new java.awt.Color(0, 0, 0));
        txtCPF_CNPJ_Cliente.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));

        jLabel6.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel6.setForeground(new java.awt.Color(0, 0, 236));
        jLabel6.setText("Nome/Razão Social");

        txtNome_Cliente.setBackground(new java.awt.Color(224, 241, 255));
        txtNome_Cliente.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtNome_Cliente.setForeground(new java.awt.Color(0, 0, 0));
        txtNome_Cliente.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));
        txtNome_Cliente.addActionListener(this::txtNome_ClienteActionPerformed);

        txtTelefone_Cliente.setBackground(new java.awt.Color(224, 241, 255));
        txtTelefone_Cliente.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtTelefone_Cliente.setForeground(new java.awt.Color(0, 0, 0));
        txtTelefone_Cliente.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));

        jLabel7.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel7.setForeground(new java.awt.Color(0, 0, 236));
        jLabel7.setText("Telefone ");

        jLabel15.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel15.setForeground(new java.awt.Color(0, 0, 236));
        jLabel15.setText("E-mail ");

        txtEmail_Cliente.setBackground(new java.awt.Color(224, 241, 255));
        txtEmail_Cliente.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtEmail_Cliente.setForeground(new java.awt.Color(0, 0, 0));
        txtEmail_Cliente.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));

        jLabel16.setBackground(new java.awt.Color(255, 255, 255));
        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/bordinha_mov_saida.png"))); // NOI18N
        jLabel16.setOpaque(true);

        txtObs.setBackground(new java.awt.Color(224, 241, 255));
        txtObs.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtObs.setForeground(new java.awt.Color(0, 0, 0));
        txtObs.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));

        txtEspecie.setBackground(new java.awt.Color(224, 241, 255));
        txtEspecie.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtEspecie.setForeground(new java.awt.Color(0, 0, 0));
        txtEspecie.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Espécie", "Cartão de Crédito", "Cartão de Débito", "PIX", "TEF", "Cheque", "Vale-Alimentação" }));
        txtEspecie.setToolTipText("");
        txtEspecie.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));
        txtEspecie.addActionListener(this::txtEspecieActionPerformed);

        jLabel23.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(0, 0, 236));
        jLabel23.setText("Forma de Pagamento ");

        jLabel24.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel24.setForeground(new java.awt.Color(0, 0, 236));
        jLabel24.setText("Data de Vencimento ");

        txtDataVencimento.setBackground(new java.awt.Color(224, 241, 255));
        txtDataVencimento.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));
        txtDataVencimento.setForeground(new java.awt.Color(0, 0, 0));
        try {
            txtDataVencimento.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("##/##/####")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }
        txtDataVencimento.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        txtDataEmissao.setBackground(new java.awt.Color(224, 241, 255));
        txtDataEmissao.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));
        txtDataEmissao.setForeground(new java.awt.Color(0, 0, 0));
        try {
            txtDataEmissao.setFormatterFactory(new javax.swing.text.DefaultFormatterFactory(new javax.swing.text.MaskFormatter("##/##/####")));
        } catch (java.text.ParseException ex) {
            ex.printStackTrace();
        }
        txtDataEmissao.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N

        jLabel25.setFont(new java.awt.Font("Segoe UI Black", 1, 16)); // NOI18N
        jLabel25.setForeground(new java.awt.Color(0, 0, 153));
        jLabel25.setText("FORNECEDOR");

        jLabel26.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel26.setForeground(new java.awt.Color(0, 0, 236));
        jLabel26.setText("CPF/CNPJ");

        txtCPF_CNPJ_Fornecedor.setBackground(new java.awt.Color(224, 241, 255));
        txtCPF_CNPJ_Fornecedor.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtCPF_CNPJ_Fornecedor.setForeground(new java.awt.Color(0, 0, 0));
        txtCPF_CNPJ_Fornecedor.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));

        jLabel27.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel27.setForeground(new java.awt.Color(0, 0, 236));
        jLabel27.setText("Nome/Razão Social");

        txtNome_Fornecedor.setBackground(new java.awt.Color(224, 241, 255));
        txtNome_Fornecedor.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtNome_Fornecedor.setForeground(new java.awt.Color(0, 0, 0));
        txtNome_Fornecedor.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));
        txtNome_Fornecedor.addActionListener(this::txtNome_FornecedorActionPerformed);

        jLabel28.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel28.setForeground(new java.awt.Color(0, 0, 236));
        jLabel28.setText("Telefone ");

        txtTelefone_Fornecedor.setBackground(new java.awt.Color(224, 241, 255));
        txtTelefone_Fornecedor.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtTelefone_Fornecedor.setForeground(new java.awt.Color(0, 0, 0));
        txtTelefone_Fornecedor.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));

        jLabel29.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel29.setForeground(new java.awt.Color(0, 0, 236));
        jLabel29.setText("E-mail ");

        txtEmail_Fornecedor.setBackground(new java.awt.Color(224, 241, 255));
        txtEmail_Fornecedor.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtEmail_Fornecedor.setForeground(new java.awt.Color(0, 0, 0));
        txtEmail_Fornecedor.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));

        jPanel3.setBackground(new java.awt.Color(0, 0, 0));
        jPanel3.setPreferredSize(new java.awt.Dimension(0, 3));

        javax.swing.GroupLayout jPanel3Layout = new javax.swing.GroupLayout(jPanel3);
        jPanel3.setLayout(jPanel3Layout);
        jPanel3Layout.setHorizontalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 3, Short.MAX_VALUE)
        );

        jPanel4.setBackground(new java.awt.Color(0, 0, 0));
        jPanel4.setPreferredSize(new java.awt.Dimension(0, 3));

        javax.swing.GroupLayout jPanel4Layout = new javax.swing.GroupLayout(jPanel4);
        jPanel4.setLayout(jPanel4Layout);
        jPanel4Layout.setHorizontalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 0, Short.MAX_VALUE)
        );
        jPanel4Layout.setVerticalGroup(
            jPanel4Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 3, Short.MAX_VALUE)
        );

        btnPesquisar_Cliente1.setBackground(new java.awt.Color(0, 0, 153));
        btnPesquisar_Cliente1.setFont(new java.awt.Font("Artifakt Element Black", 1, 30)); // NOI18N
        btnPesquisar_Cliente1.setForeground(new java.awt.Color(255, 255, 255));
        btnPesquisar_Cliente1.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Icone_Lupa_Azul.jpg"))); // NOI18N
        btnPesquisar_Cliente1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 0, true));
        btnPesquisar_Cliente1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPesquisar_Cliente1.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnPesquisar_Cliente1.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnPesquisar_Cliente1MouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnPesquisar_Cliente1MouseExited(evt);
            }
        });
        btnPesquisar_Cliente1.addActionListener(this::btnPesquisar_Cliente1ActionPerformed);

        btnAdd_Cliente.setBackground(new java.awt.Color(0, 0, 153));
        btnAdd_Cliente.setFont(new java.awt.Font("Artifakt Element Black", 1, 30)); // NOI18N
        btnAdd_Cliente.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd_Cliente.setText("+");
        btnAdd_Cliente.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAdd_Cliente.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnAdd_Cliente.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnAdd_ClienteMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnAdd_ClienteMouseExited(evt);
            }
        });
        btnAdd_Cliente.addActionListener(this::btnAdd_ClienteActionPerformed);

        btnPesquisar_Fornecedor.setBackground(new java.awt.Color(0, 0, 153));
        btnPesquisar_Fornecedor.setFont(new java.awt.Font("Artifakt Element Black", 1, 30)); // NOI18N
        btnPesquisar_Fornecedor.setForeground(new java.awt.Color(255, 255, 255));
        btnPesquisar_Fornecedor.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Icone_Lupa_Azul.jpg"))); // NOI18N
        btnPesquisar_Fornecedor.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 0, true));
        btnPesquisar_Fornecedor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPesquisar_Fornecedor.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnPesquisar_Fornecedor.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnPesquisar_FornecedorMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnPesquisar_FornecedorMouseExited(evt);
            }
        });
        btnPesquisar_Fornecedor.addActionListener(this::btnPesquisar_FornecedorActionPerformed);

        btnAdd__Fornecedor.setBackground(new java.awt.Color(0, 0, 153));
        btnAdd__Fornecedor.setFont(new java.awt.Font("Artifakt Element Black", 1, 30)); // NOI18N
        btnAdd__Fornecedor.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd__Fornecedor.setText("+");
        btnAdd__Fornecedor.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAdd__Fornecedor.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnAdd__Fornecedor.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnAdd__FornecedorMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnAdd__FornecedorMouseExited(evt);
            }
        });
        btnAdd__Fornecedor.addActionListener(this::btnAdd__FornecedorActionPerformed);

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(32, 32, 32)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btnCancelarCadastro, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addComponent(btnAvancar, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(txtEspecie, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                    .addComponent(jLabel24, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                    .addComponent(txtDataVencimento, javax.swing.GroupLayout.PREFERRED_SIZE, 130, javax.swing.GroupLayout.PREFERRED_SIZE))))
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(txtObs, javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel13, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(518, 518, 518))))
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                        .addComponent(jLabel25, javax.swing.GroupLayout.PREFERRED_SIZE, 892, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                .addComponent(jLabel23)
                                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, 892, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel14)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                            .addComponent(txtCPF_CNPJ_Cliente, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(btnPesquisar_Cliente1, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGap(18, 18, 18)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txtNome_Cliente, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel6))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txtTelefone_Cliente, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel7))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel15)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                            .addComponent(txtEmail_Cliente, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                            .addComponent(btnAdd_Cliente, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addComponent(jLabel12, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel10, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel9, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel8)
                                        .addComponent(txtCodigo, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addGap(18, 18, 18)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txtSerie, javax.swing.GroupLayout.PREFERRED_SIZE, 133, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel1))
                                    .addGap(18, 18, 18)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                        .addComponent(jLabel4, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                        .addComponent(txtDataEmissao))
                                    .addGap(18, 18, 18)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txtTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 244, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel5)))
                                .addComponent(jPanel4, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 892, Short.MAX_VALUE)
                                .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel26)
                                        .addGroup(jPanel1Layout.createSequentialGroup()
                                            .addComponent(txtCPF_CNPJ_Fornecedor, javax.swing.GroupLayout.PREFERRED_SIZE, 129, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                            .addComponent(btnPesquisar_Fornecedor, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 23, Short.MAX_VALUE)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txtNome_Fornecedor, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel27))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(txtTelefone_Fornecedor, javax.swing.GroupLayout.PREFERRED_SIZE, 153, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(jLabel28))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(jLabel29)
                                        .addComponent(txtEmail_Fornecedor, javax.swing.GroupLayout.PREFERRED_SIZE, 218, javax.swing.GroupLayout.PREFERRED_SIZE))
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(btnAdd__Fornecedor, javax.swing.GroupLayout.PREFERRED_SIZE, 56, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addContainerGap(17, Short.MAX_VALUE)))))
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 920, javax.swing.GroupLayout.PREFERRED_SIZE)))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(28, 28, 28)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel8)
                            .addComponent(jLabel1)
                            .addComponent(jLabel4))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(txtSerie)
                            .addComponent(txtCodigo)
                            .addComponent(txtDataEmissao, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel5)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(txtTipo, javax.swing.GroupLayout.PREFERRED_SIZE, 33, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(jLabel10)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(jLabel14)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(txtCPF_CNPJ_Cliente, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addComponent(btnPesquisar_Cliente1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel6)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtNome_Cliente, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                .addComponent(txtEmail_Cliente, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addComponent(txtTelefone_Cliente, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(30, 30, 30))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel7)
                            .addComponent(jLabel15))
                        .addGap(4, 4, 4)
                        .addComponent(btnAdd_Cliente, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(27, 27, 27)))
                .addComponent(jLabel25)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(35, 35, 35)
                        .addComponent(btnAdd__Fornecedor, javax.swing.GroupLayout.PREFERRED_SIZE, 39, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                .addGroup(jPanel1Layout.createSequentialGroup()
                                    .addComponent(jLabel26)
                                    .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                    .addComponent(txtCPF_CNPJ_Fornecedor, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                            .addComponent(jLabel28)
                                            .addComponent(jLabel29))
                                        .addGap(40, 40, 40))
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                                        .addComponent(txtEmail_Fornecedor, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(txtTelefone_Fornecedor, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addComponent(btnPesquisar_Fornecedor, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel27)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addComponent(txtNome_Fornecedor, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)))))
                .addGap(18, 18, 18)
                .addComponent(jPanel4, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(jLabel12)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 9, Short.MAX_VALUE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(jLabel24, javax.swing.GroupLayout.PREFERRED_SIZE, 16, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel23))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtDataVencimento, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(txtEspecie, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(jLabel13)
                        .addGap(18, 18, 18)
                        .addComponent(txtObs, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(23, 23, 23)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(btnCancelarCadastro, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnAvancar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(32, 32, 32))
                    .addComponent(jLabel16, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 930, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 752, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void jFormattedTextField1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jFormattedTextField1ActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jFormattedTextField1ActionPerformed

    private void txtEspecieActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtEspecieActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtEspecieActionPerformed

    private void txtNome_ClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNome_ClienteActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNome_ClienteActionPerformed

    private void btnCancelarCadastroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarCadastroActionPerformed
        int resposta = JOptionPane.showConfirmDialog(
            null,
            "Deseja mesmo Cancelar o Cadastro da Nota?",
            "Confirmação",
            JOptionPane.YES_NO_OPTION
        );
        if (resposta == JOptionPane.YES_OPTION){
            this.dispose();
        }
    }//GEN-LAST:event_btnCancelarCadastroActionPerformed

    private void btnCancelarCadastroMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCancelarCadastroMouseExited
        btnCancelarCadastro.setSize(160, 40);
    }//GEN-LAST:event_btnCancelarCadastroMouseExited

    private void btnCancelarCadastroMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCancelarCadastroMouseEntered
        btnCancelarCadastro.setSize(165, 45);
    }//GEN-LAST:event_btnCancelarCadastroMouseEntered

    private void btnAvancarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAvancarActionPerformed

    }//GEN-LAST:event_btnAvancarActionPerformed

    private void btnAvancarMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAvancarMouseExited
        btnAvancar.setSize(160, 40);
    }//GEN-LAST:event_btnAvancarMouseExited

    private void btnAvancarMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAvancarMouseEntered
        btnAvancar.setSize(165, 45);
    }//GEN-LAST:event_btnAvancarMouseEntered

    private void txtTipoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtTipoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtTipoActionPerformed

    private void txtNome_FornecedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtNome_FornecedorActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtNome_FornecedorActionPerformed

    private void btnPesquisar_ClienteMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_ClienteMouseEntered
        btnPesquisar_Cliente.setSize(51, 40);
        btnPesquisar_Cliente.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Icone_LupaMaior_Azul.jpg")));
    }//GEN-LAST:event_btnPesquisar_ClienteMouseEntered

    private void btnPesquisar_ClienteMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_ClienteMouseExited
        btnPesquisar_Cliente.setSize(48, 37);
        btnPesquisar_Cliente.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Icone_Lupa_Azul.jpg")));
    }//GEN-LAST:event_btnPesquisar_ClienteMouseExited

    private void btnPesquisar_ClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPesquisar_ClienteActionPerformed
        String documento = txtCPF_CNPJ_Cliente.getText().trim();

        if (!documento.matches("(\\d{11}|\\d{15})")) {
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Digite um CPF com 11 números ou um CNPJ com 15 números.",
                "Documento inválido",
                javax.swing.JOptionPane.WARNING_MESSAGE
            );

            txtCPF_CNPJ_Cliente.requestFocus();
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
                        txtNome_Cliente.setText(rs.getString("Nome"));
                        txtTelefone_Cliente.setText(rs.getString("Contato"));
                        txtEmail_Cliente.setText(rs.getString("Emial"));

                    } else {
                        JOptionPane.showMessageDialog(
                            this,
                            "Nenhuma pessoa encontrada com esse CPF/CNPJ.",
                            "Cadastro não encontrado",
                            JOptionPane.INFORMATION_MESSAGE
                        );

                        txtNome_Cliente.setText("");
                        txtTelefone_Cliente.setText("");
                        txtEmail_Cliente.setText("");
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

    private void btnPesquisar_Cliente1MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_Cliente1MouseEntered
        btnPesquisar_Cliente1.setSize(51, 40);
        btnPesquisar_Cliente1.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Icone_LupaMaior_Azul.jpg")));
    }//GEN-LAST:event_btnPesquisar_Cliente1MouseEntered

    private void btnPesquisar_Cliente1MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_Cliente1MouseExited
        btnPesquisar_Cliente1.setSize(48, 37);
        btnPesquisar_Cliente1.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Icone_Lupa_Azul.jpg")));
    }//GEN-LAST:event_btnPesquisar_Cliente1MouseExited

    private void btnPesquisar_Cliente1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPesquisar_Cliente1ActionPerformed
        String documento = txtCPF_CNPJ_Cliente.getText().trim();

        if (!documento.matches("(\\d{11}|\\d{15})")) {
            javax.swing.JOptionPane.showMessageDialog(
                this,
                "Digite um CPF com 11 números ou um CNPJ com 15 números.",
                "Documento inválido",
                javax.swing.JOptionPane.WARNING_MESSAGE
            );

            txtCPF_CNPJ_Cliente.requestFocus();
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
                        txtNome_Cliente.setText(rs.getString("Nome"));
                        txtTelefone_Cliente.setText(rs.getString("Contato"));
                        txtEmail_Cliente.setText(rs.getString("Emial"));

                    } else {
                        JOptionPane.showMessageDialog(
                            this,
                            "Nenhuma pessoa encontrada com esse CPF/CNPJ.",
                            "Cadastro não encontrado",
                            JOptionPane.INFORMATION_MESSAGE
                        );

                        txtNome_Cliente.setText("");
                        txtTelefone_Cliente.setText("");
                        txtEmail_Cliente.setText("");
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
    }//GEN-LAST:event_btnPesquisar_Cliente1ActionPerformed

    private void btnAdd_PessoaMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAdd_PessoaMouseEntered
        btnAdd_Pessoa.setSize(59, 33);
    }//GEN-LAST:event_btnAdd_PessoaMouseEntered

    private void btnAdd_PessoaMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAdd_PessoaMouseExited
        btnAdd_Pessoa.setSize(56, 30);
    }//GEN-LAST:event_btnAdd_PessoaMouseExited

    private void btnAdd_PessoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd_PessoaActionPerformed

        confirmarPessoaNota();
    }//GEN-LAST:event_btnAdd_PessoaActionPerformed

    private void btnAdd_ClienteMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAdd_ClienteMouseEntered
        btnAdd_Cliente.setSize(61, 44);
    }//GEN-LAST:event_btnAdd_ClienteMouseEntered

    private void btnAdd_ClienteMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAdd_ClienteMouseExited
        btnAdd_Cliente.setSize(56, 39);
    }//GEN-LAST:event_btnAdd_ClienteMouseExited

    private void btnAdd_ClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd_ClienteActionPerformed

        confirmarPessoaNota();
    }//GEN-LAST:event_btnAdd_ClienteActionPerformed

    private void btnPesquisar_FornecedorMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_FornecedorMouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_btnPesquisar_FornecedorMouseEntered

    private void btnPesquisar_FornecedorMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_FornecedorMouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_btnPesquisar_FornecedorMouseExited

    private void btnPesquisar_FornecedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPesquisar_FornecedorActionPerformed
        carregarFornecedor();
    }//GEN-LAST:event_btnPesquisar_FornecedorActionPerformed

    private void btnAdd__FornecedorMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAdd__FornecedorMouseEntered
        // TODO add your handling code here:
    }//GEN-LAST:event_btnAdd__FornecedorMouseEntered

    private void btnAdd__FornecedorMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAdd__FornecedorMouseExited
        // TODO add your handling code here:
    }//GEN-LAST:event_btnAdd__FornecedorMouseExited

    private void btnAdd__FornecedorActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd__FornecedorActionPerformed
        confirmarFornecedorNota();
    }//GEN-LAST:event_btnAdd__FornecedorActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new Tela_Add_OS_Cabecalho().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd_Cliente;
    private javax.swing.JButton btnAdd_Pessoa;
    private javax.swing.JButton btnAdd__Fornecedor;
    private javax.swing.JButton btnAvancar;
    private javax.swing.JButton btnCancelarCadastro;
    private javax.swing.JButton btnPesquisar_Cliente;
    private javax.swing.JButton btnPesquisar_Cliente1;
    private javax.swing.JButton btnPesquisar_Fornecedor;
    private javax.swing.JFormattedTextField jFormattedTextField1;
    private javax.swing.JFormattedTextField jFormattedTextField4;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel13;
    private javax.swing.JLabel jLabel14;
    private javax.swing.JLabel jLabel15;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel24;
    private javax.swing.JLabel jLabel25;
    private javax.swing.JLabel jLabel26;
    private javax.swing.JLabel jLabel27;
    private javax.swing.JLabel jLabel28;
    private javax.swing.JLabel jLabel29;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JPanel jPanel4;
    private javax.swing.JTextField txtCPF_CNPJ_Cliente;
    private javax.swing.JTextField txtCPF_CNPJ_Fornecedor;
    private javax.swing.JTextField txtCodigo;
    private javax.swing.JFormattedTextField txtDataEmissao;
    private javax.swing.JFormattedTextField txtDataVencimento;
    private javax.swing.JTextField txtEmail_Cliente;
    private javax.swing.JTextField txtEmail_Fornecedor;
    private javax.swing.JComboBox<String> txtEspecie;
    private javax.swing.JTextField txtNome_Cliente;
    private javax.swing.JTextField txtNome_Fornecedor;
    private javax.swing.JTextField txtObs;
    private javax.swing.JTextField txtSerie;
    private javax.swing.JTextField txtTelefone_Cliente;
    private javax.swing.JTextField txtTelefone_Fornecedor;
    private javax.swing.JComboBox<String> txtTipo;
    // End of variables declaration//GEN-END:variables
}
