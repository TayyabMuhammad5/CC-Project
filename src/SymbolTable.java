import java.util.HashMap;
import java.util.Map;

class SymbolEntry {
    String name;
    String type; 
    int firstLine;
    int firstCol;
    int frequency;

    public SymbolEntry(String name, String type, int firstLine, int firstCol) {
        this.name = name;
        this.type = type;
        this.firstLine = firstLine;
        this.firstCol = firstCol;
        this.frequency = 1;
    }
}

public class SymbolTable {
    private Map<String, SymbolEntry> table = new HashMap<>();

    public void addOrUpdate(String name, String type, int line, int col) {
        if (table.containsKey(name)) {
            table.get(name).frequency++;
        } else {
            table.put(name, new SymbolEntry(name, type, line, col));
        }
    }

    public void printTable() {
        System.out.println("\n=== Symbol Table ===");
        System.out.printf("%-20s %-15s %-10s %-10s%n", "Name", "Type", "First Line", "Frequency");
        System.out.println("----------------------------------------------------------");
        for (SymbolEntry entry : table.values()) {
            System.out.printf("%-20s %-15s %-10d %-10d%n", 
                entry.name, entry.type, entry.firstLine, entry.frequency);
        }
    }
}