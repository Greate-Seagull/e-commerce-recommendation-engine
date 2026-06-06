package com.uit.common_models;

import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

@Command
public class PicocliRecommendationArgsContract implements Runnable {
    @Option(names = "--db.loadTable",
            required = true,
            defaultValue = "${DB_LOAD_TABLE}")
    String loadTableName;

    @Option(names = "--db.saveTable",
            required = true,
            defaultValue = "${DB_SAVE_TABLE}")
    String saveTableName;

    @Option(names = "--db.userIdCol",
            required = true,
            defaultValue = "${DB_USER_ID_COL}")
    String userIdCol;

    @Option(names = "--db.itemIdCol",
            required = true,
            defaultValue = "${DB_ITEM_ID_COL}")
    String itemIdCol;

    @Option(names = "--db.ratingInputCol",
            required = true,
            defaultValue = "${DB_RATING_INPUT_COL}")
    String ratingInputCol;

    @Option(names = "--db.ratingOutputCol",
            required = true,
            defaultValue = "${DB_RATING_OUTPUT_COL}")
    String ratingOutputCol;

    @Option(names = "--topK",
            required = true,
            defaultValue = "${TOP_K}")
    int topK;

    public String getLoadTableName() {
        return loadTableName;
    }

    public String getSaveTableName() {
        return saveTableName;
    }

    public String getUserIdCol() {
        return userIdCol;
    }

    public String getItemIdCol() {
        return itemIdCol;
    }

    public String getRatingInputCol() {
        return ratingInputCol;
    }

    public String getRatingOutputCol() {
        return ratingOutputCol;
    }

    public int getTopK() {
        return topK;
    }

    @Override
    public void run() {

    }
}
