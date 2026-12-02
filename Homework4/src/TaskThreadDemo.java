import java.util.Date;

public class TaskThreadDemo {
    public static void main (String[] args){
        System.out.println(new Date());
        String[] sa = {"a", "X", "+", "."};
        for (String s: sa) {
            Runnable ps = new PrintChar(s, 200);
            Thread ts = new Thread(ps, s);
            ts.start();

        }
        try {
            Thread.sleep(500);
        }
        catch (InterruptedException e){

        }
    }
}

class PrintChar implements Runnable {
    String ch;
    int times;

    public PrintChar(String c, int n){
        ch = c;
        times = n;
    }

    public void run(){
        for (int i = 0; i < times; i++){
            System.out.print(ch);

        }
    }

}
