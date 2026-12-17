package com.logicanalyzer.application.usecase;

import com.logicanalyzer.application.strategy.MinimizationStrategy;
import com.logicanalyzer.application.strategy.POSMinimizationStrategy;
import com.logicanalyzer.application.strategy.SOPMinimizationStrategy;
import com.logicanalyzer.model.entity.ExpressionType;
import com.logicanalyzer.model.entity.QMResult;
import com.logicanalyzer.model.entity.TruthTable;

public class NormalizeExpressionUseCase {

    private final MinimizationStrategy sopStrategy;
    private final MinimizationStrategy posStrategy;

    public NormalizeExpressionUseCase() {
        this(new SOPMinimizationStrategy(), new POSMinimizationStrategy());
    }

    public NormalizeExpressionUseCase(MinimizationStrategy sopStrategy, MinimizationStrategy posStrategy) {
        this.sopStrategy = sopStrategy;
        this.posStrategy = posStrategy;
    }

    public QMResult execute(TruthTable truthTable, ExpressionType formType) {
        if (truthTable == null) {
            throw new IllegalArgumentException("Bang chan tri khong duoc rong.");
        }
        if (formType == null) {
            throw new IllegalArgumentException("Can chon dang chuan SOP hoac POS.");
        }

        MinimizationStrategy selected = getStrategy(formType);
        return selected.minimize(truthTable);
    }

    private MinimizationStrategy getStrategy(ExpressionType formType) {
        if (formType == ExpressionType.SOP) {
            return sopStrategy;
        }
        if (formType == ExpressionType.POS) {
            return posStrategy;
        }
        throw new UnsupportedOperationException("Khong ho tro dang chuan: " + formType);
    }
}

