package Dal;

import java.io.File;
import javax.swing.JOptionPane;

/**
 * Informe o número da nota e a DANFE é gerada e aberta (PDF).
 *
 * Uso em código:   Imprimir_Teste.imprimir(15);
 * Uso direto:      execute o main e digite o número na janela
 *                  (ou passe o número como argumento).
 *
 * Fluxo: NotaDAO.buscarPorId -> GeradorDANFE.gerarPDF
 */
public class Imprimir_Teste {

    /**
     * Busca a nota no banco e gera/abre o PDF da DANFE.
     *
     * @param idNota número (id) da nota na tabela nf
     * @return o arquivo PDF gerado, ou null se deu erro
     */
    public static File imprimir(int idNota) {
        try {
            Dados_Objetos_NFe nota = Dados_Banco_Dados_NFe.buscarPorId(idNota);
            return GeradorDANFE.gerarPDF(nota);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null,
                    "Não foi possível imprimir a nota " + idNota + ":\n" + e.getMessage(),
                    "Erro", JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }

    public static void main(String[] args) {
        String entrada;

        if (args.length > 0) {
            entrada = args[0];
        } else {
            entrada = JOptionPane.showInputDialog(null,
                    "Digite o número da nota:", "Imprimir DANFE",
                    JOptionPane.QUESTION_MESSAGE);
        }

        if (entrada == null || entrada.trim().isEmpty()) return; // cancelou

        try {
            imprimir(Integer.parseInt(entrada.trim()));
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(null, "Digite apenas números.",
                    "Número inválido", JOptionPane.WARNING_MESSAGE);
        }
    }
}
