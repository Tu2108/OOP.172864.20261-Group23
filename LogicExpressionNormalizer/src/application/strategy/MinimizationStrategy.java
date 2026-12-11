package application.strategy;

import model.entity.QMResult;
import model.entity.TruthTable;

public interface MinimizationStrategy {
    QMResult minimize(TruthTable truthTable);
}