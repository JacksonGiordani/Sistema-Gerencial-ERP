/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Ordem_Serviço.Classes;

/**
 *
 * @author pichau
 */
public class Objetos {

    private String Codigo_Objeto;
    private String Nome_Produto;
    private String Marca;
    private String Categoria;
    
    public Objetos() {
    }

    public Objetos(String Codigo_Objeto, String Nome_Produto, String Marca, String Categoria) {
        this.Codigo_Objeto = Codigo_Objeto;
        this.Nome_Produto = Nome_Produto;
        this.Marca = Marca;
        this.Categoria = Categoria;
    }
    
    
    /**
     * Mostra no console os dados deste objeto Produtos.
     */
    public void imprimirNoConsole() {
        System.out.println(this);
    }

    /**
     * Representação textual do produto. Assim, ao executar
     * System.out.println(produto) ou System.out.println(listaProdutos),
     * os dados dos objetos são exibidos em vez do endereço da classe.
     */
    @Override
    public String toString() {
        return "Código: " + getCodigo_Objeto()
                + " | Produto: " + getNome_Produto()
                + " | Quantidade: " + getMarca()
                + " | Valor Unitário: R$ " + getCategoria();
    }
    
    
    
    public String getCodigo_Objeto() {
        return Codigo_Objeto;
    }

    public void setCodigo_Objeto(String Codigo_Objeto) {
        this.Codigo_Objeto = Codigo_Objeto;
    }

    public String getNome_Produto() {
        return Nome_Produto;
    }

    public void setNome_Produto(String Nome_Produto) {
        this.Nome_Produto = Nome_Produto;
    }

    public String getMarca() {
        return Marca;
    }

    public void setMarca(String Marca) {
        this.Marca = Marca;
    }

    public String getCategoria() {
        return Categoria;
    }

    public void setCategoria(String Categoria) {
        this.Categoria = Categoria;
    }

    
    
}
