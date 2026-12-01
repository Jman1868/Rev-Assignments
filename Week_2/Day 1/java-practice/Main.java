//import java.util.*;

public class Main {
    public static void main(String[] args) {

        // String string = "Java is easy to learn";
        // StringBuilder result = new StringBuilder();
        // int stringend =string.length();
        // for(int i = string.length()-1; i >=0; i--){

        //     char s = string.charAt(i);
        //     if(s== ' '){
        //        if (result.length()>0) {
        //          result.append(' ');
        //        }
        //        result.append(string, i+1,stringend);

        //        stringend=i;
        //     }
        // }

        // if (result.length() > 0) result.append(' ');
        // result.append(string, 0, stringend);
        // System.out.println(result);


        // Scanner scanner = new Scanner (System.in);

        // int age = scanner.nextInt();

        // System.out.print(age);

        String s = "39";
        while (s.length() > 1) {
            int product = 1;
            for (char c : s.toCharArray()) {
                product *= c - '0';
            }
            s = String.valueOf(product);
        }
        System.out.print(s);   // 4
    }
}