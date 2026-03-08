import java.util.HashSet;

/**
 * Handles the comparison logic between the reference database and the suspect text.
 * Determines if plagiarism exists based on identical line matching.
 */
public class ResultChecker {
    private boolean[] result;

	private HashSet<String>[] fuentes;
	private HashSet<String> file;

	/**
	 * Initializes the result checker and automatically calculates the results.
	 * 
	 * @param n Size of the database (number of reference files).
	 * @param fuentes Array of HashSets containing the reference text lines.
	 * @param file HashSet containing the suspect text lines.
	 */
	public ResultChecker(int n, HashSet<String>[] fuentes, HashSet<String> file){
          result = new boolean[n];
          this.fuentes = fuentes;
          this.file = file;
          calculateResults();
    }
    
    /**
     * Executes the comparison algorithm.
     * Iterates over every line of the suspect file, looking for an exact match
     * in any of the reference HashSets. O(1) time complexity per lookup.
     */
    private void calculateResults() {
        for (int i = 0; i < fuentes.length; i++) {
            if (fuentes[i] == null) {
                result[i] = false;
                continue;
            }
            
            boolean isPlagiarized = false;
            for (String line : this.file) { // HashSet is iterable
                if (fuentes[i].contains(line)) {
                    isPlagiarized = true;
                    break; // Encontramos al menos una coincidencia, es plagio
                }
            }
            result[i] = isPlagiarized;
        }
    }

    /**
     * Returns the array containing the matched results.
     * 
     * @return boolean[] where true represents plagiarism detected for the file at that index.
     */
    public boolean[] getResult() {
        return this.result;
    }
}
