/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Ordem_Serviço.Telas;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import Ordem_Serviço.Classes.OrdemServico;
import Ordem_Serviço.Classes.Servico;
import java.awt.Dimension;
import java.awt.Toolkit;

public class Tela_Add_OS_Servico extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Tela_Add_OS_Servico.class.getName());

    // Esta é a mesma OrdemServico que deve ser compartilhada entre as telas.
    private final OrdemServico ordemServico;

    // Guarda os dados retornados pela pesquisa, pois o campo mostra o nome
    // do produto depois da consulta, mas precisamos manter também o código.
    private String codigoServicoSelecionado;
    private String nomeServicoSelecionado;

    public Tela_Add_OS_Servico() {
        this(OrdemServico.getInstanciaAtual());
    }

    public Tela_Add_OS_Servico(OrdemServico ordemServico) {

        if (ordemServico == null) {
            throw new IllegalArgumentException(
                    "A Ordem de Serviço não pode ser nula."
            );
        }

        this.ordemServico = ordemServico;

        setUndecorated(true);
        initComponents();
        this.setAlwaysOnTop(true);
        
        carregarServicoNaTabela();
        iniciarCalculoAutomatico();

        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowActivated(java.awt.event.WindowEvent evt) {
                carregarServicoNaTabela();
            }
        });

        setDefaultCloseOperation(
                javax.swing.WindowConstants.DISPOSE_ON_CLOSE
        );

        Dimension tela = Toolkit.getDefaultToolkit().getScreenSize();

        int x = (int) (tela.width * 0.20 + 10);
        int y = (int) (tela.height * 0.13);

        setLocation(x, y);
    }

    private void carregarServicoNaTabela() {

        DefaultTableModel modelo = (DefaultTableModel) jtServicos.getModel();

        //Limpa a tabela antes de carregar os produtos.
        modelo.setRowCount(0);

        //Trás os produtos que já estão salvos na OS.
        for (Servico servico : ordemServico.getServicos()) {

            modelo.addRow(new Object[]{
                servico.getCodigo_Servico(),
                servico.getNome_Servico(),
                servico.getVal_Unit_Servico(),
                servico.getQtd_Servico(),
                servico.getUnidade_Servico(),
                servico.getVal_Total_Servico()
            });
        }
    }

    private void iniciarCalculoAutomatico() {
        javax.swing.Timer temporizador = new javax.swing.Timer(500, e -> {
            try {
                String quantidadeTexto = txtQuantidade.getText().trim();
                String valorTexto = txtVal_Unit.getText().trim();

                if (!quantidadeTexto.isEmpty() && !valorTexto.isEmpty()) {
                    BigDecimal quantidade = converterDecimal(quantidadeTexto);
                    BigDecimal valorUnitario = converterDecimal(valorTexto);
                    BigDecimal total = quantidade.multiply(valorUnitario)
                            .setScale(2, RoundingMode.HALF_UP);

                    txtVal_Total.setText(formatarDecimal(total));
                } else {
                    txtVal_Total.setText("");
                }
            } catch (NumberFormatException ex) {
                // Enquanto o usuário digita, os campos podem estar incompletos.
                txtVal_Total.setText("");
            }
        });

        temporizador.start();
    }

    private BigDecimal converterDecimal(String texto) {
        String valor = texto.trim()
                .replace("R$", "")
                .replace(" ", "");

        // Aceita valores no padrão brasileiro, como 1.250,50.
        if (valor.contains(",") && valor.contains(".")) {
            valor = valor.replace(".", "").replace(",", ".");
        } else {
            valor = valor.replace(",", ".");
        }

        return new BigDecimal(valor);
    }

    private String formatarDecimal(BigDecimal valor) {
        return valor.setScale(2, RoundingMode.HALF_UP)
                .toPlainString()
                .replace(".", ",");
    }

    private void limparCamposServico() {
        txtCodigo_Servico.setText("");
        txtQuantidade.setText("");
        txtVal_Unit.setText("");
        txtVal_Total.setText("");

        codigoServicoSelecionado = null;
        nomeServicoSelecionado = null;

        txtCodigo_Servico.requestFocus();
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        jFormattedTextField1 = new javax.swing.JFormattedTextField();
        jFormattedTextField4 = new javax.swing.JFormattedTextField();
        btnAdd_Cliente = new javax.swing.JButton();
        btnPesquisar_Cliente1 = new javax.swing.JButton();
        jPanel1 = new javax.swing.JPanel();
        jLabel16 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        btnCancelarCadastro = new javax.swing.JButton();
        jPanel3 = new javax.swing.JPanel();
        jLabel9 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtCodigo_Servico = new javax.swing.JTextField();
        txtQuantidade = new javax.swing.JTextField();
        jLabel22 = new javax.swing.JLabel();
        jLabel20 = new javax.swing.JLabel();
        jLabel21 = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        jtServicos = new javax.swing.JTable();
        btnAdd_Produto = new javax.swing.JButton();
        btnPesquisar_Produto = new javax.swing.JButton();
        txtVal_Unit = new javax.swing.JTextField();
        txtVal_Total = new javax.swing.JTextField();
        jUnidade = new javax.swing.JComboBox<>();
        jLabel23 = new javax.swing.JLabel();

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

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);
        setResizable(false);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setPreferredSize(new java.awt.Dimension(968, 720));

        jLabel16.setBackground(new java.awt.Color(255, 255, 255));
        jLabel16.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/bordinha_mov_saida.png"))); // NOI18N

        jLabel3.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel3.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Faixa_Mov_OS.png"))); // NOI18N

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

        jLabel9.setFont(new java.awt.Font("Segoe UI Black", 1, 16)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 153));
        jLabel9.setText("ADICIONAR - SERVIÇO");

        jLabel8.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 236));
        jLabel8.setText("Código/Nome");

        txtCodigo_Servico.setBackground(new java.awt.Color(224, 241, 255));
        txtCodigo_Servico.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtCodigo_Servico.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));
        txtCodigo_Servico.addActionListener(this::txtCodigo_ServicoActionPerformed);

        txtQuantidade.setBackground(new java.awt.Color(224, 241, 255));
        txtQuantidade.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtQuantidade.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));

        jLabel22.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel22.setForeground(new java.awt.Color(0, 0, 236));
        jLabel22.setText("Quantidade ");

        jLabel20.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel20.setForeground(new java.awt.Color(0, 0, 236));
        jLabel20.setText("Valor Unitário");

        jLabel21.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel21.setForeground(new java.awt.Color(0, 0, 236));
        jLabel21.setText("Valor Total ");

        jtServicos.setBackground(new java.awt.Color(242, 255, 255));
        jtServicos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "CÓDIGO", "NOME", "VAL. UNIT", "QTD", "UN", "VAL. TOTAL"
            }
        ));
        jtServicos.setEnabled(false);
        jScrollPane1.setViewportView(jtServicos);

        btnAdd_Produto.setBackground(new java.awt.Color(0, 0, 153));
        btnAdd_Produto.setFont(new java.awt.Font("Artifakt Element Black", 1, 24)); // NOI18N
        btnAdd_Produto.setForeground(new java.awt.Color(255, 255, 255));
        btnAdd_Produto.setText("+");
        btnAdd_Produto.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnAdd_Produto.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnAdd_Produto.addActionListener(this::btnAdd_ProdutoActionPerformed);

        btnPesquisar_Produto.setBackground(new java.awt.Color(0, 0, 153));
        btnPesquisar_Produto.setFont(new java.awt.Font("Artifakt Element Black", 1, 30)); // NOI18N
        btnPesquisar_Produto.setForeground(new java.awt.Color(255, 255, 255));
        btnPesquisar_Produto.setIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Lupa_Azul_Num_567.png"))); // NOI18N
        btnPesquisar_Produto.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 0), 0, true));
        btnPesquisar_Produto.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnPesquisar_Produto.setHorizontalTextPosition(javax.swing.SwingConstants.CENTER);
        btnPesquisar_Produto.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnPesquisar_ProdutoMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnPesquisar_ProdutoMouseExited(evt);
            }
        });
        btnPesquisar_Produto.addActionListener(this::btnPesquisar_ProdutoActionPerformed);

        txtVal_Unit.setBackground(new java.awt.Color(224, 241, 255));
        txtVal_Unit.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtVal_Unit.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));

        txtVal_Total.setBackground(new java.awt.Color(224, 241, 255));
        txtVal_Total.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtVal_Total.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));

        jUnidade.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        jUnidade.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Min", "Hrs" }));
        jUnidade.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(0, 0, 153), 2));
        jUnidade.addActionListener(this::jUnidadeActionPerformed);

        jLabel23.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel23.setForeground(new java.awt.Color(0, 0, 236));
        jLabel23.setText("UN");

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                    .addGroup(javax.swing.GroupLayout.Alignment.LEADING, jPanel1Layout.createSequentialGroup()
                        .addGap(34, 34, 34)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(btnCancelarCadastro, javax.swing.GroupLayout.PREFERRED_SIZE, 157, javax.swing.GroupLayout.PREFERRED_SIZE)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                                .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 279, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 312, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(txtCodigo_Servico, javax.swing.GroupLayout.PREFERRED_SIZE, 321, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel8))
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(btnPesquisar_Produto, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(12, 12, 12)
                                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel22)
                                            .addComponent(txtQuantidade, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE))))
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jUnidade, javax.swing.GroupLayout.PREFERRED_SIZE, 69, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel23, javax.swing.GroupLayout.PREFERRED_SIZE, 29, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel20)
                                    .addComponent(txtVal_Unit, javax.swing.GroupLayout.PREFERRED_SIZE, 103, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(18, 18, 18)
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel21)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(txtVal_Total, javax.swing.GroupLayout.PREFERRED_SIZE, 117, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                        .addComponent(btnAdd_Produto, javax.swing.GroupLayout.PREFERRED_SIZE, 48, javax.swing.GroupLayout.PREFERRED_SIZE))))
                            .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.TRAILING, false)
                                .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, 874, Short.MAX_VALUE)
                                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 874, Short.MAX_VALUE)))
                        .addGap(47, 47, 47)))
                .addGap(179, 179, 179))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 914, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(218, 218, 218))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 50, Short.MAX_VALUE)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCodigo_Servico, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(20, 20, 20)
                        .addComponent(btnPesquisar_Produto, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel23)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(jUnidade, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel21)
                                        .addGap(4, 4, 4))
                                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                                        .addComponent(jLabel20)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)))
                                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtVal_Unit, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                        .addComponent(btnAdd_Produto, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addComponent(txtVal_Total))))
                            .addGroup(jPanel1Layout.createSequentialGroup()
                                .addComponent(jLabel22)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtQuantidade, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)))
                        .addGap(1, 1, 1)))
                .addGap(18, 22, Short.MAX_VALUE)
                .addComponent(jPanel3, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(303, 303, 303)
                        .addComponent(jLabel16, javax.swing.GroupLayout.PREFERRED_SIZE, 206, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addGap(18, 18, 18)
                        .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 395, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(24, 24, 24)
                        .addComponent(btnCancelarCadastro, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE))))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 930, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(0, 0, Short.MAX_VALUE))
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

    private void btnAdd_ClienteMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAdd_ClienteMouseEntered
        btnAdd_Cliente.setSize(61, 44);
    }//GEN-LAST:event_btnAdd_ClienteMouseEntered

    private void btnAdd_ClienteMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnAdd_ClienteMouseExited
        btnAdd_Cliente.setSize(56, 39);
    }//GEN-LAST:event_btnAdd_ClienteMouseExited

    private void btnAdd_ClienteActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd_ClienteActionPerformed

        //confirmarPessoaNota();
    }//GEN-LAST:event_btnAdd_ClienteActionPerformed

    private void btnPesquisar_Cliente1MouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_Cliente1MouseEntered
        btnPesquisar_Cliente1.setSize(51, 40);
        btnPesquisar_Cliente1.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Lupa_Azul_Num_567_Maior.png")));
    }//GEN-LAST:event_btnPesquisar_Cliente1MouseEntered

    private void btnPesquisar_Cliente1MouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_Cliente1MouseExited
        btnPesquisar_Cliente1.setSize(48, 37);
        btnPesquisar_Cliente1.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Lupa_Azul_Num_567.png")));
    }//GEN-LAST:event_btnPesquisar_Cliente1MouseExited

    private void btnPesquisar_Cliente1ActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPesquisar_Cliente1ActionPerformed


    }//GEN-LAST:event_btnPesquisar_Cliente1ActionPerformed

    private void btnPesquisar_ProdutoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnPesquisar_ProdutoActionPerformed
        String codigo = txtCodigo_Servico.getText().trim();

        if (codigo.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Digite o código do produto para pesquisar.",
                    "Pesquisa de produto",
                    JOptionPane.WARNING_MESSAGE
            );
            txtCodigo_Servico.requestFocus();
            return;
        }

        String sql = "SELECT idProdutoServicos, Nome, Descricao, Diferencial, Preco, Medida "
                + "FROM ProdutoServicos WHERE idProdutoServicos = ?";

        try (java.sql.Connection conexao = Dal.ModuloConexao.conector(); PreparedStatement pst = conexao.prepareStatement(sql)) {

            pst.setInt(1, Integer.parseInt(codigo));

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {
                    String nome = rs.getString("Nome");
                    String descricao = rs.getString("Descricao");
                    int diferencial = rs.getInt("Diferencial");
                    String medida = rs.getString("Medida");

                    if (diferencial != 2) {
                        JOptionPane.showMessageDialog(
                                null,
                                "Adicione um item do tipo Serviço!",
                                "Item não Serviço",
                                JOptionPane.WARNING_MESSAGE
                        );
                    } else {
                        if (nome == null || nome.trim().isEmpty()) {
                            nome = descricao;
                        }

                        if (nome == null || nome.trim().isEmpty()) {
                            nome = "Servico sem nome";
                        }

                        BigDecimal preco = rs.getBigDecimal("Preco");
                        if (preco == null) {
                            preco = BigDecimal.ZERO;
                        }

                        // Mantém o código e o nome separadamente para criar o objeto Produtos.
                        codigoServicoSelecionado = rs.getString("idProdutoServicos");
                        nomeServicoSelecionado = nome;

                        // O campo continua exibindo o nome, como já acontecia na tela.
                        txtCodigo_Servico.setText(nome);
                        txtVal_Unit.setText(formatarDecimal(preco));

                        if (txtQuantidade.getText().trim().isEmpty()) {
                            txtQuantidade.setText("1");
                        }

                        JOptionPane.showMessageDialog(
                                this,
                                "Serviço encontrado com sucesso!",
                                "Pesquisa de serviço",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                } else {
                    codigoServicoSelecionado = null;
                    nomeServicoSelecionado = null;
                    txtVal_Unit.setText("");

                    JOptionPane.showMessageDialog(
                            this,
                            "Nenhum serviço encontrado com esse código.",
                            "Serviço não encontrado",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    txtCodigo_Servico.requestFocus();
                }
            }
        } catch (NumberFormatException ex) {
            codigoServicoSelecionado = null;
            nomeServicoSelecionado = null;
            JOptionPane.showMessageDialog(
                    this,
                    "O código do serviço deve ser numérico.",
                    "Código inválido",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (Exception ex) {
            codigoServicoSelecionado = null;
            nomeServicoSelecionado = null;
            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao pesquisar serviço: " + ex.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
        }
    }//GEN-LAST:event_btnPesquisar_ProdutoActionPerformed

    private void btnPesquisar_ProdutoMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_ProdutoMouseExited
        btnPesquisar_Produto.setSize(51, 28);
        btnPesquisar_Produto.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Lupa_Azul_Num_567.png")));
    }//GEN-LAST:event_btnPesquisar_ProdutoMouseExited

    private void btnPesquisar_ProdutoMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_ProdutoMouseEntered
        btnPesquisar_Produto.setSize(55, 32);
        btnPesquisar_Cliente1.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Lupa_Azul_Num_567_Maior.png")));
    }//GEN-LAST:event_btnPesquisar_ProdutoMouseEntered

    private void txtCodigo_ServicoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigo_ServicoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodigo_ServicoActionPerformed

    private void btnCancelarCadastroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarCadastroActionPerformed
        int resposta = JOptionPane.showConfirmDialog(
                null,
                "Deseja mesmo Cancelar o Cadastro da Nota?",
                "Confirmação",
                JOptionPane.YES_NO_OPTION
        );
        if (resposta == JOptionPane.YES_OPTION) {
            for (java.awt.Window janela : java.awt.Window.getWindows()) {
                if (janela instanceof Tela_Add_OS_Fundo) {
                    janela.dispose();
                }
            }

            this.dispose();
        }
    }//GEN-LAST:event_btnCancelarCadastroActionPerformed

    private void btnCancelarCadastroMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCancelarCadastroMouseExited
        btnCancelarCadastro.setSize(160, 40);
    }//GEN-LAST:event_btnCancelarCadastroMouseExited

    private void btnCancelarCadastroMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCancelarCadastroMouseEntered
        btnCancelarCadastro.setSize(165, 45);
    }//GEN-LAST:event_btnCancelarCadastroMouseEntered

    private void btnAdd_ProdutoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd_ProdutoActionPerformed

        if (codigoServicoSelecionado == null || nomeServicoSelecionado == null
                || !txtCodigo_Servico.getText().trim().equals(nomeServicoSelecionado)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pesquise um Serviço antes de adicioná-lo.",
                    "Serviço não selecionado",
                    JOptionPane.WARNING_MESSAGE
            );
            txtCodigo_Servico.requestFocus();
            return;
        }

        String quantidadeTexto = txtQuantidade.getText().trim();
        String valorUnitarioTexto = txtVal_Unit.getText().trim();

        if (quantidadeTexto.isEmpty() || valorUnitarioTexto.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Informe a quantidade e o valor unitário.",
                    "Campos obrigatórios",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            BigDecimal quantidade = converterDecimal(quantidadeTexto);
            BigDecimal valorUnitario = converterDecimal(valorUnitarioTexto);

            if (quantidade.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "A quantidade deve ser maior que zero.",
                        "Quantidade inválida",
                        JOptionPane.WARNING_MESSAGE
                );
                txtQuantidade.requestFocus();
                return;
            }

            if (valorUnitario.compareTo(BigDecimal.ZERO) < 0) {
                JOptionPane.showMessageDialog(
                        this,
                        "O valor unitário não pode ser negativo.",
                        "Valor inválido",
                        JOptionPane.WARNING_MESSAGE
                );
                txtVal_Unit.requestFocus();
                return;
            }

            BigDecimal valorTotal = quantidade.multiply(valorUnitario)
                    .setScale(2, RoundingMode.HALF_UP);

            String quantidadeFormatada = quantidade.stripTrailingZeros().toPlainString()
                    .replace(".", ",");
            String valorUnitarioFormatado = formatarDecimal(valorUnitario);
            String valorTotalFormatado = formatarDecimal(valorTotal);

            // Cria o objeto, guarda-o dentro da OrdemServico e atualiza a tabela.
            Servico servico = new Servico(
                    codigoServicoSelecionado,
                    nomeServicoSelecionado,
                    quantidadeFormatada,
                    jUnidade.getSelectedItem().toString(),
                    valorUnitarioFormatado,
                    valorTotalFormatado
            );

            ordemServico.adicionarServico(servico);

            for (java.awt.Window janela : java.awt.Window.getWindows()) {
                if (janela instanceof Tela_Add_OS_Fundo) {
                    ((Tela_Add_OS_Fundo) janela).atualizarTotal();
                }
            }

            /*
            System.out.println("================================");
            System.out.println("TOTAL DE PRODUTOS NA LISTA: "
                    + ordemServico.getProdutos().size());

            for (Produtos p : ordemServico.getProdutos()) {
                System.out.println(
                        p.getCodigo_Produto() + " - " + p.getNome_Produto()
                );
            }*/
            System.out.println("================================");

            // Mostra no console todos os produtos atualmente salvos na OS.
            //ordemServico.imprimirProdutosNoConsole();
            DefaultTableModel modelo = (DefaultTableModel) jtServicos.getModel();
            modelo.addRow(new Object[]{
                servico.getCodigo_Servico(),
                servico.getNome_Servico(),
                servico.getVal_Unit_Servico(),
                servico.getQtd_Servico(),
                jUnidade.getSelectedItem(),
                servico.getVal_Total_Servico()
            });

            limparCamposServico();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Informe valores numéricos válidos para quantidade e valor unitário.",
                    "Valor inválido",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }//GEN-LAST:event_btnAdd_ProdutoActionPerformed

    private void jUnidadeActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_jUnidadeActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_jUnidadeActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new Tela_Add_OS_Servico().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnAdd_Cliente;
    private javax.swing.JButton btnAdd_Produto;
    private javax.swing.JButton btnCancelarCadastro;
    private javax.swing.JButton btnPesquisar_Cliente1;
    private javax.swing.JButton btnPesquisar_Produto;
    private javax.swing.JFormattedTextField jFormattedTextField1;
    private javax.swing.JFormattedTextField jFormattedTextField4;
    private javax.swing.JLabel jLabel16;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel20;
    private javax.swing.JLabel jLabel21;
    private javax.swing.JLabel jLabel22;
    private javax.swing.JLabel jLabel23;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JComboBox<String> jUnidade;
    private javax.swing.JTable jtServicos;
    private javax.swing.JTextField txtCodigo_Servico;
    private javax.swing.JTextField txtQuantidade;
    private javax.swing.JTextField txtVal_Total;
    private javax.swing.JTextField txtVal_Unit;
    // End of variables declaration//GEN-END:variables
}
