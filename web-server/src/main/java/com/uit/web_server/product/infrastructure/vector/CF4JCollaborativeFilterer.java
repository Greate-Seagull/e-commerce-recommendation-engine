//package com.uit.e_commerce_recommendation_engine.product.infrastructure.vector;
//
//import com.uit.e_commerce_recommendation_engine.checkout.domain.Checkout;
//import es.upm.etsisi.cf4j.data.DataModel;
//import es.upm.etsisi.cf4j.data.DataSet;
//import es.upm.etsisi.cf4j.data.User;
//import es.upm.etsisi.cf4j.recommender.Recommender;
//import es.upm.etsisi.cf4j.recommender.knn.UserKNN;
//import es.upm.etsisi.cf4j.recommender.knn.userSimilarityMetric.Cosine;
//import org.springframework.stereotype.Component;
//
//import java.util.Arrays;
//import java.util.List;
//import java.util.stream.Stream;
//
//@Component
//public class CF4JCollaborativeFilterer {
//    private final int TOP_K = 10;
//
//    public List<JpaRecommendation> build(List<Checkout> checkouts) {
//        DataSet dataSet = new PurchaseDataSet(checkouts);
//        DataModel dataModel = new DataModel(dataSet);
//        int neighbors = 100;
//        Recommender recommender = new UserKNN(dataModel, neighbors, new Cosine(), UserKNN.AggregationApproach.DEVIATION_FROM_MEAN);
//        recommender.fit();
//        return this.getRecommendations(dataModel, recommender);
//    }
//
//    private List<JpaRecommendation> getRecommendations(DataModel dataModel, Recommender recommender) {
//        return Arrays.stream(dataModel.getUsers())
//                .flatMap(user -> this.getRecommendationsForUser(dataModel, recommender, user))
//                .toList();
//    }
//
//    private Stream<JpaRecommendation> getRecommendationsForUser(DataModel dataModel, Recommender recommender, User user) {
//        return Arrays.stream(dataModel.getItems())
//                .filter(item -> user.findItem(item.getItemIndex()) == -1)
//                .map(item -> new JpaRecommendation(
//                        user.getId(),
//                        item.getId(),
//                        recommender.predict(user.getUserIndex(), item.getItemIndex())
//                ))
/// /                .sorted(Comparator.comparing(JpaRecommendation::getScore).reversed())
//                ;
//    }
//}
