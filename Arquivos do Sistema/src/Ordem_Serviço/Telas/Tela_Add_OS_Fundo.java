/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JFrame.java to edit this template
 */
package Ordem_Serviço.Telas;

import Ordem_Serviço.Classes.Produtos;
import Ordem_Serviço.Classes.Servico;
import java.text.NumberFormat;

import Ordem_Serviço.Classes.OrdemServico;
import Dal.OrdemServicoPDF;
import java.io.File;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Locale;
import javax.swing.JDialog;
import javax.swing.JOptionPane;

public class Tela_Add_OS_Fundo extends javax.swing.JFrame {

    private Tela_Add_OS_Cabecalho telaCabecalho;
    private Tela_Add_OS_Produtos telaProdutos;
    private Tela_Add_OS_Objetos telaObjetos;
    private Tela_Add_OS_Servico telaServicos;

    private OrdemServico ordem;

    private static final java.util.logging.Logger logger = java.util.logging.Logger.getLogger(Tela_Add_OS_Fundo.class.getName());

    public Tela_Add_OS_Fundo() {
        this(new OrdemServico());
    }

    public Tela_Add_OS_Fundo(OrdemServico ordem) {
        this.ordem = ordem;

        setUndecorated(true);
        initComponents();

        this.setAlwaysOnTop(false);

        atualizarTotal();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
    }

    private int mostrarConfirmacaoSempreNaFrente(String mensagem, String titulo) {

        JOptionPane pane = new JOptionPane(
                mensagem,
                JOptionPane.QUESTION_MESSAGE,
                JOptionPane.YES_NO_OPTION
        );

        JDialog dialog = pane.createDialog(this, titulo);
        dialog.setAlwaysOnTop(true);
        dialog.setModal(true);
        dialog.setVisible(true);

        return (int) pane.getValue();
    }

    public void habilitar_dados() {
        btnCabecalho.setEnabled(false);
        btnProdutos.setEnabled(true);
        btnServico.setEnabled(true);
        btnObjetos.setEnabled(true);
        btnSalvarTudo.setEnabled(true);
    }

    private void fecharTelas() {

        if (telaCabecalho != null) {
            telaCabecalho.dispose();
            telaCabecalho = null;
        }

        if (telaProdutos != null) {
            telaProdutos.dispose();
            telaProdutos = null;
        }

        if (telaObjetos != null) {
            telaObjetos.dispose();
            telaObjetos = null;
        }
        if (telaServicos != null) {
            telaServicos.dispose();
            telaServicos = null;
        }
    }

    public void abrirCabecalho() {

        if (telaCabecalho != null && telaCabecalho.isDisplayable()) {
            telaCabecalho.toFront();
            telaCabecalho.requestFocus();
            return;
        }

        fecharTelas();

        telaCabecalho = new Tela_Add_OS_Cabecalho(ordem, this);
        telaCabecalho.setVisible(true);
    }

    // Pasta fixa onde todos os PDFs serão salvos: Documentos\NetBeansProjects\Trabaio\PDFs
    private static final String PASTA_PDF = System.getProperty("user.home")
            + File.separator + "Documents"
            + File.separator + "NetBeansProjects"
            + File.separator + "Trabaio"
            + File.separator + "PDFs";

    private void imprimirNota(OrdemServico os) {
        String codigo = os.getCabecalho().getCodigo();
        String serie = os.getCabecalho().getSerie();
        String nomeArquivo = ("OS_" + codigo + "_" + serie + ".pdf").replaceAll("[\\/:*?\"<>|\\s]", "_");

        // Garante que a pasta existe
        File pasta = new File(PASTA_PDF);
        if (!pasta.exists() && !pasta.mkdirs()) {
            JOptionPane.showMessageDialog(this,
                    "A nota foi salva, mas não foi possível criar a pasta:\n" + pasta.getAbsolutePath(),
                    "Erro ao imprimir", JOptionPane.ERROR_MESSAGE);
            return;
        }

        File arquivo = new File(pasta, nomeArquivo);

        try {
            OrdemServicoPDF.gerar(os, arquivo.getAbsolutePath());

            if (java.awt.Desktop.isDesktopSupported()
                    && java.awt.Desktop.getDesktop().isSupported(java.awt.Desktop.Action.OPEN)) {
                java.awt.Desktop.getDesktop().open(arquivo);
            } else {
                JOptionPane.showMessageDialog(this, "PDF gerado em:\n" + arquivo.getAbsolutePath());
            }
        } catch (Exception ex) {
            logger.log(java.util.logging.Level.SEVERE, null, ex);
            JOptionPane.showMessageDialog(this,
                    "A nota foi salva, mas não foi possível gerar o PDF:\n" + ex.getMessage(),
                    "Erro ao imprimir", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void atualizarTotal() {
        BigDecimal total = BigDecimal.ZERO;

        for (Servico s : ordem.getServicos()) {
            total = total.add(paraDecimal(s.getVal_Total_Servico()));
        }
        for (Produtos p : ordem.getProdutos()) {
            total = total.add(paraDecimal(p.getVal_Total_Produto()));
        }

        txtTotalNota.setText(NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR")).format(total));
    }

    /**
     * Converte textos como "1.234,56", "R$ 10,00" ou "10.5" em BigDecimal.
     */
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
            return BigDecimal.ZERO;
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        btnCabecalho = new javax.swing.JButton();
        btnProdutos = new javax.swing.JButton();
        btnObjetos = new javax.swing.JButton();
        btnServico = new javax.swing.JButton();
        btnSalvarTudo = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        txtTotalNota = new javax.swing.JLabel();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(new javax.swing.border.LineBorder(new java.awt.Color(0, 0, 153), 2, true));
        jPanel1.setForeground(new java.awt.Color(0, 0, 153));
        jPanel1.setPreferredSize(new java.awt.Dimension(968, 720));

        jPanel2.setBackground(new java.awt.Color(204, 204, 204));

        btnCabecalho.setBackground(new java.awt.Color(0, 0, 102));
        btnCabecalho.setFont(new java.awt.Font("Unispace", 1, 18)); // NOI18N
        btnCabecalho.setForeground(new java.awt.Color(255, 255, 255));
        btnCabecalho.setText("1- CABEÇALHO");
        btnCabecalho.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnCabecalho.setMaximumSize(new java.awt.Dimension(174, 30));
        btnCabecalho.setMinimumSize(new java.awt.Dimension(174, 30));
        btnCabecalho.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnCabecalhoMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnCabecalhoMouseExited(evt);
            }
        });
        btnCabecalho.addActionListener(this::btnCabecalhoActionPerformed);

        btnProdutos.setBackground(new java.awt.Color(0, 0, 102));
        btnProdutos.setFont(new java.awt.Font("Unispace", 1, 16)); // NOI18N
        btnProdutos.setForeground(new java.awt.Color(255, 255, 255));
        btnProdutos.setText("2 - PRODUTOS");
        btnProdutos.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnProdutos.setEnabled(false);
        btnProdutos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnProdutosbtnProdutoMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnProdutosbtnProdutoMouseExited(evt);
            }
        });
        btnProdutos.addActionListener(this::btnProdutosActionPerformed);

        btnObjetos.setBackground(new java.awt.Color(0, 0, 102));
        btnObjetos.setFont(new java.awt.Font("Unispace", 1, 16)); // NOI18N
        btnObjetos.setForeground(new java.awt.Color(255, 255, 255));
        btnObjetos.setText("3 - OBJETOS");
        btnObjetos.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnObjetos.setEnabled(false);
        btnObjetos.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnObjetosbtnProdutoMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnObjetosbtnProdutoMouseExited(evt);
            }
        });
        btnObjetos.addActionListener(this::btnObjetosActionPerformed);

        btnServico.setBackground(new java.awt.Color(0, 0, 102));
        btnServico.setFont(new java.awt.Font("Unispace", 1, 16)); // NOI18N
        btnServico.setForeground(new java.awt.Color(255, 255, 255));
        btnServico.setText("4 - SERVIÇOS");
        btnServico.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnServico.setEnabled(false);
        btnServico.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnServicobtnProdutoMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnServicobtnProdutoMouseExited(evt);
            }
        });
        btnServico.addActionListener(this::btnServicoActionPerformed);

        btnSalvarTudo.setBackground(new java.awt.Color(0, 0, 102));
        btnSalvarTudo.setFont(new java.awt.Font("Unispace", 1, 18)); // NOI18N
        btnSalvarTudo.setForeground(new java.awt.Color(255, 255, 255));
        btnSalvarTudo.setText("FINALIZAR");
        btnSalvarTudo.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnSalvarTudo.setEnabled(false);
        btnSalvarTudo.setMaximumSize(new java.awt.Dimension(174, 30));
        btnSalvarTudo.setMinimumSize(new java.awt.Dimension(174, 30));
        btnSalvarTudo.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                btnSalvarTudoMouseClicked(evt);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnSalvarTudoMouseEntered(evt);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnSalvarTudoMouseExited(evt);
            }
        });
        btnSalvarTudo.addActionListener(this::btnSalvarTudoActionPerformed);

        jLabel1.setFont(new java.awt.Font("Segoe UI Black", 1, 12)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(0, 0, 153));
        jLabel1.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        jLabel1.setText("VALOR TOTAL DA NOTA:");

        txtTotalNota.setFont(new java.awt.Font("Segoe UI Black", 1, 24)); // NOI18N
        txtTotalNota.setForeground(new java.awt.Color(0, 0, 153));
        txtTotalNota.setHorizontalAlignment(javax.swing.SwingConstants.CENTER);
        txtTotalNota.setText("00000,00");

        javax.swing.GroupLayout jPanel2Layout = new javax.swing.GroupLayout(jPanel2);
        jPanel2.setLayout(jPanel2Layout);
        jPanel2Layout.setHorizontalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGap(6, 6, 6)
                        .addComponent(txtTotalNota, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(jPanel2Layout.createSequentialGroup()
                        .addGroup(jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnObjetos, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnProdutos, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnCabecalho, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, 174, Short.MAX_VALUE)
                            .addComponent(btnServico, javax.swing.GroupLayout.Alignment.TRAILING, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(btnSalvarTudo, javax.swing.GroupLayout.DEFAULT_SIZE, 174, Short.MAX_VALUE))
                        .addContainerGap())))
        );
        jPanel2Layout.setVerticalGroup(
            jPanel2Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel2Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(btnCabecalho, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnProdutos, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnObjetos, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnServico, javax.swing.GroupLayout.PREFERRED_SIZE, 60, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, 252, Short.MAX_VALUE)
                .addComponent(jLabel1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(txtTotalNota)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(btnSalvarTudo, javax.swing.GroupLayout.PREFERRED_SIZE, 108, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(15, 15, 15))
        );

        javax.swing.GroupLayout jPanel1Layout = new javax.swing.GroupLayout(jPanel1);
        jPanel1.setLayout(jPanel1Layout);
        jPanel1Layout.setHorizontalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(jPanel1Layout.createSequentialGroup()
                .addContainerGap(940, Short.MAX_VALUE)
                .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(10, 10, 10))
        );
        jPanel1Layout.setVerticalGroup(
            jPanel1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, jPanel1Layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addContainerGap())
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 1140, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, 760, Short.MAX_VALUE)
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnProdutosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnProdutosActionPerformed

        fecharTelas();

        telaProdutos = new Tela_Add_OS_Produtos(ordem);
        telaProdutos.setVisible(true);

    }//GEN-LAST:event_btnProdutosActionPerformed

    private void btnProdutosbtnProdutoMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnProdutosbtnProdutoMouseExited
        btnProdutos.setSize(174, 60);
    }//GEN-LAST:event_btnProdutosbtnProdutoMouseExited

    private void btnProdutosbtnProdutoMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnProdutosbtnProdutoMouseEntered
        btnProdutos.setSize(174, 64);
    }//GEN-LAST:event_btnProdutosbtnProdutoMouseEntered

    private void btnCabecalhoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCabecalhoActionPerformed
        abrirCabecalho();

    }//GEN-LAST:event_btnCabecalhoActionPerformed

    private void btnCabecalhoMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCabecalhoMouseExited
        btnCabecalho.setSize(174, 60);
    }//GEN-LAST:event_btnCabecalhoMouseExited

    private void btnCabecalhoMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnCabecalhoMouseEntered
        btnCabecalho.setSize(174, 64);
    }//GEN-LAST:event_btnCabecalhoMouseEntered

    private void btnObjetosbtnProdutoMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnObjetosbtnProdutoMouseEntered
        btnObjetos.setSize(174, 64);
    }//GEN-LAST:event_btnObjetosbtnProdutoMouseEntered

    private void btnObjetosbtnProdutoMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnObjetosbtnProdutoMouseExited
        btnObjetos.setSize(174, 60);
    }//GEN-LAST:event_btnObjetosbtnProdutoMouseExited

    private void btnObjetosActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnObjetosActionPerformed
        fecharTelas();

        telaObjetos = new Tela_Add_OS_Objetos(ordem);
        telaObjetos.setVisible(true);

    }//GEN-LAST:event_btnObjetosActionPerformed

    private void btnServicobtnProdutoMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnServicobtnProdutoMouseEntered
        btnServico.setSize(174, 64);
    }//GEN-LAST:event_btnServicobtnProdutoMouseEntered

    private void btnServicobtnProdutoMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnServicobtnProdutoMouseExited
        btnServico.setSize(174, 60);
    }//GEN-LAST:event_btnServicobtnProdutoMouseExited

    private void btnServicoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnServicoActionPerformed

        fecharTelas();

        telaServicos = new Tela_Add_OS_Servico(ordem);
        telaServicos.setVisible(true);


    }//GEN-LAST:event_btnServicoActionPerformed

    private void btnSalvarTudoMouseEntered(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSalvarTudoMouseEntered
        btnSalvarTudo.setSize(174, 112);
    }//GEN-LAST:event_btnSalvarTudoMouseEntered

    private void btnSalvarTudoMouseExited(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSalvarTudoMouseExited
        btnSalvarTudo.setSize(174, 108);
    }//GEN-LAST:event_btnSalvarTudoMouseExited

    private void btnSalvarTudoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSalvarTudoActionPerformed

        // Regra: é obrigatório ter no mínimo 1 serviço na nota
        if (ordem.getServicos().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Adicione no mínimo um serviço para poder finalizar a nota.",
                    "Serviço obrigatório", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Cabeçalho precisa ter ao menos código e série
        if (ordem.getCabecalho().getCodigo() == null || ordem.getCabecalho().getCodigo().isBlank()
                || ordem.getCabecalho().getSerie() == null || ordem.getCabecalho().getSerie().isBlank()) {
            JOptionPane.showMessageDialog(this,
                    "Preencha o cabeçalho (código e série) antes de finalizar.",
                    "Cabeçalho incompleto", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            // Salva cabeçalho + serviços + objetos (se houver) + produtos (se houver)
            ordem.salvar();

            JOptionPane pane = new JOptionPane(
                    "Ordem de serviço salva com sucesso!",
                    JOptionPane.INFORMATION_MESSAGE
            );

            JDialog dialog = pane.createDialog(this, "Sucesso");
            dialog.setAlwaysOnTop(true);
            dialog.setModal(true);
            dialog.setVisible(true);

            // Oferece a impressão (PDF) ANTES de limpar a 'ordem' para a próxima nota
            int resp = mostrarConfirmacaoSempreNaFrente(
                    "Deseja imprimir (gerar PDF) desta nota agora?",
                    "Imprimir nota"
            );
            if (resp == JOptionPane.YES_OPTION) {
                imprimirNota(ordem);
            }

            fecharTelas();
            this.dispose();
            // Limpa a tela para uma nova nota
            fecharTelas();
            ordem = new OrdemServico();
            atualizarTotal();
            btnCabecalho.setEnabled(true);
            btnProdutos.setEnabled(false);
            btnObjetos.setEnabled(false);
            btnServico.setEnabled(false);
            btnSalvarTudo.setEnabled(false);

        } catch (IllegalArgumentException ex) {          // data / valor / unidade inválidos
            JOptionPane.showMessageDialog(this, ex.getMessage(),
                    "Dado inválido", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {              // chave duplicada (código + série)
                JOptionPane.showMessageDialog(this,
                        "Já existe uma nota com esse código e série.",
                        "Nota duplicada", JOptionPane.WARNING_MESSAGE);
            } else {
                logger.log(java.util.logging.Level.SEVERE, null, ex);
                JOptionPane.showMessageDialog(this,
                        "Erro ao salvar no banco de dados:\n" + ex.getMessage(),
                        "Erro", JOptionPane.ERROR_MESSAGE);
            }
        }

    }//GEN-LAST:event_btnSalvarTudoActionPerformed

    private void btnSalvarTudoMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_btnSalvarTudoMouseClicked
        //Verificar se tem no minimo um serviço na Nota

    }//GEN-LAST:event_btnSalvarTudoMouseClicked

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
        java.awt.EventQueue.invokeLater(() -> new Tela_Add_OS_Fundo().setVisible(true));
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnCabecalho;
    private javax.swing.JButton btnObjetos;
    private javax.swing.JButton btnProdutos;
    private javax.swing.JButton btnSalvarTudo;
    private javax.swing.JButton btnServico;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JLabel txtTotalNota;
    // End of variables declaration//GEN-END:variables
}
