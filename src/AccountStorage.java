import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.lang.reflect.Type;
import java.nio.file.*;
import java.time.LocalDateTime;
import java.util.*;

public class AccountStorage {
    private static final String FILE_PATH = "accounts.json";
    private static final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();

    // Save accounts back to JSON (stored as a Map keyed by account number)
    public static void saveAccounts(Map<Integer, Account> accounts) {
        try (FileWriter writer = new FileWriter(FILE_PATH)) {
            gson.toJson(accounts, writer);
        } catch (IOException e) {
            System.out.println("Error saving accounts: " + e.getMessage());
        }
    }

    // Load accounts from JSON
    // Backward compatible: accepts either a Map<Integer, Account> or a List<Account> in JSON
    public static Map<Integer, Account> loadAccounts(){
        try {
            String json = Files.readString(Paths.get(FILE_PATH));
            if (json == null || json.isBlank()) {
                return new HashMap<>();
            }

            // First, try to parse as Map<Integer, Account>
            Type mapType = new TypeToken<Map<Integer, Account>>(){}.getType();
            Map<Integer, Account> mapResult = gson.fromJson(json, mapType);
            if (mapResult != null && !mapResult.isEmpty()) {
                return mapResult;
            }

            // Fallback: parse as List<Account> and convert to Map
            Type listType = new TypeToken<List<Account>>(){}.getType();
            List<Account> listResult = gson.fromJson(json, listType);
            Map<Integer, Account> converted = new HashMap<>();
            if (listResult != null) {
                for (Account acc : listResult) {
                    if (acc != null) {
                        converted.put(acc.getAccountNumber(), acc);
                    }
                }
            }
            return converted;
        } catch (IOException e) {
            System.out.println("No accounts.json found, starting empty.");
            return new HashMap<>();
        } catch (JsonSyntaxException e) {
            System.out.println("Could not parse accounts.json, starting empty. Error: " + e.getMessage());
            return new HashMap<>();
        }
    }
}
