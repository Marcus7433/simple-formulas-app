package com.example.aplicacao;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.aplicacao.database.FormulaDatabase;
import com.example.aplicacao.entities.Category;
import com.example.aplicacao.entities.Formula;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private LinearLayout containerFormulasList;
    private LinearLayout containerFilters;
    private Button btnCreateCategory;

    // Variável para controlar o filtro atual (0 = Todas)
    private int categoriaSelecionadaId = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        containerFormulasList = findViewById(R.id.containerFormulasList);
        containerFilters = findViewById(R.id.containerFilters);
        btnCreateCategory = findViewById(R.id.btnCreateCategory);
        FloatingActionButton fabAdd = findViewById(R.id.fabAddFormula);

        // Ir para criar fórmula
        fabAdd.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, CreateFormulaActivity.class));
        });

        // Abrir Dialog para criar Categoria
        btnCreateCategory.setOnClickListener(v -> mostrarDialogCriarCategoria());
    }

    @Override
    protected void onResume() {
        super.onResume();
        carregarDados(); // Carrega filtros e lista
    }

    private void carregarDados() {
        new Thread(() -> {
            FormulaDatabase db = FormulaDatabase.getInstance(this);
            // 1. Pega todas as categorias
            List<Category> categorias = db.categoryDao().getAll();
            // 2. Pega todas as fórmulas
            List<Formula> formulas = db.formulaDao().getAll();

            runOnUiThread(() -> {
                montarFiltros(categorias);
                atualizarListaFormulas(formulas);
            });
        }).start();
    }

    // --- Lógica dos Filtros (Chips no topo) ---
    private void montarFiltros(List<Category> categorias) {
        containerFilters.removeAllViews();

        // 1. Botão "Todas"
        adicionarChipFiltro(0, "Todas");

        // 2. Botões das Categorias do Banco
        if (categorias != null) {
            for (Category c : categorias) {
                adicionarChipFiltro(c.getId(), c.getName());
            }
        }
    }

    private void adicionarChipFiltro(int id, String nome) {
        TextView chip = new TextView(this);
        chip.setText(nome);
        chip.setPadding(30, 15, 30, 15);
        chip.setTextSize(14f);

        // Estilo visual simples para saber qual está selecionado
        if (id == categoriaSelecionadaId) {
            chip.setBackgroundColor(Color.DKGRAY);
            chip.setTextColor(Color.WHITE);
        } else {
            chip.setBackgroundColor(Color.LTGRAY);
            chip.setTextColor(Color.BLACK);
        }

        // Margem entre os chips
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-2, -2);
        params.setMargins(8, 0, 8, 0);
        chip.setLayoutParams(params);

        // Ao clicar, muda a variável de controle e recarrega a lista
        chip.setOnClickListener(v -> {
            categoriaSelecionadaId = id;
            carregarDados(); // Recarrega tudo para atualizar as cores e a lista
        });

        containerFilters.addView(chip);
    }

    // --- Lógica da Lista de Fórmulas ---
    private void atualizarListaFormulas(List<Formula> todasFormulas) {
        containerFormulasList.removeAllViews();

        List<Formula> filtradas = new ArrayList<>();

        // Filtra na memória
        if (categoriaSelecionadaId == 0) {
            filtradas.addAll(todasFormulas);
        } else {
            for (Formula f : todasFormulas) {
                if (f.getCategoryId() == categoriaSelecionadaId) {
                    filtradas.add(f);
                }
            }
        }

        if (filtradas.isEmpty()) {
            TextView tv = new TextView(this);
            tv.setText("Nenhuma fórmula encontrada.");
            tv.setGravity(Gravity.CENTER);
            tv.setPadding(0, 50, 0, 0);
            containerFormulasList.addView(tv);
        } else {
            for (Formula f : filtradas) {
                adicionarItemNaLista(f);
            }
        }
    }

    private void adicionarItemNaLista(Formula formula) {
        TextView tvItem = new TextView(this);
        tvItem.setText(formula.getName());
        tvItem.setTextSize(18f);
        tvItem.setPadding(40, 40, 40, 40);
        tvItem.setBackgroundColor(Color.parseColor("#E0E0E0"));

        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(-1, -2);
        params.setMargins(0, 0, 0, 16);
        tvItem.setLayoutParams(params);

        tvItem.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CalculateActivity.class);
            intent.putExtra("FORMULA_ID", formula.getId());
            startActivity(intent);
        });

        containerFormulasList.addView(tvItem);
    }

    // --- Lógica para Criar Nova Categoria (Dialog) ---
    private void mostrarDialogCriarCategoria() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Nova Categoria");

        final EditText input = new EditText(this);
        input.setHint("Ex: Física, Matemática...");
        builder.setView(input);

        builder.setPositiveButton("Salvar", (dialog, which) -> {
            String nome = input.getText().toString().trim();
            if (!nome.isEmpty()) {
                salvarCategoriaNoBanco(nome);
            }
        });

        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    private void salvarCategoriaNoBanco(String nome) {
        new Thread(() -> {
            Category nova = new Category(nome);
            FormulaDatabase.getInstance(this).categoryDao().insert(nova);
            runOnUiThread(() -> {
                Toast.makeText(this, "Categoria criada!", Toast.LENGTH_SHORT).show();
                carregarDados(); // Atualiza os filtros
            });
        }).start();
    }
}