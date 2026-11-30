package problems.N_Nuts_and_Bolts;
import java.util.*;

public class N {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int a = sc.nextInt(), b = sc.nextInt(), x = sc.nextInt(), y = sc.nextInt();
        System.out.println(Math.max(x, y) + Math.max(a - x, b - y));
    }
}
