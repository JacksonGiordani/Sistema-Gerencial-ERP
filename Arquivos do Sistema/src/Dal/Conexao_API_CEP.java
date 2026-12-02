package Dal;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Conexao_API_CEP {

    private static final HttpClient CLIENTE
            = HttpClient.newBuilder()
                    .connectTimeout(Duration.ofSeconds(10))
                    .build();

    public static String consultarCEP(String cep)
            throws IOException, InterruptedException {

        // Remove caracteres que não são números
        cep = cep.replaceAll("\\D", "");

        // Verifica se o CEP possui 8 dígitos
        if (!cep.matches("\\d{8}")) {
            throw new IllegalArgumentException(
                    "Digite um CEP com 8 números."
            );
        }

        // Endereço da API ViaCEP
        String url = "https://viacep.com.br/ws/"
                + cep + "/json/";

        // Monta a requisição HTTP
        HttpRequest requisicao = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        // Envia a requisição e recebe a resposta
        HttpResponse<String> resposta = CLIENTE.send(
                requisicao,
                HttpResponse.BodyHandlers.ofString()
        );

        // Verifica o código de resposta HTTP
        if (resposta.statusCode() != 200) {
            throw new IOException(
                    "Erro na consulta. Código HTTP: "
                    + resposta.statusCode()
            );
        }

        String json = resposta.body();

        // Verifica se o CEP não foi encontrado
        if (Pattern.compile(
                "\"erro\"\\s*:\\s*\"?true\"?"
        ).matcher(json).find()) {

            throw new IllegalArgumentException(
                    "CEP não encontrado."
            );
        }

        return json;
    }

    // Obtém um campo específico da resposta JSON
    public static String obterCampo(
            String json, String campo) {

        String expressao = "\"" + Pattern.quote(campo)
                + "\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"";

        Matcher matcher = Pattern.compile(expressao)
                .matcher(json);

        if (matcher.find()) {
            return matcher.group(1)
                    .replace("\\\"", "\"")
                    .replace("\\\\", "\\")
                    .replace("\\n", "\n")
                    .replace("\\r", "\r");
        }

        return "";
    }
}
