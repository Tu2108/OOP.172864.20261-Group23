package com.logicanalyzer;

import com.logicanalyzer.application.strategy.POSMinimizationStrategy;
import com.logicanalyzer.application.strategy.SOPMinimizationStrategy;
import com.logicanalyzer.application.usecase.NormalizeExpressionUseCase;
import com.logicanalyzer.model.entity.ExpressionType;
import com.logicanalyzer.model.entity.QMResult;
import com.logicanalyzer.model.entity.TruthTable;

public class QMSolverTest {

    private static int passCount = 0;
    private static int failCount = 0;

    public static void main(String[] args) {
        System.out.println("=== Chay kiem thu thuat toan Quine-McCluskey ===");

        testFourVarClassicSop();
        testFourVarSingleLiteral();
        testThreeVarPos();
        testCyclicBruteForceCoverage();
        testConstantZeroBothForms();
        testConstantOneBothForms();
        testThreeVarXorIrreducible();
        testUseCaseDispatchAndValidation();

        System.out.println("------------------------------------------------");
        System.out.printf("Ket qua: %d PASSED / %d FAILED%n", passCount, failCount);

        if (failCount > 0) {
            System.exit(1);
        }
    }

    private static void testFourVarClassicSop() {
        // m(0, 2, 5, 7, 8, 10, 13, 15) -> B'D' + BD
        TruthTable table = buildTable(4, 0, 2, 5, 7, 8, 10, 13, 15);
        QMResult res = new SOPMinimizationStrategy().minimize(table);
        String expr = res.getSimplifiedExpression();

        boolean ok = res.getSelectedPrimeImplicants().size() == 2
                && res.getEssentialPrimeImplicants().size() == 2
                && expr.contains("B'D'") && expr.contains("BD");
        check("4-var SOP kinh dien (B'D' + BD)", ok, expr);
    }

    private static void testFourVarSingleLiteral() {
        // m(0, 1, 4, 5, 8, 9, 12, 13) -> C'
        TruthTable table = buildTable(4, 0, 1, 4, 5, 8, 9, 12, 13);
        QMResult res = new SOPMinimizationStrategy().minimize(table);

        boolean ok = "C'".equals(res.getSimplifiedExpression())
                && res.getSelectedPrimeImplicants().size() == 1;
        check("4-var rut gon ve 1 bien (C')", ok, res.getSimplifiedExpression());
    }

    private static void testThreeVarPos() {
        // f = 1 tai m(0, 2, 4, 6), f = 0 tai m(1, 3, 5, 7) -> POS: (C')
        TruthTable table = buildTable(3, 0, 2, 4, 6);
        QMResult res = new POSMinimizationStrategy().minimize(table);

        boolean ok = res.getExpressionType() == ExpressionType.POS
                && "(C')".equals(res.getSimplifiedExpression());
        check("3-var POS co ban ((C'))", ok, res.getSimplifiedExpression());
    }

    private static void testCyclicBruteForceCoverage() {
        // m(0, 1, 2, 5, 6, 7): bang PI vong, khong co Essential PI -> Brute-Force chon 3 PI toi thieu
        TruthTable table = buildTable(3, 0, 1, 2, 5, 6, 7);
        QMResult res = new SOPMinimizationStrategy().minimize(table);

        boolean ok = res.getPrimeImplicants().size() == 6
                && res.getEssentialPrimeImplicants().isEmpty()
                && res.getSelectedPrimeImplicants().size() == 3;
        check("3-var bang PI vong can Brute-Force (3 PI)", ok, res.getSimplifiedExpression());
    }

    private static void testConstantZeroBothForms() {
        TruthTable table = buildTable(3);
        QMResult sop = new SOPMinimizationStrategy().minimize(table);
        QMResult pos = new POSMinimizationStrategy().minimize(table);

        boolean ok = "0".equals(sop.getSimplifiedExpression()) && sop.isConstantZero()
                && "0".equals(pos.getSimplifiedExpression()) && pos.isConstantZero();
        check("Ham hang 0 (SOP & POS)", ok, "SOP=" + sop.getSimplifiedExpression() + ", POS=" + pos.getSimplifiedExpression());
    }

    private static void testConstantOneBothForms() {
        TruthTable table = buildTable(3, 0, 1, 2, 3, 4, 5, 6, 7);
        QMResult sop = new SOPMinimizationStrategy().minimize(table);
        QMResult pos = new POSMinimizationStrategy().minimize(table);

        boolean ok = "1".equals(sop.getSimplifiedExpression()) && sop.isConstantOne()
                && "1".equals(pos.getSimplifiedExpression()) && pos.isConstantOne();
        check("Ham hang 1 (SOP & POS)", ok, "SOP=" + sop.getSimplifiedExpression() + ", POS=" + pos.getSimplifiedExpression());
    }

    private static void testThreeVarXorIrreducible() {
        // Parity / XOR 3 bien: m(1, 2, 4, 7) khong ghep duoc cap nao
        TruthTable table = buildTable(3, 1, 2, 4, 7);
        QMResult res = new SOPMinimizationStrategy().minimize(table);

        boolean ok = res.getPrimeImplicants().size() == 4
                && res.getSelectedPrimeImplicants().size() == 4;
        check("Ham XOR 3 bien khong rut gon duoc", ok, res.getSimplifiedExpression());
    }

    private static void testUseCaseDispatchAndValidation() {
        NormalizeExpressionUseCase useCase = new NormalizeExpressionUseCase();
        TruthTable table = buildTable(3, 0, 2, 4, 6);

        QMResult sop = useCase.execute(table, ExpressionType.SOP);
        QMResult pos = useCase.execute(table, ExpressionType.POS);

        boolean threwOnNullTable = false;
        try {
            useCase.execute(null, ExpressionType.SOP);
        } catch (IllegalArgumentException expected) {
            threwOnNullTable = true;
        }

        boolean threwOnNullType = false;
        try {
            useCase.execute(table, null);
        } catch (IllegalArgumentException expected) {
            threwOnNullType = true;
        }

        boolean ok = sop.getExpressionType() == ExpressionType.SOP
                && pos.getExpressionType() == ExpressionType.POS
                && threwOnNullTable && threwOnNullType;
        check("NormalizeExpressionUseCase dieu phoi & kiem tra null", ok,
                "SOP=" + sop.getSimplifiedExpression() + ", POS=" + pos.getSimplifiedExpression());
    }

    private static TruthTable buildTable(int numVars, int... oneMinterms) {
        int[] outputs = new int[1 << numVars];
        for (int m : oneMinterms) {
            outputs[m] = 1;
        }
        return new TruthTable(numVars, outputs);
    }

    private static void check(String name, boolean passed, String detail) {
        if (passed) {
            passCount++;
            System.out.println("[PASSED] " + name + " -> " + detail);
        } else {
            failCount++;
            System.out.println("[FAILED] " + name + " -> " + detail);
        }
    }
}
