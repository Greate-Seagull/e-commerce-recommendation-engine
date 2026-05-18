package com.uit.e_commerce_recommendation_engine.product.application.query.core;

import com.uit.e_commerce_recommendation_engine.product.presentation.view.JpaSummarizedProduct;
import com.uit.e_commerce_recommendation_engine.utils.fetching_strategy.cursor.CursorSupplier;

public interface CursoredSummarizedProduct extends JpaSummarizedProduct, CursorSupplier {
}
