class Main extends Thread
{

    @Override
    public void run(){
        for(int i = 0; i<5; i++) {
            System.out.println(i);

            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {}
        }
    }
    public static void main(String[] args)
    {
        Main t1 = new Main();
        Main t2 = new Main();
        t1.start();
        t2.start();

        try {
            t1.join();
            t2.join();
        } catch (InterruptedException e) {  }
        

        System.out.println("Tous les traitement sont finis");
    }
}