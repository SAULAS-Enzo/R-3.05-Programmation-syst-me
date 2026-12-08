import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.Lock;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class Ressource {

    private String data;
    private ReentrantReadWriteLock rwLock;
    

    public Ressource(String data) {
        this.data = data;
        this.rwLock = new ReentrantReadWriteLock();
    }
    
    public void ecrire(String nvd){

        rwLock.writeLock().lock();
        this.data = nvd;
        rwLock.writeLock().unlock();

    }

    public String lire(int id){

        rwLock.readLock().lock();
        System.out.println("Début lecture de " + id);

        try {
            Thread.sleep(2000);
        } catch (Exception e) {
            e.printStackTrace();
        }

        rwLock.readLock().unlock();
        return this.data;
    }
}
