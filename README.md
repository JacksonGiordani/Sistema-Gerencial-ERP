
# Sistema de Gestão Empresarial

Aplicação desktop em Java para controle de cadastros, entradas e saídas fiscais e ordens de serviço, com banco de dados MySQL e geração de documentos em PDF.

O projeto foi desenvolvido como uma atividade avaliativa dentro do curso Técnico de Desenvolvimento de Sistemas no SENAI. Os documentos fiscais emitidos são **fictícios e sem valor fiscal**: a DANFE gerada pelo sistema serve apenas para demonstrar o fluxo de uma nota fiscal de ponta a ponta.

---

## Sobre o projeto

A ideia foi reunir em um único sistema as rotinas básicas de uma pequena empresa: cadastrar clientes, fornecedores, produtos, serviços e usuários; registrar notas de entrada e de saída; abrir ordens de serviço e imprimir os documentos resultantes. Toda a interface foi construída com Java Swing, usando o editor visual do NetBeans, e os dados ficam em um banco MySQL.

## Funcionalidades

**Acesso**
- Tela de login com validação de usuário e senha no banco de dados.
- Indicador visual de conexão com o banco (conectado ou desconectado).
- Cadastro de usuários com níveis de acesso: ADM, Dono, Financeiro, Emissor de CT-e, Emissão de Notas e Cadastros e Relatórios.

**Cadastros**
- Pessoas, reunindo clientes e fornecedores no mesmo cadastro (campo que diferencia um do outro).
- Preenchimento automático de endereço a partir do CEP, consultando a API pública ViaCEP.
- Produtos e serviços, com vínculo opcional a um fornecedor.
- Usuários, com busca por nome.

**Entradas**
- Lançamento de NF-e e NFS-e de entrada.

**Saídas**
- Emissão de NF-e e NFS-e de saída, com itens, totais, transportador, pagamento e observações.
- Ordem de Serviço em etapas: cabeçalho, serviços, produtos e objetos. A gravação é feita em uma única transação, então a OS só é salva se todas as partes forem gravadas com sucesso.
- Geração de PDF da DANFE (modelo 55) e da Ordem de Serviço, com opção de imprimir logo após salvar.

## Tecnologias

| Item | Detalhe |
|---|---|
| Linguagem | Java 11 ou superior (testado com a versão que acompanha o NetBeans mais recente) |
| Interface | Java Swing, formulários do NetBeans (`.form`) e look and feel Nimbus |
| Banco de dados | MySQL, acessado via JDBC |
| PDF | OpenPDF (pacote `com.lowagie.text`) |
| CEP | API ViaCEP, usando `java.net.http.HttpClient`, sem bibliotecas extras |
| Layout | `AbsoluteLayout` do NetBeans (`org.netbeans.lib.awtextra`) |

## Estrutura do repositório

```
.
├── Arquivos do Sistema/
│   ├── Telas/                  telas Swing (.java e .form)
│   ├── Dal/                    conexão, acesso a dados, DTOs e geradores de PDF
│   ├── Ordem_Serviço/Classes/  modelo da Ordem de Serviço
│   └── Imagens/                ícones, logotipo e imagem de fundo
├── Bibliotecas a serem Importadas/
│   └── (.jar do OpenPDF, do conector MySQL e do AbsoluteLayout)
└── Banco_de_Dados.sql
```

Pontos de partida no código:

- `Telas/Tela_Login.java` é a classe de entrada da aplicação.
- `Dal/ModuloConexao.java` concentra os dados de conexão com o banco.
- `Dal/GeradorDANFE.java` e `Dal/OrdemServicoPDF.java` geram os PDFs.

## Banco de dados

O script `Banco_de_Dados.sql` cria o schema `mydb` e as tabelas abaixo.

| Tabela | Finalidade |
|---|---|
| `usuario` | Usuários do sistema e nível de acesso |
| `pessoas` | Clientes e fornecedores |
| `produtoservicos` | Produtos e serviços cadastrados |
| `nf` | Cabeçalho das notas fiscais (entrada e saída) |
| `nf_item` | Itens das notas fiscais |
| `nf_sequencia` | Controle do último número emitido por série e tipo |
| `ordemservico` | Cabeçalho das ordens de serviço |
| `servico_os`, `produtos_os`, `objetos_os` | Serviços, produtos e objetos de cada OS |

Há também a view `vw_nf_completa`. Os itens e as partes da OS são apagados em cascata quando a nota ou a ordem correspondente é removida.

## Como executar

**Pré-requisitos:** JDK 11 ou superior, MySQL 8 (ou compatível) e NetBeans.

1. **Crie o banco.** Execute o arquivo `Banco_de_Dados.sql` no MySQL (pelo Workbench ou pelo terminal: `mysql -u root -p < Banco_de_Dados.sql`). O script também cria o usuário inicial.

2. **Abra o projeto no NetBeans** a partir da pasta `Arquivos do Sistema`.

3. **Importe as bibliotecas.** Adicione ao projeto todos os `.jar` da pasta `Bibliotecas a serem Importadas`: OpenPDF, conector JDBC do MySQL e AbsoluteLayout. No NetBeans, clique com o botão direito em *Libraries*, depois *Add JAR/Folder*.

4. **Confira a conexão.** Em `Dal/ModuloConexao.java` estão os dados de acesso. Por padrão:
   ```
   jdbc:mysql://localhost:3306/mydb
   usuário: root
   senha: (vazia)
   ```
   Ajuste conforme o seu MySQL.

5. **Execute** a classe `Telas/Tela_Login.java`.

**Login inicial:** usuário `admin`, senha `admin`.

### Observações

- **Dados da empresa na DANFE:** o emitente (razão social, CNPJ, endereço) está fixo nas constantes do início de `GeradorDANFE.java`. Altere ali para usar os dados da sua empresa.
- **Consulta de CEP:** exige conexão com a internet.

## Próximos passos

O projeto ainda está em desenvolvimento. O que está planejado:

- Fazer os relatórios funcionarem, primeiro gerando-os em PDF e depois permitindo a impressão direta.
- Criar um botão de pesquisa para localizar módulos e informações dentro do sistema.
- Tornar o PDV funcional (hoje a tela apenas exibe o aviso "Em Desenvolvimento").
- Corrigir problemas no cadastro, remover bugs e melhorar o layout, que em alguns pontos está travado.
- Concluir as telas de Empresa e Configurações e ligar os indicadores do painel principal a dados reais.
- Aplicar os níveis de acesso, para que cada perfil enxergue apenas o que lhe cabe.

## Nota dos autores

<details>
<summary>Sobre este projeto e o que ainda pode melhorar</summary>

<br>

Esse foi o nosso primeiro projeto, então ele serve como base para os próximos. Ele funciona e faz o que a gente se propôs a fazer, mas foi construído enquanto a gente ainda estava aprendendo, e dá para perceber isso no código. Deixamos aqui o que a gente já sabe que dá para melhorar:

- **Organização de arquivos e pacotes.** Dá para separar melhor o que é tela, o que é banco de dados e o que é modelo. Tem também uma pasta com acento no nome, o que é melhor não ter.
- **Nomes de arquivos e classes.** Cada um foi nomeado de um jeito: uns com sublinhado, outros sem, uns em português, outros misturados. Falta padronizar.
- **Nomes de variáveis e métodos.** Alguns não seguem o padrão do Java e outros não deixam claro o que fazem só de olhar.
- **Programação orientada a objetos.** Tem bastante código de banco e regra de negócio dentro das próprias telas, e muita coisa que poderia ser reaproveitada. Separar melhor cada parte é o que mais precisa ser melhorado.

</details>

## Capturas de tela

<table>
  <tr>
    <td align="center"><img src="Imagens%20do%20README/Tela_Login.png" width="420" alt="Login"><br><sub><img width="1919" height="1077" alt="Tela_Login" src="https://github.com/user-attachments/assets/582b79a7-2420-4f58-b9b7-7b030ef4928c" /></sub></td>
    <td align="center"><img src="Imagens%20do%20README/Tela_Principal.png" width="420" alt="Tela principal"><br><sub>    </sub></td>
  </tr>
  <tr>
    <td align="center"><img src="Imagens%20do%20README/Tela_Cadastros.png" width="420" alt="Menu de Cadastros"><br><sub>Menu de Cadastros</sub></td>
    <td align="center"><img src="Imagens%20do%20README/Tela_Cadastro_Pessoas.png" width="420" alt="Cadastro de Pessoas, com busca de CEP"><br><sub>Cadastro de Pessoas, com busca de CEP</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="Imagens%20do%20README/Tela_Emissao_NFe_Saida.png" width="420" alt="Emissão de NF-e de saída"><br><sub>Emissão de NF-e de saída</sub></td>
    <td align="center"><img src="Imagens%20do%20README/Tela_Emissao_NFe_Entrada.png" width="420" alt="Emissão de NF-e de entrada"><br><sub>Emissão de NF-e de entrada</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="Imagens%20do%20README/Tela_Emissao_OS.png" width="420" alt="Emissão de Ordem de Serviço"><br><sub>Emissão de Ordem de Serviço</sub></td>
    <td align="center"><img src="Imagens%20do%20README/Tela_Consulta_OS.png" width="420" alt="Consulta de Ordens de Serviço"><br><sub>Consulta de Ordens de Serviço</sub></td>
  </tr>
</table>

<details>
<summary>Ver mais telas</summary>

<br>

<table>
  <tr>
    <td align="center"><img src="Imagens%20do%20README/Tela_Saidas.png" width="420" alt="Menu de Saídas"><br><sub>Menu de Saídas</sub></td>
    <td align="center"><img src="Imagens%20do%20README/Tela_Consulta_NFe_Entrada.png" width="420" alt="Consulta de NF-e de entrada"><br><sub>Consulta de NF-e de entrada</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="Imagens%20do%20README/Tela_Cadastro_Produtos.png" width="420" alt="Cadastro de Produtos e Serviços"><br><sub>Cadastro de Produtos e Serviços</sub></td>
    <td align="center"><img src="Imagens%20do%20README/Tela_Consulta_Cadastro_Produtos.png" width="420" alt="Consulta de Produtos e Serviços"><br><sub>Consulta de Produtos e Serviços</sub></td>
  </tr>
  <tr>
    <td align="center"><img src="Imagens%20do%20README/Tela_Consulta_Cadastro_Pessoas.png" width="420" alt="Consulta de Pessoas"><br><sub>Consulta de Pessoas</sub></td>
    <td align="center"><img src="Imagens%20do%20README/Tela_Consulta_Cadastro_Usuarios.png" width="420" alt="Consulta de Usuários"><br><sub>Consulta de Usuários</sub></td>
  </tr>
</table>

</details>

## Autores
JacksonGiordani   - <img width="1919" height="1077" alt="Tela_Login" src="https://github.com/user-attachments/assets/0d150ebd-5cf7-47fc-b059-9bc7cf252420" />

<!-- Nomes e links dos perfis do GitHub -->
