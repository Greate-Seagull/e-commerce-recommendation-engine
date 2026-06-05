package com.uit.collaborative_recommender;

import com.uit.common_models.GeneralException;
import com.uit.common_models.PicocliRecommendationArgsParser;
import com.uit.common_models.RecommendationArgs;

public class main {
    public static void main(String[] args) {
        PicocliRecommendationArgsParser parser = new PicocliRecommendationArgsParser();
        RecommendationArgs recommendationArgs;
        try {
            recommendationArgs = parser.parse(args);
        } catch (GeneralException e) {
            System.err.println(e.getMessage());
            System.exit(1);
            return;
        }

        var cf = new SparkCollaborativeFilterer();
        cf.build(recommendationArgs);
    }
}
