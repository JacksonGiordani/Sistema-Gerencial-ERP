/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Ordem_Serviço.Telas;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import Ordem_Serviço.Classes.OrdemServico;
import Ordem_Serviço.Classes.Objetos;
import java.awt.Dimension;
import java.awt.Toolkit;

public class Tela_Add_OS_Objetos extends javax.swing.JFrame {

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Tela_Add_OS_Objetos.class.getName());

    // Esta é a mesma OrdemServico que deve ser compartilhada entre as telas.
    private final OrdemServico ordemServico;

    // Guarda os dados retornados pela pesquisa, pois o campo mostra o nome
    // do produto depois da consulta, mas precisamos manter também o código.
    private String codigoProdutoSelecionado;
    private String nomeProdutoSelecionado;
    public String categoria;
    public String marca;

    public Tela_Add_OS_Objetos() {
        // Não cria outra OS ao voltar para esta tela.
        // Recupera a mesma instância que já contém os produtos adicionados.
        this(OrdemServico.getInstanciaAtual());
    }

    public Tela_Add_OS_Objetos(OrdemServico ordemServico) {
        if (ordemServico == null) {
            throw new IllegalArgumentException("A Ordem de Serviço não pode ser nula.");
        }
        
        this.ordemServico = ordemServico;

        setUndecorated(true);
        initComponents();
        this.setAlwaysOnTop(true);
        
        setDefaultCloseOperation(
                javax.swing.WindowConstants.DISPOSE_ON_CLOSE
        );

        Dimension tela = Toolkit.getDefaultToolkit().getScreenSize();

        int x = (int) (tela.width * 0.20 + 10);
        int y = (int) (tela.height * 0.13);

        setLocation(x, y);
        
        // Sempre que a tela abrir, recupera os produtos que já estão na OS.
        carregarProdutosNaTabela();
        ordemServico.imprimirProdutosNoConsole();

        // Atualiza a tabela sempre que esta janela voltar a ficar ativa,
        // inclusive quando a mesma instância da tela foi apenas ocultada.
        addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowActivated(java.awt.event.WindowEvent evt) {
                carregarProdutosNaTabela();
            }
        });
    }

    private void carregarProdutosNaTabela() {
        DefaultTableModel modelo = (DefaultTableModel) jtObjetos.getModel();
        modelo.setRowCount(0); // Evita linhas duplicadas caso o método seja chamado novamente.

        for (Objetos objeto : ordemServico.getObjetos()) {
            modelo.addRow(new Object[]{
                objeto.getCodigo_Objeto(),
                objeto.getNome_Produto(),
                objeto.getMarca(),
                objeto.getCategoria()
            });
        }
    }

    private void limparCamposProduto() {
        txtCodigo_Produto.setText("");
        codigoProdutoSelecionado = null;
        nomeProdutoSelecionado = null;

        txtCodigo_Produto.requestFocus();
    }

    public void PesquisarProduto() {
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

        String sql = "SELECT idProdutoServicos, Nome, Descricao, Categoria, Marca, Diferencial "
                + "FROM ProdutoServicos WHERE idProdutoServicos = ?";

        try (java.sql.Connection conexao = Dal.ModuloConexao.conector(); PreparedStatement pst = conexao.prepareStatement(sql)) {

            pst.setInt(1, Integer.parseInt(codigo));

            try (ResultSet rs = pst.executeQuery()) {
                if (rs.next()) {

                    String nome = rs.getString("Nome");
                    String descricao = rs.getString("Descricao");
                    categoria = rs.getString("Categoria");
                    marca = rs.getString("Marca");
                    int diferencial = rs.getInt("Diferencial");

                    if (diferencial != 1) {
                        JOptionPane.showMessageDialog(
                                null,
                                "Adicione um item do tipo Objeto!",
                                "Item não Objeto",
                                JOptionPane.WARNING_MESSAGE
                        );
                    } else {

                        if (nome == null || nome.trim().isEmpty()) {
                            nome = descricao;
                        }

                        if (nome == null || nome.trim().isEmpty()) {
                            nome = "Produto sem nome";
                        }

                        // Mantém o código e o nome separadamente para criar o objeto Produtos.
                        codigoProdutoSelecionado = rs.getString("idProdutoServicos");
                        nomeProdutoSelecionado = nome;

                        // O campo continua exibindo o nome, como já acontecia na tela.
                        txtCodigo_Produto.setText(nome);

                        JOptionPane.showMessageDialog(
                                this,
                                "Produto encontrado com sucesso!",
                                "Pesquisa de produto",
                                JOptionPane.INFORMATION_MESSAGE
                        );
                    }
                } else {
                    codigoProdutoSelecionado = null;
                    nomeProdutoSelecionado = null;

                    JOptionPane.showMessageDialog(
                            this,
                            "Nenhum produto encontrado com esse código.",
                            "Produto não encontrado",
                            JOptionPane.INFORMATION_MESSAGE
                    );
                    txtCodigo_Produto.requestFocus();
                }

            }
        } catch (NumberFormatException ex) {
            codigoProdutoSelecionado = null;
            nomeProdutoSelecionado = null;
            JOptionPane.showMessageDialog(
                    this,
                    "O código do produto deve ser numérico.",
                    "Código inválido",
                    JOptionPane.WARNING_MESSAGE
            );
        } catch (Exception ex) {
            codigoProdutoSelecionado = null;
            nomeProdutoSelecionado = null;
            JOptionPane.showMessageDialog(
                    this,
                    "Erro ao pesquisar produto: " + ex.getMessage(),
                    "Erro",
                    JOptionPane.ERROR_MESSAGE
            );
            ex.printStackTrace();
        }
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
        txtCodigo_Produto = new javax.swing.JTextField();
        jScrollPane1 = new javax.swing.JScrollPane();
        jtObjetos = new javax.swing.JTable();
        btnAdd_Produto = new javax.swing.JButton();
        btnPesquisar_Produto = new javax.swing.JButton();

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
            .addGap(0, 874, Short.MAX_VALUE)
        );
        jPanel3Layout.setVerticalGroup(
            jPanel3Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGap(0, 3, Short.MAX_VALUE)
        );

        jLabel9.setFont(new java.awt.Font("Segoe UI Black", 1, 16)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(0, 0, 153));
        jLabel9.setText("ADICIONAR - OBJETOS");

        jLabel8.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel8.setForeground(new java.awt.Color(0, 0, 236));
        jLabel8.setText("Código/Nome");

        txtCodigo_Produto.setBackground(new java.awt.Color(224, 241, 255));
        txtCodigo_Produto.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        txtCodigo_Produto.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));
        txtCodigo_Produto.addActionListener(this::txtCodigo_ProdutoActionPerformed);

        jtObjetos.setBackground(new java.awt.Color(242, 255, 255));
        jtObjetos.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "CÓDIGO", "NOME", "MARCA", "CATEGORIA"
            }
        ));
        jtObjetos.setEnabled(false);
        jScrollPane1.setViewportView(jtObjetos);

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
                                    .addComponent(jLabel8)
                                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 312, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addGroup(jPanel1Layout.createSequentialGroup()
                                        .addComponent(txtCodigo_Produto, javax.swing.GroupLayout.PREFERRED_SIZE, 742, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addGap(18, 18, 18)
                                        .addComponent(btnPesquisar_Produto, javax.swing.GroupLayout.PREFERRED_SIZE, 51, javax.swing.GroupLayout.PREFERRED_SIZE)
                                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                                        .addComponent(btnAdd_Produto, javax.swing.GroupLayout.PREFERRED_SIZE, 50, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                .addGap(0, 0, Short.MAX_VALUE))))
                    .addGroup(jPanel1Layout.createSequentialGroup()
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, 874, Short.MAX_VALUE)
                            .addComponent(jScrollPane1))
                        .addGap(47, 47, 47)))
                .addGap(179, 179, 179))
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addGap(0, 0, Short.MAX_VALUE)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 916, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(216, 216, 216))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addGap(17, 17, 17)
                .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 70, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 45, Short.MAX_VALUE)
                .addComponent(jLabel9)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                        .addComponent(jLabel8)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(txtCodigo_Produto, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addComponent(btnPesquisar_Produto, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnAdd_Produto, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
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
            .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 930, javax.swing.GroupLayout.PREFERRED_SIZE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 746, Short.MAX_VALUE)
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
        PesquisarProduto();
    }//GEN-LAST:event_btnPesquisar_ProdutoActionPerformed

    private void btnPesquisar_ProdutoMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_ProdutoMouseExited
        btnPesquisar_Produto.setSize(51, 28);
        btnPesquisar_Produto.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Lupa_Azul_Num_567.png")));
    }//GEN-LAST:event_btnPesquisar_ProdutoMouseExited

    private void btnPesquisar_ProdutoMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnPesquisar_ProdutoMouseEntered
        btnPesquisar_Produto.setSize(55, 32);
        btnPesquisar_Cliente1.setSelectedIcon(new javax.swing.ImageIcon(getClass().getResource("/Imagens/Lupa_Azul_Num_567_Maior.png")));
    }//GEN-LAST:event_btnPesquisar_ProdutoMouseEntered

    private void txtCodigo_ProdutoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtCodigo_ProdutoActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtCodigo_ProdutoActionPerformed

    private void btnCancelarCadastroActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarCadastroActionPerformed
        int resposta = JOptionPane.showConfirmDialog(
                null,
                "Deseja mesmo Cancelar o Cadastro da Nota?",
                "Confirmação",
                JOptionPane.YES_NO_OPTION
        );
        if (resposta == JOptionPane.YES_OPTION) {

            this.dispose();

            // Fecha a tela de fundo também    Chat Ajudou
            for (java.awt.Window janela : java.awt.Window.getWindows()) {
                if (janela instanceof Tela_Add_OS_Fundo) {
                    janela.dispose();
                }
            }

        }
    }//GEN-LAST:event_btnCancelarCadastroActionPerformed

    private void btnCancelarCadastroMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCancelarCadastroMouseExited
        btnCancelarCadastro.setSize(160, 40);
    }//GEN-LAST:event_btnCancelarCadastroMouseExited

    private void btnCancelarCadastroMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCancelarCadastroMouseEntered
        btnCancelarCadastro.setSize(165, 45);
    }//GEN-LAST:event_btnCancelarCadastroMouseEntered

    private void btnAdd_ProdutoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnAdd_ProdutoActionPerformed
        // A pesquisa é necessária para garantir que código e nome correspondam a um cadastro.
        if (codigoProdutoSelecionado == null || nomeProdutoSelecionado == null
                || !txtCodigo_Produto.getText().trim().equals(nomeProdutoSelecionado)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Pesquise um produto antes de adicioná-lo.",
                    "Produto não selecionado",
                    JOptionPane.WARNING_MESSAGE
            );
            txtCodigo_Produto.requestFocus();
            return;
        }

        try {
            // Cria o objeto, guarda-o dentro da OrdemServico e atualiza a tabela.
            Objetos objeto = new Objetos(
                    codigoProdutoSelecionado,
                    nomeProdutoSelecionado,
                    marca,
                    categoria
            );

            ordemServico.adicionarObjetos(objeto);

            // Mostra no console todos os produtos atualmente salvos na OS.
            ordemServico.imprimirProdutosNoConsole();

            DefaultTableModel modelo = (DefaultTableModel) jtObjetos.getModel();
            modelo.addRow(new Object[]{
                objeto.getCodigo_Objeto(),
                objeto.getNome_Produto(),
                objeto.getMarca(),
                objeto.getCategoria()
            });

            limparCamposProduto();

        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Informe valores numéricos válidos para quantidade e valor unitário.",
                    "Valor inválido",
                    JOptionPane.WARNING_MESSAGE
            );
        }
    }//GEN-LAST:event_btnAdd_ProdutoActionPerformed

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
        java.awt.EventQueue.invokeLater(() -> new Tela_Add_OS_Objetos().setVisible(true));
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
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable jtObjetos;
    private javax.swing.JTextField txtCodigo_Produto;
    // End of variables declaration//GEN-END:variables
}
