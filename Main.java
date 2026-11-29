import com.sun.net.httpserver.HttpServer;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class Main {

    public static void main(String[] args) throws Exception {

        String[] meses = {
            "Janeiro", "Fevereiro", "Março", "Abril",
            "Maio", "Junho", "Julho", "Agosto",
            "Setembro", "Outubro", "Novembro", "Dezembro"
        };

        HttpServer servidor = HttpServer.create(
            new InetSocketAddress("0.0.0.0", 8080), 0);

        servidor.createContext("/", troca -> {

            String html = """
                <html lang="pt-BR">
                <head>
                <meta charset="UTF-8">
                <title>Consumo de Energia</title>
                <style>
                body {
                    font-family: Arial;
                    background: #e8f1f5;
                    padding: 30px;
                }
                main {
                    background: white;
                    max-width: 500px;
                    margin: auto;
                    padding: 25px;
                    border-radius: 12px;
                }
                input {
                    width: 95%;
                    padding: 8px;
                    margin: 5px 0 12px;
                }
                button {
                    background: #287a65;
                    color: white;
                    padding: 12px;
                    border: none;
                    border-radius: 6px;
                    cursor: pointer;
                }
                </style>
                </head>
                <body><main>
                <h1>Consumo de Energia</h1>
                <p>Consumo anual da máquina de lavar roupas</p>
                <form method="POST">
                <label>Nome do aluno:</label>
                <input name="nome" required>
                """;

            for (int i = 0; i < 12; i++) {
                html += "<label>" + meses[i] + " (kWh)</label>";
                html += "<input type='number' min='0' step='0.01' name='m"
                        + i + "' required>";
            }

            html += "<button type='submit'>Calcular consumo</button></form>";

            if (troca.getRequestMethod().equals("POST")) {

                String dados = new String(
                    troca.getRequestBody().readAllBytes(),
                    StandardCharsets.UTF_8);

                Map<String, String> valores = new HashMap<>();

                for (String item : dados.split("&")) {
                    String[] partes = item.split("=", 2);
                    valores.put(partes[0],
                        URLDecoder.decode(partes[1], StandardCharsets.UTF_8));
                }

                double total = 0;
                double maior = -1;
                double menor = Double.MAX_VALUE;

                String mesMaior = "";
                String mesMenor = "";

                for (int i = 0; i < 12; i++) {

                    double consumo = Double.parseDouble(
                        valores.get("m" + i));

                    total += consumo;

                    if (consumo > maior) {
                        maior = consumo;
                        mesMaior = meses[i];
                    }

                    if (consumo < menor) {
                        menor = consumo;
                        mesMenor = meses[i];
                    }
                }

                String nome = valores.get("nome")
                    .replace("&", "&amp;")
                    .replace("<", "&lt;")
                    .replace(">", "&gt;");

                html += "<h2>Resultado anual</h2>";
                html += "<p>Aluno: " + nome + "</p>";
                html += "<p>Consumo total: "
                    + String.format("%.2f", total) + " kWh</p>";
                html += "<p>Mês com maior consumo: " + mesMaior + "</p>";
                html += "<p>Mês com menor consumo: " + mesMenor + "</p>";
            }

            html += "</main></body></html>";

            byte[] resposta = html.getBytes(StandardCharsets.UTF_8);

            troca.getResponseHeaders().set(
                "Content-Type", "text/html; charset=UTF-8");

            troca.sendResponseHeaders(200, resposta.length);
            troca.getResponseBody().write(resposta);
            troca.close();
        });

        servidor.start();
        System.out.println("Sistema iniciado na porta 8080.");
    }
}