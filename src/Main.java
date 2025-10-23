import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

public class Main {

	//Para a execução do programa basta adicionar ao arquivo "entrada.txt" os processos a serem escalonados
	//os processos devem seguir o padrão previamente estabelecido.
	//ao ser executado o programa irá gerar dois arquivos.
	//"saida.txt" com os processos escalonados.
	//"gantt.txt" com o gráfico de gantt dos processos.
	
	
	public static void main(String[] args) throws IOException {
		
		String entrada;
		String[] entrada_dividida;
		String nome_processo;
		int duracao, chegada;
		String entrada_io;
		String[] io_dividido;
		int tempo;
		ArrayList<Processo> fila = new ArrayList<Processo>();
		//para alterar o quantum basta troca o numero abaixo do novo escalonador.
		Escalonador escalonador = new Escalonador(4);
		BufferedReader reader = new BufferedReader(new FileReader("entrada.txt"));

		
		escalonador.adicionar_gantt(new Gantt("t", " "));
		
		//Processando a entrada e criando os objetos de processo e gantt
		while ((entrada = reader.readLine()) != null) {
			if (entrada.isEmpty()) {
				break;
			}
			entrada_dividida = entrada.split(" ");
			nome_processo = entrada_dividida[0];
			duracao = Integer.parseInt(entrada_dividida[1]);
			chegada = Integer.parseInt(entrada_dividida[2]);
			ArrayList<Integer> io = new ArrayList<Integer>();
			if (entrada_dividida.length >= 4) {
				entrada_io = entrada_dividida[3];
				io_dividido = entrada_io.split(",");
				for (String numero : io_dividido) {
					io.add(Integer.parseInt(numero));
				}
			}
			Processo processo = new Processo(nome_processo, duracao, chegada, io, 0);
			Gantt gant = new Gantt(nome_processo, "");
			escalonador.adicionar_gantt(gant);
			fila.add(processo);
		}

		reader.close();
		
		//Ordenando a entrada em um arraylist por ordem de chegada
		Collections.sort(fila, new Comparator<Processo>() {
			@Override
			public int compare(Processo p1, Processo p2) {
				return Integer.compare(p1.getChegada(), p2.getChegada());
			}
		});
		
		//adicionando cada processo em uma arraylist do escalonador
		for (Processo p : fila) {
			escalonador.adicionar_processo(p);
		}
		
		escalonador.executar();

	}
}
