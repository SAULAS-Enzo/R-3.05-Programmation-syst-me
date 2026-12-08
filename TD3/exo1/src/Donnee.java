import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.locks.Condition;

public class Donnee {

    private final List<String> datas;
    private final Lock lock = new ReentrantLock();
    private final Condition disponible = lock.newCondition();

    public Donnee() {
        this(new ArrayList<>());
    }

    public Donnee(List<String> datas) {
        this.datas = new ArrayList<>(datas);
    }

    public void ajouter(String nouvelleDonnee) throws InterruptedException {
        System.out.println("<<< DONNES : " + this.datas);
        lock.lock();
        try {
            datas.add(nouvelleDonnee);
            System.out.println("Producteur a ajouté : " + nouvelleDonnee);
            disponible.signalAll();
        } finally {
            lock.unlock();
        }
    }

    public String recuperer() throws InterruptedException {
        lock.lock();
        try {
            while (datas.isEmpty()) {
                disponible.await();
            }

            String donneeRecuperee = datas.remove(0);
            return donneeRecuperee;
        } finally {
            lock.unlock();
        }
    }
}
