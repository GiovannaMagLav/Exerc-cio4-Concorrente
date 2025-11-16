
/* Disciplina: Programacao Concorrente */
/* Prof.: Silvana Rossetto */
/* Laboratório: 11 */
/* Codigo: Exemplo de uso de futures - paralelismo assíncrono */
/* Cria um pool de threads fixo e tem um objeto Future para gerenciar o resultado assíncrono
das tarefas. A thread principal não precisa esperar a tarefa terminar para seguir com o código.*/
/* -------------------------------------------------------------------*/

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import java.util.ArrayList;
import java.util.List;


//classe runnable
class MyCallable implements Callable<Long> { //interface para tarefas que retornam um valor
  //construtor
  MyCallable() {}
 
  //método para execução
  public Long call() throws Exception {
    long s = 0;
    for (long i=1; i<=100; i++) {
      s++;
    }
    return s;
  }
}

//classe para a tarefa de verificar se é primo'
class ehPrimo implements Callable<Boolean> {
    private final int candidato;
    //construtor
    ehPrimo(int i) {
        this.candidato = i;
    }

    //método para execução
    public Boolean call() throws Exception{
        if (candidato<=1) return false;
        if (candidato==2) return true;
        if (candidato%2==0) return false;
        for (int k=3; k<Math.sqrt(candidato)+1; k+=2){
            if(candidato%k==0) return false;
        }
        return true;
    }
}

//classe do método main
public class FutureHello  {
  private static final int N = 3; //3 tarefas
  private static final int intervalo = 10000000;
  private static final int NTHREADS = 10; //10 threads para realizar as tarefas
  

  public static void main(String[] args) {
    //cria um pool de threads (NTHREADS)
    ExecutorService executor = Executors.newFixedThreadPool(NTHREADS);
    //cria uma lista para armazenar referencias de chamadas assincronas
    List<Future<Long>> list = new ArrayList<Future<Long>>();
    List<Future<Boolean>> lprimos = new ArrayList<Future<Boolean>>();
    int nprimos=0;

    for (int i = 0; i < N; i++) {
      Callable<Long> worker = new MyCallable();
      /*submit() permite enviar tarefas Callable ou Runnable e obter um objeto Future para acompanhar o progresso e recuperar o resultado da tarefa
       */
      Future<Long> submit = executor.submit(worker); //retorna um objeto promessa do resultado e armazena na lista
      list.add(submit);
    }

    for (int i=1; i<intervalo; i++){
        Callable<Boolean> worker = new ehPrimo(i);
        Future<Boolean> submit = executor.submit(worker);
        lprimos.add(submit);
    }

    //System.out.println(list.size());


    //recupera os resultados e faz o somatório final
    long sum = 0;
    for (Future<Long> future : list) {
      try {
        sum += future.get(); //bloqueia a main se a computação nao tiver terminado
      } catch (InterruptedException e) {
        e.printStackTrace();
      } catch (ExecutionException e) {
        e.printStackTrace();
      }
    }
    for(Future<Boolean> future : lprimos){
        try {
            if (future.get())
                nprimos+=1;
        } catch(InterruptedException e){
            e.printStackTrace();
        } catch(ExecutionException e){
            e.printStackTrace();
        }
    }
    //System.out.println(sum);
    System.out.println("A quantidade de números primos no intervalo de 1 a " + intervalo + " é " + nprimos);
    executor.shutdown(); //para de aceitar tarefas e encerra as threads quando acabarem as tarefas
  }
}