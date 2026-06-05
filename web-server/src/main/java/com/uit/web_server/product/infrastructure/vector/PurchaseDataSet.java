//package com.uit.e_commerce_recommendation_engine.product.infrastructure.vector;
//
//import com.uit.e_commerce_recommendation_engine.checkout.domain.Checkout;
//import es.upm.etsisi.cf4j.data.DataSet;
//import es.upm.etsisi.cf4j.data.types.DataSetEntry;
//
//import java.util.*;
//
//public class PurchaseDataSet implements DataSet {
//    private final List<DataSetEntry> ratings;
//
//    public PurchaseDataSet(List<Checkout> checkouts) {
//        this.ratings = new ArrayList<>();
//        var aggregates = new HashMap<String, HashMap<String, Integer>>();
//        for(var checkout: checkouts) {
//            var totalBought = aggregates.computeIfAbsent(checkout.getAccountId(), k -> new HashMap<>());
//            for (var item: checkout.getItems()) {
//                int currentQuantity = totalBought.getOrDefault(item.productId(), 0);
//                totalBought.put(
//                        item.productId(),
//                        currentQuantity + item.quantity()
//                );
//            }
//        }
//
//        aggregates.forEach((accountId, items) -> {
//            items.forEach((productId, quantity) -> {
//                    this.ratings.add(new DataSetEntry(
//                            accountId,
//                            productId,
//                            quantity
//                    ));
//            });
//        });
//    }
//
//    @Override
//    public Iterator<DataSetEntry> getRatingsIterator() {
//        return ratings.iterator();
//    }
//
//    @Override
//    public int getNumberOfRatings() {
//        return ratings.size();
//    }
//
//    @Override
//    public Iterator<DataSetEntry> getTestRatingsIterator() {
//        return Collections.emptyIterator();
//    }
//
//    @Override
//    public int getNumberOfTestRatings() {
//        return 0;
//    }
//}
