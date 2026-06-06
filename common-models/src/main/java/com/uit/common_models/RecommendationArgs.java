package com.uit.common_models;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public record RecommendationArgs(
        DatabaseArgs database,
        DatabaseConnectionArgs connection,
        int topK
) {
    private static final String TOP_K_KEY = "--topK";

    public List<String> getCliArgs() {
        List<String> cliArgs = new ArrayList<>();
        database.collectCliArgs(cliArgs);
        cliArgs.add(TOP_K_KEY);
        cliArgs.add(String.valueOf(topK));
        return cliArgs;
    }

    public Map<String, String> getEnvArgs() {
        Map<String, String> envArgs = new HashMap<>();
        connection.collectEnvArgs(envArgs);
        return envArgs;
    }

    public Map<String, String> getEnvArgsWithPrefix(String prefix) {
        return connection.collectEnvArgsWithPrefix(prefix);
    }

    public record DatabaseArgs(
            String loadTableName,
            String saveTableName,
            String userIdCol,
            String itemIdCol,
            String ratingInputCol,
            String ratingOutputCol
    ) {
        public static final String LOAD_TABLE_KEY = "--db.loadTable";
        public static final String SAVE_TABLE_KEY = "--db.saveTable";
        public static final String USER_ID_COL_KEY = "--db.userIdCol";
        public static final String ITEM_ID_COL_KEY = "--db.itemIdCol";
        public static final String RATING_INPUT_COL_KEY = "--db.ratingInputCol";
        public static final String RATING_OUTPUT_COL_KEY = "--db.ratingOutputCol";

        public void collectCliArgs(List<String> cliArgs) {
            cliArgs.add(LOAD_TABLE_KEY);
            cliArgs.add(loadTableName);

            cliArgs.add(SAVE_TABLE_KEY);
            cliArgs.add(saveTableName);

            cliArgs.add(USER_ID_COL_KEY);
            cliArgs.add(userIdCol);

            cliArgs.add(ITEM_ID_COL_KEY);
            cliArgs.add(itemIdCol);

            cliArgs.add(RATING_INPUT_COL_KEY);
            cliArgs.add(ratingInputCol);

            cliArgs.add(RATING_OUTPUT_COL_KEY);
            cliArgs.add(ratingOutputCol);
        }
    }

    public record DatabaseConnectionArgs(
            String url,
            String username,
            String password,
            String driver
    ) {
        public static final String URL_KEY = "DB_URL";
        public static final String USERNAME_KEY = "DB_USERNAME";
        public static final String PASSWORD_KEY = "DB_PASSWORD";
        public static final String DRIVER_KEY = "DB_DRIVER";

        public void collectEnvArgs(Map<String, String> envArgs) {
            envArgs.put(URL_KEY, url);
            envArgs.put(USERNAME_KEY, username);
            envArgs.put(PASSWORD_KEY, password);
            envArgs.put(DRIVER_KEY, driver);
        }

        public Map<String, String> collectEnvArgsWithPrefix(String prefix) {
            Map<String, String> envArgs = this.getEnvArgs();
            return envArgs.entrySet().stream()
                    .collect(Collectors.toMap(
                            entry -> prefix + entry.getKey(),
                            Map.Entry::getValue
                    ));
        }

        private Map<String, String> getEnvArgs() {
            Map<String, String> envArgs = new HashMap<>();
            collectEnvArgs(envArgs);
            return envArgs;
        }
    }
}
