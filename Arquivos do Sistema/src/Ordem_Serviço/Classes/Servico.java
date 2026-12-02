/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Ordem_Serviço.Classes;

/**
 *
 * @author pichau
 */
public class Servico {

    private String Codigo_Servico;
    private String Nome_Servico;
    private String Qtd_Servico;
    private String Unidade_Servico; 
    private String Val_Unit_Servico;
    private String Val_Total_Servico;

    public Servico() {
    }

    public Servico(String Codigo_Servico, String Nome_Servico, String Qtd_Servico, String Val_Unit_Servico, String Val_Total_Servico) {
        this.Codigo_Servico = Codigo_Servico;
        this.Nome_Servico = Nome_Servico;
        this.Qtd_Servico = Qtd_Servico;
        this.Val_Unit_Servico = Val_Unit_Servico;
        this.Val_Total_Servico = Val_Total_Servico;
    }

    public Servico(String Codigo_Servico, String Nome_Servico, String Qtd_Servico, String Unidade_Servico, String Val_Unit_Servico, String Val_Total_Servico) {
        this(Codigo_Servico, Nome_Servico, Qtd_Servico, Val_Unit_Servico, Val_Total_Servico);
        this.Unidade_Servico = Unidade_Servico;
    }

    public String getUnidade_Servico() {
        return Unidade_Servico;
    }

    public void setUnidade_Servico(String Unidade_Servico) {
        this.Unidade_Servico = Unidade_Servico;
    }

    /**
     * Mostra no console os dados deste objeto Servicos.
     */
    public void imprimirNoConsole() {
        System.out.println(this);
    }

    public String getCodigo_Servico() {
        return Codigo_Servico;
    }

    public void setCodigo_Servico(String Codigo_Servico) {
        this.Codigo_Servico = Codigo_Servico;
    }

    public String getNome_Servico() {
        return Nome_Servico;
    }

    public void setNome_Servico(String Nome_Servico) {
        this.Nome_Servico = Nome_Servico;
    }

    public String getQtd_Servico() {
        return Qtd_Servico;
    }

    public void setQtd_Servico(String Qtd_Servico) {
        this.Qtd_Servico = Qtd_Servico;
    }

    public String getVal_Unit_Servico() {
        return Val_Unit_Servico;
    }

    public void setVal_Unit_Servico(String Val_Unit_Servico) {
        this.Val_Unit_Servico = Val_Unit_Servico;
    }

    public String getVal_Total_Servico() {
        return Val_Total_Servico;
    }

    public void setVal_Total_Servico(String Val_Total_Servico) {
        this.Val_Total_Servico = Val_Total_Servico;
    }
    
    
}
