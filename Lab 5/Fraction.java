public class Fraction {
    private int num;
    private int den;

    Fraction() {
        num = 0;
        den = 0;
    }

    Fraction(int n1, int n2) {
        num = n1;
        den = n2;
    }

    public void setNum(int num) {
        this.num = num;
    }

    public void setDen(int den) {
        this.den = den;
    }

    public int getDen() {
        return den;
    }

    public int getNum() {
        return num;
    }

    public void display() {
        System.out.printf("num: %d\nden: %d\n", num, den);
    }

    public Fraction addition(Fraction fraction) {
        if (this.den == fraction.den) {
            Fraction new_f = new Fraction(this.num + fraction.num, this.den);
            return new_f;
        } else {
            return fractionLCM(fraction);
        }
    }

    private Fraction fractionLCM(Fraction fraction) {
        int this_num = this.num * fraction.den;
        int fraction_num = fraction.num * this.den;
        int both_den = fraction.den * this.den;
        int single_num = this_num + fraction_num;

        Fraction new_f = new Fraction(single_num, both_den);

        boolean primary_condition = true;
        do {
            boolean secondary_condition = false;
            for (int i = 9; i >= 2; i--) {

                if (new_f.num % i == 0 && new_f.den % i == 0) {
                    secondary_condition = true;
                    new_f.setNum(new_f.num / i);
                    new_f.setDen(new_f.den / i);
                }

            }
            if (!secondary_condition) {
                primary_condition = false;
            }
        } while (primary_condition);
        return new_f;

    }

    public Fraction compareFraction(Fraction fraction) {
        if (this.den == fraction.den) {
            if (this.num < fraction.num) {
                return this;
            } else {
                return fraction;
            }
        } else {
            if (this.den < fraction.den) {
                return this;
            } else {
                return fraction;
            }
        }
    }

}
