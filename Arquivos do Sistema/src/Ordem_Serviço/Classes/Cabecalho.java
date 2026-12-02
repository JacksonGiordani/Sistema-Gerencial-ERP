/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Ordem_Serviço.Classes;

public class Cabecalho {
    
    
    //CABEÇALHO
    private String Codigo;
    private String Serie;
    private String DataEmissao;
    private String Tipo;
    private String CpfCnpj_Cliente;
    private String Nome_Cliente;
    private String Telefone_Cliente;
    private String Email_Cliente;
    private String CpfCnpj_Fornecedor;
    private String Nome_Fornecedor;
    private String Telefone_Fornecedor;
    private String Email_Fornecedor;
    private String FormaPagamento;
    private String DataVencimento;
    private String Observacoes;
        
    public Cabecalho() {
    }
    
    
    public Cabecalho(String Codigo, String Serie, String DataEmissao,
            String Tipo, String CpfCnpj_Cliente, String Nome_Cliente,
            String Telefone_Cliente, String Email_Cliente,
            String CpfCnpj_Fornecedor, String Nome_Fornecedor,
            String Email_Fornecedor, String Telefone_Fornecedor, String FormaPagamento, String DataVencimento,
            String Observacoes) {

        this.Codigo = Codigo;
        this.Serie = Serie;
        this.DataEmissao = DataEmissao;
        this.Tipo = Tipo;
        this.CpfCnpj_Cliente = CpfCnpj_Cliente;
        this.Nome_Cliente = Nome_Cliente;
        this.Telefone_Cliente = Telefone_Cliente;
        this.Email_Cliente = Email_Cliente;
        this.CpfCnpj_Fornecedor = CpfCnpj_Fornecedor;
        this.Nome_Fornecedor = Nome_Fornecedor;
        this.Telefone_Fornecedor = Telefone_Fornecedor;
        this.Email_Fornecedor = Email_Fornecedor;
        this.FormaPagamento = FormaPagamento;
        this.DataVencimento = DataVencimento;
        this.Observacoes = Observacoes;
    }
    
    
    //Mostra no Console tudo que está puxando (Usar isso antes do Banco de Dados né)
    
    /*
    public void imprimirNoConsole() {

    System.out.println("==================================");
    System.out.println("       ORDEM DE SERVIÇO");
    System.out.println("==================================");

    System.out.println("Código: " + getCodigo());
    System.out.println("Série: " + getSerie());
    System.out.println("Data de Emissão: " + getDataEmissao());
    System.out.println("Tipo: " + getTipo());

    System.out.println("\n----------- CLIENTE -----------");
    System.out.println("CPF/CNPJ: " + getCpfCnpj_Cliente());
    System.out.println("Nome: " + getNome_Cliente());
    System.out.println("Telefone: " + getTelefone_Cliente());
    System.out.println("E-mail: " + getEmail_Cliente());

    System.out.println("\n---------- FORNECEDOR ----------");
    System.out.println("CPF/CNPJ: " + getCpfCnpj_Fornecedor());
    System.out.println("Nome: " + getNome_Fornecedor());
    System.out.println("Telefone: " + getTelefone_Fornecedor());
    System.out.println("E-mail: " + getEmail_Fornecedor());

    System.out.println("\n------------ OUTROS ------------");
    System.out.println("Forma de Pagamento: " + getFormaPagamento());
    System.out.println("Data de Vencimento: " + getDataVencimento());
    System.out.println("Observações: " + getObservacoes());

    System.out.println("==================================");
}
    */
    
    
    public String getCodigo() {
        return Codigo;
    }

    public void setCodigo(String Codigo) {
        this.Codigo = Codigo;
    }

    public String getSerie() {
        return Serie;
    }

    public void setSerie(String Serie) {
        this.Serie = Serie;
    }

    public String getDataEmissao() {
        return DataEmissao;
    }

    public void setDataEmissao(String DataEmissao) {
        this.DataEmissao = DataEmissao;
    }

    public String getTipo() {
        return Tipo;
    }

    public void setTipo(String Tipo) {
        this.Tipo = Tipo;
    }

    public String getCpfCnpj_Cliente() {
        return CpfCnpj_Cliente;
    }

    public void setCpfCnpj_Cliente(String valor) {
        this.CpfCnpj_Cliente = valor;
    }

    public String getNome_Cliente() {
        return Nome_Cliente;
    }

    public void setNome_Cliente(String valor) {
        this.Nome_Cliente = valor;
    }

    public String getTelefone_Cliente() {
        return Telefone_Cliente;
    }

    public void setTelefone_Cliente(String valor) {
        this.Telefone_Cliente = valor;
    }

    public String getEmail_Cliente() {
        return Email_Cliente;
    }

    public void setEmail_Cliente(String valor) {
        this.Email_Cliente = valor;
    }

    public String getCpfCnpj_Fornecedor() {
        return CpfCnpj_Fornecedor;
    }

    public void setCpfCnpj_Fornecedor(String valor) {
        this.CpfCnpj_Fornecedor = valor;
    }

    public String getNome_Fornecedor() {
        return Nome_Fornecedor;
    }

    public void setNome_Fornecedor(String valor) {
        this.Nome_Fornecedor = valor;
    }

    public String getEmail_Fornecedor() {
        return Email_Fornecedor;
    }

    public void setEmail_Fornecedor(String valor) {
        this.Email_Fornecedor = valor;
    }

    public String getTelefone_Fornecedor() {
        return Telefone_Fornecedor;
    }

    public void setTelefone_Fornecedor(String Telefone_Fornecedor) {
        this.Telefone_Fornecedor = Telefone_Fornecedor;
    }

    public String getFormaPagamento() {
        return FormaPagamento;
    }

    public void setFormaPagamento(String FormaPagamento) {
        this.FormaPagamento = FormaPagamento;
    }

    public String getDataVencimento() {
        return DataVencimento;
    }

    public void setDataVencimento(String DataVencimento) {
        this.DataVencimento = DataVencimento;
    }

    public String getObservacoes() {
        return Observacoes;
    }

    public void setObservacoes(String Observacoes) {
        this.Observacoes = Observacoes;
    }
}
