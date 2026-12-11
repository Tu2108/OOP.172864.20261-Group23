package app.presentation;

import model.entity.QMResult;

public interface NormalizerView {
    void setVariableCount(int numVars);
    void displayResult(QMResult result);
    void clearResult();
    void resetTruthTable();
    void showError(String errorMessage);
}

