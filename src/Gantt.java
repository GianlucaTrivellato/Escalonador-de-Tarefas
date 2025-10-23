public class Gantt {
	String id, tempo_processo;

	public Gantt(String id, String tempo_processo) {
		this.id = id;
		this.tempo_processo = tempo_processo;
	}
	
	
	public void adiciona_linha(String linha) {
		tempo_processo += String.format("%-" + 1 + "s", linha);
	}
	
	public void adiciona_espaco() {
		tempo_processo += "   ";
	}
	
	public void adiciona_tempo(String tempo) {
			tempo_processo += String.format("%-" + 3 + "s", tempo);			
	}
	
	@Override
	public String toString() {
		return id + " " + tempo_processo;
	}
}
