/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Ordem_Serviço.Classes;

/**
 *
 * @author pichau
 */
public class Produtos {

    private String Codigo_Produto;
    private String Nome_Produto;
    private String Qtd_Produto;
    private String Val_Unit_Produto;
    private String Val_Total_Produto;

    public Produtos() {
    }

    public Produtos(String Codigo_Produto, String Nome_Produto, String Qtd_Produto, String Val_Unit_Produto, String Val_Total_Produto) {
        this.Codigo_Produto = Codigo_Produto;
        this.Nome_Produto = Nome_Produto;
        this.Qtd_Produto = Qtd_Produto;
        this.Val_Unit_Produto = Val_Unit_Produto;
        this.Val_Total_Produto = Val_Total_Produto;
    }
    
    
    /**
     * Mostra no console os dados deste objeto Produtos.
     */
    public void imprimirNoConsole() {
        System.out.println(this);
    }

    

    public String getCodigo_Produto() {
        return Codigo_Produto;
    }

    public String getNome_Produto() {
        return Nome_Produto;
    }

    public String getQtd_Produto() {
        return Qtd_Produto;
    }

    public String getVal_Unit_Produto() {
        return Val_Unit_Produto;
    }

    public String getVal_Total_Produto() {
        return Val_Total_Produto;
    }

    public void setCodigo_Produto(String Codigo_Produto) {
        this.Codigo_Produto = Codigo_Produto;
    }

    public void setNome_Produto(String Nome_Produto) {
        this.Nome_Produto = Nome_Produto;
    }

    public void setQtd_Produto(String Qtd_Produto) {
        this.Qtd_Produto = Qtd_Produto;
    }

    public void setVal_Unit_Produto(String Val_Unit_Produto) {
        this.Val_Unit_Produto = Val_Unit_Produto;
    }

    public void setVal_Total_Produto(String Val_Total_Produto) {
        this.Val_Total_Produto = Val_Total_Produto;
    }
    
}
