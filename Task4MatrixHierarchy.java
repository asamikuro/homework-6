package semester1.practice08.homework;

public class Task4MatrixHierarchy {

    public static void main(String[] args) {

        System.out.println("--- 1. Квадратна матриця 3x3 (SquareMatrix) ---");
        double[][] source = {
                {2, 1, 0},
                {1, 3, 1},
                {0, 1, 2}
        };
        SquareMatrix square = new SquareMatrix(source);
        System.out.println(square);

        System.out.println("--- 2. Розв'язувач системи Крамера (CramerMatrixSolver 2x2) ---");
        double[][] coefficients = {
                {2, 3},
                {4, -1}
        };
        double[] freeTerms = {8, 2};
        CramerMatrixSolver solver = new CramerMatrixSolver(coefficients, freeTerms);
        System.out.println(solver);

        System.out.println("--- 3. Розв'язувач системи Крамера (CramerMatrixSolver 3x3) ---");
        double[] freeTerms3 = {3, 5, 3};
        CramerMatrixSolver solver3 = new CramerMatrixSolver(source, freeTerms3);
        System.out.println(solver3);

    }
}

class Matrix2D {
    protected double[][] data;
    private int rows;
    private int cols;

    public Matrix2D(double[][] source) {
        rows = source.length;
        cols = source[0].length;
        data = new double[rows][cols];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                data[i][j] = source[i][j];
            }
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public double getElement(int r, int c) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) {
            System.out.println("Помилка: індекс виходить за межі матриці!");
            return 0.0;
        }
        return data[r][c];
    }

    public void setElement(int r, int c, double val) {
        if (r < 0 || r >= rows || c < 0 || c >= cols) {
            System.out.println("Помилка: індекс виходить за межі матриці!");
        } else {
            data[r][c] = val;
        }
    }

    public double getSum() {
        double sum = 0;
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                sum += data[i][j];
            }
        }
        return sum;
    }

    public double getMaxElement() {
        double max = data[0][0];
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                if (data[i][j] > max) {
                    max = data[i][j];
                }
            }
        }
        return max;
    }

    @Override
    public String toString() {
        String result = "";
        for (int i = 0; i < rows; i++) {
            result += "[";
            for (int j = 0; j < cols; j++) {
                result += " " + String.format("%.2f", data[i][j]);
            }
            result += " ]";
            if (i < rows - 1) {
                result += "\n";
            }
        }
        return result;
    }
}

class SquareMatrix extends Matrix2D {

    public SquareMatrix(double[][] source) {
        super(source);
        if (getRows() != getCols()) {
            System.out.println("Попередження: матриця не є квадратною!");
        }
    }

    public int getDimension() {
        return getRows();
    }

    public double getTrace() {
        double trace = 0;
        for (int i = 0; i < getRows(); i++) {
            trace += data[i][i];
        }
        return trace;
    }

    public boolean isSymmetric() {
        if (getRows() != getCols()) {
            return false;
        }
        for (int i = 0; i < getRows(); i++) {
            for (int j = 0; j < getCols(); j++) {
                if (data[i][j] != data[j][i]) {
                    return false;
                }
            }
        }
        return true;
    }

    public double getDeterminant() {
        int n = getDimension();
        if (n == 2) {
            return data[0][0] * data[1][1] - data[0][1] * data[1][0];
        }
        if (n == 3) {
            double plus = data[0][0] * data[1][1] * data[2][2]
                    + data[0][1] * data[1][2] * data[2][0]
                    + data[0][2] * data[1][0] * data[2][1];
            double minus = data[0][2] * data[1][1] * data[2][0]
                    + data[0][0] * data[1][2] * data[2][1]
                    + data[0][1] * data[1][0] * data[2][2];
            return plus - minus;
        }
        return 0.0;
    }

    @Override
    public String toString() {
        return super.toString() + "\n"
                + "Характеристики SquareMatrix: Розмір = " + getDimension() + "x" + getDimension()
                + " | Слід (Trace) = " + String.format("%.2f", getTrace())
                + " | Симетрична = " + isSymmetric()
                + " | det(A) = " + String.format("%.2f", getDeterminant());
    }
}

class CramerMatrixSolver extends SquareMatrix {
    private double[] freeTerms;

    public CramerMatrixSolver(double[][] coefficients, double[] freeTerms) {
        super(coefficients);
        this.freeTerms = new double[freeTerms.length];
        for (int i = 0; i < freeTerms.length; i++) {
            this.freeTerms[i] = freeTerms[i];
        }
    }

    public double[] solve() {
        int n = getDimension();
        double det = getDeterminant();
        if (Math.abs(det) < 1e-9 || freeTerms.length != n) {
            System.out.println("Єдиного розв'язку немає!");
            return new double[0];
        }
        double[] roots = new double[n];
        for (int k = 0; k < n; k++) {
            double[][] temp = new double[n][n];
            for (int i = 0; i < n; i++) {
                for (int j = 0; j < n; j++) {
                    temp[i][j] = data[i][j];
                }
            }
            for (int i = 0; i < n; i++) {
                temp[i][k] = freeTerms[i];
            }
            SquareMatrix replaced = new SquareMatrix(temp);
            roots[k] = replaced.getDeterminant() / det;
        }
        return roots;
    }

    @Override
    public String toString() {
        int n = getDimension();
        String result = "Розширена матриця системи [A | B]:\n";
        for (int i = 0; i < n; i++) {
            result += "[";
            for (int j = 0; j < n; j++) {
                result += " " + String.format("%.2f", data[i][j]);
            }
            result += " | " + String.format("%.2f", freeTerms[i]) + " ]\n";
        }
        result += "Головний визначник det(A) = " + String.format("%.2f", getDeterminant()) + "\n";

        double[] roots = solve();
        if (roots.length == 0) {
            result += "Розв'язку немає";
            return result;
        }
        result += "Розв'язок системи: ";
        for (int i = 0; i < roots.length; i++) {
            result += "x" + (i + 1) + " = " + String.format("%.2f", roots[i]);
            if (i < roots.length - 1) {
                result += ", ";
            }
        }

        boolean correct = true;
        for (int i = 0; i < n; i++) {
            double left = 0;
            for (int j = 0; j < n; j++) {
                left += data[i][j] * roots[j];
            }
            if (Math.abs(left - freeTerms[i]) > 1e-6) {
                correct = false;
            }
        }
        if (correct) {
            result += " (Перевірка пройдена!)";
        } else {
            result += " (Перевірка не пройдена!)";
        }
        return result;
    }
}
