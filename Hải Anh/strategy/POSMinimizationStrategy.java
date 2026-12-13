package com.logicanalyzer.application.strategy;

import com.logicanalyzer.model.entity.ExpressionType;
import com.logicanalyzer.model.entity.QMResult;
import com.logicanalyzer.model.entity.TruthTable;
import com.logicanalyzer.model.logic.ExpressionFormatter;
import com.logicanalyzer.model.logic.PITableSolver;
import com.logicanalyzer.model.logic.QuineMcCluskeyCore;
import java.util.Collections;
import java.util.List;

public class POSMinimizationStrategy implements MinimizationStrategy {

    private final QuineMcCluskeyCore core;
    private final PITableSolver solver;

    public POSMinimizationStrategy() {
        this.core = new QuineMcCluskeyCore();
        this.solver = new PITableSolver();
    }

    @Override
    public QMResult minimize(TruthTable truthTable) {
        int varCount = truthTable.getNumVariables();

        if (truthTable.isAllZero()) {
            return buildConstantResult(varCount, "0", true, false);
        }
        if (truthTable.isAllOne()) {
            return buildConstantResult(varCount, "1", false, true);
        }

        // Rut gon tren cac vi tri co ngo ra bang 0 de suy ra dang POS
        List<Integer> zeroTerms = truthTable.getMintermsWithOutput(0);
        QuineMcCluskeyCore.QMReductionResult qmStep = core.execute(zeroTerms, varCount);
        PITableSolver.PITableResult piStep = solver.solve(qmStep.primeImplicants, zeroTerms);
        String expression = ExpressionFormatter.formatPOS(piStep.selectedPIs, varCount);

        return new QMResult(
                ExpressionType.POS,
                varCount,
                zeroTerms,
                qmStep.columns,
                qmStep.primeImplicants,
                piStep.essentialPIs,
                piStep.selectedPIs,
                expression,
                false,
                false
        );
    }

    private QMResult buildConstantResult(int varCount, String constantValue, boolean allZero, boolean allOne) {
        return new QMResult(
                ExpressionType.POS,
                varCount,
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                Collections.emptyList(),
                constantValue,
                allZero,
                allOne
        );
    }
}

