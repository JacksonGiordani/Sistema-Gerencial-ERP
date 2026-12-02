package Dal;

import Ordem_Serviço.Classes.Cabecalho;
import Ordem_Serviço.Classes.Objetos;
import Ordem_Serviço.Classes.OrdemServico;
import Ordem_Serviço.Classes.Produtos;
import Ordem_Serviço.Classes.Servico;
import com.lowagie.text.Document;
import com.lowagie.text.DocumentException;
import com.lowagie.text.Element;
import com.lowagie.text.Font;
import com.lowagie.text.FontFactory;
import com.lowagie.text.PageSize;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.Rectangle;
import com.lowagie.text.pdf.ColumnText;
import com.lowagie.text.pdf.PdfContentByte;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfPageEventHelper;
import com.lowagie.text.pdf.PdfWriter;
import java.awt.Color;
import java.io.FileOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Gera o PDF (A4) de uma Ordem de Serviço com: cabeçalho, prestador (empresa),
 * cliente, objetos, serviços, produtos, totais, pagamento, observações e
 * campos de assinatura.
 *
 * Uso:
 *   OrdemServicoPDF.gerar(OrdemServico.getInstanciaAtual(), "C:/temp/os.pdf");
 *   OrdemServicoPDF.gerarPorId(15, "C:/temp/os_15.pdf");
 *
 * Dependência Maven (OpenPDF 1.3.x / 2.0.x, pacote com.lowagie.text):
 *   com.github.librepdf:openpdf
 * (Se usar OpenPDF 3.x, troque os imports com.lowagie.text por org.openpdf.text.)
 */
public class OrdemServicoPDF {

    // ------------------------- Estilo -------------------------
    private static final Color COR_PRIMARIA = new Color(31, 73, 125);
    private static final Color COR_CLARA = new Color(234, 240, 248);
    private static final Color COR_BORDA = new Color(190, 190, 190);

    private static final Font F_TITULO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, Color.WHITE);
    private static final Font F_SECAO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.WHITE);
    private static final Font F_LABEL = FontFactory.getFont(FontFactory.HELVETICA, 6.5f, new Color(100, 100, 100));
    private static final Font F_VALOR = FontFactory.getFont(FontFactory.HELVETICA, 9, Color.BLACK);
    private static final Font F_VALOR_B = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9, Color.BLACK);
    private static final Font F_TH = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8, Color.BLACK);
    private static final Font F_TD = FontFactory.getFont(FontFactory.HELVETICA, 8, Color.BLACK);
    private static final Font F_RODAPE = FontFactory.getFont(FontFactory.HELVETICA, 7, Color.GRAY);

    private static final NumberFormat MOEDA = NumberFormat.getCurrencyInstance(Locale.forLanguageTag("pt-BR"));

    private OrdemServicoPDF() {
    }

    // ======================================================================
    // API PÚBLICA
    // ======================================================================

    /** Gera o PDF a partir de uma OS já carregada em memória. */
    public static void gerar(OrdemServico os, String caminhoArquivo) throws DocumentException, IOException {
        Connection con = null;
        try {
            con = ModuloConexao.conector(); // usado só para buscar endereço/IE em "pessoas"
        } catch (Exception ignorada) {
            // sem banco: o PDF sai sem endereço/IE
        }
        try {
            montarPdf(os, caminhoArquivo, con);
        } finally {
            if (con != null) {
                try {
                    con.close();
                } catch (SQLException ignorada) {
                }
            }
        }
    }

    /** Busca a OS no banco pelo idOrdem_Servico e gera o PDF. */
    public static void gerarPorId(int idOs, String caminhoArquivo)
            throws SQLException, DocumentException, IOException {
        Connection con = ModuloConexao.conector();
        if (con == null) {
            throw new SQLException("Não foi possível conectar ao banco de dados.");
        }
        try {
            OrdemServico os = carregar(con, idOs);
            montarPdf(os, caminhoArquivo, con);
        } finally {
            con.close();
        }
    }

    // ======================================================================
    // CARREGAR DO BANCO
    // ======================================================================

    private static OrdemServico carregar(Connection con, int idOs) throws SQLException {
        OrdemServico os = new OrdemServico();

        try (PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM ordemservico WHERE idOrdem_Servico = ?")) {
            ps.setInt(1, idOs);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("Ordem de serviço não encontrada: " + idOs);
                }
                Cabecalho c = new Cabecalho();
                c.setCodigo(rs.getString("codigo"));
                c.setSerie(rs.getString("serie"));
                c.setDataEmissao(rs.getString("data_emissao"));
                c.setTipo(rs.getString("tipo"));
                c.setCpfCnpj_Cliente(rs.getString("cpf_cnpj_cliente"));
                c.setNome_Cliente(rs.getString("nome_cliente"));
                c.setTelefone_Cliente(rs.getString("telefone_cliente"));
                c.setEmail_Cliente(rs.getString("email_cliente"));
                c.setCpfCnpj_Fornecedor(rs.getString("cpf_cnpj_fornecedor"));
                c.setNome_Fornecedor(rs.getString("nome_fornecedor"));
                c.setTelefone_Fornecedor(rs.getString("telefone_fornecedor"));
                c.setEmail_Fornecedor(rs.getString("email_fornecedor"));
                c.setFormaPagamento(rs.getString("forma_pagamento"));
                c.setDataVencimento(rs.getString("data_vencimento"));
                c.setObservacoes(rs.getString("observacoes"));
                os.setCabecalho(c);
            }
        }

        try (PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM servico_os WHERE id_os = ? ORDER BY idServico_OS")) {
            ps.setInt(1, idOs);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Servico s = new Servico();
                    s.setCodigo_Servico(rs.getString("codigo"));
                    s.setNome_Servico(rs.getString("nome"));
                    s.setQtd_Servico(rs.getString("quantidade"));
                    s.setUnidade_Servico(rs.getString("unidade"));
                    s.setVal_Unit_Servico(rs.getString("valor_unitario"));
                    s.setVal_Total_Servico(rs.getString("valor_total"));
                    os.adicionarServico(s);
                }
            }
        }

        try (PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM objetos_os WHERE id_os = ? ORDER BY idObjetos_OS")) {
            ps.setInt(1, idOs);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    os.adicionarObjetos(new Objetos(
                            rs.getString("codigo"),
                            rs.getString("nome"),
                            rs.getString("marca"),
                            rs.getString("categoria")));
                }
            }
        }

        try (PreparedStatement ps = con.prepareStatement(
                "SELECT * FROM produtos_os WHERE id_os = ? ORDER BY idProdutos_OS")) {
            ps.setInt(1, idOs);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    os.adicionarProduto(new Produtos(
                            rs.getString("codigo"),
                            rs.getString("nome"),
                            rs.getString("quantidade"),
                            rs.getString("valor_unitario"),
                            rs.getString("valor_total")));
                }
            }
        }
        return os;
    }

    /** Busca endereço/IE da pessoa na tabela "pessoas" pelo CPF/CNPJ (ignora pontuação). */
    private static Map<String, String> buscarPessoa(Connection con, String cpfCnpj) {
        Map<String, String> dados = new HashMap<>();
        if (con == null || cpfCnpj == null || cpfCnpj.isBlank()) {
            return dados;
        }
        String somenteDigitos = cpfCnpj.replaceAll("\\D", "");
        String sql = "SELECT IE, cep, logradouro, numero_residencia, bairro, cidade, estado, complemento "
                + "FROM pessoas WHERE REPLACE(REPLACE(REPLACE(CNPJ,'.',''),'-',''),'/','') = ? LIMIT 1";
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, somenteDigitos);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    dados.put("ie", rs.getString("IE"));
                    dados.put("endereco", montarEndereco(
                            rs.getString("logradouro"), rs.getString("numero_residencia"),
                            rs.getString("bairro"), rs.getString("cidade"),
                            rs.getString("estado"), rs.getString("cep"),
                            rs.getString("complemento")));
                }
            }
        } catch (SQLException ignorada) {
            // segue sem endereço
        }
        return dados;
    }

    private static String montarEndereco(String logradouro, String numero, String bairro,
            String cidade, String estado, String cep, String complemento) {
        StringBuilder sb = new StringBuilder();
        if (!vazio(logradouro)) {
            sb.append(logradouro);
            if (!vazio(numero)) {
                sb.append(", ").append(numero);
            }
        }
        if (!vazio(complemento)) {
            sb.append(" - ").append(complemento);
        }
        if (!vazio(bairro)) {
            sb.append(" - ").append(bairro);
        }
        if (!vazio(cidade)) {
            sb.append(" - ").append(cidade);
            if (!vazio(estado)) {
                sb.append("/").append(estado);
            }
        }
        if (!vazio(cep)) {
            sb.append(" - CEP ").append(cep);
        }
        return sb.toString();
    }

    // ======================================================================
    // MONTAGEM DO PDF
    // ======================================================================

    private static void montarPdf(OrdemServico os, String caminho, Connection con)
            throws DocumentException, IOException {

        Cabecalho c = os.getCabecalho();
        Document doc = new Document(PageSize.A4, 28, 28, 28, 40);

        try (FileOutputStream fos = new FileOutputStream(caminho)) {
            PdfWriter writer = PdfWriter.getInstance(doc, fos);
            writer.setPageEvent(new Rodape());
            doc.open();

            doc.add(tituloOs(c));
            doc.add(espaco(6));

            // ---------- Prestador (empresa) ----------
            Map<String, String> forn = buscarPessoa(con, c.getCpfCnpj_Fornecedor());
            doc.add(secao("PRESTADOR / EMPRESA"));
            doc.add(blocoPessoa(c.getNome_Fornecedor(), c.getCpfCnpj_Fornecedor(),
                    forn.get("ie"), c.getTelefone_Fornecedor(), c.getEmail_Fornecedor(),
                    forn.get("endereco")));
            doc.add(espaco(6));

            // ---------- Cliente ----------
            Map<String, String> cli = buscarPessoa(con, c.getCpfCnpj_Cliente());
            doc.add(secao("CLIENTE"));
            doc.add(blocoPessoa(c.getNome_Cliente(), c.getCpfCnpj_Cliente(),
                    cli.get("ie"), c.getTelefone_Cliente(), c.getEmail_Cliente(),
                    cli.get("endereco")));
            doc.add(espaco(6));

            // ---------- Objetos ----------
            if (!os.getObjetos().isEmpty()) {
                doc.add(secao("OBJETOS"));
                doc.add(tabelaObjetos(os));
                doc.add(espaco(6));
            }

            // ---------- Serviços ----------
            doc.add(secao("SERVIÇOS"));
            doc.add(tabelaServicos(os));
            doc.add(espaco(6));

            // ---------- Produtos ----------
            if (!os.getProdutos().isEmpty()) {
                doc.add(secao("PRODUTOS"));
                doc.add(tabelaProdutos(os));
                doc.add(espaco(6));
            }

            // ---------- Totais ----------
            doc.add(totais(os));
            doc.add(espaco(8));

            // ---------- Pagamento ----------
            doc.add(secao("PAGAMENTO"));
            PdfPTable pg = new PdfPTable(new float[]{1, 1});
            pg.setWidthPercentage(100);
            pg.addCell(campo("Forma de pagamento", c.getFormaPagamento(), 1));
            pg.addCell(campo("Data de vencimento", c.getDataVencimento(), 1));
            doc.add(pg);
            doc.add(espaco(6));

            // ---------- Observações ----------
            doc.add(secao("OBSERVAÇÕES"));
            PdfPTable obs = new PdfPTable(1);
            obs.setWidthPercentage(100);
            PdfPCell cObs = campo(null, c.getObservacoes(), 1);
            cObs.setMinimumHeight(45);
            obs.addCell(cObs);
            doc.add(obs);

            // ---------- Assinaturas ----------
            doc.add(espaco(30));
            doc.add(assinaturas());

            doc.close();
        }
    }

    // ------------------------- Blocos -------------------------

    private static PdfPTable tituloOs(Cabecalho c) {
        PdfPTable t = new PdfPTable(new float[]{2.2f, 1});
        t.setWidthPercentage(100);

        PdfPCell esq = new PdfPCell(new Phrase("ORDEM DE SERVIÇO", F_TITULO));
        esq.setBackgroundColor(COR_PRIMARIA);
        esq.setBorder(Rectangle.NO_BORDER);
        esq.setVerticalAlignment(Element.ALIGN_MIDDLE);
        esq.setPadding(10);
        t.addCell(esq);

        PdfPTable dados = new PdfPTable(2);
        dados.addCell(campo("Código", c.getCodigo(), 1));
        dados.addCell(campo("Série", c.getSerie(), 1));
        dados.addCell(campo("Emissão", c.getDataEmissao(), 1));
        dados.addCell(campo("Tipo", c.getTipo(), 1));
        PdfPCell dir = new PdfPCell(dados);
        dir.setPadding(0);
        dir.setBorderColor(COR_BORDA);
        t.addCell(dir);
        return t;
    }

    private static PdfPTable blocoPessoa(String nome, String cpfCnpj, String ie,
            String telefone, String email, String endereco) {
        PdfPTable t = new PdfPTable(new float[]{1, 1, 1, 1});
        t.setWidthPercentage(100);
        t.addCell(campo("Nome / Razão social", nome, 2));
        t.addCell(campo("CPF / CNPJ", cpfCnpj, 1));
        t.addCell(campo("Inscrição estadual", ie, 1));
        t.addCell(campo("Telefone", telefone, 1));
        t.addCell(campo("E-mail", email, 3));
        t.addCell(campo("Endereço", endereco, 4));
        return t;
    }

    private static PdfPTable tabelaObjetos(OrdemServico os) {
        PdfPTable t = new PdfPTable(new float[]{1.2f, 4, 2, 2});
        t.setWidthPercentage(100);
        t.setHeaderRows(1);
        cabecalhoTabela(t, "Código", "Objeto", "Marca", "Categoria");
        boolean zebra = false;
        for (Objetos o : os.getObjetos()) {
            Color fundo = zebra ? COR_CLARA : Color.WHITE;
            t.addCell(celula(o.getCodigo_Objeto(), Element.ALIGN_LEFT, fundo));
            t.addCell(celula(o.getNome_Produto(), Element.ALIGN_LEFT, fundo));
            t.addCell(celula(o.getMarca(), Element.ALIGN_LEFT, fundo));
            t.addCell(celula(o.getCategoria(), Element.ALIGN_LEFT, fundo));
            zebra = !zebra;
        }
        return t;
    }

    private static PdfPTable tabelaServicos(OrdemServico os) {
        PdfPTable t = new PdfPTable(new float[]{1.2f, 4, 1, 0.8f, 1.6f, 1.6f});
        t.setWidthPercentage(100);
        t.setHeaderRows(1);
        cabecalhoTabela(t, "Código", "Serviço", "Qtd", "Un", "Valor unit.", "Total");
        boolean zebra = false;
        for (Servico s : os.getServicos()) {
            Color fundo = zebra ? COR_CLARA : Color.WHITE;
            t.addCell(celula(s.getCodigo_Servico(), Element.ALIGN_LEFT, fundo));
            t.addCell(celula(s.getNome_Servico(), Element.ALIGN_LEFT, fundo));
            t.addCell(celula(numero(s.getQtd_Servico()), Element.ALIGN_RIGHT, fundo));
            t.addCell(celula(s.getUnidade_Servico(), Element.ALIGN_CENTER, fundo));
            t.addCell(celula(moeda(s.getVal_Unit_Servico()), Element.ALIGN_RIGHT, fundo));
            t.addCell(celula(moeda(s.getVal_Total_Servico()), Element.ALIGN_RIGHT, fundo));
            zebra = !zebra;
        }
        return t;
    }

    private static PdfPTable tabelaProdutos(OrdemServico os) {
        PdfPTable t = new PdfPTable(new float[]{1.2f, 4, 1, 1.6f, 1.6f});
        t.setWidthPercentage(100);
        t.setHeaderRows(1);
        cabecalhoTabela(t, "Código", "Produto", "Qtd", "Valor unit.", "Total");
        boolean zebra = false;
        for (Produtos p : os.getProdutos()) {
            Color fundo = zebra ? COR_CLARA : Color.WHITE;
            t.addCell(celula(p.getCodigo_Produto(), Element.ALIGN_LEFT, fundo));
            t.addCell(celula(p.getNome_Produto(), Element.ALIGN_LEFT, fundo));
            t.addCell(celula(numero(p.getQtd_Produto()), Element.ALIGN_RIGHT, fundo));
            t.addCell(celula(moeda(p.getVal_Unit_Produto()), Element.ALIGN_RIGHT, fundo));
            t.addCell(celula(moeda(p.getVal_Total_Produto()), Element.ALIGN_RIGHT, fundo));
            zebra = !zebra;
        }
        return t;
    }

    private static PdfPTable totais(OrdemServico os) {
        BigDecimal totServ = BigDecimal.ZERO;
        for (Servico s : os.getServicos()) {
            totServ = totServ.add(paraDecimal(s.getVal_Total_Servico()));
        }
        BigDecimal totProd = BigDecimal.ZERO;
        for (Produtos p : os.getProdutos()) {
            totProd = totProd.add(paraDecimal(p.getVal_Total_Produto()));
        }
        BigDecimal geral = totServ.add(totProd);

        PdfPTable t = new PdfPTable(new float[]{3, 1.4f});
        t.setWidthPercentage(45);
        t.setHorizontalAlignment(Element.ALIGN_RIGHT);
        linhaTotal(t, "Total de serviços", MOEDA.format(totServ), false);
        linhaTotal(t, "Total de produtos", MOEDA.format(totProd), false);
        linhaTotal(t, "TOTAL GERAL", MOEDA.format(geral), true);
        return t;
    }

    private static void linhaTotal(PdfPTable t, String rotulo, String valor, boolean destaque) {
        Font f = destaque ? FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10, Color.WHITE) : F_VALOR;
        Color fundo = destaque ? COR_PRIMARIA : Color.WHITE;
        PdfPCell a = new PdfPCell(new Phrase(rotulo, f));
        PdfPCell b = new PdfPCell(new Phrase(valor, f));
        a.setHorizontalAlignment(Element.ALIGN_LEFT);
        b.setHorizontalAlignment(Element.ALIGN_RIGHT);
        for (PdfPCell x : new PdfPCell[]{a, b}) {
            x.setBackgroundColor(fundo);
            x.setBorderColor(COR_BORDA);
            x.setPadding(5);
            t.addCell(x);
        }
    }

    private static PdfPTable assinaturas() {
        PdfPTable t = new PdfPTable(new float[]{1, 0.15f, 1});
        t.setWidthPercentage(100);
        t.addCell(linhaAssinatura("Assinatura do prestador"));
        PdfPCell vazio = new PdfPCell(new Phrase(""));
        vazio.setBorder(Rectangle.NO_BORDER);
        t.addCell(vazio);
        t.addCell(linhaAssinatura("Assinatura do cliente"));
        return t;
    }

    private static PdfPCell linhaAssinatura(String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, F_LABEL));
        c.setBorder(Rectangle.TOP);
        c.setBorderColor(Color.BLACK);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setPaddingTop(4);
        return c;
    }

    // ------------------------- Células / helpers -------------------------

    private static PdfPTable secao(String titulo) {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        PdfPCell c = new PdfPCell(new Phrase(titulo, F_SECAO));
        c.setBackgroundColor(COR_PRIMARIA);
        c.setBorder(Rectangle.NO_BORDER);
        c.setPadding(4);
        t.addCell(c);
        return t;
    }

    /** Célula com rótulo pequeno em cima e valor embaixo. */
    private static PdfPCell campo(String label, String valor, int colspan) {
        Phrase p = new Phrase();
        if (label != null) {
            p.add(new com.lowagie.text.Chunk(label + "\n", F_LABEL));
        }
        p.add(new com.lowagie.text.Chunk(vazio(valor) ? " " : valor, F_VALOR_B));
        PdfPCell c = new PdfPCell(p);
        c.setColspan(colspan);
        c.setBorderColor(COR_BORDA);
        c.setPadding(4);
        return c;
    }

    private static void cabecalhoTabela(PdfPTable t, String... titulos) {
        for (String s : titulos) {
            PdfPCell c = new PdfPCell(new Phrase(s, F_TH));
            c.setBackgroundColor(new Color(210, 220, 235));
            c.setBorderColor(COR_BORDA);
            c.setPadding(4);
            t.addCell(c);
        }
    }

    private static PdfPCell celula(String texto, int alinhamento, Color fundo) {
        PdfPCell c = new PdfPCell(new Phrase(vazio(texto) ? "" : texto, F_TD));
        c.setHorizontalAlignment(alinhamento);
        c.setBackgroundColor(fundo);
        c.setBorderColor(COR_BORDA);
        c.setPadding(4);
        return c;
    }

    private static Paragraph espaco(float altura) {
        Paragraph p = new Paragraph(" ");
        p.setLeading(altura);
        return p;
    }

    private static boolean vazio(String s) {
        return s == null || s.isBlank();
    }

    private static String moeda(String texto) {
        return MOEDA.format(paraDecimal(texto));
    }

    private static String numero(String texto) {
        return paraDecimal(texto).stripTrailingZeros().toPlainString();
    }

    /** Aceita "1.234,56", "R$ 10,00", "10.5" etc. (mesma regra da OrdemServico). */
    private static BigDecimal paraDecimal(String texto) {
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

    // ------------------------- Rodapé com paginação -------------------------

    private static class Rodape extends PdfPageEventHelper {

        @Override
        public void onEndPage(PdfWriter writer, Document document) {
            PdfContentByte cb = writer.getDirectContent();
            ColumnText.showTextAligned(cb, Element.ALIGN_CENTER,
                    new Phrase("Ordem de Serviço - Página " + writer.getPageNumber(), F_RODAPE),
                    (document.right() + document.left()) / 2, document.bottom() - 18, 0);
        }
    }
}
