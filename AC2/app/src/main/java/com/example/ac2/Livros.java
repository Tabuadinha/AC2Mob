package com.example.ac2;

public class Livros {

    public String id;
    public String titulo;
    public String autor;
    public int ano;
    public float nota;
    public String genero;
    public String status;
    public boolean favorito;

    public Livros() {
    }

    public Livros(String id,
                  String titulo,
                  String autor,
                  int ano,
                  float nota,
                  String genero,
                  String status,
                  boolean favorito) {

        this.id = id;
        this.titulo = titulo;
        this.autor = autor;
        this.ano = ano;
        this.nota = nota;
        this.genero = genero;
        this.status = status;
        this.favorito = favorito;
    }

    @Override
    public String toString() {
        return titulo + " - " + autor;
    }
}