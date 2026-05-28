package com.example.ac2;

import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.DocumentSnapshot;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    // Instância do Firestore (banco de dados)
    private FirebaseFirestore db;

    // Componentes da interface
    EditText edtTitulo, edtAutor, edtAno;
    RatingBar rating;
    Spinner spnGenero, spnStatus;
    CheckBox chkFavoritos;
    Button btnSalvar;
    ListView listView;

    ArrayAdapter<String> adapter;

    // Lista de Livro e lista
    List<Livros> lista = new ArrayList<>();
    List<String> listaTexto = new ArrayList<>();

    // Guarda o ID do livro
    String idSelecionado = "";

    // Opções dos Spinners
    String[] Genero = {"Romance", "Fantasia", "Terror", "Ficção Científica", "Biografia"};
    String[] Status = {"Quero ler", "Lendo", "Concluído"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Inicializa Firestore
        db = FirebaseFirestore.getInstance();

        // Liga variáveis aos componentes do XML
        edtTitulo = findViewById(R.id.edtTitulo);
        edtAutor = findViewById(R.id.edtAutor);
        edtAno = findViewById(R.id.edtAno);
        rating = findViewById(R.id.rating);
        spnGenero = findViewById(R.id.spinnerGenero);
        spnStatus = findViewById(R.id.spinnerStatus);
        chkFavoritos = findViewById(R.id.chkFavoritos);
        btnSalvar = findViewById(R.id.buttonSalvar);
        listView = findViewById(R.id.listView);

        // Configura spinner de gênero
        spnGenero.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Genero));

        // Configura spinner de status
        spnStatus.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, Status));

        // Carrega dados do Firestore
        carregarLista();

        // Botão salvar
        btnSalvar.setOnClickListener(v -> {

            // Pega dados da tela
            String titulo = edtTitulo.getText().toString();
            String autor = edtAutor.getText().toString();
            String anoTexto = edtAno.getText().toString();

            // Validação básica
            if (titulo.isEmpty() || autor.isEmpty() || anoTexto.isEmpty()) {
                Toast.makeText(this, "Preencha todos os campos", Toast.LENGTH_SHORT).show();
                return;
            }

            // Cria objeto Livro com dados da tela
            Livros livro = new Livros(
                    idSelecionado,
                    titulo,
                    autor,
                    Integer.parseInt(anoTexto),
                    rating.getRating(),
                    spnGenero.getSelectedItem().toString(),
                    spnStatus.getSelectedItem().toString(),
                    chkFavoritos.isChecked()
            );

            // Se não existir registra
            if (idSelecionado.isEmpty()) {
                db.collection("livros")
                        .add(livro)
                        .addOnSuccessListener(doc -> {
                            Toast.makeText(this, "Livro salvo", Toast.LENGTH_SHORT).show();
                            limparCampos();
                            carregarLista();
                        });

            } else {
                // Se ja existir atualiza
                db.collection("livros")
                        .document(idSelecionado)
                        .set(livro)
                        .addOnSuccessListener(unused -> {
                            Toast.makeText(this, "Livro atualizado", Toast.LENGTH_SHORT).show();
                            limparCampos();
                            carregarLista();
                            idSelecionado = "";
                        });
            }
        });

        // Carrega os dados para editar
        listView.setOnItemClickListener((parent, view, pos, id) -> {
            Livros f = lista.get(pos);

            idSelecionado = f.id;

            // Preenche campos com dados selecionados
            edtTitulo.setText(f.titulo);
            edtAutor.setText(f.autor);
            edtAno.setText(String.valueOf(f.ano));
            rating.setRating(f.nota);
            chkFavoritos.setChecked(f.favorito);

            // Ajusta spinner de gênero
            for (int i = 0; i < Genero.length; i++) {
                if (Genero[i].equals(f.genero)) {
                    spnGenero.setSelection(i);
                    break;
                }
            }

            // Ajusta spinner de status
            for (int i = 0; i < Status.length; i++) {
                if (Status[i].equals(f.status)) {
                    spnStatus.setSelection(i);
                    break;
                }
            }
        });

        // Deletar
        listView.setOnItemLongClickListener((parent, view, pos, id) -> {

            db.collection("livros")
                    .document(lista.get(pos).id)
                    .delete()
                    .addOnSuccessListener(unused -> {
                        Toast.makeText(this, "Livro removido", Toast.LENGTH_SHORT).show();
                        carregarLista();
                    });

            return true;
        });
    }

    // Carrega lista do Firestore
    void carregarLista() {

        db.collection("livros")
                .get()
                .addOnSuccessListener(query -> {

                    lista.clear();
                    listaTexto.clear();

                    // Converte em Livro
                    for (DocumentSnapshot doc : query) {

                        Livros livro = doc.toObject(Livros.class);

                        if (livro != null) {
                            livro.id = doc.getId();
                            lista.add(livro);

                            // Texto exibido no ListView
                            listaTexto.add(livro.titulo + " - " + livro.autor);
                        }
                    }

                    // Atualiza o ListView
                    adapter = new ArrayAdapter<>(
                            this,
                            android.R.layout.simple_list_item_1,
                            listaTexto
                    );

                    listView.setAdapter(adapter);
                });
    }

    // Limpas os campos depois de salvar
    void limparCampos() {
        edtTitulo.setText("");
        edtAutor.setText("");
        edtAno.setText("");
        rating.setRating(0);
        chkFavoritos.setChecked(false);
        idSelecionado = "";
    }
}