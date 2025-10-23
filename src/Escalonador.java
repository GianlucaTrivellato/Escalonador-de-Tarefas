import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.OutputStream;
import java.io.OutputStreamWriter;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;

public class Escalonador {
	Queue<Processo> fila_Processos;
	ArrayList<Processo> processos_concluidos;
	ArrayList<Processo> fila_auxiliar;
	ArrayList<Gantt> fila_gantt;
	int quantum;
	
	public Escalonador(int quantum) {
		this.fila_Processos = new LinkedList<>();
		this.processos_concluidos = new ArrayList<>();
		this.fila_auxiliar = new ArrayList<>();
		this.quantum = quantum;
		this.fila_gantt = new ArrayList<>();
	}
	
	//adiciona o processo a fila de processos
	public void adicionar_processo(Processo processo) {
		fila_Processos.add(processo);
	}
	
	//adiciona um objeto gantt a uma arraylist de objetos gantt
	public void adicionar_gantt(Gantt gantt) {
		fila_gantt.add(gantt);
	}
	
	//funcao principal do escalonador
	public void executar() throws IOException{
		int tempo = 0;
		int contador_quantum = 0;
		int tempo_inicial_processo;
		String tempo_string;
		BufferedWriter writer = new BufferedWriter(new FileWriter("saida.txt"));
		BufferedWriter writer2 = new BufferedWriter(new FileWriter("gantt.txt"));
		
		
		Processo processo_atual = null;
		
		//Pegando o primeiro processo a chegar e passando para processo_atual
		for (Processo p : fila_Processos) {
			if(tempo != p.chegada) {
				System.out.print("Tempo: " + tempo + "\n");
				writer.write("Tempo: " + tempo + "\n");
				System.out.print("Fila: Não há processos na fila\n");
				writer.write("Fila: Não há processos na fila\n");
				System.out.print("Cpu: não há processos na cpu\n");
				writer.write("Cpu: não há processos na cpu\n");
				tempo++;
			}else {
				processo_atual = fila_Processos.poll();
				break;
			}
		}
		
		tempo_inicial_processo = processo_atual.duracao;
		
		//loop principal
		while(processo_atual != null) {
			if(tempo == 0) {
				System.out.println("Quantum = " + quantum);
				writer.write("Quantum = " + quantum + "\n");
				System.out.println("-----------Tempo: " + tempo + "-----------");
				writer.write("-----------Tempo: " + tempo + "-----------\n");				
			}
			
			if(fila_auxiliar.isEmpty()) {
				System.out.println("Fila: não há processos na fila");
				writer.write("Fila: não há processos na fila\n");
			}else {
				System.out.print("Fila: ");
				writer.write("Fila: ");
				for(Processo p : fila_auxiliar) {
					System.out.print(p.pid + "(" + p.duracao + ")");
					writer.write(p.pid + "(" + p.duracao + ")"); 
				}
				System.out.println();
				writer.write("\n");
			}
			
			System.out.println("Cpu: " + processo_atual.pid + "(" + processo_atual.duracao + ")");
			writer.write("Cpu: " + processo_atual.pid + "(" + processo_atual.duracao + ")\n");
			
			for(Gantt g : fila_gantt) {
				if(!g.id.equals("t")) {					
					if(processo_atual.pid == g.id) {
						g.adiciona_linha("-  ");
					}else {
						g.adiciona_espaco();
					}
				}
			}
			processo_atual.duracao--;
			processo_atual.contador_io++;
			contador_quantum++;
		
			for(Gantt g : fila_gantt) {
				if(g.id == "t") {
					if(tempo <= 9) {
						tempo_string = "0" + Integer.toString(tempo) ;
						g.adiciona_tempo(tempo_string);
					}else {						
						tempo_string = Integer.toString(tempo) ;
						g.adiciona_tempo(tempo_string);
					}
				}
			}
			
			tempo++;
			System.out.println("-----------Tempo: " + tempo + "-----------");
			writer.write("-----------Tempo: " + tempo + "-----------\n");
			
			
			//verifica se o escalonador atingiu o quantum
			if(processo_atual != null && contador_quantum % quantum == 0) {
				System.out.println("#[evento] FIM QUANTUM <" + processo_atual.pid + ">");
				writer.write("#[evento] FIM QUANTUM <" + processo_atual.pid + ">\n");
				//fila_Processos.add(processo_atual);
				fila_auxiliar.add(processo_atual);
				processo_atual = fila_auxiliar.getFirst();
				contador_quantum = 0;
				fila_auxiliar.remove(processo_atual);
				tempo_inicial_processo = processo_atual.duracao;
			}
			
			//verifica se o processo atual teve uma operação de I/O 
			if(processo_atual.io.contains(processo_atual.contador_io)) {
				System.out.println("#[evento] OPERACAO I/O <" + processo_atual.pid + ">");
				writer.write("#[evento] OPERACAO I/O <" + processo_atual.pid + ">\n");
				fila_auxiliar.add(processo_atual);
				processo_atual.io.removeFirst();
				processo_atual = fila_auxiliar.getFirst();
				contador_quantum = 0;
				fila_auxiliar.remove(processo_atual);
				tempo_inicial_processo = processo_atual.duracao;
			}
			
			//Verifica se existe algum processo com o tempo de chegada igual ao tempo atual e adiciona a fila auxiliar 
			for(Processo processo : fila_Processos) {
				if (tempo == processo.chegada) {
					fila_auxiliar.add(processo);
					System.out.println("#[evento] CHEGADA <" + processo.pid + ">");
					writer.write("#[evento] CHEGADA <" + processo.pid + ">\n");
				}
			}
			
			//Verifica se o processo acabou
			if(processo_atual.duracao == 0) {
				System.out.println("#[evento] Encerrando <" + processo_atual.pid + ">");
				writer.write("#[evento] Encerrando <" + processo_atual.pid + ">\n");
				processo_atual.tempo_final = tempo;
				processos_concluidos.add(processo_atual);
				if(!fila_auxiliar.isEmpty()) {
					processo_atual = fila_auxiliar.getFirst();
					contador_quantum = 0;
					fila_auxiliar.remove(processo_atual);
					tempo_inicial_processo = processo_atual.duracao;					
				}else {
					System.out.println("Não há processos na fila");
					writer.write("Não há processos na fila\n");
					System.out.println("Acabaram os processos");
					writer.write("Acabaram os processos\n");
					System.out.println("--------------Fim" + "--------------");
					writer.write("--------------Fim" + "--------------\n");
					writer.close();
					break;
				}
			}
		}
		
		int tempo_de_espera = 0;
		double tempo_espera_final = 0;
		
		//Imprime o grafico de gantt
		for(Gantt g : fila_gantt) {
			System.out.println(g.id + " " + g.tempo_processo + "\n");
			writer2.write(g.id + " " + g.tempo_processo + "\n");
		}
		
		//calculo do tempo de espera de cada processo;
		for (Processo p : processos_concluidos) {
			tempo_de_espera += p.tempo_final - (p.chegada + p.tempo_duracao_inicial);
			System.out.println("Processo " + p.pid + " - Tempo de espera: " + tempo_de_espera);
			writer2.write("Processo " + p.pid + " - Tempo de espera: " + tempo_de_espera + "\n");
			tempo_espera_final += tempo_de_espera;
			tempo_de_espera = 0;
		}
		
		tempo_espera_final = tempo_espera_final/processos_concluidos.size();
		System.out.println("Tempo de espera medio: " + tempo_espera_final);
		writer2.write("Tempo de espera medio: " + tempo_espera_final);
		
		
		writer2.close();
	}
}
