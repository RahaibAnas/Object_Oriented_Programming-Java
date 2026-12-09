class ChessBoard {
    public static void main(String[] args) {
        int num = 8;
        char l_alpha = 'a';
        char u_alpha = 'A';
        char[] pieces = { 'r', 'n', 'b', 'q', 'k', 'b', 'n', 'r' };
        int index = 0;
        for (int i = 0; i < 10; i++) {
            for (int j = 0; j < 10; j++) {
                if ((i == 0 || i == 9) && (j == 0 || j == 9)) {
                    
                    System.out.print(" ");
                    continue;
                }
                if (j == 0 || j == 9) {
                    System.out.print(num);
                    if (j == 9) {
                        --num;
                    }
                    continue;
                }
                
                if (i == 0 && (j != 0 || j != 9)) {
                    System.out.print(l_alpha);
                    ++l_alpha;
                    continue;
                }
                
                if (i ==  9 && (j != 0 || j != 9)) {
                    System.out.print(u_alpha);
                    ++u_alpha;
                    continue;
                }
                if (i == 2) {
                    System.out.print("p");
                    continue;
                }
                if (i == 7) {
                    System.out.print("P");
                    continue;
                }
                if (i == 1) {
                    System.out.print(pieces[index]);
                    ++index;
                    continue;
                }
                if (j == 8) {
                    index = 0;
                }

                if ( i == 8) {
                    System.out.print(Character.toString(pieces[index]).toUpperCase());
                    ++index;
                    continue;
                }

                System.out.print("*");
            }
            System.out.println();
        }
    }

}