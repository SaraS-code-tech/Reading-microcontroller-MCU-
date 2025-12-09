package mcu;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.NoSuchElementException;

public class Main {

	public static void main(String[] args) {

		String nomeFile = "Dump_mcu.txt";
		codifica(nomeFile);
	}

	public static void codifica(String nomeFile) {

		try {
			FileReader fr = new FileReader(nomeFile);
			BufferedReader br = new BufferedReader(fr);

			FileWriter fw = new FileWriter(nomeFile + "_temp", false);
			PrintWriter pw = new PrintWriter(new FileWriter(nomeFile + "_output.txt", false));

			String linea;
			Boolean isInd = true;

			while ((linea = br.readLine()) != null) {

				String res;
				String[] parole = linea.split("\\s+");

				parole[0] = pulisci(parole[0]);

				if (isInd) {
					pw.println(intestazione(parole[0]));
					isInd = false;
				}

				Boolean isFirst = true;
				String dati = "";

				for (String parola : parole) {
					if (!isFirst) {
						dati += dumpToIntel(parola);
					} else {
						isFirst = false;
					}
				}

				res = ":" + firstValue(parole[0]) + dati;
				res += checksumValue(res);

				pw.println(res);

			}

			pw.println(":00000001FF");

			br.close();
			fr.close();
			pw.close();
			fw.close();
		} catch (FileNotFoundException fnfe) {
			System.out.println("File non trovato");
		} catch (NoSuchElementException nsee) {
			System.out.println("Errore in lettura");
		} catch (IOException ioe) {
			System.out.println("Errore");
		}
	}

	public static String pulisci(String dump) {
		// Usa '\\[' per cercare un '[' e '\\]' per cercare un ']'
		String[] firstClear = dump.split("\\[");
		String[] secondClear = firstClear[1].split("\\]");

		return secondClear[0];
	}

	public static String dumpToIntel(String dump) {
		StringBuilder reversed = new StringBuilder();
		for (int i = dump.length(); i > 0; i -= 2) {
			reversed.append(dump, i - 2, i);
		}
		return reversed.toString();
	}

	public static String firstValue(String dump) {

		String lastFour = dump.substring(dump.length() - 4);

		return "20" + lastFour + "00";
	}

	public static String checksumValue(String value) {
		if (value.startsWith(":")) {
			value = value.substring(1);
		}

		int sum = 0;
		for (int i = 0; i < value.length(); i += 2) {
			sum += Integer.parseInt(value.substring(i, i + 2), 16);
		}

		int checksum = (0x100 - (sum & 0xFF)) & 0xFF;
		return String.format("%02X", checksum);
	}

	public static String intestazione(String firstInd) {

		String res = ":02000004";
		res += firstInd.substring(0, 4);
		res += checksumValue(res);

		return res;
	}
}