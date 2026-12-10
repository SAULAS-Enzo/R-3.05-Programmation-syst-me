# Récapitulatif Threads Java (`ReentrantLock` & `Condition`)


## 1. Les 7 erreurs rencontrées (et comment ne plus les refaire)

### Erreur n°1 : Inverser la condition de la boucle `while` (loi de De Morgan)
* **Erreur écrite :**
  ```java
  while (bornesOccupees > capaciteMax && maintenanceEnCours == false)
  ```
* **Pourquoi c'est faux (triple piège) :**
  1. `>` au lieu de `>=` : si `capaciteMax = 2` et `bornesOccupees = 2`, la station est **déjà pleine**, mais `2 > 2` vaut `false` (une 3e voiture entrerait !).
  2. `maintenanceEnCours == false` : fait attendre la voiture quand il n'y a **pas** de maintenance, au lieu d'attendre quand il y en a une (`maintenanceEnCours == true`).
  3. `&&` (**ET**) au lieu de `||` (**OU**) : le `while` exprime **« TANT QUE je suis bloqué, je dors »**. Si on a le droit d'entrer quand `libre ET pasMaintenance`, alors on est bloqué tant que `plein OU enMaintenance` !
* **Correction :**
  ```java
  // Tant que la station est pleine OU qu'une maintenance est en cours -> j'attends
  while (bornesOccupees >= capaciteMax || maintenanceEnCours) {
      vehiculeCondition.await();
  }
  ```

---

### Erreur n°2 : Appeler `signal()` / `await()` ou modifier l'état SANS le verrou
* **Erreur écrite :**
  ```java
  public void debrancherVehicule(String nomVehicule) {
      vehiculeCondition.signalAll();
      bornesOccupees--;
  }
  ```
* **Pourquoi ça plante :**
  1. Appeler `await()`, `signal()` ou `signalAll()` en dehors d'un verrou détenu par le thread lance immédiatement **`IllegalMonitorStateException`**.
  2. `bornesOccupees--` n'est pas atomique : sans `lock`, deux débranchements simultanés créent un conflit mémoire (*race condition*).
* **Règle d'or :** **TOUTE** méthode de la ressource partagée commence par `lock.lock(); try { ... } finally { lock.unlock(); }`.

---

### Erreur n°3 : Notifier AVANT d'avoir mis à jour la variable d'état
* **Erreur :** Faire `signal()` avant `bornesOccupees--` (ou avant `maintenanceEnCours = false`).
* **Règle d'or :** Toujours respecter l'ordre :
  1. **Modifier l'état** (`bornesOccupees--`, `maintenanceEnCours = false`...)
  2. **Notifier** (`signal()` / `signalAll()`).

---

### Erreur n°4 : Se tromper de file d'attente (`Condition`) lors du réveil
* **Erreur :** Dans `debrancherVehicule`, réveiller uniquement `vehiculeCondition` en oubliant `techCondition`.
* **Conséquence :** Le technicien bloqué dans `while (bornesOccupees != 0) { techCondition.await(); }` ne se réveille **jamais** (blocage infini du programme).
* **Règle d'or :** À chaque libération de ressource, se demander **« Qui attend cet événement précis ? »** :
  * Si une maintenance est demandée et que **la dernière voiture part (`bornesOccupees == 0`)** → c'est le technicien qu'on réveille (`techCondition.signal()`).
  * Sinon (fonctionnement normal) → c'est une voiture en attente qu'on réveille (`vehiculeCondition.signal()`).

---

### Erreur n°5 : Confondre `signal()` (1 seul thread) et `signalAll()` (tous les threads)
* **Erreur observée dans la trace :** Mettre `vehiculeCondition.signal()` dans `terminerMaintenance()`.
* **Conséquence vue en console :** Alors que la station avait **2 bornes libres** et 3 voitures en attente, une seule voiture a été réveillée → la station n'a tourné qu'à `(1/2)` au lieu de `(2/2)` !
* **Quand choisir `signal()` vs `signalAll()` ?**
  * **`signal()`** : quand **1 seule place** vient de se libérer (ex. 1 voiture quitte sa borne dans `debrancherVehicule`, ou on réveille l'unique technicien). Évite le *Thundering Herd* (réveiller 50 threads pour 1 seule place).
  * **`signalAll()`** : quand un changement d'état permet potentiellement à **plusieurs threads** de passer en même temps (ex. `terminerMaintenance()` rouvre d'un coup les `N` bornes de la station !).

---

### Erreur n°6 : Faire les `System.out.println` d'état HORS du verrou
* **Piège observé dans la trace :** Afficher `"Fin de recharge de v3"` dans `Vehicule.run()` *après* l'appel à `station.debrancherVehicule(nom)`.
* **Conséquence :** Entre `unlock()` et `println()`, un autre thread (`v1`) prend le verrou et affiche `"v1 se branche (1/2)"` *avant* que `v3` n'affiche sa fin de recharge → la console donne une fausse impression de l'état réel.
* **Règle d'or :** Placer les affichages de changement d'état (`se branche`, `se débranche`, `maintenance...`) **à l'intérieur du bloc `try` protégé par `lock`**.

---

### Erreur n°7 : Ne pas mettre `debrancher` / `terminer` dans un `finally` côté Thread
* **Bonne pratique côté `Vehicule.run()` et `Technicien.run()` :**
  Une fois la borne acquise (`brancherVehicule`), entourer le `Thread.sleep(...)` d'un `try / finally` pour garantir que la ressource sera libérée même si le thread est interrompu pendant sa recharge :
  ```java
  station.brancherVehicule(nom);
  try {
      Thread.sleep(random.nextInt(1000)); // Recharge HORS du verrou de la station !
  } finally {
      station.debrancherVehicule(nom);    // Libération garantie quoi qu'il arrive
  }
  ```
---

## 3. Check-list express de relecture avant de rendre ton TP noté (2 minutes)

- [ ] Ai-je bien appelé `.start()` sur tous mes threads avant d'appeler `.join()` dans une **deuxième** boucle ?
- [ ] Mon `ReentrantLock` et mes `Condition` sont-ils bien dans la **ressource partagée** (et pas dans la classe `extends Thread`) ?
- [ ] Chaque `lock.lock()` est-il **immédiatement** suivi d'un `try { ... } finally { lock.unlock(); }` ?
- [ ] Chaque `.await()` est-il bien dans une boucle **`while`** (aucun `if (...) await()`) ?
- [ ] Ai-je bien modifié mes variables d'état **avant** d'appeler `signal()` / `signalAll()` ?
- [ ] Mes `Thread.sleep(...)` simulant un travail long (recharge, maintenance, repas...) sont-ils bien **en dehors** du verrou de la ressource partagée ?
