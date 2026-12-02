package Dal;

import com.lowagie.text.*;
import com.lowagie.text.pdf.*;

import java.awt.Color;
import java.awt.Desktop;
import java.io.File;
import java.io.FileOutputStream;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Random;

/**
 * DANFE (modelo 55) - Layout fictício para o projeto Mundo SENAI.
 * Todos os dados da nota vêm do banco (DadosNota).
 * Número = sequencial | Série = 00 | Modelo = 55 | Chave = aleatória.
 */
public class GeradorDANFE {
    
    
    /* ================= EMITENTE (fixo, ajuste conforme sua empresa) ================= */
    private static final String EMPRESA    = "Sistema do Balacobaco.";
    private static final String CNPJ_EMP   = "14.849.789/0001-75";
    private static final String IE_EMP     = "777.897.123.681";
    private static final String END_EMP    = "RUA DEMONSTRATIVA, 100";
    private static final String BAIRRO_EMP = "CENTRO";
    private static final String CEP_EMP    = "89560-000";
    private static final String CID_EMP    = "VIDEIRA";
    private static final String UF_EMP     = "SC";
    private static final String FONE_EMP   = "(49) 0000-0000";

    /* ================= FONTES ================= */
    private static final Font F5   = new Font(Font.HELVETICA, 5, Font.NORMAL);
    private static final Font F5B  = new Font(Font.HELVETICA, 5, Font.BOLD);
    private static final Font F6   = new Font(Font.HELVETICA, 6, Font.NORMAL);
    private static final Font F6B  = new Font(Font.HELVETICA, 6, Font.BOLD);
    private static final Font F7   = new Font(Font.HELVETICA, 7, Font.NORMAL);
    private static final Font F7B  = new Font(Font.HELVETICA, 7, Font.BOLD);
    private static final Font F8B  = new Font(Font.HELVETICA, 8, Font.BOLD);
    private static final Font F9B  = new Font(Font.HELVETICA, 9, Font.BOLD);
    private static final Font F12B = new Font(Font.HELVETICA, 12, Font.BOLD);

    /* ================= CORES ================= */
    private static final Color ROTULO = new Color(232, 232, 232);
    private static final Color LINHA  = new Color(90, 90, 90);
    private static final Color AVISO  = new Color(255, 245, 220);

    /* ================= FORMATADORES ================= */
    private static final NumberFormat MOEDA =
            NumberFormat.getCurrencyInstance(new Locale("pt", "BR"));
    private static final DateTimeFormatter FMT_DATA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FMT_HORA =
            DateTimeFormatter.ofPattern("HH:mm:ss");
    private static final DateTimeFormatter FMT_DATA_HORA =
            DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /* =====================================================================
       Gera chave de 44 dígitos aleatória.
       Se quiser reaproveitar a do banco, use nota.chaveAcesso (se != null).
       ===================================================================== */
    private static String chaveOuAleatoria(Dados_Objetos_NFe n) {
        if (n.chaveAcesso != null && n.chaveAcesso.trim().length() == 44) {
            return n.chaveAcesso.trim();
        }
        Random r = new Random();
        StringBuilder sb = new StringBuilder(44);
        for (int i = 0; i < 44; i++) sb.append(r.nextInt(10));
        return sb.toString();
    }

    /** Preenche totais/impostos que não vieram do cabeçalho somando os itens. */
    private static void completarTotais(Dados_Objetos_NFe n) {
        double bIcms = 0, vIcms = 0, vIpi = 0;
        for (Dados_Objetos_NFe.ItemNota p : n.itens) {
            bIcms += p.baseIcms;
            vIcms += p.valorIcms;
            vIpi  += p.valorIpi;
        }
        if (n.baseIcms == 0) n.baseIcms = bIcms;
        if (n.valorIcms == 0) n.valorIcms = vIcms;
        if (n.valorIpi == 0) n.valorIpi = vIpi;
    }

    private static final Locale PT_BR = new Locale("pt", "BR");

    private static String numero(double v, int casas) {
        return String.format(PT_BR, "%." + casas + "f", v);
    }

    private static String formatarChave(String chave) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < chave.length(); i++) {
            if (i > 0 && i % 4 == 0) sb.append(' ');
            sb.append(chave.charAt(i));
        }
        return sb.toString();
    }

    /* =====================================================================
       MÉTODO PRINCIPAL
       ===================================================================== */
    public static File gerarPDF(Dados_Objetos_NFe nota) throws Exception {

        // defaults
        if (nota.serie   == null || nota.serie.isEmpty())   nota.serie = "00";
        if (nota.modelo  == null || nota.modelo.isEmpty())  nota.modelo = "55";
        if (nota.tipo    == null)                           nota.tipo = "SAIDA";
        if (nota.dataEmissao == null)                       nota.dataEmissao = LocalDate.now();
        if (nota.horaSaida == null)                         nota.horaSaida = LocalTime.now();

        String chave = chaveOuAleatoria(nota);
        nota.chaveAcesso = chave;

        // protocolo fictício, gerado uma única vez e guardado junto com a nota
        if (nota.protocolo == null || nota.protocolo.trim().isEmpty()) {
            Random r = new Random();
            StringBuilder sp = new StringBuilder("1");
            for (int i = 0; i < 14; i++) sp.append(r.nextInt(10));
            nota.protocolo = sp.toString();
        }
        if (nota.dataProtocolo == null) nota.dataProtocolo = java.time.LocalDateTime.now();

        completarTotais(nota);

        File pasta = new File(System.getProperty("user.home")
                + File.separator + "Documents");
        if (!pasta.exists()) pasta.mkdirs();

        File arquivo = new File(pasta,
                "DANFE_" + String.format("%09d", nota.numero) + ".pdf");

        Document doc = new Document(PageSize.A4, 12, 12, 10, 10);
        PdfWriter writer = PdfWriter.getInstance(doc, new FileOutputStream(arquivo));
        writer.setPageEvent(new MarcaDagua());
        doc.open();

        doc.add(criarAvisoFicticio());
        doc.add(new Paragraph(" ", F5));
        doc.add(criarCanhoto(nota));
        doc.add(new Paragraph(" ", F5));
        doc.add(criarCabecalho(nota, chave));
        doc.add(criarLinhaIE_CNPJ());
        doc.add(criarNaturezaProtocolo(nota));
        doc.add(criarDestinatario(nota));
        doc.add(criarCalculoImposto(nota));
        doc.add(criarTransportador(nota));
        doc.add(criarProdutos(nota));
        doc.add(criarPagamento(nota));
        doc.add(criarDadosAdicionais(nota));

        doc.close();

        // grava chave/protocolo no banco para a DANFE ser sempre a mesma
        Dados_Banco_Dados_NFe.salvarDadosFiscais(nota);

        System.out.println("PDF gerado em: " + arquivo.getAbsolutePath());
        if (Desktop.isDesktopSupported()) Desktop.getDesktop().open(arquivo);

        return arquivo;
    }

    /* ================= AVISO ================= */
    private static PdfPTable criarAvisoFicticio() {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        PdfPCell c = new PdfPCell(new Phrase(
                "DOCUMENTO FICTICIO - SEM VALOR FISCAL - PROJETO DO SENAI",
                new Font(Font.HELVETICA, 10, Font.BOLD)));
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setPadding(5);
        c.setBorderWidth(1.2f);
        c.setBackgroundColor(AVISO);
        t.addCell(c);
        return t;
    }

    /* ================= CANHOTO ================= */
    private static PdfPTable criarCanhoto(Dados_Objetos_NFe nota) {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);

        PdfPCell rec = new PdfPCell(new Phrase(
                "RECEBEMOS DE " + EMPRESA
                + " OS PRODUTOS / SERVICOS CONSTANTES DA NOTA FISCAL INDICADA AO LADO.",
                F6B));
        rec.setPadding(2);
        rec.setBorderWidth(0.4f);
        rec.setBorderColor(LINHA);
        t.addCell(rec);

        PdfPTable baixo = new PdfPTable(new float[]{3f, 4f, 3f});
        baixo.setWidthPercentage(100);

        PdfPCell c1 = new PdfPCell(new Phrase("DATA DE RECEBIMENTO", F5));
        c1.setPadding(2); c1.setMinimumHeight(20);
        c1.setBorderWidth(0.4f); c1.setBorderColor(LINHA);
        baixo.addCell(c1);

        PdfPCell c2 = new PdfPCell(new Phrase("IDENTIFICACAO E ASSINATURA DO RECEBEDOR", F5));
        c2.setPadding(2); c2.setMinimumHeight(20);
        c2.setBorderWidth(0.4f); c2.setBorderColor(LINHA);
        baixo.addCell(c2);

        PdfPCell c3 = new PdfPCell(new Phrase(
                "NF-e  Nº " + String.format("%09d", nota.numero)
                + "   SERIE " + nota.serie, F5B));
        c3.setPadding(2); c3.setMinimumHeight(20);
        c3.setBorderWidth(0.4f); c3.setBorderColor(LINHA);
        c3.setHorizontalAlignment(Element.ALIGN_CENTER);
        c3.setVerticalAlignment(Element.ALIGN_MIDDLE);
        baixo.addCell(c3);

        PdfPCell cb = new PdfPCell(baixo);
        cb.setPadding(0);
        cb.setBorderWidth(0.4f);
        cb.setBorderColor(LINHA);
        t.addCell(cb);
        return t;
    }

    /* ================= CABEÇALHO ================= */
    private static PdfPTable criarCabecalho(Dados_Objetos_NFe nota, String chave) throws Exception {
        PdfPTable t = new PdfPTable(new float[]{1.4f, 3.2f, 1.0f});
        t.setWidthPercentage(100);

        /* -------- coluna 1: emitente -------- */
        PdfPTable emit = new PdfPTable(1);
        emit.setWidthPercentage(100);
        emit.addCell(celulaLabel("IDENTIFICACAO DO EMITENTE"));

        PdfPCell logo = new PdfPCell(new Phrase(" ", F5));
        logo.setMinimumHeight(30);
        logo.setBorder(Rectangle.NO_BORDER);
        emit.addCell(logo);

        emit.addCell(celulaTexto(EMPRESA, F7B, Element.ALIGN_CENTER));
        emit.addCell(celulaTexto(END_EMP + " - " + BAIRRO_EMP, F6, Element.ALIGN_CENTER));
        emit.addCell(celulaTexto(CID_EMP + " - " + UF_EMP + " - CEP: " + CEP_EMP, F6, Element.ALIGN_CENTER));
        emit.addCell(celulaTexto("FONE: " + FONE_EMP, F6, Element.ALIGN_CENTER));
        emit.addCell(celulaTexto("CNPJ: " + CNPJ_EMP, F6, Element.ALIGN_CENTER));
        emit.addCell(celulaTexto("INSCRICAO ESTADUAL: " + IE_EMP, F6, Element.ALIGN_CENTER));

        PdfPCell cEmit = new PdfPCell(emit);
        cEmit.setPadding(2);
        cEmit.setBorderWidth(0.4f);
        cEmit.setBorderColor(LINHA);
        t.addCell(cEmit);

        /* -------- coluna 2: título + barcode + chave -------- */
        PdfPTable danfe = new PdfPTable(1);
        danfe.setWidthPercentage(100);

        danfe.addCell(celulaTexto("DANFE", F12B, Element.ALIGN_CENTER));
        danfe.addCell(celulaTexto(
                "DOCUMENTO AUXILIAR DA NOTA FISCAL ELETRONICA",
                F6, Element.ALIGN_CENTER));

        String tipoStr = "ENTRADA".equalsIgnoreCase(nota.tipo)
                ? "0 - ENTRADA [ X ]    1 - SAIDA [   ]"
                : "0 - ENTRADA [   ]    1 - SAIDA [ X ]";
        danfe.addCell(celulaTexto(tipoStr, F6, Element.ALIGN_CENTER));

        Barcode128 bc = new Barcode128();
        bc.setCode(chave);
        bc.setBarHeight(28);
        bc.setX(0.85f);
        bc.setFont(null);
        java.awt.Image awtImg = bc.createAwtImage(Color.BLACK, Color.WHITE);
        Image imgBar = Image.getInstance(awtImg, null);
        imgBar.scaleToFit(200, 30);

        PdfPCell celBar = new PdfPCell(imgBar, false);
        celBar.setBorder(Rectangle.NO_BORDER);
        celBar.setHorizontalAlignment(Element.ALIGN_CENTER);
        celBar.setPadding(2);
        danfe.addCell(celBar);

        danfe.addCell(celulaTexto("CHAVE DE ACESSO", F5B, Element.ALIGN_CENTER));
        danfe.addCell(celulaTexto(formatarChave(chave), F6B, Element.ALIGN_CENTER));
        danfe.addCell(celulaTexto(
                "Consulta de autenticidade no portal nacional da NF-e "
                + "www.nfe.fazenda.gov.br/portal",
                F5, Element.ALIGN_CENTER));

        PdfPCell cDanfe = new PdfPCell(danfe);
        cDanfe.setPadding(2);
        cDanfe.setBorderWidth(0.4f);
        cDanfe.setBorderColor(LINHA);
        t.addCell(cDanfe);

        /* -------- coluna 3: nº / série / modelo / folha -------- */
        PdfPTable dir = new PdfPTable(1);
        dir.setWidthPercentage(100);
        dir.addCell(campo("Nº",     String.format("%09d", nota.numero)));
        dir.addCell(campo("SERIE",  nota.serie));
        dir.addCell(campo("MODELO", nota.modelo));
        dir.addCell(campo("FOLHA",  "1/1"));

        PdfPCell cDir = new PdfPCell(dir);
        cDir.setPadding(0);
        cDir.setBorderWidth(0.4f);
        cDir.setBorderColor(LINHA);
        t.addCell(cDir);

        return t;
    }

    /* ================= IE / CNPJ ================= */
    private static PdfPTable criarLinhaIE_CNPJ() {
        PdfPTable t = new PdfPTable(new float[]{2f, 2f, 2f});
        t.setWidthPercentage(100);
        t.addCell(campo("INSCRICAO ESTADUAL", IE_EMP));
        t.addCell(campo("INSCR. ESTADUAL DO SUBST. TRIBUTARIO", ""));
        t.addCell(campo("CNPJ", CNPJ_EMP));
        return t;
    }

    /* ================= NATUREZA / PROTOCOLO ================= */
    private static PdfPTable criarNaturezaProtocolo(Dados_Objetos_NFe n) {
        PdfPTable t = new PdfPTable(new float[]{3f, 3f});
        t.setWidthPercentage(100);

        String nat = n.naturezaOperacao != null
                ? n.naturezaOperacao
                : ("ENTRADA".equalsIgnoreCase(n.tipo)
                    ? "ENTRADA DEMONSTRATIVA DE MERCADORIA"
                    : "VENDA DEMONSTRATIVA DE MERCADORIA");

        String proto = (n.protocolo != null ? n.protocolo : "000000000000000")
                + " - "
                + (n.dataProtocolo != null
                    ? n.dataProtocolo.format(FMT_DATA_HORA)
                    : LocalDate.now().format(FMT_DATA) + " "
                      + LocalTime.now().format(FMT_HORA));

        t.addCell(campo("NATUREZA DA OPERACAO", nat));
        t.addCell(campo("PROTOCOLO DE AUTORIZACAO DE USO", proto));
        return t;
    }

    /* ================= DESTINATÁRIO ================= */
    private static PdfPTable criarDestinatario(Dados_Objetos_NFe n) throws DocumentException {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.addCell(tituloSecao("DESTINATARIO / REMETENTE"));

        PdfPTable corpo = new PdfPTable(new float[]{4f, 2f, 2f});
        corpo.setWidthPercentage(100);
        corpo.addCell(campo("NOME / RAZAO SOCIAL", vazio(n.clienteNome)));
        corpo.addCell(campo("CNPJ / CPF",        vazio(n.clienteCpfCnpj)));
        corpo.addCell(campo("DATA DE EMISSAO",   n.dataEmissao.format(FMT_DATA)));
        
        corpo.addCell(campo("ENDERECO",   vazio(n.endereco) ));
        corpo.addCell(campo("BAIRRO",     vazio(n.clienteBairro)         ));
        corpo.addCell(campo("CEP",        vazio(n.cliente_cep)));

        corpo.addCell(campo("MUNICIPIO",  vazio(n.clienteCidade)));
        corpo.addCell(campo("UF",         "SC"));
        corpo.addCell(campo("TELEFONE",   vazio(n.clienteTelefone)));

        corpo.addCell(campo("INSCRICAO ESTADUAL", vazio(n.clienteIe)));
        corpo.addCell(campo("E-MAIL",             vazio(n.clienteEmail)));
        corpo.addCell(campo("DATA DE SAIDA",
                (n.dataSaida != null ? n.dataSaida.format(FMT_DATA)
                                     : n.dataEmissao.format(FMT_DATA))
                + "  " + n.horaSaida.format(FMT_HORA)));

        t.addCell(celulaTabela(corpo));
        return t;
    }

    /* ================= CÁLCULO DO IMPOSTO ================= */
    private static PdfPTable criarCalculoImposto(Dados_Objetos_NFe n) throws DocumentException {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.addCell(tituloSecao("CALCULO DO IMPOSTO"));

        PdfPTable corpo = new PdfPTable(new float[]{2f, 2f, 2f, 2f, 2f});
        corpo.setWidthPercentage(100);

        corpo.addCell(campo("BASE DE CALCULO DO ICMS",       MOEDA.format(n.baseIcms)));
        corpo.addCell(campo("VALOR DO ICMS",                 MOEDA.format(n.valorIcms)));
        corpo.addCell(campo("BASE DE CALCULO ICMS ST",       MOEDA.format(n.baseIcmsSt)));
        corpo.addCell(campo("VALOR DO ICMS SUBSTITUICAO",    MOEDA.format(n.valorIcmsSt)));
        corpo.addCell(campo("VALOR TOTAL DOS PRODUTOS",      MOEDA.format(n.getTotalProdutos())));

        corpo.addCell(campo("VALOR DO FRETE",     MOEDA.format(n.valorFrete)));
        corpo.addCell(campo("VALOR DO SEGURO",    MOEDA.format(n.valorSeguro)));
        corpo.addCell(campo("DESCONTO",           MOEDA.format(n.valorDesconto)));
        corpo.addCell(campo("OUTRAS DESPESAS",    MOEDA.format(n.valorOutrasDespesas)));
        corpo.addCell(campo("VALOR TOTAL DO IPI", MOEDA.format(n.valorIpi)));

        t.addCell(celulaTabela(corpo));

        double total = n.valorTotalNota > 0
                ? n.valorTotalNota
                : n.getTotalProdutos()
                  + n.valorFrete + n.valorSeguro + n.valorOutrasDespesas
                  + n.valorIpi - n.valorDesconto;

        PdfPCell c = new PdfPCell(new Phrase(
                "VALOR TOTAL DA NOTA: " + MOEDA.format(total), F9B));
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setPadding(4);
        c.setBorderWidth(0.4f);
        c.setBorderColor(LINHA);
        c.setBackgroundColor(ROTULO);
        t.addCell(c);
        return t;
    }

    /* ================= TRANSPORTADOR ================= */
    private static PdfPTable criarTransportador(Dados_Objetos_NFe n) throws DocumentException {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.addCell(tituloSecao("TRANSPORTADOR / VOLUMES TRANSPORTADOS"));

        PdfPTable linha1 = new PdfPTable(new float[]{4f, 2f, 1.5f, 2f});
        linha1.setWidthPercentage(100);
        linha1.addCell(campo("RAZAO SOCIAL",      vazio(n.transpNome)));
        linha1.addCell(campo("FRETE POR CONTA",   vazio(n.freteConta)));
        linha1.addCell(campo("PLACA DO VEICULO",  vazio(n.transpPlaca)));
        linha1.addCell(campo("CNPJ / CPF",        vazio(n.transpCpfCnpj)));

        PdfPTable linha2 = new PdfPTable(new float[]{4f, 3f, 1f, 2f});
        linha2.setWidthPercentage(100);
        linha2.addCell(campo("ENDERECO",  vazio(n.transpEndereco)));
        linha2.addCell(campo("MUNICIPIO", vazio(n.transpCidade)));
        linha2.addCell(campo("UF",        vazio(n.transpUf)));
        linha2.addCell(campo("INSCRICAO ESTADUAL", vazio(n.transpIe)));

        PdfPTable linha3 = new PdfPTable(new float[]{1.5f, 2f, 2f, 2f});
        linha3.setWidthPercentage(100);
        linha3.addCell(campo("QUANTIDADE", n.volumeQtd > 0 ? String.valueOf(n.volumeQtd) : ""));
        linha3.addCell(campo("ESPECIE",    vazio(n.volumeEspecie)));
        linha3.addCell(campo("PESO BRUTO",   n.volumePesoBruto > 0 ? numero(n.volumePesoBruto, 3) : ""));
        linha3.addCell(campo("PESO LIQUIDO", n.volumePesoLiq   > 0 ? numero(n.volumePesoLiq, 3)   : ""));

        t.addCell(celulaTabela(linha1));
        t.addCell(celulaTabela(linha2));
        t.addCell(celulaTabela(linha3));
        return t;
    }

    /* ================= PRODUTOS ================= */
    private static PdfPTable criarProdutos(Dados_Objetos_NFe nota) throws DocumentException {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.addCell(tituloSecao("DADOS DO PRODUTO / SERVICO"));

        PdfPTable tab = new PdfPTable(new float[]{
            0.8f, 3.0f, 1.4f, 1.0f, 0.6f, 0.7f, 0.5f, 0.7f, 1.0f, 1.0f, 0.9f, 0.8f});
        tab.setWidthPercentage(100);
        tab.setHeaderRows(1);

        String[] cols = {
            "CODIGO", "DESCRICAO", "CATEGORIA", "NCM/SH", "CST", "CFOP",
            "UNID.", "QTD.", "V. UNITARIO", "V. TOTAL", "V. ICMS", "V. IPI"
        };
        for (String c : cols) tab.addCell(cabecalhoColuna(c));

        int seq = 0;
        for (Dados_Objetos_NFe.ItemNota p : nota.itens) {
            seq++;
            tab.addCell(celulaCentro(vazio(p.codigo)));
            tab.addCell(celulaEsq(vazio(p.descricao)));
            tab.addCell(celulaCentro(vazio(p.categoria)));
            tab.addCell(celulaCentro(vazio(p.ncm)));
            tab.addCell(celulaCentro(vazio(p.cst)));
            tab.addCell(celulaCentro(vazio(p.cfop)));
            tab.addCell(celulaCentro(vazio(p.unidade)));
            tab.addCell(celulaDir(numero(p.quantidade, 2)));
            tab.addCell(celulaDir(MOEDA.format(p.valorUnitario)));
            tab.addCell(celulaDir(MOEDA.format(p.getValorTotal())));
            tab.addCell(celulaDir(MOEDA.format(p.valorIcms)));
            tab.addCell(celulaDir(MOEDA.format(p.valorIpi)));
        }

        t.addCell(celulaTabela(tab));

        PdfPCell tot = new PdfPCell(new Phrase(
                "TOTAL DOS PRODUTOS: " + MOEDA.format(nota.getTotalProdutos()), F8B));
        tot.setHorizontalAlignment(Element.ALIGN_RIGHT);
        tot.setPadding(3);
        tot.setBorderWidth(0.4f);
        tot.setBorderColor(LINHA);
        t.addCell(tot);
        return t;
    }

    /* ================= PAGAMENTO ================= */
    private static PdfPTable criarPagamento(Dados_Objetos_NFe n) throws DocumentException {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.addCell(tituloSecao("DADOS DO PAGAMENTO"));

        PdfPTable corpo = new PdfPTable(new float[]{3f, 2f, 2f});
        corpo.setWidthPercentage(100);
        corpo.addCell(campo("FORMA DE PAGAMENTO",  vazio(n.formaPagamento)));
        corpo.addCell(campo("DATA DE VENCIMENTO",
                n.dataVencimento == null ? "" : n.dataVencimento.format(FMT_DATA)));
        corpo.addCell(campo("VALOR PAGO",
                n.valorPago > 0 ? MOEDA.format(n.valorPago) : ""));

        t.addCell(celulaTabela(corpo));
        return t;
    }

    /* ================= DADOS ADICIONAIS ================= */
    private static PdfPTable criarDadosAdicionais(Dados_Objetos_NFe n) throws DocumentException {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.addCell(tituloSecao("DADOS ADICIONAIS"));

        PdfPTable corpo = new PdfPTable(new float[]{3f, 2f});
        corpo.setWidthPercentage(100);

        PdfPTable esq = new PdfPTable(1);
        esq.addCell(celulaLabel("OBSERVACOES / INFORMACOES COMPLEMENTARES"));

        String obs = (n.observacoes == null || n.observacoes.trim().isEmpty())
                ? "Documento elaborado para atividade academica do Mundo SENAI. "
                  + "Dados ficticios - NAO possui validade fiscal."
                : n.observacoes;

        PdfPCell c1 = new PdfPCell(new Phrase(obs, F6));
        c1.setPadding(4);
        c1.setMinimumHeight(60);
        c1.setBorder(Rectangle.NO_BORDER);
        esq.addCell(c1);

        PdfPTable dir = new PdfPTable(1);
        dir.addCell(celulaLabel("RESERVADO AO FISCO"));
        PdfPCell c2 = new PdfPCell(new Phrase(" ", F6));
        c2.setPadding(4);
        c2.setMinimumHeight(60);
        c2.setBorder(Rectangle.NO_BORDER);
        dir.addCell(c2);

        corpo.addCell(celulaTabela(esq));
        corpo.addCell(celulaTabela(dir));
        t.addCell(celulaTabela(corpo));

        PdfPCell cf = new PdfPCell(new Phrase(
                "DOCUMENTO DE TESTE - GERADO PELO SISTEMA - SEM VALOR FISCAL", F6B));
        cf.setHorizontalAlignment(Element.ALIGN_CENTER);
        cf.setPadding(3);
        cf.setBorder(Rectangle.NO_BORDER);
        t.addCell(cf);
        return t;
    }

    /* ================= HELPERS ================= */
    private static String vazio(String s) { return s == null ? "" : s; }

    private static PdfPCell tituloSecao(String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, F6B));
        c.setBackgroundColor(ROTULO);
        c.setPadding(2);
        c.setPaddingLeft(4);
        c.setBorderWidth(0.4f);
        c.setBorderColor(LINHA);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        return c;
    }

    private static PdfPCell celulaLabel(String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, F5));
        c.setBackgroundColor(ROTULO);
        c.setPadding(1);
        c.setPaddingLeft(3);
        c.setBorder(Rectangle.NO_BORDER);
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        return c;
    }

    private static PdfPCell celulaTexto(String texto, Font fonte, int align) {
        PdfPCell c = new PdfPCell(new Phrase(texto, fonte));
        c.setPadding(1);
        c.setPaddingLeft(3);
        c.setBorder(Rectangle.NO_BORDER);
        c.setHorizontalAlignment(align);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        return c;
    }

    private static PdfPCell campo(String label, String valor) {
        PdfPTable t = new PdfPTable(1);
        t.setWidthPercentage(100);
        t.addCell(celulaLabel(label));

        PdfPCell vc = new PdfPCell(new Phrase(valor == null ? "" : valor, F7));
        vc.setBorder(Rectangle.NO_BORDER);
        vc.setPadding(2);
        vc.setPaddingLeft(3);
        vc.setMinimumHeight(12);
        vc.setVerticalAlignment(Element.ALIGN_MIDDLE);
        t.addCell(vc);

        PdfPCell c = new PdfPCell(t);
        c.setPadding(0);
        c.setBorderWidth(0.4f);
        c.setBorderColor(LINHA);
        return c;
    }

    private static PdfPCell celulaTabela(PdfPTable tabela) {
        PdfPCell c = new PdfPCell(tabela);
        c.setPadding(0);
        c.setBorder(Rectangle.NO_BORDER);
        return c;
    }

    private static PdfPCell cabecalhoColuna(String texto) {
        PdfPCell c = new PdfPCell(new Phrase(texto, F5B));
        c.setBackgroundColor(ROTULO);
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPadding(2);
        c.setBorderWidth(0.4f);
        c.setBorderColor(LINHA);
        return c;
    }

    private static PdfPCell celulaCentro(String txt) {
        PdfPCell c = new PdfPCell(new Phrase(txt == null ? "" : txt, F6));
        c.setHorizontalAlignment(Element.ALIGN_CENTER);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPadding(2);
        c.setBorderWidth(0.4f);
        c.setBorderColor(LINHA);
        return c;
    }

    private static PdfPCell celulaEsq(String txt) {
        PdfPCell c = new PdfPCell(new Phrase(txt == null ? "" : txt, F6));
        c.setHorizontalAlignment(Element.ALIGN_LEFT);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPadding(2);
        c.setPaddingLeft(3);
        c.setBorderWidth(0.4f);
        c.setBorderColor(LINHA);
        return c;
    }

    private static PdfPCell celulaDir(String txt) {
        PdfPCell c = new PdfPCell(new Phrase(txt == null ? "" : txt, F6));
        c.setHorizontalAlignment(Element.ALIGN_RIGHT);
        c.setVerticalAlignment(Element.ALIGN_MIDDLE);
        c.setPadding(2);
        c.setPaddingRight(3);
        c.setBorderWidth(0.4f);
        c.setBorderColor(LINHA);
        return c;
    }

    /* ================= MARCA D'ÁGUA ================= */
    private static class MarcaDagua extends PdfPageEventHelper {
        @Override
        public void onEndPage(PdfWriter writer, Document doc) {
            PdfContentByte canvas = writer.getDirectContentUnder();
            PdfGState gs = new PdfGState();
            gs.setFillOpacity(0.10f);

            canvas.saveState();
            canvas.setGState(gs);

            Phrase marca = new Phrase("SEM VALOR FISCAL",
                    new Font(Font.HELVETICA, 40, Font.BOLD,
                             new Color(140, 140, 140)));

            ColumnText.showTextAligned(
                    canvas,
                    Element.ALIGN_CENTER,
                    marca,
                    (doc.left() + doc.right()) / 2,
                    (doc.top() + doc.bottom()) / 2,
                    45);

            canvas.restoreState();
        }
    }
}