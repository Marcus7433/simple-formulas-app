package com.example.aplicacao;

import android.os.Bundle;
import android.text.InputType;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.aplicacao.database.FormulaDatabase;
import com.example.aplicacao.entities.Formula;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import com.example.aplicacao.FormulaBlock;

public class CalculateActivity extends AppCompatActivity {

    private LinearLayout containerVariables;
    private TextView tvFormulaTitle, tvResult;
    private Button btnCalculate;

    private Formula currentFormula;
    private List<FormulaBlock> blocks;
    // Mapa para ligar o Nome da Variável (String) ao Campo de Texto (EditText) criado na tela
    private final Map<String, EditText> variableInputs = new HashMap<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_calculate);

        tvFormulaTitle = findViewById(R.id.tvFormulaTitle);
        containerVariables = findViewById(R.id.containerVariables);
        tvResult = findViewById(R.id.tvResult);
        btnCalculate = findViewById(R.id.btnCalculate);

        int formulaId = getIntent().getIntExtra("FORMULA_ID", -1);



        if (formulaId == -1) {
            finish();
            return;
        }

        carregarFormula(formulaId);

        Button btnBack = findViewById(R.id.btnBackCalc);
        btnBack.setOnClickListener(v -> {
            finish(); // Volta para a Home
        });

        btnCalculate.setOnClickListener(v -> calcular());
    }

    private void carregarFormula(int id) {
        Executors.newSingleThreadExecutor().execute(() -> {
            FormulaDatabase db = FormulaDatabase.getInstance(this);
            // Busca manual simples para garantir
            List<Formula> todas = db.formulaDao().getAll();
            for (Formula f : todas) {
                if (f.getId() == id) {
                    currentFormula = f;
                    break;
                }
            }

            if (currentFormula != null) {
                runOnUiThread(this::configurarTela);
            }
        });
    }

    private void configurarTela() {
        tvFormulaTitle.setText(currentFormula.getName());

        // Converter JSON de volta para Blocos
        blocks = FormulaJsonConverter.fromJson(currentFormula.getExpressionJson());

        // Encontrar variáveis únicas (se tiver 2 'X', só cria um campo)
        Set<String> uniqueVariables = new HashSet<>();
        for (FormulaBlock block : blocks) {
            if (block.getType() == FormulaBlock.Type.VARIABLE) {
                uniqueVariables.add(block.getValue());
            }
        }

        // Criar campos de input dinamicamente
        for (String varName : uniqueVariables) {
            TextView label = new TextView(this);
            label.setText("Valor de " + varName + ":");
            label.setTextSize(16f);
            label.setPadding(0, 20, 0, 5);

            EditText input = new EditText(this);
            input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_NUMBER_FLAG_SIGNED);
            input.setHint("0");

            containerVariables.addView(label);
            containerVariables.addView(input);

            variableInputs.put(varName, input);
        }
    }

    private void calcular() {
        try {
            StringBuilder expressionBuilder = new StringBuilder();

            // Montar a expressão substituindo variáveis pelos valores digitados
            for (FormulaBlock block : blocks) {
                String val = block.getValue();

                if (block.getType() == FormulaBlock.Type.VARIABLE) {
                    EditText input = variableInputs.get(val);
                    if (input != null) {
                        String userVal = input.getText().toString();
                        if (userVal.isEmpty()) userVal = "0";
                        expressionBuilder.append(userVal);
                    }
                } else {
                    // Número ou Operador
                    expressionBuilder.append(val);
                }
                expressionBuilder.append(" "); // espaço para segurança
            }

            String finalExpression = expressionBuilder.toString();
            
            // Usar nosso avaliador
            double result = MathEvaluator.eval(finalExpression);

            tvResult.setText("Resultado: " + result);

        } catch (Exception e) {
            Toast.makeText(this, "Erro ao calcular: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            tvResult.setText("Erro");
        }
    }
}
