import java.util.ArrayList;

public class Processo {
	String pid;
	int duracao, chegada;
	ArrayList<Integer> io;
	int contador_io;
	int tempo_final;
	int tempo_duracao_inicial;
	
	public Processo(String pid, int duracao, int chegada, ArrayList<Integer> io, int contador_io) {
		super();
		this.pid = pid;
		this.duracao = duracao;
		this.chegada = chegada;
		this.io = io;
		this.contador_io = contador_io;
		this.tempo_final = 0;
		this.tempo_duracao_inicial = duracao;
	}
	
	@Override
	public String toString() {
		return this.pid + " " + this.duracao + " " + this.chegada + " " + this.io + " ";
	}

	public int getChegada() {
		return this.chegada;
	}

	public int getTempo_final() {
		return tempo_final;
	}

	public void setTempo_final(int tempo_final) {
		this.tempo_final = tempo_final;
	}
	
	
}
