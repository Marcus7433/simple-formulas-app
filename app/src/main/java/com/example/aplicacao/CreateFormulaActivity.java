package com.example.aplicacao;

import android.graphics.Color;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.aplicacao.database.FormulaDatabase;
import com.example.aplicacao.entities.Category;
import com.example.aplicacao.entities.Formula;
import com.google.android.flexbox.FlexboxLayout;
import java.util.ArrayList;
import java.util.List;
import com.example.aplicacao.FormulaBlock;

public class CreateFormulaActivity extends AppCompatActivity {

    private EditText etNome, etNovaVar;
    private Spinner spinner;
    private FlexboxLayout boxFormula, boxOpcoes;
    private List<FormulaBlock> blocosAtuais = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_tela_criacao);

        etNome = findViewById(R.id.etFormulaName);
        etNovaVar = findViewById(R.id.etNewVar);
        spinner = findViewById(R.id.spinnerCategory);
        boxFormula = findViewById(R.id.flexBoxFormula);
        boxOpcoes = findViewById(R.id.flexBoxOpcoes);

        Button btnBack = findViewById(R.id.btnBackCreate);
        btnBack.setOnClickListener(v -> {
            finish(); // Encerra essa tela e volta para a anterior (Home)
        });

        carregarCategorias();
        carregarOperadoresBasicos(); // Carrega números e símbolos, mas SEM variáveis

        // Botão para criar variável personalizada
        findViewById(R.id.btnAddVar).setOnClickListener(v -> criarVariavelUsuario());

        EditText etNewNum = findViewById(R.id.etNewNum);
        Button btnAddNum = findViewById(R.id.btnAddNum);

// Lógica do Botão Adicionar Número Customizado
        btnAddNum.setOnClickListener(v -> {
            String valor = etNewNum.getText().toString().trim();
            if (valor.isEmpty()) return;

            // Cria bloco do tipo NÚMERO
            FormulaBlock numBlock = new FormulaBlock(FormulaBlock.Type.NUMBER, valor);

            // Adiciona na lista visual de Opções (lá embaixo)
            adicionarChipOpcao(numBlock);

            etNewNum.setText(""); // Limpa
        });

        // Botão Salvar
        findViewById(R.id.btnSave).setOnClickListener(v -> salvarNoBanco());
    }

    private void carregarCategorias() {
        new Thread(() -> {
            List<Category> cats = FormulaDatabase.getInstance(this).categoryDao().getAll();
            runOnUiThread(() -> {
                if(cats != null) {
                    ArrayAdapter<Category> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, cats);
                    adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
                    spinner.setAdapter(adapter);
                }
            });
        }).start();
    }

    private void carregarOperadoresBasicos() {
        // Apenas matemática e números. Sem texto fixo.
        String[] itens = {"+", "-", "*", "/", "(", ")", "2", "10", "3.14"};
        FormulaBlock.Type[] tipos = {
                FormulaBlock.Type.OPERATOR, FormulaBlock.Type.OPERATOR, FormulaBlock.Type.OPERATOR,
                FormulaBlock.Type.OPERATOR, FormulaBlock.Type.OPERATOR, FormulaBlock.Type.OPERATOR,
                FormulaBlock.Type.NUMBER, FormulaBlock.Type.NUMBER, FormulaBlock.Type.NUMBER
        };

        boxOpcoes.removeAllViews();
        for (int i = 0; i < itens.length; i++) {
            FormulaBlock b = new FormulaBlock(tipos[i], itens[i]);
            adicionarChipOpcao(b);
        }
    }

    private void criarVariavelUsuario() {
        String nome = etNovaVar.getText().toString().trim();
        if (nome.isEmpty()) {
            etNovaVar.setError("Digite um nome!");
            return;
        }

        // Cria um bloco do tipo VARIÁVEL com o nome que o usuário digitou
        FormulaBlock varBlock = new FormulaBlock(FormulaBlock.Type.VARIABLE, nome);
        adicionarChipOpcao(varBlock);

        etNovaVar.setText(""); // Limpa campo
    }

    private void adicionarChipOpcao(FormulaBlock bloco) {
        TextView chip = criarVisual(bloco);
        // Ao clicar na opção (em baixo), adiciona na fórmula (em cima)
        chip.setOnClickListener(v -> {
            FormulaBlock novo = new FormulaBlock(bloco.getType(), bloco.getValue());
            blocosAtuais.add(novo);

            TextView chipFormula = criarVisual(novo);
            chipFormula.setOnClickListener(v2 -> {
                blocosAtuais.remove(novo);
                boxFormula.removeView(chipFormula);
            });
            boxFormula.addView(chipFormula);
        });
        boxOpcoes.addView(chip);
    }

    private void salvarNoBanco() {
        String nome = etNome.getText().toString();
        if (nome.isEmpty() || blocosAtuais.isEmpty() || spinner.getSelectedItem() == null) {
            Toast.makeText(this, "Preencha tudo!", Toast.LENGTH_SHORT).show();
            return;
        }

        Category cat = (Category) spinner.getSelectedItem();
        String json = FormulaJsonConverter.toJson(blocosAtuais);

        new Thread(() -> {
            Formula f = new Formula(nome, json, cat.getId());
            FormulaDatabase.getInstance(this).formulaDao().insert(f);
            runOnUiThread(() -> {
                Toast.makeText(this, "Salvo!", Toast.LENGTH_SHORT).show();
                finish();
            });
        }).start();
    }

    private TextView criarVisual(FormulaBlock b) {
        TextView t = new TextView(this);
        t.setText(b.getValue());
        t.setTextColor(Color.WHITE);
        t.setPadding(30, 20, 30, 20);

        FlexboxLayout.LayoutParams params = new FlexboxLayout.LayoutParams(-2, -2);
        params.setMargins(10, 10, 10, 10);
        t.setLayoutParams(params);

        if (b.getType() == FormulaBlock.Type.OPERATOR) t.setBackgroundColor(Color.parseColor("#3A585F"));
        else if (b.getType() == FormulaBlock.Type.VARIABLE) t.setBackgroundColor(Color.parseColor("#03DAC5"));
        else t.setBackgroundColor(Color.GRAY);

        return t;
    }
}