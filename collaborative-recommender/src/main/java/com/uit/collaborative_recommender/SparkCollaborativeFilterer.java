package com.uit.collaborative_recommender;

import com.uit.common_models.RecommendationArgs;
import org.apache.spark.ml.recommendation.ALS;
import org.apache.spark.ml.recommendation.ALSModel;
import org.apache.spark.sql.Dataset;
import org.apache.spark.sql.Row;
import org.apache.spark.sql.SaveMode;
import org.apache.spark.sql.SparkSession;
import org.checkerframework.checker.nullness.qual.NonNull;

import java.util.Properties;

import static org.apache.spark.sql.functions.*;

public class SparkCollaborativeFilterer {
    private static final String ALS_MODEL_PATH = "/app/models/als";

    // Matrix columns
    private static final String matrixUserId = "userId";
    private static final String matrixItemId = "itemId";
    private static final String matrixRating = "rating";

    //
    private final SparkSession spark;

    public SparkCollaborativeFilterer() {
        spark = SparkCollaborativeFilterer.createSession();
    }

    private static Dataset<Row> process(RecommendationArgs args, ALSModel model) {
        Dataset<Row> recommendations = model.recommendForAllUsers(args.topK());
        Dataset<Row> flattened = recommendations
                .withColumn("rec", explode(col("recommendations")))
                .select(
                        col(matrixUserId).as(args.database().userIdCol()),
                        col("rec." + matrixItemId).as(args.database().itemIdCol()),
                        col("rec." + matrixRating).as(args.database().ratingOutputCol())
                );
        return flattened;
    }

    private static ALSModel trainModel(Dataset<Row> ratings) {
        ALS als = new ALS()
                .setMaxIter(10)
                .setRegParam(0.01)
                .setRank(50)
                .setImplicitPrefs(true)
                .setAlpha(1.0)

                .setUserCol(matrixUserId)
                .setItemCol(matrixItemId)
                .setRatingCol(matrixRating)

                .setColdStartStrategy("drop");

        return als.fit(ratings);
    }

    private static void writeDatabase(Dataset<Row> flattened, RecommendationArgs args) {
        int partitionCount = 2 * Runtime.getRuntime().availableProcessors();

        Properties properties = buildPropertiesForConnection(args);
        properties.setProperty("batchsize", "20000");
        properties.setProperty("isolationLevel", "READ_COMMITTED");

        flattened.coalesce(partitionCount).write()
                .mode(SaveMode.Overwrite)
                .jdbc(
                        args.connection().url(),
                        args.database().saveTableName(),
                        properties
                );
    }

    private static @NonNull Properties buildPropertiesForConnection(RecommendationArgs args) {
        Properties properties = new Properties();
        properties.setProperty("user", args.connection().username());
        properties.setProperty("password", args.connection().password());
        properties.setProperty("driver", args.connection().driver());
        return properties;
    }

    public static SparkSession createSession() {
        return org.apache.spark.sql.classic.SparkSession.builder()
                .appName("ALS-recommender")
                .master("local[*]")
                .config("spark.ui.enabled", "false")
                .config("spark.master.rest.enabled", "false")
                .getOrCreate();
    }

    public void build(RecommendationArgs args) {
        Dataset<Row> ratings = this.extract(args);

        // No model saving
        ALSModel model = trainModel(ratings);
//        try {
//            model.write().overwrite().save(ALS_MODEL_PATH);
//        } catch (IOException e) {
//            throw new RuntimeException(e);
//        }

        Dataset<Row> flattened = process(args, model);
        writeDatabase(flattened, args);
    }

    private Dataset<Row> extract(RecommendationArgs args) {
        Dataset<Row> data = readDatabase(args);
        Dataset<Row> ratings = data.select(
                col(args.database().userIdCol()).cast("int").as(matrixUserId),
                col(args.database().itemIdCol()).cast("int").as(matrixItemId),
                log1p(col(args.database().ratingInputCol())).cast("float").as(matrixRating)
        );
        return ratings;
    }

    private Dataset<Row> readDatabase(RecommendationArgs args) {
        Properties properties = buildPropertiesForConnection(args);
        properties.setProperty("fetchsize", "10000");

        return this.spark.read().jdbc(
                args.connection().url(),
                args.database().loadTableName(),
                properties
        );
    }
}
