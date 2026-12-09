package com.logicanalyzer.application.strategy;

import com.logicanalyzer.model.entity.ExpressionType;
import com.logicanalyzer.model.entity.QMResult;
import com.logicanalyzer.model.entity.TruthTable;
import com.logicanalyzer.model.logic.ExpressionFormatter;
import com.logicanalyzer.model.logic.PITableSolver;
import com.logicanalyzer.model.logic.QuineMcCluskeyCore;
import java.util.Collections;
import java.util.List;

public class SOPMinimizationStrategy implements MinimizationStrategy {

    private final QuineMcCluskeyCore core;
    private final PITableSolver solver;

    public SOPMinimizationStrategy() {
        this.core = new QuineMcCluskeyCore();
        this.solver = new PITableSolver();
    }

    @Override
    public QMResult minimize(TruthTable truthTable) {
        int varCount = truthTable.getNumVariables();

        if (truthTable.isAllZero()) {
            return buildConstantResult(varCount, Collections.emptyList(), "0", true, false);
        }
        if (truthTable.isAllOne()) {
            return buildConstantResult(varCount, truthTable.getMintermsWithOutput(1), "1", false, true);
        }

        List<Integer> minterms = truthTable.getMintermsWithOutput(1);
        QuineMcCluskeyCore.QMReductionResult qmStep = core.execute(minterms, varCount);
        PITableSolver.PITableResult piStep = solver.solve(qmStep.primeImplicants, minterms);
        String expression = ExpressionFormatter.formatSOP(piStep.selectedPIs, varCount);

        return new QMResult(
                ExpressionType.SOP,
                varCount,
                minterms,
                qmStep.columns,
                qmStep.primeImplicants,
                piStep.essentialPIs,
                piStep.selectedPIs,
                expression,
                false,
                false
        );
    }

    private QMResult buildConstantResult(int varCount, List<Integer> targetTerms,
                                         String constantValue, boolean allZero, boolean allOne) {
        return new QMResult(
                ExpressionType.SOP,
                varCount,
                targetTerms,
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

