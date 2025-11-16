/* Programacao Concorrente */
/* Prof.: Silvana Rossetto */
/* Laboratório: 11 */
/* Codigo: Criando um pool de threads em Java */
/* Gerenciamnento de um número fixo de threads que são reutilizadas para 
realizar tarefas*/
import java.util.LinkedList;

//-------------------------------------------------------------------------------
//!!! Documentar essa classe !!!
class FilaTarefas {
    private final int nThreads;
    private final MyPoolThreads[] threads; //vetor de threads
    private final LinkedList<Runnable> queue; //fila de tarefas
    private boolean shutdown; //flag para parar

    public FilaTarefas(int nThreads) { //construtor cria as tarefas e deixa esperando
        this.shutdown = false;
        this.nThreads = nThreads;
        queue = new LinkedList<Runnable>();
        threads = new MyPoolThreads[nThreads];
        for (int i=0; i<nThreads; i++) {
            threads[i] = new MyPoolThreads();
            threads[i].start(); //cria a thread e chama run
        } 
    }

    public void execute(Runnable r) { //adiciona uma tarefa na fila
        synchronized(queue) {
            if (this.shutdown) return;
            queue.addLast(r);
            queue.notify(); //acorda uma thread que esteja esperando
        }
    }
    
    public void shutdown() { //manda as threads pararrem
        synchronized(queue) {
            this.shutdown=true;
            queue.notifyAll();  //acorda todas as threads
        }
        for (int i=0; i<nThreads; i++) {
          try { threads[i].join(); } catch (InterruptedException e) { return; }
        }
    }
    //cada uma é uma thread do pool
    private class MyPoolThreads extends Thread {
       public void run() {
         Runnable r;
         while (true) {
           synchronized(queue) {
             while (queue.isEmpty() && (!shutdown)) { //fila vazia e ainda não é shutdown, espera
               try { queue.wait(); }
               catch (InterruptedException ignored){}
             }
             if (queue.isEmpty()) return; //vazia e shutdown, termina
             r = (Runnable) queue.removeFirst(); //retira da fila de tarefas
           }
           try { r.run(); } //executa a tarefa com mutex liberado
           catch (RuntimeException e) {}
         } 
       } 
    } 
}
//-------------------------------------------------------------------------------

//--PASSO 1: cria uma classe que implementa a interface Runnable 
//tarefas para as threads
class Hello implements Runnable {
   String msg;
   public Hello(String m) { msg = m; }

   //--metodo executado pela thread
   public void run() {
      System.out.println(msg);
   }
}

class Primo implements Runnable {
    private final int candidato;
   //...completar implementacao, recebe um numero inteiro positivo e imprime se esse numero eh primo ou nao
   public Primo(int i){
        this.candidato = i;
   }
   public void run() {
    boolean ehPrimo = true;
    if((candidato<=1)||(candidato%2==0))
        ehPrimo = false;
    if(candidato==2)
        ehPrimo = true;
    for(int k=3; k<Math.sqrt(candidato)+1; k+=2){
        if(candidato%k==0)
            ehPrimo = false;
    }
    if(ehPrimo)
        System.out.println(candidato + " é primo\n");
    else
        System.out.println(candidato + " não é primo\n");
   }
}

//Classe da aplicação (método main)
//cria o pool, envia tarefas e encerra
class MyPool {
    private static final int NTHREADS = 10;

    public static void main (String[] args) {
      //--PASSO 2: cria o pool de threads
      FilaTarefas pool = new FilaTarefas(NTHREADS); 
      
      //--PASSO 3: dispara a execução dos objetos runnable usando o pool de threads
      for (int i = 0; i < 25; i++) { //variar para testar
        final String m = "Hello da tarefa " + i;
        //Runnable hello = new Hello(m);
        //pool.execute(hello);
        Runnable primo = new Primo(i);
        pool.execute(primo);
      }

      //--PASSO 4: esperar pelo termino das threads
      pool.shutdown();
      System.out.println("Terminou");
   }
}